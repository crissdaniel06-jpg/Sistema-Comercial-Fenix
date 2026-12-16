package com.fenix.md;

import com.fenix.dp.Categoria;
import com.fenix.dp.MovimientoInventario;
import com.fenix.dp.Producto;
import com.fenix.util.ValidadorUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Capa de persistencia (MD) para el Módulo de Inventario:
 * Categorías, Productos electrónicos y Kárdex / Ajustes.
 */
public class InventarioMD {

    // ======================== CATEGORÍAS ========================

    public List<Categoria> listarCategorias(boolean soloActivas) throws SQLException {
        List<Categoria> lista = new ArrayList<>();
        String sql = soloActivas
                ? "SELECT * FROM categorias WHERE activo = 1 ORDER BY nombre"
                : "SELECT * FROM categorias ORDER BY nombre";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Categoria(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getInt("activo") == 1
                ));
            }
        }
        return lista;
    }

    public void guardarCategoria(Categoria c) throws SQLException {
        if (c.getId() == 0) {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(
                         "INSERT INTO categorias(nombre, descripcion, activo) VALUES (?, ?, ?)")) {
                ps.setString(1, c.getNombre().trim());
                ps.setString(2, c.getDescripcion() == null ? "" : c.getDescripcion().trim());
                ps.setInt(3, c.isActivo() ? 1 : 0);
                ps.executeUpdate();
            }
        } else {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement(
                         "UPDATE categorias SET nombre=?, descripcion=?, activo=? WHERE id=?")) {
                ps.setString(1, c.getNombre().trim());
                ps.setString(2, c.getDescripcion() == null ? "" : c.getDescripcion().trim());
                ps.setInt(3, c.isActivo() ? 1 : 0);
                ps.setInt(4, c.getId());
                ps.executeUpdate();
            }
        }
    }

    // ======================== PRODUCTOS ========================

    public List<Producto> buscarProductos(String filtroTexto, Integer categoriaId, boolean soloActivos, boolean soloStockBajo) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT p.*, c.nombre AS categoria_nombre
            FROM productos p
            JOIN categorias c ON c.id = p.categoria_id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (soloActivos) {
            sql.append(" AND p.activo = 1");
        }
        if (categoriaId != null && categoriaId > 0) {
            sql.append(" AND p.categoria_id = ?");
            params.add(categoriaId);
        }
        if (soloStockBajo) {
            sql.append(" AND p.activo = 1 AND p.stock_actual <= p.stock_minimo");
        }
        if (ValidadorUtil.esNoVacio(filtroTexto)) {
            sql.append(" AND (LOWER(p.codigo_sku) LIKE ? OR LOWER(p.nombre) LIKE ? OR LOWER(p.marca) LIKE ? OR LOWER(p.modelo) LIKE ?)");
            String like = "%" + filtroTexto.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY p.nombre ASC");

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearProducto(rs));
                }
            }
        }
        return lista;
    }

    public Producto buscarProductoPorId(int id) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            return buscarProductoPorId(conn, id);
        }
    }

    public Producto buscarProductoPorId(Connection conn, int id) throws SQLException {
        String sql = """
            SELECT p.*, c.nombre AS categoria_nombre
            FROM productos p
            JOIN categorias c ON c.id = p.categoria_id
            WHERE p.id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapearProducto(rs) : null;
            }
        }
    }

    public void guardarProducto(Producto p, int usuarioId) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                if (p.getId() == 0) {
                    String sql = """
                        INSERT INTO productos(codigo_sku, nombre, marca, modelo, descripcion, categoria_id,
                            unidad_medida, meses_garantia, precio_costo, precio_venta, stock_actual,
                            stock_minimo, grava_iva, activo)
                        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """;
                    int nuevoId;
                    try (PreparedStatement ps = conn.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, p.getCodigoSKU().trim().toUpperCase());
                        ps.setString(2, p.getNombre().trim());
                        ps.setString(3, p.getMarca().trim());
                        ps.setString(4, p.getModelo().trim());
                        ps.setString(5, p.getDescripcion() == null ? "" : p.getDescripcion().trim());
                        ps.setInt(6, p.getCategoriaId());
                        ps.setString(7, p.getUnidadMedida().trim());
                        ps.setInt(8, p.getMesesGarantia());
                        ps.setDouble(9, p.getPrecioCosto());
                        ps.setDouble(10, p.getPrecioVenta());
                        ps.setInt(11, p.getStockActual());
                        ps.setInt(12, p.getStockMinimo());
                        ps.setInt(13, p.isGravaIVA() ? 1 : 0);
                        ps.setInt(14, p.isActivo() ? 1 : 0);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            nuevoId = keys.next() ? keys.getInt(1) : 0;
                        }
                    }
                    if (p.getStockActual() > 0 && nuevoId > 0) {
                        registrarMovimientoInterno(conn, nuevoId, "AJUSTE_POSITIVO",
                                p.getStockActual(), 0, p.getStockActual(),
                                "ALTA-PROD", "Stock inicial al crear producto", usuarioId);
                    }
                } else {
                    // Al actualizar un producto no se sobrescribe stock directamente (se usa Kárdex/Ajustes)
                    String sql = """
                        UPDATE productos
                        SET codigo_sku=?, nombre=?, marca=?, modelo=?, descripcion=?, categoria_id=?,
                            unidad_medida=?, meses_garantia=?, precio_costo=?, precio_venta=?,
                            stock_minimo=?, grava_iva=?, activo=?
                        WHERE id=?
                    """;
                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, p.getCodigoSKU().trim().toUpperCase());
                        ps.setString(2, p.getNombre().trim());
                        ps.setString(3, p.getMarca().trim());
                        ps.setString(4, p.getModelo().trim());
                        ps.setString(5, p.getDescripcion() == null ? "" : p.getDescripcion().trim());
                        ps.setInt(6, p.getCategoriaId());
                        ps.setString(7, p.getUnidadMedida().trim());
                        ps.setInt(8, p.getMesesGarantia());
                        ps.setDouble(9, p.getPrecioCosto());
                        ps.setDouble(10, p.getPrecioVenta());
                        ps.setInt(11, p.getStockMinimo());
                        ps.setInt(12, p.isGravaIVA() ? 1 : 0);
                        ps.setInt(13, p.isActivo() ? 1 : 0);
                        ps.setInt(14, p.getId());
                        ps.executeUpdate();
                    }
                }
                conn.commit();
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            }
        }
    }

    // ======================== KÁRDEX Y AJUSTES ========================

    public void registrarAjusteManual(int productoId, boolean esPositivo, int cantidad, String motivo, int usuarioId) throws SQLException {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad del ajuste debe ser mayor a cero.");
        }
        if (!ValidadorUtil.esNoVacio(motivo)) {
            throw new IllegalArgumentException("Debe ingresar un motivo justificado para el ajuste (RF-INV-06).");
        }
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                Producto p = buscarProductoPorId(conn, productoId);
                if (p == null) {
                    throw new SQLException("Producto no encontrado.");
                }
                int stockAnt = p.getStockActual();
                int stockPost = esPositivo ? stockAnt + cantidad : stockAnt - cantidad;
                if (stockPost < 0) {
                    throw new IllegalStateException("El ajuste negativo no puede dejar el stock por debajo de 0 (Stock actual: " + stockAnt + ").");
                }
                try (PreparedStatement ps = conn.prepareStatement("UPDATE productos SET stock_actual = ? WHERE id = ?")) {
                    ps.setInt(1, stockPost);
                    ps.setInt(2, productoId);
                    ps.executeUpdate();
                }
                registrarMovimientoInterno(conn, productoId,
                        esPositivo ? "AJUSTE_POSITIVO" : "AJUSTE_NEGATIVO",
                        cantidad, stockAnt, stockPost, "AJUSTE-MAN", motivo.trim(), usuarioId);
                conn.commit();
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }

    public static void registrarMovimientoInterno(Connection conn, int productoId, String tipoMovimiento,
                                                  int cantidad, int stockAnterior, int stockPosterior,
                                                  String documentoOrigen, String motivo, int usuarioId) throws SQLException {
        String sql = """
            INSERT INTO movimientos_inventario(fecha, producto_id, tipo_movimiento, cantidad,
                stock_anterior, stock_posterior, documento_origen, motivo, usuario_id)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, ValidadorUtil.fechaHoraActual());
            ps.setInt(2, productoId);
            ps.setString(3, tipoMovimiento);
            ps.setInt(4, cantidad);
            ps.setInt(5, stockAnterior);
            ps.setInt(6, stockPosterior);
            ps.setString(7, documentoOrigen);
            ps.setString(8, motivo);
            ps.setInt(9, usuarioId);
            ps.executeUpdate();
        }
    }

    public List<MovimientoInventario> listarKardex(Integer productoId, int limite) throws SQLException {
        List<MovimientoInventario> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT m.*, p.codigo_sku, p.nombre AS producto_nombre, u.nombre_completo AS usuario_nombre
            FROM movimientos_inventario m
            JOIN productos p ON p.id = m.producto_id
            JOIN usuarios u ON u.id = m.usuario_id
            WHERE 1=1
        """);
        if (productoId != null && productoId > 0) {
            sql.append(" AND m.producto_id = ?");
        }
        sql.append(" ORDER BY m.id DESC LIMIT ?");

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            int idx = 1;
            if (productoId != null && productoId > 0) {
                ps.setInt(idx++, productoId);
            }
            ps.setInt(idx, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MovimientoInventario m = new MovimientoInventario();
                    m.setId(rs.getInt("id"));
                    m.setFecha(rs.getString("fecha"));
                    m.setProductoId(rs.getInt("producto_id"));
                    m.setProductoSKU(rs.getString("codigo_sku"));
                    m.setProductoNombre(rs.getString("producto_nombre"));
                    m.setTipoMovimiento(rs.getString("tipo_movimiento"));
                    m.setCantidad(rs.getInt("cantidad"));
                    m.setStockAnterior(rs.getInt("stock_anterior"));
                    m.setStockPosterior(rs.getInt("stock_posterior"));
                    m.setDocumentoOrigen(rs.getString("documento_origen"));
                    m.setMotivo(rs.getString("motivo"));
                    m.setUsuarioId(rs.getInt("usuario_id"));
                    m.setUsuarioNombre(rs.getString("usuario_nombre"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCodigoSKU(rs.getString("codigo_sku"));
        p.setNombre(rs.getString("nombre"));
        p.setMarca(rs.getString("marca"));
        p.setModelo(rs.getString("modelo"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoriaNombre(rs.getString("categoria_nombre"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setMesesGarantia(rs.getInt("meses_garantia"));
        p.setPrecioCosto(rs.getDouble("precio_costo"));
        p.setPrecioVenta(rs.getDouble("precio_venta"));
        p.setStockActual(rs.getInt("stock_actual"));
        p.setStockMinimo(rs.getInt("stock_minimo"));
        p.setGravaIVA(rs.getInt("grava_iva") == 1);
        p.setActivo(rs.getInt("activo") == 1);
        return p;
    }
}
