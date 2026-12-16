package com.fenix.gui;

import com.fenix.dp.FenixSupabaseService;
import com.fenix.dp.PerfilSesion;
import com.fenix.util.EstilosFenix;
import com.fenix.util.JsonUtil;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.*;
import java.util.List;

/**
 * Panel Administrativo completo en Java Swing (NetBeans).
 * Exclusivo para admin@fenix.com: CRUD de productos con subida de imágenes
 * a Supabase Storage, Categorías, Kárdex, Compras, Ventas, Facturación e IVA.
 */
public class AdminFrame extends JFrame {
    private final FenixSupabaseService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel vistas = new JPanel(cardLayout);
    private final Map<String, JButton> navBtns = new LinkedHashMap<>();

    // Caches
    private List<Map<String, Object>> categorias = new ArrayList<>();
    private List<Map<String, Object>> productos = new ArrayList<>();
    private List<Map<String, Object>> proveedores = new ArrayList<>();
    private List<Map<String, Object>> compras = new ArrayList<>();
    private List<Map<String, Object>> ventas = new ArrayList<>();
    private List<Map<String, Object>> facturas = new ArrayList<>();

    // Dashboard KPIs
    private final JLabel kpiProds = new JLabel("0");
    private final JLabel kpiBajos = new JLabel("0");
    private final JLabel kpiVentas = new JLabel("$ 0.00");
    private final JLabel kpiFacPend = new JLabel("0");
    private final JLabel kpiCompPend = new JLabel("0");
    private final DefaultTableModel modAlertas = soloLectura(new String[]{"SKU", "Producto", "Marca / Modelo", "Categoría", "Stock", "Mínimo"});

    // Productos (col 0 = ImageIcon)
    private final JTextField txtBuscarProd = new JTextField(20);
    private final DefaultTableModel modProds = new DefaultTableModel(
            new String[]{"Foto", "SKU", "Producto", "Marca / Modelo", "Categoría", "Gar.", "Costo", "Venta", "Stock", "Estado"}, 0) {
        @Override public boolean isCellEditable(int r, int c) { return false; }
        @Override public Class<?> getColumnClass(int col) { return col == 0 ? Icon.class : Object.class; }
    };
    private final JTable tblProds = new JTable(modProds);

    // Categorías, Kárdex, Proveedores, Compras, Ventas, Clientes, Facturas
    private final DefaultTableModel modCats = soloLectura(new String[]{"ID", "Nombre", "Descripción", "Estado"});
    private final JTable tblCats = new JTable(modCats);
    private final DefaultTableModel modKardex = soloLectura(new String[]{"Fecha", "SKU", "Producto", "Tipo", "Cant.", "Ant.", "Post.", "Doc.", "Motivo"});
    private final DefaultTableModel modProvs = soloLectura(new String[]{"RUC", "Razón Social", "Teléfono", "Correo", "Estado"});
    private final JTable tblProvs = new JTable(modProvs);
    private final DefaultTableModel modCompras = soloLectura(new String[]{"N° Orden", "Emisión", "Recepción", "Proveedor", "Total", "Estado"});
    private final JTable tblCompras = new JTable(modCompras);
    private final DefaultTableModel modVentas = soloLectura(new String[]{"N° Venta", "Fecha", "Cliente", "Sub. IVA", "IVA", "Total", "Estado"});
    private final JTable tblVentas = new JTable(modVentas);
    private final DefaultTableModel modClientes = soloLectura(new String[]{"Tipo ID", "Identificación", "Nombre / Razón Social", "Correo", "Teléfono"});
    private final DefaultTableModel modFacturas = soloLectura(new String[]{"N° Factura", "Fecha", "Ref. Venta", "Cliente", "Total", "Pagado", "Saldo", "Estado"});
    private final JTable tblFacturas = new JTable(modFacturas);

    // Parámetros
    private final JTextField txtIva = new JTextField(8);
    private final JTextField txtEstab = new JTextField(6);
    private final JTextField txtPto = new JTextField(6);

