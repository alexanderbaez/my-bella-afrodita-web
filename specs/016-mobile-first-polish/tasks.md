# Tasks — Spec 016 (`016-mobile-first-polish`)

- [x] **T-01:** Agregar textos concisos exclusivos móvil en `.promo-announcement-bar` (`index.html`, `productos.html`, `producto.html`, `natura.html`) y subtítulo/CTA compacto móvil en el Hero de `index.html`. (RF-1, RF-2)
- [x] **T-02:** Implementar Sección 22 en `css/ux-polish.css` bajo `@media (max-width: 767.98px)`: header 1 sola fila (`~58–64px`), Hero mobile-first (H1 2 líneas, CTA + Mayorista x3 en 1 fila, `#ba-hero-tabs` deslizable horizontal), `.ba-trust-strip` en carrusel `scroll-snap`, `.ba-wholesale-band` compacto y prevención de desborde/solapamiento WhatsApp. (RF-1, RF-2, RF-3, RF-4)
- [x] **T-03:** Ejecutar `node --check` (6/6 JS), verificar 0 `"boutique"` y marcadores Open Graph, ejecutar `mvn -f backend/pom.xml test` (50/50 en verde) y actualizar `tasks.md` y `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
