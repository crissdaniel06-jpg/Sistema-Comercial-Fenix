package com.fenix.gui;

import com.fenix.dp.FenixSupabaseService;
import com.fenix.dp.PerfilSesion;
import com.fenix.util.EstilosFenix;
import com.fenix.util.JsonUtil;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * Portal Cliente colorido y didáctico en Java Swing (NetBeans).
 * Permite a diego@gmail.com (o cualquier cliente registrado):
 * 1) Explorar el catálogo con fotos reales desde Supabase Storage,
 * 2) Armar su carrito con validación de stock y cálculo de IVA,
 * 3) Confirmar compra emitiendo factura automática,
 * 4) Pagar sus propias facturas y exportar el comprobante PDF,
 * 5) Actualizar su perfil personal.
 */
public class ClienteFrame extends JFrame {
    private final FenixSupabaseService service;
    private double ivaPct = 15.0;
    private List<Map<String, Object>> categorias = new ArrayList<>();
    private List<Map<String, Object>> productos = new ArrayList<>();
    private List<Map<String, Object>> misFacturas = new ArrayList<>();
    private final List<ItemCarrito> carrito = new ArrayList<>();

    private final JTextField txtBuscar = new JTextField(20);
    private final JComboBox<String> cmbCat = new JComboBox<>();
    private final JPanel gridProductos = new JPanel(new GridLayout(0, 3, 14, 14));

