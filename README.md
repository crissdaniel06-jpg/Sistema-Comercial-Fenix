# Sistema Comercial Fénix — Productos Electrónicos

Aplicación comercial modular para la gestión de **Inventario, Compras, Ventas y Facturación** de productos electrónicos, desarrollada en **Java 17 / Swing (Apache NetBeans)** bajo arquitectura estricta de tres capas (**GUI – DP – MD**), con persistencia en la nube en **Supabase (PostgreSQL + Auth + RLS + Storage)** y gestionada bajo el marco ágil **Scrum** para la carrera de **Ingeniería en Sistemas de Información** de la **Pontificia Universidad Católica del Ecuador (PUCE)**.

- **Equipo:** Equipo Helldivers 6 (`Christopher Valarezo`, `Matias Ulloa`, `Isaac Andrango`, `Mathew Cañizares`, `Diego Cevallos`, `Joan Castro`)
- **Cliente / Docente:** Pablo Marcillo
- **Tablero de gestión:** [ClickUp](https://app.clickup.com/90171319632/v/b/2kza29ag-477)

---

## Estructura del Repositorio (Anexos 1, 2 y 3)

```text
Sistema-Comercial-Fenix/
├── README.md
├── sprint_1/                                     # Anexo 1: Análisis, RF/RNF y Modelo Conceptual inicial
│   ├── Sistema_Comercial_Fenix_Sprint1.docx
│   ├── modelo_conceptual_fenix.png
│   └── modelo_conceptual_fenix.puml
│
├── sprint_2/                                     # Anexo 2: Scrum Sprint 2 + App Java Swing con SQLite local
│   ├── documentacion_scrum/
│   │   ├── 01_P01_Roles_Sprint2.docx
│   │   ├── 03_P03_Product_Backlog_Sprint2.docx
│   │   ├── 04_P04_Sprint_Backlog_Sprint2.docx
│   │   ├── 05_P05_Sprint_Planning_Sprint2.docx
│   │   └── 06_P06_Daily_Scrums_Sprint2.docx
│   └── sistema_escritorio_java/                  # Versión inicial Java Swing + SQLite
│
└── sprint_3/                                     # Anexo 3: Informe Final, Scrum Sprint 3, UML, Supabase y App NetBeans
    ├── plantilla_proyecto_grupal_sprint3.pdf     # Informe final consolidado del proyecto grupal
    ├── Archivos Sprint 3/                        # Entregables finales en PDF (Scrum Sprint 3 + Informe)
    ├── documentacion_scrum/                      # Formatos editables (.docx) Scrum Sprint 3
    ├── documentacion_tecnica/                    # Secciones 5.3 (29 Casos de Uso) y 9 (Implementación)
    ├── diagramas_uml/                            # 17 diagramas PlantUML (Conceptual, Casos de Uso, Clases, Secuencia, Paquetes)
    ├── supabase/                                 # Script SQL del esquema, RLS, vistas y funciones RPC ACID
    └── sistema_netbeans_java/                    # Proyecto NetBeans Java 17 (0 dependencias) + JAR ejecutable
```

---

## Contenido Detallado de Cada Anexo (Anexo 1, Anexo 2 y Anexo 3)

### Anexo 1 — `sprint_1/` (`29/11/2026` – `04/12/2026`)
En el **Anexo 1** se establecen las bases funcionales, el alcance y el modelado conceptual del sistema para una tienda de productos electrónicos (excluyendo el módulo de Talento Humano para enfocar el esfuerzo en el núcleo comercial).
- **Rotación de roles:** PO: *Christopher Valarezo* · SM: *Matias Ulloa* · Developers: *Isaac Andrango, Mathew Cañizares, Diego Cevallos, Joan Castro*.

| Archivo / Carpeta en `sprint_1/` | Qué contiene |
| :--- | :--- |
| [plantilla_proyecto_grupal.docx](sprint_1/plantilla_proyecto_grupal.docx) y [plantilla_proyecto_grupal.pdf](sprint_1/plantilla_proyecto_grupal.pdf) | Documento oficial del proyecto grupal entregado en el Sprint 1 (antecedentes, motivación, alcance, exclusiones, requisitos y modelo conceptual). |
| [Sistema_Comercial_Fenix_Sprint1.docx](sprint_1/Sistema_Comercial_Fenix_Sprint1.docx) | Documento base del Sprint 1 con definición inicial de requisitos funcionales (`RF-*`), no funcionales (`RNF-*` bajo ISO/IEC 25010) y explicación del modelo conceptual. |
| [01_P01_Roles_Sprint1.docx](sprint_1/documentacion_scrum/01_P01_Roles_Sprint1.docx) | Definición inicial de roles del Sprint 1 (PO: *Christopher Valarezo*, SM: *Matias Ulloa*, Developers: *Isaac, Mathew, Diego, Joan*) y calendario. |
| [03_P03_Product_Backlog_Sprint1.docx](sprint_1/documentacion_scrum/03_P03_Product_Backlog_Sprint1.docx) | Product Backlog inicial (`v1.0`) con las 5 historias prioritarias y cierre de `HU-01` y `HU-02` del Sprint 1. |
| [04_P04_Sprint_Backlog_Sprint1.docx](sprint_1/documentacion_scrum/04_P04_Sprint_Backlog_Sprint1.docx) | Desglose de tareas del Sprint 1 (`HU-01` y `HU-02`) con responsables, cierre y 41 horas reales registradas. |
| [05_P05_Sprint_Planning_Sprint1.docx](sprint_1/documentacion_scrum/05_P05_Sprint_Planning_Sprint1.docx) | Acta de planificación del Sprint 1 (`29/11/2026`), Sprint Goal, capacidad (42 h / 10 pts), riesgos y acuerdos. |
| [06_P06_Daily_Scrums_Sprint1.docx](sprint_1/documentacion_scrum/06_P06_Daily_Scrums_Sprint1.docx) | Registro de ceremonias y Daily Scrums del Sprint 1 (`29/11/2026` al `04/12/2026`). |
| [modelo_conceptual_fenix.puml](sprint_1/modelo_conceptual_fenix.puml) y [modelo_conceptual_fenix.png](sprint_1/modelo_conceptual_fenix.png) | Código fuente en PlantUML e imagen renderizada del modelo conceptual inicial. |

---

### Anexo 2 — `sprint_2/` (`05/12/2026` – `10/12/2026`)
En el **Anexo 2** se conserva toda la gestión Scrum del Sprint 2 junto con la primera versión funcional del sistema de escritorio en Java Swing + SQLite local bajo la arquitectura de tres capas (`GUI – DP – MD`), enfocada en el registro de ventas, validación de stock y actualización atómica del Kárdex.
- **Rotación de roles:** PO: *Isaac Andrango* · SM: *Mathew Cañizares* · Developers: *Christopher Valarezo, Matias Ulloa, Diego Cevallos, Joan Castro*.

| Archivo / Carpeta en `sprint_2/` | Qué contiene |
| :--- | :--- |
| [01_P01_Roles_Sprint2.docx](sprint_2/documentacion_scrum/01_P01_Roles_Sprint2.docx) | Definición del equipo, rotación de roles del Sprint 2 y calendario de entregas. |
| [03_P03_Product_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/03_P03_Product_Backlog_Sprint2.docx) | Listado priorizado de historias de usuario (`HU-01` a `HU-05`), criterios de aceptación, estimación en puntos y estado de avance al Sprint 2. |
| [04_P04_Sprint_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/04_P04_Sprint_Backlog_Sprint2.docx) | Desglose de tareas técnicas del Sprint 2 (`HU-03` y `HU-04`: ventas con clientes activos, números de serie y descuento atómico de inventario), responsables y seguimiento de horas. |
| [05_P05_Sprint_Planning_Sprint2.docx](sprint_2/documentacion_scrum/05_P05_Sprint_Planning_Sprint2.docx) | Acta de planificación del Sprint 2, objetivo del sprint (Sprint Goal), capacidad del equipo y Definition of Done. |
| [06_P06_Daily_Scrums_Sprint2.docx](sprint_2/documentacion_scrum/06_P06_Daily_Scrums_Sprint2.docx) | Registro de seguimiento diario (qué se hizo, qué sigue e impedimentos) durante la semana del Sprint 2. |
| [`sistema_escritorio_java/`](sprint_2/sistema_escritorio_java/) | Primera versión ejecutable en Java Swing + SQLite local (`SistemaComercialFenix.jar`, `ejecutar.bat`, `pom.xml`, librerías JDBC en `lib/` y código fuente en `src/`). |

---

### Anexo 3 — `sprint_3/` (`11/12/2026` – `16/12/2026`)
En el **Anexo 3** se entrega el producto final completo: migración de la base de datos a **Supabase en la nube** (PostgreSQL + Auth + RLS + Storage), separación en **Portal Administrador** y **Portal Cliente** en NetBeans Java Swing, subida de imágenes de productos (exclusiva para administrador), facturación PDF, todos los diagramas UML y el informe grupal final.
- **Rotación de roles:** PO: *Diego Cevallos* · SM: *Joan Castro* · Developers: *Christopher Valarezo, Matias Ulloa, Isaac Andrango, Mathew Cañizares*.

| Archivo / Carpeta en `sprint_3/` | Qué contiene |
| :--- | :--- |
| [plantilla_proyecto_grupal_sprint3.pdf](sprint_3/plantilla_proyecto_grupal_sprint3.pdf) | Informe final consolidado del proyecto grupal (secciones 1 a 12: antecedentes, motivación, alcance, 29 RF y 10 RNF actualizados, modelo conceptual, casos de uso general/detallado y 29 especificaciones, diagramas de clases, secuencia y paquetes, implementación con capturas y código fuente, conclusiones, recomendaciones y referencias APA). |
| [`Archivos Sprint 3/`](sprint_3/Archivos%20Sprint%203/) | Carpeta con la entrega oficial en PDF del Sprint 3: `03_P03_Product_Backlog_Sprint3.pdf`, `04_P04_Sprint_Backlog_Sprint3.pdf`, `05_P05_Sprint_Planning_Sprint3.pdf`, `06_P06_Daily_Scrums_Sprint3.pdf` y `plantilla_proyecto_grupal_sprint3.pdf`. |
| [`documentacion_scrum/`](sprint_3/documentacion_scrum/) | Versiones editables en Word (`.docx`) de los 5 artefactos Scrum del Sprint 3: Roles (`01_P01`), Product Backlog (`03_P03`), Sprint Backlog (`04_P04`), Sprint Planning (`05_P05`) y Daily Scrums (`06_P06`). |
| [`documentacion_tecnica/`](sprint_3/documentacion_tecnica/) | [5_3_Especificacion_Casos_De_Uso.docx](sprint_3/documentacion_tecnica/5_3_Especificacion_Casos_De_Uso.docx) con las 29 fichas completas de casos de uso y [9_Implementacion.docx](sprint_3/documentacion_tecnica/9_Implementacion.docx) con estándares de codificación, mensajería, guía de pantallas y el código fuente completo por capas. |
| [`diagramas_uml/`](sprint_3/diagramas_uml/) | Los 17 archivos fuente en PlantUML (`.puml`): modelo conceptual actualizado a 13 entidades, casos de uso nivel general (`RF1`–`RF7`) y detallados por módulo, diagramas de clases (`GUI – DP – MD`), 7 diagramas de secuencia y diagrama de paquetes. |
| [`supabase/schema_fenix_supabase.sql`](sprint_3/supabase/schema_fenix_supabase.sql) | Script SQL completo de la base de datos en Supabase: 13 tablas relacionales, 2 vistas seguras, 7 funciones RPC transaccionales ACID, políticas Row Level Security (RLS) y configuración del bucket `productos-imagenes`. |
| [`sistema_netbeans_java/`](sprint_3/sistema_netbeans_java/) | Proyecto final de Apache NetBeans en Java 17 (0 dependencias externas), código fuente limpio por capas `GUI – DP – MD`, lanzador `ejecutar_sprint3.bat` y el ejecutable `SistemaComercialFenix_Sprint3.jar` listo para correr desde cualquier red con internet. |
| [Presentacion_Sistema_Comercial_Fenix.pptx](sprint_3/Presentacion_Sistema_Comercial_Fenix.pptx) | Presentación ejecutiva en PowerPoint (12 diapositivas) resumiendo los 3 Sprints, metodología Scrum, rotación de roles, arquitectura `GUI – DP – MD`, Supabase y conclusiones. |

---

## Arquitectura del Código (`GUI – DP – MD`)

El proyecto final en [`sprint_3/sistema_netbeans_java/`](sprint_3/sistema_netbeans_java/) está escrito en **Java 17 puro sin dependencias externas** (usa `java.net.http.HttpClient` para conectarse por HTTPS a Supabase) y se organiza en cuatro paquetes:

| Paquete / Capa | Clases | Responsabilidad |
| :--- | :--- | :--- |
| **`com.fenix`** *(Entrada)* | `Main.java` | Configura la apariencia del sistema, instancia la capa DP y abre la ventana inicial `PortalInicioFrame`. |
| **`com.fenix.gui`** *(Interfaz — GUI)* | `PortalInicioFrame.java`, `AdminFrame.java`, `ClienteFrame.java` | Pantallas Swing. `PortalInicioFrame` gestiona el acceso por rol y registro de clientes; `AdminFrame` concentra KPIs, CRUD de productos + subida de imágenes a Storage, Categorías, Kárdex, Compras, Ventas, Facturación/PDF e IVA; `ClienteFrame` muestra el catálogo visual con fotos, carrito en vivo, pagos y descarga de facturas PDF. Nunca accede directo a la BD. |
| **`com.fenix.dp`** *(Dominio — DP)* | `FenixSupabaseService.java`, `PerfilSesion.java` | Reglas de negocio, validaciones de rol/stock/IVA y control de sesión activa (`ADMIN` o `CLIENTE`). Aísla totalmente la GUI del acceso a datos. |
| **`com.fenix.md`** *(Manejo de Datos — MD)* | `SupabaseClient.java` | Cliente HTTPS hacia Supabase Auth (`/auth/v1/token`, `/signup`), PostgREST (`/rest/v1/...`), funciones RPC ACID (`/rest/v1/rpc/...`) y Storage (`/storage/v1/object/productos-imagenes/...`) enviando el token JWT Bearer. |
| **`com.fenix.util`** *(Utilidades)* | `EstilosFenix.java`, `FacturaPdfGenerator.java`, `JsonUtil.java` | Componentes Swing con renderizado personalizado (botones y encabezados de tabla compatibles con Windows LAF), generador nativo de comprobantes PDF 1.4 sin librerías externas y parser/serializador JSON propio. |

---

## Base de Datos en la Nube (Supabase)

El esquema SQL está documentado en [schema_fenix_supabase.sql](sprint_3/supabase/schema_fenix_supabase.sql) y desplegado en el proyecto **Supabase** `sistema-comercial-fenix`:

- **13 tablas relacionales:** `usuarios`, `parametros_sistema`, `categorias`, `productos` *(incluye `marca`, `modelo`, `meses_garantia`, `imagen_url`)*, `movimientos_inventario`, `proveedores`, `compras`, `detalle_compra`, `clientes`, `ventas`, `detalle_venta` *(incluye `numero_serie`)*, `facturas` y `pagos`.
- **2 vistas seguras (`security_invoker = true`):** `v_alertas_stock_minimo` y `v_resumen_facturas`.
- **7 funciones RPC transaccionales ACID:** `confirmar_venta_y_facturar`, `registrar_pago_factura`, `anular_venta_y_devolver_stock`, `anular_factura`, `crear_orden_compra`, `recibir_orden_compra` y `registrar_ajuste_inventario`.
- **Seguridad Row Level Security (RLS) y Storage:** Todas las tablas y el bucket `productos-imagenes` tienen políticas RLS activas (`es_admin()`, `mi_cliente_id()`). Solo el administrador puede subir imágenes o administrar inventario/compras; cada cliente solo accede a sus propias compras, facturas y perfil.

---

## Diagramas UML en PlantUML (`sprint_3/diagramas_uml/`)

Todos los diagramas del informe están versionados en código fuente `.puml`:

- **4. Modelo Conceptual actualizado (13 entidades, sin `C` de clase):**
  - [4_modelo_conceptual_actualizado.puml](sprint_3/diagramas_uml/4_modelo_conceptual_actualizado.puml)
- **5. Diagramas de Casos de Uso (29 `RF-*`):**
  - Nivel General (`RF1`–`RF7`): [5_1_casos_uso_general.puml](sprint_3/diagramas_uml/5_1_casos_uso_general.puml)
  - Nivel Detallado — Inventario y Compras: [5_2_1_detallado_inventario_compras.puml](sprint_3/diagramas_uml/5_2_1_detallado_inventario_compras.puml)
  - Nivel Detallado — Ventas, Facturación y Seguridad (Admin): [5_2_2_detallado_ventas_facturacion_admin.puml](sprint_3/diagramas_uml/5_2_2_detallado_ventas_facturacion_admin.puml)
  - Nivel Detallado — Portal Cliente: [5_2_3_detallado_portal_cliente.puml](sprint_3/diagramas_uml/5_2_3_detallado_portal_cliente.puml)
- **6. Diagramas de Clases (`GUI – DP – MD`):**
  - Estructura general: [6_1_diagrama_clases_general.puml](sprint_3/diagramas_uml/6_1_diagrama_clases_general.puml)
  - Por capa: [6_2_1_capa_gui.puml](sprint_3/diagramas_uml/6_2_1_capa_gui.puml) · [6_2_2_capa_dp.puml](sprint_3/diagramas_uml/6_2_2_capa_dp.puml) · [6_2_3_capa_md.puml](sprint_3/diagramas_uml/6_2_3_capa_md.puml)
- **7. Diagramas de Secuencia (`GUI -> DP -> MD`):**
  - [7_1_secuencia_autenticacion.puml](sprint_3/diagramas_uml/7_1_secuencia_autenticacion.puml) *(Inicio de sesión y roles)*
  - [7_2_secuencia_producto_imagen.puml](sprint_3/diagramas_uml/7_2_secuencia_producto_imagen.puml) *(CRUD producto + subida de imagen)*
  - [7_3_secuencia_ajuste_kardex.puml](sprint_3/diagramas_uml/7_3_secuencia_ajuste_kardex.puml) *(Ajuste manual y Kárdex)*
  - [7_4_secuencia_compras_recepcion.puml](sprint_3/diagramas_uml/7_4_secuencia_compras_recepcion.puml) *(Emitir y recibir orden de compra)*
  - [7_5_secuencia_venta_facturacion.puml](sprint_3/diagramas_uml/7_5_secuencia_venta_facturacion.puml) *(Venta, descuento de stock y factura secuencial)*
  - [7_6_secuencia_anulacion_venta.puml](sprint_3/diagramas_uml/7_6_secuencia_anulacion_venta.puml) *(Anulación y devolución de stock)*
  - [7_7_secuencia_pago_pdf.puml](sprint_3/diagramas_uml/7_7_secuencia_pago_pdf.puml) *(Registro de pago y exportación PDF)*
- **8. Diagrama de Paquetes:**
  - [8_diagrama_paquetes.puml](sprint_3/diagramas_uml/8_diagrama_paquetes.puml)

---

## Cómo Ejecutar el Sistema (Cualquier Red con Internet)

El sistema funciona desde **cualquier computadora con Java 17+ y conexión a internet** (no requiere instalar PostgreSQL ni librerías adicionales):

1. **Directo desde el ejecutable `.zip` / `.jar` (recomendado `.zip` para evitar bloqueos de Chrome/Edge sobre archivos `.jar`):**
   - **Sprint 3 (Supabase en la nube — versión final):** Descarga [`SistemaComercialFenix_Sprint3.zip`](https://github.com/crissdaniel06-jpg/Sistema-Comercial-Fenix/raw/main/sprint_3/sistema_netbeans_java/SistemaComercialFenix_Sprint3.zip), descomprime y haz doble clic en `SistemaComercialFenix_Sprint3.jar` o `ejecutar_sprint3.bat` (o ejecuta `java -jar SistemaComercialFenix_Sprint3.jar`).
   - **Sprint 2 (SQLite local autocontenido):** Descarga [`SistemaComercialFenix_Sprint2.zip`](https://github.com/crissdaniel06-jpg/Sistema-Comercial-Fenix/raw/main/sprint_2/sistema_escritorio_java/SistemaComercialFenix_Sprint2.zip), descomprime y haz doble clic en `SistemaComercialFenix.jar` o `ejecutar.bat`.
2. **Desde Apache NetBeans:**
   `File → Open Project` → selecciona la carpeta `sprint_3/sistema_netbeans_java` → presiona **Run (F6)**.

### Credenciales de Prueba (Supabase Auth)

| Portal / Rol | Correo | Contraseña | Permisos |
| :--- | :--- | :--- | :--- |
| **Administrador** | `admin@fenix.com` | `admin123` | CRUD completo, subir imágenes a Storage, Kárdex, Compras, Ventas, Facturación, IVA |
| **Cliente** | `diego@gmail.com` | `cliente123` | Catálogo con fotos, carrito, confirmar compra, pagar y descargar sus facturas PDF |

---

## Modelo Conceptual

![Modelo Conceptual - Sistema Comercial Fénix](sprint_1/modelo_conceptual_fenix.png)
