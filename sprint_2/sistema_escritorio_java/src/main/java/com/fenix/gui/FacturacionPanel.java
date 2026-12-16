package com.fenix.gui;

import com.fenix.dp.DetalleVenta;
import com.fenix.dp.Factura;
import com.fenix.dp.Pago;
import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.util.EstilosUI;
import com.fenix.util.ValidadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

/**
 * Módulo de Facturación (RF-FAC-01 a RF-FAC-05):
 * Búsqueda de facturas, registro de pagos únicos/mixtos, exportación PDF y anulación con trazabilidad.
 */
public class FacturacionPanel extends JPanel {
    private final SistemaFenixService service;
    private final boolean puedeCobrar;
    private final boolean puedeAnular;

    private final JComboBox<String> cmbEstado = new JComboBox<>(new String[]{"TODOS", "EMITIDA", "PAGADA", "ANULADA"});
    private final JTextField txtBuscar = new JTextField(20);
    private final DefaultTableModel modelFacturas;
    private final JTable tblFacturas;
    private List<Factura> facturasActuales;

    private final JTextArea txtVistaComprobante = new JTextArea();

    public FacturacionPanel(SistemaFenixService service) {
        this.service = service;
        this.puedeCobrar = service.tienePermiso(RolUsuario.FACTURADOR, RolUsuario.VENDEDOR);
        this.puedeAnular = service.tienePermiso(RolUsuario.FACTURADOR);

        setLayout(new BorderLayout(12, 12));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTit = new JLabel("Módulo de Facturación — Comprobantes, Pagos y PDF");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        add(lblTit, BorderLayout.NORTH);

        modelFacturas = new DefaultTableModel(new String[]{
                "N° Secuencial", "Fecha Emisión", "Ref. Venta", "Cliente", "Total", "Pagado", "Saldo", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblFacturas = new JTable(modelFacturas);
        EstilosUI.estilizarTabla(tblFacturas);
        tblFacturas.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) mostrarComprobanteSeleccionado();
        });

        JPanel panelTabla = new JPanel(new BorderLayout(8, 8));
        panelTabla.setBackground(Color.WHITE);
        panelTabla.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filtros.setOpaque(false);
        filtros.add(new JLabel("Buscar (Secuencial / Cliente / ID):"));
        filtros.add(txtBuscar);
        filtros.add(new JLabel("Estado:"));
        filtros.add(cmbEstado);
        JButton btnFiltrar = EstilosUI.crearBoton("Buscar", EstilosUI.PRIMARIO_CLARO);
        btnFiltrar.addActionListener(e -> refrescar());
        filtros.add(btnFiltrar);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        acciones.setOpaque(false);
        if (puedeCobrar) {
            JButton btnPago = EstilosUI.crearBoton("+ Registrar Pago", EstilosUI.EXITO);
            btnPago.addActionListener(e -> registrarPagoSeleccionada());
            acciones.add(btnPago);

            JButton btnPdf = EstilosUI.crearBoton("Exportar / Imprimir PDF", EstilosUI.PRIMARIO);
            btnPdf.addActionListener(e -> exportarPdfSeleccionada());
            acciones.add(btnPdf);
        }
        if (puedeAnular) {
            JButton btnAnular = EstilosUI.crearBoton("Anular Factura", EstilosUI.PELIGRO);
            btnAnular.addActionListener(e -> anularSeleccionada());
            acciones.add(btnAnular);
        }

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(filtros, BorderLayout.NORTH);
        top.add(acciones, BorderLayout.SOUTH);

        panelTabla.add(top, BorderLayout.NORTH);
        panelTabla.add(new JScrollPane(tblFacturas), BorderLayout.CENTER);

        // Panel derecho: vista previa del comprobante
        txtVistaComprobante.setEditable(false);
        txtVistaComprobante.setFont(new Font("Consolas", Font.PLAIN, 12));
        txtVistaComprobante.setBorder(new EmptyBorder(10, 12, 10, 12));
        txtVistaComprobante.setText("Seleccione una factura para visualizar su desglose, garantías y pagos...");

