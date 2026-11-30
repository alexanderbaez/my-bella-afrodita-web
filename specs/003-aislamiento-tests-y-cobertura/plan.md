# Plan Técnico — Spec 003: Aislamiento de Entorno de Tests y Cobertura de APIs Críticas

## 1. Archivos a Crear o Modificar
| Archivo | Responsabilidad | RF Cubiertos |
|---|---|---|
| `backend/src/test/resources/application.properties` | Configuración aislada de Spring Boot para pruebas: base de datos `bella_afrodita_test`, `ddl-auto=update`, directorios bajo `target/test-uploads`. | RF-01, RF-02 |
| `backend/src/test/java/.../resena/ResenaIntegrationTest.java` | Tests de integración de `ResenaController`: envío público sanitizado, lectura pública de destacadas y administración RBAC. | RF-03 |
| `backend/src/test/java/.../producto/controller/ProductoIntegrationTest.java` | Tests de integración de `ProductoController`: lectura pública GET/HEAD, rechazo de anónimos 401 en mutaciones y ciclo CRUD con `ROLE_ADMIN`. | RF-04 |
| `backend/src/test/java/.../media/FileUploadIntegrationTest.java` | Tests de integración de `FileUploadController`: rechazo 401 anónimo, rechazo 400 por archivo vacío/extensión prohibida y subida exitosa de imágenes. | RF-05 |
| `specs/003-aislamiento-tests-y-cobertura/tasks.md` | Lista de tareas de implementación y verificación de la spec. | Criterios de finalización |

## 2. Configuración del Entorno Aislado (`src/test/resources/application.properties`)
```properties
spring.application.name=TiendaBellaAfrodita-Test

# Conexión a Base de Datos de Test Aislada
spring.datasource.url=jdbc:mysql://localhost:3306/bella_afrodita_test?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Argentina/San_Juan
spring.datasource.username=${DB_USER:root}
spring.datasource.password=${DB_PASSWORD:38216639}
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

# JPA / Hibernate en Tests
spring.jpa.open-in-view=false
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=false

# Rutas temporales de archivos para tests
file.upload-dir=target/test-uploads
file.images-dir=target/test-images
file.thumbnails-dir=target/test-thumbnails

# Credenciales de Admin para Tests
app.admin.email=lopezandre26@gmail.com
app.admin.password=123456789
app.admin.name=Andrea López

# Orígenes CORS permitidos en tests
app.cors.allowed-origins=http://localhost:8080,http://127.0.0.1:8080
app.rate-limit.login-per-minute=100
app.rate-limit.checkout-per-minute=100
app.rate-limit.resenas-per-minute=100
```

## 3. Diseño de Tests de Integración
1. **`ResenaIntegrationTest`:**
   - `testCrearResenaPublicaSanitizada`: `POST /api/resenas` con `<script>alert('xss')</script>` en comentario -> 201 Created; verifica en BD que `comentario` contenga `&lt;script&gt;` y que `aprobada == false`.
   - `testListarResenasDestacadasPublico`: `GET /api/resenas/destacadas` -> 200 OK; solo incluye reseñas aprobadas y destacadas.
   - `testAdminEndpointsRequierenRolAdmin`: `GET /api/resenas/admin` y mutaciones devuelven 401 sin autenticación.
   - `testAdminModeracionResenas`: con `@WithMockUser(roles = "ADMIN")`, alterna aprobada, toggle destacada y eliminación con 200 OK.

2. **`ProductoIntegrationTest`:**
   - `testLecturaPublicaCatalogo`: `GET /api/productos`, `HEAD /api/productos`, `GET /api/productos/destacados` devuelven 200 OK a anónimos.
   - `testMutacionesRequierenAdmin`: `POST /api/productos`, `PUT /api/productos/1`, `DELETE /api/productos/1`, `PATCH /api/productos/1/toggle-stock` devuelven 401 a anónimos.
   - `testCrudCompletoAdmin`: con `@WithMockUser(roles = "ADMIN")`, crea producto, actualiza, conmuta stock y toggle destacado, y elimina.

3. **`FileUploadIntegrationTest`:**
   - `testUploadRequiereAdmin`: `POST /api/upload` sin credenciales devuelve 401.
   - `testUploadArchivoVacioRechazado`: con `@WithMockUser(roles = "ADMIN")` y `MockMultipartFile` vacío -> 400 Bad Request.
   - `testUploadExtensionProhibidaRechazado`: archivo `.php` o `.exe` -> 400 Bad Request.
   - `testUploadImagenValidaExitoso`: archivo `.jpg` o `.png` -> 200 OK con `filename`, `url` y archivo escrito en `target/test-uploads`.

## 4. Estrategia de Verificación y Criterios
- Ejecutar `mvn -f backend/pom.xml test` y comprobar en los logs que la conexión JDBC apunte a `bella_afrodita_test`.
- Verificar que la base `bella_afrodita_db` no sufra alteraciones de conteo ni modificaciones durante la ejecución.
- Validar sintaxis con `node --check` sobre todos los archivos `.js`.
