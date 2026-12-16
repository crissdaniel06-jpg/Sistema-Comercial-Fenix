package com.fenix.dp;

import com.fenix.md.SupabaseClient;
import com.fenix.util.FacturaPdfGenerator;
import com.fenix.util.JsonUtil;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de Lógica de Negocio (DP) que comunica la GUI de NetBeans con Supabase
 * (Auth, PostgreSQL, Storage y funciones ACID), aislando la capa de datos.
 */
public class FenixSupabaseService {
    private final SupabaseClient client = new SupabaseClient();
    private PerfilSesion sesionActual;

    public PerfilSesion getSesionActual() {
        return sesionActual;
    }

    public PerfilSesion iniciarSesion(String correo, String password) throws IOException {
        if (correo == null || correo.isBlank() || password == null || password.isBlank()) {
            throw new IllegalArgumentException("Ingresa tu correo electrónico y contraseña.");
        }
        Map<String, Object> raw = client.iniciarSesion(correo, password);
        if (!JsonUtil.bool(raw, "autenticado")) {
            throw new IOException("No se pudo validar tu perfil en Supabase.");
        }
        this.sesionActual = new PerfilSesion(raw);
        return this.sesionActual;
    }

    public PerfilSesion registrarCliente(String correo, String password, String nombre,
                                         String tipoId, String identificacion,
                                         String direccion, String telefono) throws IOException {
        if (correo == null || !correo.contains("@")) {
            throw new IllegalArgumentException("Ingresa un correo electrónico válido (ej. tu.nombre@gmail.com).");
        }
        if (correo.trim().toLowerCase().endsWith("@fenix.com")) {
            throw new IllegalArgumentException("Los correos @fenix.com son exclusivos de Administrador.");
        }
        if (password == null || password.length() < 6) {
            throw new IllegalArgumentException("La contraseña debe tener al menos 6 caracteres.");
        }
        if (nombre == null || nombre.isBlank() || identificacion == null || identificacion.isBlank()) {
            throw new IllegalArgumentException("Nombre completo e identificación son obligatorios.");
        }
        Map<String, Object> raw = client.registrarCliente(correo, password, nombre, tipoId, identificacion, direccion, telefono);
        if (JsonUtil.bool(raw, "autenticado")) {
            this.sesionActual = new PerfilSesion(raw);
            return this.sesionActual;
        }
        return null;
    }

    public void cerrarSesion() {
        client.cerrarSesion();
        this.sesionActual = null;
    }

    // ======================== PARÁMETROS ========================

    public Map<String, String> obtenerParametros() throws IOException {
        List<Map<String, Object>> filas = client.restGetLista("parametros?select=clave,valor");
        Map<String, String> map = new LinkedHashMap<>();
        for (Map<String, Object> f : filas) {
            map.put(JsonUtil.str(f, "clave"), JsonUtil.str(f, "valor"));
        }
        return map;
    }

    public double obtenerIvaPorcentaje() throws IOException {
        String v = obtenerParametros().getOrDefault("IVA_PORCENTAJE", "15.0");
        return Double.parseDouble(v);
    }

    public void guardarParametrosTributarios(double iva, String estab, String pto) throws IOException {
        exigirAdmin();
        if (iva < 0 || iva > 30) throw new IllegalArgumentException("El IVA debe estar entre 0% y 30%.");
        if (!estab.matches("\\d{3}") || !pto.matches("\\d{3}")) {
            throw new IllegalArgumentException("Establecimiento y Punto de Emisión deben tener 3 dígitos (ej. 001).");
        }
        List<Map<String, Object>> rows = List.of(
                Map.of("clave", "IVA_PORCENTAJE", "valor", String.valueOf(iva)),
                Map.of("clave", "ESTABLECIMIENTO", "valor", estab),
                Map.of("clave", "PUNTO_EMISION", "valor", pto)
        );
        client.restUpsert("parametros", rows);
    }

    // ======================== CATEGORÍAS Y PRODUCTOS ========================

    public List<Map<String, Object>> listarCategorias(boolean soloActivas) throws IOException {
        String q = soloActivas ? "categorias?select=*&activo=eq.true&order=nombre.asc"
                               : "categorias?select=*&order=id.asc";
        return client.restGetLista(q);
    }

