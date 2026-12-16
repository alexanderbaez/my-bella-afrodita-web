# AGENTS.md — Guía Operativa y Guardarraíles de Ingeniería (Mi Bella Afrodita)

## 1. Stack y Estructura
- **Proyecto:** `Mi Bella Afrodita` (`TiendaBellaAfrodita`) — tienda online de lencería (venta minorista y mayorista) y **Espacio Natura** en San Juan, Argentina.
- **Arquitectura de Carpetas:** Monolito Spring Boot bajo `backend/`:
  - `backend/src/main/java/com/bellafrodita/TiendaBellaAfrodita/` organizado por dominio: `config`, `media`, `orden`, `producto`, `resena`, `security`, `usuario`.
  - `backend/src/main/resources/static/` contiene el frontend completo (`index.html`, `productos.html`, `producto.html`, `natura.html`, `login.html`, `admin.html`, `css/`, `js/`, `images/`).
  - `backend/src/test/java/com/bellafrodita/TiendaBellaAfrodita/` contiene la suite de tests de integración y controladores (JUnit 5 + Spring Boot Test + Spring Security Test).
- **Backend:** `Java 21 / Spring Boot 3.4.3 (Maven, Spring Web, Spring Data JPA / Hibernate, Spring Security, Bean Validation, Lombok)`
- **Frontend:** `HTML5, CSS3, Vanilla JavaScript (ES6+), Bootstrap 5.3, Font Awesome 6.5, SweetAlert2` (servido desde `backend/src/main/resources/static/`)
- **Base de Datos:** `MySQL 8 (bella_afrodita_db)` con columnas JSON para `imagenes` y `variantes` (stock numérico por talle) en `productos`.
- **Infraestructura Objetivo:** `VPS compartido de bajos recursos` (perfil `prod`: HikariCP máx. 3 conexiones, Tomcat máx. 20 hilos, JMX desactivado, GZIP habilitado, assets externos en `/opt/bella-afrodita/*`, dominio `https://bellaafrodita.baezpos.com`).

## 2. Comandos de Compilación, Lint y Tests
- **Compilar / Build:** `mvn -f backend/pom.xml clean package -DskipTests` (alternativa wrapper: `.\backend\mvnw.cmd -f backend\pom.xml clean package -DskipTests`)
- **Ejecutar suite de tests:** `mvn -f backend/pom.xml test` (requiere MySQL local activo en `127.0.0.1:3306/bella_afrodita_db`)
- **Chequeo estático / Lint:** `mvn -f backend/pom.xml test-compile` para Java y `node --check <archivo.js>` sobre `backend/src/main/resources/static/js/*.js` (no hay ESLint/Checkstyle configurado).
- **Despliegue (solo bajo autorización explícita):**
  - Automatizado en 1 comando desde Windows: `.\deploy.ps1 "mensaje de commit"` (copia local ignorada por Git creada a partir de `deploy.ps1.example`, que hace commit/push a `origin/main` y ejecuta `/var/www/TiendaBellaAfrodita/deploy.sh` en el VPS vía SSH).
  - **Recordatorio obligatorio antes de desplegar:** Si el cambio agrega columnas o modifica tipos en entidades JPA, ejecutar primero el script `ALTER TABLE` correspondiente en el MySQL de producción antes de lanzar `.\deploy.ps1`, ya que `prod` arranca con `spring.jpa.hibernate.ddl-auto=validate`.
  - Arranque manual del JAR: `java -jar backend/target/TiendaBellaAfrodita-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod` (con variables de entorno `DB_URL`, `DB_USER`, `DB_PASSWORD`, `APP_BASE_URL`, `UPLOAD_DIR`, `STATIC_IMAGES_DIR`, `THUMBNAILS_DIR`).

## 3. Convenciones de Código e Idioma
- **Modelo de Acceso (Single-Tenant con Roles — RBAC):** El proyecto es **single-tenant** (una única tienda). La seguridad se basa en autenticación por sesión HTTP (`DaoAuthenticationProvider` + `BCryptPasswordEncoder`) y roles (`ROLE_ADMIN`, `ROLE_CLIENTE`), siguiendo `.agents/skills/role-security/SKILL.md`. Todo endpoint de administración (`/api/admin/**`, `/api/productos` mutaciones, `/api/ordenes` listado/gestión, `/api/resenas/admin/**`, `/api/upload/**`, `/admin.html`, `/js/admin.js`) debe permanecer estrictamente protegido con `hasRole("ADMIN")`.
- **Idioma:**
  - En el código existente conviven convenciones Java en inglés para infraestructura/seguridad (`SecurityConfig`, `FileStorageService`, `LoginRequest`) y nombres de dominio en español (`Producto`, `Orden`, `Resena`, `Usuario`). Mantener consistencia con el paquete donde se trabaja; para nuevo código de infraestructura preferir inglés y para dominio respetar los nombres de entidades existentes.
  - Textos de interfaz, mensajes de negocio, copy de WhatsApp y errores visibles para el usuario en `es-AR` con tono claro, cuidado y consistente.
