# Tasks — Spec 010 (`010-portada-interactiva-lookbook`)

- [x] **T-01:** Actualizar el Hero de `index.html` con el selector de 3 píldoras (`#ba-hero-tabs`), escenario interactivo (`#ba-hero-stage`), capa de reflejo, contenedor de hotspots (`#ba-hero-hotspots`), tarjeta glassmorphism (`#ba-hero-hotspot-card`), controles prev/next e indicadores de progreso (`#ba-hero-dots`). (RF-1, RF-2)
- [x] **T-02:** Implementar en `js/script.js` el motor interactivo del Lookbook (3 escenas conectadas a `/api/productos` con fallback local, swipe táctil, hotspots hover/tap con cierre por clic fuera/`Escape`, y tilt 3D magnético `max 4deg` en puntero fino). (RF-1, RF-2, RF-3)
- [x] **T-03:** Agregar los estilos GPU-accelerated en `css/ux-polish.css` con soporte hermético `[data-theme="light"]`/`[data-theme="dark"]` y responsividad `360px`–`414px`. (RNF-1, RNF-2)
- [x] **T-04:** Ejecutar validación obligatoria (`node --check` 5/5 JS, 0 `"boutique"` en `static/`, `mvn -f backend/pom.xml test` 46/46 en verde) y actualizar `MEMORY.md`. (RNF-3)