    public void guardarCategoria(Long id, String nombre, String descripcion, boolean activo) throws IOException {
        exigirAdmin();
        if (nombre == null || nombre.isBlank()) throw new IllegalArgumentException("El nombre es obligatorio.");
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("nombre", nombre.trim());
        row.put("descripcion", descripcion == null ? "" : descripcion.trim());
        row.put("activo", activo);
        if (id == null) client.restInsert("categorias", row);
        else client.restUpdate("categorias?id=eq." + id, row);
    }

    public List<Map<String, Object>> listarProductos(boolean soloActivos) throws IOException {
        String q = soloActivos
                ? "productos?select=*,categorias(nombre)&activo=eq.true&order=nombre.asc"
                : "productos?select=*,categorias(nombre)&order=id.asc";
        return client.restGetLista(q);
    }

    public List<Map<String, Object>> listarAlertasStockMinimo() throws IOException {
        return client.restGetLista("v_alertas_stock_minimo?select=*");
    }

    public String subirImagenProducto(File archivo, String sku) throws IOException {
        exigirAdmin();
        return client.subirImagenProducto(archivo, sku);
    }

    public void guardarProducto(Long id, String sku, String nombre, String marca, String modelo,
                                String descripcion, long categoriaId, int mesesGarantia,
                                double costo, double venta, int stockInicial, int stockMinimo,
                                boolean gravaIva, boolean activo, String imagenUrl) throws IOException {
        exigirAdmin();
        if (sku.isBlank() || nombre.isBlank() || marca.isBlank() || modelo.isBlank()) {
            throw new IllegalArgumentException("SKU, nombre, marca y modelo son obligatorios.");
        }
        if (costo < 0 || venta <= 0) {
            throw new IllegalArgumentException("El costo no puede ser negativo y el precio de venta debe ser mayor a 0.");
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("codigo_sku", sku.trim().toUpperCase());
        row.put("nombre", nombre.trim());
        row.put("marca", marca.trim());
        row.put("modelo", modelo.trim());
        row.put("descripcion", descripcion == null ? "" : descripcion.trim());
        row.put("categoria_id", categoriaId);
        row.put("meses_garantia", mesesGarantia);
        row.put("precio_costo", costo);
        row.put("precio_venta", venta);
        row.put("stock_minimo", stockMinimo);
        row.put("grava_iva", gravaIva);
        row.put("activo", activo);
        row.put("imagen_url", (imagenUrl == null || imagenUrl.isBlank()) ? null : imagenUrl.trim());

        if (id == null) {
            row.put("stock_actual", stockInicial);
            client.restInsert("productos", row);
        } else {
            client.restUpdate("productos?id=eq." + id, row);
        }
    }

    public List<Map<String, Object>> listarKardex() throws IOException {
        exigirAdmin();
        return client.restGetLista("movimientos_inventario?select=*,productos(codigo_sku,nombre)&order=id.desc&limit=120");
    }

    public void registrarAjusteStock(long productoId, boolean esPositivo, int cantidad, String motivo) throws IOException {
        exigirAdmin();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_producto_id", productoId);
        params.put("p_es_positivo", esPositivo);
        params.put("p_cantidad", cantidad);
        params.put("p_motivo", motivo);
        client.rpc("registrar_ajuste_inventario", params);
    }

    // ======================== COMPRAS Y PROVEEDORES ========================

    public List<Map<String, Object>> listarProveedores() throws IOException {
        exigirAdmin();
        return client.restGetLista("proveedores?select=*&order=razon_social.asc");
    }

    public void guardarProveedor(Long id, String ruc, String razon, String dir, String tel, String correo, boolean activo) throws IOException {
        exigirAdmin();
        if (ruc == null || !ruc.trim().matches("\\d{13}")) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 13 dígitos.");
        }
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("ruc", ruc.trim());
        row.put("razon_social", razon.trim());
        row.put("direccion", dir == null ? "" : dir.trim());
        row.put("telefono", tel == null ? "" : tel.trim());
        row.put("correo", correo == null ? "" : correo.trim());
        row.put("activo", activo);
        if (id == null) client.restInsert("proveedores", row);
        else client.restUpdate("proveedores?id=eq." + id, row);
    }

    public List<Map<String, Object>> listarCompras() throws IOException {
        exigirAdmin();
        return client.restGetLista("compras?select=*,proveedores(razon_social)&order=id.desc");
    }

