package com.fenix.gui;

import com.fenix.dp.Categoria;
import com.fenix.dp.MovimientoInventario;
import com.fenix.dp.Producto;
import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.util.EstilosUI;
import com.fenix.util.ValidadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Módulo de Inventario (RF-INV-01 a RF-INV-07):
 * Productos electrónicos, Categorías, Kárdex y Ajustes manuales.
 */
public class InventarioPanel extends JPanel {
    private final SistemaFenixService service;
    private final boolean puedeEditar;

    // Tab Productos
    private final JTextField txtBuscar = new JTextField(20);
    private final JComboBox<Categoria> cmbFiltroCategoria = new JComboBox<>();
    private final JCheckBox chkSoloStockBajo = new JCheckBox("Solo stock mínimo");
    private final JCheckBox chkIncluirInactivos = new JCheckBox("Incluir inactivos");
    private final DefaultTableModel modelProductos;
    private final JTable tblProductos;
    private List<Producto> productosActuales;

    // Tab Categorías
    private final DefaultTableModel modelCategorias;
    private final JTable tblCategorias;
    private List<Categoria> categoriasActuales;

    // Tab Kárdex
    private final DefaultTableModel modelKardex;
    private final JTable tblKardex;

    public InventarioPanel(SistemaFenixService service) {
        this.service = service;
        this.puedeEditar = service.tienePermiso(RolUsuario.BODEGUERO);
        setLayout(new BorderLayout(12, 12));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTit = new JLabel("Módulo de Inventario — Productos Electrónicos");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        add(lblTit, BorderLayout.NORTH);

        // === TAB 1: PRODUCTOS ===
        modelProductos = new DefaultTableModel(new String[]{
                "SKU", "Producto", "Marca", "Modelo", "Categoría", "Garantía",
                "Costo", "P. Venta", "Stock", "Mín.", "IVA", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProductos = new JTable(modelProductos);
        EstilosUI.estilizarTabla(tblProductos);

        // === TAB 2: CATEGORÍAS ===
        modelCategorias = new DefaultTableModel(new String[]{"ID", "Nombre", "Descripción", "Estado"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCategorias = new JTable(modelCategorias);
        EstilosUI.estilizarTabla(tblCategorias);

        // === TAB 3: KÁRDEX ===
        modelKardex = new DefaultTableModel(new String[]{
                "Fecha", "SKU", "Producto", "Movimiento", "Cant.", "Ant.", "Post.", "Documento", "Motivo", "Usuario"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblKardex = new JTable(modelKardex);
        EstilosUI.estilizarTabla(tblKardex);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstilosUI.FUENTE_NEGRITA);
        tabs.addTab("Productos Electrónicos", construirTabProductos());
        tabs.addTab("Categorías", construirTabCategorias());
        tabs.addTab("Kárdex y Ajustes", construirTabKardex());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel construirTabProductos() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        barra.setOpaque(false);
        barra.add(new JLabel("Buscar (SKU/Nombre/Marca/Modelo):"));
        barra.add(txtBuscar);
        barra.add(new JLabel("Categoría:"));
        barra.add(cmbFiltroCategoria);
        barra.add(chkSoloStockBajo);
        barra.add(chkIncluirInactivos);

        JButton btnBuscar = EstilosUI.crearBoton("Filtrar", EstilosUI.PRIMARIO_CLARO);
        btnBuscar.addActionListener(e -> cargarProductos());
        barra.add(btnBuscar);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        if (puedeEditar) {
            JButton btnNuevo = EstilosUI.crearBoton("+ Nuevo Producto", EstilosUI.EXITO);
            btnNuevo.addActionListener(e -> abrirDialogoProducto(null));
            JButton btnEditar = EstilosUI.crearBoton("Editar Seleccionado", EstilosUI.PRIMARIO);
            btnEditar.addActionListener(e -> {
                int row = tblProductos.getSelectedRow();
                if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione un producto."); return; }
                abrirDialogoProducto(productosActuales.get(row));
            });
            JButton btnAjuste = EstilosUI.crearBoton("Ajuste Manual de Stock", EstilosUI.ALERTA);
            btnAjuste.addActionListener(e -> {
                int row = tblProductos.getSelectedRow();
                if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione un producto para ajustar stock."); return; }
                abrirDialogoAjuste(productosActuales.get(row));
            });
            acciones.add(btnNuevo);
            acciones.add(btnEditar);
            acciones.add(btnAjuste);
        } else {
            JLabel lblSoloLectura = new JLabel("Modo consulta (solo Administrador o Bodeguero pueden modificar productos).");
            lblSoloLectura.setForeground(EstilosUI.TEXTO_SUAVE);
            acciones.add(lblSoloLectura);
        }

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(barra, BorderLayout.NORTH);
        north.add(acciones, BorderLayout.SOUTH);

        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(tblProductos), BorderLayout.CENTER);
        return p;
    }

    private JPanel construirTabCategorias() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        if (puedeEditar) {
            JButton btnNueva = EstilosUI.crearBoton("+ Nueva Categoría", EstilosUI.EXITO);
            btnNueva.addActionListener(e -> abrirDialogoCategoria(null));
            JButton btnEditar = EstilosUI.crearBoton("Editar Categoría", EstilosUI.PRIMARIO);
            btnEditar.addActionListener(e -> {
                int row = tblCategorias.getSelectedRow();
                if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una categoría."); return; }
                abrirDialogoCategoria(categoriasActuales.get(row));
            });
            top.add(btnNueva);
            top.add(btnEditar);
        }
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tblCategorias), BorderLayout.CENTER);
        return p;
    }

    private JPanel construirTabKardex() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        JButton btnRef = EstilosUI.crearBoton("Actualizar Kárdex", EstilosUI.PRIMARIO_CLARO);
        btnRef.addActionListener(e -> cargarKardex());
        top.add(btnRef);
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tblKardex), BorderLayout.CENTER);
        return p;
    }

    public void refrescar() {
        cargarCategorias();
        cargarProductos();
        cargarKardex();
    }

    private void cargarCategorias() {
        try {
            categoriasActuales = service.listarCategorias(false);
            modelCategorias.setRowCount(0);
            cmbFiltroCategoria.removeAllItems();
            cmbFiltroCategoria.addItem(new Categoria(0, "Todas", "", true));
            for (Categoria c : categoriasActuales) {
                modelCategorias.addRow(new Object[]{c.getId(), c.getNombre(), c.getDescripcion(), c.isActivo() ? "Activa" : "Inactiva"});
                if (c.isActivo()) cmbFiltroCategoria.addItem(c);
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarProductos() {
        try {
            Categoria catSel = (Categoria) cmbFiltroCategoria.getSelectedItem();
            Integer catId = (catSel != null && catSel.getId() > 0) ? catSel.getId() : null;
            productosActuales = service.buscarProductos(
                    txtBuscar.getText(), catId, !chkIncluirInactivos.isSelected(), chkSoloStockBajo.isSelected());
            modelProductos.setRowCount(0);
            for (Producto p : productosActuales) {
                String estado = !p.isActivo() ? "INACTIVO"
                        : (p.estaEnStockMinimo() ? "STOCK BAJO!" : "Activo");
                modelProductos.addRow(new Object[]{
                        p.getCodigoSKU(), p.getNombre(), p.getMarca(), p.getModelo(),
                        p.getCategoriaNombre(), p.getMesesGarantia() + " meses",
                        ValidadorUtil.formatoMoneda(p.getPrecioCosto()),
                        ValidadorUtil.formatoMoneda(p.getPrecioVenta()),
                        p.getStockActual(), p.getStockMinimo(),
                        p.isGravaIVA() ? "Sí" : "0%", estado
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarKardex() {
        try {
            List<MovimientoInventario> movs = service.listarKardex(null, 200);
            modelKardex.setRowCount(0);
            for (MovimientoInventario m : movs) {
                modelKardex.addRow(new Object[]{
                        m.getFecha(), m.getProductoSKU(), m.getProductoNombre(),
                        m.getTipoMovimiento(), m.getCantidad(), m.getStockAnterior(),
                        m.getStockPosterior(), m.getDocumentoOrigen(), m.getMotivo(), m.getUsuarioNombre()
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void abrirDialogoCategoria(Categoria existente) {
        JTextField txtNombre = new JTextField(existente != null ? existente.getNombre() : "", 22);
        JTextField txtDesc = new JTextField(existente != null ? existente.getDescripcion() : "", 22);
        JCheckBox chkAct = new JCheckBox("Activa", existente == null || existente.isActivo());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Nombre:")); panel.add(txtNombre);
        panel.add(new JLabel("Descripción:")); panel.add(txtDesc);
        panel.add(new JLabel("Estado:")); panel.add(chkAct);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existente == null ? "Nueva Categoría" : "Editar Categoría", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Categoria c = existente != null ? existente : new Categoria();
                c.setNombre(txtNombre.getText());
                c.setDescripcion(txtDesc.getText());
                c.setActivo(chkAct.isSelected());
                service.guardarCategoria(c);
                refrescar();
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void abrirDialogoProducto(Producto existente) {
        try {
            List<Categoria> activas = service.listarCategorias(true);
            JTextField txtSku = new JTextField(existente != null ? existente.getCodigoSKU() : "", 18);
            JTextField txtNombre = new JTextField(existente != null ? existente.getNombre() : "", 18);
            JTextField txtMarca = new JTextField(existente != null ? existente.getMarca() : "", 18);
            JTextField txtModelo = new JTextField(existente != null ? existente.getModelo() : "", 18);
            JTextField txtDesc = new JTextField(existente != null ? existente.getDescripcion() : "", 18);
            JComboBox<Categoria> cmbCat = new JComboBox<>(activas.toArray(new Categoria[0]));
            if (existente != null) {
                for (int i = 0; i < cmbCat.getItemCount(); i++) {
                    if (cmbCat.getItemAt(i).getId() == existente.getCategoriaId()) {
                        cmbCat.setSelectedIndex(i);
                        break;
                    }
                }
            }
            JTextField txtUnidad = new JTextField(existente != null ? existente.getUnidadMedida() : "Unidad", 18);
            JTextField txtGarantia = new JTextField(String.valueOf(existente != null ? existente.getMesesGarantia() : 12), 18);
            JTextField txtCosto = new JTextField(String.valueOf(existente != null ? existente.getPrecioCosto() : 0.0), 18);
            JTextField txtVenta = new JTextField(String.valueOf(existente != null ? existente.getPrecioVenta() : 0.0), 18);
            JTextField txtStock = new JTextField(String.valueOf(existente != null ? existente.getStockActual() : 0), 18);
            txtStock.setEnabled(existente == null); // Stock solo se modifica por Kárdex/Ajuste una vez creado
            JTextField txtMin = new JTextField(String.valueOf(existente != null ? existente.getStockMinimo() : 3), 18);
            JCheckBox chkIva = new JCheckBox("Grava IVA", existente == null || existente.isGravaIVA());
            JCheckBox chkAct = new JCheckBox("Activo", existente == null || existente.isActivo());

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
            panel.add(new JLabel("Código SKU:*")); panel.add(txtSku);
            panel.add(new JLabel("Nombre:*")); panel.add(txtNombre);
            panel.add(new JLabel("Marca:*")); panel.add(txtMarca);
            panel.add(new JLabel("Modelo:*")); panel.add(txtModelo);
            panel.add(new JLabel("Descripción:")); panel.add(txtDesc);
            panel.add(new JLabel("Categoría:*")); panel.add(cmbCat);
            panel.add(new JLabel("Unidad de Medida:")); panel.add(txtUnidad);
            panel.add(new JLabel("Meses de Garantía:")); panel.add(txtGarantia);
            panel.add(new JLabel("Precio Costo ($):")); panel.add(txtCosto);
            panel.add(new JLabel("Precio Venta ($):*")); panel.add(txtVenta);
            panel.add(new JLabel("Stock Inicial:")); panel.add(txtStock);
            panel.add(new JLabel("Stock Mínimo:")); panel.add(txtMin);
            panel.add(chkIva); panel.add(chkAct);

            int res = JOptionPane.showConfirmDialog(this, panel,
                    existente == null ? "Nuevo Producto Electrónico" : "Editar Producto Electrónico",
                    JOptionPane.OK_CANCEL_OPTION);
            if (res == JOptionPane.OK_OPTION) {
                Producto p = existente != null ? existente : new Producto();
                p.setCodigoSKU(txtSku.getText());
                p.setNombre(txtNombre.getText());
                p.setMarca(txtMarca.getText());
                p.setModelo(txtModelo.getText());
                p.setDescripcion(txtDesc.getText());
                Categoria cSel = (Categoria) cmbCat.getSelectedItem();
                if (cSel == null) throw new IllegalArgumentException("Debe existir al menos una categoría activa.");
                p.setCategoriaId(cSel.getId());
                p.setUnidadMedida(txtUnidad.getText());
                p.setMesesGarantia(Integer.parseInt(txtGarantia.getText().trim()));
                p.setPrecioCosto(Double.parseDouble(txtCosto.getText().trim()));
                p.setPrecioVenta(Double.parseDouble(txtVenta.getText().trim()));
                if (existente == null) {
                    p.setStockActual(Integer.parseInt(txtStock.getText().trim()));
                }
                p.setStockMinimo(Integer.parseInt(txtMin.getText().trim()));
                p.setGravaIVA(chkIva.isSelected());
                p.setActivo(chkAct.isSelected());
                service.guardarProducto(p);
                refrescar();
                EstilosUI.mostrarInfo(this, "Producto guardado correctamente.");
            }
        } catch (NumberFormatException nfe) {
            EstilosUI.mostrarError(this, "Verifique que garantía, precios y stock sean valores numéricos válidos.");
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void abrirDialogoAjuste(Producto p) {
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"Ajuste Positivo (+)", "Ajuste Negativo (-)"});
        JTextField txtCant = new JTextField("1", 12);
        JTextField txtMotivo = new JTextField("", 22);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Producto:")); panel.add(new JLabel(p.getCodigoSKU() + " - " + p.getNombre()));
        panel.add(new JLabel("Stock Actual:")); panel.add(new JLabel(String.valueOf(p.getStockActual())));
        panel.add(new JLabel("Tipo de Ajuste:")); panel.add(cmbTipo);
        panel.add(new JLabel("Cantidad:")); panel.add(txtCant);
        panel.add(new JLabel("Motivo obligatorio:")); panel.add(txtMotivo);

        int res = JOptionPane.showConfirmDialog(this, panel, "Ajuste Manual de Inventario (RF-INV-06)", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                boolean pos = cmbTipo.getSelectedIndex() == 0;
                int cant = Integer.parseInt(txtCant.getText().trim());
                service.registrarAjusteInventario(p.getId(), pos, cant, txtMotivo.getText());
                refrescar();
                EstilosUI.mostrarInfo(this, "Ajuste registrado correctamente en el Kárdex.");
            } catch (NumberFormatException nfe) {
                EstilosUI.mostrarError(this, "La cantidad debe ser un número entero positivo.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }
}
