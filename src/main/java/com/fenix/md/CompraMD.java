package com.fenix.md;

import com.fenix.dp.Compra;
import com.fenix.dp.DetalleCompra;
import com.fenix.dp.Producto;
import com.fenix.dp.Proveedor;
import com.fenix.util.ValidadorUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de persistencia (MD) para el Módulo de Compras:
 * Proveedores, Órdenes de Compra y Recepción atómica hacia Inventario.
 */
public class CompraMD {
    private final ParametroMD parametroMD = new ParametroMD();
    private final InventarioMD inventarioMD = new InventarioMD();

    // ======================== PROVEEDORES ========================

    public List<Proveedor> listarProveedores(boolean soloActivos) throws SQLException {
        List<Proveedor> lista = new ArrayList<>();
        String sql = soloActivos
                ? "SELECT * FROM proveedores WHERE activo = 1 ORDER BY razon_social"
                : "SELECT * FROM proveedores ORDER BY razon_social";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Proveedor p = new Proveedor();
                p.setId(rs.getInt("id"));
                p.setRuc(rs.getString("ruc"));
                p.setRazonSocial(rs.getString("razon_social"));
                p.setDireccion(rs.getString("direccion"));
                p.setTelefono(rs.getString("telefono"));
                p.setCorreo(rs.getString("correo"));
                p.setActivo(rs.getInt("activo") == 1);
                lista.add(p);
            }
        }
        return lista;
    }

    public void guardarProveedor(Proveedor p) throws SQLException {
        if (p.getId() == 0) {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO proveedores(ruc, razon_social, direccion, telefono, correo, activo) VALUES (?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, p.getRuc().trim());
                ps.setString(2, p.getRazonSocial().trim());
                ps.setString(3, p.getDireccion() == null ? "" : p.getDireccion().trim());
                ps.setString(4, p.getTelefono() == null ? "" : p.getTelefono().trim());
                ps.setString(5, p.getCorreo() == null ? "" : p.getCorreo().trim());
                ps.setInt(6, p.isActivo() ? 1 : 0);
                ps.executeUpdate();
            }
        } else {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE proveedores SET ruc=?, razon_social=?, direccion=?, telefono=?, correo=?, activo=? WHERE id=?")) {
                ps.setString(1, p.getRuc().trim());
                ps.setString(2, p.getRazonSocial().trim());
                ps.setString(3, p.getDireccion() == null ? "" : p.getDireccion().trim());
                ps.setString(4, p.getTelefono() == null ? "" : p.getTelefono().trim());
                ps.setString(5, p.getCorreo() == null ? "" : p.getCorreo().trim());
                ps.setInt(6, p.isActivo() ? 1 : 0);
                ps.setInt(7, p.getId());
                ps.executeUpdate();
            }
        }
    }

    // ======================== ÓRDENES DE COMPRA ========================

    public Compra crearOrdenCompra(int proveedorId, int usuarioId, List<DetalleCompra> detalles) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                int sec = parametroMD.siguienteSecuencial(conn, "SECUENCIAL_COMPRA");
                String numeroOrden = String.format("OC-%06d", sec);
                double ivaPct = Double.parseDouble(parametroMD.obtenerValor(conn, "IVA_PORCENTAJE", "15.0"));

                double subtotal = 0.0;
                for (DetalleCompra d : detalles) {
                    double sub = ValidadorUtil.redondear(d.getCantidad() * d.getCostoUnitario());
                    d.setSubtotal(sub);
                    subtotal += sub;
                }
                subtotal = ValidadorUtil.redondear(subtotal);
                double impuesto = ValidadorUtil.redondear(subtotal * (ivaPct / 100.0));
                double total = ValidadorUtil.redondear(subtotal + impuesto);
                String fechaEmision = ValidadorUtil.fechaHoraActual();

                int compraId;
                try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO compras(numero_orden, proveedor_id, usuario_id, fecha_emision,
                        subtotal, impuesto, total, estado)
                    VALUES (?, ?, ?, ?, ?, ?, ?, 'EMITIDA')
                """, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, numeroOrden);
                    ps.setInt(2, proveedorId);
                    ps.setInt(3, usuarioId);
                    ps.setString(4, fechaEmision);
                    ps.setDouble(5, subtotal);
                    ps.setDouble(6, impuesto);
                    ps.setDouble(7, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        compraId = keys.next() ? keys.getInt(1) : 0;
                    }
                }

                try (PreparedStatement psDet = conn.prepareStatement("""
                    INSERT INTO detalle_compra(compra_id, producto_id, cantidad, costo_unitario, subtotal)
                    VALUES (?, ?, ?, ?, ?)
                """)) {
                    for (DetalleCompra d : detalles) {
                        psDet.setInt(1, compraId);
                        psDet.setInt(2, d.getProductoId());
                        psDet.setInt(3, d.getCantidad());
                        psDet.setDouble(4, d.getCostoUnitario());
                        psDet.setDouble(5, d.getSubtotal());
                        psDet.executeUpdate();
                    }
                }

                conn.commit();
                return buscarCompraPorId(compraId);
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                throw new SQLException(ex);
            }
        }
    }

    /**
     * Recepción atómica de mercadería (RF-COM-03, RF-COM-04, RNF-04):
     * actualiza estado a RECIBIDA, suma stock, actualiza costo opcionalmente y registra Kárdex.
     */
    public void recibirOrdenCompra(int compraId, boolean actualizarCostos, int usuarioId) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                Compra compra = buscarCompraPorId(conn, compraId);
                if (compra == null) {
                    throw new IllegalArgumentException("Orden de compra no encontrada.");
                }
                if (!"EMITIDA".equals(compra.getEstado())) {
                    throw new IllegalStateException("Solo se pueden recibir órdenes en estado EMITIDA (estado actual: " + compra.getEstado() + ").");
                }

                String fechaRec = ValidadorUtil.fechaHoraActual();
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE compras SET estado = 'RECIBIDA', fecha_recepcion = ? WHERE id = ?")) {
                    ps.setString(1, fechaRec);
                    ps.setInt(2, compraId);
                    ps.executeUpdate();
                }

                for (DetalleCompra d : compra.getDetalles()) {
                    Producto prod = inventarioMD.buscarProductoPorId(conn, d.getProductoId());
                    if (prod == null) {
                        throw new SQLException("Producto no encontrado ID=" + d.getProductoId());
                    }
                    int stockAnt = prod.getStockActual();
                    int stockPost = stockAnt + d.getCantidad();

                    if (actualizarCostos) {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE productos SET stock_actual = ?, precio_costo = ? WHERE id = ?")) {
                            ps.setInt(1, stockPost);
                            ps.setDouble(2, d.getCostoUnitario());
                            ps.setInt(3, prod.getId());
                            ps.executeUpdate();
                        }
                    } else {
                        try (PreparedStatement ps = conn.prepareStatement(
                                "UPDATE productos SET stock_actual = ? WHERE id = ?")) {
                            ps.setInt(1, stockPost);
                            ps.setInt(2, prod.getId());
                            ps.executeUpdate();
                        }
                    }

                    InventarioMD.registrarMovimientoInterno(conn, prod.getId(), "ENTRADA_COMPRA",
                            d.getCantidad(), stockAnt, stockPost, compra.getNumeroOrden(),
                            "Recepción de compra " + compra.getNumeroOrden() + " (" + compra.getProveedorNombre() + ")",
                            usuarioId);
                }

                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }

    public void anularOrdenCompra(int compraId, String motivo) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            Compra c = buscarCompraPorId(conn, compraId);
            if (c == null) {
                throw new IllegalArgumentException("Orden de compra no encontrada.");
            }
            if (!"EMITIDA".equals(c.getEstado())) {
                throw new IllegalStateException("No se puede anular una orden en estado " + c.getEstado()
                        + " para proteger la integridad del inventario (RF-COM-05).");
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE compras SET estado = 'ANULADA', motivo_anulacion = ? WHERE id = ?")) {
                ps.setString(1, motivo.trim());
                ps.setInt(2, compraId);
                ps.executeUpdate();
            }
        }
    }

    public List<Compra> listarCompras(String estadoFiltro, String textoFiltro) throws SQLException {
        List<Compra> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT c.*, pr.razon_social AS proveedor_nombre, u.nombre_completo AS usuario_nombre
            FROM compras c
            JOIN proveedores pr ON pr.id = c.proveedor_id
            JOIN usuarios u ON u.id = c.usuario_id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (ValidadorUtil.esNoVacio(estadoFiltro) && !"TODOS".equals(estadoFiltro)) {
            sql.append(" AND c.estado = ?");
            params.add(estadoFiltro);
        }
        if (ValidadorUtil.esNoVacio(textoFiltro)) {
            sql.append(" AND (LOWER(c.numero_orden) LIKE ? OR LOWER(pr.razon_social) LIKE ?)");
            String like = "%" + textoFiltro.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY c.id DESC");

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCompra(rs));
                }
            }
        }
        return lista;
    }

    public Compra buscarCompraPorId(int compraId) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            return buscarCompraPorId(conn, compraId);
        }
    }

    private Compra buscarCompraPorId(Connection conn, int compraId) throws SQLException {
        String sql = """
            SELECT c.*, pr.razon_social AS proveedor_nombre, u.nombre_completo AS usuario_nombre
            FROM compras c
            JOIN proveedores pr ON pr.id = c.proveedor_id
            JOIN usuarios u ON u.id = c.usuario_id
            WHERE c.id = ?
        """;
        Compra compra = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, compraId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    compra = mapearCompra(rs);
                }
            }
        }
        if (compra != null) {
            String sqlDet = """
                SELECT dc.*, p.codigo_sku, p.nombre AS producto_nombre
                FROM detalle_compra dc
                JOIN productos p ON p.id = dc.producto_id
                WHERE dc.compra_id = ?
            """;
            try (PreparedStatement ps = conn.prepareStatement(sqlDet)) {
                ps.setInt(1, compraId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        DetalleCompra d = new DetalleCompra();
                        d.setId(rs.getInt("id"));
                        d.setCompraId(rs.getInt("compra_id"));
                        d.setProductoId(rs.getInt("producto_id"));
                        d.setProductoSKU(rs.getString("codigo_sku"));
                        d.setProductoNombre(rs.getString("producto_nombre"));
                        d.setCantidad(rs.getInt("cantidad"));
                        d.setCostoUnitario(rs.getDouble("costo_unitario"));
                        d.setSubtotal(rs.getDouble("subtotal"));
                        compra.getDetalles().add(d);
                    }
                }
            }
        }
        return compra;
    }

    private Compra mapearCompra(ResultSet rs) throws SQLException {
        Compra c = new Compra();
        c.setId(rs.getInt("id"));
        c.setNumeroOrden(rs.getString("numero_orden"));
        c.setProveedorId(rs.getInt("proveedor_id"));
        c.setProveedorNombre(rs.getString("proveedor_nombre"));
        c.setUsuarioId(rs.getInt("usuario_id"));
        c.setUsuarioNombre(rs.getString("usuario_nombre"));
        c.setFechaEmision(rs.getString("fecha_emision"));
        c.setFechaRecepcion(rs.getString("fecha_recepcion"));
        c.setSubtotal(rs.getDouble("subtotal"));
        c.setImpuesto(rs.getDouble("impuesto"));
        c.setTotal(rs.getDouble("total"));
        c.setEstado(rs.getString("estado"));
        c.setMotivoAnulacion(rs.getString("motivo_anulacion"));
        return c;
    }
}
