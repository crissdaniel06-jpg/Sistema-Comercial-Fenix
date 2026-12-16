package com.fenix.md;

import com.fenix.dp.Cliente;
import com.fenix.dp.DetalleVenta;
import com.fenix.dp.Factura;
import com.fenix.dp.Producto;
import com.fenix.dp.Venta;
import com.fenix.util.ValidadorUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Capa de persistencia (MD) para el Módulo de Ventas:
 * Clientes, confirmación atómica de venta (descuento de stock + Kárdex + emisión de factura)
 * y anulación/devolución con reverso de inventario.
 */
public class VentaMD {
    private final ParametroMD parametroMD = new ParametroMD();
    private final InventarioMD inventarioMD = new InventarioMD();

    // ======================== CLIENTES ========================

    public List<Cliente> listarClientes(boolean soloActivos) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = soloActivos
                ? "SELECT * FROM clientes WHERE activo = 1 ORDER BY nombre_razon_social"
                : "SELECT * FROM clientes ORDER BY nombre_razon_social";
        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente c = new Cliente();
                c.setId(rs.getInt("id"));
                c.setTipoIdentificacion(rs.getString("tipo_identificacion"));
                c.setIdentificacion(rs.getString("identificacion"));
                c.setNombreRazonSocial(rs.getString("nombre_razon_social"));
                c.setDireccion(rs.getString("direccion"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                c.setActivo(rs.getInt("activo") == 1);
                lista.add(c);
            }
        }
        return lista;
    }

    public void guardarCliente(Cliente c) throws SQLException {
        if (c.getId() == 0) {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement("""
                     INSERT INTO clientes(tipo_identificacion, identificacion, nombre_razon_social,
                         direccion, telefono, correo, activo)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                 """)) {
                ps.setString(1, c.getTipoIdentificacion());
                ps.setString(2, c.getIdentificacion().trim());
                ps.setString(3, c.getNombreRazonSocial().trim());
                ps.setString(4, c.getDireccion() == null ? "" : c.getDireccion().trim());
                ps.setString(5, c.getTelefono() == null ? "" : c.getTelefono().trim());
                ps.setString(6, c.getCorreo() == null ? "" : c.getCorreo().trim());
                ps.setInt(7, c.isActivo() ? 1 : 0);
                ps.executeUpdate();
            }
        } else {
            try (Connection conn = ConexionSQLite.obtenerConexion();
                 PreparedStatement ps = conn.prepareStatement("""
                     UPDATE clientes
                     SET tipo_identificacion=?, identificacion=?, nombre_razon_social=?,
                         direccion=?, telefono=?, correo=?, activo=?
                     WHERE id=?
                 """)) {
                ps.setString(1, c.getTipoIdentificacion());
                ps.setString(2, c.getIdentificacion().trim());
                ps.setString(3, c.getNombreRazonSocial().trim());
                ps.setString(4, c.getDireccion() == null ? "" : c.getDireccion().trim());
                ps.setString(5, c.getTelefono() == null ? "" : c.getTelefono().trim());
                ps.setString(6, c.getCorreo() == null ? "" : c.getCorreo().trim());
                ps.setInt(7, c.isActivo() ? 1 : 0);
                ps.setInt(8, c.getId());
                ps.executeUpdate();
            }
        }
    }

    // ======================== VENTAS (ACID) ========================

    /**
     * Confirma la venta de forma atómica (RF-VEN-03, RF-VEN-04, RF-VEN-05, RF-FAC-01, RNF-04):
     * 1. Valida stock disponible de todos los ítems.
     * 2. Calcula subtotal gravado, subtotal 0%, descuentos, IVA y total.
     * 3. Registra venta + detalles.
     * 4. Descuenta inventario y registra Kárdex de salida.
     * 5. Emite automáticamente la factura secuencial vinculada.
     */
    public Factura confirmarVentaYFacturar(int clienteId, int usuarioId, List<DetalleVenta> detalles) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                // 1. Validar stock agregado por producto (soporta líneas repetidas con distinto número de serie)
                Map<Integer, Integer> requeridosPorProducto = new HashMap<>();
                for (DetalleVenta d : detalles) {
                    if (d.getCantidad() <= 0) {
                        throw new IllegalArgumentException("La cantidad vendida debe ser mayor a cero.");
                    }
                    requeridosPorProducto.merge(d.getProductoId(), d.getCantidad(), Integer::sum);
                }
                Map<Integer, Producto> productosCargados = new HashMap<>();
                for (Map.Entry<Integer, Integer> entry : requeridosPorProducto.entrySet()) {
                    Producto p = inventarioMD.buscarProductoPorId(conn, entry.getKey());
                    if (p == null || !p.isActivo()) {
                        throw new IllegalStateException("El producto seleccionado no existe o está inactivo.");
                    }
                    if (p.getStockActual() < entry.getValue()) {
                        throw new IllegalStateException("Stock insuficiente para " + p.getNombre()
                                + " (" + p.getCodigoSKU() + "). Disponible: " + p.getStockActual()
                                + ", Solicitado: " + entry.getValue());
                    }
                    productosCargados.put(p.getId(), p);
                }

                // 2. Calcular totales con IVA configurable
                double ivaPct = Double.parseDouble(parametroMD.obtenerValor(conn, "IVA_PORCENTAJE", "15.0"));
                double subGravado = 0.0;
                double subCero = 0.0;
                double descuentoTotal = 0.0;

                for (DetalleVenta d : detalles) {
                    Producto p = productosCargados.get(d.getProductoId());
                    double bruto = ValidadorUtil.redondear(d.getCantidad() * d.getPrecioUnitario());
                    if (d.getDescuentoLinea() < 0 || d.getDescuentoLinea() > bruto) {
                        throw new IllegalArgumentException("Descuento inválido en " + p.getNombre());
                    }
                    double subLinea = ValidadorUtil.redondear(bruto - d.getDescuentoLinea());
                    d.setSubtotal(subLinea);
                    descuentoTotal += d.getDescuentoLinea();
                    if (p.isGravaIVA()) {
                        subGravado += subLinea;
                    } else {
                        subCero += subLinea;
                    }
                }

                subGravado = ValidadorUtil.redondear(subGravado);
                subCero = ValidadorUtil.redondear(subCero);
                descuentoTotal = ValidadorUtil.redondear(descuentoTotal);
                double iva = ValidadorUtil.redondear(subGravado * (ivaPct / 100.0));
                double total = ValidadorUtil.redondear(subGravado + subCero + iva);

                String fecha = ValidadorUtil.fechaHoraActual();
                int secVenta = parametroMD.siguienteSecuencial(conn, "SECUENCIAL_VENTA");
                String numeroVenta = String.format("VEN-%06d", secVenta);

                // 3. Insertar venta
                int ventaId;
                try (PreparedStatement ps = conn.prepareStatement("""
                    INSERT INTO ventas(numero_venta, cliente_id, usuario_id, fecha, subtotal_gravado,
                        subtotal_cero, descuento, iva_porcentaje, impuesto, total, estado)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'CONFIRMADA')
                """, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, numeroVenta);
                    ps.setInt(2, clienteId);
                    ps.setInt(3, usuarioId);
                    ps.setString(4, fecha);
                    ps.setDouble(5, subGravado);
                    ps.setDouble(6, subCero);
                    ps.setDouble(7, descuentoTotal);
                    ps.setDouble(8, ivaPct);
                    ps.setDouble(9, iva);
                    ps.setDouble(10, total);
                    ps.executeUpdate();
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        ventaId = keys.next() ? keys.getInt(1) : 0;
                    }
                }

                // 4. Insertar detalle de venta y descontar stock + Kárdex
                try (PreparedStatement psDet = conn.prepareStatement("""
                    INSERT INTO detalle_venta(venta_id, producto_id, cantidad, numero_serie,
                        precio_unitario, descuento_linea, subtotal)
                    VALUES (?, ?, ?, ?, ?, ?, ?)
                """)) {
                    for (DetalleVenta d : detalles) {
                        psDet.setInt(1, ventaId);
                        psDet.setInt(2, d.getProductoId());
                        psDet.setInt(3, d.getCantidad());
                        psDet.setString(4, d.getNumeroSerie() == null ? "" : d.getNumeroSerie().trim());
                        psDet.setDouble(5, d.getPrecioUnitario());
                        psDet.setDouble(6, d.getDescuentoLinea());
                        psDet.setDouble(7, d.getSubtotal());
                        psDet.executeUpdate();

                        Producto p = productosCargados.get(d.getProductoId());
                        int stockAnt = p.getStockActual();
                        int stockPost = stockAnt - d.getCantidad();
                        p.setStockActual(stockPost);

                        try (PreparedStatement psUpd = conn.prepareStatement(
                                "UPDATE productos SET stock_actual = ? WHERE id = ?")) {
                            psUpd.setInt(1, stockPost);
                            psUpd.setInt(2, p.getId());
                            psUpd.executeUpdate();
                        }

                        InventarioMD.registrarMovimientoInterno(conn, p.getId(), "SALIDA_VENTA",
                                d.getCantidad(), stockAnt, stockPost, numeroVenta,
                                "Salida por venta " + numeroVenta, usuarioId);
                    }
                }

                // 5. Generar factura secuencial (001-001-000000001)
                String est = parametroMD.obtenerValor(conn, "ESTABLECIMIENTO", "001");
                String pto = parametroMD.obtenerValor(conn, "PUNTO_EMISION", "001");
                int secFac = parametroMD.siguienteSecuencial(conn, "SECUENCIAL_FACTURA");
                String numeroSecuencial = String.format("%s-%s-%09d", est, pto, secFac);

                int facturaId;
                try (PreparedStatement psFac = conn.prepareStatement("""
                    INSERT INTO facturas(numero_secuencial, venta_id, cliente_id, usuario_id,
                        fecha_emision, subtotal_gravado, subtotal_cero, descuento_total,
                        iva_porcentaje, iva, total, estado)
                    VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'EMITIDA')
                """, PreparedStatement.RETURN_GENERATED_KEYS)) {
                    psFac.setString(1, numeroSecuencial);
                    psFac.setInt(2, ventaId);
                    psFac.setInt(3, clienteId);
                    psFac.setInt(4, usuarioId);
                    psFac.setString(5, fecha);
                    psFac.setDouble(6, subGravado);
                    psFac.setDouble(7, subCero);
                    psFac.setDouble(8, descuentoTotal);
                    psFac.setDouble(9, ivaPct);
                    psFac.setDouble(10, iva);
                    psFac.setDouble(11, total);
                    psFac.executeUpdate();
                    try (ResultSet keys = psFac.getGeneratedKeys()) {
                        facturaId = keys.next() ? keys.getInt(1) : 0;
                    }
                }

                conn.commit();
                return new FacturaMD().buscarFacturaCompleta(facturaId);
            } catch (Exception ex) {
                conn.rollback();
                if (ex instanceof SQLException) throw (SQLException) ex;
                if (ex instanceof RuntimeException) throw (RuntimeException) ex;
                throw new SQLException(ex);
            }
        }
    }

    /**
     * Anulación y devolución atómica de venta (RF-VEN-06):
     * revierte el inventario con movimiento DEVOLUCION_VENTA y anula la factura vinculada.
     */
    public void anularVentaYDevolverStock(int ventaId, String motivo, int usuarioId) throws SQLException {
        if (!ValidadorUtil.esNoVacio(motivo)) {
            throw new IllegalArgumentException("Debe especificar un motivo de anulación/devolución.");
        }
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            conn.setAutoCommit(false);
            try {
                Venta venta = buscarVentaPorId(conn, ventaId);
                if (venta == null) {
                    throw new IllegalArgumentException("Venta no encontrada.");
                }
                if (!"CONFIRMADA".equals(venta.getEstado())) {
                    throw new IllegalStateException("La venta ya se encuentra en estado " + venta.getEstado());
                }

                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE ventas SET estado = 'ANULADA', motivo_anulacion = ? WHERE id = ?")) {
                    ps.setString(1, motivo.trim());
                    ps.setInt(2, ventaId);
                    ps.executeUpdate();
                }

                // Anular factura vinculada si existe
                try (PreparedStatement psFac = conn.prepareStatement(
                        "UPDATE facturas SET estado = 'ANULADA', motivo_anulacion = ? WHERE venta_id = ? AND estado != 'ANULADA'")) {
                    psFac.setString(1, "Anulada por devolución de venta " + venta.getNumeroVenta() + ": " + motivo.trim());
                    psFac.setInt(2, ventaId);
                    psFac.executeUpdate();
                }

                // Devolver stock en Inventario + Kárdex
                for (DetalleVenta d : venta.getDetalles()) {
                    Producto p = inventarioMD.buscarProductoPorId(conn, d.getProductoId());
                    int stockAnt = p.getStockActual();
                    int stockPost = stockAnt + d.getCantidad();
                    try (PreparedStatement psUpd = conn.prepareStatement(
                            "UPDATE productos SET stock_actual = ? WHERE id = ?")) {
                        psUpd.setInt(1, stockPost);
                        psUpd.setInt(2, p.getId());
                        psUpd.executeUpdate();
                    }
                    InventarioMD.registrarMovimientoInterno(conn, p.getId(), "DEVOLUCION_VENTA",
                            d.getCantidad(), stockAnt, stockPost, venta.getNumeroVenta(),
                            "Devolución por anulación de venta " + venta.getNumeroVenta() + ": " + motivo.trim(),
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

    public List<Venta> listarVentas(String estadoFiltro, String textoFiltro) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT v.*, c.identificacion AS cliente_ident, c.nombre_razon_social AS cliente_nombre,
                   u.nombre_completo AS usuario_nombre
            FROM ventas v
            JOIN clientes c ON c.id = v.cliente_id
            JOIN usuarios u ON u.id = v.usuario_id
            WHERE 1=1
        """);
        List<Object> params = new ArrayList<>();
        if (ValidadorUtil.esNoVacio(estadoFiltro) && !"TODOS".equals(estadoFiltro)) {
            sql.append(" AND v.estado = ?");
            params.add(estadoFiltro);
        }
        if (ValidadorUtil.esNoVacio(textoFiltro)) {
            sql.append(" AND (LOWER(v.numero_venta) LIKE ? OR LOWER(c.nombre_razon_social) LIKE ? OR LOWER(c.identificacion) LIKE ? OR LOWER(u.nombre_completo) LIKE ?)");
            String like = "%" + textoFiltro.trim().toLowerCase() + "%";
            params.add(like);
            params.add(like);
            params.add(like);
            params.add(like);
        }
        sql.append(" ORDER BY v.id DESC");

        try (Connection conn = ConexionSQLite.obtenerConexion();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearVenta(rs));
                }
            }
        }
        return lista;
    }

    public Venta buscarVentaPorId(int ventaId) throws SQLException {
        try (Connection conn = ConexionSQLite.obtenerConexion()) {
            return buscarVentaPorId(conn, ventaId);
        }
    }

    private Venta buscarVentaPorId(Connection conn, int ventaId) throws SQLException {
        String sql = """
            SELECT v.*, c.identificacion AS cliente_ident, c.nombre_razon_social AS cliente_nombre,
                   u.nombre_completo AS usuario_nombre
            FROM ventas v
            JOIN clientes c ON c.id = v.cliente_id
            JOIN usuarios u ON u.id = v.usuario_id
            WHERE v.id = ?
        """;
        Venta venta = null;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    venta = mapearVenta(rs);
                }
            }
        }
        if (venta != null) {
            venta.setDetalles(cargarDetallesVenta(conn, ventaId));
        }
        return venta;
    }

    public static List<DetalleVenta> cargarDetallesVenta(Connection conn, int ventaId) throws SQLException {
        List<DetalleVenta> detalles = new ArrayList<>();
        String sql = """
            SELECT dv.*, p.codigo_sku, p.nombre AS producto_nombre, p.marca, p.modelo,
                   p.meses_garantia, p.grava_iva
            FROM detalle_venta dv
            JOIN productos p ON p.id = dv.producto_id
            WHERE dv.venta_id = ?
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ventaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleVenta d = new DetalleVenta();
                    d.setId(rs.getInt("id"));
                    d.setVentaId(rs.getInt("venta_id"));
                    d.setProductoId(rs.getInt("producto_id"));
                    d.setProductoSKU(rs.getString("codigo_sku"));
                    d.setProductoNombre(rs.getString("producto_nombre"));
                    d.setProductoMarca(rs.getString("marca"));
                    d.setProductoModelo(rs.getString("modelo"));
                    d.setMesesGarantia(rs.getInt("meses_garantia"));
                    d.setGravaIVA(rs.getInt("grava_iva") == 1);
                    d.setCantidad(rs.getInt("cantidad"));
                    d.setNumeroSerie(rs.getString("numero_serie"));
                    d.setPrecioUnitario(rs.getDouble("precio_unitario"));
                    d.setDescuentoLinea(rs.getDouble("descuento_linea"));
                    d.setSubtotal(rs.getDouble("subtotal"));
                    detalles.add(d);
                }
            }
        }
        return detalles;
    }

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setId(rs.getInt("id"));
        v.setNumeroVenta(rs.getString("numero_venta"));
        v.setClienteId(rs.getInt("cliente_id"));
        v.setClienteIdentificacion(rs.getString("cliente_ident"));
        v.setClienteNombre(rs.getString("cliente_nombre"));
        v.setUsuarioId(rs.getInt("usuario_id"));
        v.setUsuarioNombre(rs.getString("usuario_nombre"));
        v.setFecha(rs.getString("fecha"));
        v.setSubtotalGravado(rs.getDouble("subtotal_gravado"));
        v.setSubtotalCero(rs.getDouble("subtotal_cero"));
        v.setDescuento(rs.getDouble("descuento"));
        v.setIvaPorcentaje(rs.getDouble("iva_porcentaje"));
        v.setImpuesto(rs.getDouble("impuesto"));
        v.setTotal(rs.getDouble("total"));
        v.setEstado(rs.getString("estado"));
        v.setMotivoAnulacion(rs.getString("motivo_anulacion"));
        return v;
    }
}
