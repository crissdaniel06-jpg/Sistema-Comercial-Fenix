package com.fenix;

import com.fenix.dp.SistemaFenixService;
import com.fenix.gui.LoginFrame;
import com.fenix.md.ConexionSQLite;

import javax.swing.*;

/**
 * Punto de entrada del Sistema Comercial Fénix (Productos Electrónicos).
 * Arquitectura de 3 capas: GUI (com.fenix.gui) -> DP (com.fenix.dp) -> MD (com.fenix.md).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        try {
            ConexionSQLite.inicializarBaseDatos();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(null,
                    "Error al inicializar la base de datos SQLite:\n" + ex.getMessage(),
                    "Sistema Comercial Fénix", JOptionPane.ERROR_MESSAGE);
            return;
        }

        SistemaFenixService service = new SistemaFenixService();
        SwingUtilities.invokeLater(() -> new LoginFrame(service).setVisible(true));
    }
}
