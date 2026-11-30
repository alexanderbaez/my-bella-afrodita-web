# Auditoría Integral de Sistema, UX/UI y Arquitectura: "Mi Bella Afrodita"

> **Fecha de auditoría:** 30 de noviembre de 2026  
> **Rol:** Ingeniero de Software Principal, Arquitecto SaaS Senior & Especialista en UX/UI Mobile-First  
> **Alcance:** Auditoría integral de solo lectura de código, diseño, seguridad, rendimiento y flujos de usuario.  
> **Objetivo:** Radiografía exhaustiva del estado actual del sistema, identificación de activos huérfanos/duplicados, evaluación mobile-first/accesibilidad, inventario de APIs y propuesta de hoja de ruta de evolución ordenada vía Spec-Driven Development (SDD).

---

## 1. Resumen Ejecutivo y Mapa de Arquitectura

`Mi Bella Afrodita` (`TiendaBellaAfrodita`) es una plataforma de comercio electrónico monolítica, boutique y single-tenant para venta de lencería minorista y mayorista con base en **San Juan, Argentina**.

### 1.1 Ficha Técnica del Stack
- **Backend:** Java 21 / Spring Boot 3.4.3 (Maven) con Spring Web, Spring Data JPA / Hibernate 6, Spring Security 6 (sesiones HTTP basadas en cookies con BCrypt), Bean Validation y Lombok.
- **Frontend:** Single-page look & feel con Vanilla JavaScript (ES6+ modular en 5 scripts), HTML5 semántico, Bootstrap 5.3.3, SweetAlert2 y Font Awesome 6.5.2, servido directamente desde el classpath (`backend/src/main/resources/static/`).
- **Base de Datos:** MySQL 8 local (`bella_afrodita_db`) y entorno de pruebas aislado (`bella_afrodita_test`), con persistencia de esquemas flexibles mediante columnas JSON (`imagenes` y `variantes` de stock por talle) y locking pesimista (`SELECT ... FOR UPDATE`) en InnoDB.
- **Infraestructura Objetivo:** VPS compartido con recursos restringidos (perfil `prod`: HikariCP máx. 3 conexiones activas, Tomcat máx. 20 hilos de trabajo, compresión GZIP activa, almacenamiento de fotos externas en `/opt/bella-afrodita/*` y validación estricta de esquemas JPA).

### 1.2 Diagrama Arquitectural Global
```mermaid
flowchart TD
    subgraph Cliente["Navegadores & Dispositivos Móviles"]
        UserMobile["Clienta Mobile (360-430px)"]
        UserDesktop["Clienta Desktop"]
        AdminBrowser["Admin Backoffice"]
    end

    subgraph CDN["Redes de Distribución de Contenido (Externas)"]
        GoogleFonts["Google Fonts (Cormorant / Plus Jakarta)"]
        BootstrapCDN["Bootstrap 5.3.3 CDN"]
        FontAwesomeCDN["Font Awesome 6.5.2"]
        SweetAlertCDN["SweetAlert2 v11"]
    end

    subgraph BackendApp["Monolito Spring Boot (Puerto 8080)"]
        RateLimitFilter["RateLimitFilter (Filtro HTTP en Memoria)"]
        SecConfig["SecurityConfig (RBAC / Auth / CORS)"]
        
        subgraph Controllers["Controladores REST & Vistas"]
            AuthCtrl["AuthController (/api/auth)"]
            ProdCtrl["ProductoController (/api/productos)"]
            ProdViewCtrl["ProductoViewController (/producto/{id} OG Preview)"]
            OrdCtrl["OrdenController (/api/ordenes)"]
            ResCtrl["ResenaController (/api/resenas)"]
            UploadCtrl["FileUploadController (/api/upload)"]
        end

        subgraph CoreServices["Servicios de Negocio"]
            ProdSrv["ProductoService"]
            OrdSrv["OrdenService (Lock Pesimista & Restitución)"]
            MediaSrv["FileStorageService (JPG <150KB On-Demand)"]
            UserSrv["UsuarioService & CustomUserDetailsService"]
        end
    end

    subgraph Storage["Capa de Persistencia"]
        MySQL[("MySQL 8 (bella_afrodita_db)")]
        DiskStorage[("/opt/bella-afrodita/ (Uploads & Miniaturas)")]
    end

    subgraph CanalesExternos["Integraciones Externas"]
        WhatsApp["WhatsApp Business API / Direct Wa.me"]
    end

    UserMobile --> SecConfig
    UserDesktop --> SecConfig
    AdminBrowser --> SecConfig
    Cliente -.-> CDN

    SecConfig --> RateLimitFilter
    RateLimitFilter --> Controllers
    Controllers --> CoreServices
    CoreServices --> MySQL
    CoreServices --> DiskStorage
    OrdCtrl -.-> WhatsApp
```

