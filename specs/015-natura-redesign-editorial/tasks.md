# Tasks — Spec 015 (`015-natura-redesign-editorial`)

- [x] **T-01:** Compactar el Hero en 2 columnas en `natura.html` (izquierda: logo `/images/logo-natura.jpg`, badge `"ESPACIO NATURA"`, titular breve y beneficios en 1 línea; derecha: `#natura-hero-spotlight`), eliminar `#natura-universos-grid` y unificar la barra de herramientas. (RF-1, RF-2, RF-5)
- [x] **T-02:** Actualizar `js/natura.js` para actualizar contadores discretos en píldoras, enriquecer `#natura-hero-spotlight` con producto destacado si hay stock, renderizar cards con estándar de cosmética (`-X% OFF` junto al precio, botón outline `"Agregar a mi bolsa"`) y estado vacío editorial compacto con WhatsApp. (RF-1, RF-2, RF-3, RF-4)
- [x] **T-03:** Agregar estilos en `css/ux-polish.css` (Sección 21) para Hero compacto, toolbar unificada, lienzo `#FBF8F5` permanente en cards (`light` y `dark`), `object-fit: contain`, pill `-X% OFF` inline, botón outline con hover suave y estado vacío liviano. (RF-1, RF-2, RF-3, RF-4)
- [x] **T-04:** Ejecutar `node --check` (6/6 JS), verificar 0 `"boutique"`, correr `mvn -f backend/pom.xml test` (50/50 en verde) y actualizar `tasks.md` y `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
