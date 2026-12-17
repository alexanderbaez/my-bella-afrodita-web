# MEMORY.md — Memoria Técnica Viva de Mi Bella Afrodita

> Este archivo es la fuente de verdad resumida del estado del proyecto. Los agentes deben leerlo al iniciar tareas complejas y actualizarlo al cerrar cada spec o cambio arquitectónico relevante.

## 1. Identidad y Stack del Proyecto
- **Producto:** `Lencería Mi Bella Afrodita` (`TiendaBellaAfrodita`) — marca exclusiva **"Lencería Mi Bella Afrodita"** / **"Mi Bella Afrodita"** (prohibido usar la palabra "boutique" en toda la tienda y documentación).
- **Propósito:** Tienda 100% online de lencería en San Juan, Argentina (venta minorista y mayorista a partir de 3 prendas), con catálogo público, ficha de producto con Social Previews (Open Graph), carrito y checkout integrado con WhatsApp y moto cadetería, reseñas moderadas y panel de administración.
- **Backend:** `Java 21 / Spring Boot 3.4.3 (Maven, Spring Web, Spring Data JPA / Hibernate 6.6, Spring Security, Bean Validation, Lombok)`
- **Frontend:** `HTML5, CSS3, Vanilla JavaScript (ES6+), Bootstrap 5.3, Font Awesome 6.5, SweetAlert2` (servido desde `backend/src/main/resources/static/`)
- **Base de Datos:** `MySQL 8 (bella_afrodita_db)`
- **Infraestructura / Hosting:** `VPS compartido de bajos recursos` (perfil `prod`: HikariCP máx. 3 conexiones, Tomcat máx. 20 hilos, JMX desactivado, GZIP, `Cache-Control` 30d/7d, assets en `/opt/bella-afrodita/*`, dominio `https://bellaafrodita.baezpos.com`)
- **Zona Horaria / Idioma UI:** `America/Argentina/San_Juan` / `es-AR`

## 2. Comandos Operativos
- **Build:** `mvn -f backend/pom.xml clean package -DskipTests`
- **Tests:** `mvn -f backend/pom.xml test` (suite actual: **52/52 tests en verde** en 12 clases de test ejecutadas de forma 100% aislada contra MySQL 8 en `bella_afrodita_test`)
- **Lint / Chequeo:** `mvn -f backend/pom.xml test-compile` + `node --check` sobre `backend/src/main/resources/static/js/*.js` (6/6 archivos JS sin errores de sintaxis)
- **Deploy:** `.\deploy.ps1 "mensaje de commit"` (script local Windows ignorado por Git a partir de `deploy.ps1.example`; realiza `git push origin main` y ejecuta `deploy.sh` en el VPS vía SSH sin detener `bella-afrodita` si falla `git pull` o el build). **Importante:** si la Spec incluye cambios en columnas/tipos de entidades JPA, ejecutar primero el `ALTER TABLE` en el MySQL de producción antes de desplegar (`ddl-auto=validate`). Arranque systemd: `java -jar /opt/bella-afrodita/app.jar --spring.profiles.active=prod`.

## 3. Arquitectura y Módulos en Producción
- **Módulo Core / Seguridad (`security`, `usuario`, `config`):**
  - Proyecto **single-tenant** con autenticación por sesión HTTP (`SessionCreationPolicy.IF_REQUIRED`), `DaoAuthenticationProvider` + `BCryptPasswordEncoder` y `httpBasic` habilitado.
  - Endpoints `/api/auth/login`, `/api/auth/status`, `/api/auth/me`, `/api/auth/verify`, `/api/auth/logout`.
  - Roles: `ROLE_ADMIN` y `ROLE_CLIENTE` (clientes de compra operan de forma anónima).
  - `DataInitializer` siembra el usuario administrador maestro, migra variantes JSON desde tablas históricas y carga catálogo inicial (`productos_reales.json`) y reseñas verificadas si la BD está vacía.
  - `WebMvcConfig` sirve `/uploads/**`, `/images/**`, `/thumbnails/**` (caché 30 días) y `/assets/**`, `/css/**`, `/js/**` (caché 7 días).
- **Módulo Catálogo y Ficha de Producto (`producto`, `media`):**
  - Entidad `Producto` (`productos`) con `precioMinorista`, `precioMayorista`, `destacadoInicio`, `etiqueta`, y columnas JSON `imagenes` (`List<String>`) y `variantes` (`List<ProductoVarianteDto>` con `talle`, `stock`, `sku`).
  - `ProductoController` (`/api/productos`): lectura pública (`GET`/`HEAD`) y CRUD + toggles de stock/destacado protegidos con `ROLE_ADMIN`.
  - `ProductoViewController` (`/producto.html`, `/producto/{id}`): precarga el template en memoria e inyecta metatags Open Graph / Twitter Cards entre `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->`, con generación bajo demanda y caché en disco de thumbnails JPEG (< 150 KB, máx. 800px).
  - `FileUploadController` / `FileStorageService` (`/api/upload`): subida de imágenes protegida con `ROLE_ADMIN` (límite 15 MB por archivo, 30 MB por request).
- **Módulo Órdenes y Checkout (`orden`):**
  - Entidades `Orden` (`ordenes`) y `OrdenItem` (`orden_items`), enums `EstadoOrden`, `MetodoPago`, `TipoEntrega`.
  - `OrdenController` (`/api/ordenes`): creación pública (`POST /api/ordenes/checkout` o `/api/ordenes`), seguimiento público (`GET /api/ordenes/tracking/{codigo}` y `/seguimiento/{codigo}`), y gestión administrativa (`GET`, `PATCH /{id}/estado`, `PATCH /{id}/cotizar-envio`) protegida con `ROLE_ADMIN`.
  - `OrdenService`: calcula precios en servidor, aplica tarifa mayorista automática a partir de 3 prendas, descuenta stock por variante atómicamente, genera código `BA-<timestamp>-<rand>` y arma el enlace oficial de WhatsApp (`wa.me/5492646121771`).
