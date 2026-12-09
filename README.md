# Sistema Comercial Fénix — Productos Electrónicos

Aplicación de escritorio en **Java Swing** con persistencia en **SQLite**, desarrollada bajo arquitectura en 3 capas (**GUI – DP – MD**) y marco ágil **Scrum** para la carrera de **Ingeniería en Sistemas de Información** de la **Pontificia Universidad Católica del Ecuador (PUCE)**.

- **Equipo:** Equipo Helldivers 6 (`Christopher Valarezo`, `Matias Ulloa`, `Isaac Andrango`, `Mathew Cañizares`, `Diego Cevallos`, `Joan Castro`)
- **Cliente / Docente:** Pablo Marcillo
- **Tablero de gestión:** [ClickUp](https://app.clickup.com/90171319632/v/b/2kza29ag-477)

---

## Evolución del Proyecto por Sprints

### Sprint 1 — Bases del Sistema, Catálogo de Productos e Ingreso de Mercadería
- **Fechas:** `29/11/2026` al `04/12/2026` (1 semana)
- **Sprint Goal:** Establecer las bases del Sistema Comercial Fénix mediante la definición de requerimientos, estructura del sistema, módulos principales y diseño inicial, e implementar el catálogo de productos electrónicos y el ingreso de mercadería al inventario mediante la recepción de órdenes de compra.
- **Roles del Sprint 1:**
  - **Product Owner:** Christopher Valarezo
  - **Scrum Master:** Matias Ulloa
  - **Developers:** Isaac Andrango, Mathew Cañizares, Diego Cevallos y Joan Castro
- **Historias de Usuario y avance (10 Story Points | 42 h estimadas / 41 h reales):**
  - **HU-01 (`RF-INV-02` — 5 pts | Completado):** Gestión CRUD de productos electrónicos con código SKU único, marca, modelo, categoría, meses de garantía, precio de costo, precio de venta, gravamen IVA, stock mínimo e inactivación lógica (sin borrado físico).
  - **HU-02 (`RF-COM-03` — 5 pts | Completado):** Confirmación atómica de recepción de órdenes de compra en estado *Emitida* (una sola vez), registro de fecha de recepción, generación de movimientos de entrada en el Kárdex y aumento automático de stock con reversión (*rollback*) ante fallos (`RNF-04`).
- **Entregables del Sprint 1 en este repositorio:**
  - [Sistema_Comercial_Fenix_Sprint1.docx](Sistema_Comercial_Fenix_Sprint1.docx) — Antecedentes, Motivación, Alcance, Limitaciones, RF, RNF y Modelo Conceptual.
  - [modelo_conceptual_fenix.png](modelo_conceptual_fenix.png) y [modelo_conceptual_fenix.puml](modelo_conceptual_fenix.puml) — Diagrama Conceptual (12 entidades de dominio).

---

### Sprint 2 — Registro de Ventas y Confirmación Atómica con Descuento de Stock
- **Fechas:** `05/12/2026` al `10/12/2026` (1 semana)
- **Sprint Goal:** Implementar el registro de ventas de productos electrónicos (con clientes activos, descuentos controlados y número de serie por unidad) y su confirmación atómica descontando automáticamente el stock y registrando salidas en el kárdex.
- **Rotación de Roles del Sprint 2:**
  - **Product Owner:** Isaac Andrango
  - **Scrum Master:** Mathew Cañizares
  - **Developers:** Christopher Valarezo, Matias Ulloa, Diego Cevallos y Joan Castro
- **Historias de Usuario y avance (13 Story Points | 44 h estimadas / 45 h reales):**
  - **HU-03 (`RF-VEN-02` — 8 pts | Completado):** Registro de ventas asignando automáticamente el vendedor autenticado, permitiendo únicamente clientes y productos activos, controlando descuentos máximos y validando que los números de serie opcionales no se repitan en ventas confirmadas.
  - **HU-04 (`RF-VEN-05` — 5 pts | Completado):** Confirmación de venta en transacción atómica (`RNF-04`): revalidación de stock disponible en tiempo real, cambio a estado *Confirmada* (bloqueando ediciones posteriores), generación de movimientos de salida en el Kárdex, rebaja automática de existencias y habilitación de la emisión de factura.
- **Gestión Scrum y bloqueos resueltos:** Se realizaron el Sprint Planning (`05/12`), 4 Daily Scrums (`06/12` – `09/12`) y el Sprint Review (`10/12`), resolviendo la validación de unicidad de números de serie para múltiples unidades y el manejo de concurrencia/transacciones (`busy_timeout` y `rollback`) en SQLite.
- **Entregables del Sprint 2 en este repositorio:**
  - [01_P01_Roles_Sprint2.docx](scrum_sprint2/completados/01_P01_Roles_Sprint2.docx) — Rotación de roles y matriz actualizada.
  - [03_P03_Product_Backlog_Sprint2.docx](scrum_sprint2/completados/03_P03_Product_Backlog_Sprint2.docx) — Product Backlog con estado actualizado de HU-01 a HU-05.
  - [04_P04_Sprint_Backlog_Sprint2.docx](scrum_sprint2/completados/04_P04_Sprint_Backlog_Sprint2.docx) — Desglose de tareas, responsables rotados y horas reales.
  - [05_P05_Sprint_Planning_Sprint2.docx](scrum_sprint2/completados/05_P05_Sprint_Planning_Sprint2.docx) — Acta de planificación, riesgos, acuerdos y visto bueno del PO.
  - [06_P06_Daily_Scrums_Sprint2.docx](scrum_sprint2/completados/06_P06_Daily_Scrums_Sprint2.docx) — Registro diario de reuniones, tablero y bloqueos del Sprint 2.

*(El **Sprint 3** está planificado del `11/12/2026` al `16/12/2026` con enfoque en **HU-05 / `RF-FAC-01`** — emisión secuencial de facturas y pruebas integrales del flujo compra–venta–factura, cuya implementación base ya se encuentra incluida en el código y en `SistemaComercialFenix.jar`.)*

---

## Modelo Conceptual

![Modelo Conceptual - Sistema Comercial Fénix](modelo_conceptual_fenix.png)

---

## Arquitectura del Sistema (3 Capas: GUI – DP – MD)

- `com.fenix.gui` **(Presentación / Swing):** `LoginFrame`, `MainFrame`, `DashboardPanel`, `InventarioPanel`, `ComprasPanel`, `VentasPanel`, `FacturacionPanel`, `UsuariosConfigPanel`.
- `com.fenix.dp` **(Dominio y Lógica de Negocio):** Las 12 entidades de dominio (`Usuario`, `Categoria`, `Producto`, `MovimientoInventario`, `Proveedor`, `Compra`, `DetalleCompra`, `Cliente`, `Venta`, `DetalleVenta`, `Factura`, `Pago`) y la fachada de negocio + RBAC `SistemaFenixService`.
- `com.fenix.md` **(Manejo de Datos / SQLite):** `ConexionSQLite` (esquema + datos semilla), `ParametroMD`, `UsuarioMD`, `InventarioMD`, `CompraMD`, `VentaMD`, `FacturaMD`.
- `com.fenix.util` **(Utilidades):** `SeguridadUtil` (`PBKDF2WithHmacSHA256`), `ValidadorUtil` (Cédula, RUC, correo), `FacturaPdfGenerator` (PDF 1.4 nativo con marca, modelo, número de serie y garantía) y `EstilosUI`.

---

## Ejecución Rápida

Requisitos: **Java 17 o superior** (JDK/JRE).

1. Clona o descarga el repositorio conservando la carpeta `lib/` junto al archivo `SistemaComercialFenix.jar`.
2. Haz doble clic en `ejecutar.bat` o ejecuta en consola:
   ```bash
   java -jar SistemaComercialFenix.jar
   ```

### Credenciales Iniciales (Demo por Roles)

| Usuario | Contraseña | Rol | Módulos Habilitados |
|---|---|---|---|
| `admin` | `admin123` | Administrador | Todos los módulos + Usuarios y Configuración de IVA |
| `vendedor` | `ventas123` | Vendedor | Dashboard, Inventario (consulta), Ventas, Facturación (cobro/PDF) |
| `bodega` | `bodega123` | Bodeguero | Dashboard, Inventario (CRUD + Kárdex/Ajustes), Compras (recepción) |
| `compras` | `compras123` | Comprador | Dashboard, Inventario (consulta), Compras (Proveedores + Órdenes) |
| `caja` | `caja123` | Facturador | Dashboard, Inventario (consulta), Ventas (historial), Facturación (completa) |
