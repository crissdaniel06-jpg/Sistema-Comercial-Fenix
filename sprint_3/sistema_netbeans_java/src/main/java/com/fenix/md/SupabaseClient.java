package com.fenix.md;

import com.fenix.util.JsonUtil;

import java.io.File;
import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de Manejo de Datos (MD) conectada a Supabase (PostgreSQL + Auth + Storage)
 * mediante HTTPS estándar usando java.net.http.HttpClient (cero dependencias externas).
 */
public class SupabaseClient {
    public static final String SUPABASE_URL = "https://bokjlzkmaoyncflzicsv.supabase.co";
    public static final String PUBLISHABLE_KEY = "sb_publishable_eeFKg788Wmhx-k7H5Xwr5A_syMWwc6V";
    public static final String STORAGE_BUCKET = "productos-imagenes";

    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    private String accessToken;

    public String getAccessToken() {
        return accessToken;
    }

    public boolean estaAutenticado() {
        return accessToken != null && !accessToken.isEmpty();
    }

    public void cerrarSesion() {
        if (estaAutenticado()) {
            try {
                HttpRequest req = baseBuilder("/auth/v1/logout")
                        .POST(HttpRequest.BodyPublishers.noBody())
                        .build();
                http.send(req, HttpResponse.BodyHandlers.discarding());
            } catch (Exception ignored) {}
        }
        this.accessToken = null;
    }

