# Tasks — Spec 011 (`011-ambient-spotlight-portada`)

- [x] **T-01:** Agregar `.ba-hero-ambient`, `<canvas id="ba-hero-constellation" aria-hidden="true">`, `.ba-hero-foreground` y clase `.ba-hero-tab` en `index.html`. (RF-1, RF-2, RF-3)
- [x] **T-02:** Implementar en `js/script.js` el motor ambiental con spotlight interpolado (*lerp*), constelación de micro-destellos en Canvas, reflejo reactivo en píldoras/botón secundario, detección de puntero fino, `IntersectionObserver` y respeto a `prefers-reduced-motion`. (RF-1, RF-2, RF-3, RF-4)
- [x] **T-03:** Agregar estilos herméticos `[data-theme="light"]` / `[data-theme="dark"]` en `css/ux-polish.css` para `.ba-hero-ambient`, `.ba-hero-constellation` y bordes/reflejos reactivos. (RF-1, RF-3)
- [x] **T-04:** Ejecutar validación obligatoria (`node --check` 5/5 JS, 0 `"boutique"` en `static/`, `mvn -f backend/pom.xml test` 46/46 en verde) y actualizar `MEMORY.md`. (RNF-1, RNF-2)