    private final DefaultTableModel modCarrito = new DefaultTableModel(new String[]{"Producto", "Cant.", "Subtotal"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblCarrito = new JTable(modCarrito);
    private final JLabel lblTotales = new JLabel("<html>Sub. IVA: $ 0.00<br>IVA (15%): $ 0.00<br><b>TOTAL: $ 0.00</b></html>");

    private final DefaultTableModel modFacturas = new DefaultTableModel(
            new String[]{"N° Factura", "Fecha", "Ref. Venta", "Total", "Pagado", "Saldo", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable tblFacturas = new JTable(modFacturas);

    private final JTextField pfNom = new JTextField(24);
    private final JTextField pfDir = new JTextField(24);
    private final JTextField pfTel = new JTextField(24);

    public ClienteFrame(FenixSupabaseService service) {
        this.service = service;
        PerfilSesion s = service.getSesionActual();
        setTitle("Tienda Electrónica Fénix — Portal Cliente (" + s.getCorreo() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);
        construirUI(s);
        cargarTodo();
    }

    private void construirUI(PerfilSesion s) {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstilosFenix.FONDO);

        // Barra superior degradada cyan → índigo → fucsia
        EstilosFenix.GradientPanel top = new EstilosFenix.GradientPanel(EstilosFenix.CYAN, EstilosFenix.FUCSIA);
        top.setLayout(new BorderLayout(12, 0));
        top.setBorder(new EmptyBorder(14, 22, 14, 22));

        JPanel izq = new JPanel(new GridLayout(2, 1));
        izq.setOpaque(false);
        JLabel t1 = new JLabel("FÉNIX TECH — Tienda de Productos Electrónicos");
        t1.setFont(EstilosFenix.FUENTE_TITULO);
        t1.setForeground(Color.WHITE);
        JLabel t2 = new JLabel("Bienvenido, " + s.getNombre() + " (" + s.getCorreo() + ")  •  Stock real desde Supabase");
        t2.setFont(EstilosFenix.FUENTE_PEQUENA);
        t2.setForeground(new Color(255, 255, 255, 235));
        izq.add(t1); izq.add(t2);

        JPanel der = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        der.setOpaque(false);
        if (s.esAdmin()) {
            JButton bVolver = EstilosFenix.boton("← Volver a Admin", EstilosFenix.NARANJA);
            bVolver.addActionListener(e -> { new AdminFrame(service).setVisible(true); dispose(); });
            der.add(bVolver);
        }
        JButton bRef = EstilosFenix.boton("Actualizar", EstilosFenix.INDIGO_OSCURO);
        bRef.addActionListener(e -> cargarTodo());
        JButton bSalir = EstilosFenix.boton("Cerrar Sesión", EstilosFenix.ROJO);
        bSalir.addActionListener(e -> {
            service.cerrarSesion();
            dispose();
            new PortalInicioFrame(service).setVisible(true);
        });
        der.add(bRef); der.add(bSalir);

        top.add(izq, BorderLayout.WEST);
        top.add(der, BorderLayout.EAST);
        root.add(top, BorderLayout.NORTH);

        // Pestañas principales didácticas
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(EstilosFenix.FUENTE_SUBTITULO);
        tabs.addTab("  Tienda y Carrito  ", construirTabTienda());
        tabs.addTab("  Mis Facturas y Pagos  ", construirTabFacturas());
        tabs.addTab("  Mi Perfil  ", construirTabPerfil(s));

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel construirTabTienda() {
        JPanel p = new JPanel(new BorderLayout(14, 14));
        p.setBackground(EstilosFenix.FONDO);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));

        p.add(EstilosFenix.bannerDidactico(
                "Paso 1: Elige tus equipos electrónicos   →   Paso 2: Revisa tu carrito   →   Paso 3: Confirma compra y recibe tu factura",
                "Todas las fotos son cargadas por el Administrador en Supabase Storage. Al confirmar tu compra se descuenta el stock automáticamente.",
                EstilosFenix.CYAN), BorderLayout.NORTH);

        // Lado izquierdo: filtros + catálogo en tarjetas
        JPanel izq = new JPanel(new BorderLayout(0, 10));
        izq.setOpaque(false);
        JPanel filtros = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        filtros.setBackground(Color.WHITE);
        filtros.setBorder(new EmptyBorder(6, 10, 6, 10));
        filtros.add(new JLabel("Buscar equipo:"));
        filtros.add(txtBuscar);
        filtros.add(new JLabel("Categoría:"));
        filtros.add(cmbCat);
        JButton bBusc = EstilosFenix.boton("Buscar", EstilosFenix.INDIGO);
        bBusc.addActionListener(e -> renderCatalogo());
        filtros.add(bBusc);

        gridProductos.setBackground(EstilosFenix.FONDO);
        gridProductos.setBorder(new EmptyBorder(6, 2, 12, 8));
        JScrollPane scrollGrid = new JScrollPane(gridProductos);
        scrollGrid.setBorder(null);
        scrollGrid.getVerticalScrollBar().setUnitIncrement(18);

        izq.add(filtros, BorderLayout.NORTH);
        izq.add(scrollGrid, BorderLayout.CENTER);

        // Lado derecho: Carrito interactivo
        JPanel cart = new JPanel(new BorderLayout(0, 10));
        cart.setBackground(Color.WHITE);
        cart.setPreferredSize(new Dimension(345, 0));
        cart.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, EstilosFenix.FUCSIA),
                new EmptyBorder(14, 14, 14, 14)
        ));

        JLabel lCart = new JLabel("Mi Carrito de Compras");
        lCart.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lCart.setForeground(EstilosFenix.INDIGO_OSCURO);
        cart.add(lCart, BorderLayout.NORTH);

        EstilosFenix.estilizarTabla(tblCarrito);
        cart.add(new JScrollPane(tblCarrito), BorderLayout.CENTER);

        JPanel cartFoot = new JPanel(new BorderLayout(0, 10));
        cartFoot.setOpaque(false);
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        btnRow.setOpaque(false);
        JButton bMas = EstilosFenix.botonSecundario("+1");
        bMas.addActionListener(e -> cambiarCantCarrito(1));
        JButton bMenos = EstilosFenix.botonSecundario("-1");
        bMenos.addActionListener(e -> cambiarCantCarrito(-1));
        JButton bQuitar = EstilosFenix.boton("Quitar", EstilosFenix.ROJO);
        bQuitar.addActionListener(e -> {
            int r = tblCarrito.getSelectedRow();
            if (r >= 0) { carrito.remove(r); renderCarrito(); }
        });
        btnRow.add(bMas); btnRow.add(bMenos); btnRow.add(bQuitar);

