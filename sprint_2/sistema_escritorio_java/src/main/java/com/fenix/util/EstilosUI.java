package com.fenix.util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;

/**
 * Paleta y componentes estilizados uniformes para toda la aplicación Swing (RNF-06).
 */
public final class EstilosUI {
    public static final Color PRIMARIO = new Color(21, 67, 96);
    public static final Color PRIMARIO_CLARO = new Color(36, 113, 163);
    public static final Color SIDEBAR_BG = new Color(23, 32, 42);
    public static final Color SIDEBAR_ACTIVO = new Color(36, 113, 163);
    public static final Color FONDO = new Color(244, 246, 249);
    public static final Color BLANCO = Color.WHITE;
    public static final Color TEXTO = new Color(28, 40, 51);
    public static final Color TEXTO_SUAVE = new Color(93, 109, 126);
    public static final Color EXITO = new Color(30, 132, 73);
    public static final Color PELIGRO = new Color(192, 57, 43);
    public static final Color ALERTA = new Color(214, 137, 16);
    public static final Color BORDE = new Color(213, 219, 219);

    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);

    private EstilosUI() {}

    public static JButton crearBoton(String texto, Color fondo) {
        JButton btn = new JButton(texto);
        btn.setFont(FUENTE_NEGRITA);
        btn.setForeground(Color.WHITE);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setOpaque(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(28);
        tabla.setSelectionBackground(new Color(214, 234, 248));
        tabla.setSelectionForeground(TEXTO);
        tabla.setGridColor(new Color(234, 237, 237));
        tabla.setShowHorizontalLines(true);
        tabla.setShowVerticalLines(false);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_NEGRITA);
        header.setBackground(PRIMARIO);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 32));

        DefaultTableCellRenderer cellPadding = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (c instanceof JLabel) {
                    ((JLabel) c).setBorder(new EmptyBorder(0, 6, 0, 6));
                }
                if (!sel) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 249, 250));
                }
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, cellPadding);
    }

    public static JPanel crearTarjetaKpi(String titulo, JLabel lblValor, Color acento) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 1, 1, acento),
                new EmptyBorder(14, 16, 14, 16)
        ));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(FUENTE_PEQUENA);
        lblTit.setForeground(TEXTO_SUAVE);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValor.setForeground(TEXTO);
        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public static void mostrarError(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Sistema Comercial Fénix - Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void mostrarInfo(Component parent, String mensaje) {
        JOptionPane.showMessageDialog(parent, mensaje, "Sistema Comercial Fénix", JOptionPane.INFORMATION_MESSAGE);
    }
}