    public AdminFrame(FenixSupabaseService service) {
        this.service = service;
        PerfilSesion s = service.getSesionActual();
        setTitle("Panel Administrador — Sistema Comercial Fénix (" + s.getCorreo() + ")");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1300, 780);
        setMinimumSize(new Dimension(1120, 680));
        setLocationRelativeTo(null);
        construirUI(s);
        mostrar("DASH");
    }

    private static DefaultTableModel soloLectura(String[] cols) {
        return new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
    }

    private void construirUI(PerfilSesion s) {
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar degradado índigo → violeta
        EstilosFenix.GradientPanel sidebar = new EstilosFenix.GradientPanel(new Color(30, 27, 75), new Color(76, 29, 149));
        sidebar.setLayout(new BorderLayout(0, 14));
        sidebar.setPreferredSize(new Dimension(248, 0));
        sidebar.setBorder(new EmptyBorder(18, 14, 18, 14));

        JPanel brand = new JPanel(new GridLayout(3, 1, 0, 2));
        brand.setBackground(new Color(255, 255, 255, 28));
        brand.setBorder(new EmptyBorder(12, 12, 12, 12));
        JLabel b1 = new JLabel("FÉNIX ADMIN");
        b1.setFont(new Font("Segoe UI", Font.BOLD, 19));
        b1.setForeground(Color.WHITE);
        JLabel b2 = new JLabel(s.getNombre());
        b2.setFont(EstilosFenix.FUENTE_NEGRITA);
        b2.setForeground(new Color(224, 231, 255));
        JLabel b3 = new JLabel(s.getCorreo());
        b3.setFont(EstilosFenix.FUENTE_PEQUENA);
        b3.setForeground(new Color(165, 243, 252));
        brand.add(b1); brand.add(b2); brand.add(b3);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menu = new JPanel();
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);

        agregarSeccion(menu, "DASH", "Panel Principal", construirDashboard());
        agregarSeccion(menu, "PRODS", "Productos e Imágenes", construirProductos());
        agregarSeccion(menu, "CATS", "Categorías", construirCategorias());
        agregarSeccion(menu, "KARDEX", "Kárdex y Ajustes", construirKardex());
        agregarSeccion(menu, "COMPRAS", "Compras y Proveedores", construirCompras());
        agregarSeccion(menu, "VENTAS", "Ventas y Clientes", construirVentas());
        agregarSeccion(menu, "FACT", "Facturación y PDF", construirFacturas());
        agregarSeccion(menu, "CONFIG", "Configuración IVA", construirConfig());
        sidebar.add(menu, BorderLayout.CENTER);

        JPanel pie = new JPanel(new GridLayout(2, 1, 0, 8));
        pie.setOpaque(false);
        JButton btnVerTienda = EstilosFenix.boton("Vista Previa Tienda Cliente", EstilosFenix.CYAN);
        btnVerTienda.addActionListener(e -> {
            new ClienteFrame(service).setVisible(true);
            dispose();
        });
        JButton btnSalir = EstilosFenix.boton("Cerrar Sesión", EstilosFenix.ROJO);
        btnSalir.addActionListener(e -> {
            service.cerrarSesion();
            dispose();
            new PortalInicioFrame(service).setVisible(true);
        });
        pie.add(btnVerTienda);
        pie.add(btnSalir);
        sidebar.add(pie, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);
        root.add(vistas, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void agregarSeccion(JPanel menu, String id, String label, JPanel panel) {
        vistas.add(panel, id);
        JButton b = new JButton("  " + label);
        b.setFont(EstilosFenix.FUENTE_NEGRITA);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(49, 46, 129));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        b.setPreferredSize(new Dimension(215, 42));
        b.setBorder(new EmptyBorder(8, 12, 8, 12));
        b.addActionListener(e -> mostrar(id));
        menu.add(b);
        menu.add(Box.createVerticalStrut(6));
        navBtns.put(id, b);
    }

    private void mostrar(String id) {
        for (var e : navBtns.entrySet()) {
            e.getValue().setBackground(e.getKey().equals(id) ? EstilosFenix.FUCSIA : new Color(49, 46, 129));
        }
        cardLayout.show(vistas, id);
        refrescarSeccion(id);
    }

    // ======================== 1. DASHBOARD ========================
    private JPanel construirDashboard() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico(
                "Panel Principal — Resumen en Vivo (Supabase)",
                "Visualiza indicadores clave del negocio y los productos electrónicos que requieren reposición urgente.",
                EstilosFenix.INDIGO), BorderLayout.NORTH);

        JPanel kpis = new JPanel(new GridLayout(1, 5, 12, 12));
        kpis.setOpaque(false);
        kpis.add(EstilosFenix.tarjetaKpi("PRODUCTOS ACTIVOS", kpiProds, EstilosFenix.INDIGO, EstilosFenix.CYAN));
        kpis.add(EstilosFenix.tarjetaKpi("ALERTAS STOCK BAJO", kpiBajos, EstilosFenix.NARANJA, EstilosFenix.ROJO));
        kpis.add(EstilosFenix.tarjetaKpi("VENTAS CONFIRMADAS", kpiVentas, new Color(5, 150, 105), EstilosFenix.ESMERALDA));
        kpis.add(EstilosFenix.tarjetaKpi("FACTURAS PENDIENTES", kpiFacPend, EstilosFenix.VIOLETA, EstilosFenix.FUCSIA));
        kpis.add(EstilosFenix.tarjetaKpi("COMPRAS EMITIDAS", kpiCompPend, new Color(2, 132, 199), EstilosFenix.INDIGO));

        JTable tblAl = new JTable(modAlertas);
        EstilosFenix.estilizarTabla(tblAl);

        JPanel centro = new JPanel(new BorderLayout(0, 16));
        centro.setOpaque(false);
        centro.add(kpis, BorderLayout.NORTH);
        JPanel box = new JPanel(new BorderLayout(0, 8));
        box.setBackground(Color.WHITE);
        box.setBorder(new EmptyBorder(12, 14, 12, 14));
        JLabel lt = new JLabel("Alertas de Stock Mínimo (Vista v_alertas_stock_minimo)");
        lt.setFont(EstilosFenix.FUENTE_SUBTITULO);
        lt.setForeground(EstilosFenix.ROJO);
        box.add(lt, BorderLayout.NORTH);
        box.add(new JScrollPane(tblAl), BorderLayout.CENTER);
        centro.add(box, BorderLayout.CENTER);

        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    // ======================== 2. PRODUCTOS E IMÁGENES ========================
    private JPanel construirProductos() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico(
                "Gestión de Productos Electrónicos e Imágenes (Solo Administrador)",
                "Usa '+ Nuevo Producto con Foto' o selecciona una fila y pulsa 'Editar / Subir Imagen' para cargar fotos directo al bucket productos-imagenes de Supabase Storage.",
                EstilosFenix.VIOLETA), BorderLayout.NORTH);

        EstilosFenix.estilizarTabla(tblProds);
        tblProds.setRowHeight(56);
        tblProds.getColumnModel().getColumn(0).setPreferredWidth(68);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.setOpaque(false);
        bar.add(new JLabel("Buscar (SKU/Nombre/Marca/Modelo):"));
        bar.add(txtBuscarProd);
        JButton btnFilt = EstilosFenix.botonSecundario("Filtrar");
        btnFilt.addActionListener(e -> renderProductos());
        JButton btnNuevo = EstilosFenix.boton("+ Nuevo Producto con Foto", EstilosFenix.ESMERALDA);
        btnNuevo.addActionListener(e -> abrirDialogoProducto(null));
        JButton btnEditar = EstilosFenix.boton("Editar / Subir Imagen", EstilosFenix.INDIGO);
        btnEditar.addActionListener(e -> {
            int row = tblProds.getSelectedRow();
            if (row < 0) { EstilosFenix.info(this, "Selecciona primero un producto de la tabla."); return; }
            String sku = String.valueOf(modProds.getValueAt(row, 1));
            productos.stream().filter(x -> sku.equals(JsonUtil.str(x, "codigo_sku"))).findFirst()
                    .ifPresent(this::abrirDialogoProducto);
        });
        bar.add(btnFilt); bar.add(btnNuevo); bar.add(btnEditar);

        JPanel centro = new JPanel(new BorderLayout(0, 8));
        centro.setOpaque(false);
        centro.add(bar, BorderLayout.NORTH);
        centro.add(new JScrollPane(tblProds), BorderLayout.CENTER);
        p.add(centro, BorderLayout.CENTER);
        return p;
    }

    private void abrirDialogoProducto(Map<String, Object> prod) {
        JDialog dlg = new JDialog(this, prod == null ? "Nuevo Producto Electrónico" : "Editar Producto / Subir Imagen", true);
        dlg.setSize(680, 620);
        dlg.setLocationRelativeTo(this);
        dlg.setLayout(new BorderLayout(10, 10));

        final File[] archivoFoto = new File[1];
        JLabel lblPrev = new JLabel();
        lblPrev.setHorizontalAlignment(SwingConstants.CENTER);
        lblPrev.setPreferredSize(new Dimension(170, 115));
        lblPrev.setBorder(BorderFactory.createLineBorder(EstilosFenix.INDIGO, 2));
        String urlActual = prod == null ? "" : JsonUtil.str(prod, "imagen_url");
        lblPrev.setIcon(EstilosFenix.obtenerImagenProducto(urlActual,
                prod == null ? "FÉNIX" : JsonUtil.str(prod, "marca"),
                prod == null ? "NUEVO" : JsonUtil.str(prod, "modelo"), "", 160, 106));

        JButton btnSelFoto = EstilosFenix.boton("Seleccionar Imagen desde PC...", EstilosFenix.FUCSIA);
        JLabel lblNomFoto = new JLabel(urlActual.isEmpty() ? "Sin foto cargada aún (solo Admin puede subir)" : "Foto actual en Supabase Storage");
        lblNomFoto.setFont(EstilosFenix.FUENTE_PEQUENA);
        btnSelFoto.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Imágenes (JPG, PNG, WEBP, GIF)", "jpg", "jpeg", "png", "webp", "gif"));
            if (fc.showOpenDialog(dlg) == JFileChooser.APPROVE_OPTION) {
                try {
                    archivoFoto[0] = fc.getSelectedFile();
                    BufferedImage bi = ImageIO.read(archivoFoto[0]);
                    if (bi != null) {
                        lblPrev.setIcon(new ImageIcon(bi.getScaledInstance(160, 106, Image.SCALE_SMOOTH)));
                        lblNomFoto.setText("Lista para subir: " + archivoFoto[0].getName());
                    }
                } catch (Exception ex) {
                    EstilosFenix.error(dlg, "No se pudo previsualizar la imagen: " + ex.getMessage());
                }
            }
        });

        JPanel fotoPanel = new JPanel(new BorderLayout(12, 6));
        fotoPanel.setBackground(new Color(238, 242, 255));
        fotoPanel.setBorder(new EmptyBorder(12, 14, 12, 14));
        fotoPanel.add(lblPrev, BorderLayout.WEST);
        JPanel fInfo = new JPanel(new GridLayout(3, 1, 0, 4));
        fInfo.setOpaque(false);
        JLabel ft = new JLabel("Imagen del Producto (Exclusivo Administrador)");
        ft.setFont(EstilosFenix.FUENTE_SUBTITULO);
        ft.setForeground(EstilosFenix.INDIGO_OSCURO);
        fInfo.add(ft); fInfo.add(lblNomFoto); fInfo.add(btnSelFoto);
        fotoPanel.add(fInfo, BorderLayout.CENTER);

        // Campos
        JTextField fSku = new JTextField(prod == null ? "" : JsonUtil.str(prod, "codigo_sku"));
        JTextField fNom = new JTextField(prod == null ? "" : JsonUtil.str(prod, "nombre"));
        JTextField fMarca = new JTextField(prod == null ? "" : JsonUtil.str(prod, "marca"));
        JTextField fModelo = new JTextField(prod == null ? "" : JsonUtil.str(prod, "modelo"));
        JTextField fDesc = new JTextField(prod == null ? "" : JsonUtil.str(prod, "descripcion"));
        JComboBox<ItemCombo> fCat = new JComboBox<>();
        long catSelId = prod == null ? 0 : JsonUtil.lng(prod, "categoria_id");
        for (Map<String, Object> c : categorias) {
            ItemCombo ic = new ItemCombo(JsonUtil.lng(c, "id"), JsonUtil.str(c, "nombre"));
            fCat.addItem(ic);
            if (ic.id == catSelId) fCat.setSelectedItem(ic);
        }
        JTextField fGar = new JTextField(String.valueOf(prod == null ? 12 : JsonUtil.numInt(prod, "meses_garantia")));
        JTextField fCosto = new JTextField(String.valueOf(prod == null ? 0.0 : JsonUtil.dbl(prod, "precio_costo")));
        JTextField fVenta = new JTextField(String.valueOf(prod == null ? 0.0 : JsonUtil.dbl(prod, "precio_venta")));
        JTextField fStock = new JTextField(String.valueOf(prod == null ? 5 : JsonUtil.numInt(prod, "stock_actual")));
        fStock.setEnabled(prod == null);
        JTextField fMin = new JTextField(String.valueOf(prod == null ? 3 : JsonUtil.numInt(prod, "stock_minimo")));
        JCheckBox chkIva = new JCheckBox("Grava IVA", prod == null || JsonUtil.bool(prod, "grava_iva"));
        JCheckBox chkAct = new JCheckBox("Activo", prod == null || JsonUtil.bool(prod, "activo"));

        JPanel grid = new JPanel(new GridLayout(0, 2, 10, 7));
        grid.setBorder(new EmptyBorder(10, 16, 10, 16));
        grid.add(new JLabel("Código SKU:*")); grid.add(fSku);
        grid.add(new JLabel("Nombre:*")); grid.add(fNom);
        grid.add(new JLabel("Marca:*")); grid.add(fMarca);
        grid.add(new JLabel("Modelo:*")); grid.add(fModelo);
        grid.add(new JLabel("Categoría:*")); grid.add(fCat);
        grid.add(new JLabel("Descripción:")); grid.add(fDesc);
        grid.add(new JLabel("Meses Garantía:")); grid.add(fGar);
        grid.add(new JLabel("Precio Costo ($):")); grid.add(fCosto);
        grid.add(new JLabel("Precio Venta ($):*")); grid.add(fVenta);
        grid.add(new JLabel("Stock Inicial:")); grid.add(fStock);
        grid.add(new JLabel("Stock Mínimo:")); grid.add(fMin);
        grid.add(chkIva); grid.add(chkAct);

        JButton btnGuardar = EstilosFenix.boton("Guardar en Supabase", EstilosFenix.ESMERALDA);
        JButton btnCancelar = EstilosFenix.botonSecundario("Cancelar");
        btnCancelar.addActionListener(e -> dlg.dispose());
        btnGuardar.addActionListener(e -> {
            btnGuardar.setEnabled(false);
            btnGuardar.setText("Guardando...");
            SwingWorker<Void, Void> w = new SwingWorker<>() {
                @Override
                protected Void doInBackground() throws Exception {
                    String imgUrlFinal = urlActual;
                    if (archivoFoto[0] != null) {
                        imgUrlFinal = service.subirImagenProducto(archivoFoto[0], fSku.getText());
                    }
                    ItemCombo cSel = (ItemCombo) fCat.getSelectedItem();
                    service.guardarProducto(
                            prod == null ? null : JsonUtil.lng(prod, "id"),
                            fSku.getText(), fNom.getText(), fMarca.getText(), fModelo.getText(),
                            fDesc.getText(), cSel.id, Integer.parseInt(fGar.getText().trim()),
                            Double.parseDouble(fCosto.getText().trim()), Double.parseDouble(fVenta.getText().trim()),
                            Integer.parseInt(fStock.getText().trim()), Integer.parseInt(fMin.getText().trim()),
                            chkIva.isSelected(), chkAct.isSelected(), imgUrlFinal
                    );
                    return null;
                }
                @Override
                protected void done() {
                    btnGuardar.setEnabled(true);
                    btnGuardar.setText("Guardar en Supabase");
                    try {
                        get();
                        EstilosFenix.limpiarCacheImagenes();
                        dlg.dispose();
                        EstilosFenix.info(AdminFrame.this, "Producto e imagen guardados en Supabase.");
                        refrescarSeccion("PRODS");
                    } catch (Exception ex) {
                        EstilosFenix.error(dlg, causa(ex));
                    }
                }
            };
            w.execute();
        });

        JPanel bot = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bot.add(btnCancelar); bot.add(btnGuardar);

        dlg.add(fotoPanel, BorderLayout.NORTH);
        dlg.add(new JScrollPane(grid), BorderLayout.CENTER);
        dlg.add(bot, BorderLayout.SOUTH);
        dlg.setVisible(true);
    }

    // ======================== 3. CATEGORÍAS ========================
    private JPanel construirCategorias() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Categorías de Electrónica", "Organiza tu catálogo por líneas tecnológicas (cómputo, telefonía, audio, periféricos).", EstilosFenix.CYAN), BorderLayout.NORTH);
        EstilosFenix.estilizarTabla(tblCats);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);
        JButton bNew = EstilosFenix.boton("+ Nueva Categoría", EstilosFenix.ESMERALDA);
        bNew.addActionListener(e -> dialogoCategoria(null));
        JButton bEd = EstilosFenix.boton("Editar Seleccionada", EstilosFenix.INDIGO);
        bEd.addActionListener(e -> {
            int r = tblCats.getSelectedRow();
            if (r >= 0) dialogoCategoria(categorias.get(r));
        });
        bar.add(bNew); bar.add(bEd);
        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(new JScrollPane(tblCats), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void dialogoCategoria(Map<String, Object> cat) {
        JTextField tN = new JTextField(cat == null ? "" : JsonUtil.str(cat, "nombre"), 20);
        JTextField tD = new JTextField(cat == null ? "" : JsonUtil.str(cat, "descripcion"), 20);
        JCheckBox ck = new JCheckBox("Activa", cat == null || JsonUtil.bool(cat, "activo"));
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 8));
        g.add(new JLabel("Nombre:")); g.add(tN);
        g.add(new JLabel("Descripción:")); g.add(tD);
        g.add(new JLabel("Estado:")); g.add(ck);
        if (JOptionPane.showConfirmDialog(this, g, cat == null ? "Nueva Categoría" : "Editar Categoría", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ejecutarAsync(() -> service.guardarCategoria(cat == null ? null : JsonUtil.lng(cat, "id"), tN.getText(), tD.getText(), ck.isSelected()),
                    "Categoría guardada.", "CATS");
        }
    }

    // ======================== 4. KÁRDEX Y AJUSTES ========================
    private JPanel construirKardex() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Kárdex de Inventario y Ajustes Manuales", "Cada entrada por compra, salida por venta o ajuste manual queda auditado en Supabase.", EstilosFenix.NARANJA), BorderLayout.NORTH);
        JTable tblK = new JTable(modKardex);
        EstilosFenix.estilizarTabla(tblK);
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bar.setOpaque(false);
        JButton bAj = EstilosFenix.boton("Registrar Ajuste Manual (+ / -)", EstilosFenix.NARANJA);
        bAj.addActionListener(e -> dialogoAjuste());
        bar.add(bAj);
        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(new JScrollPane(tblK), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void dialogoAjuste() {
        JComboBox<ItemCombo> cmbP = new JComboBox<>();
        for (Map<String, Object> pr : productos) {
            cmbP.addItem(new ItemCombo(JsonUtil.lng(pr, "id"), JsonUtil.str(pr, "codigo_sku") + " - " + JsonUtil.str(pr, "nombre") + " (Stock: " + JsonUtil.numInt(pr, "stock_actual") + ")"));
        }
        JComboBox<String> cmbT = new JComboBox<>(new String[]{"Ajuste Positivo (+)", "Ajuste Negativo (-)"});
        JTextField tC = new JTextField("1");
        JTextField tM = new JTextField("Conteo físico bodega");
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 8));
        g.add(new JLabel("Producto:")); g.add(cmbP);
        g.add(new JLabel("Tipo:")); g.add(cmbT);
        g.add(new JLabel("Cantidad:")); g.add(tC);
        g.add(new JLabel("Motivo obligatorio:")); g.add(tM);
        if (JOptionPane.showConfirmDialog(this, g, "Ajuste de Stock (ACID)", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ItemCombo sel = (ItemCombo) cmbP.getSelectedItem();
            ejecutarAsync(() -> service.registrarAjusteStock(sel.id, cmbT.getSelectedIndex() == 0, Integer.parseInt(tC.getText().trim()), tM.getText()),
                    "Ajuste aplicado en Kárdex.", "KARDEX");
        }
    }

    // ======================== 5. COMPRAS Y PROVEEDORES ========================
    private JPanel construirCompras() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Compras a Distribuidores y Recepción (+Stock)", "Emite órdenes de compra y al confirmar recepción se suma el stock automáticamente en Supabase.", EstilosFenix.ESMERALDA), BorderLayout.NORTH);
        EstilosFenix.estilizarTabla(tblCompras);
        EstilosFenix.estilizarTabla(tblProvs);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton bNewOC = EstilosFenix.boton("+ Emitir Orden de Compra", EstilosFenix.ESMERALDA);
        bNewOC.addActionListener(e -> dialogoNuevaCompra());
        JButton bRec = EstilosFenix.boton("Confirmar Recepción (+Stock)", EstilosFenix.INDIGO);
        bRec.addActionListener(e -> {
            int r = tblCompras.getSelectedRow();
            if (r < 0) { EstilosFenix.info(this, "Selecciona una orden en estado EMITIDA."); return; }
            long id = JsonUtil.lng(compras.get(r), "id");
            ejecutarAsync(() -> service.recibirOrdenCompra(id, true), "Mercadería recibida: stock y costos actualizados.", "COMPRAS");
        });
        JButton bProv = EstilosFenix.botonSecundario("+ Nuevo Proveedor");
        bProv.addActionListener(e -> dialogoProveedor());
        bar.add(bNewOC); bar.add(bRec); bar.add(bProv);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblCompras), new JScrollPane(tblProvs));
        sp.setResizeWeight(0.58);
        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(sp, BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void dialogoProveedor() {
        JTextField ruc = new JTextField(16), nom = new JTextField(20), tel = new JTextField(14), cor = new JTextField(20), dir = new JTextField(20);
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 6));
        g.add(new JLabel("RUC (13 dígitos):*")); g.add(ruc);
        g.add(new JLabel("Razón Social:*")); g.add(nom);
        g.add(new JLabel("Teléfono:")); g.add(tel);
        g.add(new JLabel("Correo:")); g.add(cor);
        g.add(new JLabel("Dirección:")); g.add(dir);
        if (JOptionPane.showConfirmDialog(this, g, "Nuevo Proveedor", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ejecutarAsync(() -> service.guardarProveedor(null, ruc.getText(), nom.getText(), dir.getText(), tel.getText(), cor.getText(), true),
                    "Proveedor registrado.", "COMPRAS");
        }
    }

    private void dialogoNuevaCompra() {
        JComboBox<ItemCombo> cmbPr = new JComboBox<>();
        for (Map<String, Object> pr : proveedores) if (JsonUtil.bool(pr, "activo")) cmbPr.addItem(new ItemCombo(JsonUtil.lng(pr, "id"), JsonUtil.str(pr, "razon_social")));
        JComboBox<ItemCombo> cmbProd = new JComboBox<>();
        for (Map<String, Object> pr : productos) if (JsonUtil.bool(pr, "activo")) cmbProd.addItem(new ItemCombo(JsonUtil.lng(pr, "id"), JsonUtil.str(pr, "codigo_sku") + " - " + JsonUtil.str(pr, "nombre")));
        JTextField tCant = new JTextField("5"), tCost = new JTextField("250.00");
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 8));
        g.add(new JLabel("Proveedor:")); g.add(cmbPr);
        g.add(new JLabel("Producto:")); g.add(cmbProd);
        g.add(new JLabel("Cantidad:")); g.add(tCant);
        g.add(new JLabel("Costo Unitario ($):")); g.add(tCost);
        if (JOptionPane.showConfirmDialog(this, g, "Emitir Orden de Compra", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ItemCombo p1 = (ItemCombo) cmbPr.getSelectedItem();
            ItemCombo p2 = (ItemCombo) cmbProd.getSelectedItem();
            ejecutarAsync(() -> service.crearOrdenCompra(p1.id, p2.id, Integer.parseInt(tCant.getText().trim()), Double.parseDouble(tCost.getText().trim())),
                    "Orden de compra emitida en Supabase.", "COMPRAS");
        }
    }

    // ======================== 6. VENTAS Y CLIENTES ========================
    private JPanel construirVentas() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Ventas Confirmadas y Clientes", "Consulta todas las ventas (incluyendo las realizadas por clientes en la tienda) y gestiona anulaciones con reverso de stock.", EstilosFenix.FUCSIA), BorderLayout.NORTH);
        EstilosFenix.estilizarTabla(tblVentas);
        JTable tblCli = new JTable(modClientes);
        EstilosFenix.estilizarTabla(tblCli);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton bAnul = EstilosFenix.boton("Anular / Devolver Venta (+Stock)", EstilosFenix.ROJO);
        bAnul.addActionListener(e -> {
            int r = tblVentas.getSelectedRow();
            if (r < 0) { EstilosFenix.info(this, "Selecciona una venta confirmada."); return; }
            String mot = JOptionPane.showInputDialog(this, "Motivo obligatorio de anulación/devolución:");
            if (mot != null && !mot.isBlank()) {
                long id = JsonUtil.lng(ventas.get(r), "id");
                ejecutarAsync(() -> service.anularVentaYDevolverStock(id, mot), "Venta anulada y stock devuelto al inventario.", "VENTAS");
            }
        });
        bar.add(bAnul);

        JSplitPane sp = new JSplitPane(JSplitPane.VERTICAL_SPLIT, new JScrollPane(tblVentas), new JScrollPane(tblCli));
        sp.setResizeWeight(0.58);
        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(sp, BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    // ======================== 7. FACTURACIÓN Y PDF ========================
    private JPanel construirFacturas() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Facturación, Registro de Pagos y PDF", "Registra pagos (efectivo, transferencia o tarjeta), exporta el comprobante PDF o anula facturas con trazabilidad.", EstilosFenix.INDIGO), BorderLayout.NORTH);
        EstilosFenix.estilizarTabla(tblFacturas);

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        bar.setOpaque(false);
        JButton bPago = EstilosFenix.boton("+ Registrar Pago", EstilosFenix.ESMERALDA);
        bPago.addActionListener(e -> registrarPagoSeleccionado());
        JButton bPdf = EstilosFenix.boton("Exportar Factura PDF", EstilosFenix.INDIGO);
        bPdf.addActionListener(e -> exportarPdfSeleccionada());
        JButton bAnul = EstilosFenix.boton("Anular Factura", EstilosFenix.ROJO);
        bAnul.addActionListener(e -> {
            int r = tblFacturas.getSelectedRow();
            if (r < 0) { EstilosFenix.info(this, "Selecciona una factura."); return; }
            String mot = JOptionPane.showInputDialog(this, "Motivo obligatorio de anulación:");
            if (mot != null && !mot.isBlank()) {
                long id = JsonUtil.lng(facturas.get(r), "id");
                ejecutarAsync(() -> service.anularFactura(id, mot), "Factura anulada con trazabilidad.", "FACT");
            }
        });
        bar.add(bPago); bar.add(bPdf); bar.add(bAnul);

        JPanel c = new JPanel(new BorderLayout(0, 8)); c.setOpaque(false);
        c.add(bar, BorderLayout.NORTH); c.add(new JScrollPane(tblFacturas), BorderLayout.CENTER);
        p.add(c, BorderLayout.CENTER);
        return p;
    }

    private void registrarPagoSeleccionado() {
        int r = tblFacturas.getSelectedRow();
        if (r < 0) { EstilosFenix.info(this, "Selecciona una factura."); return; }
        Map<String, Object> f = facturas.get(r);
        double saldo = calcularSaldo(f);
        JComboBox<String> cmbF = new JComboBox<>(new String[]{"EFECTIVO", "TRANSFERENCIA", "TARJETA_CREDITO", "TARJETA_DEBITO"});
        JTextField tM = new JTextField(String.format(Locale.US, "%.2f", saldo));
        JTextField tRef = new JTextField();
        JPanel g = new JPanel(new GridLayout(0, 2, 8, 8));
        g.add(new JLabel("Factura:")); g.add(new JLabel(JsonUtil.str(f, "numero_secuencial")));
        g.add(new JLabel("Forma de Pago:")); g.add(cmbF);
        g.add(new JLabel("Monto ($):")); g.add(tM);
        g.add(new JLabel("Referencia:")); g.add(tRef);
        if (JOptionPane.showConfirmDialog(this, g, "Registrar Pago", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            ejecutarAsync(() -> service.registrarPagoFactura(JsonUtil.lng(f, "id"), (String) cmbF.getSelectedItem(),
                    Double.parseDouble(tM.getText().trim()), tRef.getText()), "Pago registrado.", "FACT");
        }
    }

    private void exportarPdfSeleccionada() {
        int r = tblFacturas.getSelectedRow();
        if (r < 0) { EstilosFenix.info(this, "Selecciona una factura."); return; }
        Map<String, Object> f = facturas.get(r);
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new File("Factura_" + JsonUtil.str(f, "numero_secuencial") + ".pdf"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                File dest = fc.getSelectedFile();
                if (!dest.getName().toLowerCase().endsWith(".pdf")) dest = new File(dest.getAbsolutePath() + ".pdf");
                File pdf = service.exportarFacturaPdf(f, dest);
                EstilosFenix.info(this, "PDF generado en:\n" + pdf.getAbsolutePath());
                if (Desktop.isDesktopSupported()) try { Desktop.getDesktop().open(pdf); } catch (Exception ignored) {}
            } catch (Exception ex) {
                EstilosFenix.error(this, ex.getMessage());
            }
        }
    }

    // ======================== 8. CONFIGURACIÓN IVA ========================
    private JPanel construirConfig() {
        JPanel p = basePanel();
        p.add(EstilosFenix.bannerDidactico("Parámetros Tributarios (RNF-10)", "Configura el porcentaje de IVA y el código de establecimiento/punto de emisión sin recompilar.", EstilosFenix.VIOLETA), BorderLayout.NORTH);
        JPanel card = new JPanel(new GridLayout(0, 2, 10, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(20, 24, 20, 24));
        card.add(new JLabel("Porcentaje IVA (%):")); card.add(txtIva);
        card.add(new JLabel("Establecimiento (3 díg.):")); card.add(txtEstab);
        card.add(new JLabel("Punto Emisión (3 díg.):")); card.add(txtPto);
        JButton bSave = EstilosFenix.boton("Guardar en Supabase", EstilosFenix.INDIGO);
        bSave.addActionListener(e -> ejecutarAsync(
                () -> service.guardarParametrosTributarios(Double.parseDouble(txtIva.getText().trim()), txtEstab.getText().trim(), txtPto.getText().trim()),
                "Parámetros actualizados en Supabase.", "CONFIG"));
        card.add(new JLabel()); card.add(bSave);
        JPanel wrap = new JPanel(new FlowLayout(FlowLayout.LEFT));
        wrap.setOpaque(false);
        wrap.add(card);
        p.add(wrap, BorderLayout.CENTER);
        return p;
    }

    // ======================== CARGA DE DATOS ========================
    private void refrescarSeccion(String id) {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            List<Map<String, Object>> alertas, kardex, clientes;
            Map<String, String> params;
            @Override
            protected Void doInBackground() throws Exception {
                categorias = service.listarCategorias(false);
                productos = service.listarProductos(false);
                if ("DASH".equals(id)) {
                    alertas = service.listarAlertasStockMinimo();
                    ventas = service.listarVentas();
                    facturas = service.listarFacturasCompletas();
                    compras = service.listarCompras();
                } else if ("KARDEX".equals(id)) {
                    kardex = service.listarKardex();
                } else if ("COMPRAS".equals(id)) {
                    proveedores = service.listarProveedores();
                    compras = service.listarCompras();
                } else if ("VENTAS".equals(id)) {
                    ventas = service.listarVentas();
                    clientes = service.listarClientes();
                } else if ("FACT".equals(id)) {
                    facturas = service.listarFacturasCompletas();
                } else if ("CONFIG".equals(id)) {
                    params = service.obtenerParametros();
                }
                return null;
            }
            @Override
            protected void done() {
                try {
                    get();
                    renderCategorias();
                    if ("DASH".equals(id)) renderDashboard(alertas);
                    else if ("PRODS".equals(id)) renderProductos();
                    else if ("KARDEX".equals(id)) renderKardex(kardex);
                    else if ("COMPRAS".equals(id)) renderComprasYProvs();
                    else if ("VENTAS".equals(id)) renderVentasYClientes(clientes);
                    else if ("FACT".equals(id)) renderFacturas();
                    else if ("CONFIG".equals(id) && params != null) {
                        txtIva.setText(params.getOrDefault("IVA_PORCENTAJE", "15.0"));
                        txtEstab.setText(params.getOrDefault("ESTABLECIMIENTO", "001"));
                        txtPto.setText(params.getOrDefault("PUNTO_EMISION", "001"));
                    }
                } catch (Exception ex) {
                    EstilosFenix.error(AdminFrame.this, "Error sincronizando con Supabase: " + causa(ex));
                }
            }
        };
        w.execute();
    }

    private void renderDashboard(List<Map<String, Object>> alertas) {
        long activos = productos.stream().filter(p -> JsonUtil.bool(p, "activo")).count();
        double totalV = ventas.stream().filter(v -> "CONFIRMADA".equals(JsonUtil.str(v, "estado"))).mapToDouble(v -> JsonUtil.dbl(v, "total")).sum();
        long facPend = facturas.stream().filter(f -> "EMITIDA".equals(JsonUtil.str(f, "estado"))).count();
        long compPend = compras.stream().filter(c -> "EMITIDA".equals(JsonUtil.str(c, "estado"))).count();
        kpiProds.setText(String.valueOf(activos));
        kpiBajos.setText(String.valueOf(alertas == null ? 0 : alertas.size()));
        kpiVentas.setText(EstilosFenix.moneda(totalV));
        kpiFacPend.setText(String.valueOf(facPend));
        kpiCompPend.setText(String.valueOf(compPend));

        modAlertas.setRowCount(0);
        if (alertas != null) {
            for (Map<String, Object> a : alertas) {
                modAlertas.addRow(new Object[]{JsonUtil.str(a, "codigo_sku"), JsonUtil.str(a, "nombre"),
                        JsonUtil.str(a, "marca") + " " + JsonUtil.str(a, "modelo"), JsonUtil.str(a, "categoria"),
                        JsonUtil.numInt(a, "stock_actual"), JsonUtil.numInt(a, "stock_minimo")});
            }
        }
    }

    private void renderProductos() {
        String q = txtBuscarProd.getText().trim().toLowerCase();
        modProds.setRowCount(0);
        for (Map<String, Object> p : productos) {
            String sku = JsonUtil.str(p, "codigo_sku"), nom = JsonUtil.str(p, "nombre"),
                   mar = JsonUtil.str(p, "marca"), mod = JsonUtil.str(p, "modelo");
            if (!q.isEmpty() && !(sku + " " + nom + " " + mar + " " + mod).toLowerCase().contains(q)) continue;
            Map<String, Object> cat = JsonUtil.obj(p, "categorias");
            String catNom = JsonUtil.str(cat, "nombre");
            ImageIcon thumb = EstilosFenix.obtenerImagenProducto(JsonUtil.str(p, "imagen_url"), mar, mod, catNom, 56, 42);
            boolean act = JsonUtil.bool(p, "activo");
            int stk = JsonUtil.numInt(p, "stock_actual"), min = JsonUtil.numInt(p, "stock_minimo");
            modProds.addRow(new Object[]{thumb, sku, nom, mar + " " + mod, catNom,
                    JsonUtil.numInt(p, "meses_garantia") + "m", EstilosFenix.moneda(JsonUtil.dbl(p, "precio_costo")),
                    EstilosFenix.moneda(JsonUtil.dbl(p, "precio_venta")), stk + " / " + min,
                    !act ? "INACTIVO" : (stk <= min ? "STOCK BAJO" : "Activo")});
        }
    }

    private void renderCategorias() {
        modCats.setRowCount(0);
        for (Map<String, Object> c : categorias) {
            modCats.addRow(new Object[]{JsonUtil.lng(c, "id"), JsonUtil.str(c, "nombre"), JsonUtil.str(c, "descripcion"), JsonUtil.bool(c, "activo") ? "Activa" : "Inactiva"});
        }
    }

    private void renderKardex(List<Map<String, Object>> kardex) {
        modKardex.setRowCount(0);
        if (kardex == null) return;
        for (Map<String, Object> m : kardex) {
            Map<String, Object> pr = JsonUtil.obj(m, "productos");
            String f = JsonUtil.str(m, "fecha"); if (f.length() > 19) f = f.substring(0, 19).replace("T", " ");
            modKardex.addRow(new Object[]{f, JsonUtil.str(pr, "codigo_sku"), JsonUtil.str(pr, "nombre"),
                    JsonUtil.str(m, "tipo_movimiento"), JsonUtil.numInt(m, "cantidad"),
                    JsonUtil.numInt(m, "stock_anterior"), JsonUtil.numInt(m, "stock_posterior"),
                    JsonUtil.str(m, "documento_origen"), JsonUtil.str(m, "motivo")});
        }
    }

    private void renderComprasYProvs() {
        modCompras.setRowCount(0);
        for (Map<String, Object> c : compras) {
            Map<String, Object> pr = JsonUtil.obj(c, "proveedores");
            String fe = JsonUtil.str(c, "fecha_emision"); if (fe.length() > 10) fe = fe.substring(0, 10);
            String fr = JsonUtil.str(c, "fecha_recepcion"); if (fr.length() > 10) fr = fr.substring(0, 10);
            modCompras.addRow(new Object[]{JsonUtil.str(c, "numero_orden"), fe, fr.isEmpty() ? "-" : fr,
                    JsonUtil.str(pr, "razon_social"), EstilosFenix.moneda(JsonUtil.dbl(c, "total")), JsonUtil.str(c, "estado")});
        }
        modProvs.setRowCount(0);
        for (Map<String, Object> p : proveedores) {
            modProvs.addRow(new Object[]{JsonUtil.str(p, "ruc"), JsonUtil.str(p, "razon_social"),
                    JsonUtil.str(p, "telefono"), JsonUtil.str(p, "correo"), JsonUtil.bool(p, "activo") ? "Activo" : "Inactivo"});
        }
    }

    private void renderVentasYClientes(List<Map<String, Object>> clientes) {
        modVentas.setRowCount(0);
        for (Map<String, Object> v : ventas) {
            Map<String, Object> cl = JsonUtil.obj(v, "clientes");
            String f = JsonUtil.str(v, "fecha"); if (f.length() > 16) f = f.substring(0, 16).replace("T", " ");
            modVentas.addRow(new Object[]{JsonUtil.str(v, "numero_venta"), f, JsonUtil.str(cl, "nombre_razon_social"),
                    EstilosFenix.moneda(JsonUtil.dbl(v, "subtotal_gravado")), EstilosFenix.moneda(JsonUtil.dbl(v, "impuesto")),
                    EstilosFenix.moneda(JsonUtil.dbl(v, "total")), JsonUtil.str(v, "estado")});
        }
        modClientes.setRowCount(0);
        if (clientes != null) {
            for (Map<String, Object> c : clientes) {
                modClientes.addRow(new Object[]{JsonUtil.str(c, "tipo_identificacion"), JsonUtil.str(c, "identificacion"),
                        JsonUtil.str(c, "nombre_razon_social"), JsonUtil.str(c, "correo"), JsonUtil.str(c, "telefono")});
            }
        }
    }

    private void renderFacturas() {
        modFacturas.setRowCount(0);
        for (Map<String, Object> f : facturas) {
            Map<String, Object> cl = JsonUtil.obj(f, "clientes");
            Map<String, Object> ve = JsonUtil.obj(f, "ventas");
            double tot = JsonUtil.dbl(f, "total");
            double pag = JsonUtil.arr(f, "pagos").stream().mapToDouble(pg -> JsonUtil.dbl(pg, "monto")).sum();
            String fe = JsonUtil.str(f, "fecha_emision"); if (fe.length() > 16) fe = fe.substring(0, 16).replace("T", " ");
            modFacturas.addRow(new Object[]{JsonUtil.str(f, "numero_secuencial"), fe, JsonUtil.str(ve, "numero_venta"),
                    JsonUtil.str(cl, "nombre_razon_social"), EstilosFenix.moneda(tot), EstilosFenix.moneda(pag),
                    EstilosFenix.moneda(Math.max(0, tot - pag)), JsonUtil.str(f, "estado")});
        }
    }

    private double calcularSaldo(Map<String, Object> f) {
        double tot = JsonUtil.dbl(f, "total");
        double pag = JsonUtil.arr(f, "pagos").stream().mapToDouble(pg -> JsonUtil.dbl(pg, "monto")).sum();
        return Math.max(0, Math.round((tot - pag) * 100.0) / 100.0);
    }

    private JPanel basePanel() {
        JPanel p = new JPanel(new BorderLayout(14, 14));
        p.setBackground(EstilosFenix.FONDO);
        p.setBorder(new EmptyBorder(18, 22, 18, 22));
        return p;
    }

    @FunctionalInterface private interface Accion { void run() throws Exception; }

    private void ejecutarAsync(Accion acc, String okMsg, String secRefresh) {
        SwingWorker<Void, Void> w = new SwingWorker<>() {
            @Override protected Void doInBackground() throws Exception { acc.run(); return null; }
            @Override protected void done() {
                try {
                    get();
                    EstilosFenix.info(AdminFrame.this, okMsg);
                    refrescarSeccion(secRefresh);
                } catch (Exception ex) {
                    EstilosFenix.error(AdminFrame.this, causa(ex));
                }
            }
        };
        w.execute();
    }

    private String causa(Exception ex) {
        Throwable c = ex.getCause() != null ? ex.getCause() : ex;
        return c.getMessage() != null ? c.getMessage() : c.toString();
    }

    private static final class ItemCombo {
        final long id; final String label;
        ItemCombo(long id, String label) { this.id = id; this.label = label; }
        @Override public String toString() { return label; }
    }
}
