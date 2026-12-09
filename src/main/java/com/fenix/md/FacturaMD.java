package com.fenix.md;

import com.fenix.dp.Factura;
import com.fenix.dp.Pago;
import com.fenix.util.ValidadorUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de persistencia (MD) para el Módulo de Facturación:
 * Consulta de facturas, registro de pagos múltiples y anulación con trazabilidad.
 */
public class FacturaMD {

    public List<Factura> listarFacturas(String estadoFiltro, String textoFiltro) throws SQLException {
        List<Factura> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT f.*, v.numero_venta, c.identificacion AS cliente_ident,
                   c.nombre_razon_social AS cliente_nombre, c.direccion AS cliente_dir,
                   c.telefono AS cliente_tel, c.correo AS cliente_correo,
                   u.nombre_completo AS usuario_nombre,
                   COALESCE((SELECT SUM(monto) FROM pagos p WHERE p.factura_id = f.id), 0) AS total_pagado
            FROM facturas f
            JOIN ventas v ON v.id = f.venta_id
            JOIN clientes c ON c.id = f.cliente_id
            JOIN usuarios u ON u.id = f.usuario_id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (ValidadorUtil.esNoVacio(estadoFiltro) && !"TODOS".equals(estadoFiltro)) {
            sql.append(" AND f.estado = ?");
            params.add(estadoFiltro);
        }
        if (ValidadorUtil.esNoVacio(textoFiltro)) {
            sql.append(" AND (LOWER(f.numero_secuencial) LIKE ? OR LOWER(c.nombre_razon_social) LIKE ? OR LOWER(c.identificacion) LIKE ?)");
            String like = "%" + textoFiltro.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY f.id DESC");

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearFactura(rs));
                }
            }
        }
        return lista;
    }

    public Factura buscarFacturaCompleta(int facturaId) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            return buscarFacturaCompleta(conn, facturaId);
        }
    }

    private Factura buscarFacturaCompleta(Connection conn, int facturaId) throws SQLException {
        String sql = """
            SELECT f.*, v.numero_venta, c.identificacion AS cliente_ident,
                   c.nombre_razon_social AS cliente_nombre, c.direccion AS cliente_dir,
                   c.telefono AS cliente_tel, c.correo AS cliente_correo,
                   u.nombre_completo AS usuario_nombre,
                   COALESCE((SELECT SUM(monto) FROM pagos p WHERE p.factura_id = f.id), 0) AS total_pagado
            FROM facturas f
            JOIN ventas v ON v.id = f.venta_id
            JOIN clientes c ON c.id = f.cliente_id
            JOIN usuarios u ON u.id = f.usuario_id
            WHERE f.id = ?
        """;
        Factura f = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, facturaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    f = mapearFactura(rs);
                }
            }
        }
        if (f != null) {
            f.setDetalles(VentaMD.cargarDetallesVenta(conn, f.getVentaId()));
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT * FROM pagos WHERE factura_id = ? ORDER BY id ASC")) {
                ps.setInt(1, facturaId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Pago p = new Pago();
                        p.setId(rs.getInt("id"));
                        p.setFacturaId(rs.getInt("factura_id"));
                        p.setFechaPago(rs.getString("fecha_pago"));
                        p.setFormaPago(rs.getString("forma_pago"));
                        p.setMonto(rs.getDouble("monto"));
                        p.setReferencia(rs.getString("referencia"));
                        f.getPagos().add(p);
                    }
                }
            }
        }
        return f;
    }

    /**
     * Registra un pago (único o parcial/mixto) y actualiza el estado a PAGADA al cubrir el total (RF-FAC-02).
     */
    public Factura registrarPago(int facturaId, String formaPago, double monto, String referencia) throws SQLException {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto del pago debe ser mayor a cero.");
        }
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                Factura f = buscarFacturaCompleta(conn, facturaId);
                if (f == null) {
                    throw new IllegalArgumentException("Factura no encontrada.");
                }
                if ("ANULADA".equals(f.getEstado())) {
                    throw new IllegalStateException("No se pueden registrar pagos sobre una factura ANULADA.");
                }
                if ("PAGADA".equals(f.getEstado())) {
                    throw new IllegalStateException("La factura ya se encuentra totalmente PAGADA.");
                }
                double saldo = f.getSaldoPendiente();
                if (monto > saldo + 0.01) {
                    throw new IllegalArgumentException("El monto ingresado (" + ValidadorUtil.formatoMoneda(monto)
                            + ") supera el saldo pendiente (" + ValidadorUtil.formatoMoneda(saldo) + ").");
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO pagos(factura_id, fecha_pago, forma_pago, monto, referencia) VALUES (?, ?, ?, ?, ?)")) {
                    ps.setInt(1, facturaId);
                    ps.setString(2, ValidadorUtil.fechaHoraActual());
                    ps.setString(3, formaPago);
                    ps.setDouble(4, ValidadorUtil.redondear(monto));
                    ps.setString(5, referencia == null ? "" : referencia.trim());
                    ps.executeUpdate();
                }

                double nuevoPagado = ValidadorUtil.redondear(f.getTotalPagado() + monto);
                if (nuevoPagado >= f.getTotal() - 0.01) {
                    try (PreparedStatement psUpd = conn.prepareStatement(
                            "UPDATE facturas SET estado = 'PAGADA' WHERE id = ?")) {
                        psUpd.setInt(1, facturaId);
                        psUpd.executeUpdate();
                    }
                }

                conn.commit();
                return buscarFacturaCompleta(facturaId);
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }

    /**
     * Anulación con trazabilidad sin borrado físico (RF-FAC-04, RNF-05).
     */
    public void anularFactura(int facturaId, String motivo) throws SQLException {
        if (!ValidadorUtil.esNoVacio(motivo)) {
            throw new IllegalArgumentException("Debe ingresar un motivo obligatorio para anular la factura.");
        }
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            Factura f = buscarFacturaCompleta(conn, facturaId);
            if (f == null) {
                throw new IllegalArgumentException("Factura no encontrada.");
            }
            if ("ANULADA".equals(f.getEstado())) {
                throw new IllegalStateException("La factura ya está anulada.");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE facturas SET estado = 'ANULADA', motivo_anulacion = ? WHERE id = ?")) {
                ps.setString(1, motivo.trim());
                ps.setInt(2, facturaId);
                ps.executeUpdate();
            }
        }
    }

    private Factura mapearFactura(ResultSet rs) throws SQLException {
        Factura f = new Factura();
        f.setId(rs.getInt("id"));
        f.setNumeroSecuencial(rs.getString("numero_secuencial"));
        f.setVentaId(rs.getInt("venta_id"));
        f.setNumeroVenta(rs.getString("numero_venta"));
        f.setClienteId(rs.getInt("cliente_id"));
        f.setClienteIdentificacion(rs.getString("cliente_ident"));
        f.setClienteNombre(rs.getString("cliente_nombre"));
        f.setClienteDireccion(rs.getString("cliente_dir"));
        f.setClienteTelefono(rs.getString("cliente_tel"));
        f.setClienteCorreo(rs.getString("cliente_correo"));
        f.setUsuarioId(rs.getInt("usuario_id"));
        f.setUsuarioNombre(rs.getString("usuario_nombre"));
        f.setFechaEmision(rs.getString("fecha_emision"));
        f.setSubtotalGravado(rs.getDouble("subtotal_gravado"));
        f.setSubtotalCero(rs.getDouble("subtotal_cero"));
        f.setDescuentoTotal(rs.getDouble("descuento_total"));
        f.setIvaPorcentaje(rs.getDouble("iva_porcentaje"));
        f.setIva(rs.getDouble("iva"));
        f.setTotal(rs.getDouble("total"));
        f.setTotalPagado(rs.getDouble("total_pagado"));
        f.setEstado(rs.getString("estado"));
        f.setMotivoAnulacion(rs.getString("motivo_anulacion"));
        return f;
    }
}
