package com.fenix.gui;

import com.fenix.dp.RolUsuario;
import com.fenix.dp.SistemaFenixService;
import com.fenix.dp.Usuario;
import com.fenix.util.EstilosUI;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel exclusivo de Administrador:
 * Gestión de Usuarios/Roles (RF-SEG-01) y Parametrización Tributaria (IVA configurable - RNF-10).
 */
public class UsuariosConfigPanel extends JPanel {
    private final SistemaFenixService service;

    private final DefaultTableModel modelUsuarios;
    private final JTable tblUsuarios;
    private List<Usuario> usuariosActuales;

    private final JTextField txtIva = new JTextField(8);
    private final JTextField txtEstab = new JTextField(6);
    private final JTextField txtPto = new JTextField(6);

    public UsuariosConfigPanel(SistemaFenixService service) {
        this.service = service;
        setLayout(new BorderLayout(12, 12));
        setBackground(EstilosUI.FONDO);
        setBorder(new EmptyBorder(16, 18, 16, 18));

        JLabel lblTit = new JLabel("Seguridad, Usuarios y Parámetros Tributarios");
        lblTit.setFont(EstilosUI.FUENTE_TITULO);
        lblTit.setForeground(EstilosUI.TEXTO);
        add(lblTit, BorderLayout.NORTH);

        modelUsuarios = new DefaultTableModel(new String[]{
                "ID", "Usuario", "Nombre Completo", "Correo", "Rol", "Estado"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblUsuarios = new JTable(modelUsuarios);
        EstilosUI.estilizarTabla(tblUsuarios);

        // Panel Usuarios
        JPanel pnlUsers = new JPanel(new BorderLayout(8, 8));
        pnlUsers.setBackground(Color.WHITE);
        pnlUsers.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(EstilosUI.BORDE),
                new EmptyBorder(12, 12, 12, 12)
        ));
        JPanel topU = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        topU.setOpaque(false);
        JButton btnNuevo = EstilosUI.crearBoton("+ Nuevo Usuario", EstilosUI.EXITO);
        btnNuevo.addActionListener(e -> abrirDialogoUsuario(null));
        JButton btnEditar = EstilosUI.crearBoton("Editar Usuario", EstilosUI.PRIMARIO);
        btnEditar.addActionListener(e -> {
            int r = tblUsuarios.getSelectedRow();
            if (r < 0) { EstilosUI.mostrarInfo(this, "Seleccione un usuario."); return; }
            abrirDialogoUsuario(usuariosActuales.get(r));
        });
        topU.add(btnNuevo);
        topU.add(btnEditar);
        pnlUsers.add(topU, BorderLayout.NORTH);
        pnlUsers.add(new JScrollPane(tblUsuarios), BorderLayout.CENTER);

        // Panel Parámetros Tributarios (RNF-10)
        JPanel pnlParam = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        pnlParam.setBackground(Color.WHITE);
        pnlParam.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createTitledBorder("Parámetros Tributarios Configurables (RNF-10)"),
                new EmptyBorder(8, 10, 8, 10)
        ));
        pnlParam.add(new JLabel("IVA vigente (%):"));
        pnlParam.add(txtIva);
        pnlParam.add(new JLabel("Establecimiento (3 díg.):"));
        pnlParam.add(txtEstab);
        pnlParam.add(new JLabel("Punto Emisión (3 díg.):"));
        pnlParam.add(txtPto);
        JButton btnGuardarParam = EstilosUI.crearBoton("Guardar Parámetros", EstilosUI.PRIMARIO_CLARO);
        btnGuardarParam.addActionListener(e -> guardarParametros());
        pnlParam.add(btnGuardarParam);

        add(pnlUsers, BorderLayout.CENTER);
        add(pnlParam, BorderLayout.SOUTH);
    }

    public void refrescar() {
        try {
            usuariosActuales = service.listarUsuarios();
            modelUsuarios.setRowCount(0);
            for (Usuario u : usuariosActuales) {
                modelUsuarios.addRow(new Object[]{
                        u.getId(), u.getNombreUsuario(), u.getNombreCompleto(),
                        u.getCorreo(), u.getRol().getEtiqueta(), u.isActivo() ? "Activo" : "Inactivo"
                });
            }
            txtIva.setText(String.valueOf(service.obtenerPorcentajeIva()));
            txtEstab.setText(service.obtenerEstablecimiento());
            txtPto.setText(service.obtenerPuntoEmision());
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }

    private void abrirDialogoUsuario(Usuario existente) {
        JTextField txtUser = new JTextField(existente != null ? existente.getNombreUsuario() : "", 18);
        txtUser.setEnabled(existente == null);
        JTextField txtNom = new JTextField(existente != null ? existente.getNombreCompleto() : "", 18);
        JTextField txtCor = new JTextField(existente != null ? existente.getCorreo() : "", 18);
        JComboBox<RolUsuario> cmbRol = new JComboBox<>(RolUsuario.values());
        if (existente != null) cmbRol.setSelectedItem(existente.getRol());
        JPasswordField txtPass = new JPasswordField(18);
        JCheckBox chkAct = new JCheckBox("Activo", existente == null || existente.isActivo());

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        panel.add(new JLabel("Nombre de Usuario:*")); panel.add(txtUser);
        panel.add(new JLabel("Nombre Completo:*")); panel.add(txtNom);
        panel.add(new JLabel("Correo:")); panel.add(txtCor);
        panel.add(new JLabel("Rol:")); panel.add(cmbRol);
        panel.add(new JLabel(existente == null ? "Contraseña:* (mín. 6)" : "Nueva Contraseña (opc.):")); panel.add(txtPass);
        panel.add(new JLabel("Estado:")); panel.add(chkAct);

        int res = JOptionPane.showConfirmDialog(this, panel,
                existente == null ? "Nuevo Usuario" : "Editar Usuario", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                Usuario u = existente != null ? existente : new Usuario();
                if (existente == null) u.setNombreUsuario(txtUser.getText());
                u.setNombreCompleto(txtNom.getText());
                u.setCorreo(txtCor.getText());
                u.setRol((RolUsuario) cmbRol.getSelectedItem());
                u.setActivo(chkAct.isSelected());
                service.guardarUsuario(u, new String(txtPass.getPassword()));
                refrescar();
                EstilosUI.mostrarInfo(this, "Usuario guardado correctamente.");
            } catch (Exception ex) {
                EstilosUI.mostrarError(this, ex.getMessage());
            }
        }
    }

    private void guardarParametros() {
        try {
            double iva = Double.parseDouble(txtIva.getText().trim());
            service.actualizarParametrosTributarios(iva, txtEstab.getText().trim(), txtPto.getText().trim());
            EstilosUI.mostrarInfo(this, "Parámetros tributarios actualizados correctamente.");
        } catch (NumberFormatException nfe) {
            EstilosUI.mostrarError(this, "El IVA debe ser un número válido (ej. 15.0).");
        } catch (Exception ex) {
            EstilosUI.mostrarError(this, ex.getMessage());
        }
    }
}
