package com.fenix.util;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Validaciones preventivas de dominio y formato (RNF-06).
 */
public final class ValidadorUtil {
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final DateTimeFormatter FECHA_HORA_FMT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private ValidadorUtil() {}

    public static String fechaHoraActual() {
        return LocalDateTime.now().format(FECHA_HORA_FMT);
    }

    public static boolean esNoVacio(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    public static boolean esCorreoValido(String correo) {
        if (!esNoVacio(correo)) return true; // opcional si está vacío
        return EMAIL_PATTERN.matcher(correo.trim()).matches();
    }

    public static boolean esCedulaValida(String cedula) {
        return cedula != null && cedula.trim().matches("^\\d{10}$");
    }

    public static boolean esRucValido(String ruc) {
        return ruc != null && ruc.trim().matches("^\\d{13}$");
    }

    public static boolean esIdentificacionClienteValida(String tipo, String id) {
        if (!esNoVacio(id)) return false;
        String limpio = id.trim();
        if ("CEDULA".equals(tipo)) return esCedulaValida(limpio);
        if ("RUC".equals(tipo)) return esRucValido(limpio);
        if ("CONSUMIDOR_FINAL".equals(tipo)) return "9999999999999".equals(limpio);
        return limpio.length() >= 5 && limpio.length() <= 20;
    }

    public static double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }

    public static String formatoMoneda(double valor) {
        return String.format(Locale.US, "$ %.2f", valor);
    }
}
