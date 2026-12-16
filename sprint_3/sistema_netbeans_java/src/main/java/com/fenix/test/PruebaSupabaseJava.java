package com.fenix.test;

import com.fenix.dp.FenixSupabaseService;
import com.fenix.dp.PerfilSesion;
import com.fenix.util.JsonUtil;

import java.io.File;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;

/**
 * Prueba integral en vivo del cliente Java (NetBeans) contra Supabase.
 */
public class PruebaSupabaseJava {
    public static void main(String[] args) throws Exception {
        FenixSupabaseService svc = new FenixSupabaseService();

        // 1. Login Admin (admin@fenix.com)
        PerfilSesion admin = svc.iniciarSesion("admin@fenix.com", "admin123");
        assertTrue(admin.esAdmin(), "Debe autenticar como ADMIN");
        List<Map<String, Object>> prods = svc.listarProductos(false);
        assertTrue(prods.size() >= 10, "Debe listar productos electrónicos desde Supabase");
        System.out.println("[OK] Java -> Login Admin (" + admin.getCorreo() + ") y catálogo (" + prods.size() + " equipos)");

        // 2. Admin puede subir imagen a Supabase Storage
        File tmpPng = File.createTempFile("fenix_test_", ".png");
        Files.write(tmpPng.toPath(), new byte[]{
                (byte)0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x00, 0x00, 0x0D,
                0x49, 0x48, 0x44, 0x52, 0x00, 0x00, 0x00, 0x01, 0x00, 0x00, 0x00, 0x01,
                0x08, 0x06, 0x00, 0x00, 0x00, 0x1F, 0x15, (byte)0xC4, (byte)0x89, 0x00, 0x00,
                0x00, 0x0A, 0x49, 0x44, 0x41, 0x54, 0x78, (byte)0x9C, 0x63, 0x00, 0x01, 0x00,
                0x00, 0x05, 0x00, 0x01, 0x0D, 0x0A, 0x2D, (byte)0xB4, 0x00, 0x00, 0x00, 0x00,
                0x49, 0x45, 0x4E, 0x44, (byte)0xAE, 0x42, 0x60, (byte)0x82
        });
        String imgUrl = svc.subirImagenProducto(tmpPng, "TEST-JAVA");
        assertTrue(imgUrl.contains("/productos-imagenes/"), "Debe retornar URL pública de Supabase Storage");
        tmpPng.delete();
        System.out.println("[OK] Java -> Admin subió imagen real a Supabase Storage: " + imgUrl);
        svc.cerrarSesion();

        // 3. Login Cliente (diego@gmail.com)
        PerfilSesion cli = svc.iniciarSesion("diego@gmail.com", "cliente123");
        assertTrue(cli.esCliente(), "Debe autenticar como CLIENTE");
        List<Map<String, Object>> activos = svc.listarProductos(true);
        assertTrue(activos.size() >= 10, "Cliente debe ver catálogo activo");
        System.out.println("[OK] Java -> Login Cliente (" + cli.getCorreo() + ", clienteId=" + cli.getClienteId() + ")");

        // 4. Cliente NO puede subir imágenes (bloqueado en DP y en RLS)
        try {
            svc.subirImagenProducto(new File("no.png"), "BAD");
            throw new AssertionError("Cliente no debe poder subir imágenes");
        } catch (SecurityException ok) {
            System.out.println("[OK] Java -> Bloqueo verificado: Cliente no puede subir imágenes");
        }

        // 5. Verificación de IVA configurable desde Supabase
        double iva = svc.obtenerIvaPorcentaje();
        assertTrue(iva > 0, "IVA debe leerse desde public.parametros");
        System.out.println("[OK] Java -> Parámetro IVA leído desde Supabase: " + iva + "%");
        svc.cerrarSesion();

        System.out.println("\n=== PRUEBA INTEGRAL NETBEANS JAVA + SUPABASE: 100% EXITOSA ===");
    }

    private static void assertTrue(boolean c, String m) {
        if (!c) throw new AssertionError("FALLO: " + m);
    }
}
