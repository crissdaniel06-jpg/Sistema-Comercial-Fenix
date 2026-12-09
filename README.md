# Sistema Comercial Fénix — Productos Electrónicos

Aplicación de escritorio en **Java Swing** con persistencia en **SQLite**, construida bajo arquitectura de 3 capas (**GUI – DP – MD**) para la carrera de Ingeniería en Sistemas de Información (PUCE).

## Arquitectura de Paquetes
- `com.fenix.gui`: Pantallas Swing (`LoginFrame`, `MainFrame`, `DashboardPanel`, `InventarioPanel`, `ComprasPanel`, `VentasPanel`, `FacturacionPanel`, `UsuariosConfigPanel`).
- `com.fenix.dp`: Entidades de dominio (12 clases del modelo conceptual) y servicio de lógica de negocio + RBAC (`SistemaFenixService`).
- `com.fenix.md`: Acceso a datos SQLite con transacciones ACID (`ConexionSQLite`, `ParametroMD`, `UsuarioMD`, `InventarioMD`, `CompraMD`, `VentaMD`, `FacturaMD`).
- `com.fenix.util`: Hash criptográfico `PBKDF2WithHmacSHA256` (`SeguridadUtil`), validaciones (`ValidadorUtil`), generador nativo de comprobantes PDF 1.4 (`FacturaPdfGenerator`) y estilos (`EstilosUI`).

## Ejecución Rápida
Haz doble clic en `ejecutar.bat` o ejecuta en consola:
```bash
java -jar SistemaComercialFenix.jar
```
*(Asegúrate de mantener la carpeta `lib/` junto al archivo `SistemaComercialFenix.jar`.)*

## Credenciales Iniciales (Demo por Roles)
| Usuario | Contraseña | Rol | Módulos Habilitados |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todos los módulos + Usuarios y Configuración de IVA |
| `vendedor` | `ventas123` | Vendedor | Dashboard, Inventario (consulta), Ventas, Facturación (cobro/PDF) |
| `bodega` | `bodega123` | Bodeguero | Dashboard, Inventario (CRUD + Kárdex/Ajustes), Compras (recepción) |
| `compras` | `compras123` | Comprador | Dashboard, Inventario (consulta), Compras (Proveedores + Órdenes) |
| `caja` | `caja123` | Facturador | Dashboard, Inventario (consulta), Ventas (historial), Facturación (completa) |
