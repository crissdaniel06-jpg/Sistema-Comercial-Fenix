package com.fenix.md;

import com.fenix.dp.RolUsuario;
import com.fenix.dp.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class UsuarioMD {

    public Usuario buscarPorNombreUsuario(String nombreUsuario) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE LOWER(nombre_usuario) = LOWER(?)";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreUsuario.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        }
    }

    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT * FROM usuarios ORDER BY id ASC";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public void crear(Usuario u) throws SQLException {
        String sql = "INSERT INTO usuarios(nombre_usuario, password_hash, nombre_completo, correo, rol, activo) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNombreUsuario().trim());
            ps.setString(2, u.getPasswordHash());
            ps.setString(3, u.getNombreCompleto().trim());
            ps.setString(4, u.getCorreo() == null ? "" : u.getCorreo().trim());
            ps.setString(5, u.getRol().name());
            ps.setInt(6, u.isActivo() ? 1 : 0);
            ps.executeUpdate();
        }
    }

    public void actualizar(Usuario u, boolean cambiarPassword) throws SQLException {
        String sql = cambiarPassword
                ? "UPDATE usuarios SET nombre_completo=?, correo=?, rol=?, activo=?, password_hash=? WHERE id=?"
                : "UPDATE usuarios SET nombre_completo=?, correo=?, rol=?, activo=? WHERE id=?";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, u.getNombreCompleto().trim());
            ps.setString(2, u.getCorreo() == null ? "" : u.getCorreo().trim());
            ps.setString(3, u.getRol().name());
            ps.setInt(4, u.isActivo() ? 1 : 0);
            if (cambiarPassword) {
                ps.setString(5, u.getPasswordHash());
                ps.setInt(6, u.getId());
            } else {
                ps.setInt(5, u.getId());
            }
            ps.executeUpdate();
        }
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id"),
                rs.getString("nombre_usuario"),
                rs.getString("password_hash"),
                rs.getString("nombre_completo"),
                rs.getString("correo"),
                RolUsuario.valueOf(rs.getString("rol")),
                rs.getInt("activo") == 1
        );
    }
}
