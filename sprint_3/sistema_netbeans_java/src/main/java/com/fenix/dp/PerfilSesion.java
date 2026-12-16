package com.fenix.dp;

import com.fenix.util.JsonUtil;

import java.util.Map;

/**
 * Representa la sesión activa autenticada en Supabase Auth (Admin o Cliente).
 */
public class PerfilSesion {
    private final String tipo; // ADMIN o CLIENTE
    private final String rol;
    private final long usuarioId;
    private final long clienteId;
    private final String tipoIdentificacion;
    private final String identificacion;
    private final String nombre;
    private final String direccion;
    private final String telefono;
    private final String correo;

    public PerfilSesion(Map<String, Object> raw) {
        this.tipo = JsonUtil.str(raw, "tipo");
        this.rol = JsonUtil.str(raw, "rol");
        this.usuarioId = JsonUtil.lng(raw, "usuario_id");
        this.clienteId = JsonUtil.lng(raw, "cliente_id");
        this.tipoIdentificacion = JsonUtil.str(raw, "tipo_identificacion");
        this.identificacion = JsonUtil.str(raw, "identificacion");
        this.nombre = JsonUtil.str(raw, "nombre");
        this.direccion = JsonUtil.str(raw, "direccion");
        this.telefono = JsonUtil.str(raw, "telefono");
        this.correo = JsonUtil.str(raw, "correo");
    }

    public boolean esAdmin() { return "ADMIN".equalsIgnoreCase(tipo); }
    public boolean esCliente() { return "CLIENTE".equalsIgnoreCase(tipo); }
    public String getTipo() { return tipo; }
    public String getRol() { return rol; }
    public long getUsuarioId() { return usuarioId; }
    public long getClienteId() { return clienteId; }
    public String getTipoIdentificacion() { return tipoIdentificacion; }
    public String getIdentificacion() { return identificacion; }
    public String getNombre() { return nombre; }
    public String getDireccion() { return direccion; }
    public String getTelefono() { return telefono; }
    public String getCorreo() { return correo; }
}
