# Sistema Comercial Fénix — Productos Electrónicos

Aplicación comercial modular para la gestión de **Inventario, Compras, Ventas y Facturación** de productos electrónicos, desarrollada en **Java Swing (Apache NetBeans)** bajo arquitectura en 3 capas (**GUI – DP – MD**) y marco ágil **Scrum** para la carrera de **Ingeniería en Sistemas de Información** de la **Pontificia Universidad Católica del Ecuador (PUCE)**.

- **Equipo:** Equipo Helldivers 6 (`Christopher Valarezo`, `Matias Ulloa`, `Isaac Andrango`, `Mathew Cañizares`, `Diego Cevallos`, `Joan Castro`)
- **Cliente / Docente:** Pablo Marcillo
- **Tablero de gestión:** [ClickUp](https://app.clickup.com/90171319632/v/b/2kza29ag-477)

---

## Estructura Organizada por Sprints

```text
Sistema-Comercial-Fenix/
├── sprint_1/                         # Análisis, RF/RNF y Modelo Conceptual
├── sprint_2/                         # Documentación Scrum Sprint 2 + App NetBeans Java (SQLite local)
└── sprint_3/                         # Base en Supabase (PostgreSQL + Storage + RLS) + App NetBeans Java colorida (Admin / Cliente)
```

---

## Evolución del Proyecto por Sprints

### 📁 `sprint_1/` — Bases del Sistema, Requisitos y Modelo Conceptual (`29/11/2026` – `04/12/2026`)
- **Sprint Goal:** Definir requerimientos funcionales y no funcionales (RF/RNF), estructura modular y modelo conceptual del sistema, e iniciar el catálogo de productos electrónicos y recepción de compras (`HU-01` y `HU-02`, 10 pts / 41 h reales).
- **Roles:** PO: *Christopher Valarezo* · SM: *Matias Ulloa* · Developers: *Isaac Andrango, Mathew Cañizares, Diego Cevallos, Joan Castro*.
- **Archivos:**
  - [Sistema_Comercial_Fenix_Sprint1.docx](sprint_1/Sistema_Comercial_Fenix_Sprint1.docx)
  - [modelo_conceptual_fenix.png](sprint_1/modelo_conceptual_fenix.png) y [modelo_conceptual_fenix.puml](sprint_1/modelo_conceptual_fenix.puml)

---

### 📁 `sprint_2/` — Ventas, Confirmación Atómica y App Java SQLite (`05/12/2026` – `10/12/2026`)
- **Sprint Goal:** Implementar registro de ventas con clientes activos, descuentos y números de serie, y confirmación atómica con descuento automático de stock y kárdex (`HU-03` y `HU-04`, 13 pts / 45 h reales).
- **Rotación de Roles:** PO: *Isaac Andrango* · SM: *Mathew Cañizares* · Developers: *Christopher Valarezo, Matias Ulloa, Diego Cevallos, Joan Castro*.
- **Entregables en `sprint_2/documentacion_scrum/`:**
  - [01_P01_Roles_Sprint2.docx](sprint_2/documentacion_scrum/01_P01_Roles_Sprint2.docx)
  - [03_P03_Product_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/03_P03_Product_Backlog_Sprint2.docx)
  - [04_P04_Sprint_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/04_P04_Sprint_Backlog_Sprint2.docx)
  - [05_P05_Sprint_Planning_Sprint2.docx](sprint_2/documentacion_scrum/05_P05_Sprint_Planning_Sprint2.docx)
  - [06_P06_Daily_Scrums_Sprint2.docx](sprint_2/documentacion_scrum/06_P06_Daily_Scrums_Sprint2.docx)
- **Sistema de escritorio en `sprint_2/sistema_escritorio_java/`:**
  - Versión inicial en Java Swing + SQLite (`SistemaComercialFenix.jar`, `ejecutar.bat`, `pom.xml`, `lib/`, `src/`).

---

### 📁 `sprint_3/` — Base en Supabase (PostgreSQL + Storage + RLS) y Diseño Didáctico en NetBeans Java (`11/12/2026` – `16/12/2026`)
- **Rotación de Roles:** PO: *Diego Cevallos* · SM: *Joan Castro* · Developers: *Christopher Valarezo, Matias Ulloa, Isaac Andrango, Mathew Cañizares*.
- **Documentación Scrum completa (`sprint_3/documentacion_scrum/`):**
  - [01_P01_Roles_Sprint3.docx](sprint_3/documentacion_scrum/01_P01_Roles_Sprint3.docx)
  - [03_P03_Product_Backlog_Sprint3.docx](sprint_3/documentacion_scrum/03_P03_Product_Backlog_Sprint3.docx)
  - [04_P04_Sprint_Backlog_Sprint3.docx](sprint_3/documentacion_scrum/04_P04_Sprint_Backlog_Sprint3.docx)
  - [05_P05_Sprint_Planning_Sprint3.docx](sprint_3/documentacion_scrum/05_P05_Sprint_Planning_Sprint3.docx)
  - [06_P06_Daily_Scrums_Sprint3.docx](sprint_3/documentacion_scrum/06_P06_Daily_Scrums_Sprint3.docx)
- **Base de datos en la nube (`sprint_3/supabase/`):** Migración completa a **Supabase PostgreSQL** (`sistema-comercial-fenix`), bucket **Supabase Storage** (`productos-imagenes`), políticas **Row Level Security (RLS)** y funciones transaccionales **ACID** (`confirmar_venta_y_facturar`, `registrar_pago_factura`, `recibir_orden_compra`, `anular_venta_y_devolver_stock`, `registrar_ajuste_inventario`).
- **Aplicación Java Swing lista para Apache NetBeans (`sprint_3/sistema_netbeans_java/`):**
  - Proyecto Maven puro en Java 17 (**0 dependencias externas**, listo para `File → Open Project` en NetBeans).
  - **Pantalla Previa de Bienvenida (`PortalInicioFrame`):** Diseño colorido y didáctico paso a paso para elegir **Portal Administrador** o **Portal Cliente** (incluye creación de nuevas cuentas cliente `@gmail.com`).
  - **Ventana Administrador (`AdminFrame`):** Dashboard con tarjetas KPI degradadas, CRUD de productos electrónicos + **subida de imágenes desde PC a Supabase Storage (exclusivo Admin)**, Categorías, Kárdex/Ajustes, Compras/Proveedores, Ventas/Clientes, Facturación + PDF nativo y Configuración de IVA.
  - **Ventana Cliente (`ClienteFrame`):** Tienda visual de productos electrónicos en tarjetas con fotos reales, filtros por categoría, carrito con validación de stock y cálculo automático de IVA, emisión automática de factura secuencial, registro de pagos, descarga de PDF y gestión de perfil propio.

#### Cómo ejecutar la versión Sprint 3 (NetBeans / JAR)
1. **En Apache NetBeans:** `File → Open Project` → selecciona la carpeta `sprint_3/sistema_netbeans_java` → pulsa **Run (F6)**.
2. **Directo en Windows:** haz doble clic en [`sprint_3/sistema_netbeans_java/ejecutar_sprint3.bat`](sprint_3/sistema_netbeans_java/ejecutar_sprint3.bat) o ejecuta:
   ```bash
   java -jar sprint_3/sistema_netbeans_java/SistemaComercialFenix_Sprint3.jar
   ```

#### Cuentas de Acceso (Supabase Auth)
| Rol | Correo | Contraseña | Ventana |
|---|---|---|---|
| **Administrador** | `admin@fenix.com` | `admin123` | `AdminFrame` (CRUD completo + subir imágenes) |
| **Cliente** | `diego@gmail.com` | `cliente123` | `ClienteFrame` (Tienda, carrito, pagos y facturas PDF) |

---

## Modelo Conceptual

![Modelo Conceptual - Sistema Comercial Fénix](sprint_1/modelo_conceptual_fenix.png)