- **Módulo Reseñas (`resena`):**
  - Entidad `Resena` (`resenas`) con moderación previa (`aprobada=false`, `destacadaHome=false`) y sanitización XSS mediante `HtmlUtils.htmlEscape`.
  - `ResenaController`: envío público (`POST /api/resenas`), lectura pública de destacadas (`GET`/`HEAD /api/resenas/destacadas`) y moderación administrativa (`/api/resenas/admin/**`).
- **Frontend Estático (`backend/src/main/resources/static/`):**
  - Páginas activas: `index.html`, `productos.html`, `producto.html`, `natura.html`, `login.html`, `admin.html` (todas con `<meta name="color-scheme" content="light dark">` y script síncrono anti-FOUC en `<head>`).
  - Scripts: `ux-helpers.js` (inyección compartida de `#cart-drawer`, `#modalGuiaMedidas`, `#modalCentroConfianza` + toggle de tema `alternarTemaTienda`), `script.js` (catálogo lencería, carrito unificado Lencería + Espacio Natura, descubrimiento Natura en portada), `natura.js` (catálogo dedicado Espacio Natura con filtros, búsqueda, orden y detalle rápido), `producto.js`, `admin.js` (tablas con `data-label`, pestaña dedicada `Espacio Natura`, toggle de tema, filtros por fecha en `America/Argentina/San_Juan`, exportación contable CSV client-side y ranking Top 5 prendas), `login.js`.
  - Estilos: `index.css`, `producto.css`, `ux-polish.css` (siempre cargado último; contiene bloques herméticos `:root, [data-theme="light"]` / `[data-theme="dark"]`, tarjetas móviles `< 576px` del backoffice y ergonomía táctil `44x44px`).

## 4. Historial de Specs Implementadas
- **Baseline Pre-SDD (2026-11-29):** Arquitectura de agentes inicializada sobre el repositorio productivo con 23 tests en verde (`AdminAuthMasterIntegrationTest`, `InventarioYOrdenIntegrationTest`, `OrdenSecurityIntegrationTest`, `ProductoViewControllerTest`, `PublicRoutesSecurityTest`, `TiendaBellaAfroditaApplicationTests`).
- **Spec 001 — `001-hardening-seguridad-prod` (2026-11-30, Implementada):**
  - Gobernanza: skill `.agents/skills/multitenant-security/` renombrada a `.agents/skills/role-security/` enfocada en RBAC (`ROLE_ADMIN` vs rutas públicas).
  - Secretos externalizados de `application.properties` y `DataInitializer.java` (fallbacks locales aislados en `application-dev.properties`, validación fail-fast en `ProductionConfigValidator` para perfil `prod`).
  - CORS centralizado en `SecurityConfig` vía `app.cors.allowed-origins` (eliminados todos los `@CrossOrigin(origins = "*")`; `prod` restringido a `https://bellaafrodita.baezpos.com`).
  - `RateLimitFilter` liviano en memoria (`ConcurrentHashMap` con TTL y purga periódica) protegiendo `POST /api/auth/login` (5/min), `POST /api/ordenes` y `/api/ordenes/checkout` (10/min combinados) y `POST /api/resenas` (5/min) con `HTTP 429` en `es-AR` y cabecera `Retry-After`.
  - Estandarización horaria con `ZoneId.of("America/Argentina/San_Juan")` en `RateLimitFilter`, `ProductionConfigValidator`, `DataInitializer`, `Usuario` y `Orden`.
  - Suite ampliada a **30/30 tests en verde** con `SecurityHardeningIntegrationTest`.
- **Spec 002 — `002-concurrencia-stock-cancelaciones` (2026-11-30, Implementada):**
  - Concurrencia segura: `ProductoRepository.findByIdForUpdate` con `@Lock(LockModeType.PESSIMISTIC_WRITE)` sobre la fila del producto en MySQL InnoDB para evitar sobreventa en checkout simultáneo.
  - Prevención de deadlocks: ordenamiento determinista de ítems por `productoId` ascendente previo a la adquisición de bloqueos pesimistas en `crearOrden`, `restituirStock` y `descontarStock`.
  - Reversión transaccional total: ante stock insuficiente en cualquier ítem, se dispara `StockInsuficienteException` y rollback completo en `@Transactional`.
  - Ciclo de cancelaciones e idempotencia: al pasar a `EstadoOrden.CANCELADO` se restituyen atómicamente las unidades al stock por talle y se reevalúa `tieneStockGeneral()`. Re-cancelar de forma consecutiva es estrictamente idempotente.
  - Reactivación controlada: reactivar una orden cancelada hacia un estado activo revalida y descuenta stock; si no hay disponibilidad, rechaza la reactivación con `StockInsuficienteException`.
  - Trazabilidad y auditoría: `Orden.preUpdate()` y `OrdenResponse.fechaActualizacion` sincronizados en `ZoneId.of("America/Argentina/San_Juan")`.
  - Suite ampliada a **34/34 tests en verde** con `InventarioConcurrenciaIntegrationTest`.
