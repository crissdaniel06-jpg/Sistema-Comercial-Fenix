package com.fenix.util;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URI;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class EstilosFenix {
    public static final Color INDIGO = new Color(79, 70, 229);
    public static final Color INDIGO_OSCURO = new Color(49, 46, 129);
    public static final Color VIOLETA = new Color(124, 58, 237);
    public static final Color FUCSIA = new Color(236, 72, 153);
    public static final Color CYAN = new Color(6, 182, 212);
    public static final Color ESMERALDA = new Color(16, 185, 129);
    public static final Color NARANJA = new Color(249, 115, 22);
    public static final Color ROJO = new Color(220, 38, 38);
    public static final Color FONDO = new Color(243, 245, 255);
    public static final Color TEXTO = new Color(20, 27, 45);
    public static final Color TEXTO_SUAVE = new Color(91, 103, 132);
    public static final Color BORDE = new Color(220, 227, 246);

    public static final Font FUENTE_HERO = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font FUENTE_TITULO = new Font("Segoe UI", Font.BOLD, 19);
    public static final Font FUENTE_SUBTITULO = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font FUENTE_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_NEGRITA = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FUENTE_PEQUENA = new Font("Segoe UI", Font.PLAIN, 11);

    private static final Map<String, ImageIcon> CACHE_IMAGENES = new ConcurrentHashMap<>();

    private EstilosFenix() {}

    public static String moneda(double v) {
        return String.format(Locale.US, "$ %.2f", v);
    }

    public static class GradientPanel extends JPanel {
        private final Color c1;
        private final Color c2;

        public GradientPanel(Color c1, Color c2) {
            this.c1 = c1;
            this.c2 = c2;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
            g2.setPaint(new GradientPaint(0, 0, c1, getWidth(), getHeight(), c2));
            g2.fillRect(0, 0, getWidth(), getHeight());
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static JButton boton(String texto, Color fondo) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground() != null ? getBackground() : fondo;
                if (getModel().isPressed()) g2.setColor(base.darker());
                else if (getModel().isRollover()) g2.setColor(base.brighter());
                else g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FUENTE_NEGRITA);
        btn.setForeground(Color.WHITE);
        btn.setBackground(fondo);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static JButton botonSecundario(String texto) {
        JButton btn = new JButton(texto) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = getBackground() != null ? getBackground() : new Color(238, 242, 255);
                if (getModel().isPressed()) g2.setColor(new Color(214, 222, 255));
                else if (getModel().isRollover()) g2.setColor(new Color(224, 231, 255));
                else g2.setColor(base);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(new Color(199, 210, 254));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FUENTE_NEGRITA);
        btn.setForeground(INDIGO_OSCURO);
        btn.setBackground(new Color(238, 242, 255));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static JPanel tarjetaKpi(String titulo, JLabel lblValor, Color c1, Color c2) {
        GradientPanel card = new GradientPanel(c1, c2);
        card.setLayout(new BorderLayout(0, 6));
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        JLabel lblT = new JLabel(titulo);
        lblT.setFont(new Font("Segoe UI", Font.BOLD, 11));
        lblT.setForeground(new Color(255, 255, 255, 225));
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblValor.setForeground(Color.WHITE);
        card.add(lblT, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    public static JPanel bannerDidactico(String titulo, String guia, Color acento) {
        JPanel p = new JPanel(new BorderLayout(0, 3));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 1, 1, acento),
                new EmptyBorder(10, 14, 10, 14)
        ));
        JLabel l1 = new JLabel(titulo);
        l1.setFont(FUENTE_SUBTITULO);
        l1.setForeground(acento.darker());
        JLabel l2 = new JLabel("<html>" + guia + "</html>");
        l2.setFont(FUENTE_PEQUENA);
        l2.setForeground(TEXTO_SUAVE);
        p.add(l1, BorderLayout.NORTH);
        p.add(l2, BorderLayout.CENTER);
        return p;
    }

    public static void estilizarTabla(JTable tabla) {
        tabla.setFont(FUENTE_NORMAL);
        tabla.setRowHeight(36);
        tabla.setSelectionBackground(new Color(224, 231, 255));
        tabla.setSelectionForeground(TEXTO);
        tabla.setGridColor(new Color(238, 242, 255));
        tabla.setShowVerticalLines(false);
        tabla.setFillsViewportHeight(true);

        JTableHeader header = tabla.getTableHeader();
        header.setFont(FUENTE_NEGRITA);
        header.setBackground(INDIGO_OSCURO);
        header.setForeground(Color.WHITE);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                l.setOpaque(true);
                l.setBackground(INDIGO_OSCURO);
                l.setForeground(Color.WHITE);
                l.setFont(FUENTE_NEGRITA);
                l.setHorizontalAlignment(SwingConstants.LEFT);
                l.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, new Color(67, 56, 202)),
                        new EmptyBorder(6, 10, 6, 10)
                ));
                return l;
            }
        });

        DefaultTableCellRenderer pad = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val, boolean sel,
                                                           boolean focus, int row, int col) {
                Component c = super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                if (c instanceof JLabel l) l.setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!sel) c.setBackground(row % 2 == 0 ? Color.WHITE : new Color(248, 250, 255));
                return c;
            }
        };
        tabla.setDefaultRenderer(Object.class, pad);
    }

    public static ImageIcon obtenerImagenProducto(String url, String marca, String modelo, String categoria, int w, int h) {
        String key = (url == null ? "" : url) + "|" + marca + "|" + modelo + "|" + w + "x" + h;
        if (CACHE_IMAGENES.containsKey(key)) return CACHE_IMAGENES.get(key);

        if (url != null && !url.isBlank() && url.startsWith("http")) {
            try {
                BufferedImage img = ImageIO.read(URI.create(url).toURL());
                if (img != null) {
                    Image scaled = img.getScaledInstance(w, h, Image.SCALE_SMOOTH);
                    ImageIcon icon = new ImageIcon(scaled);
                    CACHE_IMAGENES.put(key, icon);
                    return icon;
                }
            } catch (Exception ignored) {}
        }
        ImageIcon fallback = generarArteProducto(marca, modelo, categoria, w, h);
        CACHE_IMAGENES.put(key, fallback);
        return fallback;
    }

    public static void limpiarCacheImagenes() {
        CACHE_IMAGENES.clear();
    }

    public static ImageIcon generarArteProducto(String marca, String modelo, String categoria, int w, int h) {
        BufferedImage bi = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = bi.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        String cat = categoria == null ? "" : categoria.toLowerCase();
        Color c1 = INDIGO, c2 = FUCSIA;
        String tag = "TECH";
        if (cat.contains("comput")) { c1 = INDIGO; c2 = CYAN; tag = "LAPTOP"; }
        else if (cat.contains("telefon")) { c1 = VIOLETA; c2 = FUCSIA; tag = "MOVIL"; }
        else if (cat.contains("audio") || cat.contains("video")) { c1 = NARANJA; c2 = FUCSIA; tag = "AUDIO/TV"; }
        else if (cat.contains("perif") || cat.contains("monit")) { c1 = ESMERALDA; c2 = CYAN; tag = "MONITOR"; }
        else if (cat.contains("comp") || cat.contains("acces")) { c1 = new Color(2, 132, 199); c2 = INDIGO; tag = "ACCESORIO"; }

        g2.setPaint(new GradientPaint(0, 0, c1, w, h, c2));
        g2.fillRoundRect(0, 0, w, h, 14, 14);
        g2.setColor(new Color(255, 255, 255, 40));
        g2.fillOval(w - h / 2, -h / 4, h, h);

        g2.setColor(Color.WHITE);
        int fontTag = Math.max(9, h / 8);
        g2.setFont(new Font("Segoe UI", Font.BOLD, fontTag));
        FontMetrics fm1 = g2.getFontMetrics();
        g2.drawString(tag, (w - fm1.stringWidth(tag)) / 2, h / 3);

        if (w >= 90) {
            String m = marca == null ? "FÉNIX" : marca;
            g2.setFont(new Font("Segoe UI", Font.BOLD, Math.max(12, h / 6)));
            FontMetrics fm2 = g2.getFontMetrics();
            g2.drawString(m, (w - fm2.stringWidth(m)) / 2, (int) (h * 0.62));

            String mod = modelo == null ? "" : modelo;
            if (mod.length() > 16) mod = mod.substring(0, 15) + "…";
            g2.setFont(new Font("Segoe UI", Font.PLAIN, Math.max(10, h / 9)));
            g2.setColor(new Color(255, 255, 255, 220));
            FontMetrics fm3 = g2.getFontMetrics();
            g2.drawString(mod, (w - fm3.stringWidth(mod)) / 2, (int) (h * 0.80));
        }
        g2.dispose();
        return new ImageIcon(bi);
    }

    public static void info(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Sistema Comercial Fénix", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void error(Component p, String msg) {
        JOptionPane.showMessageDialog(p, msg, "Sistema Comercial Fénix — Aviso", JOptionPane.ERROR_MESSAGE);
    }
}