- **Concordancia Gramatical:** Distinguir estrictamente singular y plural en todos los textos dinámicos (`1 prenda` vs `N prendas`, `1 ítem` vs `N ítems`, `1 disponible` vs `N disponibles`).
- **Codificación UTF-8 Limpia:** Todos los archivos fuente deben guardarse en **UTF-8 sin BOM**. Cero tolerancia a secuencias de doble codificación (*Mojibake*).
- **Fechas y Zona Horaria:** Toda lógica temporal de negocio debe usar explícitamente `America/Argentina/San_Juan` y nunca depender del UTC implícito del navegador o del servidor sin conversión explícita.

## 4. Guardarraíles de UI/UX y Estética de Marca
- **Paleta y Tema Actual:** El sitio usa estética editorial de lencería en tema claro (`#FAF7F4`, `#6E182F`, `#C5A059`, `#1F1A1C`, tipografías *Cormorant Garamond* y *Plus Jakarta Sans*) y modo oscuro hermético (`#110E10`, `#1B1619`, `#E88B9A`, `#DFC08A`, `#F6EFEA`). `css/ux-polish.css` se carga siempre como último CSS en las vistas públicas.
- **Si se incorpora modo oscuro en el futuro (Hermetismo `data-theme`):**
  - Mantener dos bloques independientes y herméticos: `:root, [data-theme="light"]` y `[data-theme="dark"]`, sincronizando `<meta name="color-scheme">` y un script anti-FOUC en `<head>`.
- **Ergonomía Táctil y Responsividad Mobile-First:**
  - Objetivos táctiles mínimos de `42px`–`44px` en botones, chips de talle, inputs y switches (WCAG AA).
  - Cero desbordamiento horizontal (`overflow-x: hidden`) en viewports `360px`–`430px`.
  - Estados vacíos estandarizados con ícono funcional, título claro y CTA de recuperación.
  - En ficha de producto (`producto.html`), preservar `object-fit: contain` en el visor principal para no recortar prendas y mantener las etiquetas `<!-- METATAGS_PRODUCTO_START -->` / `<!-- METATAGS_PRODUCTO_END -->` intactas para el Social Preview de `ProductoViewController`.
- **Iconografía Sobria y Política de Marca:** Usar íconos funcionales (Font Awesome 6.5) acordes al dominio; respetar la política sanitaria vigente (prendas íntimas sin cambio) y evitar emojis duplicados o menciones incorrectas de local físico (tienda 100% online en San Juan).

## 5. Seguridad y Límites Operativos
- **Modo Plan Obligatorio:** Antes de implementar funcionalidades grandes, refactorizaciones multi-archivo o cambios en flujos de checkout/stock/seguridad, presentar un plan técnico y esperar aprobación.
- **Permitido siempre:** Leer archivos, ejecutar tests, crear tests unitarios/integración y corregir bugs acotados.
- **Preguntar antes:** Agregar dependencias nuevas en `backend/pom.xml`, modificar esquemas de base de datos o migraciones destructivas, alterar `SecurityConfig`/CORS o cambiar contratos públicos de API/DTOs.
- **Regla Obligatoria de Migraciones de Esquema en Producción:** En producción rige `spring.jpa.hibernate.ddl-auto=validate`, que valida el esquema durante la construcción de `EntityManagerFactory` ANTES de cualquier `CommandLineRunner`. Por ende, está estrictamente prohibido intentar ejecutar `ALTER TABLE` dentro de `DataInitializer` o código de arranque. Toda nueva columna o cambio de tipo en entidades JPA DEBE incluir su script SQL `ALTER TABLE` explícito en las notas de despliegue para ser ejecutado en el motor MySQL de producción previamente al reinicio del servicio.
- **Prohibido terminantemente:**
  - Hardcodear nuevos secretos, contraseñas, API keys o tokens en el repositorio (ver deuda técnica registrada en `MEMORY.md` respecto a credenciales dev/seeder).
  - Ejecutar borrados físicos masivos sin autorización explícita.
  - Desactivar validaciones de autorización (`hasRole("ADMIN")`), sanitización XSS en reseñas (`HtmlUtils.htmlEscape`) o recálculo de precios/stock del lado servidor en `OrdenService`.
  - Confiar en precios enviados por el frontend durante el checkout o abrir CORS `*` en producción sin revisión.
  - Modificar reglas de `SecurityConfig` rompiendo soporte `HEAD` en rutas públicas o anteponiendo `/js/**` antes de `/js/admin.js`.

## 6. Verificación Obligatoria Antes de Cerrar Cualquier Tarea
1. Ejecutar `mvn -f backend/pom.xml test-compile` y `node --check` sobre todos los archivos `.js` modificados.
2. Ejecutar `mvn -f backend/pom.xml test` y verificar que el **100% de la suite pase en verde**.
3. Confirmar que ningún endpoint administrativo pierda protección `ROLE_ADMIN` y que ninguna consulta nueva degrade el pool HikariCP (máx. 3 en prod).
4. Actualizar `MEMORY.md` y el estado de `specs/NNN-*/tasks.md` cuando corresponda.