- **Spec 003 — `003-aislamiento-tests-y-cobertura` (2026-11-30, Implementada):**
  - Aislamiento total de entorno de tests: configurado `backend/src/test/resources/application.properties` conectando a `bella_afrodita_test?createDatabaseIfNotExist=true` con `ddl-auto=update` y carpetas temporales bajo `target/test-uploads`, garantizando que ninguna prueba altere `bella_afrodita_db`.
  - Cobertura completa de Reseñas (`ResenaIntegrationTest`): envío público sanitizado XSS (`HtmlUtils.htmlEscape`), listado público exclusivo de reseñas aprobadas y destacadas, y moderación RBAC completa con `ROLE_ADMIN` (listado, toggle aprobada/destacada y eliminación).
  - Cobertura completa de Productos (`ProductoIntegrationTest`): lectura pública GET/HEAD de catálogo y productos destacados, rechazo 401 a anónimos en mutaciones, y ciclo CRUD completo + toggles con `ROLE_ADMIN`. Marcados `stockTotal` y `talles` con `access = JsonProperty.Access.READ_ONLY` para compatibilidad limpia con deserialización de payloads.
  - Cobertura completa de Medios (`FileUploadIntegrationTest`): rechazo 401 ante anónimos, rechazo 400 por archivo vacío o extensiones no permitidas (`.exe`, `.php`, `.html`), y subida exitosa individual y múltiple de imágenes válidas (`.jpg`, `.png`, `.webp`) con limpieza automática tras la prueba.
  - Corrección de regla arquitectónica de esquemas: removidos `ALTER TABLE` redundantes de `DataInitializer.java` y establecida la política innegociable de migraciones previas para producción (`ddl-auto=validate`).
  - Suite final ampliada a **46/46 tests en verde**.
- **Spec 004 — `004-limpieza-huerfanos-y-modales` (2026-11-30, Implementada):**
  - Eliminación de activos huérfanos verificados (H-01 y H-02): removidos `catalogo.html` (372 líneas), `css/catalogo-conjuntos.css` (67 líneas) y `css/styles.css` (1 línea).
  - Componentización de modales y drawer (H-03): extraídos `#cart-drawer-overlay` / `#cart-drawer`, `#modalGuiaMedidas` y `#modalCentroConfianza` a `inyectarComponentesCompartidos()` en `js/ux-helpers.js` con ejecución idempotente antes de `script.js` y `producto.js`. Eliminados los bloques duplicados en `index.html`, `productos.html` y `producto.html` preservando marcadores Open Graph (`METATAGS_PRODUCTO_START/END`) y textos legales sanitarios.
  - Desacoplamiento de credenciales visuales en cliente (H-06): removido el literal `lopezandre26@gmail.com` de `login.html` (`admin@ejemplo.com`), `login.js`, `admin.html` (`Administrador`, poblado dinámicamente por `/api/auth/me`) y `script.js` (fallback `Administrador`).
  - Validación completa: `node --check` 5/5 archivos JS sin errores y **46/46 tests en verde** contra `bella_afrodita_test`.
- **Spec 005 — `005-ux-mobile-backoffice-y-temas` (2026-11-30, Implementada):**
  - Backoffice Mobile-First (H-05): agregados IDs `#tabla-productos`, `#tabla-pedidos` y `#tabla-resenas` en `admin.html`, atributos `data-label` + clase `admin-empty-row` en `admin.js`, y transformación responsive en tarjetas verticales apiladas (`< 576px`) en `ux-polish.css` con controles interactivos `>= 44px` y cero scroll horizontal forzado.
  - Ergonomía táctil en tienda pública: chips de talle en `#drawer-filtro-talles-container` y botón limpiar búsqueda `.btn-clear-clean` garantizados en `44x44px` en `< 576px`.
  - Sistema hermético de temas `light` / `dark` (H-04): definidos `:root, [data-theme="light"]` y `[data-theme="dark"]` (`#121011`, `#1C181A`, `#F5EFEA`, `#E88796`, `#D4587A`, `#D8B982`, WCAG AA >= 4.5:1) en `ux-polish.css` sincronizados con SweetAlert2; agregados `<meta name="color-scheme" content="light dark">` y script síncrono anti-FOUC (`ba_theme`) en las 5 vistas HTML (preservando `METATAGS_PRODUCTO_START/END` en `producto.html`), más botón Sol/Luna `.btn-theme-toggle` (`44x44px`) en header público y navbar admin.
  - Validación completa: `node --check` 5/5 JS sin errores y **46/46 tests en verde** contra `bella_afrodita_test`.
- **Spec 006 — `006-panel-admin-metricas-export` (2026-11-30, Implementada):**
  - Filtros de fecha en `America/Argentina/San_Juan`: selectores "Desde"/"Hasta" y atajos rápidos ("Hoy", "Últimos 7 días", "Este mes", "Todo") en `#seccion-pedidos` de `admin.html`/`admin.js` usando `Intl.DateTimeFormat` sin `toISOString()`, recalculando dinámicamente las 4 métricas superiores (excluyendo `CANCELADO` de Facturado Real).
  - Exportación contable CSV 100% client-side (`exportarPedidosCsv`): descarga `ventas-bella-afrodita-YYYY-MM-DD.csv` con BOM UTF-8 (`\uFEFF`), delimitador `;`, protección contra CSV Formula Injection y las 12 columnas obligatorias sin impacto de RAM en el VPS.
  - Ranking "Top 5 Prendas Más Vendidas" (`#panel-top-prendas`): agrupa unidades, ingresos y talles más demandados sobre órdenes activas del período filtrado, con soporte mobile-first y temas `light`/`dark`.
  - Validación completa: `node --check` 5/5 JS sin errores y **46/46 tests en verde** contra `bella_afrodita_test`.
