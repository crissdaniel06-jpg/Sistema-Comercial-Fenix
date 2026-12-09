package com.fenix.md;

import com.fenix.util.SeguridadUtil;
import com.fenix.util.ValidadorUtil;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Gestor de conexión, esquema relacional y carga inicial de datos en SQLite.
 */
public final class ConexionSQLite {
    private static String dbPath = "fenix_comercial.db";

    private ConexionSQLite() {}

    public static void setDbPath(String ruta) {
        dbPath = ruta;
    }

    public static String getDbPath() {
        return dbPath;
    }

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontró el driver sqlite-jdbc en el classpath.", e);
        }
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + dbPath);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
            st.execute("PRAGMA busy_timeout = 5000;");
        }
        return conn;
    }

    public static void inicializarBaseDatos() throws SQLException {
        try (Connection conn = obtenerConexion(); Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS parametros (
                    clave TEXT PRIMARY KEY,
                    valor TEXT NOT NULL
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre_usuario TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    nombre_completo TEXT NOT NULL,
                    correo TEXT,
                    rol TEXT NOT NULL,
                    activo INTEGER NOT NULL DEFAULT 1
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS categorias (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre TEXT NOT NULL UNIQUE,
                    descripcion TEXT,
                    activo INTEGER NOT NULL DEFAULT 1
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS productos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    codigo_sku TEXT NOT NULL UNIQUE,
                    nombre TEXT NOT NULL,
                    marca TEXT NOT NULL,
                    modelo TEXT NOT NULL,
                    descripcion TEXT,
                    categoria_id INTEGER NOT NULL,
                    unidad_medida TEXT NOT NULL DEFAULT 'Unidad',
                    meses_garantia INTEGER NOT NULL DEFAULT 12,
                    precio_costo REAL NOT NULL,
                    precio_venta REAL NOT NULL,
                    stock_actual INTEGER NOT NULL DEFAULT 0,
                    stock_minimo INTEGER NOT NULL DEFAULT 3,
                    grava_iva INTEGER NOT NULL DEFAULT 1,
                    activo INTEGER NOT NULL DEFAULT 1,
                    FOREIGN KEY (categoria_id) REFERENCES categorias(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS movimientos_inventario (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    fecha TEXT NOT NULL,
                    producto_id INTEGER NOT NULL,
                    tipo_movimiento TEXT NOT NULL,
                    cantidad INTEGER NOT NULL,
                    stock_anterior INTEGER NOT NULL,
                    stock_posterior INTEGER NOT NULL,
                    documento_origen TEXT,
                    motivo TEXT NOT NULL,
                    usuario_id INTEGER NOT NULL,
                    FOREIGN KEY (producto_id) REFERENCES productos(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS proveedores (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    ruc TEXT NOT NULL UNIQUE,
                    razon_social TEXT NOT NULL,
                    direccion TEXT,
                    telefono TEXT,
                    correo TEXT,
                    activo INTEGER NOT NULL DEFAULT 1
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS compras (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_orden TEXT NOT NULL UNIQUE,
                    proveedor_id INTEGER NOT NULL,
                    usuario_id INTEGER NOT NULL,
                    fecha_emision TEXT NOT NULL,
                    fecha_recepcion TEXT,
                    subtotal REAL NOT NULL,
                    impuesto REAL NOT NULL,
                    total REAL NOT NULL,
                    estado TEXT NOT NULL,
                    motivo_anulacion TEXT,
                    FOREIGN KEY (proveedor_id) REFERENCES proveedores(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS detalle_compra (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    compra_id INTEGER NOT NULL,
                    producto_id INTEGER NOT NULL,
                    cantidad INTEGER NOT NULL,
                    costo_unitario REAL NOT NULL,
                    subtotal REAL NOT NULL,
                    FOREIGN KEY (compra_id) REFERENCES compras(id),
                    FOREIGN KEY (producto_id) REFERENCES productos(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS clientes (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    tipo_identificacion TEXT NOT NULL,
                    identificacion TEXT NOT NULL UNIQUE,
                    nombre_razon_social TEXT NOT NULL,
                    direccion TEXT,
                    telefono TEXT,
                    correo TEXT,
                    activo INTEGER NOT NULL DEFAULT 1
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS ventas (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_venta TEXT NOT NULL UNIQUE,
                    cliente_id INTEGER NOT NULL,
                    usuario_id INTEGER NOT NULL,
                    fecha TEXT NOT NULL,
                    subtotal_gravado REAL NOT NULL,
                    subtotal_cero REAL NOT NULL,
                    descuento REAL NOT NULL DEFAULT 0,
                    iva_porcentaje REAL NOT NULL,
                    impuesto REAL NOT NULL,
                    total REAL NOT NULL,
                    estado TEXT NOT NULL,
                    motivo_anulacion TEXT,
                    FOREIGN KEY (cliente_id) REFERENCES clientes(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS detalle_venta (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    venta_id INTEGER NOT NULL,
                    producto_id INTEGER NOT NULL,
                    cantidad INTEGER NOT NULL,
                    numero_serie TEXT,
                    precio_unitario REAL NOT NULL,
                    descuento_linea REAL NOT NULL DEFAULT 0,
                    subtotal REAL NOT NULL,
                    FOREIGN KEY (venta_id) REFERENCES ventas(id),
                    FOREIGN KEY (producto_id) REFERENCES productos(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS facturas (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    numero_secuencial TEXT NOT NULL UNIQUE,
                    venta_id INTEGER NOT NULL UNIQUE,
                    cliente_id INTEGER NOT NULL,
                    usuario_id INTEGER NOT NULL,
                    fecha_emision TEXT NOT NULL,
                    subtotal_gravado REAL NOT NULL,
                    subtotal_cero REAL NOT NULL,
                    descuento_total REAL NOT NULL DEFAULT 0,
                    iva_porcentaje REAL NOT NULL,
                    iva REAL NOT NULL,
                    total REAL NOT NULL,
                    estado TEXT NOT NULL,
                    motivo_anulacion TEXT,
                    FOREIGN KEY (venta_id) REFERENCES ventas(id),
                    FOREIGN KEY (cliente_id) REFERENCES clientes(id),
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS pagos (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    factura_id INTEGER NOT NULL,
                    fecha_pago TEXT NOT NULL,
                    forma_pago TEXT NOT NULL,
                    monto REAL NOT NULL,
                    referencia TEXT,
                    FOREIGN KEY (factura_id) REFERENCES facturas(id)
                );
            """);

            cargarDatosIniciales(conn);
        }
    }

    private static void cargarDatosIniciales(Connection conn) throws SQLException {
        // Parámetros por defecto
        insertarParametroSiNoExiste(conn, "IVA_PORCENTAJE", "15.0");
        insertarParametroSiNoExiste(conn, "ESTABLECIMIENTO", "001");
        insertarParametroSiNoExiste(conn, "PUNTO_EMISION", "001");
        insertarParametroSiNoExiste(conn, "SECUENCIAL_COMPRA", "1");
        insertarParametroSiNoExiste(conn, "SECUENCIAL_VENTA", "1");
        insertarParametroSiNoExiste(conn, "SECUENCIAL_FACTURA", "1");

        // Usuarios iniciales (si la tabla está vacía)
        if (contar(conn, "usuarios") == 0) {
            insertarUsuarioSeed(conn, "admin", "admin123", "Administrador Fénix", "admin@fenix-tech.ec", "ADMINISTRADOR");
            insertarUsuarioSeed(conn, "vendedor", "ventas123", "Carlos Méndez", "ventas@fenix-tech.ec", "VENDEDOR");
            insertarUsuarioSeed(conn, "bodega", "bodega123", "Ana Paredes", "bodega@fenix-tech.ec", "BODEGUERO");
            insertarUsuarioSeed(conn, "compras", "compras123", "Luis Torres", "compras@fenix-tech.ec", "COMPRADOR");
            insertarUsuarioSeed(conn, "caja", "caja123", "Sofía Andrade", "facturacion@fenix-tech.ec", "FACTURADOR");
        }

        // Categorías de productos electrónicos
        if (contar(conn, "categorias") == 0) {
            String[][] cats = {
                {"Computación y Laptops", "Equipos portátiles, desktops y estaciones de trabajo"},
                {"Telefonía Móvil", "Smartphones y dispositivos móviles"},
                {"Audio y Video", "Televisores, audífonos, parlantes y barras de sonido"},
                {"Periféricos y Monitores", "Monitores, teclados, ratones y webcams"},
                {"Componentes y Accesorios", "Memorias, SSD, cargadores, hubs y cables"}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO categorias(nombre, descripcion, activo) VALUES (?, ?, 1)")) {
                for (String[] c : cats) {
                    ps.setString(1, c[0]);
                    ps.setString(2, c[1]);
                    ps.executeUpdate();
                }
            }
        }

        // Productos electrónicos de muestra
        if (contar(conn, "productos") == 0) {
            Object[][] prods = {
                {"LAP-LEN-001", "Laptop ThinkPad E14", "Lenovo", "E14 Gen 5", "Intel Core i5, 16GB RAM, 512GB SSD", 1, "Unidad", 12, 680.00, 899.00, 8, 3, 1},
                {"LAP-MAC-002", "MacBook Air 13 M3", "Apple", "MRXN3LL/A", "Chip M3, 8GB RAM, 256GB SSD", 1, "Unidad", 12, 950.00, 1249.00, 4, 2, 1},
                {"CEL-SAM-003", "Smartphone Galaxy S24", "Samsung", "SM-S921B", "256GB, 8GB RAM, 5G", 2, "Unidad", 12, 620.00, 829.00, 10, 4, 1},
                {"CEL-XIA-004", "Redmi Note 13 Pro", "Xiaomi", "2312DRA50G", "256GB, 8GB RAM, Cámara 200MP", 2, "Unidad", 12, 230.00, 319.00, 15, 5, 1},
                {"AUD-SON-005", "Audífonos WH-1000XM5", "Sony", "WH-1000XM5", "Cancelación activa de ruido Bluetooth", 3, "Unidad", 12, 260.00, 359.00, 6, 3, 1},
                {"TV-LG-006", "Smart TV 55\" 4K UHD", "LG", "55UT8050", "webOS, HDR10, ThinQ AI", 3, "Unidad", 24, 410.00, 569.00, 2, 3, 1},
                {"PER-LOG-007", "Mouse MX Master 3S", "Logitech", "910-006556", "Inalámbrico ergonómico 8000 DPI", 4, "Unidad", 12, 72.00, 109.00, 12, 4, 1},
                {"MON-DEL-008", "Monitor 27\" IPS QHD", "Dell", "P2723D", "2560x1440, USB-C, Pivotante", 4, "Unidad", 36, 245.00, 339.00, 3, 3, 1},
                {"ACC-KIN-009", "SSD NVMe 1TB PCIe 4.0", "Kingston", "NV2-1TB", "Lectura hasta 3500 MB/s", 5, "Unidad", 24, 48.00, 74.00, 20, 6, 1},
                {"ACC-ANK-010", "Cargador GaN 65W USB-C", "Anker", "A2667", "3 puertos carga rápida", 5, "Unidad", 12, 28.00, 45.00, 2, 5, 1}
            };
            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO productos(codigo_sku, nombre, marca, modelo, descripcion, categoria_id,
                    unidad_medida, meses_garantia, precio_costo, precio_venta, stock_actual, stock_minimo, grava_iva, activo)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 1)
            """)) {
                for (Object[] p : prods) {
                    ps.setString(1, (String) p[0]);
                    ps.setString(2, (String) p[1]);
                    ps.setString(3, (String) p[2]);
                    ps.setString(4, (String) p[3]);
                    ps.setString(5, (String) p[4]);
                    ps.setInt(6, (Integer) p[5]);
                    ps.setString(7, (String) p[6]);
                    ps.setInt(8, (Integer) p[7]);
                    ps.setDouble(9, (Double) p[8]);
                    ps.setDouble(10, (Double) p[9]);
                    ps.setInt(11, (Integer) p[10]);
                    ps.setInt(12, (Integer) p[11]);
                    ps.setInt(13, (Integer) p[12]);
                    ps.executeUpdate();
                }
            }
            // Registrar saldo inicial en Kárdex
            try (PreparedStatement ps = conn.prepareStatement("""
                INSERT INTO movimientos_inventario(fecha, producto_id, tipo_movimiento, cantidad,
                    stock_anterior, stock_posterior, documento_origen, motivo, usuario_id)
                SELECT ?, id, 'AJUSTE_POSITIVO', stock_actual, 0, stock_actual, 'INV-INICIAL',
                    'Carga inicial de inventario', 1 FROM productos
            """)) {
                ps.setString(1, ValidadorUtil.fechaHoraActual());
                ps.executeUpdate();
            }
        }

        // Proveedores de tecnología de muestra
        if (contar(conn, "proveedores") == 0) {
            String[][] provs = {
                {"1791234567001", "TecnoImport Ecuador S.A.", "Av. Amazonas N34-120, Quito", "022456789", "pedidos@tecnoimport.ec"},
                {"0992345678001", "Intcomex Distribuidora Cía. Ltda.", "Parque Industrial Norte, Guayaquil", "042678901", "ventas@intcomex-demo.ec"},
                {"1793456789001", "CompuMayoristas Andinos S.A.", "Av. 10 de Agosto y Colón, Quito", "022554433", "contacto@compumayor.ec"}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO proveedores(ruc, razon_social, direccion, telefono, correo, activo) VALUES (?, ?, ?, ?, ?, 1)")) {
                for (String[] p : provs) {
                    ps.setString(1, p[0]);
                    ps.setString(2, p[1]);
                    ps.setString(3, p[2]);
                    ps.setString(4, p[3]);
                    ps.setString(5, p[4]);
                    ps.executeUpdate();
                }
            }
        }

        // Clientes de muestra
        if (contar(conn, "clientes") == 0) {
            String[][] clis = {
                {"CONSUMIDOR_FINAL", "9999999999999", "CONSUMIDOR FINAL", "Quito", "0000000000", "consumidor@local.ec"},
                {"CEDULA", "1723456789", "María Fernanda Ruiz", "Av. 6 de Diciembre y Orellana, Quito", "0998765432", "mruiz@correo.ec"},
                {"RUC", "1792887766001", "Soluciones Digitales Quito S.A.", "Av. República del Salvador N35-40", "022334455", "compras@soldigital.ec"}
            };
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO clientes(tipo_identificacion, identificacion, nombre_razon_social, direccion, telefono, correo, activo) VALUES (?, ?, ?, ?, ?, ?, 1)")) {
                for (String[] c : clis) {
                    ps.setString(1, c[0]);
                    ps.setString(2, c[1]);
                    ps.setString(3, c[2]);
                    ps.setString(4, c[3]);
                    ps.setString(5, c[4]);
                    ps.setString(6, c[5]);
                    ps.executeUpdate();
                }
            }
        }
    }

    private static void insertarParametroSiNoExiste(Connection conn, String clave, String valor) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT OR IGNORE INTO parametros(clave, valor) VALUES (?, ?)")) {
            ps.setString(1, clave);
            ps.setString(2, valor);
            ps.executeUpdate();
        }
    }

    private static void insertarUsuarioSeed(Connection conn, String user, String pass,
                                            String nombre, String correo, String rol) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO usuarios(nombre_usuario, password_hash, nombre_completo, correo, rol, activo) VALUES (?, ?, ?, ?, ?, 1)")) {
            ps.setString(1, user);
            ps.setString(2, SeguridadUtil.generarHash(pass));
            ps.setString(3, nombre);
            ps.setString(4, correo);
            ps.setString(5, rol);
            ps.executeUpdate();
        }
    }

    private static int contar(Connection conn, String tabla) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tabla)) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
