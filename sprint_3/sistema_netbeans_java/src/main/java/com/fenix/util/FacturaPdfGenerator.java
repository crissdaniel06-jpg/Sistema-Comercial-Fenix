package com.fenix.util;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Generador nativo de comprobantes PDF 1.4 para facturas de Supabase (RF-FAC-03).
 */
public final class FacturaPdfGenerator {

    private FacturaPdfGenerator() {}

    public static File generarDesdeMapa(Map<String, Object> factura, File destino) throws IOException {
        if (destino.getParentFile() != null) destino.getParentFile().mkdirs();
        Map<String, Object> cli = JsonUtil.obj(factura, "clientes");
        Map<String, Object> venta = JsonUtil.obj(factura, "ventas");
        List<Map<String, Object>> detalles = JsonUtil.arr(venta, "detalle_venta");
        List<Map<String, Object>> pagos = JsonUtil.arr(factura, "pagos");

        StringBuilder st = new StringBuilder();
        // Encabezado colorido índigo
        st.append("0.31 0.27 0.90 rg\n36 742 540 62 re f\n1 1 1 rg\n");
        txt(st, "F2", 16, 48, 782, "SISTEMA COMERCIAL FENIX");
        txt(st, "F1", 9, 48, 767, "Comercializadora de Productos Electronicos - Quito, Ecuador");
        txt(st, "F1", 8.5, 48, 754, "RUC Emisor: 1790012345001  |  admin@fenix.com  |  Supabase Cloud");

        txt(st, "F2", 11, 392, 782, "FACTURA COMERCIAL");
        txt(st, "F2", 11, 392, 766, "No. " + JsonUtil.str(factura, "numero_secuencial"));
        txt(st, "F1", 8.5, 392, 752, "Estado: " + JsonUtil.str(factura, "estado"));

        if ("ANULADA".equalsIgnoreCase(JsonUtil.str(factura, "estado"))) {
            st.append("0.82 0.12 0.15 rg\n");
            txt(st, "F2", 13, 205, 724, "*** FACTURA ANULADA ***");
        }

        // Datos cliente
        st.append("0.12 0.16 0.24 rg\n0.80 0.83 0.90 RG 0.8 w\n36 645 540 60 re S\n");
        txt(st, "F2", 9, 46, 692, "DATOS DEL CLIENTE Y EMISION");
        txt(st, "F1", 8.5, 46, 678, "Cliente: " + trunc(JsonUtil.str(cli, "nombre_razon_social"), 46));
        txt(st, "F1", 8.5, 46, 665, "Identificacion: " + JsonUtil.str(cli, "identificacion"));
        txt(st, "F1", 8.5, 46, 652, "Direccion: " + trunc(JsonUtil.str(cli, "direccion"), 48));

        String fecha = JsonUtil.str(factura, "fecha_emision");
        if (fecha.length() > 19) fecha = fecha.substring(0, 19).replace("T", " ");
        txt(st, "F1", 8.5, 350, 678, "Fecha Emision: " + fecha);
        txt(st, "F1", 8.5, 350, 665, "Ref. Venta: " + JsonUtil.str(venta, "numero_venta"));
        txt(st, "F1", 8.5, 350, 652, "Correo: " + trunc(JsonUtil.str(cli, "correo"), 30));

        // Tabla
        double y = 626;
        st.append("0.93 0.94 1.00 rg\n36 ").append(fmt(y - 4)).append(" 540 18 re f\n");
        st.append("0.31 0.27 0.90 RG 0.8 w\n36 ").append(fmt(y - 4)).append(" 540 18 re S\n");
        st.append("0.15 0.16 0.35 rg\n");
        txt(st, "F2", 8.2, 42, y + 2, "SKU");
        txt(st, "F2", 8.2, 102, y + 2, "PRODUCTO / MARCA / MODELO");
        txt(st, "F2", 8.2, 290, y + 2, "SERIE / GARANTIA");
        txt(st, "F2", 8.2, 405, y + 2, "CANT");
        txt(st, "F2", 8.2, 440, y + 2, "P.UNIT");
        txt(st, "F2", 8.2, 488, y + 2, "DESC");
        txt(st, "F2", 8.2, 530, y + 2, "SUBTOTAL");

        y -= 18;
        st.append("0.15 0.18 0.22 rg\n");
        for (Map<String, Object> d : detalles) {
            if (y < 185) break;
            Map<String, Object> prod = JsonUtil.obj(d, "productos");
            String desc = JsonUtil.str(prod, "nombre") + " (" + JsonUtil.str(prod, "marca") + " " + JsonUtil.str(prod, "modelo") + ")";
            String sn = JsonUtil.str(d, "numero_serie");
            String gar = (sn.isEmpty() ? "" : "S/N:" + sn + " | ") + JsonUtil.numInt(prod, "meses_garantia") + "m gar.";

            txt(st, "F1", 8, 42, y, trunc(JsonUtil.str(prod, "codigo_sku"), 11));
            txt(st, "F1", 8, 102, y, trunc(desc, 36));
            txt(st, "F1", 7.8, 290, y, trunc(gar, 22));
            txt(st, "F1", 8, 412, y, String.valueOf(JsonUtil.numInt(d, "cantidad")));
            txt(st, "F1", 8, 440, y, money(JsonUtil.dbl(d, "precio_unitario")));
            txt(st, "F1", 8, 486, y, money(JsonUtil.dbl(d, "descuento_linea")));
            txt(st, "F1", 8, 526, y, money(JsonUtil.dbl(d, "subtotal")));

            st.append("0.88 0.90 0.94 RG 0.5 w\n36 ").append(fmt(y - 5)).append(" m 576 ").append(fmt(y - 5)).append(" l S\n");
            st.append("0.15 0.18 0.22 rg\n");
            y -= 17;
        }

        double yBox = Math.max(140, Math.min(y - 14, 240));
        double total = JsonUtil.dbl(factura, "total");
        double pagado = 0;
        for (Map<String, Object> p : pagos) pagado += JsonUtil.dbl(p, "monto");
        double saldo = Math.max(0, total - pagado);

        st.append("0.80 0.83 0.90 RG 0.8 w\n36 ").append(fmt(yBox - 92)).append(" 310 100 re S\n");
        txt(st, "F2", 8.8, 46, yBox - 4, "FORMAS DE PAGO REGISTRADAS");
        double py = yBox - 20;
        if (pagos.isEmpty()) {
            txt(st, "F1", 8.2, 46, py, "Pendiente de pago (Saldo: " + money(saldo) + ")");
        } else {
            for (Map<String, Object> p : pagos) {
                if (py < yBox - 85) break;
                String lp = JsonUtil.str(p, "forma_pago") + " | " + money(JsonUtil.dbl(p, "monto"))
                        + (JsonUtil.str(p, "referencia").isEmpty() ? "" : " | Ref: " + JsonUtil.str(p, "referencia"));
                txt(st, "F1", 8, 46, py, trunc(lp, 55));
                py -= 13;
            }
            txt(st, "F2", 8.2, 46, yBox - 84, "Pagado: " + money(pagado) + "   |   Saldo: " + money(saldo));
        }

        st.append("0.96 0.97 1.00 rg\n360 ").append(fmt(yBox - 92)).append(" 216 100 re f\n");
        st.append("0.31 0.27 0.90 RG 0.9 w\n360 ").append(fmt(yBox - 92)).append(" 216 100 re S\n");
        st.append("0.15 0.18 0.22 rg\n");
        txt(st, "F1", 8.5, 370, yBox - 6, "Subtotal Gravado IVA:");
        txt(st, "F1", 8.5, 505, yBox - 6, money(JsonUtil.dbl(factura, "subtotal_gravado")));
        txt(st, "F1", 8.5, 370, yBox - 21, "Subtotal Tarifa 0%:");
        txt(st, "F1", 8.5, 505, yBox - 21, money(JsonUtil.dbl(factura, "subtotal_cero")));
        txt(st, "F1", 8.5, 370, yBox - 36, "Descuento Total:");
        txt(st, "F1", 8.5, 505, yBox - 36, money(JsonUtil.dbl(factura, "descuento_total")));
        txt(st, "F1", 8.5, 370, yBox - 51, String.format(Locale.US, "IVA (%.0f%%):", JsonUtil.dbl(factura, "iva_porcentaje")));
        txt(st, "F1", 8.5, 505, yBox - 51, money(JsonUtil.dbl(factura, "iva")));

        st.append("0.31 0.27 0.90 rg\n360 ").append(fmt(yBox - 92)).append(" 216 24 re f\n1 1 1 rg\n");
        txt(st, "F2", 10, 370, yBox - 83, "TOTAL A PAGAR:");
        txt(st, "F2", 10, 500, yBox - 83, money(total));

        st.append("0.40 0.45 0.55 rg\n");
        txt(st, "F1", 7.8, 36, 46, "Conserve este comprobante como respaldo de la garantia comercial — Sistema Comercial Fenix (PUCE).");

        byte[] pdf = ensamblar(st.toString().getBytes(StandardCharsets.ISO_8859_1));
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            fos.write(pdf);
        }
        return destino;
    }

    private static byte[] ensamblar(byte[] stream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offs = new ArrayList<>();
        w(out, "%PDF-1.4\n");
        offs.add(out.size()); w(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");
        offs.add(out.size()); w(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");
        offs.add(out.size()); w(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 820] /Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>\nendobj\n");
        offs.add(out.size()); w(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");
        offs.add(out.size()); w(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");
        offs.add(out.size()); w(out, "6 0 obj\n<< /Length " + stream.length + " >>\nstream\n");
        out.write(stream);
        w(out, "\nendstream\nendobj\n");
        int xref = out.size();
        w(out, "xref\n0 " + (offs.size() + 1) + "\n0000000000 65535 f \n");
        for (int o : offs) w(out, String.format(Locale.US, "%010d 00000 n \n", o));
        w(out, "trailer\n<< /Size " + (offs.size() + 1) + " /Root 1 0 R >>\nstartxref\n" + xref + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void w(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static void txt(StringBuilder sb, String f, double sz, double x, double y, String t) {
        sb.append("BT /").append(f).append(" ").append(fmt(sz)).append(" Tf ")
          .append(fmt(x)).append(" ").append(fmt(y)).append(" Td (").append(esc(t)).append(") Tj ET\n");
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u")
                .replace("Á", "A").replace("É", "E").replace("Í", "I").replace("Ó", "O").replace("Ú", "U")
                .replace("ñ", "n").replace("Ñ", "N")
                .replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static String trunc(String s, int m) { return s.length() <= m ? s : s.substring(0, m - 3) + "..."; }
    private static String money(double v) { return String.format(Locale.US, "$%.2f", v); }
    private static String fmt(double v) { return String.format(Locale.US, "%.2f", v); }
}
