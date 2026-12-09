package com.fenix.test;

import com.fenix.dp.*;
import com.fenix.md.ConexionSQLite;

import java.io.File;
import java.nio.file.Files;
import java.util.List;

/**
 * Prueba integral automatizada de extremo a extremo (RF-INV, RF-COM, RF-VEN, RF-FAC, RF-SEG y RNF).
 */
public class PruebaIntegralFenix {

    public static void main(String[] args) throws Exception {
        File testDb = new File("fenix_test_suite.db");
        if (testDb.exists()) testDb.delete();
        ConexionSQLite.setDbPath(testDb.getAbsolutePath());
        ConexionSQLite.inicializarBaseDatos();

        SistemaFenixService svc = new SistemaFenixService();

        // 1. Seguridad y Autenticación (RF-SEG-02, RNF-02)
        try {
            svc.iniciarSesion("admin", "claveIncorrecta");
            throw new AssertionError("Debió rechazar contraseña incorrecta");
        } catch (IllegalArgumentException ok) {
            System.out.println("[OK] Rechazo de credenciales inválidas (PBKDF2)");
        }

        // 2. RBAC (RF-SEG-01, RNF-03): Vendedor no puede listar usuarios ni crear compras
        svc.iniciarSesion("vendedor", "ventas123");
        try {
            svc.listarUsuarios();
            throw new AssertionError("Vendedor no debe acceder a administración de usuarios");
        } catch (SecurityException ok) {
            System.out.println("[OK] Control de acceso por roles (RBAC) bloqueó acceso indebido");
        }
        svc.cerrarSesion();

        // 3. Login como Administrador
        Usuario admin = svc.iniciarSesion("admin", "admin123");
        assertTrue(admin.getRol() == RolUsuario.ADMINISTRADOR, "Rol admin esperado");
        System.out.println("[OK] Inicio de sesión Administrador");

        // 4. Inventario: verificar catálogo inicial, alertas stock mínimo y ajuste manual (RF-INV-01..07)
        List<Producto> prods = svc.buscarProductos("ThinkPad", null, true, false);
        assertTrue(prods.size() == 1, "Debe encontrar Laptop ThinkPad E14");
        Producto laptop = prods.get(0);
        int stockInicial = laptop.getStockActual();

        List<Producto> bajos = svc.buscarProductos(null, null, true, true);
        assertTrue(bajos.size() >= 2, "Debe detectar productos electrónicos en stock mínimo");
        System.out.println("[OK] Búsqueda de productos electrónicos y alertas de stock mínimo (" + bajos.size() + " alertas)");

        svc.registrarAjusteInventario(laptop.getId(), true, 2, "Conteo físico bodega principal");
        laptop = svc.buscarProductos("LAP-LEN-001", null, true, false).get(0);
        assertTrue(laptop.getStockActual() == stockInicial + 2, "Ajuste positivo debe sumar stock");
        System.out.println("[OK] Ajuste manual de inventario + Kárdex");

        // 5. Compras: crear orden -> recibir mercadería -> verificar incremento stock y costo (RF-COM-01..06)
        List<Proveedor> provs = svc.listarProveedores(true);
        Compra oc = svc.crearOrdenCompra(provs.get(0).getId(), List.of(
                new DetalleCompra(laptop.getId(), laptop.getCodigoSKU(), laptop.getNombre(), 5, 650.00)
        ));
        assertTrue("EMITIDA".equals(oc.getEstado()), "Compra recién creada debe estar EMITIDA");

        svc.recibirOrdenCompra(oc.getId(), true);
        laptop = svc.buscarProductos("LAP-LEN-001", null, true, false).get(0);
        assertTrue(laptop.getStockActual() == stockInicial + 7, "Recepción debe sumar 5 unidades");
        assertTrue(Math.abs(laptop.getPrecioCosto() - 650.00) < 0.01, "Costo debe actualizarse a $650.00");

        try {
            svc.anularOrdenCompra(oc.getId(), "Intento inválido");
            throw new AssertionError("No debe permitir anular orden ya recibida");
        } catch (IllegalStateException ok) {
            System.out.println("[OK] Compra recibida (+stock, +costo) y bloqueo de anulación post-recepción");
        }

        // 6. Ventas: bloquear venta sin stock suficiente (RF-VEN-03)
        List<Cliente> clientes = svc.listarClientes(true);
        Cliente cliente = clientes.get(1);
        try {
            svc.confirmarVentaYFacturar(cliente.getId(), List.of(
                    new DetalleVenta(laptop, 999, "SN-OVER", 0.0)
            ));
            throw new AssertionError("Debió bloquear venta mayor al stock disponible");
        } catch (IllegalStateException ok) {
            System.out.println("[OK] Validación de stock en tiempo real impidió sobreventa");
        }

        // 7. Confirmar venta -> descuenta stock -> genera factura secuencial (RF-VEN-04..05, RF-FAC-01)
        int stockAntesVenta = laptop.getStockActual();
        Factura fac = svc.confirmarVentaYFacturar(cliente.getId(), List.of(
                new DetalleVenta(laptop, 2, "SN-LEN-2026-001", 20.00)
        ));
        assertTrue(fac.getNumeroSecuencial().equals("001-001-000000001"), "Secuencial inicial debe ser 001-001-000000001");
        assertTrue("EMITIDA".equals(fac.getEstado()), "Factura inicial debe estar EMITIDA");

        laptop = svc.buscarProductos("LAP-LEN-001", null, true, false).get(0);
        assertTrue(laptop.getStockActual() == stockAntesVenta - 2, "Venta confirmada debe descontar 2 unidades");
        System.out.println("[OK] Venta confirmada -> stock descontado -> Factura " + fac.getNumeroSecuencial()
                + " generada por $" + fac.getTotal());

        // 8. Facturación: pagos mixtos -> estado PAGADA (RF-FAC-02)
        double mitad = Math.round((fac.getTotal() / 2.0) * 100.0) / 100.0;
        double resto = Math.round((fac.getTotal() - mitad) * 100.0) / 100.0;
        Factura fParcial = svc.registrarPagoFactura(fac.getId(), "EFECTIVO", mitad, "Caja-1");
        assertTrue("EMITIDA".equals(fParcial.getEstado()), "Pago parcial mantiene EMITIDA");
        Factura fPagada = svc.registrarPagoFactura(fac.getId(), "TRANSFERENCIA", resto, "TRF-998877");
        assertTrue("PAGADA".equals(fPagada.getEstado()), "Pago total debe cambiar factura a PAGADA");
        System.out.println("[OK] Pagos mixtos (Efectivo + Transferencia) -> Factura PAGADA");

        // 9. Exportación PDF (RF-FAC-03)
        File pdfTest = new File("facturas_pdf/test_factura.pdf");
        svc.exportarFacturaPdf(fac.getId(), pdfTest);
        assertTrue(pdfTest.exists() && pdfTest.length() > 500, "PDF debe existir y tener contenido válido");
        String headerPdf = new String(Files.readAllBytes(pdfTest.toPath()), 0, 8);
        assertTrue(headerPdf.startsWith("%PDF-1.4"), "PDF debe iniciar con cabecera %PDF-1.4");
        System.out.println("[OK] Generación de comprobante PDF (" + pdfTest.length() + " bytes)");

        // 10. Devolución / Anulación de venta -> restaura stock y anula factura sin borrado físico (RF-VEN-06, RF-FAC-04, RNF-05)
        svc.anularVentaYDevolverStock(fac.getVentaId(), "Cliente cambió de modelo");
        laptop = svc.buscarProductos("LAP-LEN-001", null, true, false).get(0);
        assertTrue(laptop.getStockActual() == stockAntesVenta, "Devolución debe restaurar stock original");
        Factura fAnulada = svc.buscarFacturaCompleta(fac.getId());
        assertTrue("ANULADA".equals(fAnulada.getEstado()), "Factura asociada debe pasar a ANULADA");
        System.out.println("[OK] Anulación/devolución restauró stock y preservó factura ANULADA");

        // 11. Parametrización dinámica de IVA (RNF-10)
        svc.actualizarParametrosTributarios(12.0, "001", "002");
        assertTrue(Math.abs(svc.obtenerPorcentajeIva() - 12.0) < 0.001, "IVA configurable actualizado");
        System.out.println("[OK] Parametrización tributaria (IVA, establecimiento y punto de emisión)");

        // Limpieza de archivos temporales de prueba
        pdfTest.delete();
        testDb.delete();

        System.out.println("\n====================================================");
        System.out.println("  TODAS LAS PRUEBAS INTEGRALES PASARON (11/11 OK)   ");
        System.out.println("====================================================");
    }

    private static void assertTrue(boolean cond, String msg) {
        if (!cond) throw new AssertionError("FALLO: " + msg);
    }
}
