# Tasks — Spec 001: Hardening de Seguridad y Configuración para Producción

> Implementar siguiendo el plan aprobado y verificando con `mvn -f backend/pom.xml test` y `node --check`.

- [x] **T-01:** *(RF-01, RF-02, RF-07)* Externalizar credenciales de `application.properties`, `application-prod.properties` y `DataInitializer.java`; crear `application-dev.properties`, `ProductionConfigValidator` (fail-fast en `prod`) y estandarizar `ZoneId.of("America/Argentina/San_Juan")` en `DataInitializer`, `Usuario` y `Orden`.
  - **Hecho cuando:** No quedan contraseñas hardcodeadas en `application.properties` ni `DataInitializer.java`, perfil `prod` falla explícitamente si faltan variables críticas, y `mvn -f backend/pom.xml test-compile` compila limpio.
- [x] **T-02:** *(RF-03)* Centralizar CORS en `SecurityConfig` usando `app.cors.allowed-origins` (`https://bellaafrodita.baezpos.com` en `prod`) y eliminar `@CrossOrigin(origins = "*")` de los 5 controladores.
  - **Hecho cuando:** Ningún controlador declara `@CrossOrigin(origins = "*")` y `SecurityConfig` controla CORS por propiedad.
- [x] **T-03:** *(RF-04, RF-05, RF-06, RF-07, RNF-01)* Implementar `RateLimitFilter` liviano en memoria (`ConcurrentHashMap` con TTL y limpieza periódica) y registrarlo en `SecurityConfig` protegiendo login (5/min), checkout/órdenes (10/min) y reseñas (5/min) con respuesta `429` en `es-AR` y timestamp en `America/Argentina/San_Juan`.
  - **Hecho cuando:** El filtro bloquea con `429` y `Retry-After` al superar los límites sin afectar `GET`/`HEAD`/`OPTIONS`.
- [x] **T-04:** *(RF-01..RF-07, RNF-02)* Crear `SecurityHardeningIntegrationTest` cubriendo CORS, Rate Limiting (`429` en login/checkout/reseñas) y validación fail-fast / arranque con variables de entorno.
  - **Hecho cuando:** `mvn -f backend/pom.xml test` pasa 100% en verde (30/30 tests, 0 fallos) y `node --check` pasa en todos los `.js` estáticos.
- [x] **T-05:** *(Criterios de Finalización)* Actualizar `tasks.md` (todas las tareas `[x]`) y `MEMORY.md` (secciones 4, 6, 7 y 8) incluyendo las variables de entorno requeridas en producción.
  - **Hecho cuando:** Documentación sincronizada y lista para despliegue.
