# Spec 003 — Aislamiento de Entorno de Tests y Cobertura de APIs Críticas

Estado: implementada

## 1. Contexto y Objetivo
Actualmente la suite de integración de Spring Boot ejecuta sus pruebas sobre la misma base de datos local `bella_afrodita_db` utilizada para el desarrollo y sembrado de datos. Esto expone el entorno de desarrollo a modificaciones o limpiezas destructivas y carece de un archivo de propiedades de test aislado.
Asimismo, existen controladores esenciales (`ResenaController`, `ProductoController` y `FileUploadController`) que carecen de tests dedicados de integración para validar la sanitización XSS, moderación por roles, flujos CRUD administrativos y validación de tipos de archivo en subidas de medios.

El objetivo de esta spec es:
1. Aislar por completo la ejecución de tests apuntando automáticamente a `bella_afrodita_test` con creación automática de esquema (`ddl-auto=update`), preservando intacta `bella_afrodita_db`.
2. Proporcionar cobertura de integración integral sobre `ResenaController`, `ProductoController` y `FileUploadController`, garantizando la seguridad RBAC (`ROLE_ADMIN` vs público), la integridad de datos y la limpieza de archivos temporales.

## 2. Usuarios / Actores
- **Desarrollador / Agente:** Ejecuta `mvn test` con total seguridad de que la base productiva/desarrollo no es alterada.
- **Cliente:** Envía reseñas sanitizadas y consulta catálogo/reseñas públicas.
- **Administrador (`ROLE_ADMIN`):** Modera reseñas, muta catálogo y sube imágenes de prendas.

## 3. Historias de Usuario
- **HU-1:** Como desarrollador, quiero que la suite de tests se ejecute contra una base de datos de test dedicada (`bella_afrodita_test`) sin tocar jamás la base de desarrollo `bella_afrodita_db`.
- **HU-2:** Como usuario de la tienda, quiero enviar reseñas públicas que se guarden pendientes de moderación y con protección contra inyecciones XSS.
- **HU-3:** Como administrador, quiero gestionar el catálogo de productos (crear, editar, alternar stock/destacado, eliminar) con seguridad estricta y saber que usuarios anónimos son rechazados con 401.
- **HU-4:** Como administrador, quiero subir imágenes de prendas garantizando que solo extensiones de imagen permitidas (`.jpg`, `.png`, `.webp`) sean aceptadas y que scripts o ejecutables maliciosos sean bloqueados con HTTP 400.

## 4. Definiciones
- **`bella_afrodita_test`:** Base de datos MySQL 8 local creada y utilizada exclusivamente durante la fase `test` de Maven.
- **Sanitización XSS:** Escape de entidades HTML mediante `HtmlUtils.htmlEscape` antes de la persistencia de reseñas.
- **MockMultipartFile:** Implementación de Spring Test para simular subida de archivos HTTP en memoria.

## 5. Requisitos Funcionales (Formato EARS)
- **RF-01 (Aislamiento de Base de Datos de Test):** EL SISTEMA DEBE configurar `backend/src/test/resources/application.properties` con URL JDBC hacia `bella_afrodita_test?createDatabaseIfNotExist=true` y `spring.jpa.hibernate.ddl-auto=update`, garantizando que ninguna prueba altere `bella_afrodita_db`.
- **RF-02 (Aislamiento de Archivos de Test):** EL SISTEMA DEBE configurar rutas de almacenamiento para tests bajo `target/test-uploads` para no ensuciar las carpetas de subida reales.
- **RF-03 (Cobertura de Integración en Reseñas):** EL SISTEMA DEBE verificar mediante tests dedicados (`ResenaIntegrationTest`):
  * `POST /api/resenas`: creación pública con `aprobada=false`, `destacadaHome=false` y sanitización HTML de entradas.
  * `GET /api/resenas/destacadas`: lectura pública exclusiva de reseñas aprobadas y marcadas como destacadas.
  * `/api/resenas/admin/**`: rechazo anónimo con 401 y operaciones exitosas con `ROLE_ADMIN` (listado, toggle de aprobación, toggle de destacada y eliminación).
- **RF-04 (Cobertura de Integración en Productos):** EL SISTEMA DEBE verificar mediante tests dedicados (`ProductoIntegrationTest`):
  * `GET` y `HEAD /api/productos` (y `/destacados`): acceso público 200 OK.
  * Mutaciones (`POST`, `PUT`, `DELETE`, `PATCH /toggle-stock`, `PATCH /toggle-destacado`): rechazo con 401 ante peticiones anónimas y ejecución correcta ante `ROLE_ADMIN`.
- **RF-05 (Cobertura de Integración en Subida de Medios):** EL SISTEMA DEBE verificar mediante tests dedicados (`FileUploadIntegrationTest`):
  * `POST /api/upload`: rechazo con 401 ante anónimos.
  * Archivos vacíos o con extensiones prohibidas (`.exe`, `.php`, `.html`): rechazo con 400 Bad Request.
  * Archivo de imagen válido (`.jpg`, `.png`, `.webp`): almacenamiento exitoso con 200 OK retornando nombre único y URL pública, limpiando el archivo tras la prueba.

## 6. Requisitos No Funcionales
- **RNF-01 — Fidelidad Tecnológica:** El entorno de tests debe ejecutarse sobre el motor MySQL 8 real con soporte completo para columnas JSON y locking `SELECT ... FOR UPDATE`.
- **RNF-02 — Idempotencia y Limpieza:** Los tests deben limpiar los registros y archivos generados durante la prueba.
- **RNF-03 — Cero Regresiones:** El 100% de la suite de tests existente debe seguir pasando en verde.

## 7. Casos Límite
- La base de datos `bella_afrodita_test` no existe inicialmente: el parámetro `createDatabaseIfNotExist=true` de MySQL Connector/J debe crearla sin intervención manual.
- Intento de path traversal en subida de archivo (ej. `../../archivo.jpg`): `FileStorageService` debe sanitizar la ruta o rechazarla con seguridad.
- Reseña con caracteres HTML complejos (`<script>alert('xss')</script>`): se almacena escapada como `&lt;script&gt;...`.

## 8. Fuera de Alcance
- Migración a Testcontainers con Docker (se mantiene MySQL 8 nativo local para máxima velocidad y compatibilidad en entornos sin Docker daemon activo).

## 9. Criterios de Finalización
- `backend/src/test/resources/application.properties` creado y activo.
- Tests de integración de Reseñas, Productos y FileUpload implementados y pasando.
- Ejecución de `mvn -f backend/pom.xml test` 100% en verde apuntando a `bella_afrodita_test`.
- `node --check` sobre los 5 archivos JS estáticos sin errores.
- `MEMORY.md` y `tasks.md` actualizados.