        lblTotales.setFont(EstilosFenix.FUENTE_SUBTITULO);
        lblTotales.setForeground(EstilosFenix.INDIGO_OSCURO);
        lblTotales.setBorder(new EmptyBorder(8, 10, 8, 10));
        lblTotales.setOpaque(true);
        lblTotales.setBackground(new Color(238, 242, 255));

        JButton bConfirmar = EstilosFenix.boton("Confirmar Compra y Facturar", EstilosFenix.ESMERALDA);
        bConfirmar.addActionListener(e -> confirmarCompra());

        cartFoot.add(btnRow, BorderLayout.NORTH);
        cartFoot.add(lblTotales, BorderLayout.CENTER);
        cartFoot.add(bConfirmar, BorderLayout.SOUTH);
        cart.add(cartFoot, BorderLayout.SOUTH);

        p.add(izq, BorderLayout.CENTER);
        p.add(cart, BorderLayout.EAST);
        return p;
    }

    private JPanel construirTabFacturas() {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(EstilosFenix.FONDO);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));

        p.add(EstilosFenix.bannerDidactico(
                "Mis Pedidos y Facturas (Protegido por RLS en Supabase)",
                "Aquí solo ves tus propias facturas. Puedes pagar con tarjeta, transferencia o efectivo y descargar tu comprobante PDF con garantía.",
                EstilosFenix.INDIGO), BorderLayout.NORTH);

        EstilosFenix.estilizarTabla(tblFacturas);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton bPagar = EstilosFenix.boton("Pagar Factura Seleccionada", EstilosFenix.ESMERALDA);
        bPagar.addActionListener(e -> pagarFactura());
        JButton bPdf = EstilosFenix.boton("Descargar / Imprimir PDF", EstilosFenix.INDIGO);
        bPdf.addActionListener(e -> exportarPdf());
        bar.add(bPagar); bar.add(bPdf);

        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(new JScrollPane(tblFacturas), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private JPanel construirTabPerfil(PerfilSesion s) {
        JPanel p = new JPanel(new BorderLayout(12, 12));
        p.setBackground(EstilosFenix.FONDO);
        p.setBorder(new EmptyBorder(14, 18, 14, 18));
        p.add(EstilosFenix.bannerDidactico("Mi Perfil de Cliente", "Actualiza tus datos de contacto para que aparezcan en tus próximas facturas.", EstilosFenix.FUCSIA), BorderLayout.NORTH);

        pfNom.setText(s.getNombre());
        pfDir.setText(s.getDireccion());
        pfTel.setText(s.getTelefono());

        JPanel card = new JPanel(new GridLayout(0, 2, 10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.add(new JLabel("Correo:")); card.add(new JLabel(s.getCorreo()));
        card.add(new JLabel("Identificación:")); card.add(new JLabel(s.getIdentificacion().isEmpty() ? "Cuenta Admin" : s.getIdentificacion()));
        card.add(new JLabel("Nombre / Razón Social:")); card.add(pfNom);
        card.add(new JLabel("Dirección:")); card.add(pfDir);
        card.add(new JLabel("Teléfono:")); card.add(pfTel);
        JButton bGuardar = EstilosFenix.boton("Guardar Perfil", EstilosFenix.ESMERALDA);
        bGuardar.setEnabled(s.esCliente());
        bGuardar.addActionListener(e -> {
            SwingWorker<Void, Void> w = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    service.actualizarMiPerfilCliente(pfNom.getText(), pfDir.getText(), pfTel.getText());
                    return null;
                }
                @Override protected void done() {
                    try { get(); EstilosFenix.info(ClienteFrame.this, "Perfil actualizado en Supabase."); }
                    catch (Exception ex) { EstilosFenix.error(ClienteFrame.this, causa(ex)); }
                }
            };
            w.execute();
        });
        card.add(new JLabel()); card.add(bGuardar);

        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrap.setOpaque(false);
        wrap.add(card);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    private void cargarTodo() {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override
            protected Void doInBackground() throws Exception {
                ivaPct = service.obtenerIvaPorcentaje();
                categorias = service.listarCategorias(true);
                productos = service.listarProductos(true);
                misFacturas = service.listarFacturasCompletas();
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    cmbCat.removeAllItems();
                    cmbCat.addItem("Todas las categorías");
                    for (Map<String, Object> c : categorias) cmbCat.addItem(JsonUtil.str(c, "nombre"));
                    renderCatalogo();
                    renderCarrito();
                    renderFacturas();
                } catch (Exception ex) {
                    EstilosFenix.error(ClienteFrame.this, "Error cargando tienda desde Supabase: " + causa(ex));
                }
            }
        };
        w.execute();
    }

    private void renderCatalogo() {
        String q = txtBuscar.getText().trim().toLowerCase();
        String catSel = cmbCat.getSelectedIndex() > 0 ? (String) cmbCat.getSelectedItem() : null;
        gridProductos.removeAll();

        for (Map<String, Object> p : productos) {
            String nom = JsonUtil.str(p, "nombre"), mar = JsonUtil.str(p, "marca"),
                   mod = JsonUtil.str(p, "modelo"), sku = JsonUtil.str(p, "codigo_sku");
            String catNom = JsonUtil.str(JsonUtil.obj(p, "categorias"), "nombre");
            if (catSel != null && !catSel.equals(catNom)) continue;
            if (!q.isEmpty() && !(nom + " " + mar + " " + mod + " " + sku).toLowerCase().contains(q)) continue;

            gridProductos.add(crearTarjetaProducto(p, catNom));
        }
        gridProductos.revalidate();
        gridProductos.repaint();
    }

    private JPanel crearTarjetaProducto(Map<String, Object> p, String catNom) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosFenix.BORDE, 1),
                new EmptyBorder(10, 10, 12, 10)
        ));

        JLabel img = new JLabel(EstilosFenix.obtenerImagenProducto(
                JsonUtil.str(p, "imagen_url"), JsonUtil.str(p, "marca"), JsonUtil.str(p, "modelo"), catNom, 220, 130));
        img.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(img, BorderLayout.NORTH);

        int stock = JsonUtil.numInt(p, "stock_actual");
        int gar = JsonUtil.numInt(p, "meses_garantia");
        JLabel info = new JLabel("<html>"
                + "<span style='color:#4f46e5;font-size:10px'><b>" + catNom + "</b></span><br>"
                + "<b style='font-size:13px'>" + JsonUtil.str(p, "nombre") + "</b><br>"
                + "<span style='color:#64748b;font-size:11px'>" + JsonUtil.str(p, "marca") + " • " + JsonUtil.str(p, "modelo") + "</span><br>"
                + "<span style='color:#059669;font-size:11px'>Garantía: " + gar + " meses  |  Stock: " + stock + "</span>"
                + "</html>");
        card.add(info, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout(6, 0));
        foot.setOpaque(false);
        JLabel precio = new JLabel(EstilosFenix.moneda(JsonUtil.dbl(p, "precio_venta")));
        precio.setFont(new Font("Segoe UI", Font.BOLD, 16));
        precio.setForeground(EstilosFenix.VIOLETA);

        JButton bAdd = EstilosFenix.boton(stock > 0 ? "+ Carrito" : "Agotado", stock > 0 ? EstilosFenix.INDIGO : Color.GRAY);
        bAdd.setEnabled(stock > 0);
        bAdd.addActionListener(e -> agregarAlCarrito(p));

        foot.add(precio, BorderLayout.WEST);
        foot.add(bAdd, BorderLayout.EAST);
        card.add(foot, BorderLayout.SOUTH);
        return card;
    }

    private void agregarAlCarrito(Map<String, Object> p) {
        long id = JsonUtil.lng(p, "id");
        int stock = JsonUtil.numInt(p, "stock_actual");
        for (ItemCarrito ic : carrito) {
            if (ic.productoId == id) {
                if (ic.cantidad + 1 > stock) {
                    EstilosFenix.error(this, "Stock máximo disponible alcanzado (" + stock + " unidades).");
                    return;
                }
                ic.cantidad++;
                renderCarrito();
                return;
            }
        }
        carrito.add(new ItemCarrito(p));
        renderCarrito();
    }

    private void cambiarCantCarrito(int delta) {
        int r = tblCarrito.getSelectedRow();
        if (r < 0) return;
        ItemCarrito ic = carrito.get(r);
        int nueva = ic.cantidad + delta;
        if (nueva <= 0) carrito.remove(r);
        else if (nueva > ic.stockDisponible) EstilosFenix.error(this, "Stock disponible máximo: " + ic.stockDisponible);
        else ic.cantidad = nueva;
        renderCarrito();
    }

    private void renderCarrito() {
        modCarrito.setRowCount(0);
        double subIva = 0, subCero = 0;
        for (ItemCarrito ic : carrito) {
            double sub = ic.cantidad * ic.precio;
            if (ic.gravaIva) subIva += sub; else subCero += sub;
            modCarrito.addRow(new Object[]{ic.nombre, ic.cantidad, EstilosFenix.moneda(sub)});
        }
        double iva = subIva * (ivaPct / 100.0);
        double tot = subIva + subCero + iva;
        lblTotales.setText(String.format(Locale.US,
                "<html>Sub. IVA: %s &nbsp;|&nbsp; Sub. 0%%: %s<br>IVA (%.0f%%): %s<br><b style='font-size:14px'>TOTAL: %s</b></html>",
                EstilosFenix.moneda(subIva), EstilosFenix.moneda(subCero), ivaPct, EstilosFenix.moneda(iva), EstilosFenix.moneda(tot)));
    }

    private void confirmarCompra() {
        if (carrito.isEmpty()) { EstilosFenix.error(this, "Agrega al menos un equipo electrónico al carrito."); return; }
        PerfilSesion s = service.getSesionActual();
        if (!s.esCliente()) {
            EstilosFenix.error(this, "Estás en vista previa de Admin. Inicia sesión como diego@gmail.com para comprar.");
            return;
        }
        List<Map<String, Object>> items = new ArrayList<>();
        for (ItemCarrito ic : carrito) {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("producto_id", ic.productoId);
            m.put("cantidad", ic.cantidad);
            items.add(m);
        }
        SwingWorker<Map<String, Object>, Void> w = new SwingWorker<>() {
            @Override protected Map<String, Object> doInBackground() throws Exception {
                return service.confirmarVentaYFacturar(s.getClienteId(), items);
            }
            @Override protected void done() {
                try {
                    Map<String, Object> res = get();
                    carrito.clear();
                    cargarTodo();
                    EstilosFenix.info(ClienteFrame.this,
                            "¡Compra confirmada en Supabase!\n"
                            + "Factura emitida: " + JsonUtil.str(res, "numero_secuencial") + "\n"
                            + "Total: " + EstilosFenix.moneda(JsonUtil.dbl(res, "total")) + "\n\n"
                            + "Ve a la pestaña 'Mis Facturas y Pagos' para pagar y descargar tu PDF.");
                } catch (Exception ex) {
                    EstilosFenix.error(ClienteFrame.this, causa(ex));
                }
            }
        };
        w.execute();
    }

    private void renderFacturas() {
        modFacturas.setRowCount(0);
        for (Map<String, Object> f : misFacturas) {
            Map<String, Object> ve = JsonUtil.obj(f, "ventas");
            double tot = JsonUtil.dbl(f, "total");
            double pag = JsonUtil.arr(f, "pagos").stream().mapToDouble(pg -> JsonUtil.dbl(pg, "monto")).sum();
            String fe = JsonUtil.str(f, "fecha_emision"); if (fe.length() > 16) fe = fe.substring(0, 16).replace("T", " ");
            modFacturas.addRow(new Object[]{JsonUtil.str(f, "numero_secuencial"), fe, JsonUtil.str(ve, "numero_venta"),
                    EstilosFenix.moneda(tot), EstilosFenix.moneda(pag), EstilosFenix.moneda(Math.max(0, tot - pag)),
                    JsonUtil.str(f, "estado")});
        }
    }

    private void pagarFactura() {
        int r = tblFacturas.getSelectedRow();
        if (r < 0) { EstilosFenix.info(this, "Selecciona una factura en estado EMITIDA."); return; }
        Map<String, Object> f = misFacturas.get(r);
        double tot = JsonUtil.dbl(f, "total");
        double pag = JsonUtil.arr(f, "pagos").stream().mapToDouble(pg -> JsonUtil.dbl(pg, "monto")).sum();
        double saldo = Math.max(0, Math.round((tot - pag) * 100.0) / 100.0);

        JComboBox<String> cmbF = new JComboBox<>(new String[]{"TARJETA_CREDITO", "TARJETA_DEBITO", "TRANSFERENCIA", "EFECTIVO"});
        JTextField tM = new JTextField(String.format(Locale.US, "%.2f", saldo));
        JTextField tRef = new JTextField();
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 8));
        g.add(new JLabel("Factura:")); g.add(new JLabel(JsonUtil.str(f, "numero_secuencial")));
        g.add(new JLabel("Forma de Pago:")); g.add(cmbF);
        g.add(new JLabel("Monto ($):")); g.add(tM);
        g.add(new JLabel("Referencia:")); g.add(tRef);

        if (JOptionPane.showConfirmDialog(this, g, "Pagar Factura", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            SwingWorker<Map<String, Object>, Void> w = new SwingWorker<>() {
                @Override protected Map<String, Object> doInBackground() throws Exception {
                    return service.registrarPagoFactura(JsonUtil.lng(f, "id"), (String) cmbF.getSelectedItem(),
                            Double.parseDouble(tM.getText().trim()), tRef.getText());
                }
                @Override protected void done() {
                    try {
                        Map<String, Object> res = get();
                        EstilosFenix.info(ClienteFrame.this, "Pago registrado. Estado actual: " + JsonUtil.str(res, "estado"));
                        cargarTodo();
                    } catch (Exception ex) {
                        EstilosFenix.error(ClienteFrame.this, causa(ex));
                    }
                }
            };
            w.execute();
        }
    }

    private void exportarPdf() {
        int r = tblFacturas.getSelectedRow();
        if (r < 0) { EstilosFenix.info(this, "Selecciona una factura."); return; }
        Map<String, Object> f = misFacturas.get(r);
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Factura_" + JsonUtil.str(f, "numero_secuencial") + ".pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".pdf")) dest = new File(dest.getAbsolutePath() + ".pdf");
                File pdf = service.exportarFacturaPdf(f, dest);
                EstilosFenix.info(this, "Factura PDF descargada en:\n" + pdf.getAbsolutePath());
                if (Desktop.isDesktopSupported()) try { Desktop.getDesktop().open(pdf); } catch (Exception ignored) {}
            } catch (Exception ex) {
                EstilosFenix.error(this, ex.getMessage());
            }
        }
    }

    private String causa(Exception ex) {
        Throwable c = ex.getCause() != null ? ex.getCause() : ex;
        return c.getMessage() != null ? c.getMessage() : c.toString();
    }

    private static final class ItemCarrito {
        final long productoId;
        final String nombre;
        final double precio;
        final boolean gravaIva;
        final int stockDisponible;
        int cantidad = 1;

        ItemCarrito(Map<String, Object> p) {
            this.productoId = JsonUtil.lng(p, "id");
            this.nombre = JsonUtil.str(p, "nombre");
            this.precio = JsonUtil.dbl(p, "precio_venta");
            this.gravaIva = JsonUtil.bool(p, "grava_iva");
            this.stockDisponible = JsonUtil.numInt(p, "stock_actual");
        }
    }
}
