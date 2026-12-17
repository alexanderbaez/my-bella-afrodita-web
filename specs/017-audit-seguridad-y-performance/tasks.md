# Tasks — Spec 017 (`017-audit-seguridad-y-performance`)

- [x] **T-01:** Endurecer `SecurityConfig.java` (remover comodín `POST /api/ordenes/**` y agregar cabeceras HTTP `nosniff`, `frameOptions=DENY`, `referrerPolicy=strict-origin-when-cross-origin`). (RF-1)
- [x] **T-02:** Endurecer `FileStorageService.java` (validación MIME real, tamaño máximo 15 MB, filename no nulo, UUID + path traversal) y `FileUploadController.java` (sin fuga de `ex.getMessage()` en 500). (RF-2)
- [x] **T-03:** Agregar `escapeHtml()` y sanitizar interpolaciones dinámicas en `innerHTML` en `js/script.js` y `js/producto.js`. (RF-3)
- [x] **T-04:** Ajustar `application-prod.properties` (`hikari.maximum-pool-size=5`, `minimum-idle=2`, `server.tomcat.threads.max=25`, `server.compression.enabled=true`, `cookie.secure=true`). (RF-4)
- [x] **T-05:** Agregar tests de regresión en `SecurityHardeningIntegrationTest` y `FileUploadIntegrationTest`, ejecutar `node --check` (6/6 JS), correr `mvn -f backend/pom.xml test` (100% en verde) y actualizar `tasks.md` y `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
