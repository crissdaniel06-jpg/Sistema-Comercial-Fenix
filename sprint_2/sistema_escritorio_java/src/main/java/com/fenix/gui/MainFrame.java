package com.fenix.gui;

import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.dp.Usuario;
import com.fenix.util.EstilosUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Ventana principal con navegación lateral controlada por roles RBAC (RNF-03).
 */
public class MainFrame extends JFrame {
    private final SistemaFenixService service;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contenedorVistas = new JPanel(cardLayout);
    private final Map<String, JButton> botonesMenu = new LinkedHashMap<>();

    private final DashboardPanel dashboardPanel;
    private final InventarioPanel inventarioPanel;
    private final ComprasPanel comprasPanel;
    private final VentasPanel ventasPanel;
    private final FacturacionPanel facturacionPanel;
    private final UsuariosConfigPanel usuariosPanel;

    public MainFrame(SistemaFenixService service) {
        this.service = service;
        Usuario u = service.getUsuarioActual();

        setTitle("Sistema Comercial Fénix — " + u.getNombreCompleto() + " [" + u.getRol().getEtiqueta() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 760);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        dashboardPanel = new DashboardPanel(service);
        inventarioPanel = new InventarioPanel(service);
        comprasPanel = new ComprasPanel(service);
        ventasPanel = new VentasPanel(service);
        facturacionPanel = new FacturacionPanel(service);
        usuariosPanel = service.tienePermiso(RolUsuario.ADMINISTRADOR) ? new UsuariosConfigPanel(service) : null;

        construirUI(u);
        mostrarVista("DASHBOARD");
    }

    private void construirUI(Usuario u) {
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar oscuro moderno
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(EstilosUI.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));

        JPanel brand = new JPanel(new GridLayout(3, 1, 0, 2));
        brand.setBackground(EstilosUI.PRIMARIO);
        brand.setBorder(new EmptyBorder(18, 16, 16, 16));
        JLabel lblBrand = new JLabel("FÉNIX TECH");
        lblBrand.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblBrand.setForeground(Color.WHITE);
        JLabel lblUser = new JLabel(u.getNombreCompleto());
        lblUser.setFont(EstilosUI.FUENTE_NEGRITA);
        lblUser.setForeground(new Color(214, 234, 248));
        JLabel lblRol = new JLabel("Rol: " + u.getRol().getEtiqueta());
        lblRol.setFont(EstilosUI.FUENTE_PEQUENA);
        lblRol.setForeground(new Color(174, 214, 241));
        brand.add(lblBrand);
        brand.add(lblUser);
        brand.add(lblRol);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setOpaque(false);
        navList.setBorder(new EmptyBorder(14, 10, 14, 10));

        agregarModulo(navList, "DASHBOARD", "Panel Principal", dashboardPanel);
        agregarModulo(navList, "INVENTARIO", "Inventario", inventarioPanel);

        if (service.tienePermiso(RolUsuario.COMPRADOR, RolUsuario.BODEGUERO)) {
            agregarModulo(navList, "COMPRAS", "Compras", comprasPanel);
        }
        if (service.tienePermiso(RolUsuario.VENDEDOR, RolUsuario.FACTURADOR)) {
            agregarModulo(navList, "VENTAS", "Ventas", ventasPanel);
        }
        if (service.tienePermiso(RolUsuario.FACTURADOR, RolUsuario.VENDEDOR)) {
            agregarModulo(navList, "FACTURACION", "Facturación", facturacionPanel);
        }
        if (usuariosPanel != null) {
            agregarModulo(navList, "USUARIOS", "Usuarios y Config.", usuariosPanel);
        }

        sidebar.add(navList, BorderLayout.CENTER);

        JPanel foot = new JPanel(new BorderLayout());
        foot.setOpaque(false);
        foot.setBorder(new EmptyBorder(12, 12, 16, 12));
        JButton btnSalir = EstilosUI.crearBoton("Cerrar Sesión", EstilosUI.PELIGRO);
        btnSalir.addActionListener(e -> {
            service.cerrarSesion();
            dispose();
            new LoginFrame(service).setVisible(true);
        });
        foot.add(btnSalir, BorderLayout.CENTER);
        sidebar.add(foot, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);
        root.add(contenedorVistas, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void agregarModulo(JPanel navList, String clave, String etiqueta, JPanel vista) {
        contenedorVistas.add(vista, clave);
        JButton btn = new JButton("  " + etiqueta);
        btn.setFont(EstilosUI.FUENTE_NEGRITA);
        btn.setForeground(Color.WHITE);
        btn.setBackground(EstilosUI.SIDEBAR_BG);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setPreferredSize(new Dimension(210, 42));
        btn.setBorder(new EmptyBorder(8, 12, 8, 12));
        btn.addActionListener(e -> mostrarVista(clave));

        navList.add(btn);
        navList.add(Box.createVerticalStrut(6));
        botonesMenu.put(clave, btn);
    }

    private void mostrarVista(String clave) {
        for (Map.Entry<String, JButton> e : botonesMenu.entrySet()) {
            e.getValue().setBackground(e.getKey().equals(clave) ? EstilosUI.SIDEBAR_ACTIVO : EstilosUI.SIDEBAR_BG);
        }
        cardLayout.show(contenedorVistas, clave);
        switch (clave) {
            case "DASHBOARD" -> dashboardPanel.refrescar();
            case "INVENTARIO" -> inventarioPanel.refrescar();
            case "COMPRAS" -> comprasPanel.refrescar();
            case "VENTAS" -> ventasPanel.refrescar();
            case "FACTURACION" -> facturacionPanel.refrescar();
            case "USUARIOS" -> { if (usuariosPanel != null) usuariosPanel.refrescar(); }
        }
    }
}
