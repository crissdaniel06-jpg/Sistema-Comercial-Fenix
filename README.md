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

## Evolución por Anexos / Sprints

### Anexo 1 — `sprint_1/` (`29/11/2026` – `04/12/2026`)
- **Objetivo:** Definir los antecedentes, motivación, alcance, exclusiones (excluyendo Talento Humano para concentrarse en el núcleo comercial de productos electrónicos), requisitos funcionales (`RF-*`), requisitos no funcionales (`RNF-*` bajo ISO/IEC 25010) y el modelo conceptual inicial.
- **Rotación de roles:** PO: *Christopher Valarezo* · SM: *Matias Ulloa* · Developers: *Isaac Andrango, Mathew Cañizares, Diego Cevallos, Joan Castro*.
- **Entregables:**
  - [Sistema_Comercial_Fenix_Sprint1.docx](sprint_1/Sistema_Comercial_Fenix_Sprint1.docx)
  - [modelo_conceptual_fenix.png](sprint_1/modelo_conceptual_fenix.png) y [modelo_conceptual_fenix.puml](sprint_1/modelo_conceptual_fenix.puml)

### Anexo 2 — `sprint_2/` (`05/12/2026` – `10/12/2026`)
- **Objetivo:** Construir la primera versión funcional de escritorio en Java Swing + SQLite aplicando la arquitectura **GUI – DP – MD**, implementando catálogo electrónico, compras, registro de ventas con descuentos y números de serie, y confirmación atómica con descuento de stock y kárdex.
- **Rotación de roles:** PO: *Isaac Andrango* · SM: *Mathew Cañizares* · Developers: *Christopher Valarezo, Matias Ulloa, Diego Cevallos, Joan Castro*.
- **Entregables conservados en `sprint_2/`:**
  - Documentación Scrum Sprint 2: [01_P01_Roles_Sprint2.docx](sprint_2/documentacion_scrum/01_P01_Roles_Sprint2.docx), [03_P03_Product_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/03_P03_Product_Backlog_Sprint2.docx), [04_P04_Sprint_Backlog_Sprint2.docx](sprint_2/documentacion_scrum/04_P04_Sprint_Backlog_Sprint2.docx), [05_P05_Sprint_Planning_Sprint2.docx](sprint_2/documentacion_scrum/05_P05_Sprint_Planning_Sprint2.docx), [06_P06_Daily_Scrums_Sprint2.docx](sprint_2/documentacion_scrum/06_P06_Daily_Scrums_Sprint2.docx).
  - Sistema Java + SQLite: [`sprint_2/sistema_escritorio_java/`](sprint_2/sistema_escritorio_java/).

### Anexo 3 — `sprint_3/` (`11/12/2026` – `16/12/2026`)
- **Objetivo:** Migrar completamente la persistencia a la nube en **Supabase (PostgreSQL + Auth + RLS + Storage)**, separar la experiencia en un **Portal Administrador** y un **Portal Cliente** con interfaz didáctica y colorida en NetBeans Java Swing, habilitar la subida de fotografías de productos (exclusiva para el administrador), emitir facturas secuenciales en PDF y completar toda la ingeniería UML y documentación final.
- **Rotación de roles:** PO: *Diego Cevallos* · SM: *Joan Castro* · Developers: *Christopher Valarezo, Matias Ulloa, Isaac Andrango, Mathew Cañizares*.
- **Entregables principales:**
  - Informe final consolidado: [plantilla_proyecto_grupal_sprint3.pdf](sprint_3/plantilla_proyecto_grupal_sprint3.pdf)
  - Paquete PDF del Sprint 3: [`sprint_3/Archivos Sprint 3/`](sprint_3/Archivos%20Sprint%203/) (`03_P03_Product_Backlog_Sprint3.pdf`, `04_P04_Sprint_Backlog_Sprint3.pdf`, `05_P05_Sprint_Planning_Sprint3.pdf`, `06_P06_Daily_Scrums_Sprint3.pdf`, `plantilla_proyecto_grupal_sprint3.pdf`)
  - Documentación Scrum editable (`.docx`): [`sprint_3/documentacion_scrum/`](sprint_3/documentacion_scrum/)
  - Documentación técnica (`.docx`): [5_3_Especificacion_Casos_De_Uso.docx](sprint_3/documentacion_tecnica/5_3_Especificacion_Casos_De_Uso.docx) (29 fichas) y [9_Implementacion.docx](sprint_3/documentacion_tecnica/9_Implementacion.docx)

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

1. **Directo desde el ejecutable `.jar`:**
   Descarga [`sprint_3/sistema_netbeans_java/SistemaComercialFenix_Sprint3.jar`](sprint_3/sistema_netbeans_java/SistemaComercialFenix_Sprint3.jar) y ábrelo con doble clic, usando [`ejecutar_sprint3.bat`](sprint_3/sistema_netbeans_java/ejecutar_sprint3.bat) o desde terminal:
   ```bash
   java -jar sprint_3/sistema_netbeans_java/SistemaComercialFenix_Sprint3.jar
   ```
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
