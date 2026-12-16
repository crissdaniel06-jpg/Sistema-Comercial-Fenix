package com.fenix;

import com.fenix.dp.FenixSupabaseService;
import com.fenix.gui.PortalInicioFrame;

import javax.swing.*;

/**
 * Punto de entrada del Sistema Comercial Fénix — Sprint 3 (NetBeans Java Swing + Supabase).
 */
public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        FenixSupabaseService service = new FenixSupabaseService();
        SwingUtilities.invokeLater(() -> new PortalInicioFrame(service).setVisible(true));
    }
}
