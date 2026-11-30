# MEMORY.md — Memoria Técnica Viva de Mi Bella Afrodita

> Este archivo es la fuente de verdad resumida del estado del proyecto. Los agentes deben leerlo al iniciar tareas complejas y actualizarlo al cerrar cada spec o cambio arquitectónico relevante.

## 1. Identidad y Stack del Proyecto
- **Producto:** `Mi Bella Afrodita` (`TiendaBellaAfrodita`)
- **Propósito:** Tienda 100% online de lencería en San Juan, Argentina (venta minorista y mayorista a partir de 3 prendas), con catálogo público, ficha de producto con Social Previews (Open Graph), carrito y checkout integrado con WhatsApp y moto cadetería, reseñas moderadas y panel de administración.
- **Backend:** `Java 21 / Spring Boot 3.4.3 (Maven, Spring Web, Spring Data JPA / Hibernate 6.6, Spring Security, Bean Validation, Lombok)`
- **Frontend:** `HTML5, CSS3, Vanilla JavaScript (ES6+), Bootstrap 5.3, Font Awesome 6.5, SweetAlert2` (servido desde `backend/src/main/resources/static/`)
- **Base de Datos:** `MySQL 8 (bella_afrodita_db)`
- **Infraestructura / Hosting:** `VPS compartido de bajos recursos` (perfil `prod`: HikariCP máx. 3 conexiones, Tomcat máx. 20 hilos, JMX desactivado, GZIP, `Cache-Control` 30d/7d, assets en `/opt/bella-afrodita/*`, dominio `https://bellaafrodita.baezpos.com`)
- **Zona Horaria / Idioma UI:** `America/Argentina/San_Juan` / `es-AR`

## 2. Comandos Operativos
- **Build:** `mvn -f backend/pom.xml clean package -DskipTests`
- **Tests:** `mvn -f backend/pom.xml test` (suite actual: **34/34 tests en verde** en 8 clases de test contra MySQL 8 local)
- **Lint / Chequeo:** `mvn -f backend/pom.xml test-compile` + `node --check` sobre `backend/src/main/resources/static/js/*.js` (5/5 archivos JS sin errores de sintaxis)
- **Deploy:** `java -jar backend/target/TiendaBellaAfrodita-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod`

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
  - Páginas: `index.html`, `productos.html`, `producto.html`, `catalogo.html`, `login.html`, `admin.html`.
  - Scripts: `script.js`, `producto.js`, `admin.js`, `login.js`, `ux-helpers.js`.
  - Estilos: `index.css`, `producto.css`, `styles.css`, `catalogo-conjuntos.css`, `ux-polish.css` (siempre cargado último).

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

## 5. Reglas de Dominio Invariables
- **Precio Mayorista Automático:** Se activa al llevar `>= 3` unidades en el carrito; si un producto tiene `precioMayorista > 0`, se aplica ese importe; de lo contrario conserva `precioMinorista`.
- **Integridad de Precios y Stock:** El backend recalcula subtotales, descuentos y totales desde MySQL y descuenta stock por talle dentro de `@Transactional` bajo bloqueo pesimista (`findByIdForUpdate`); si el stock disponible es menor al solicitado lanza `StockInsuficienteException` provocando rollback total.
- **Concurrencia e Idempotencia de Inventario:**
  - Los ítems de compra y actualización se ordenan siempre por `productoId` ascendente para eliminar riesgo de deadlocks entre transacciones concurrentes.
  - Al cancelar una orden activa (`CANCELADO`), el stock de cada variante se restituye atómicamente. Si la orden ya estaba cancelada, no se duplica la restitución.
  - Al reactivar una orden cancelada, se valida disponibilidad física en tiempo real antes de descontar nuevamente el stock.
- **Logística 100% Online (San Juan):** Envío en moto en San Juan (`COSTO_SAN_JUAN = $2.500`), envío nacional (`COSTO_NACIONAL = $6.500`) o cotización manual desde admin (`cotizarEnvio`). Sin local físico / boutique presencial.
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

## 7. Aprendizajes y Errores a Evitar
- **Orden en `SecurityConfig`:** `/admin.html` y `/js/admin.js` deben declararse **antes** de `/js/**`, `RateLimitFilter` debe ir después de `CorsFilter` (con `FilterRegistrationBean.setEnabled(false)` para evitar doble registro), y los endpoints públicos deben permitir explícitamente `HttpMethod.HEAD`.
- **Variables de entorno obligatorias en producción (`/etc/systemd/system/bella-afrodita.service`):**
  - `SPRING_PROFILES_ACTIVE=prod`
  - `DB_URL` (ej. `jdbc:mysql://localhost:3306/bella_afrodita_db?useSSL=false&serverTimezone=America/Argentina/San_Juan`)
  - `DB_USER` y `DB_PASSWORD`
  - `ADMIN_EMAIL`, `ADMIN_PASSWORD` (no puede ser `123456789`) y opcional `ADMIN_NAME`
  - `CORS_ALLOWED_ORIGINS=https://bellaafrodita.baezpos.com`
  - `APP_BASE_URL=https://bellaafrodita.baezpos.com`
  - Opcionales de assets/rate limit: `UPLOAD_DIR`, `STATIC_IMAGES_DIR`, `THUMBNAILS_DIR`, `RATE_LIMIT_LOGIN_PER_MINUTE`, `RATE_LIMIT_CHECKOUT_PER_MINUTE`, `RATE_LIMIT_RESENAS_PER_MINUTE`.
- **Deuda técnica pendiente:**
  - No existe `src/test/resources/application.properties` ni base de test aislada: los tests `@SpringBootTest` corren actualmente contra la BD local `bella_afrodita_db`.
  - Si se agrega un segundo constructor en un `@Component` (como `RateLimitFilter` con `Clock` para tests), anotar explícitamente `@Autowired` en el constructor de Spring.
- **Tests en Windows / Maven:** Ejecutar con `mvn -f backend/pom.xml test` teniendo el servicio MySQL local activo en `127.0.0.1:3306`.

## 8. Próximos Pasos (Backlog Priorizado)
1. **Aislamiento de Suite de Tests y Cobertura de APIs (`003-aislamiento-tests-y-cobertura`):** Separar configuración/BD de tests (perfil `test`) para no tocar la BD de desarrollo y sumar tests de integración para `ResenaController`, `ProductoController` y `FileUploadController`.
