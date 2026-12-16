package com.fenix.util;

import com.fenix.dp.DetalleVenta;
import com.fenix.dp.Factura;
import com.fenix.dp.Pago;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Generador nativo de comprobantes PDF 1.4 para Facturas (RF-FAC-03)
 * sin dependencias externas. Produce archivos PDF estándar listos para imprimir.
 */
public final class FacturaPdfGenerator {

    private FacturaPdfGenerator() {}

    public static File generarFacturaPdf(Factura factura, File destino) throws IOException {
        if (destino.getParentFile() != null) {
            destino.getParentFile().mkdirs();
        }
        StringBuilder stream = new StringBuilder();

        // Fondo encabezado azul oscuro
        stream.append("0.106 0.310 0.447 rg\n");
        stream.append("36 742 540 62 re f\n");

        // Título empresa
        stream.append("1 1 1 rg\n");
        texto(stream, "F2", 16, 48, 782, "SISTEMA COMERCIAL FENIX");
        texto(stream, "F1", 9, 48, 767, "Comercializadora de Productos Electronicos - Quito, Ecuador");
        texto(stream, "F1", 8.5, 48, 754, "RUC Emisor: 1790012345001  |  Tel: (02) 299-1700  |  ventas@fenix-tech.ec");

        // Recuadro número de factura
        texto(stream, "F2", 11, 392, 782, "FACTURA COMERCIAL");
        texto(stream, "F2", 11, 392, 766, "No. " + safe(factura.getNumeroSecuencial()));
        texto(stream, "F1", 8.5, 392, 752, "Estado: " + safe(factura.getEstado()));

        // Marca visual si está ANULADA
        if ("ANULADA".equalsIgnoreCase(factura.getEstado())) {
            stream.append("0.75 0.12 0.12 rg\n");
            texto(stream, "F2", 13, 210, 725, "*** DOCUMENTO ANULADO ***");
            if (ValidadorUtil.esNoVacio(factura.getMotivoAnulacion())) {
                texto(stream, "F1", 8.5, 48, 713, "Motivo anulacion: " + truncar(safe(factura.getMotivoAnulacion()), 85));
            }
        }

        // Recuadro datos del cliente y emisión
        stream.append("0.15 0.18 0.22 rg\n");
        stream.append("0.80 0.83 0.86 RG 0.8 w\n");
        stream.append("36 645 540 60 re S\n");

        texto(stream, "F2", 9, 46, 692, "DATOS DEL CLIENTE Y EMISION");
        texto(stream, "F1", 8.5, 46, 678, "Cliente: " + truncar(safe(factura.getClienteNombre()), 46));
        texto(stream, "F1", 8.5, 46, 665, "Identificacion: " + safe(factura.getClienteIdentificacion()));
        texto(stream, "F1", 8.5, 46, 652, "Direccion: " + truncar(safe(factura.getClienteDireccion()), 48));

        texto(stream, "F1", 8.5, 350, 678, "Fecha Emision: " + safe(factura.getFechaEmision()));
        texto(stream, "F1", 8.5, 350, 665, "Ref. Venta: " + safe(factura.getNumeroVenta()));
        texto(stream, "F1", 8.5, 350, 652, "Emitido por: " + truncar(safe(factura.getUsuarioNombre()), 28));

        // Encabezado tabla de ítems
        double y = 626;
        stream.append("0.92 0.94 0.96 rg\n");
        stream.append("36 ").append(fmt(y - 4)).append(" 540 18 re f\n");
        stream.append("0.106 0.310 0.447 RG 0.8 w\n");
        stream.append("36 ").append(fmt(y - 4)).append(" 540 18 re S\n");

        stream.append("0.10 0.16 0.24 rg\n");
        texto(stream, "F2", 8.2, 42, y + 2, "SKU");
        texto(stream, "F2", 8.2, 102, y + 2, "PRODUCTO / MARCA / MODELO");
        texto(stream, "F2", 8.2, 290, y + 2, "SERIE / GARANTIA");
        texto(stream, "F2", 8.2, 405, y + 2, "CANT");
        texto(stream, "F2", 8.2, 440, y + 2, "P.UNIT");
        texto(stream, "F2", 8.2, 488, y + 2, "DESC");
        texto(stream, "F2", 8.2, 530, y + 2, "SUBTOTAL");

        y -= 18;
        stream.append("0.15 0.18 0.22 rg\n");
        for (DetalleVenta d : factura.getDetalles()) {
            if (y < 185) break;
            String descProd = safe(d.getProductoNombre());
            if (ValidadorUtil.esNoVacio(d.getProductoMarca())) {
                descProd += " (" + safe(d.getProductoMarca()) + " " + safe(d.getProductoModelo()) + ")";
            }
            String serieGar = (ValidadorUtil.esNoVacio(d.getNumeroSerie()) ? "S/N:" + safe(d.getNumeroSerie()) + " | " : "")
                    + d.getMesesGarantia() + "m gar.";

            texto(stream, "F1", 8, 42, y, truncar(safe(d.getProductoSKU()), 11));
            texto(stream, "F1", 8, 102, y, truncar(descProd, 36));
            texto(stream, "F1", 7.8, 290, y, truncar(serieGar, 22));
            texto(stream, "F1", 8, 412, y, String.valueOf(d.getCantidad()));
            texto(stream, "F1", 8, 440, y, money(d.getPrecioUnitario()));
            texto(stream, "F1", 8, 486, y, money(d.getDescuentoLinea()));
            texto(stream, "F1", 8, 526, y, money(d.getSubtotal()));

            stream.append("0.88 0.90 0.92 RG 0.5 w\n");
            stream.append("36 ").append(fmt(y - 5)).append(" m 576 ").append(fmt(y - 5)).append(" l S\n");
            stream.append("0.15 0.18 0.22 rg\n");
            y -= 17;
        }

        // Sección inferior: Pagos a la izquierda, Totales a la derecha
        double yBox = Math.min(y - 14, 240);
        if (yBox < 140) yBox = 140;

        // Caja de pagos
        stream.append("0.80 0.83 0.86 RG 0.8 w\n");
        stream.append("36 ").append(fmt(yBox - 92)).append(" 310 100 re S\n");
        texto(stream, "F2", 8.8, 46, yBox - 4, "FORMAS DE PAGO REGISTRADAS");
        double py = yBox - 20;
        if (factura.getPagos().isEmpty()) {
            texto(stream, "F1", 8.2, 46, py, "Sin pagos registrados (Saldo pendiente: " + money(factura.getSaldoPendiente()) + ")");
        } else {
            for (Pago p : factura.getPagos()) {
                if (py < yBox - 85) break;
                String lineaPago = safe(p.getFormaPago()) + " | " + money(p.getMonto())
                        + (ValidadorUtil.esNoVacio(p.getReferencia()) ? " | Ref: " + safe(p.getReferencia()) : "");
                texto(stream, "F1", 8.0, 46, py, truncar(lineaPago, 56));
                py -= 13;
            }
            texto(stream, "F2", 8.2, 46, yBox - 84,
                    "Total Pagado: " + money(factura.getTotalPagado()) + "   |   Saldo: " + money(factura.getSaldoPendiente()));
        }

        // Caja de totales tributarios
        stream.append("0.96 0.97 0.98 rg\n");
        stream.append("360 ").append(fmt(yBox - 92)).append(" 216 100 re f\n");
        stream.append("0.106 0.310 0.447 RG 0.9 w\n");
        stream.append("360 ").append(fmt(yBox - 92)).append(" 216 100 re S\n");

        stream.append("0.15 0.18 0.22 rg\n");
        String ivaLbl = String.format(Locale.US, "IVA (%.0f%%):", factura.getIvaPorcentaje());
        texto(stream, "F1", 8.5, 370, yBox - 6, "Subtotal Gravado IVA:");
        texto(stream, "F1", 8.5, 505, yBox - 6, money(factura.getSubtotalGravado()));
        texto(stream, "F1", 8.5, 370, yBox - 21, "Subtotal Tarifa 0%:");
        texto(stream, "F1", 8.5, 505, yBox - 21, money(factura.getSubtotalCero()));
        texto(stream, "F1", 8.5, 370, yBox - 36, "Descuento Total:");
        texto(stream, "F1", 8.5, 505, yBox - 36, money(factura.getDescuentoTotal()));
        texto(stream, "F1", 8.5, 370, yBox - 51, ivaLbl);
        texto(stream, "F1", 8.5, 505, yBox - 51, money(factura.getIva()));

        stream.append("0.106 0.310 0.447 rg\n");
        stream.append("360 ").append(fmt(yBox - 92)).append(" 216 24 re f\n");
        stream.append("1 1 1 rg\n");
        texto(stream, "F2", 10, 370, yBox - 83, "TOTAL A PAGAR:");
        texto(stream, "F2", 10, 500, yBox - 83, money(factura.getTotal()));

        // Pie de página legal/garantía
        stream.append("0.40 0.45 0.50 rg\n");
        texto(stream, "F1", 7.8, 36, 48,
                "Nota: Conserve este comprobante como respaldo de la garantia comercial de sus equipos electronicos.");
        texto(stream, "F1", 7.8, 36, 36,
                "Documento generado por Sistema Comercial Fenix (PUCE - Ingenieria en Sistemas de Informacion).");

        byte[] contentBytes = stream.toString().getBytes(StandardCharsets.ISO_8859_1);
        byte[] pdfBytes = ensamblarPdf(contentBytes);

        try (FileOutputStream fos = new FileOutputStream(destino)) {
            fos.write(pdfBytes);
        }
        return destino;
    }

