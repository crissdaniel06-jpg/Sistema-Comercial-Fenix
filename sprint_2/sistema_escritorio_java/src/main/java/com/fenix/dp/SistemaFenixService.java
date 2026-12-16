package com.fenix.dp;

import com.fenix.md.CompraMD;
import com.fenix.md.FacturaMD;
import com.fenix.md.InventarioMD;
import com.fenix.md.ParametroMD;
import com.fenix.md.UsuarioMD;
import com.fenix.md.VentaMD;
import com.fenix.util.FacturaPdfGenerator;
import com.fenix.util.SeguridadUtil;
import com.fenix.util.ValidadorUtil;

import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Capa de Lógica de Negocio (DP - Dominio del Problema).
 * Centraliza validaciones, reglas de negocio y control de acceso RBAC (RNF-03)
 * aislando completamente la capa GUI de la capa de persistencia MD.
 */
public class SistemaFenixService {
    private final UsuarioMD usuarioMD = new UsuarioMD();
    private final ParametroMD parametroMD = new ParametroMD();
    private final InventarioMD inventarioMD = new InventarioMD();
    private final CompraMD compraMD = new CompraMD();
    private final VentaMD ventaMD = new VentaMD();
    private final FacturaMD facturaMD = new FacturaMD();

    private Usuario usuarioActual;

    // ======================== SEGURIDAD Y SESIÓN ========================

    public Usuario iniciarSesion(String nombreUsuario, String passwordPlano) throws SQLException {
        if (!ValidadorUtil.esNoVacio(nombreUsuario) || !ValidadorUtil.esNoVacio(passwordPlano)) {
            throw new IllegalArgumentException("Ingrese usuario y contraseña.");
        }
        Usuario u = usuarioMD.buscarPorNombreUsuario(nombreUsuario);
        if (u == null || !u.isActivo() || !SeguridadUtil.verificarPassword(passwordPlano, u.getPasswordHash())) {
            throw new IllegalArgumentException("Credenciales inválidas o usuario inactivo.");
        }
        this.usuarioActual = u;
        return u;
    }

    public void cerrarSesion() {
        this.usuarioActual = null;
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public boolean tienePermiso(RolUsuario... rolesPermitidos) {
        if (usuarioActual == null) return false;
        if (usuarioActual.getRol() == RolUsuario.ADMINISTRADOR) return true;
        Set<RolUsuario> permitidos = EnumSet.noneOf(RolUsuario.class);
        for (RolUsuario r : rolesPermitidos) permitidos.add(r);
        return permitidos.contains(usuarioActual.getRol());
    }

    private void exigirRol(RolUsuario... rolesPermitidos) {
        if (!tienePermiso(rolesPermitidos)) {
            throw new SecurityException("No cuenta con permisos para realizar esta operación.");
        }
    }

    public List<Usuario> listarUsuarios() throws SQLException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        return usuarioMD.listarTodos();
    }

