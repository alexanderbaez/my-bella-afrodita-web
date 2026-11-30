# Tasks — Spec 005 (`005-ux-mobile-backoffice-y-temas`)

- [x] **T-01:** Definir tokens semánticos herméticos `:root, [data-theme="light"]` y `[data-theme="dark"]` (incluyendo overrides de contraste AA para tienda, backoffice, login y SweetAlert2), reglas mobile-cards para tablas admin (`< 576px`) y ergonomía táctil `44x44px` en `css/ux-polish.css`. (RF-1, RF-2, RF-3)
- [x] **T-02:** Agregar `<meta name="color-scheme" content="light dark">`, script síncrono anti-FOUC en `<head>` y botón accesible Sol/Luna (`.btn-theme-toggle`) en `index.html`, `productos.html`, `producto.html`, `admin.html` y `login.html` (preservando `METATAGS_PRODUCTO_START/END` en `producto.html`). (RF-4, RF-5)
- [x] **T-03:** Implementar lógica de alternancia y sincronización de tema (`alternarTemaBoutique`) en `js/ux-helpers.js` y `js/admin.js`. (RF-4, RF-5)
- [x] **T-04:** Agregar IDs `#tabla-productos`, `#tabla-pedidos` y `#tabla-resenas` en `admin.html` y atributos `data-label` + clase `admin-empty-row` en las 3 funciones de renderizado de `js/admin.js`. (RF-1, RF-2)
- [x] **T-05:** Ejecutar validación completa (`node --check` en 5 archivos JS, `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`, verificación de contraste y cero desbordes) y actualizar `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
