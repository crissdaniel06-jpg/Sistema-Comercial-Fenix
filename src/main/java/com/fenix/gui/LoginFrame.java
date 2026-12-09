package com.fenix.gui;

import com.fenix.dp.SistemaFenixService;
import com.fenix.dp.Usuario;
import com.fenix.util.EstilosUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final SistemaFenixService service;
    private final JTextField txtUsuario = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);

    public LoginFrame(SistemaFenixService service) {
        this.service = service;
        setTitle("Sistema Comercial Fénix — Inicio de Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 440);
        setLocationRelativeTo(null);
        setResizable(false);
        construirUI();
    }

    private void construirUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(EstilosUI.FONDO);

        // Encabezado
        JPanel header = new JPanel(new GridLayout(2, 1, 0, 4));
        header.setBackground(EstilosUI.PRIMARIO);
        header.setBorder(new EmptyBorder(24, 24, 22, 24));
        JLabel lblTitulo = new JLabel("SISTEMA COMERCIAL FÉNIX", SwingConstants.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitulo.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Comercializadora de Productos Electrónicos", SwingConstants.CENTER);
        lblSub.setFont(EstilosUI.FUENTE_NORMAL);
        lblSub.setForeground(new Color(214, 234, 248));
        header.add(lblTitulo);
        header.add(lblSub);
        root.add(header, BorderLayout.NORTH);

        // Formulario central
        JPanel formCard = new JPanel(new GridBagLayout());
        formCard.setBackground(Color.WHITE);
        formCard.setBorder(new EmptyBorder(24, 34, 20, 34));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 4, 6, 4);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.weightx = 1.0;

        JLabel lblUser = new JLabel("Usuario:");
        lblUser.setFont(EstilosUI.FUENTE_NEGRITA);
        gc.gridx = 0; gc.gridy = 0;
        formCard.add(lblUser, gc);

        txtUsuario.setFont(EstilosUI.FUENTE_NORMAL);
        txtUsuario.setText("admin");
        gc.gridy = 1;
        formCard.add(txtUsuario, gc);

        JLabel lblPass = new JLabel("Contraseña:");
        lblPass.setFont(EstilosUI.FUENTE_NEGRITA);
        gc.gridy = 2;
        formCard.add(lblPass, gc);

        txtPassword.setFont(EstilosUI.FUENTE_NORMAL);
        txtPassword.setText("admin123");
        gc.gridy = 3;
        formCard.add(txtPassword, gc);

        JButton btnIngresar = EstilosUI.crearBoton("Ingresar al Sistema", EstilosUI.PRIMARIO_CLARO);
        btnIngresar.addActionListener(e -> autenticar());
        gc.gridy = 4;
        gc.insets = new Insets(16, 4, 8, 4);
        formCard.add(btnIngresar, gc);

        // Guía rápida de cuentas demo
        JTextArea infoDemo = new JTextArea(
                "Usuarios iniciales (pruebas por rol):\n"
                + "• admin / admin123 (Administrador)\n"
                + "• vendedor / ventas123  |  bodega / bodega123\n"
                + "• compras / compras123  |  caja / caja123");
        infoDemo.setEditable(false);
        infoDemo.setFont(EstilosUI.FUENTE_PEQUENA);
        infoDemo.setForeground(EstilosUI.TEXTO_SUAVE);
        infoDemo.setBackground(new Color(244, 246, 249));
        infoDemo.setBorder(new EmptyBorder(8, 10, 8, 10));
        gc.gridy = 5;
        gc.insets = new Insets(6, 4, 4, 4);
        formCard.add(infoDemo, gc);

        root.add(formCard, BorderLayout.CENTER);
        setContentPane(root);
        getRootPane().setDefaultButton(btnIngresar);
    }

    private void autenticar() {
        try {
            String user = txtUsuario.getText();
            String pass = new String(txtPassword.getPassword());
            Usuario u = service.iniciarSesion(user, pass);
            MainFrame main = new MainFrame(service);
            main.setVisible(true);
            dispose();
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
}