    private static byte[] ensamblarPdf(byte[] contentStream) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        List<Integer> offsets = new ArrayList<>();

        write(out, "%PDF-1.4\n");

        // 1: Catalog
        offsets.add(out.size());
        write(out, "1 0 obj\n<< /Type /Catalog /Pages 2 0 R >>\nendobj\n");

        // 2: Pages
        offsets.add(out.size());
        write(out, "2 0 obj\n<< /Type /Pages /Kids [3 0 R] /Count 1 >>\nendobj\n");

        // 3: Page (Letter 612 x 792 -> use 612 x 820 for generous margins)
        offsets.add(out.size());
        write(out, "3 0 obj\n<< /Type /Page /Parent 2 0 R /MediaBox [0 0 612 820] "
                + "/Resources << /Font << /F1 4 0 R /F2 5 0 R >> >> /Contents 6 0 R >>\nendobj\n");

        // 4: Helvetica
        offsets.add(out.size());
        write(out, "4 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica /Encoding /WinAnsiEncoding >>\nendobj\n");

        // 5: Helvetica-Bold
        offsets.add(out.size());
        write(out, "5 0 obj\n<< /Type /Font /Subtype /Type1 /BaseFont /Helvetica-Bold /Encoding /WinAnsiEncoding >>\nendobj\n");