- **Spec 007 — `007-rediseno-editorial-lenceria` (2026-11-30, Implementada):**
  - Skill de diseño creada en `.agents/skills/frontend-lenceria-ux` (`SKILL.md` en la carpeta de skill de diseño frontend) codificando identidad editorial de lencería, proporción 3:4, WCAG AA, mobile-first (`360px`–`414px`) y hermetismo `light`/`dark`.
  - Paleta editorial refinada en `ux-polish.css`: marfil cálido `#FAF7F4` + borgoña profundo `#6E182F` + champagne `#C5A059` (`light`) y terciopelo oscuro `#110E10` + rosa empolvado `#E88B9A` + champagne `#DFC08A` + marfil suave `#F6EFEA` (`dark`), con contraste >= 4.5:1.
  - Tarjetas de producto (`script.js` + `ux-polish.css`): proporción `3 / 4` (`object-fit: cover; object-position: center top;`), barra translúcida de talles sobre la foto, precio minorista protagonista y precio mayorista claro debajo.
  - Portada (`index.html`), ficha (`producto.js`), `login.html` y `admin.html`: reemplazo de emojis por iconos FA 6.5 sobrios, sello discreto de Garantía Sanitaria/Higiene en ficha de producto enlazado a `abrirCentroConfianza('higiene')`, toggle de tema en `login.html` y armonización de acentos del backoffice.
  - Validación completa: `node --check` 5/5 JS sin errores, marcadores Open Graph intactos y **46/46 tests en verde** contra `bella_afrodita_test`.
- **Spec 008 — `008-rediseno-visual-mobile-first` (2026-11-30, Implementada):**
  - Regla de marca aplicada al 100%: erradicada la palabra `"boutique"` en todos los HTML, CSS, JS, títulos, metadatos, `AGENTS.md`, `MEMORY.md` y skill de diseño; identidad unificada como **"Lencería Mi Bella Afrodita"**.
  - Logo y portada: nitidez mejorada del logo en header/footer (`light` y `dark`), eliminado el logo gigante fantasma (`.manifesto-emblem`) entre reseñas y "Nuestra Esencia".
  - Hero, Trust Bar y Colecciones mobile-first: botón WhatsApp glass translúcido (sin verde `#198754`), Hero `< 768px` ajustado a `62vh–70vh`, Trust Bar sin cortes (3 columnas desktop / tarjetas compactas móvil) y carrusel horizontal táctil `scroll-snap` (~1.6 tarjetas) en "Colecciones Esenciales".
  - Tarjetas 2 columnas en móvil (`< 576px`), etiqueta sutil `Destacado`, precio `"Llevando 3+: $X c/u"` y CTA táctil *"Elegir talle"* (`>= 40px`) sin circulito flotante sobre la foto.
  - Reseñas con estrellas oro champagne (`var(--gold-champagne)`), sello verificado sutil, carrusel táctil `scroll-snap` en móvil, footer compacto y botón flotante WhatsApp de `48px`.
  - Validación completa: `node --check` 5/5 JS sin errores, 0 ocurrencias de `"boutique"` en `static/`, marcadores Open Graph intactos y **46/46 tests en verde**.
- **Spec 009 — `009-rediseno-estructural-portada` (2026-11-30, Implementada):**
  - Reconstrucción estructural completa de `index.html` con clases desacopladas `ba-*` en `ux-polish.css` (inspiración Lounge / Intimissimi / Caro Cuore):
    * Nuevo logotipo tipográfico editorial (`MI BELLA AFRODITA` en *Cormorant Garamond* + `LENCERÍA · SAN JUAN` en *Plus Jakarta Sans*) unificado en header y footer de `index.html`, `productos.html` y `producto.html`, reemplazando el isotipo circular lavado.
    * Nuevo Hero Split 2 columnas (`ba-hero`) reemplazando el antiguo banner oscuro centrado: copy editorial a la izquierda con CTA borgoña *"Ver Colección"* + enlace *"Precios Mayoristas x3"*, y foto vertical `4:5` con tarjeta flotante sutil a la derecha.
    * Cinta de confianza contenida (`ba-trust-strip`, `overflow: hidden`, `z-index: 1`) sin solapamientos al scrollear.
    * Lookbook de 5 categorías homogéneas (`Conjuntos`, `Bombachas`, `Masculino`, `Medias`, `Ver Todo`) en 5 columnas desktop / carrusel `scroll-snap` móvil.
    * Tarjetas de producto limpias sin bordes ni sombras pesadas, zoom suave en hover, `3+ prendas: $X c/u`, CTA *"Elegir talle"* y 2 columnas con `gap: 12px` en `< 576px`.
    * Nueva sección `#beneficio-mayorista` explicando en 3 pasos el descuento automático desde 3 prendas surtidas, y footer compacto limpio.
  - Validación completa: `node --check` 5/5 JS sin errores, 0 ocurrencias de `"boutique"` en `static/`, marcadores Open Graph intactos y **46/46 tests en verde**.
- **Spec 010 — `010-portada-interactiva-lookbook` (2026-11-30, Implementada):**
  - Showcase interactivo de 3 escenas en el Hero (`index.html` + `script.js` + `ux-polish.css`): *Encaje & Seducción*, *Confort Segunda Piel* y *Esenciales & Detalles*, conectados a `/api/productos` con fallback instantáneo local, selector de 3 píldoras (`#ba-hero-tabs`), indicadores de progreso (`#ba-hero-dots`), controles prev/next y gesto táctil *swipe* izquierda/derecha.
  - Hotspots "Comprá el Look" (`.ba-hotspot-pin` `44x44px` pulsantes) con tarjeta flotante *glassmorphism* (`.ba-hotspot-card`) en `mouseenter` (escritorio) o `click`/`tap` (móvil/PC), mostrando miniatura, nombre real, precio minorista, `3+ prendas: $X c/u` y botón directo a `producto.html?id={id}`, cerrando al hacer clic fuera o presionar `Escape`.
  - Micro-interacción magnética 3D sutil (`max 4deg`) + reflejo de luz radial GPU-accelerated en puntero fino (`(hover: hover) and (pointer: fine)`) respetando `prefers-reduced-motion`.
  - Validación completa: 0 dependencias nuevas, `node --check` 5/5 JS sin errores, 0 `"boutique"` en `static/` y **46/46 tests en verde**.