    public Map<String, Object> iniciarSesion(String correo, String password) throws IOException {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", correo.trim());
        body.put("password", password);

        HttpResponse<String> resp = enviarJson("POST", "/auth/v1/token?grant_type=password", body, false, null);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Credenciales incorrectas."));
        }
        Map<String, Object> data = JsonUtil.parseObject(resp.body());
        this.accessToken = JsonUtil.str(data, "access_token");
        return rpcObjeto("mi_perfil", Map.of());
    }

    public Map<String, Object> registrarCliente(String correo, String password, String nombre,
                                                String tipoId, String identificacion,
                                                String direccion, String telefono) throws IOException {
        Map<String, Object> meta = new LinkedHashMap<>();
        meta.put("nombre_completo", nombre.trim());
        meta.put("tipo_identificacion", tipoId);
        meta.put("identificacion", identificacion.trim());
        meta.put("direccion", direccion == null ? "Quito, Ecuador" : direccion.trim());
        meta.put("telefono", telefono == null ? "" : telefono.trim());

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("email", correo.trim());
        body.put("password", password);
        body.put("data", meta);

        HttpResponse<String> resp = enviarJson("POST", "/auth/v1/signup", body, false, null);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "No se pudo registrar el cliente."));
        }
        Map<String, Object> data = JsonUtil.parseObject(resp.body());
        String token = JsonUtil.str(data, "access_token");
        if (!token.isEmpty()) {
            this.accessToken = token;
            return rpcObjeto("mi_perfil", Map.of());
        }
        return data;
    }

    // ======================== POSTGREST (TABLAS Y VISTAS) ========================

    public List<Map<String, Object>> restGetLista(String tablaYQuery) throws IOException {
        HttpRequest req = baseBuilder("/rest/v1/" + tablaYQuery)
                .header("Accept", "application/json")
                .GET()
                .build();
        HttpResponse<String> resp = ejecutar(req);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Error consultando " + tablaYQuery));
        }
        return JsonUtil.parseList(resp.body());
    }

    public void restInsert(String tabla, Map<String, Object> fila) throws IOException {
        HttpResponse<String> resp = enviarJson("POST", "/rest/v1/" + tabla, fila, true, "return=minimal");
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Error insertando en " + tabla));
        }
    }

    public void restUpsert(String tabla, Object payload) throws IOException {
        HttpResponse<String> resp = enviarJson("POST", "/rest/v1/" + tabla, payload, true, "resolution=merge-duplicates,return=minimal");
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Error actualizando " + tabla));
        }
    }

    public void restUpdate(String tablaYWhere, Map<String, Object> cambios) throws IOException {
        HttpResponse<String> resp = enviarJson("PATCH", "/rest/v1/" + tablaYWhere, cambios, true, "return=minimal");
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Error modificando " + tablaYWhere));
        }
    }

    // ======================== RPC TRANSACCIONALES ACID ========================

    public Object rpc(String nombreFuncion, Map<String, Object> parametros) throws IOException {
        HttpResponse<String> resp = enviarJson("POST", "/rest/v1/rpc/" + nombreFuncion, parametros, true, null);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(), "Error ejecutando " + nombreFuncion));
        }
        return JsonUtil.parse(resp.body());
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> rpcObjeto(String nombreFuncion, Map<String, Object> parametros) throws IOException {
        Object res = rpc(nombreFuncion, parametros);
        return (res instanceof Map) ? (Map<String, Object>) res : new LinkedHashMap<>();
    }

    // ======================== SUPABASE STORAGE (SOLO ADMIN) ========================

    public String subirImagenProducto(File archivo, String sku) throws IOException {
        if (archivo == null || !archivo.exists()) {
            throw new IOException("El archivo de imagen seleccionado no existe.");
        }
        String nombre = archivo.getName().toLowerCase();
        String ext = nombre.contains(".") ? nombre.substring(nombre.lastIndexOf('.') + 1) : "png";
        String mime = switch (ext) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "webp" -> "image/webp";
            case "gif" -> "image/gif";
            default -> "image/png";
        };
        String skuLimpio = (sku == null ? "prod" : sku).toLowerCase().replaceAll("[^a-z0-9_-]", "");
        String rutaObjeto = skuLimpio + "_" + System.currentTimeMillis() + "." + ext;
        byte[] bytes = Files.readAllBytes(archivo.toPath());

        HttpRequest req = baseBuilder("/storage/v1/object/" + STORAGE_BUCKET + "/" + rutaObjeto)
                .header("Content-Type", mime)
                .header("x-upsert", "true")
                .POST(HttpRequest.BodyPublishers.ofByteArray(bytes))
                .build();
        HttpResponse<String> resp = ejecutar(req);
        if (resp.statusCode() < 200 || resp.statusCode() >= 300) {
            throw new IOException(extraerMensajeError(resp.body(),
                    "Permiso denegado o error subiendo imagen (solo el Administrador puede subir imágenes)."));
        }
        return SUPABASE_URL + "/storage/v1/object/public/" + STORAGE_BUCKET + "/" + rutaObjeto;
    }

    public static String urlEncode(String val) {
        return URLEncoder.encode(val, StandardCharsets.UTF_8);
    }

    // ======================== INTERNOS ========================

    private HttpRequest.Builder baseBuilder(String path) {
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + path))
                .timeout(Duration.ofSeconds(25))
                .header("apikey", PUBLISHABLE_KEY);
        if (estaAutenticado()) {
            b.header("Authorization", "Bearer " + accessToken);
        }
        return b;
    }

    private HttpResponse<String> enviarJson(String metodo, String path, Object body, boolean usarAuth, String prefer) throws IOException {
        String json = JsonUtil.stringify(body);
        HttpRequest.Builder b = HttpRequest.newBuilder()
                .uri(URI.create(SUPABASE_URL + path))
                .timeout(Duration.ofSeconds(25))
                .header("apikey", PUBLISHABLE_KEY)
                .header("Content-Type", "application/json; charset=UTF-8")
                .header("Accept", "application/json");
        if (usarAuth && estaAutenticado()) {
            b.header("Authorization", "Bearer " + accessToken);
        }
        if (prefer != null) {
            b.header("Prefer", prefer);
        }
        HttpRequest req = b.method(metodo, HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8)).build();
        return ejecutar(req);
    }

    private HttpResponse<String> ejecutar(HttpRequest req) throws IOException {
        try {
            return http.send(req, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("Operación interrumpida al conectar con Supabase.", e);
        }
    }

    private String extraerMensajeError(String body, String defecto) {
        try {
            Map<String, Object> m = JsonUtil.parseObject(body);
            for (String k : new String[]{"message", "msg", "error_description", "error", "details"}) {
                String v = JsonUtil.str(m, k);
                if (!v.isEmpty()) return v;
            }
        } catch (Exception ignored) {}
        return defecto + (body != null && !body.isEmpty() ? " (" + body + ")" : "");
    }
}
