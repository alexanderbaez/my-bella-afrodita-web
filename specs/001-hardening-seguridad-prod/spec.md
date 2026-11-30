# Spec 001 — Hardening de Seguridad y Configuración para Producción

Estado: implementada

## 1. Contexto y Objetivo
Actualmente el repositorio expone tres riesgos de seguridad para producción en un VPS compartido de bajos recursos:
1. Credenciales de base de datos y del administrador maestro hardcodeadas en configuración base e inicializador de datos.
2. Configuración de CORS permisiva (`*` con credenciales habilitadas) tanto en la configuración global de seguridad como en anotaciones por controlador.
3. Ausencia de protección contra ráfagas (fuerza bruta en login, spam de órdenes o reseñas) y fechas de auditoría/seguridad sin zona horaria explícita `America/Argentina/San_Juan`.

El objetivo de esta spec es endurecer la postura de seguridad para producción manteniendo intacta la experiencia local de desarrollo y el presupuesto mínimo de RAM/CPU del VPS.

## 2. Usuarios / Actores
- **Actor principal:** Administrador / Operador de despliegue (gestiona variables de entorno en VPS y panel administrativo).
- **Actor secundario:** Cliente anónimo de la tienda (navega catálogo, crea órdenes y envía reseñas).
- **Actor adversario:** Cliente externo no autorizado (orígenes cross-origin indebidos o scripts automatizados enviando ráfagas de peticiones).

## 3. Historias de Usuario
- **HU-1:** Como operador de producción, quiero que la aplicación lea credenciales de BD y admin desde variables de entorno y falle inmediatamente al arrancar si falta alguna en producción, para evitar desplegar con secretos vacíos o por defecto.
- **HU-2:** Como administrador de seguridad, quiero que los orígenes CORS permitidos se configuren centralmente por entorno y que producción acepte únicamente `https://bellaafrodita.baezpos.com`, para impedir llamadas cross-origin no autorizadas con sesión.
- **HU-3:** Como dueño de la tienda, quiero limitar automáticamente ráfagas por IP en login, checkout y reseñas sin agregar infraestructura externa (Redis), para prevenir fuerza bruta y spam sin consumir RAM extra en el VPS.
- **HU-4:** Como auditor técnico, quiero que los eventos y registros temporales de seguridad/auditoría usen explícitamente `America/Argentina/San_Juan`, para garantizar trazabilidad consistente.

## 4. Definiciones
- **Fail-fast en producción:** Interrupción inmediata del arranque de Spring Boot (lanzando excepción explícita) cuando el perfil `prod` está activo y falta alguna variable crítica o se detecta una configuración insegura.
- **Ventana deslizante / fija de Rate Limiting:** Ventana de 60 segundos por clave `(IP, grupo_endpoint)` almacenada en memoria con expiración TTL y limpieza periódica acotada.

## 5. Requisitos Funcionales (Formato EARS)
- **RF-01 (Externalización de secretos):** EL SISTEMA DEBE eliminar credenciales hardcodeadas de `application.properties` y `DataInitializer`, leyendo credenciales de base de datos (`DB_URL`, `DB_USER`, `DB_PASSWORD`) y administrador maestro (`ADMIN_EMAIL`, `ADMIN_PASSWORD`, `ADMIN_NAME`) desde variables de entorno, permitiendo fallbacks locales únicamente en el perfil `dev`.
- **RF-02 (Validación fail-fast en producción):** SI el perfil `prod` está activo y alguna variable crítica (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`) está ausente o vacía, o `app.cors.allowed-origins` contiene `*`, ENTONCES EL SISTEMA DEBE abortar el arranque con un mensaje de error claro indicando las variables faltantes o inválidas.
- **RF-03 (CORS centralizado y restringido):** EL SISTEMA DEBE eliminar `@CrossOrigin(origins = "*")` de los controladores y gobernar CORS exclusivamente mediante `app.cors.allowed-origins` en `SecurityConfig`, restringiendo el perfil `prod` a `https://bellaafrodita.baezpos.com` y bloqueando orígenes no autorizados (sin emitir `Access-Control-Allow-Origin` para orígenes rechazados).
- **RF-04 (Rate Limiting en Login):** CUANDO una misma IP supere 5 peticiones `POST` por minuto a `/api/auth/login`, EL SISTEMA DEBE responder `HTTP 429 Too Many Requests` con cuerpo JSON en `es-AR` e incluir cabecera `Retry-After`.
- **RF-05 (Rate Limiting en Checkout/Órdenes):** CUANDO una misma IP supere 10 peticiones `POST` por minuto en `/api/ordenes` o `/api/ordenes/checkout` (combinados), EL SISTEMA DEBE responder `HTTP 429 Too Many Requests` con cuerpo JSON en `es-AR` e incluir cabecera `Retry-After`.
- **RF-06 (Rate Limiting en Reseñas):** CUANDO una misma IP supere 5 peticiones `POST` por minuto a `/api/resenas`, EL SISTEMA DEBE responder `HTTP 429 Too Many Requests` con cuerpo JSON en `es-AR` e incluir cabecera `Retry-After`.
- **RF-07 (Estandarización horaria en seguridad/auditoría):** EL SISTEMA DEBE registrar timestamps de eventos de seguridad/rate limiting y creación de entidades de usuario/orden usando explícitamente `ZoneId.of("America/Argentina/San_Juan")` (y `serverTimezone=America/Argentina/San_Juan` en la URL JDBC).

## 6. Requisitos No Funcionales
- **RNF-01 — Eficiencia en VPS:** El rate limiter debe operar 100% en memoria con `ConcurrentHashMap` y expiración/limpieza periódica (sin Redis ni librerías externas), acotando el crecimiento de memoria ante IPs efímeras.
- **RNF-02 — Compatibilidad RBAC y rutas públicas:** Ninguna ruta pública (`GET`/`HEAD` de catálogo, estáticos, checkout bajo límite) ni ruta protegida (`ROLE_ADMIN`) debe cambiar su comportamiento de autorización esperado.
- **RNF-03 — Idioma y codificación:** Mensajes de error `429` y logs de validación en `es-AR`, UTF-8 sin BOM.

## 7. Casos Límite
- Peticiones detrás de reverse proxy (Nginx) con cabecera `X-Forwarded-For` (tomar la primera IP válida) vs conexión directa (`request.getRemoteAddr()`).
- Peticiones `OPTIONS` (CORS preflight) no deben consumir cuota del rate limiter.
- Rutas `GET`/`HEAD` sobre `/api/productos`, `/api/resenas/destacadas` o `/api/ordenes/tracking/**` no deben verse afectadas por el rate limiter de escritura.
- Expiración de ventana: al pasar 60 segundos, la IP vuelve a tener cuota completa y entradas vencidas se purgan de memoria.
- Arrancar en perfil `dev` (default) sin variables de entorno debe seguir funcionando localmente y pasar toda la suite existente.

## 8. Fuera de Alcance
- Rate limiting distribuido multi-nodo (Redis) — la app corre en un único VPS.
- Activación de protección CSRF por token en formularios (se mantiene el esquema de sesión actual).
- Aislamiento de base de datos de tests en perfil `test` separado (corresponde a Spec futura).

## 9. Criterios de Finalización
- Todos los RF (RF-01 a RF-07) cubiertos por tests automatizados y `mvn -f backend/pom.xml test` 100% en verde.
- `mvn -f backend/pom.xml test-compile` y `node --check` sobre todos los `.js` estáticos sin errores.
- `tasks.md` 100% completado y `MEMORY.md` actualizado con el resumen y variables de entorno de producción.
