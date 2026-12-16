package com.fenix.gui;

import com.fenix.dp.Cliente;
import com.fenix.dp.DetalleVenta;
import com.fenix.dp.Factura;
import com.fenix.dp.Producto;
import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.dp.Venta;
import com.fenix.util.EstilosUI;
import com.fenix.util.ValidadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

/**
 * Módulo de Ventas (RF-VEN-01 a RF-VEN-07):
 * Punto de Venta (POS) con validación de stock en tiempo real y N° de serie opcional,
 * Historial / Devoluciones con reverso de stock y CRUD de Clientes.
 */
public class VentasPanel extends JPanel {
    private final SistemaFenixService service;
    private final boolean puedeVender;
    private final boolean puedeAnular;

    // Tab POS
    private final JComboBox<Cliente> cmbCliente = new JComboBox<>();
    private final JComboBox<Producto> cmbProducto = new JComboBox<>();
    private final JTextField txtCantidad = new JTextField("1", 5);
    private final JTextField txtSerie = new JTextField("", 14);
    private final JTextField txtDescuento = new JTextField("0.00", 6);
    private final List<DetalleVenta> carrito = new ArrayList<>();
    private final DefaultTableModel modelCarrito;
    private final JTable tblCarrito;
    private final JLabel lblResumen = new JLabel("Subtotal IVA: $ 0.00  |  Sub. 0%: $ 0.00  |  IVA: $ 0.00  |  TOTAL: $ 0.00");

    // Tab Historial
    private final JComboBox<String> cmbEstadoVenta = new JComboBox<>(new String[]{"TODOS", "CONFIRMADA", "ANULADA"});
    private final JTextField txtBuscarVenta = new JTextField(18);
    private final DefaultTableModel modelVentas;
    private final JTable tblVentas;
    private final JLabel lblTotalPeriodo = new JLabel("Total Ventas Confirmadas: $ 0.00");
    private List<Venta> ventasActuales;

    // Tab Clientes
    private final DefaultTableModel modelClientes;
    private final JTable tblClientes;
    private List<Cliente> clientesActuales;

