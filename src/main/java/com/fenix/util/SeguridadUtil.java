package com.fenix.util;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.util.Base64;

/**
 * Utilidad criptográfica para hash seguro de contraseñas (RNF-02)
 * usando PBKDF2WithHmacSHA256 con sal aleatoria de 16 bytes.
 */
public final class SeguridadUtil {
    private static final int ITERACIONES = 65536;
    private static final int LONGITUD_CLAVE = 256;
    private static final String ALGORITMO = "PBKDF2WithHmacSHA256";

    private SeguridadUtil() {}

    public static String generarHash(String passwordPlano) {
        if (passwordPlano == null || passwordPlano.isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        byte[] hash = derivar(passwordPlano.toCharArray(), salt, ITERACIONES);
        return ITERACIONES + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(hash);
    }

    public static boolean verificarPassword(String passwordPlano, String hashAlmacenado) {
        if (passwordPlano == null || hashAlmacenado == null || !hashAlmacenado.contains(":")) {
            return false;
        }
        String[] partes = hashAlmacenado.split(":");
        if (partes.length != 3) {
            return false;
        }
        int iteraciones = Integer.parseInt(partes[0]);
        byte[] salt = Base64.getDecoder().decode(partes[1]);
        byte[] hashEsperado = Base64.getDecoder().decode(partes[2]);
        byte[] hashCalculado = derivar(passwordPlano.toCharArray(), salt, iteraciones);

        if (hashCalculado.length != hashEsperado.length) {
            return false;
        }
        int diff = 0;
        for (int i = 0; i < hashCalculado.length; i++) {
            diff |= hashCalculado[i] ^ hashEsperado[i];
        }
        return diff == 0;
    }

    private static byte[] derivar(char[] password, byte[] salt, int iteraciones) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iteraciones, LONGITUD_CLAVE);
            SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGORITMO);
            return skf.generateSecret(spec).getEncoded();
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Error generando hash seguro de contraseña", e);
        }
    }
}