- **Spec 011 — `011-ambient-spotlight-portada` (2026-11-30, Implementada):**
  - Aura luminosa continua `.ba-hero-ambient` en toda la sección `.ba-hero` con variables `--cursor-x`, `--cursor-y`, `--cursor-opacity` interpoladas (*lerp*) vía `requestAnimationFrame` en paleta editorial doble champagne/borgoña (`light` y `dark`).
  - Constelación minimalista de micro-destellos en `<canvas id="ba-hero-constellation">` (`pointer-events: none`, `z-index: 0`, contenido en `z-index: 1`) con deriva lenta en reposo y micro-atracción elástica + halo de brillo al acercar el cursor.
  - Reflejo radial reactivo al puntero en píldoras `#ba-hero-tabs .ba-hero-tab` y botón secundario `.ba-link-secondary`.
  - Eficiencia y accesibilidad: tracking activo solo en `(hover: hover) and (pointer: fine)`, pausa automática del loop al salir del viewport vía `IntersectionObserver` y frame estático si `prefers-reduced-motion: reduce` está activo.
  - Validación completa: 0 dependencias nuevas, `node --check` 5/5 JS sin errores, 0 `"boutique"` en `static/` y **46/46 tests en verde**.
- **Spec 012 — `012-espacio-natura` (2026-12-16, Implementada):**
  - Modelo de datos y migración SQL: agregados `seccion` (`VARCHAR(20) NOT NULL DEFAULT 'LENCERIA'`, valores `LENCERIA` / `NATURA`) y `descuentoPorcentaje` (`INT NOT NULL DEFAULT 0`, rango `0..90`) + `@JsonProperty(READ_ONLY) calcularPrecioFinal()` en `Producto.java`, junto al script idempotente `specs/012-espacio-natura/migration.sql` para producción (`ddl-auto=validate`).
  - Aislamiento de catálogos y precios independientes: `GET /api/productos` y `/destacados` filtran por `LENCERIA` por defecto y soportan `?seccion=NATURA` (+ `&categoria=`). En `OrdenService` y carrito unificado (`script.js`), las unidades `NATURA` **nunca** suman para el umbral mayorista x3 de lencería ni usan `precioMayorista`; aplican su precio regular o `% OFF` promocional (reflejado en el ítem y en el resumen de WhatsApp).
  - Panel Admin independiente (`admin.html` + `admin.js`): pestaña separada **`Espacio Natura`** (`#seccion-natura`, `#tabla-natura`, `#modalNatura`) con CRUD completo, carga de fotos, categorías cerradas (`Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`), selector de `% OFF` con vista previa del precio final y soporte mobile-first en tarjetas `< 576px`.
  - Tienda pública (`natura.html`, `js/natura.js`, `index.html`, `css/ux-polish.css`): enlace `ESPACIO NATURA` en todos los headers públicos, catálogo editorial con acento botánico/champagne (`light`/`dark`), sección *"Completá tu ritual • Espacio Natura"* en portada y bolsa unificada.
  - Validación completa: `node --check` 6/6 archivos JS sin errores, 0 `"boutique"` en `static/`, marcadores Open Graph intactos y **50/50 tests en verde** con `EspacioNaturaIntegrationTest`.
- **Spec 013 — `013-natura-ux-identidad` (2026-12-16, Implementada):**
  - Píldora editorial destacada `.ba-nav-natura-pill` con ícono botánico, tonos oliva/salvia + terracota/champagne y micro-brillo en hover en `index.html`, `productos.html`, `producto.html`, `natura.html` y menú móvil colapsado (`light`/`dark`).
  - Tarjeta dedicada `#ba-hero-natura-card` integrada en composición dual junto al lookbook `#ba-hero-stage` dentro de `#ba-hero-section` en `index.html` (al lado en desktop `>= 992px`, visible al instante debajo en móvil `360px–767px` sin tapar la modelo).
  - Rediseño editorial completo de `natura.html` y `natura.js`: Hero botánico inmersivo (`.ba-natura-hero-stage`) con SVG foliar + aura cálida reactiva al cursor (`.ba-natura-ambient`), 4 tarjetas visuales de universos Natura (`Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`) con contadores dinámicos interactivos, estado vacío editorial con CTA principal a WhatsApp y tarjetas de producto Natura con badge `% OFF` terracota y CTA `"Agregar a mi bolsa"`.
  - Unificación estricta de `<footer class="footer-lenceria ba-footer">` y `.whatsapp-flotante` en las 4 vistas públicas (`index.html`, `productos.html`, `producto.html`, `natura.html`).
  - Validación completa: `node --check` 6/6 JS sin errores, 0 `"boutique"` en `static/`, marcadores Open Graph intactos y **50/50 tests en verde**.