    public void guardarUsuario(Usuario u, String passwordPlano) throws SQLException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        if (!ValidadorUtil.esNoVacio(u.getNombreUsuario()) || !ValidadorUtil.esNoVacio(u.getNombreCompleto())) {
            throw new IllegalArgumentException("Nombre de usuario y nombre completo son obligatorios.");
        }
        if (!ValidadorUtil.esCorreoValido(u.getCorreo())) {
            throw new IllegalArgumentException("El correo electrónico no tiene un formato válido.");
        }
        if (u.getId() == 0) {
            if (!ValidadorUtil.esNoVacio(passwordPlano) || passwordPlano.length() < 6) {
                throw new IllegalArgumentException("La contraseña inicial debe tener al menos 6 caracteres.");
            }
            u.setPasswordHash(SeguridadUtil.generarHash(passwordPlano));
            usuarioMD.crear(u);
        } else {
            boolean cambiarPass = ValidadorUtil.esNoVacio(passwordPlano);
            if (cambiarPass) {
                if (passwordPlano.length() < 6) {
                    throw new IllegalArgumentException("La nueva contraseña debe tener al menos 6 caracteres.");
                }
                u.setPasswordHash(SeguridadUtil.generarHash(passwordPlano));
            }
            usuarioMD.actualizar(u, cambiarPass);
        }
    }

    // ======================== PARÁMETROS ========================

    public double obtenerPorcentajeIva() throws SQLException {
        return parametroMD.obtenerPorcentajeIva();
    }

    public String obtenerEstablecimiento() throws SQLException {
        return parametroMD.obtenerValor("ESTABLECIMIENTO", "001");
    }

    public String obtenerPuntoEmision() throws SQLException {
        return parametroMD.obtenerValor("PUNTO_EMISION", "001");
    }

    public void actualizarParametrosTributarios(double ivaPct, String establecimiento, String puntoEmision) throws SQLException {
        exigirRol(RolUsuario.ADMINISTRADOR);
        if (ivaPct < 0 || ivaPct > 30) {
            throw new IllegalArgumentException("El porcentaje de IVA debe estar entre 0% y 30%.");
        }
        if (establecimiento == null || !establecimiento.matches("^\\d{3}$")
                || puntoEmision == null || !puntoEmision.matches("^\\d{3}$")) {
            throw new IllegalArgumentException("Establecimiento y Punto de Emisión deben tener 3 dígitos (ej. 001).");
        }
        parametroMD.actualizarValor("IVA_PORCENTAJE", String.valueOf(ivaPct));
        parametroMD.actualizarValor("ESTABLECIMIENTO", establecimiento);
        parametroMD.actualizarValor("PUNTO_EMISION", puntoEmision);
    }

    // ======================== INVENTARIO ========================

    public List<Categoria> listarCategorias(boolean soloActivas) throws SQLException {
        return inventarioMD.listarCategorias(soloActivas);
    }

    public void guardarCategoria(Categoria c) throws SQLException {
        exigirRol(RolUsuario.BODEGUERO);
        if (!ValidadorUtil.esNoVacio(c.getNombre())) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        inventarioMD.guardarCategoria(c);
    }

    public List<Producto> buscarProductos(String texto, Integer categoriaId, boolean soloActivos, boolean soloStockBajo) throws SQLException {
        return inventarioMD.buscarProductos(texto, categoriaId, soloActivos, soloStockBajo);
    }

    public void guardarProducto(Producto p) throws SQLException {
        exigirRol(RolUsuario.BODEGUERO);
        if (!ValidadorUtil.esNoVacio(p.getCodigoSKU()) || !ValidadorUtil.esNoVacio(p.getNombre())
                || !ValidadorUtil.esNoVacio(p.getMarca()) || !ValidadorUtil.esNoVacio(p.getModelo())) {
            throw new IllegalArgumentException("SKU, nombre, marca y modelo del producto electrónico son obligatorios.");
        }
        if (p.getPrecioCosto() < 0 || p.getPrecioVenta() <= 0) {
            throw new IllegalArgumentException("El precio de costo no puede ser negativo y el precio de venta debe ser mayor a cero.");
        }
        if (p.getStockActual() < 0 || p.getStockMinimo() < 0 || p.getMesesGarantia() < 0) {
            throw new IllegalArgumentException("Stock actual, stock mínimo y meses de garantía no pueden ser negativos.");
        }
        inventarioMD.guardarProducto(p, usuarioActual.getId());
    }

    public void registrarAjusteInventario(int productoId, boolean positivo, int cantidad, String motivo) throws SQLException {
        exigirRol(RolUsuario.BODEGUERO);
        inventarioMD.registrarAjusteManual(productoId, positivo, cantidad, motivo, usuarioActual.getId());
    }

    public List<MovimientoInventario> listarKardex(Integer productoId, int limite) throws SQLException {
        return inventarioMD.listarKardex(productoId, limite);
    }

    // ======================== COMPRAS ========================

    public List<Proveedor> listarProveedores(boolean soloActivos) throws SQLException {
        return compraMD.listarProveedores(soloActivos);
    }

    public void guardarProveedor(Proveedor p) throws SQLException {
        exigirRol(RolUsuario.COMPRADOR);
        if (!ValidadorUtil.esRucValido(p.getRuc())) {
            throw new IllegalArgumentException("El RUC del proveedor debe tener exactamente 13 dígitos numéricos.");
        }
        if (!ValidadorUtil.esNoVacio(p.getRazonSocial())) {
            throw new IllegalArgumentException("La razón social del proveedor es obligatoria.");
        }
        if (!ValidadorUtil.esCorreoValido(p.getCorreo())) {
            throw new IllegalArgumentException("El correo electrónico del proveedor no es válido.");
        }
        compraMD.guardarProveedor(p);
    }

    public Compra crearOrdenCompra(int proveedorId, List<DetalleCompra> detalles) throws SQLException {
        exigirRol(RolUsuario.COMPRADOR);
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto a la orden de compra.");
        }
        for (DetalleCompra d : detalles) {
            if (d.getCantidad() <= 0 || d.getCostoUnitario() <= 0) {
                throw new IllegalArgumentException("Cantidad y costo unitario deben ser mayores a cero.");
            }
        }
        return compraMD.crearOrdenCompra(proveedorId, usuarioActual.getId(), detalles);
    }

    public void recibirOrdenCompra(int compraId, boolean actualizarCostos) throws SQLException {
        exigirRol(RolUsuario.COMPRADOR, RolUsuario.BODEGUERO);
        compraMD.recibirOrdenCompra(compraId, actualizarCostos, usuarioActual.getId());
    }

    public void anularOrdenCompra(int compraId, String motivo) throws SQLException {
        exigirRol(RolUsuario.COMPRADOR);
        if (!ValidadorUtil.esNoVacio(motivo)) {
            throw new IllegalArgumentException("Debe indicar el motivo de anulación de la orden.");
        }
        compraMD.anularOrdenCompra(compraId, motivo);
    }

    public List<Compra> listarCompras(String estado, String texto) throws SQLException {
        return compraMD.listarCompras(estado, texto);
    }

    public Compra buscarCompraCompleta(int compraId) throws SQLException {
        return compraMD.buscarCompraPorId(compraId);
    }

    // ======================== VENTAS ========================

    public List<Cliente> listarClientes(boolean soloActivos) throws SQLException {
        return ventaMD.listarClientes(soloActivos);
    }

    public void guardarCliente(Cliente c) throws SQLException {
        exigirRol(RolUsuario.VENDEDOR, RolUsuario.FACTURADOR);
        if (!ValidadorUtil.esIdentificacionClienteValida(c.getTipoIdentificacion(), c.getIdentificacion())) {
            throw new IllegalArgumentException("Identificación inválida para tipo " + c.getTipoIdentificacion()
                    + " (Cédula: 10 dígitos, RUC: 13 dígitos, Consumidor Final: 9999999999999).");
        }
        if (!ValidadorUtil.esNoVacio(c.getNombreRazonSocial())) {
            throw new IllegalArgumentException("El nombre o razón social del cliente es obligatorio.");
        }
        if (!ValidadorUtil.esCorreoValido(c.getCorreo())) {
            throw new IllegalArgumentException("El correo electrónico del cliente no es válido.");
        }
        ventaMD.guardarCliente(c);
    }

    public Factura confirmarVentaYFacturar(int clienteId, List<DetalleVenta> detalles) throws SQLException {
        exigirRol(RolUsuario.VENDEDOR);
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException("Debe agregar al menos un producto electrónico a la venta.");
        }
        return ventaMD.confirmarVentaYFacturar(clienteId, usuarioActual.getId(), detalles);
    }

    public void anularVentaYDevolverStock(int ventaId, String motivo) throws SQLException {
        exigirRol(RolUsuario.VENDEDOR, RolUsuario.FACTURADOR);
        ventaMD.anularVentaYDevolverStock(ventaId, motivo, usuarioActual.getId());
    }

    public List<Venta> listarVentas(String estado, String texto) throws SQLException {
        return ventaMD.listarVentas(estado, texto);
    }

    public Venta buscarVentaCompleta(int ventaId) throws SQLException {
        return ventaMD.buscarVentaPorId(ventaId);
    }

    // ======================== FACTURACIÓN ========================

    public List<Factura> listarFacturas(String estado, String texto) throws SQLException {
        return facturaMD.listarFacturas(estado, texto);
    }

    public Factura buscarFacturaCompleta(int facturaId) throws SQLException {
        return facturaMD.buscarFacturaCompleta(facturaId);
    }

    public Factura registrarPagoFactura(int facturaId, String formaPago, double monto, String referencia) throws SQLException {
        exigirRol(RolUsuario.FACTURADOR, RolUsuario.VENDEDOR);
        return facturaMD.registrarPago(facturaId, formaPago, monto, referencia);
    }

    public void anularFactura(int facturaId, String motivo) throws SQLException {
        exigirRol(RolUsuario.FACTURADOR);
        facturaMD.anularFactura(facturaId, motivo);
    }

    public File exportarFacturaPdf(int facturaId, File archivoDestino) throws SQLException, IOException {
        exigirRol(RolUsuario.FACTURADOR, RolUsuario.VENDEDOR);
        Factura completa = facturaMD.buscarFacturaCompleta(facturaId);
        if (completa == null) {
            throw new IllegalArgumentException("Factura no encontrada.");
        }
        return FacturaPdfGenerator.generarFacturaPdf(completa, archivoDestino);
    }
}
