package com.fenix.gui;

import com.fenix.dp.FenixSupabaseService;
import com.fenix.dp.PerfilSesion;
import com.fenix.util.EstilosFenix;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Pantalla previa de bienvenida y acceso didáctico (NetBeans Swing).
 * Permite elegir claramente entre el Portal Administrador (admin@fenix.com)
 * y el Portal Cliente (diego@gmail.com o registro de nuevos clientes).
 */
public class PortalInicioFrame extends JFrame {
    private final FenixSupabaseService service;
    private final JTextField txtCorreo = new JTextField(20);
    private final JPasswordField txtPass = new JPasswordField(20);
    private final JButton btnEntrar = EstilosFenix.boton("Ingresar al Sistema", EstilosFenix.INDIGO);

    public PortalInicioFrame(FenixSupabaseService service) {
        this.service = service;
        setTitle("Sistema Comercial Fénix — Bienvenido (Sprint 3 • Supabase)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(980, 660);
        setMinimumSize(new Dimension(900, 620));
        setLocationRelativeTo(null);
        construirUI();
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstilosFenix.FONDO);

        // ===== ENCABEZADO HERO COLORIDO =====
        EstilosFenix.GradientPanel hero = new EstilosFenix.GradientPanel(EstilosFenix.INDIGO, EstilosFenix.FUCSIA);
        hero.setLayout(new BorderLayout(0, 6));
        hero.setBorder(new EmptyBorder(24, 32, 24, 32));

        JLabel lblBadge = new JLabel("SPRINT 3  •  CONECTADO EN VIVO A SUPABASE POSTGRESQL + STORAGE  •  PUCE");
        lblBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblBadge.setForeground(new Color(224, 242, 254));

        JLabel lblTitulo = new JLabel("SISTEMA COMERCIAL FÉNIX — Productos Electrónicos");
        lblTitulo.setFont(EstilosFenix.FUENTE_HERO);
        lblTitulo.setForeground(Color.WHITE);

        JLabel lblGuia = new JLabel("Paso 1: Elige tu tipo de cuenta (Administrador o Cliente)   →   Paso 2: Inicia sesión   →   Paso 3: Opera en tiempo real");
        lblGuia.setFont(EstilosFenix.FUENTE_NORMAL);
        lblGuia.setForeground(new Color(255, 255, 255, 235));

        hero.add(lblBadge, BorderLayout.NORTH);
        hero.add(lblTitulo, BorderLayout.CENTER);
        hero.add(lblGuia, BorderLayout.SOUTH);
        root.add(hero, BorderLayout.NORTH);

        // ===== CONTENIDO CENTRAL: 3 TARJETAS DIDÁCTICAS =====
        JPanel centro = new JPanel(new GridLayout(1, 3, 18, 18));
        centro.setBackground(EstilosFenix.FONDO);
        centro.setBorder(new EmptyBorder(24, 28, 24, 28));

        // Tarjeta 1: Administrador
        JPanel cardAdmin = crearTarjetaPerfil(
                "PORTAL ADMINISTRADOR",
                "Gestión Total e Imágenes",
                "Exclusivo para administradores del negocio:<br><br>"
                + "• CRUD de productos electrónicos y categorías<br>"
                + "• <b>Subir y cambiar fotos de productos</b> (Supabase Storage)<br>"
                + "• Control de Kárdex, ajustes y compras<br>"
                + "• Ventas, facturación PDF e IVA configurable",
                "Correo demo: admin@fenix.com<br>Clave: admin123",
                EstilosFenix.INDIGO,
                "Entrar como Administrador",
                () -> {
                    txtCorreo.setText("admin@fenix.com");
                    txtPass.setText("admin123");
                    ejecutarLogin();
                }
        );

        // Tarjeta 2: Cliente
        JPanel cardCliente = crearTarjetaPerfil(
                "PORTAL CLIENTE",
                "Tienda Electrónica y Facturas",
                "Diseñado de forma fácil y visual para clientes:<br><br>"
                + "• Ver catálogo con fotos, marcas y garantías<br>"
                + "• Agregar productos al carrito con stock real<br>"
                + "• Confirmar compra y recibir factura al instante<br>"
                + "• Pagar facturas y descargar comprobante PDF",
                "Correo demo: diego@gmail.com<br>Clave: cliente123",
                EstilosFenix.FUCSIA,
                "Entrar como Cliente (Diego)",
                () -> {
                    txtCorreo.setText("diego@gmail.com");
                    txtPass.setText("cliente123");
                    ejecutarLogin();
                }
        );

        // Tarjeta 3: Login manual + Registro Cliente
        JPanel cardAuth = new JPanel(new BorderLayout(0, 10));
        cardAuth.setBackground(Color.WHITE);
        cardAuth.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, EstilosFenix.ESMERALDA),
                new EmptyBorder(16, 18, 16, 18)
        ));

        JTabbedPane tabsAuth = new JTabbedPane();
        tabsAuth.setFont(EstilosFenix.FUENTE_NEGRITA);
        tabsAuth.addTab("Iniciar Sesión", construirPanelLogin());
        tabsAuth.addTab("Crear Cuenta Cliente", construirPanelRegistro());

        cardAuth.add(tabsAuth, BorderLayout.CENTER);

        centro.add(cardAdmin);
        centro.add(cardCliente);
        centro.add(cardAuth);
        root.add(centro, BorderLayout.CENTER);

        // Pie didáctico
        JLabel footer = new JLabel("Consejo: Solo la cuenta admin@fenix.com puede subir imágenes y modificar el catálogo; los clientes @gmail.com solo pueden comprar y consultar sus facturas.", SwingConstants.CENTER);
        footer.setFont(EstilosFenix.FUENTE_PEQUENA);
        footer.setForeground(EstilosFenix.TEXTO_SUAVE);
        footer.setBorder(new EmptyBorder(0, 16, 14, 16));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        getRootPane().setDefaultButton(btnEntrar);
    }

    private JPanel crearTarjetaPerfil(String badge, String titulo, String descHtml, String credHtml,
                                      Color acento, String txtBtn, Runnable accion) {
        JPanel card = new JPanel(new BorderLayout(0, 10));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(5, 1, 1, 1, acento),
                new EmptyBorder(18, 18, 18, 18)
        ));

        JPanel top = new JPanel(new GridLayout(2, 1, 0, 4));
        top.setOpaque(false);
        JLabel lBadge = new JLabel(badge);
        lBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lBadge.setForeground(acento);
        JLabel lTit = new JLabel(titulo);
        lTit.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lTit.setForeground(EstilosFenix.TEXTO);
        top.add(lBadge);
        top.add(lTit);

        JLabel lDesc = new JLabel("<html><div style='color:#475569;font-size:12px'>" + descHtml + "</div></html>");
        lDesc.setVerticalAlignment(SwingConstants.TOP);

        JPanel bot = new JPanel(new BorderLayout(0, 10));
        bot.setOpaque(false);
        JLabel lCred = new JLabel("<html><div style='padding:8px;background:#f4f6ff'><b>" + credHtml + "</b></div></html>");
        lCred.setFont(EstilosFenix.FUENTE_PEQUENA);
        JButton btn = EstilosFenix.boton(txtBtn, acento);
        btn.addActionListener(e -> accion.run());
        bot.add(lCred, BorderLayout.NORTH);
        bot.add(btn, BorderLayout.SOUTH);

        card.add(top, BorderLayout.NORTH);
        card.add(lDesc, BorderLayout.CENTER);
        card.add(bot, BorderLayout.SOUTH);
        return card;
    }

    private JPanel construirPanelLogin() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(12, 8, 12, 8));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        gc.gridx = 0; gc.gridy = 0;
        p.add(new JLabel("Correo electrónico:"), gc);
        txtCorreo.setFont(EstilosFenix.FUENTE_NORMAL);
        txtCorreo.setText("admin@fenix.com");
        gc.gridy = 1;
        p.add(txtCorreo, gc);

        gc.gridy = 2;
        p.add(new JLabel("Contraseña:"), gc);
        txtPass.setFont(EstilosFenix.FUENTE_NORMAL);
        txtPass.setText("admin123");
        gc.gridy = 3;
        p.add(txtPass, gc);

        btnEntrar.addActionListener(e -> ejecutarLogin());
        gc.gridy = 4;
        gc.insets = new Insets(16, 4, 6, 4);
        p.add(btnEntrar, gc);

        JLabel hint = new JLabel("<html><small style='color:#64748b'>El sistema detecta automáticamente si tu cuenta es <b>Administrador</b> o <b>Cliente</b> desde Supabase.</small></html>");
        gc.gridy = 5;
        gc.insets = new Insets(8, 4, 4, 4);
        p.add(hint, gc);

        return p;
    }

    private JPanel construirPanelRegistro() {
        JPanel p = new JPanel(new GridLayout(0, 1, 4, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(8, 8, 8, 8));

        JTextField txtNom = new JTextField();
        JComboBox<String> cmbTipo = new JComboBox<>(new String[]{"CEDULA", "RUC", "PASAPORTE"});
        JTextField txtIdent = new JTextField();
        JTextField txtMail = new JTextField();
        JPasswordField txtP = new JPasswordField();
        JButton btnReg = EstilosFenix.boton("Registrarme como Cliente", EstilosFenix.ESMERALDA);

        p.add(new JLabel("Nombre completo:")); p.add(txtNom);
        p.add(new JLabel("Tipo y N° Identificación:"));
        JPanel idRow = new JPanel(new BorderLayout(4, 0));
        idRow.setOpaque(false);
        idRow.add(cmbTipo, BorderLayout.WEST);
        idRow.add(txtIdent, BorderLayout.CENTER);
        p.add(idRow);
        p.add(new JLabel("Correo personal (@gmail.com):")); p.add(txtMail);
        p.add(new JLabel("Contraseña (mín. 6 caracteres):")); p.add(txtP);
        p.add(btnReg);

        btnReg.addActionListener(e -> {
            btnReg.setEnabled(false);
            btnReg.setText("Creando cuenta...");
            SwingWorker<PerfilSesion, Void> w = new SwingWorker<>() {
                @Override
                protected PerfilSesion doInBackground() throws Exception {
                    return service.registrarCliente(
                            txtMail.getText(), new String(txtP.getPassword()),
                            txtNom.getText(), (String) cmbTipo.getSelectedItem(),
                            txtIdent.getText(), "Quito, Ecuador", ""
                    );
                }
                @Override
                protected void done() {
                    btnReg.setEnabled(true);
                    btnReg.setText("Registrarme como Cliente");
                    try {
                        PerfilSesion ps = get();
                        if (ps != null && ps.esCliente()) {
                            EstilosFenix.info(PortalInicioFrame.this, "¡Cuenta creada en Supabase! Bienvenido " + ps.getNombre());
                            new ClienteFrame(service).setVisible(true);
                            dispose();
                        } else {
                            EstilosFenix.info(PortalInicioFrame.this,
                                    "Cuenta registrada en Supabase. Revisa tu correo para confirmar o usa diego@gmail.com para pruebas inmediatas.");
                        }
                    } catch (Exception ex) {
                        EstilosFenix.error(PortalInicioFrame.this, causa(ex));
                    }
                }
            };
            w.execute();
        });
        return p;
    }

    private void ejecutarLogin() {
        btnEntrar.setEnabled(false);
        btnEntrar.setText("Conectando a Supabase...");
        String correo = txtCorreo.getText();
        String pass = new String(txtPass.getPassword());

        SwingWorker<PerfilSesion, Void> worker = new SwingWorker<>() {
            @Override
            protected PerfilSesion doInBackground() throws Exception {
                return service.iniciarSesion(correo, pass);
            }

            @Override
            protected void done() {
                btnEntrar.setEnabled(true);
                btnEntrar.setText("Ingresar al Sistema");
                try {
                    PerfilSesion perfil = get();
                    if (perfil.esAdmin()) {
                        new AdminFrame(service).setVisible(true);
                        dispose();
                    } else if (perfil.esCliente()) {
                        new ClienteFrame(service).setVisible(true);
                        dispose();
                    } else {
                        EstilosFenix.error(PortalInicioFrame.this, "Tu cuenta no tiene un perfil asignado en Fénix.");
                    }
                } catch (Exception ex) {
                    EstilosFenix.error(PortalInicioFrame.this, causa(ex));
                }
            }
        };
        worker.execute();
    }

    private String causa(Exception ex) {
        Throwable c = ex.getCause() != null ? ex.getCause() : ex;
        return c.getMessage() != null ? c.getMessage() : c.toString();
    }
}