- **Spec 014 — `014-logo-natura-impacto` (2026-12-17, Implementada):**
  - Identidad visual cálida Natura (`#FF6B00` → `#E45700` / `#EA6A1F` → `#D95814`) en `ux-polish.css` (`light` y `dark`) reemplazando el verde apagado anterior en `#ba-hero-natura-card`, `.ba-nav-natura-pill` y `natura.html`.
  - Logo completo de Natura (`/images/logo-natura.jpg`, `object-fit: contain`, integrado sin bordes bruscos sobre `#FF6B00`) en `#ba-hero-natura-card` de `index.html` (bloque naranja cálido + `"Consultora • Promos % OFF"` + `"Perfumería, cremas y cuidado diario"` + `"EXPLORAR NATURA →"`, composición dual desktop y horizontal compacta en móvil) y en `.ba-natura-hero-stage` de `natura.html` (*"Perfumería, cremas, maquillaje y cuidado diario • Stock en San Juan"*).
  - Respaldo `onerror` limpio (muestra wordmark tipográfico `natura` sin ícono roto si la imagen falta) y servicio unificado `/images/**` en `WebMvcConfig.java` (`file.images-dir` + `classpath:/static/images/` con caché 30 días) y `SecurityConfig.java` (`permitAll()` en GET/HEAD).
  - Validación completa: 0 referencias a rutas obsoletas, `node --check` 6/6 JS sin errores, 0 `"boutique"` en `static/`, marcadores Open Graph intactos y **50/50 tests en verde**.
- **Spec 015 — `015-natura-redesign-editorial` (2026-12-17, Implementada):**
  - Hero compacto en 2 columnas en `natura.html` (`.ba-natura-hero-editorial`): izquierda con logo `/images/logo-natura.jpg`, badge `"ESPACIO NATURA"`, titular breve y beneficios en 1 línea (`Stock en San Juan • Mismo envío con Lencería`); derecha con tarjeta cálida `#natura-hero-spotlight` que muestra preview del producto destacado cuando hay stock.
  - Eliminada duplicación de categorías (`#natura-universos-grid` removido) dejando una única barra unificada (`.ba-natura-toolbar-unified`) con píldoras deslizables + contadores discretos + buscador y selector de orden en 1 línea (desktop).
  - Cards de cosmética en `natura.js` y `ux-polish.css`: lienzo claro `#FBF8F5` permanente incluso en `[data-theme="dark"]` con `object-fit: contain`, micro-etiqueta de categoría, nombre 2 líneas, precio tachado + final + pill `-X% OFF` inline y botón outline `"Agregar a mi bolsa"` con relleno suave en hover.
  - Estado vacío editorial liviano (`.ba-natura-empty-lite`, sin bordes punteados ni cajas sobredimensionadas) con CTA directo a WhatsApp.
  - Validación completa: `node --check` 6/6 JS sin errores, 0 `"boutique"` en `static/`, header/footer/WhatsApp intactos y **50/50 tests en verde**.
- **Spec 016 — `016-mobile-first-polish` (2026-12-17, Implementada):**
  - Header móvil (`< 768px`) compactado en 1 sola fila (`~54–62px`) sin salto a segunda línea en `360px–414px`, y textos cortos exclusivos móvil (`d-sm-none`) en `.promo-announcement-bar` de las 4 vistas públicas evitando truncados.
  - Hero mobile-first en `index.html`: `H1` compacto (`clamp`, máx. 2 líneas), subtítulo 1 línea (`"Minorista y mayorista desde 3 prendas surtidas."`), CTA `"Ver Colección →"` + `"Mayorista x3"` en una sola fila y `#ba-hero-tabs` en carrusel horizontal deslizable (1 línea), priorizando la foto de la modelo y `#ba-hero-natura-card` en el primer pantallazo (`384x830`).
  - Compactación vertical en móvil: `.ba-trust-strip` convertido en carrusel `scroll-snap`, `.ba-wholesale-band` (`01`, `02`, `03`) en filas horizontales densas legibles en `< 1` pantalla, `overflow-x: hidden` verificado y botón WhatsApp (`44px`) con margen inferior limpio en footer sin tapar cards.
  - Validación completa: desktop (`>= 992px`) intacto, `node --check` 6/6 JS sin errores, 0 `"boutique"` en `static/`, Open Graph intactos y **50/50 tests en verde**.
- **Spec 017 — `017-audit-seguridad-y-performance` (2026-12-17, Implementada):**
  - Seguridad Backend (`SecurityConfig.java`): eliminado el comodín `POST /api/ordenes/**` de `permitAll()` (solo `/api/ordenes/checkout` y `/api/ordenes` son públicos) y agregadas cabeceras HTTP explícitas (`X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: strict-origin-when-cross-origin`).
  - Hardening de Uploads (`FileStorageService.java` y `FileUploadController.java`): validación de tipo MIME real (`image/jpeg`, `image/png`, `image/webp`), límite explícito `15 MB`, validación de nombre no nulo/sin `..`, UUID + verificación de path traversal, y eliminación de fuga de `ex.getMessage()` en HTTP 500.
  - Mitigación XSS Frontend (`script.js` y `producto.js`): agregado `escapeHtml()` centralizado y sanitizadas todas las interpolaciones dinámicas en `innerHTML` (catálogo, destacados, carrito desde `localStorage`, reseñas, hotspots, ficha y cross-sell).
  - Optimización VPS (`application-prod.properties` + bloque Nginx en `specs/017-audit-seguridad-y-performance/plan.md`): `hikari.maximum-pool-size=5`, `minimum-idle=2`, `server.tomcat.threads.max=25`, `server.compression.enabled=true` y `server.servlet.session.cookie.secure=true`.
  - Suite ampliada a **52/52 tests en verde** (nuevos tests de regresión para cabeceras HTTP de seguridad, bloqueo de `POST /api/ordenes/**` arbitrario y rechazo de MIME spoofing).

