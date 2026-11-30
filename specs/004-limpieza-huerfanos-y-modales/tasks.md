# Tasks — Spec 004 (`004-limpieza-huerfanos-y-modales`)

- [x] **T-01:** Eliminar activos huérfanos verificados (`catalogo.html`, `css/catalogo-conjuntos.css`, `css/styles.css`). (RF-1)
- [x] **T-02:** Implementar renderizador compartido e idempotente `inyectarComponentesCompartidos()` en `js/ux-helpers.js` para `#cart-drawer`, `#modalGuiaMedidas` y `#modalCentroConfianza`. (RF-2, RF-3)
- [x] **T-03:** Eliminar bloques duplicados de `#cart-drawer`, `#modalGuiaMedidas` y `#modalCentroConfianza` en `index.html`, `productos.html` y `producto.html`, preservando marcadores Open Graph en `producto.html`. (RF-3)
- [x] **T-04:** Desacoplar correo hardcodeado `lopezandre26@gmail.com` en `login.html`, `login.js`, `admin.html` y `script.js`. (RF-4)
- [x] **T-05:** Ejecutar validación completa (`node --check`, búsquedas de verificación, `mvn -f backend/pom.xml test` 46/46 en verde, `git status`) y actualizar `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
