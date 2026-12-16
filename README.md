# Sistema Comercial Fénix — Productos Electrónicos

Plataforma comercial modular para la gestión de **Inventario, Compras, Ventas y Facturación** de productos electrónicos, desarrollada bajo marco ágil **Scrum** para la carrera de **Ingeniería en Sistemas de Información** de la **Pontificia Universidad Católica del Ecuador (PUCE)**.

- **Equipo:** Equipo Helldivers 6 (`Christopher Valarezo`, `Matias Ulloa`, `Isaac Andrango`, `Mathew Cañizares`, `Diego Cevallos`, `Joan Castro`)
- **Cliente / Docente:** Pablo Marcillo
- **Tablero de gestión:** [ClickUp](https://app.clickup.com/90171319632/v/b/2kza29ag-477)

---

## Estructura Organizada por Sprints

```text
Sistema-Comercial-Fenix/
├── sprint_1/                         # Análisis, RF/RNF y Modelo Conceptual
├── sprint_2/                         # Documentación Scrum Sprint 2 + App Escritorio Java (SQLite)
└── sprint_3/                         # Base en Supabase (PostgreSQL + Storage + RLS) + Portal Web Admin/Cliente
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

### 📁 `sprint_2/` — Ventas, Confirmación Atómica y App Escritorio Java (`05/12/2026` – `10/12/2026`)
- **Sprint Goal:** Implementar registro de ventas con clientes activos, descuentos y números de serie, y confirmación atómica con descuento automático de stock y kárdex (`HU-03` y `HU-04`, 13 pts / 45 h reales).
- **Rotación de Roles:** PO: *Isaac Andrango* · SM: *Mathew Cañizares* · Developers: *Christopher Valarezo, Matias Ulloa, Diego Cevallos, Joan Castro*.
- **Entregables en `sprint_2/documentacion_scrum/`:**
  - [01_P01_Roles_Sprint2.docx](sprint_2/documentacion_scrum/01_P01_Roles_Sprint2.docx)
  - [03_P03_Product_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/03_P03_Product_Backlog_Sprint2.docx)
  - [04_P04_Sprint_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/04_P04_Sprint_Backlog_Sprint2.docx)
  - [05_P05_Sprint_Planning_Sprint2.docx](sprint_2/documentacion_scrum/05_P05_Sprint_Planning_Sprint2.docx)
  - [06_P06_Daily_Scrums_Sprint2.docx](sprint_2/documentacion_scrum/06_P06_Daily_Scrums_Sprint2.docx)
- **Sistema de escritorio en `sprint_2/sistema_escritorio_java/`:**
  - Aplicación Java Swing (3 capas GUI–DP–MD) con SQLite: `SistemaComercialFenix.jar`, `ejecutar.bat`, `pom.xml`, `lib/` y `src/`.

---

### 📁 `sprint_3/` — Base en la Nube (Supabase), Portal Web Colorido (Admin / Cliente) y Gestión de Imágenes (`11/12/2026` – `16/12/2026`)
- **Enfoque:** Migración de la base de datos a **Supabase PostgreSQL** (`sistema-comercial-fenix`), creación de **Supabase Storage** (`productos-imagenes`) para fotos de productos exclusivas de Administrador, políticas **Row Level Security (RLS)**, funciones transaccionales **ACID** (`confirmar_venta_y_facturar`, `registrar_pago_factura`, `recibir_orden_compra`, `anular_venta_y_devolver_stock`, `registrar_ajuste_inventario`) y un **Portal Web moderno** dividido en:
  1. **Página de Inicio / Acceso (`sprint_3/web/index.html`):** Vista previa del catálogo en vivo, acceso diferenciado por rol y registro de nuevos clientes.
  2. **Portal Administrador (`sprint_3/web/admin.html`):** CRUD completo de Productos Electrónicos + **subida de imágenes (solo Admin)**, Categorías, Kárdex/Ajustes, Compras/Proveedores, Ventas/Clientes, Facturación/PDF y Configuración de IVA.
  3. **Portal Cliente (`sprint_3/web/cliente.html`):** Tienda electrónica visual con filtros y stock en tiempo real, carrito con cálculo automático de IVA, confirmación atómica de compra con emisión de factura secuencial (`001-001-000000001`), pagos y descarga/impresión de comprobante PDF.

#### Cómo ejecutar el Portal Web (Sprint 3)
Haz doble clic en [`sprint_3/iniciar_sprint3.bat`](sprint_3/iniciar_sprint3.bat) o ejecuta:
```bash
cd sprint_3/web
python -m http.server 5500
```
Luego abre `http://localhost:5500`.

#### Cuentas de Acceso (Supabase Auth)
| Rol | Correo | Contraseña | Portal |
|---|---|---|---|
| **Administrador** | `admin@fenix.com` | `admin123` | `admin.html` (CRUD completo + subir imágenes) |
| **Cliente** | `diego@gmail.com` | `cliente123` | `cliente.html` (Tienda, carrito, pagos y facturas PDF) |

*(También puedes registrar cualquier nueva cuenta de cliente con correo `@gmail.com` desde la pantalla inicial).*

---

## Modelo Conceptual

![Modelo Conceptual - Sistema Comercial Fénix](sprint_1/modelo_conceptual_fenix.png)
