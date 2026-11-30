# Tasks — Spec 003: Aislamiento de Entorno de Tests y Cobertura de APIs Críticas

> Implementar siguiendo el plan técnico y verificando con `mvn -f backend/pom.xml test` y `node --check`.

- [x] **T-01:** *(RF-01, RF-02)* Crear `backend/src/test/resources/application.properties` con base `bella_afrodita_test?createDatabaseIfNotExist=true` y carpetas temporales bajo `target/test-uploads`.
  - **Hecho cuando:** `mvn -f backend/pom.xml test-compile` compila limpio y los tests cargan la configuración aislada de test (`[TiendaBellaAfrodita-Test]`).
- [x] **T-02:** *(RF-03)* Crear `ResenaIntegrationTest` cubriendo envío público sanitizado XSS, listado de destacadas y moderación/eliminación protegida con `ROLE_ADMIN`.
  - **Hecho cuando:** Todos los tests de `ResenaIntegrationTest` pasan en verde.
- [x] **T-03:** *(RF-04)* Crear `ProductoIntegrationTest` cubriendo lectura pública GET/HEAD, rechazo de mutaciones anónimas con 401 y ciclo completo CRUD + toggles con `ROLE_ADMIN`.
  - **Hecho cuando:** Todos los tests de `ProductoIntegrationTest` pasan en verde.
- [x] **T-04:** *(RF-05)* Crear `FileUploadIntegrationTest` cubriendo protección RBAC 401, rechazo de archivos vacíos o extensiones prohibidas (.exe, .php) y subida exitosa de imágenes válidas (.jpg/.png).
  - **Hecho cuando:** Todos los tests de `FileUploadIntegrationTest` pasan en verde.
- [x] **T-05:** *(Criterios de Finalización)* Ejecutar suite completa `mvn -f backend/pom.xml test` contra `bella_afrodita_test` (100% en verde, 0 fallos), verificar sintaxis JS con `node --check`, marcar tareas `[x]` y actualizar `MEMORY.md`.
  - **Hecho cuando:** 100% tests pasando (46/46 en verde) y documentación sincronizada.