---

## 2. Eje 1: Inventario Funcional y de Pantallas

### 2.1 Pantallas Públicas de Cliente

| Archivo HTML | Scripts Asociados | Estilos Asociados | Componentes Principales | Estado / Observaciones |
| :--- | :--- | :--- | :--- | :--- |
| [`index.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/index.html) | `ux-helpers.js`, `script.js` | `index.css`, `ux-polish.css` | Barra promocional rotativa superior, Admin Quickbar (si logueado), Hero editorial boutique con llamado a la acción (CTA), Barra de valores/confianza (3 columnas), Grilla de categorías rápidas, Grilla de destacados/favoritos de la semana, Testimonios en carrusel, Manifiesto de marca, Drawer lateral de carrito (`#cart-drawer`), Modal Guía de Medidas (`#modalGuiaMedidas`), Modal Centro de Confianza (`#modalCentroConfianza`), Modal Crear Reseña (`#modalNuevaResena`), Modal Consulta de Seguimiento (`#modalConsultarSeguimiento`), Botón flotante WhatsApp. | **Activa y Principal.** Vista de aterrizaje con alta conversión visual. |
| [`productos.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/productos.html) | `ux-helpers.js`, `script.js` | `index.css`, `ux-polish.css` | Barra superior idéntica a `index.html`, Breadcrumbs dinámicos, Encabezado editorial con contador reactivo de prendas, Buscador instantáneo con botón de limpieza, Selector de ordenamiento (destacados, menor precio, mayor precio, alfabético), Barra horizontal de categorías (chips), Offcanvas móvil y panel de filtros por talle, Grilla principal de productos con soporte de lazy loading y skeleton shimmer, Drawer de carrito compartido y modales globales idénticos. | **Activa y Principal.** Es el catálogo de producción real utilizado por la tienda. |
| [`producto.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/producto.html) | `ux-helpers.js`, `script.js`, `producto.js` | `index.css`, `producto.css`, `ux-polish.css` | Breadcrumbs de navegación por categoría, Visor principal de fotos (`object-fit: contain`, 480px) con zoom e intercambio dinámico de miniaturas en galería vertical/horizontal, Badges de talle con verificación estricta de stock por variante JSON, Selector numérico de cantidad, Botón de compra primaria ("Agregar a mi Bolsa"), Ficha técnica de confección y cuidados, Micro-tarjeta de beneficios de compra mayorista (>=3 prendas), Sección Cross-selling ("Completa tu look"), Modales compartidos de carrito, confianza y medidas, Marcadores HTML `<!-- METATAGS_PRODUCTO_START -->` / `<!-- METATAGS_PRODUCTO_END -->` para inyección de Social Preview del backend. | **Activa y Principal.** Ficha de producto permalink (`/producto.html?id=X` o `/producto/X`). |
| [`catalogo.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/catalogo.html) | `ux-helpers.js`, `script.js` | `styles.css`, `ux-polish.css` | Hero anticuado ("LOOKBOOK EXCLUSIVO"), grilla de productos básica, aside de carrito estático que no usa el slide-over drawer moderno. | ⚠️ **HUÉRFANA / OBSOLETA.** No está enlazada desde ningún navbar, footer ni script. Fue reemplazada por `productos.html`. Mantiene markup desactualizado que genera confusión de mantenimiento. |
| [`login.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/login.html) | `login.js`, `ux-polish.css` | Estilos embebidos (`<style>`), `ux-polish.css` | Tarjeta centrada de acceso privado de corte editorial sastre, campo de email corporativo, campo de clave con alternancia de visibilidad (icono ojo), checkbox "Recordar sesión en este equipo", alert de error rojo terciopelo con animación micro-shake, badge de seguridad SSL y enlace de retorno a tienda pública. | **Activa.** Punto de entrada exclusivo para administradores. |

---

### 2.2 Pantalla Privada de Administración (`admin.html`)

[`admin.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/admin.html) es una aplicación de backoffice monolítica controlada por [`admin.js`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/js/admin.js) y protegida bajo el rol `ROLE_ADMIN`.

#### Pestañas y Componentes:
1. **Header / Navbar:** Logo corporativo, badge `BACKOFFICE`, botón con acceso directo a "Ver Tienda en Vivo", píldora con avatar y correo del administrador (`#admin-user-email`), y botón "Salir" (cierre de sesión HTTP y limpieza de `sessionStorage`).
2. **Pestaña 1: Catálogo de Productos (`#seccion-productos`):**
   - 4 tarjetas de métricas: Total Modelos, En Stock, Sin Stock, Categorías activas.
   - Barra de herramientas con buscador en tiempo real, filtro selector de categorías y contador dinámico.
   - Tabla reactiva de prendas: foto miniatura con zoom al pasar el cursor, nombre y descripción, categoría, precio minorista, precio mayorista, píldoras dinámicas de stock por talle (verde si disponible, rojo suave si en cero), switches directos para marcar producto como "Inicio / Destacado" y alternar disponibilidad de venta, botones de acción ("Editar" y "Eliminar").
   - Modal de Alta / Modificación de Prenda (`#modalProducto`): diseño de dos columnas fluidas (pasa a 1 columna en móvil manteniendo cabecera y pie con botón guardar fijo), subida de múltiples fotos vía Drag & Drop con progreso porcentual o URL directa, galería interactiva de miniaturas con asignación de foto de portada, selector de chips de talles automáticos y personalizados, matriz de stock numérico por talle.
3. **Pestaña 2: Gestión de Pedidos (`#seccion-pedidos`):**
   - 4 tarjetas de métricas: Total Órdenes, Pendientes, En Proceso / Envío, Facturado Real acumulado.
   - Barra de herramientas con buscador por cliente/teléfono/código `#BA-...`, filtro por estado (`PENDIENTE_COTIZACION`, `PENDIENTE`, `PAGADO`, `EN_PREPARACION`, `ENVIADO`, `ENTREGADO`, `CANCELADO`) y contador.
   - Tabla de pedidos: código de seguimiento, fecha formateada en San Juan, datos del cliente con enlace directo a WhatsApp, dirección de entrega con botón a Google Maps (si aportó GPS), desglose de ítems, selector para cotizar costo de cadete en moto, selector interactivo de cambio de estado (dispara restitución o descuento de stock en backend) y botón para ver modal con el ticket completo (`#modalDetallePedido`).
4. **Pestaña 3: Reseñas de Clientas (`#seccion-resenas`):**
   - 4 tarjetas de métricas: En Portada (Destacadas), Aprobadas, Por Moderar (Pendientes), Total Reseñas.
   - Buscador por nombre, departamento o texto de comentario, selector de filtro por estado.
   - Tabla de moderación: fecha, cliente, departamento de San Juan, estrellas (1 a 5), comentario sanitizado, switch de aprobación pública, switch para mostrar en el carrusel de portada de `index.html` y botón de eliminación física.

---

### 2.3 Activos Huérfanos, Redundantes y Duplicaciones Detectadas

```mermaid
flowchart LR
    subgraph ActivosActivos["Activos en Uso Productivo"]
        index["index.html"]
        productos["productos.html"]
        producto["producto.html"]
        admin["admin.html"]
        login["login.html"]
        index_css["index.css"]
        ux_polish["ux-polish.css"]
    end

    subgraph ActivosHuerfanos["Activos Huérfanos & Deuda Técnica"]
        catalogo_html["catalogo.html (372 líneas - Lookbook obsoleto)"]
        catalogo_css["catalogo-conjuntos.css (67 líneas - Desacoplado)"]
        styles_css["styles.css (1 línea @import ./index.css)"]
    end

    index -.->|Duplica Modales| productos
    productos -.->|Duplica Modales| producto
    catalogo_html -.->|Importa| styles_css
    ActivosHuerfanos -.-x|Sin enlaces en la app| ActivosActivos
```

1. **`backend/src/main/resources/static/catalogo.html` (372 líneas):**
   - Archivo huérfano. No es accesible desde ninguna navegación. Mantiene código antiguo con selector de carrito en un `<aside>` estático en vez del drawer lateral moderno (`#cart-drawer`).
2. **`backend/src/main/resources/static/css/catalogo-conjuntos.css` (67 líneas):**
   - Archivo huérfano. Ningún archivo HTML ni CSS lo referencia. Contiene estilos antiguos con selectores como `.product-card` y variables obsoletas (`--color-pasión`, `--color-oscuro-elegante`).
3. **`backend/src/main/resources/static/css/styles.css` (1 línea):**
   - Archivo redundante. Solo contiene `@import url('./index.css');`. Únicamente era importado por `catalogo.html`.
4. **Duplicación masiva de modales en `index.html`, `productos.html` y `producto.html`:**
   - `#modalGuiaMedidas` (tabla de medidas de busto, cintura, cadera), `#modalCentroConfianza` (pestañas de envíos en San Juan, medios de pago y política de no cambio en prendas íntimas) y el markup de `#cart-drawer` están duplicados **literalmente 3 veces** en las 3 páginas públicas.
   - Cualquier cambio en la redacción de la política de envíos o en el diseño del drawer exige editar 3 archivos idénticos en paralelo, con riesgo de divergencia visual o legal.

---

## 3. Eje 2: Auditoría UX/UI, Mobile-First y Contraste

### 3.1 Comportamiento en Viewports Móviles Chicos (`360px` a `414px`)
- **Desbordamiento Horizontal (`overflow-x`):**
  - Tanto `index.css` como `ux-polish.css` aplican `max-width: 100%` y `overflow-x: hidden` en `html` y `body`. Las vistas públicas no presentan barras de desplazamiento horizontal accidentales en pantallas de `360px` (probado en emulación Galaxy S8 y iPhone SE).
- **Ergonomía Táctil (Touch Targets >= 44px — WCAG 2.1 AA):**
  - Gracias al trabajo realizado en `ux-polish.css`, los botones principales de compra (`.btn-add-cart-primary`), chips de talle (`.btn-size-chip`), selector de cantidades (`.qty-selector-compact`) y botones de cierre (`.btn-close`) cumplen con el estándar mínimo de `44px x 44px`.
  - **Excepción detectada en móvil (`productos.html`):** Los botones de talle rápido en el offcanvas lateral y el botón limpiar búsqueda (`.btn-clear-clean`) miden menos de `36px` de área de toque efectiva en algunos navegadores Android si el usuario tiene habilitado zoom de accesibilidad.
- **Usabilidad del Panel de Administración (`admin.html`) en Móvil:**
  - El backoffice posee un blindaje responsive importante: el modal de producto pasa de 2 columnas a 1 columna vertical con footer sticky para no perder de vista el botón de guardar.
  - La navegación entre pestañas usa `.admin-tabs-scroll-wrapper` con scroll horizontal táctil suave.
  - **Puntos críticos en móvil (`< 400px`):** Las tablas de productos y órdenes contienen entre 8 y 9 columnas. Aunque están envueltas en `.table-responsive`, en pantallas pequeñas requieren mucho desplazamiento horizontal para llegar a los botones de acción ("Editar", "Eliminar", "Cambiar Estado"). Sería ideal convertir cada fila en una "tarjeta de pedido/producto" compacta en pantallas menores a `576px`.

### 3.2 Consistencia de Color y Modo Oscuro (`data-theme="light"` / `dark`)
- **Estado Actual:**
  - El sitio web tiene implementada una estética boutique editorial orientada exclusivamente a tema claro (`#FAF9F6`, `#2C2627`, `#D96B7B`, `#9E2A4B`, `#C5A880`).
  - **Ausencia de `data-theme`:** No existe ningún bloque de reglas para `[data-theme="dark"]` en los CSS ni atributo `data-theme` en los tags `<html>` de las páginas.
  - **Colores Hardcodeados:** Se detectaron múltiples colores hexadecimales directos en estilos embebidos e inline (ej. `background-color: #FAF6F3`, `#FFFFFF`, `#121212`, `color: #333`). Si un usuario navega con extensiones o navegadores móviles que fuercen modo oscuro por inversión de contraste (ej. Samsung Internet o Chrome Android en modo oscuro forzado), los textos negros sobre fondos crema sufren artefactos de bajo contraste o fondos blancos cegadores en modales de SweetAlert2.

### 3.3 Embudo de Conversión (Fricción y Pasos)
1. **Paso 1: Descubrimiento (Landing / Catálogo):**
   - Rápido y atractivo. Filtros inmediatos por talle y categoría sin recarga de página.
2. **Paso 2: Ficha de Producto y Selección de Talle:**
   - La selección de talle es obligatoria antes de agregar al carrito (evita que el cliente compre prendas sin definir su talle). Se muestra el stock exacto en tiempo real (`¡Últimas N unidades disponibles!`).
3. **Paso 3: Carrito Slide-Over y Lógica Mayorista:**
   - El drawer se abre instantáneamente al añadir una prenda.
   - Informa en tiempo real cuánto le falta para el precio mayorista (`Agrega 1 prenda más para activar precios mayoristas`) y calcula el ahorro obtenido de manera transparente.
4. **Paso 4: Modal de Checkout y Entrega en San Juan:**
   - Se solicita nombre, WhatsApp, departamento de San Juan, dirección y botón de ubicación GPS.
   - **Fricción positiva:** El cálculo de envío en moto es transparente ("a coordinar según zona exacta"), evitando tarifas fijas erróneas en departamentos alejados (ej. Albardón o Pocito).
5. **Paso 5: Cierre en WhatsApp y Tracking:**
   - Al confirmar el formulario, la orden se persiste en base de datos (`HTTP 201 Created` en `/api/ordenes/checkout`), se reserva/descuenta el stock pesimistamente en MySQL, y se redirige a WhatsApp con el mensaje estructurado y código `#BA-...`.
   - La clienta puede consultar el estado de su pedido en cualquier momento ingresando su código `#BA-...` en el modal de seguimiento de la web.

---

## 4. Eje 3: Inventario Backend, APIs, Seguridad RBAC y Reglas de Negocio

### 4.1 Matriz Completa de Endpoints HTTP

```mermaid
flowchart TD
    subgraph PublicEndpoints["Endpoints Públicos (Acceso Anónimo / Clientes)"]
        E1["GET /api/productos (Catálogo activo)"]
        E2["GET /api/productos/{id} (Detalle de prenda)"]
        E3["GET /api/productos/destacados (Portada)"]
        E4["GET /producto/{id} (Vista HTML + Metatags OG)"]
        E5["POST /api/ordenes (Crear orden estándar)"]
        E6["POST /api/ordenes/checkout (Checkout con reserva de stock)"]
        E7["GET /api/ordenes/tracking/{codigo} (Seguimiento de orden)"]
        E8["GET /api/resenas/destacadas (Reseñas portada)"]
        E9["POST /api/resenas (Enviar reseña - moderación pendiente)"]
        E10["POST /api/auth/login (Ingreso admin con Rate Limiting)"]
        E11["GET /api/auth/status & /api/auth/me (Estado de sesión)"]
    end

    subgraph AdminEndpoints["Endpoints Protegidos (hasRole('ADMIN'))"]
        A1["/admin.html & /js/admin.js"]
        A2["POST, PUT, DELETE /api/productos/**"]
        A3["PATCH /api/productos/{id}/destacado"]
        A4["PATCH /api/productos/{id}/stock"]
        A5["GET /api/ordenes (Listado de todas las órdenes)"]
        A6["PATCH /api/ordenes/{id}/estado (Cambio de estado)"]
        A7["PATCH /api/ordenes/{id}/cotizacion (Fijar costo de cadete)"]
        A8["GET /api/resenas/admin (Bandeja de moderación)"]
        A9["PUT /api/resenas/admin/{id}/aprobar & destacar"]
        A10["DELETE /api/resenas/admin/{id}"]
        A11["POST /api/upload (Subida de imágenes al servidor)"]
    end
```

| Método HTTP | Ruta | Controlador | Rol Requerido | Rate Limiting | Validación / Sanitización |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/login` | `AuthController` | Anónimo | **5 req/min por IP** | `@Valid LoginRequest` |
| `POST` | `/api/auth/logout` | `AuthController` | Anónimo | No | Invalida sesión HTTP |
| `GET` | `/api/auth/status` | `AuthController` | Anónimo | No | Devuelve estado booleano y rol |
| `GET` | `/api/auth/me` | `AuthController` | Anónimo | No | Devuelve datos de usuario si autenticado |
| `GET`, `HEAD` | `/api/productos` | `ProductoController` | Anónimo | No | Filtros opcionales por categoría / query |
| `GET`, `HEAD` | `/api/productos/destacados`| `ProductoController` | Anónimo | No | Solo prendas marcadas `destacadoInicio = true` |
| `GET`, `HEAD` | `/api/productos/{id}` | `ProductoController` | Anónimo | No | Devuelve producto o `HTTP 404` |
| `POST` | `/api/productos` | `ProductoController` | `ROLE_ADMIN` | No | `@Valid`, mapeo de variantes JSON |
| `PUT` | `/api/productos/{id}` | `ProductoController` | `ROLE_ADMIN` | No | Actualización completa de producto |
| `DELETE`| `/api/productos/{id}` | `ProductoController` | `ROLE_ADMIN` | No | Borrado físico de producto |
| `PATCH` | `/api/productos/{id}/destacado` | `ProductoController` | `ROLE_ADMIN` | No | Alterna visibilidad en portada |
| `PATCH` | `/api/productos/{id}/stock` | `ProductoController` | `ROLE_ADMIN` | No | Alterna disponibilidad de venta |
| `GET` | `/producto/{id}` | `ProductoViewController`| Anónimo | No | Renderiza HTML con Social Preview inyectado |
| `POST` | `/api/ordenes` | `OrdenController` | Anónimo | **10 req/min por IP** | `@Valid CheckoutRequest` |
| `POST` | `/api/ordenes/checkout` | `OrdenController` | Anónimo | **10 req/min por IP** | `@Valid CheckoutRequest` (con stock lock) |
| `GET` | `/api/ordenes/tracking/{codigo}` | `OrdenController`| Anónimo | No | Búsqueda por código `#BA-...` |
| `GET` | `/api/ordenes` | `OrdenController` | `ROLE_ADMIN` | No | Listado general ordenado por fecha desc |
| `PATCH` | `/api/ordenes/{id}/estado` | `OrdenController` | `ROLE_ADMIN` | No | `@Valid ActualizarEstadoRequest` |
| `PATCH` | `/api/ordenes/{id}/cotizacion` | `OrdenController` | `ROLE_ADMIN` | No | `@Valid CotizarEnvioRequest` |
| `GET`, `HEAD` | `/api/resenas/destacadas` | `ResenaController` | Anónimo | No | Solo reseñas `aprobada=true` y `destacada=true` |
| `POST` | `/api/resenas` | `ResenaController` | Anónimo | **5 req/min por IP** | `@Valid CrearResenaDTO`, `HtmlUtils.htmlEscape` |
| `GET` | `/api/resenas/admin` | `ResenaController` | `ROLE_ADMIN` | No | Bandeja completa de reseñas |
| `PUT` | `/api/resenas/admin/{id}/aprobar` | `ResenaController` | `ROLE_ADMIN` | No | Alterna estado `aprobada` |
| `PUT` | `/api/resenas/admin/{id}/destacar` | `ResenaController` | `ROLE_ADMIN` | No | Alterna estado `destacada` |
| `DELETE`| `/api/resenas/admin/{id}` | `ResenaController` | `ROLE_ADMIN` | No | Borrado físico de reseña |
| `POST` | `/api/upload` | `FileUploadController`| `ROLE_ADMIN` | No | Valida tipos MIME (PNG, JPG, WEBP) |

---

### 4.2 Reglas de Negocio Críticas Implementadas
1. **Descuento Mayorista:**
   - Se activa automáticamente a partir de **3 unidades acumuladas** en el carrito (pueden ser de distintos modelos o talles). Si una prenda no tiene `precioMayorista` especificado, computa su `precioMinorista`.
   - **Invariante de Seguridad:** El backend recalcula todos los precios en `OrdenService.java` consultando directamente la base de datos MySQL; **nunca confía en los precios o subtotales calculados por el cliente**.
2. **Concurrencia en Descuento de Stock (`OrdenService`):**
   - Protegido mediante **Locking Pesimista** (`@Lock(LockModeType.PESSIMISTIC_WRITE)`) sobre la entidad `Producto` en MySQL 8.
   - Si dos clientas intentan comprar la última unidad del talle "M" al mismo milisegundo, la segunda transacción falla con `StockInsuficienteException` y revierte de forma atómica (`@Transactional`) sin dejar deducciones huérfanas.
3. **Restitución Automática de Stock en Cancelaciones:**
   - Cuando una orden pasa a `EstadoOrden.CANCELADA` desde un estado activo (`PENDIENTE`, `PAGADO`, `EN_PREPARACION`, `ENVIADO`), el sistema devuelve automáticamente las unidades a las variantes de cada prenda bajo lock pesimista.
   - **Idempotencia:** Si la orden ya estaba cancelada, no duplica la restitución. Si se reactiva de `CANCELADA` a un estado activo, vuelve a validar y descontar el stock.
4. **Política Sanitaria y Devoluciones:**
   - Las prendas íntimas (bombachas, conjuntos) **no tienen cambio ni devolución** por razones de higiene y salud pública (Ley 24.240 y estándares sanitarios de la industria). Esto se informa de forma visible en el Centro de Confianza, checkout y en la ficha de producto.
5. **Estandarización Horaria:**
   - Todas las marcas temporales (`fechaCreacion`, `fechaActualizacion`, códigos de tracking) utilizan de forma estricta la zona horaria `America/Argentina/San_Juan`.

---

## 5. Eje 4: Rendimiento, SEO, Open Graph y Optimización de Assets

### 5.1 Dependencias Externas (CDNs)
Todas las páginas cargan las siguientes librerías desde CDNs públicos:
- **Bootstrap 5.3.3:** `cdn.jsdelivr.net` (CSS y Bundle JS)
- **Google Fonts:** `fonts.googleapis.com` (*Cormorant Garamond* y *Plus Jakarta Sans*)
- **Font Awesome 6.5.2:** `cdnjs.cloudflare.com` (iconos)
- **SweetAlert2 11:** `cdn.jsdelivr.net` (modales y alertas)

> **Evaluación de Rendimiento:**
> - En conexiones móviles inestables (ej. 3G/4G en zonas periféricas de San Juan), la dependencia de 4 servidores CDN externos distintos incrementa el tiempo de resolución DNS inicial (*First Contentful Paint*).
> - Se sugiere para futuras optimizaciones evaluar el auto-hospedaje (*self-hosting*) de fuentes críticas y librerías livianas o agregar etiquetas `<link rel="preconnect">` completas en todas las páginas.

### 5.2 SEO y Open Graph Social Preview
- **`ProductoViewController.java`:** Implementa un generador de Social Preview dinámico del lado del servidor. Cuando un enlace `/producto/{id}` es compartido por WhatsApp, Facebook o Twitter, el backend intercepta la solicitud, busca el producto en base de datos y reemplaza en tiempo real los metatags entre `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->` en `producto.html`.
- **Miniaturas On-Demand (< 150 KB):** `FileStorageService.java` redimensiona y recomprime automáticamente las fotos a JPEG de 600x800 con calidad 0.82 y las cachea en disco local (`/opt/bella-afrodita/thumbnails/`), asegurando que WhatsApp cargue la miniatura de forma instantánea sin agotar los datos móviles de la usuaria.

---

## 6. Eje 5: Matriz de Hallazgos Clasificados por Criticidad

| ID | Criticidad | Eje | Descripción del Hallazgo | Ubicación en Código |
| :--- | :--- | :--- | :--- | :--- |
| **H-01** | **Medio** | Frontend / Limpieza | **Página huérfana y desactualizada `catalogo.html`:** Posee 372 líneas sin enlazar que confunden el mantenimiento y contienen código de carrito en desuso. | [`catalogo.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/catalogo.html) |
| **H-02** | **Bajo** | Frontend / Limpieza | **Hojas de estilo huérfanas `catalogo-conjuntos.css` y `styles.css`:** `catalogo-conjuntos.css` no se usa en ningún lado y `styles.css` es un wrapper de 1 línea hacia `index.css`. | [`catalogo-conjuntos.css`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/css/catalogo-conjuntos.css), [`styles.css`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/css/styles.css) |
| **H-03** | **Medio** | Mantenibilidad | **Duplicación masiva de modales y drawer:** `#modalGuiaMedidas`, `#modalCentroConfianza` y `#cart-drawer` están duplicados textualmente en `index.html`, `productos.html` y `producto.html`. | `index.html`, `productos.html`, `producto.html` |
| **H-04** | **Medio** | UX / Accesibilidad | **Falta de soporte hermético de Tema Oscuro (`data-theme`):** Todo el sistema asume tema claro; navegadores con forzado de modo oscuro desbalancean contrastes y modales. Múltiples colores hexadecimales hardcodeados en HTML y CSS. | `index.css`, `admin.html`, `login.html`, `ux-polish.css` |
| **H-05** | **Medio** | UX / Mobile | **Tablas de `admin.html` saturadas en viewports < 400px:** Las tablas de pedidos y productos exigen demasiado scroll lateral para llegar a las acciones clave en celulares. | [`admin.html`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/backend/src/main/resources/static/admin.html#L942-L1076) |
| **H-06** | **Bajo** | UX / Datos | **Email de administración visible como placeholder/default:** `login.html` (L-409), `login.js` (L-36) y `admin.html` (L-833) tienen hardcodeado `lopezandre26@gmail.com` en el cliente. Debería ser configurable o cargarse dinámicamente desde `/api/auth/me`. | `login.html`, `login.js`, `admin.html` |
| **H-07** | **Bajo** | Rendimiento | **Peticiones múltiples a CDNs externos sin fallback local:** Cuatro proveedores externos de scripts y fuentes aumentan la latencia en redes móviles lentas. | Todos los archivos HTML en `<head>` |

---

## 7. Plan de Acción y Hoja de Ruta de Próximas Specs (SDD)

```mermaid
flowchart TD
    Spec004["Spec 004: Limpieza de Huérfanos y Componentización de Modales"]
    Spec005["Spec 005: UX Mobile Backoffice & Hermetismo de Temas"]
    Spec006["Spec 006: Métricas Avanzadas, Exportación CSV y Notificaciones"]

    Spec004 -->|Base limpia| Spec005
    Spec005 -->|Experiencia optimizada| Spec006
```

### Propuesta 1: `specs/004-limpieza-huerfanos-y-modales/` (Mantenibilidad & Deuda Técnica)
- **Alcance:**
  1. Deprecar y eliminar con seguridad los archivos huérfanos `catalogo.html`, `catalogo-conjuntos.css` y `styles.css`.
  2. Implementar un mecanismo de inyección o partials dinámicos para `#modalGuiaMedidas`, `#modalCentroConfianza` y `#cart-drawer` en `ux-helpers.js` o script unificado, eliminando más de 400 líneas de HTML duplicado entre `index.html`, `productos.html` y `producto.html`.
  3. Desacoplar el email admin hardcodeado en `login.js` y `login.html`.

### Propuesta 2: `specs/005-ux-mobile-backoffice-y-temas/` (UX/UI & Accesibilidad)
- **Alcance:**
  1. Transformación de las filas de tablas de pedidos y productos en `admin.html` en tarjetas móviles verticales fluidas para pantallas `< 576px`.
  2. Implementación del estándar hermético `:root, [data-theme="light"]` y `[data-theme="dark"]` respetando la guía de estilo boutique de `AGENTS.md`, con sincronización anti-FOUC y `<meta name="color-scheme">`.

### Propuesta 3: `specs/006-panel-admin-metricas-export/` (Operación del Negocio)
- **Alcance:**
  1. Exportación de órdenes de venta a formato CSV / Excel para contabilidad y facturación.
  2. Filtro de pedidos por rango de fechas en San Juan (`America/Argentina/San_Juan`).
  3. Métricas de prendas más vendidas del mes para reposición de stock con proveedores.

---

## 8. Verificación y Conformidad Operativa
- **Suite de Tests:** 46/46 tests unitarios y de integración ejecutándose en verde sobre `bella_afrodita_test`.
- **Sintaxis JavaScript:** `node --check` validado con éxito sobre `script.js`, `producto.js`, `admin.js`, `login.js` y `ux-helpers.js`.
- **Regla de No Mutación:** Durante esta auditoría se ha respetado estrictamente la directiva de **cero modificaciones en código productivo o de estilos**, manteniendo el repositorio 100% íntegro y estable.
