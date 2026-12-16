package com.fenix.gui;

import com.fenix.dp.Compra;
import com.fenix.dp.Factura;
import com.fenix.dp.MovimientoInventario;
import com.fenix.dp.Producto;
import com.fenix.dp.SistemaFenixService;
import com.fenix.dp.Venta;
import com.fenix.util.EstilosUI;
import com.fenix.util.ValidadorUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {
    private final SistemaFenixService service;

    private final JLabel lblTotalProductos = new JLabel("0");
    private final JLabel lblStockBajo = new JLabel("0");
    private final JLabel lblTotalVentas = new JLabel("$ 0.00");
    private final JLabel lblFacturasPendientes = new JLabel("0");
    private final JLabel lblComprasEmitidas = new JLabel("0");

    private final DefaultTableModel modelAlertas;
    private final DefaultTableModel modelMovimientos;

    public DashboardPanel(SistemaFenixService service) {
        this.service = service;
        setLayout(new BorderLayout(16, 16));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(18, 20, 18, 20));

        // Título superior
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        JLabel lblTit = new JLabel("Panel de Control — Sistema Comercial Fénix");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        JButton btnRefrescar = EstilosUI.crearBoton("Actualizar", EstilosUI.PRIMARIO_CLARO);
        btnRefrescar.addActionListener(e -> refrescar());
        top.add(lblTit, BorderLayout.WEST);
        top.add(btnRefrescar, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        // KPIs
        JPanel kpiGrid = new JPanel(new GridLayout(1, 5, 12, 12));
        kpiGrid.setOpaque(false);
        kpiGrid.add(EstilosUI.crearTarjetaKpi("PRODUCTOS ACTIVOS", lblTotalProductos, EstilosUI.PRIMARIO_CLARO));
        kpiGrid.add(EstilosUI.crearTarjetaKpi("ALERTAS STOCK MÍNIMO", lblStockBajo, EstilosUI.PELIGRO));
        kpiGrid.add(EstilosUI.crearTarjetaKpi("VENTAS CONFIRMADAS", lblTotalVentas, EstilosUI.EXITO));
        kpiGrid.add(EstilosUI.crearTarjetaKpi("FACTURAS PEND. PAGO", lblFacturasPendientes, EstilosUI.ALERTA));
        kpiGrid.add(EstilosUI.crearTarjetaKpi("ÓRDENES COMPRA PEND.", lblComprasEmitidas, new Color(125, 60, 152)));

        // Tablas inferiores
        modelAlertas = new DefaultTableModel(
                new String[]{"SKU", "Producto Electrónico", "Marca / Modelo", "Stock Actual", "Stock Mínimo"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblAlertas = new JTable(modelAlertas);
        EstilosUI.estilizarTabla(tblAlertas);

        modelMovimientos = new DefaultTableModel(
                new String[]{"Fecha", "SKU", "Producto", "Tipo", "Cant.", "Post.", "Doc.", "Usuario"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tblMovs = new JTable(modelMovimientos);
        EstilosUI.estilizarTabla(tblMovs);

        JPanel pnlAlertas = crearSeccion("Alertas de Stock Mínimo (RF-INV-07)", new JScrollPane(tblAlertas));
        JPanel pnlMovs = crearSeccion("Últimos Movimientos de Inventario (Kárdex)", new JScrollPane(tblMovs));

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, pnlAlertas, pnlMovs);
        split.setResizeWeight(0.45);
        split.setBorder(null);
        split.setOpaque(false);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(kpiGrid, BorderLayout.NORTH);
        centro.add(split, BorderLayout.CENTER);

        add(centro, BorderLayout.CENTER);
    }

    private JPanel crearSeccion(String titulo, Component contenido) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE),
                new EmptyBorder(12, 14, 12, 14)
        ));
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(EstilosUI.FUENTE_SUBTITULO);
        lbl.setForeground(EstilosUI.PRIMARIO);
        p.add(lbl, BorderLayout.NORTH);
        p.add(contenido, BorderLayout.CENTER);
        return p;
    }

    public void refrescar() {
        try {
            List<Producto> activos = service.buscarProductos(null, null, true, false);
            List<Producto> bajos = service.buscarProductos(null, null, true, true);
            List<Venta> ventas = service.listarVentas("CONFIRMADA", null);
            List<Factura> facEmitidas = service.listarFacturas("EMITIDA", null);
            List<Compra> compEmitidas = service.listarCompras("EMITIDA", null);
            List<MovimientoInventario> movs = service.listarKardex(null, 20);

            double sumaVentas = 0.0;
            for (Venta v : ventas) sumaVentas += v.getTotal();

            lblTotalProductos.setText(String.valueOf(activos.size()));
            lblStockBajo.setText(String.valueOf(bajos.size()));
            lblStockBajo.setForeground(bajos.isEmpty() ? EstilosUI.EXITO : EstilosUI.PELIGRO);
            lblTotalVentas.setText(ValidadorUtil.formatoMoneda(sumaVentas));
            lblFacturasPendientes.setText(String.valueOf(facEmitidas.size()));
            lblComprasEmitidas.setText(String.valueOf(compEmitidas.size()));

            modelAlertas.setRowCount(0);
            for (Producto p : bajos) {
                modelAlertas.addRow(new Object[]{
                        p.getCodigoSKU(), p.getNombre(), p.getMarca() + " " + p.getModelo(),
                        p.getStockActual(), p.getStockMinimo()
                });
            }

            modelMovimientos.setRowCount(0);
            for (MovimientoInventario m : movs) {
                modelMovimientos.addRow(new Object[]{
                        m.getFecha(), m.getProductoSKU(), m.getProductoNombre(),
                        m.getTipoMovimiento(), m.getCantidad(), m.getStockPosterior(),
                        m.getDocumentoOrigen(), m.getUsuarioNombre()
                });
            }
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, "Error actualizando dashboard: " + ex.getMessage());
        }
    }
}
