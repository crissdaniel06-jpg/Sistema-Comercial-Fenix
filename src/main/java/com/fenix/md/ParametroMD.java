package com.fenix.md;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Acceso a parámetros configurables del sistema (IVA, establecimiento, punto de emisión, secuenciales).
 */
public class ParametroMD {

    public String obtenerValor(String clave, String defecto) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            return obtenerValor(conn, clave, defecto);
        }
    }

    public String obtenerValor(Connection conn, String clave, String defecto) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement("SELECT valor FROM parametros WHERE clave = ?")) {
            ps.setString(1, clave);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : defecto;
            }
        }
    }

    public void actualizarValor(String clave, String valor) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            actualizarValor(conn, clave, valor);
        }
    }

    public void actualizarValor(Connection conn, String clave, String valor) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO parametros(clave, valor) VALUES (?, ?) ON CONFLICT(clave) DO UPDATE SET valor = excluded.valor")) {
            ps.setString(1, clave);
            ps.setString(2, valor);
            ps.executeUpdate();
        }
    }

    public double obtenerPorcentajeIva() throws SQLException {
        return Double.parseDouble(obtenerValor("IVA_PORCENTAJE", "15.0"));
    }

    public int siguienteSecuencial(Connection conn, String claveSecuencial) throws SQLException {
        int actual = Integer.parseInt(obtenerValor(conn, claveSecuencial, "1"));
        actualizarValor(conn, claveSecuencial, String.valueOf(actual + 1));
        return actual;
    }
}