## 5. Reglas de Dominio Invariables
- **Precio Mayorista Automático (Solo Lencería):** Se activa al llevar `>= 3` unidades de `seccion = 'LENCERIA'` en el carrito; los ítems de `Espacio Natura` (`NATURA`) no suman para este umbral ni usan `precioMayorista`, aplicando su precio regular o `descuentoPorcentaje` (`% OFF`).
- **Integridad de Precios y Stock:** El backend recalcula subtotales, descuentos y totales desde MySQL y descuenta stock por talle dentro de `@Transactional` bajo bloqueo pesimista (`findByIdForUpdate`); si el stock disponible es menor al solicitado lanza `StockInsuficienteException` provocando rollback total.
- **Concurrencia e Idempotencia de Inventario:**
  - Los ítems de compra y actualización se ordenan siempre por `productoId` ascendente para eliminar riesgo de deadlocks entre transacciones concurrentes.
  - Al cancelar una orden activa (`CANCELADO`), el stock de cada variante se restituye atómicamente. Si la orden ya estaba cancelada, no se duplica la restitución.
  - Al reactivar una orden cancelada, se valida disponibilidad física en tiempo real antes de descontar nuevamente el stock.
- **Logística 100% Online (San Juan):** Envío en moto en San Juan (`COSTO_SAN_JUAN = $2.500`), envío nacional (`COSTO_NACIONAL = $6.500`) o cotización manual desde admin (`cotizarEnvio`). Sin local físico presencial.
- **Política Sanitaria:** Prendas íntimas sin cambio (homologada en copy y modales).
- **Moderación de Reseñas:** Toda reseña pública ingresa con `aprobada=false` y `destacadaHome=false`; al desaprobarse se quita automáticamente de portada.