        // 6: Content stream
        offsets.add(out.size());
        write(out, "6 0 obj\n<< /Length " + contentStream.length + " >>\nstream\n");
        out.write(contentStream);
        write(out, "\nendstream\nendobj\n");

        int xrefOffset = out.size();
        write(out, "xref\n0 " + (offsets.size() + 1) + "\n");
        write(out, "0000000000 65535 f \n");
        for (int off : offsets) {
            write(out, String.format(Locale.US, "%010d 00000 n \n", off));
        }

        write(out, "trailer\n<< /Size " + (offsets.size() + 1) + " /Root 1 0 R >>\n");
        write(out, "startxref\n" + xrefOffset + "\n%%EOF\n");
        return out.toByteArray();
    }

    private static void write(ByteArrayOutputStream out, String s) throws IOException {
        out.write(s.getBytes(StandardCharsets.ISO_8859_1));
    }

    private static void texto(StringBuilder sb, String font, double size, double x, double y, String text) {
        sb.append("BT /").append(font).append(" ").append(fmt(size)).append(" Tf ")
          .append(fmt(x)).append(" ").append(fmt(y)).append(" Td (")
          .append(escaparPdf(text)).append(") Tj ET\n");
    }

    private static String escaparPdf(String s) {
        if (s == null) return "";
        String norm = s
                .replace("á", "a").replace("é", "e").replace("í", "i").replace("ó", "o").replace("ú", "u")
                .replace("Á", "A").replace("É", "E").replace("Í", "I").replace("Ó", "O").replace("Ú", "U")
                .replace("ñ", "n").replace("Ñ", "N");
        return norm.replace("\\", "\\\\").replace("(", "\\(").replace(")", "\\)");
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }

    private static String truncar(String s, int max) {
        if (s.length() <= max) return s;
        return s.substring(0, max - 3) + "...";
    }

    private static String money(double v) {
        return String.format(Locale.US, "$%.2f", v);
    }

    private static String fmt(double v) {
        return String.format(Locale.US, "%.2f", v);
    }
}
