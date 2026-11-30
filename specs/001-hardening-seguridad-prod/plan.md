# Plan Técnico — Spec 001: Hardening de Seguridad y Configuración para Producción

## 1. Archivos a Crear o Modificar
| Archivo | Responsabilidad | RF Cubiertos |
|---|---|---|
| `backend/src/main/resources/application.properties` | Eliminar secretos hardcodeados, fijar `spring.profiles.default=dev`, importar opcionalmente `.env.local`, definir propiedades base (`app.cors.allowed-origins`, `app.admin.*`, `app.rate-limit.*`) y `America/Argentina/San_Juan`. | RF-01, RF-03, RF-07 |
| `backend/src/main/resources/application-dev.properties` | Fallbacks locales exclusivos del perfil `dev` para BD, admin maestro y CORS (`localhost:8080`, `127.0.0.1:8080`). | RF-01, RF-03 |
| `backend/src/main/resources/application-prod.properties` | Sin fallbacks de credenciales; CORS restringido a `https://bellaafrodita.baezpos.com`. | RF-01, RF-02, RF-03 |
| `backend/src/main/java/.../config/ProductionConfigValidator.java` | Validación fail-fast en `@PostConstruct` cuando perfil `prod` está activo (verifica variables críticas y bloquea CORS `*`). | RF-02 |
| `backend/src/main/java/.../config/DataInitializer.java` | Leer `app.admin.email`, `app.admin.password`, `app.admin.name` por `@Value` sin hardcodear credenciales; usar `ZoneId.of("America/Argentina/San_Juan")`. | RF-01, RF-07 |
| `backend/src/main/java/.../security/config/SecurityConfig.java` | Centralizar CORS con `app.cors.allowed-origins` y registrar `RateLimitFilter` en la cadena de seguridad. | RF-03, RF-04, RF-05, RF-06 |
| `backend/src/main/java/.../security/filter/RateLimitFilter.java` | Filtro HTTP liviano en memoria (`ConcurrentHashMap` + limpieza TTL por tamaño/intervalo) con inyección de `Clock` en `America/Argentina/San_Juan`, respuesta JSON `429` en `es-AR` y cabecera `Retry-After`. | RF-04, RF-05, RF-06, RF-07 |
| `AuthController.java`, `OrdenController.java`, `ProductoController.java`, `ResenaController.java`, `FileUploadController.java` | Remover `@CrossOrigin(origins = "*")` para delegar CORS 100% a `SecurityConfig`. | RF-03 |
| `Usuario.java`, `Orden.java` | Usar `ZoneId.of("America/Argentina/San_Juan")` en `@PrePersist`. | RF-07 |
| `backend/src/test/java/.../security/SecurityHardeningIntegrationTest.java` | Tests de integración de CORS (permitido vs bloqueado), Rate Limiting (`429` en login, checkout y reseñas), y pruebas unitarias de `ProductionConfigValidator` (fail-fast en `prod` y arranque válido con variables). | RF-01..RF-07 |

## 2. Funciones Puras y Reglas de Negocio
- `ProductionConfigValidator.validateProdConfiguration(...)`: función pura/testeable que valida credenciales obligatorias (`DB_URL`, `DB_USER`, `DB_PASSWORD`, `ADMIN_EMAIL`, `ADMIN_PASSWORD`) y lista de orígenes CORS (rechazando `*` o vacío), retornando o lanzando `IllegalStateException` detallada.
- `RateLimitFilter.resolveBucket(method, path)`: mapea `(POST, /api/auth/login)` -> `LOGIN (5/min)`, `(POST, /api/ordenes | /api/ordenes/checkout)` -> `CHECKOUT (10/min)`, `(POST, /api/resenas)` -> `RESENAS (5/min)`; el resto retorna `null` (sin rate limit).
- `RateLimitFilter.extractClientIp(request)`: prioriza el primer valor de `X-Forwarded-For` y hace fallback a `request.getRemoteAddr()`.
- Reloj inyectable (`Clock` en `ZoneId.of("America/Argentina/San_Juan")`) para timestamps de auditoría y cálculo determinista de ventanas TTL.

## 3. Flujo / Algoritmo Principal (Pseudocódigo)
```text
[Arranque]
1. Spring carga application.properties + perfil activo (dev por defecto, o prod).
2. Si perfil activo == prod:
   ProductionConfigValidator verifica DB_URL, DB_USER, DB_PASSWORD, ADMIN_EMAIL, ADMIN_PASSWORD y CORS != "*".
   Si falla -> lanza IllegalStateException y aborta arranque (fail-fast).
3. DataInitializer sincroniza admin maestro usando propiedades inyectadas y fecha en America/Argentina/San_Juan.

[Request HTTP]
1. CorsFilter evalúa origen contra app.cors.allowed-origins (sin wildcard en prod).
2. RateLimitFilter evalúa (method, URI):
   - Si no coincide con bucket protegido -> delega a filterChain.
   - Extrae clientIp y construye clave "BUCKET:IP".
   - Limpia entradas expiradas si pasaron >= 60s desde última purga o si el mapa supera el umbral máximo (ej. 5000 entradas).
   - Actualiza contador atómicamente para la ventana de 60s.
   - Si count > maxRequests -> registra warning con timestamp America/Argentina/San_Juan, responde 429 JSON en es-AR + Retry-After.
   - Si count <= maxRequests -> delega a filterChain.
```

## 4. Diseño de Interfaz y UX
- No se modifican pantallas HTML/CSS/JS en esta spec.
- Las respuestas `HTTP 429` entregan JSON estructurado (`error`, `mensaje`, `retryAfterSeconds`, `timestamp`) en español `es-AR` para que cualquier cliente web o móvil pueda mostrar un aviso claro sin romper el parseo JSON.

## 5. Decisiones Técnicas y Alternativas Descartadas
- **Decisión 1: `ConcurrentHashMap` con ventana fija de 60s + purga TTL perezosa y cota de entradas** — *Alternativa descartada:* Redis / Bucket4j externo (agrega dependencias y consumo de RAM innecesario para un VPS single-node de bajos recursos).
- **Decisión 2: `application-dev.properties` + `spring.profiles.default=dev` + `ProductionConfigValidator` fail-fast** — *Alternativa descartada:* Eliminar todo fallback en dev (rompería la ejecución local inmediata de `mvn test` sin configuración manual previa).
- **Decisión 3: Centralizar CORS en `SecurityConfig` eliminando `@CrossOrigin(origins = "*")`** — *Alternativa descartada:* Repetir `@CrossOrigin("${app.cors.allowed-origins}")` en cada controlador (propenso a inconsistencias y olvidos en nuevos controladores).

## 6. Estrategia de Verificación y Tests
- Tests de validación `fail-fast` en perfil `prod` (faltan variables -> excepción; todas presentes -> OK; CORS con `*` -> excepción).
- Tests de integración CORS con `MockMvc` (`Origin: https://sitio-malicioso.com` rechazado; origen permitido aceptado).
- Tests de integración Rate Limiting con `MockMvc` usando IPs aisladas por test (`X-Forwarded-For`) para verificar `429 Too Many Requests`, mensaje en `es-AR` y `Retry-After` en:
  - `POST /api/auth/login` (6to intento -> 429)
  - `POST /api/ordenes/checkout` (11mo intento -> 429)
  - `POST /api/resenas` (6to intento -> 429)
- Verificación completa con `mvn -f backend/pom.xml test`, `mvn -f backend/pom.xml test-compile` y `node --check` sobre todos los `.js` estáticos.