## 6. Decisiones Técnicas (y por qué)
- **Variantes e Imágenes en columnas JSON de `productos`:** Se aplanaron en JSON dentro de la tabla `productos` en lugar de tablas relacionales separadas para minimizar JOINs, consultas N+1 y consumo de memoria/conexiones en VPS compartido.
- **Open Graph inyectado desde Spring Controller (`ProductoViewController`):** Se precarga `producto.html` en memoria y se reemplazan metatags server-side en vez de agregar SSR/Thymeleaf o un framework JS pesado, permitiendo previews enriquecidos en WhatsApp con consumo mínimo de RAM.
- **`spring.jpa.open-in-view=false` + HikariCP reducido (5 dev / 3 prod):** Libera conexiones MySQL de inmediato tras cerrar transacciones y evita saturar un VPS de bajos recursos.
- **Exclusión de `static/images/**` en el JAR (`pom.xml`):** Mantiene liviano el paquete desplegable sirviendo imágenes desde disco externo en producción (`/opt/bella-afrodita/images`).
- **Rate Limiting en memoria (`ConcurrentHashMap` + purga TTL perezosa):** Se descartó Redis/Bucket4j para evitar consumo adicional de RAM y servicios extra en VPS single-node; `RateLimitFilter` se registra únicamente dentro de `SecurityFilterChain` (deshabilitando auto-registro de servlet vía `FilterRegistrationBean`) inmediatamente después de `CorsFilter`.
- **Perfiles `dev` vs `prod` con `ProductionConfigValidator` fail-fast:** Se separó `application-dev.properties` (fallbacks locales para desarrollo/tests) de `application-prod.properties` (cero credenciales embebidas), validando obligatoriamente en arranque de `prod` que existan `DB_URL`, `DB_USER`, `DB_PASSWORD`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` y `CORS_ALLOWED_ORIGINS` sin `*`.
- **Locking pesimista (`PESSIMISTIC_WRITE`) vs optimista (`@Version`):** Para variantes de productos embebidas en columnas JSON con alta contención en promociones y últimas unidades, el bloqueo pesimista en MySQL InnoDB (`SELECT ... FOR UPDATE`) garantiza consistencia estricta en ráfagas sin sobrecargar el pool HikariCP con bucles de reintentos por `OptimisticLockException`.
- **Orden determinista de locks por `productoId` ascendente:** Previene interbloqueos cruzados (deadlocks en MySQL) cuando dos clientes compran simultáneamente múltiples productos en orden inverso.
- **Tematización hermética centralizada en `ux-polish.css` + script síncrono anti-FOUC:** Al cargarse `ux-polish.css` siempre al final en las 5 vistas, gobernar `:root, [data-theme="light"]` y `[data-theme="dark"]` desde una sola capa junto a `localStorage('ba_theme')` evita duplicación CSS, previene destellos blancos (FOUC) y sincroniza automáticamente modales de SweetAlert2 sin librerías extra.

## 7. Aprendizajes y Errores a Evitar
- **Orden en `SecurityConfig`:** `/admin.html` y `/js/admin.js` deben declararse **antes** de `/js/**`, `RateLimitFilter` debe ir después de `CorsFilter` (con `FilterRegistrationBean.setEnabled(false)` para evitar doble registro), y los endpoints públicos deben permitir explícitamente `HttpMethod.HEAD`.
- **Regla Crítica de Esquema JPA en Producción (`ddl-auto=validate`):**
  - Hibernate valida el esquema en el arranque al construir `EntityManagerFactory`, ANTES de que se ejecute cualquier bean como `DataInitializer`.
  - Cero comandos `ALTER TABLE` en el código de la aplicación. Toda nueva columna o cambio de esquema requiere su script SQL explícito en las notas de despliegue para ejecutar en MySQL previo al reinicio del servicio `prod`.
  - **Scripts requeridos para producción al desplegar versión actual:**
    ```sql
    ALTER TABLE ordenes MODIFY COLUMN tipo_entrega VARCHAR(50) NOT NULL;
    UPDATE ordenes SET tipo_entrega = 'ENVIO_MOTO_SAN_JUAN' WHERE tipo_entrega = 'ENVIO_SAN_JUAN';
    ALTER TABLE ordenes ADD COLUMN fecha_actualizacion DATETIME NULL;
    -- Spec 012 (Espacio Natura): ejecutar specs/012-espacio-natura/migration.sql antes de reiniciar prod
    ALTER TABLE productos ADD COLUMN seccion VARCHAR(20) NOT NULL DEFAULT 'LENCERIA';
    ALTER TABLE productos ADD COLUMN descuento_porcentaje INT NOT NULL DEFAULT 0;
    ```
- **Variables de entorno obligatorias en producción (`/etc/systemd/system/bella-afrodita.service`):**
  - `SPRING_PROFILES_ACTIVE=prod`
  - `DB_URL` (ej. `jdbc:mysql://localhost:3306/bella_afrodita_db?useSSL=false&serverTimezone=America/Argentina/San_Juan`)
  - `DB_USER` y `DB_PASSWORD`
  - `ADMIN_EMAIL`, `ADMIN_PASSWORD` (no puede ser `123456789`) y opcional `ADMIN_NAME`
  - `CORS_ALLOWED_ORIGINS=https://bellaafrodita.baezpos.com`
  - `APP_BASE_URL=https://bellaafrodita.baezpos.com`
  - Opcionales de assets/rate limit: `UPLOAD_DIR`, `STATIC_IMAGES_DIR`, `THUMBNAILS_DIR`, `RATE_LIMIT_LOGIN_PER_MINUTE`, `RATE_LIMIT_CHECKOUT_PER_MINUTE`, `RATE_LIMIT_RESENAS_PER_MINUTE`.
- **Deuda técnica resuelta:**
  - Aislamiento de base de datos de tests completado en Spec 003 (`bella_afrodita_test`).
  - Secretos externalizados y fail-fast en producción completado en Spec 001.
  - Concurrencia de inventario y cancelaciones completado en Spec 002.
- **Deuda técnica pendiente:**
  - Si se agrega un segundo constructor en un `@Component` (como `RateLimitFilter` con `Clock` para tests), anotar explícitamente `@Autowired` en el constructor de Spring.
- **Tests en Windows / Maven:** Ejecutar con `mvn -f backend/pom.xml test` teniendo el servicio MySQL local activo en `127.0.0.1:3306` (se crea y usa automáticamente `bella_afrodita_test`).

## 8. Auditoría Integral del Sistema y Mapa Funcional (2026-11-30)
- **Documento Maestro:** [`docs/AUDITORIA_COMPLETA.md`](file:///c:/PROGRAMACION/PROYECTOS/TiendaBellaAfrodita/TiendaBellaAfrodita/docs/AUDITORIA_COMPLETA.md)
- **Inventario Funcional y de Pantallas:**
  - `index.html`: Portada editorial, barra rotativa, grilla rápida de categorías, destacados, testimonios y modales de compra/confianza.
  - `productos.html`: Catálogo de producción principal, filtros reactivos por categoría y talle, buscador instantáneo, ordenamiento y drawer lateral.
  - `producto.html`: Ficha permalink de prenda con inyección Open Graph de servidor (`ProductoViewController`), selector de talles obligatorio, stock dinámico en tiempo real y micro-tarjeta mayorista.
  - `login.html`: Acceso privado exclusivo para administradores (`ROLE_ADMIN`).
  - `admin.html`: Backoffice SPA con 3 pestañas (Catálogo y Productos, Gestión de Pedidos y Cotizaciones, y Moderación de Reseñas).
- **Activos Huérfanos y Deuda Técnica Detectada:**
  - ~~`catalogo.html`, `catalogo-conjuntos.css`, `styles.css`~~ — **Resuelto en Spec 004.**
  - ~~Duplicación de modales (`#modalGuiaMedidas`, `#modalCentroConfianza`, `#cart-drawer`)~~ — **Resuelto en Spec 004** (inyectados desde `js/ux-helpers.js`).
  - ~~Email admin hardcodeado en vistas/scripts~~ — **Resuelto en Spec 004.**
  - ~~Falta de hermetismo `data-theme="dark"` y tablas de backoffice en móviles `< 400px`~~ — **Resuelto en Spec 005.**
- **Hoja de Ruta de Próximas Specs (SDD):**
  1. ~~`specs/004-limpieza-huerfanos-y-modales/`~~ *(Implementada 2026-11-30)*.
  2. ~~`specs/005-ux-mobile-backoffice-y-temas/`~~ *(Implementada 2026-11-30)*.
  3. ~~`specs/006-panel-admin-metricas-export/`~~ *(Implementada 2026-11-30)*.

## 9. Próximos Pasos (Backlog Priorizado)
1. **Specs 001 a 017 implementadas y validadas en verde (52/52 tests):** seguridad, concurrencia de stock, aislamiento de tests, limpieza de huérfanos/modales, UX mobile backoffice & temas, métricas/CSV, rediseño editorial, identidad mobile-first, reconstrucción estructural de portada, lookbook interactivo, aura luminosa ambiental, **Espacio Natura** (catálogo, identidad cálida con logo y rediseño cosmética), pulido mobile-first y auditoría AppSec/XSS/VPS en **Lencería Mi Bella Afrodita**.
2. **Próximas iniciativas opcionales de negocio:** Integración de pasarela de pagos (Mercado Pago Checkout Pro / Webhook) o auto-hospedaje de fuentes críticas.
