# Tasks — Spec 008 (`008-rediseno-visual-mobile-first`)

- [x] **T-01:** Erradicar toda ocurrencia de `"boutique"` en HTML, CSS, JS, títulos, metadatos, `AGENTS.md`, `MEMORY.md` y `.agents/skills/frontend-boutique-ux/SKILL.md`, adoptando exclusivamente **"Lencería Mi Bella Afrodita"** / **"Mi Bella Afrodita"**. (RF-7)
- [x] **T-02:** Corregir nitidez del logo en header/footer y eliminar el logo gigante fantasma (`.manifesto-emblem`) en `index.html`. (RF-1)
- [x] **T-03:** Rediseñar Hero mobile-first (`62vh–70vh`, CTA *"Ver Colección"*, botón WhatsApp glass translúcido), Trust Bar sin cortes y carrusel horizontal táctil (`scroll-snap`) de "Colecciones Esenciales" en `index.html` y `ux-polish.css`. (RF-2, RF-3, RF-4)
- [x] **T-04:** Implementar grilla real de 2 columnas en móvil (`< 576px`), etiqueta sutil `Destacado`, precio `"Llevando 3+: $X c/u"` y botón táctil *"Elegir talle"* (`>= 40px`) sin circulito flotante en `script.js` y `ux-polish.css`. (RF-5)
- [x] **T-05:** Refinar reseñas (estrellas champagne, sello verificado sutil, carrusel táctil `scroll-snap` en móvil), compactar footer y estilizar botón flotante WhatsApp (`48px`) en `ux-polish.css` e `index.html`. (RF-6)
- [x] **T-06:** Ejecutar validación completa (`node --check` 5/5 JS, búsqueda global de 0 `"boutique"` en archivos visibles, verificación Open Graph en `producto.html`, `mvn -f backend/pom.xml test` 46/46 en verde) y actualizar `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
