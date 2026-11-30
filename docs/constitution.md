# Constitución de Mi Bella Afrodita
Principios innegociables. Toda spec, plan, tarea e intervención de agentes debe cumplirlos estrictamente.

---

### 1. Simplicidad, Estabilidad del Stack y Eficiencia en VPS
- **Stack Oficial:** `Java 21 + Spring Boot 3.4.3 (Web, Data JPA, Security, Validation) + MySQL 8 + HTML5/CSS3/Vanilla JS + Bootstrap 5.3`.
- Prohibido introducir frameworks frontend paralelos (React/Vue/Angular), librerías pesadas o dependencias innecesarias sin justificación técnica aprobada en `plan.md`.
- Toda funcionalidad debe respetar el presupuesto de recursos de producción (`VPS compartido de bajos recursos`: HikariCP máx. 3 conexiones, `spring.jpa.open-in-view=false`, Tomcat máx. 20 hilos, assets servidos con caché y thumbnails ligeros).

### 2. La Spec Manda (Spec-Driven Development)
- Ninguna funcionalidad relevante se implementa sin especificación previa en `specs/NNN-nombre/`.
- Ante cualquier ambigüedad funcional o regla de negocio no definida, el agente detiene la implementación, consulta y documenta la decisión en `spec.md` antes de modificar código.

### 3. Seguridad, Autorización y Reglas de Integridad Comercial
- **Control de Acceso (Single-Tenant por Roles):** Todo recurso o endpoint administrativo (`/admin.html`, `/js/admin.js`, `/api/admin/**`, mutaciones de productos, gestión de órdenes, moderación de reseñas y subida de archivos) debe exigir estrictamente `ROLE_ADMIN`.
- **Integridad de Precios y Stock en Servidor:** El checkout (`OrdenService`) debe calcular siempre precios minoristas/mayoristas (`>= 3 prendas`), totales y descuento atómico de stock por talle exclusivamente desde MySQL, jamás confiando en importes del cliente.
- **Sanitización y Mínimo Privilegio:** Toda entrada pública (reseñas, checkout, seguimiento) debe validarse con Bean Validation y sanitizarse contra XSS (`HtmlUtils.htmlEscape` cuando corresponda). Cero nuevas credenciales hardcodeadas en el repositorio.

### 4. Consistencia Visual, Accesibilidad y SEO Social
- Diseño responsivo mobile-first (`360px` a desktop) con objetivos táctiles `>= 44px`, cero scroll horizontal y contraste WCAG AA.
- Preservar la identidad editorial de marca (`Mi Bella Afrodita`, tienda 100% online en San Juan, política sanitaria sin cambio en prendas íntimas) y los marcadores Open Graph (`METATAGS_PRODUCTO_START/END`) para Social Previews en WhatsApp y redes.
- Si se implementa modo oscuro, debe gobernarse herméticamente por `data-theme="dark"` / `data-theme="light"` sin colisiones con el sistema operativo.

### 5. Codificación, Idioma y Fechas
- Archivos en UTF-8 sin BOM, cero caracteres corruptos (*Mojibake*).
- Interfaz, mensajes de error y textos de WhatsApp en `es-AR` con concordancia singular/plural estricta y formato monetario argentino (`$ 15.000`).
- Zona horaria oficial de negocio: `America/Argentina/San_Juan`.

### 6. Tests como Puerta Infranqueable
- Ninguna tarea se considera terminada si `mvn -f backend/pom.xml test`, `mvn -f backend/pom.xml test-compile` o `node --check` sobre los `.js` modificados falla.
- Toda nueva funcionalidad o corrección de bug crítico (especialmente en stock, checkout, seguridad o Social Previews) debe incorporar su test automatizado de regresión.
