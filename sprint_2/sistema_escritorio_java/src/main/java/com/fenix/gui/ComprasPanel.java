package com.fenix.gui;

import com.fenix.dp.Compra;
import com.fenix.dp.DetalleCompra;
import com.fenix.dp.Producto;
import com.fenix.dp.Proveedor;
import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.util.EstilosUI;
import com.fenix.util.ValidadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Módulo de Compras (RF-COM-01 a RF-COM-06):
 * Proveedores, Órdenes de Compra, Recepción con actualización de stock/costos y Anulación.
 */
public class ComprasPanel extends JPanel {
    private final SistemaFenixService service;
    private final boolean puedeComprar;
    private final boolean puedeRecibir;

    // Tab Proveedores
    private final DefaultTableModel modelProv;
    private final JTable tblProv;
    private List<Proveedor> proveedoresActuales;

    // Tab Órdenes de Compra
    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"TODOS", "EMITIDA", "RECIBIDA", "ANULADA"});
    private final JTextField txtBuscarCompra = new JTextField(18);
    private final DefaultTableModel modelCompras;
    private final JTable tblCompras;
    private List<Compra> comprasActuales;

    public ComprasPanel(SistemaFenixService service) {
        this.service = service;
        this.puedeComprar = service.tienePermiso(RolUsuario.COMPRADOR);
        this.puedeRecibir = service.tienePermiso(RolUsuario.COMPRADOR, RolUsuario.BODEGUERO);

        setLayout(new BorderLayout(12, 12));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTit = new JLabel("Módulo de Compras — Proveedores y Órdenes de Compra");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        add(lblTit, BorderLayout.NORTH);

        modelCompras = new DefaultTableModel(new String[]{
                "N° Orden", "Fecha Emisión", "Fecha Recepción", "Proveedor", "Subtotal", "IVA", "Total", "Estado", "Usuario"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCompras = new JTable(modelCompras);
        EstilosUI.estilizarTabla(tblCompras);

        modelProv = new DefaultTableModel(new String[]{
                "RUC", "Razón Social", "Dirección", "Teléfono", "Correo", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProv = new JTable(modelProv);
        EstilosUI.estilizarTabla(tblProv);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstilosUI.FUENTE_NEGRITA);
        tabs.addTab("Órdenes de Compra", construirTabCompras());
        tabs.addTab("Proveedores", construirTabProveedores());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel construirTabCompras() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Buscar (Orden/Proveedor):"));
        filtros.add(txtBuscarCompra);
        filtros.add(new JLabel("Estado:"));
        filtros.add(cmbEstado);
        JButton btnFiltrar = EstilosUI.crearBoton("Filtrar", EstilosUI.PRIMARIO_CLARO);
        btnFiltrar.addActionListener(e -> cargarCompras());
        filtros.add(btnFiltrar);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        if (puedeComprar) {
            JButton btnNueva = EstilosUI.crearBoton("+ Nueva Orden de Compra", EstilosUI.EXITO);
            btnNueva.addActionListener(e -> abrirDialogoNuevaCompra());
            acciones.add(btnNueva);
        }
        if (puedeRecibir) {
            JButton btnRecibir = EstilosUI.crearBoton("Confirmar Recepción (+Stock)", EstilosUI.PRIMARIO);
            btnRecibir.addActionListener(e -> recibirSeleccionada());
            acciones.add(btnRecibir);
        }
        if (puedeComprar) {
            JButton btnAnular = EstilosUI.crearBoton("Anular Orden", EstilosUI.PELIGRO);
            btnAnular.addActionListener(e -> anularSeleccionada());
            acciones.add(btnAnular);
        }
        JButton btnVer = EstilosUI.crearBoton("Ver Detalle", EstilosUI.TEXTO_SUAVE);
        btnVer.addActionListener(e -> verDetalleCompra());
        acciones.add(btnVer);

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(filtros, BorderLayout.NORTH);
        north.add(acciones, BorderLayout.SOUTH);

        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(tblCompras), BorderLayout.CENTER);
        return p;
    }

    private JPanel construirTabProveedores() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        if (puedeComprar) {
            JButton btnNuevo = EstilosUI.crearBoton("+ Nuevo Proveedor", EstilosUI.EXITO);
            btnNuevo.addActionListener(e -> abrirDialogoProveedor(null));
            JButton btnEditar = EstilosUI.crearBoton("Editar Proveedor", EstilosUI.PRIMARIO);
            btnEditar.addActionListener(e -> {
                int row = tblProv.getSelectedRow();
                if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione un proveedor."); return; }
                abrirDialogoProveedor(proveedoresActuales.get(row));
            });
            top.add(btnNuevo);
            top.add(btnEditar);
        }
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tblProv), BorderLayout.CENTER);
        return p;
    }

    public void refrescar() {
        cargarProveedores();
        cargarCompras();
    }

    private void cargarProveedores() {
        try {
            proveedoresActuales = service.listarProveedores(false);
            modelProv.setRowCount(0);
            for (Proveedor pr : proveedoresActuales) {
                modelProv.addRow(new Object[]{
                        pr.getRuc(), pr.getRazonSocial(), pr.getDireccion(),
                        pr.getTelefono(), pr.getCorreo(), pr.isActivo() ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarCompras() {
        try {
            comprasActuales = service.listarCompras((String) cmbEstado.getSelectedItem(), txtBuscarCompra.getText());
            modelCompras.setRowCount(0);
            for (Compra c : comprasActuales) {
                modelCompras.addRow(new Object[]{
                        c.getNumeroOrden(), c.getFechaEmision(),
                        c.getFechaRecepcion() == null ? "-" : c.getFechaRecepcion(),
                        c.getProveedorNombre(),
                        ValidadorUtil.formatoMoneda(c.getSubtotal()),
                        ValidadorUtil.formatoMoneda(c.getImpuesto()),
                        ValidadorUtil.formatoMoneda(c.getTotal()),
                        c.getEstado(), c.getUsuarioNombre()
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void abrirDialogoProveedor(Proveedor existente) {
        JTextField txtRuc = new JTextField(existente != null ? existente.getRuc() : "", 20);
        JTextField txtRazon = new JTextField(existente != null ? existente.getRazonSocial() : "", 20);
        JTextField txtDir = new JTextField(existente != null ? existente.getDireccion() : "", 20);
        JTextField txtTel = new JTextField(existente != null ? existente.getTelefono() : "", 20);
        JTextField txtCorreo = new JTextField(existente != null ? existente.getCorreo() : "", 20);
        JCheckBox chkAct = new JCheckBox("Activo", existente == null || existente.isActivo());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        panel.add(new JLabel("RUC (13 dígitos):*")); panel.add(txtRuc);
        panel.add(new JLabel("Razón Social:*")); panel.add(txtRazon);
        panel.add(new JLabel("Dirección:")); panel.add(txtDir);
        panel.add(new JLabel("Teléfono:")); panel.add(txtTel);
        panel.add(new JLabel("Correo:")); panel.add(txtCorreo);
        panel.add(new JLabel("Estado:")); panel.add(chkAct);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existente == null ? "Nuevo Proveedor" : "Editar Proveedor", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Proveedor p = existente != null ? existente : new Proveedor();
                p.setRuc(txtRuc.getText());
                p.setRazonSocial(txtRazon.getText());
                p.setDireccion(txtDir.getText());
                p.setTelefono(txtTel.getText());
                p.setCorreo(txtCorreo.getText());
                p.setActivo(chkAct.isSelected());
                service.guardarProveedor(p);
                cargarProveedores();
                EstilosUI.mostrarInfo(this, "Proveedor guardado correctamente.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void abrirDialogoNuevaCompra() {
        try {
            List<Proveedor> provs = service.listarProveedores(true);
            List<Producto> prods = service.buscarProductos(null, null, true, false);
            if (provs.isEmpty() || prods.isEmpty()) {
                EstilosUI.mostrarError(this, "Debe existir al menos un proveedor activo y un producto activo.");
                return;
            }

            JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this), "Nueva Orden de Compra", true);
            dlg.setSize(760, 520);
            dlg.setLocationRelativeTo(this);
            dlg.setLayout(new BorderLayout(10, 10));

            JComboBox<Proveedor> cmbProv = new JComboBox<>(provs.toArray(new Proveedor[0]));
            JComboBox<Producto> cmbProd = new JComboBox<>(prods.toArray(new Producto[0]));
            JTextField txtCant = new JTextField("5", 6);
            JTextField txtCosto = new JTextField(String.valueOf(prods.get(0).getPrecioCosto()), 8);
            cmbProd.addActionListener(e -> {
                Producto sel = (Producto) cmbProd.getSelectedItem();
                if (sel != null) txtCosto.setText(String.valueOf(sel.getPrecioCosto()));
            });

            List<DetalleCompra> carrito = new ArrayList<>();
            DefaultTableModel modelCar = new DefaultTableModel(
                    new String[]{"SKU", "Producto", "Cant.", "Costo Unit.", "Subtotal"}, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            JTable tblCar = new JTable(modelCar);
            EstilosUI.estilizarTabla(tblCar);

            JLabel lblTotales = new JLabel("Subtotal: $ 0.00   |   IVA: $ 0.00   |   Total: $ 0.00");
            lblTotales.setFont(EstilosUI.FUENTE_SUBTITULO);
            double ivaPct = service.obtenerPorcentajeIva();

            Runnable recalc = () -> {
                double sub = 0;
                for (DetalleCompra d : carrito) sub += d.getSubtotal();
                sub = ValidadorUtil.redondear(sub);
                double iva = ValidadorUtil.redondear(sub * ivaPct / 100.0);
                double tot = ValidadorUtil.redondear(sub + iva);
                lblTotales.setText("Subtotal: " + ValidadorUtil.formatoMoneda(sub)
                        + "   |   IVA (" + ivaPct + "%): " + ValidadorUtil.formatoMoneda(iva)
                        + "   |   Total: " + ValidadorUtil.formatoMoneda(tot));
            };

            JPanel top = new JPanel(new GridLayout(2, 1, 6, 6));
            top.setBorder(new EmptyBorder(10, 12, 4, 12));
            JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
            fila1.add(new JLabel("Proveedor:"));
            fila1.add(cmbProv);

            JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
            fila2.add(new JLabel("Producto:"));
            fila2.add(cmbProd);
            fila2.add(new JLabel("Cant:"));
            fila2.add(txtCant);
            fila2.add(new JLabel("Costo:"));
            fila2.add(txtCosto);
            JButton btnAgregar = EstilosUI.crearBoton("+ Agregar", EstilosUI.PRIMARIO_CLARO);
            btnAgregar.addActionListener(e -> {
                try {
                    Producto pr = (Producto) cmbProd.getSelectedItem();
                    int cant = Integer.parseInt(txtCant.getText().trim());
                    double costo = Double.parseDouble(txtCosto.getText().trim());
                    if (cant <= 0 || costo <= 0) throw new IllegalArgumentException("Cantidad y costo deben ser > 0.");
                    DetalleCompra d = new DetalleCompra(pr.getId(), pr.getCodigoSKU(), pr.getNombre(), cant, costo);
                    carrito.add(d);
                    modelCar.addRow(new Object[]{d.getProductoSKU(), d.getProductoNombre(), d.getCantidad(),
                            ValidadorUtil.formatoMoneda(d.getCostoUnitario()), ValidadorUtil.formatoMoneda(d.getSubtotal())});
                    recalc.run();
                } catch (Exception ex) {
                    EstilosUI.mostrarError(dlg, ex.getMessage());
                }
            });
            fila2.add(btnAgregar);
            top.add(fila1);
            top.add(fila2);

            JPanel bot = new JPanel(new BorderLayout(8, 8));
            bot.setBorder(new EmptyBorder(8, 12, 12, 12));
            bot.add(lblTotales, BorderLayout.WEST);

            JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
            JButton btnQuitar = EstilosUI.crearBoton("Quitar Ítem", EstilosUI.PELIGRO);
            btnQuitar.addActionListener(e -> {
                int r = tblCar.getSelectedRow();
                if (r >= 0) {
                    carrito.remove(r);
                    modelCar.removeRow(r);
                    recalc.run();
                }
            });
            JButton btnGuardar = EstilosUI.crearBoton("Emitir Orden de Compra", EstilosUI.EXITO);
            btnGuardar.addActionListener(e -> {
                try {
                    Proveedor prov = (Proveedor) cmbProv.getSelectedItem();
                    Compra creada = service.crearOrdenCompra(prov.getId(), carrito);
                    EstilosUI.mostrarInfo(dlg, "Orden " + creada.getNumeroOrden() + " emitida correctamente.");
                    dlg.dispose();
                    cargarCompras();
                } catch (Exception ex) {
                    EstilosUI.mostrarError(dlg, ex.getMessage());
                }
            });
            btns.add(btnQuitar);
            btns.add(btnGuardar);
            bot.add(btns, BorderLayout.EAST);

            dlg.add(top, BorderLayout.NORTH);
            dlg.add(new JScrollPane(tblCar), BorderLayout.CENTER);
            dlg.add(bot, BorderLayout.SOUTH);
            dlg.setVisible(true);
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void recibirSeleccionada() {
        int row = tblCompras.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una orden de compra."); return; }
        Compra c = comprasActuales.get(row);
        JCheckBox chkCosto = new JCheckBox("Actualizar precio de costo referencial de los productos (RF-COM-04)", true);
        Object[] msg = {
                "¿Confirmar la recepción de mercadería de la orden " + c.getNumeroOrden() + "?\n"
                + "Esto incrementará automáticamente el stock en el módulo de Inventario.",
                chkCosto
        };
        int res = JOptionPane.showConfirmDialog(this, msg, "Recepción de Mercadería", JOptionPane.YES_NO_OPTION);
        if (res == JOptionPane.YES_OPTION) {
            try {
                service.recibirOrdenCompra(c.getId(), chkCosto.isSelected());
                cargarCompras();
                EstilosUI.mostrarInfo(this, "Mercadería recibida. El stock y el Kárdex fueron actualizados.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void anularSeleccionada() {
        int row = tblCompras.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una orden de compra."); return; }
        Compra c = comprasActuales.get(row);
        String motivo = JOptionPane.showInputDialog(this, "Ingrese el motivo de anulación para " + c.getNumeroOrden() + ":");
        if (motivo != null) {
            try {
                service.anularOrdenCompra(c.getId(), motivo);
                cargarCompras();
                EstilosUI.mostrarInfo(this, "Orden anulada correctamente.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void verDetalleCompra() {
        int row = tblCompras.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una orden de compra."); return; }
        try {
            Compra c = service.buscarCompraCompleta(comprasActuales.get(row).getId());
            StringBuilder sb = new StringBuilder();
            sb.append("Orden: ").append(c.getNumeroOrden()).append("  |  Estado: ").append(c.getEstado()).append("\n");
            sb.append("Proveedor: ").append(c.getProveedorNombre()).append("\n");
            sb.append("Emisión: ").append(c.getFechaEmision()).append("\n");
            if (c.getFechaRecepcion() != null) sb.append("Recepción: ").append(c.getFechaRecepcion()).append("\n");
            if (c.getMotivoAnulacion() != null) sb.append("Motivo anulación: ").append(c.getMotivoAnulacion()).append("\n");
            sb.append("\n--- DETALLE DE PRODUCTOS ---\n");
            for (DetalleCompra d : c.getDetalles()) {
                sb.append(String.format("• %s - %s | Cant: %d | Costo: %s | Sub: %s\n",
                        d.getProductoSKU(), d.getProductoNombre(), d.getCantidad(),
                        ValidadorUtil.formatoMoneda(d.getCostoUnitario()),
                        ValidadorUtil.formatoMoneda(d.getSubtotal())));
            }
            sb.append("\nTotal: ").append(ValidadorUtil.formatoMoneda(c.getTotal()));
            JOptionPane.showMessageDialog(this, sb.toString(), "Detalle de Orden de Compra", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }
}