    public VentasPanel(SistemaFenixService service) {
        this.service = service;
        this.puedeVender = service.tienePermiso(RolUsuario.VENDEDOR);
        this.puedeAnular = service.tienePermiso(RolUsuario.VENDEDOR, RolUsuario.FACTURADOR);

        setLayout(new BorderLayout(12, 12));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTit = new JLabel("Módulo de Ventas — Punto de Venta, Historial y Clientes");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        add(lblTit, BorderLayout.NORTH);

        modelCarrito = new DefaultTableModel(new String[]{
                "SKU", "Producto Electrónico", "N° Serie", "Garantía", "Cant.", "P. Unit.", "Desc.", "IVA", "Subtotal"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblCarrito = new JTable(modelCarrito);
        EstilosUI.estilizarTabla(tblCarrito);

        modelVentas = new DefaultTableModel(new String[]{
                "N° Venta", "Fecha", "Cliente", "Vendedor", "Sub. IVA", "IVA", "Desc.", "Total", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblVentas = new JTable(modelVentas);
        EstilosUI.estilizarTabla(tblVentas);

        modelClientes = new DefaultTableModel(new String[]{
                "Tipo ID", "Identificación", "Nombre / Razón Social", "Dirección", "Teléfono", "Correo", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblClientes = new JTable(modelClientes);
        EstilosUI.estilizarTabla(tblClientes);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstilosUI.FUENTE_NEGRITA);
        if (puedeVender) {
            tabs.addTab("Nueva Venta (POS)", construirTabPOS());
        }
        tabs.addTab("Historial y Reportes", construirTabHistorial());
        tabs.addTab("Clientes", construirTabClientes());
        add(tabs, BorderLayout.CENTER);
    }

    private JPanel construirTabPOS() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel form = new JPanel(new GridLayout(2, 1, 6, 6));
        form.setOpaque(false);

        JPanel f1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        f1.setOpaque(false);
        f1.add(new JLabel("Cliente:"));
        cmbCliente.setPreferredSize(new Dimension(320, 28));
        f1.add(cmbCliente);
        JButton btnNuevoCli = EstilosUI.crearBoton("+ Cliente Rápido", EstilosUI.PRIMARIO);
        btnNuevoCli.addActionListener(e -> abrirDialogoCliente(null));
        f1.add(btnNuevoCli);

        JPanel f2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        f2.setOpaque(false);
        f2.add(new JLabel("Producto:"));
        cmbProducto.setPreferredSize(new Dimension(330, 28));
        f2.add(cmbProducto);
        f2.add(new JLabel("Cant:"));
        f2.add(txtCantidad);
        f2.add(new JLabel("N° Serie (opc.):"));
        f2.add(txtSerie);
        f2.add(new JLabel("Desc ($):"));
        f2.add(txtDescuento);
        JButton btnAdd = EstilosUI.crearBoton("+ Agregar", EstilosUI.PRIMARIO_CLARO);
        btnAdd.addActionListener(e -> agregarAlCarrito());
        f2.add(btnAdd);

        form.add(f1);
        form.add(f2);

        JPanel footer = new JPanel(new BorderLayout(10, 8));
        footer.setOpaque(false);
        lblResumen.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblResumen.setForeground(EstilosUI.PRIMARIO);
        footer.add(lblResumen, BorderLayout.WEST);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btns.setOpaque(false);
        JButton btnQuitar = EstilosUI.crearBoton("Quitar Ítem", EstilosUI.PELIGRO);
        btnQuitar.addActionListener(e -> {
            int row = tblCarrito.getSelectedRow();
            if (row >= 0) {
                carrito.remove(row);
                modelCarrito.removeRow(row);
                recalcularCarrito();
            }
        });
        JButton btnLimpiar = EstilosUI.crearBoton("Vaciar", EstilosUI.TEXTO_SUAVE);
        btnLimpiar.addActionListener(e -> {
            carrito.clear();
            modelCarrito.setRowCount(0);
            recalcularCarrito();
        });
        JButton btnConfirmar = EstilosUI.crearBoton("Confirmar Venta y Emitir Factura", EstilosUI.EXITO);
        btnConfirmar.addActionListener(e -> confirmarVenta());
        btns.add(btnQuitar);
        btns.add(btnLimpiar);
        btns.add(btnConfirmar);
        footer.add(btns, BorderLayout.EAST);

        p.add(form, BorderLayout.NORTH);
        p.add(new JScrollPane(tblCarrito), BorderLayout.CENTER);
        p.add(footer, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirTabHistorial() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Buscar (Venta/Cliente/Vendedor):"));
        filtros.add(txtBuscarVenta);
        filtros.add(new JLabel("Estado:"));
        filtros.add(cmbEstadoVenta);
        JButton btnBuscar = EstilosUI.crearBoton("Filtrar", EstilosUI.PRIMARIO_CLARO);
        btnBuscar.addActionListener(e -> cargarVentas());
        filtros.add(btnBuscar);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        JButton btnVer = EstilosUI.crearBoton("Ver Detalle", EstilosUI.PRIMARIO);
        btnVer.addActionListener(e -> verDetalleVenta());
        acciones.add(btnVer);
        if (puedeAnular) {
            JButton btnAnular = EstilosUI.crearBoton("Anular / Devolver Venta (+Stock)", EstilosUI.PELIGRO);
            btnAnular.addActionListener(e -> anularVentaSeleccionada());
            acciones.add(btnAnular);
        }

        JPanel north = new JPanel(new BorderLayout());
        north.setOpaque(false);
        north.add(filtros, BorderLayout.NORTH);
        north.add(acciones, BorderLayout.SOUTH);

        lblTotalPeriodo.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblTotalPeriodo.setForeground(EstilosUI.EXITO);

        p.add(north, BorderLayout.NORTH);
        p.add(new JScrollPane(tblVentas), BorderLayout.CENTER);
        p.add(lblTotalPeriodo, BorderLayout.SOUTH);
        return p;
    }

    private JPanel construirTabClientes() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.setOpaque(false);
        if (puedeAnular) {
            JButton btnNuevo = EstilosUI.crearBoton("+ Nuevo Cliente", EstilosUI.EXITO);
            btnNuevo.addActionListener(e -> abrirDialogoCliente(null));
            JButton btnEditar = EstilosUI.crearBoton("Editar Cliente", EstilosUI.PRIMARIO);
            btnEditar.addActionListener(e -> {
                int row = tblClientes.getSelectedRow();
                if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione un cliente."); return; }
                abrirDialogoCliente(clientesActuales.get(row));
            });
            top.add(btnNuevo);
            top.add(btnEditar);
        }
        p.add(top, BorderLayout.NORTH);
        p.add(new JScrollPane(tblClientes), BorderLayout.CENTER);
        return p;
    }

    public void refrescar() {
        cargarClientes();
        cargarCombosPos();
        cargarVentas();
        recalcularCarrito();
    }

    private void cargarCombosPos() {
        try {
            cmbCliente.removeAllItems();
            for (Cliente c : service.listarClientes(true)) cmbCliente.addItem(c);
            cmbProducto.removeAllItems();
            for (Producto pr : service.buscarProductos(null, null, true, false)) cmbProducto.addItem(pr);
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarClientes() {
        try {
            clientesActuales = service.listarClientes(false);
            modelClientes.setRowCount(0);
            for (Cliente c : clientesActuales) {
                modelClientes.addRow(new Object[]{
                        c.getTipoIdentificacion(), c.getIdentificacion(), c.getNombreRazonSocial(),
                        c.getDireccion(), c.getTelefono(), c.getCorreo(), c.isActivo() ? "Activo" : "Inactivo"
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void cargarVentas() {
        try {
            ventasActuales = service.listarVentas((String) cmbEstadoVenta.getSelectedItem(), txtBuscarVenta.getText());
            modelVentas.setRowCount(0);
            double sumaConfirmadas = 0.0;
            for (Venta v : ventasActuales) {
                if ("CONFIRMADA".equals(v.getEstado())) sumaConfirmadas += v.getTotal();
                modelVentas.addRow(new Object[]{
                        v.getNumeroVenta(), v.getFecha(),
                        v.getClienteIdentificacion() + " - " + v.getClienteNombre(),
                        v.getUsuarioNombre(),
                        ValidadorUtil.formatoMoneda(v.getSubtotalGravado()),
                        ValidadorUtil.formatoMoneda(v.getImpuesto()),
                        ValidadorUtil.formatoMoneda(v.getDescuento()),
                        ValidadorUtil.formatoMoneda(v.getTotal()),
                        v.getEstado()
                });
            }
            lblTotalPeriodo.setText("Total Ventas Confirmadas en vista: " + ValidadorUtil.formatoMoneda(sumaConfirmadas));
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void agregarAlCarrito() {
        try {
            Producto p = (Producto) cmbProducto.getSelectedItem();
            if (p == null) { EstilosUI.mostrarError(this, "Seleccione un producto."); return; }
            int cant = Integer.parseInt(txtCantidad.getText().trim());
            double desc = Double.parseDouble(txtDescuento.getText().trim());
            if (cant <= 0) throw new IllegalArgumentException("La cantidad debe ser mayor a cero.");
            if (desc < 0) throw new IllegalArgumentException("El descuento no puede ser negativo.");

            // Validación en tiempo real de stock acumulado en carrito (RF-VEN-03)
            int yaEnCarrito = 0;
            for (DetalleVenta d : carrito) {
                if (d.getProductoId() == p.getId()) yaEnCarrito += d.getCantidad();
            }
            if (yaEnCarrito + cant > p.getStockActual()) {
                throw new IllegalStateException("Stock insuficiente para " + p.getNombre()
                        + ". Stock disponible: " + p.getStockActual() + ", en carrito: " + yaEnCarrito);
            }

            DetalleVenta det = new DetalleVenta(p, cant, txtSerie.getText(), desc);
            if (det.getSubtotal() < 0) {
                throw new IllegalArgumentException("El descuento no puede superar el subtotal de la línea.");
            }
            carrito.add(det);
            modelCarrito.addRow(new Object[]{
                    det.getProductoSKU(),
                    det.getProductoNombre() + " (" + det.getProductoMarca() + " " + det.getProductoModelo() + ")",
                    det.getNumeroSerie().isEmpty() ? "-" : det.getNumeroSerie(),
                    det.getMesesGarantia() + "m",
                    det.getCantidad(),
                    ValidadorUtil.formatoMoneda(det.getPrecioUnitario()),
                    ValidadorUtil.formatoMoneda(det.getDescuentoLinea()),
                    det.isGravaIVA() ? "Sí" : "0%",
                    ValidadorUtil.formatoMoneda(det.getSubtotal())
            });
            txtCantidad.setText("1");
            txtSerie.setText("");
            txtDescuento.setText("0.00");
            recalcularCarrito();
        } catch (NumberFormatException nfe) {
            EstilosUI.mostrarError(this, "Cantidad y descuento deben ser valores numéricos válidos.");
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void recalcularCarrito() {
        try {
            double ivaPct = service.obtenerPorcentajeIva();
            double subIva = 0, subCero = 0;
            for (DetalleVenta d : carrito) {
                if (d.isGravaIVA()) subIva += d.getSubtotal();
                else subCero += d.getSubtotal();
            }
            subIva = ValidadorUtil.redondear(subIva);
            subCero = ValidadorUtil.redondear(subCero);
            double iva = ValidadorUtil.redondear(subIva * ivaPct / 100.0);
            double total = ValidadorUtil.redondear(subIva + subCero + iva);
            lblResumen.setText("Sub. IVA: " + ValidadorUtil.formatoMoneda(subIva)
                    + "  |  Sub. 0%: " + ValidadorUtil.formatoMoneda(subCero)
                    + "  |  IVA (" + ivaPct + "%): " + ValidadorUtil.formatoMoneda(iva)
                    + "  |  TOTAL: " + ValidadorUtil.formatoMoneda(total));
        } catch (Exception ignored) {}
    }

    private void confirmarVenta() {
        if (carrito.isEmpty()) {
            EstilosUI.mostrarError(this, "Agregue al menos un producto al carrito.");
            return;
        }
        Cliente cli = (Cliente) cmbCliente.getSelectedItem();
        if (cli == null) {
            EstilosUI.mostrarError(this, "Seleccione un cliente.");
            return;
        }
        try {
            Factura fac = service.confirmarVentaYFacturar(cli.getId(), carrito);
            carrito.clear();
            modelCarrito.setRowCount(0);
            refrescar();

            int op = JOptionPane.showConfirmDialog(this,
                    "¡Venta confirmada y stock descontado!\n"
                    + "Factura generada: " + fac.getNumeroSecuencial() + "\n"
                    + "Total a pagar: " + ValidadorUtil.formatoMoneda(fac.getTotal()) + "\n\n"
                    + "¿Desea exportar el PDF de la factura ahora?",
                    "Venta Confirmada", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                File dir = new File("facturas_pdf");
                File pdf = service.exportarFacturaPdf(fac.getId(), new File(dir, "Factura_" + fac.getNumeroSecuencial() + ".pdf"));
                EstilosUI.mostrarInfo(this, "PDF generado en:\n" + pdf.getAbsolutePath());
                if (Desktop.isDesktopSupported()) {
                    try { Desktop.getDesktop().open(pdf); } catch (Exception ignored) {}
                }
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void verDetalleVenta() {
        int row = tblVentas.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una venta."); return; }
        try {
            Venta v = service.buscarVentaCompleta(ventasActuales.get(row).getId());
            StringBuilder sb = new StringBuilder();
            sb.append("Venta: ").append(v.getNumeroVenta()).append("  |  Estado: ").append(v.getEstado()).append("\n");
            sb.append("Fecha: ").append(v.getFecha()).append("\n");
            sb.append("Cliente: ").append(v.getClienteNombre()).append(" (").append(v.getClienteIdentificacion()).append(")\n");
            sb.append("Vendedor: ").append(v.getUsuarioNombre()).append("\n");
            if (v.getMotivoAnulacion() != null) sb.append("Motivo anulación: ").append(v.getMotivoAnulacion()).append("\n");
            sb.append("\n--- PRODUCTOS VENDIDOS ---\n");
            for (DetalleVenta d : v.getDetalles()) {
                sb.append(String.format("• %s - %s (%s %s) | Cant: %d | Serie: %s | Gar: %dm | Sub: %s\n",
                        d.getProductoSKU(), d.getProductoNombre(), d.getProductoMarca(), d.getProductoModelo(),
                        d.getCantidad(), d.getNumeroSerie().isEmpty() ? "N/A" : d.getNumeroSerie(),
                        d.getMesesGarantia(), ValidadorUtil.formatoMoneda(d.getSubtotal())));
            }
            sb.append("\nTOTAL: ").append(ValidadorUtil.formatoMoneda(v.getTotal()));
            JOptionPane.showMessageDialog(this, sb.toString(), "Detalle de Venta", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void anularVentaSeleccionada() {
        int row = tblVentas.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una venta confirmada."); return; }
        Venta v = ventasActuales.get(row);
        String motivo = JOptionPane.showInputDialog(this,
                "Motivo de anulación/devolución para " + v.getNumeroVenta() + "\n(Se revertirá el stock y se anulará la factura):");
        if (motivo != null) {
            try {
                service.anularVentaYDevolverStock(v.getId(), motivo);
                refrescar();
                EstilosUI.mostrarInfo(this, "Venta anulada, existencias devueltas al inventario y factura anulada.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void abrirDialogoCliente(Cliente existente) {
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"CEDULA", "RUC", "PASAPORTE", "CONSUMIDOR_FINAL"});
        if (existente != null) cmbTipo.setSelectedItem(existente.getTipoIdentificacion());
        JTextField txtIdent = new JTextField(existente != null ? existente.getIdentificacion() : "", 20);
        JTextField txtNom = new JTextField(existente != null ? existente.getNombreRazonSocial() : "", 20);
        JTextField txtDir = new JTextField(existente != null ? existente.getDireccion() : "", 20);
        JTextField txtTel = new JTextField(existente != null ? existente.getTelefono() : "", 20);
        JTextField txtCor = new JTextField(existente != null ? existente.getCorreo() : "", 20);
        JCheckBox chkAct = new JCheckBox("Activo", existente == null || existente.isActivo());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        panel.add(new JLabel("Tipo Identificación:")); panel.add(cmbTipo);
        panel.add(new JLabel("Identificación:*")); panel.add(txtIdent);
        panel.add(new JLabel("Nombre / Razón Social:*")); panel.add(txtNom);
        panel.add(new JLabel("Dirección:")); panel.add(txtDir);
        panel.add(new JLabel("Teléfono:")); panel.add(txtTel);
        panel.add(new JLabel("Correo:")); panel.add(txtCor);
        panel.add(new JLabel("Estado:")); panel.add(chkAct);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existente == null ? "Nuevo Cliente" : "Editar Cliente", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Cliente c = existente != null ? existente : new Cliente();
                c.setTipoIdentificacion((String) cmbTipo.getSelectedItem());
                c.setIdentificacion(txtIdent.getText());
                c.setNombreRazonSocial(txtNom.getText());
                c.setDireccion(txtDir.getText());
                c.setTelefono(txtTel.getText());
                c.setCorreo(txtCor.getText());
                c.setActivo(chkAct.isSelected());
                service.guardarCliente(c);
                refrescar();
                EstilosUI.mostrarInfo(this, "Cliente guardado correctamente.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }
}