    public Map<String, Object> crearOrdenCompra(long proveedorId, long productoId, int cantidad, double costoUnit) throws IOException {
        exigirAdmin();
        Map<String, Object> item = new LinkedHashMap<>();
        item.put("producto_id", productoId);
        item.put("cantidad", cantidad);
        item.put("costo_unitario", costoUnit);

        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_proveedor_id", proveedorId);
        params.put("p_items", List.of(item));
        return client.rpcObjeto("crear_orden_compra", params);
    }

    public void recibirOrdenCompra(long compraId, boolean actualizarCostos) throws IOException {
        exigirAdmin();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_compra_id", compraId);
        params.put("p_actualizar_costos", actualizarCostos);
        client.rpc("recibir_orden_compra", params);
    }

    // ======================== VENTAS, CLIENTES Y FACTURACIÓN ========================

    public List<Map<String, Object>> listarClientes() throws IOException {
        exigirAdmin();
        return client.restGetLista("clientes?select=*&order=nombre_razon_social.asc");
    }

    public void guardarClienteAdmin(String tipoId, String ident, String nombre, String dir, String tel, String correo) throws IOException {
        exigirAdmin();
        Map<String, Object> row = new LinkedHashMap<>();
        row.put("tipo_identificacion", tipoId);
        row.put("identificacion", ident.trim());
        row.put("nombre_razon_social", nombre.trim());
        row.put("direccion", dir == null ? "" : dir.trim());
        row.put("telefono", tel == null ? "" : tel.trim());
        row.put("correo", correo == null ? "" : correo.trim());
        row.put("activo", true);
        client.restInsert("clientes", row);
    }

    public void actualizarMiPerfilCliente(String nombre, String direccion, String telefono) throws IOException {
        if (sesionActual == null || !sesionActual.esCliente()) {
            throw new IllegalStateException("Solo un cliente autenticado puede actualizar su perfil.");
        }
        Map<String, Object> cambios = new LinkedHashMap<>();
        cambios.put("nombre_razon_social", nombre.trim());
        cambios.put("direccion", direccion == null ? "" : direccion.trim());
        cambios.put("telefono", telefono == null ? "" : telefono.trim());
        client.restUpdate("clientes?id=eq." + sesionActual.getClienteId(), cambios);
        this.sesionActual = new PerfilSesion(client.rpcObjeto("mi_perfil", Map.of()));
    }

    public List<Map<String, Object>> listarVentas() throws IOException {
        return client.restGetLista("ventas?select=*,clientes(identificacion,nombre_razon_social)&order=id.desc");
    }

    public Map<String, Object> confirmarVentaYFacturar(long clienteId, List<Map<String, Object>> items) throws IOException {
        if (items == null || items.isEmpty()) {
            throw new IllegalArgumentException("El carrito está vacío.");
        }
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_cliente_id", clienteId);
        params.put("p_items", new ArrayList<>(items));
        return client.rpcObjeto("confirmar_venta_y_facturar", params);
    }

    public void anularVentaYDevolverStock(long ventaId, String motivo) throws IOException {
        exigirAdmin();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_venta_id", ventaId);
        params.put("p_motivo", motivo);
        client.rpc("anular_venta_y_devolver_stock", params);
    }

    public List<Map<String, Object>> listarFacturasCompletas() throws IOException {
        return client.restGetLista(
                "facturas?select=*,clientes(*),pagos(*),ventas(numero_venta,detalle_venta(*,productos(codigo_sku,nombre,marca,modelo,meses_garantia)))&order=id.desc"
        );
    }

    public Map<String, Object> registrarPagoFactura(long facturaId, String formaPago, double monto, String referencia) throws IOException {
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_factura_id", facturaId);
        params.put("p_forma_pago", formaPago);
        params.put("p_monto", monto);
        params.put("p_referencia", referencia == null ? "" : referencia.trim());
        return client.rpcObjeto("registrar_pago_factura", params);
    }

    public void anularFactura(long facturaId, String motivo) throws IOException {
        exigirAdmin();
        Map<String, Object> params = new LinkedHashMap<>();
        params.put("p_factura_id", facturaId);
        params.put("p_motivo", motivo);
        client.rpc("anular_factura", params);
    }

    public File exportarFacturaPdf(Map<String, Object> factura, File destino) throws IOException {
        return FacturaPdfGenerator.generarDesdeMapa(factura, destino);
    }

    private void exigirAdmin() {
        if (sesionActual == null || !sesionActual.esAdmin()) {
            throw new SecurityException("Permiso denegado: esta acción es exclusiva del Administrador.");
        }
    }
}