        JPanel panelPreview = new JPanel(new BorderLayout(6, 6));
        panelPreview.setBackground(Color.WHITE);
        panelPreview.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE),
                new EmptyBorder(12, 12, 12, 12)
        ));
        JLabel lblPrev = new JLabel("Vista Previa del Comprobante");
        lblPrev.setFont(EstilosUI.FUENTE_SUBTITULO);
        lblPrev.setForeground(EstilosUI.PRIMARIO);
        panelPreview.add(lblPrev, BorderLayout.NORTH);
        panelPreview.add(new JScrollPane(txtVistaComprobante), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelTabla, panelPreview);
        split.setResizeWeight(0.62);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);
    }

    public void refrescar() {
        try {
            facturasActuales = service.listarFacturas((String) cmbEstado.getSelectedItem(), txtBuscar.getText());
            modelFacturas.setRowCount(0);
            for (Factura f : facturasActuales) {
                modelFacturas.addRow(new Object[]{
                        f.getNumeroSecuencial(), f.getFechaEmision(), f.getNumeroVenta(),
                        f.getClienteIdentificacion() + " - " + f.getClienteNombre(),
                        ValidadorUtil.formatoMoneda(f.getTotal()),
                        ValidadorUtil.formatoMoneda(f.getTotalPagado()),
                        ValidadorUtil.formatoMoneda(f.getSaldoPendiente()),
                        f.getEstado()
                });
            }
            if (!facturasActuales.isEmpty()) {
                tblFacturas.setRowSelectionInterval(0, 0);
            } else {
                txtVistaComprobante.setText("No existen facturas con el filtro actual.");
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void mostrarComprobanteSeleccionado() {
        int row = tblFacturas.getSelectedRow();
        if (row < 0 || facturasActuales == null || row >= facturasActuales.size()) return;
        try {
            Factura f = service.buscarFacturaCompleta(facturasActuales.get(row).getId());
            StringBuilder sb = new StringBuilder();
            sb.append("==================================================\n");
            sb.append("           SISTEMA COMERCIAL FÉNIX                \n");
            sb.append("        Productos Electrónicos - Quito            \n");
            sb.append("==================================================\n");
            sb.append("FACTURA N°: ").append(f.getNumeroSecuencial()).append("\n");
            sb.append("ESTADO:     ").append(f.getEstado()).append("\n");
            sb.append("EMISIÓN:    ").append(f.getFechaEmision()).append("\n");
            sb.append("REF. VENTA: ").append(f.getNumeroVenta()).append("\n");
            sb.append("EMITIDA POR:").append(f.getUsuarioNombre()).append("\n");
            if (ValidadorUtil.esNoVacio(f.getMotivoAnulacion())) {
                sb.append("MOTIVO ANUL:").append(f.getMotivoAnulacion()).append("\n");
            }
            sb.append("--------------------------------------------------\n");
            sb.append("CLIENTE:    ").append(f.getClienteNombre()).append("\n");
            sb.append("ID/RUC:     ").append(f.getClienteIdentificacion()).append("\n");
            sb.append("DIRECCIÓN:  ").append(f.getClienteDireccion()).append("\n");
            sb.append("--------------------------------------------------\n");
            sb.append("DETALLE DE PRODUCTOS ELECTRÓNICOS:\n");
            for (DetalleVenta d : f.getDetalles()) {
                sb.append(String.format("• [%s] %s (%s %s)\n",
                        d.getProductoSKU(), d.getProductoNombre(), d.getProductoMarca(), d.getProductoModelo()));
                sb.append(String.format("  Cant:%d x %s | Desc:%s | Sub:%s\n",
                        d.getCantidad(), ValidadorUtil.formatoMoneda(d.getPrecioUnitario()),
                        ValidadorUtil.formatoMoneda(d.getDescuentoLinea()),
                        ValidadorUtil.formatoMoneda(d.getSubtotal())));
                sb.append(String.format("  Serie: %s | Garantía: %d meses\n",
                        d.getNumeroSerie().isEmpty() ? "N/A" : d.getNumeroSerie(), d.getMesesGarantia()));
            }
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("Subtotal Gravado IVA:  %s\n", ValidadorUtil.formatoMoneda(f.getSubtotalGravado())));
            sb.append(String.format("Subtotal Tarifa 0%%:    %s\n", ValidadorUtil.formatoMoneda(f.getSubtotalCero())));
            sb.append(String.format("Descuento Total:       %s\n", ValidadorUtil.formatoMoneda(f.getDescuentoTotal())));
            sb.append(String.format("IVA (%.0f%%):             %s\n", f.getIvaPorcentaje(), ValidadorUtil.formatoMoneda(f.getIva())));
            sb.append(String.format("TOTAL A PAGAR:         %s\n", ValidadorUtil.formatoMoneda(f.getTotal())));
            sb.append("--------------------------------------------------\n");
            sb.append("PAGOS REGISTRADOS:\n");
            if (f.getPagos().isEmpty()) {
                sb.append("  (Sin pagos registrados)\n");
            } else {
                for (Pago p : f.getPagos()) {
                    sb.append(String.format("  • %s | %s | %s | Ref: %s\n",
                            p.getFechaPago(), p.getFormaPago(), ValidadorUtil.formatoMoneda(p.getMonto()),
                            p.getReferencia().isEmpty() ? "-" : p.getReferencia()));
                }
            }
            sb.append(String.format("PAGADO: %s  |  SALDO PENDIENTE: %s\n",
                    ValidadorUtil.formatoMoneda(f.getTotalPagado()),
                    ValidadorUtil.formatoMoneda(f.getSaldoPendiente())));
            txtVistaComprobante.setText(sb.toString());
            txtVistaComprobante.setCaretPosition(0);
        } catch (Exception ex) {
            txtVistaComprobante.setText("Error cargando detalle: " + ex.getMessage());
        }
    }

    private void registrarPagoSeleccionada() {
        int row = tblFacturas.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una factura."); return; }
        Factura f = facturasActuales.get(row);

        JComboBox<String> cmbForma = new JComboBox<>(new String[]{
                "EFECTIVO", "TRANSFERENCIA", "TARJETA_CREDITO", "TARJETA_DEBITO"
        });
        JTextField txtMonto = new JTextField(String.format(java.util.Locale.US, "%.2f", f.getSaldoPendiente()), 12);
        JTextField txtRef = new JTextField("", 18);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.add(new JLabel("Factura:")); panel.add(new JLabel(f.getNumeroSecuencial()));
        panel.add(new JLabel("Saldo Pendiente:")); panel.add(new JLabel(ValidadorUtil.formatoMoneda(f.getSaldoPendiente())));
        panel.add(new JLabel("Forma de Pago:")); panel.add(cmbForma);
        panel.add(new JLabel("Monto a Pagar ($):")); panel.add(txtMonto);
        panel.add(new JLabel("Referencia / Comprobante:")); panel.add(txtRef);

        int res = JOptionPane.showConfirmDialog(this, panel, "Registrar Pago de Factura (RF-FAC-02)", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                double monto = Double.parseDouble(txtMonto.getText().trim());
                Factura act = service.registrarPagoFactura(f.getId(), (String) cmbForma.getSelectedItem(), monto, txtRef.getText());
                refrescar();
                EstilosUI.mostrarInfo(this, "Pago registrado. Estado actual de factura: " + act.getEstado()
                        + " (Saldo: " + ValidadorUtil.formatoMoneda(act.getSaldoPendiente()) + ")");
            } catch (NumberFormatException nfe) {
                EstilosUI.mostrarError(this, "Ingrese un monto numérico válido.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void exportarPdfSeleccionada() {
        int row = tblFacturas.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una factura."); return; }
        Factura f = facturasActuales.get(row);
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Factura_" + f.getNumeroSecuencial() + ".pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".pdf")) {
                    dest = new File(dest.getAbsolutePath() + ".pdf");
                }
                File generado = service.exportarFacturaPdf(f.getId(), dest);
                EstilosUI.mostrarInfo(this, "Factura PDF exportada exitosamente:\n" + generado.getAbsolutePath());
                if (Desktop.isDesktopSupported()) {
                    try { Desktop.getDesktop().open(generado); } catch (Exception ignored) {}
                }
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, "Error exportando PDF: " + ex.getMessage());
            }
        }
    }

    private void anularSeleccionada() {
        int row = tblFacturas.getSelectedRow();
        if (row < 0) { EstilosUI.mostrarInfo(this, "Seleccione una factura."); return; }
        Factura f = facturasActuales.get(row);
        String motivo = JOptionPane.showInputDialog(this,
                "Motivo obligatorio de anulación para factura " + f.getNumeroSecuencial() + ":");
        if (motivo != null) {
            try {
                service.anularFactura(f.getId(), motivo);
                refrescar();
                EstilosUI.mostrarInfo(this, "Factura marcada como ANULADA con trazabilidad.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }
}
