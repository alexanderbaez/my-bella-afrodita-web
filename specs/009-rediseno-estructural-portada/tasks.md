# Tasks — Spec 009 (`009-rediseno-estructural-portada`)

- [x] **T-01:** Reconstruir estructuralmente `index.html` con logotipo tipográfico `MI BELLA AFRODITA / LENCERÍA · SAN JUAN`, Hero Split 2 columnas, cinta de confianza contenida (`ba-trust-strip`), lookbook de 5 categorías (`Conjuntos`, `Bombachas`, `Masculino`, `Medias`, `Ver Todo`), vitrina `#featured-products-home`, sección `#beneficio-mayorista` de 3 pasos, reseñas y footer compacto. (RF-1, RF-2, RF-3, RF-4, RF-6)
- [x] **T-02:** Implementar estilos editoriales limpios `ba-*` en `css/ux-polish.css` con soporte hermético `[data-theme="light"]` / `[data-theme="dark"]` y mobile-first (`360px`–`414px`, 2 columnas `gap: 12px`, cero desbordes). (RF-1, RF-2, RF-3, RF-4, RF-5, RF-6)
- [x] **T-03:** Unificar el nuevo logotipo tipográfico en el header y footer de `productos.html` y `producto.html` (preservando `METATAGS_PRODUCTO_START/END`) y actualizar copy de precio mayorista (`3+ prendas: $X c/u`) en `js/script.js`. (RF-1, RF-5)
- [x] **T-04:** Ejecutar validación obligatoria (`node --check` 5/5 JS, 0 `"boutique"` en `static/`, `mvn -f backend/pom.xml test` 46/46 en verde) y actualizar `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
