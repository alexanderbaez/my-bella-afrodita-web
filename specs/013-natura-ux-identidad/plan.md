# Plan Técnico — Spec 013 (`013-natura-ux-identidad`)

## 1. Arquitectura de Cambios
No requiere cambios en esquema de BD ni endpoints backend (aprovecha al 100% la API de Spec 012 `/api/productos?seccion=NATURA`).

### A. Cabecera y Píldora Destacada `ESPACIO NATURA`
- Actualizar `<a class="nav-link ba-nav-natura-pill" href="./natura.html"><i class="fas fa-leaf" aria-hidden="true"></i><span>ESPACIO NATURA</span></a>` en `index.html`, `productos.html`, `producto.html` y `natura.html`.
- Definir `.ba-nav-natura-pill` en `css/ux-polish.css` con tokens herméticos `light`/`dark`, tono oliva/salvia + borde cálido champagne/terracota, micro-brillo `::after` en hover, área táctil `>= 44px` en menú móvil colapsado y estado `.active`.

### B. Tarjeta Espacio Natura en el Hero de Portada (`index.html` + `ux-polish.css`)
- Reestructurar `.ba-hero-media` en `index.html` como composición editorial dual `.ba-hero-dual-media`:
  1. `#ba-hero-stage` (lookbook interactivo de la modelo — intacto con todos sus IDs y hotspots).
  2. `<a href="./natura.html" class="ba-hero-natura-card" id="ba-hero-natura-card">` ubicada al costado derecho en desktop (`>= 992px`, grid `minmax(0, 1fr) 215px` o `225px` dentro de una columna derecha equilibrada) y compacta horizontal debajo del lookbook en móvil (`< 992px`), garantizando visibilidad inmediata sin scroll largo y sin tapar a la modelo.
- Estética botánica Natura: gradiente cálido oliva/terracota/crema (`light`) y bosque oscuro/terracota/champagne (`dark`), ornamento foliar SVG sutil, badge `"NUEVO • ESPACIO NATURA"`, título *"Perfumería, cremas y cuidado diario"*, subtítulo *"Promociones % OFF • Sumalos a tu bolsa en un solo envío"* y CTA `"Explorar Natura →"`.

### C. Rediseño Editorial Completo de `natura.html` y `js/natura.js`
- **Hero Botánico Inmersivo (`.ba-natura-hero-stage`):** Paleta inspirada en Natura (`--natura-olive`, `--natura-terracotta`, `--natura-cream`, `--gold-champagne`), ornamento botánico SVG sutil, capa `.ba-natura-ambient` reactiva al cursor (`--nx`, `--ny`, `--nopacity`) controlada por `inicializarAmbienteNatura()` en `js/natura.js` (solo puntero fino, pausado si `prefers-reduced-motion: reduce`), y 3 pills de valor (*"Stock inmediato en San Juan"*, *"Descuentos % OFF de ciclo"*, *"Envío unificado con Lencería"*).
- **4 Tarjetas Visuales de Universos (`#natura-universos-grid`):** `Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello` — cada tarjeta con ícono editorial, micro-descripción y contador dinámico (`#natura-cnt-*`) actualizado tras el `fetch('/api/productos?seccion=NATURA')`. Al hacer clic selecciona la categoría (o vuelve a `TODOS` si ya estaba activa) y sincroniza las píldoras de filtro.
- **Estado Vacío Editorial Inteligente:** Tarjeta botánica elegante con mensaje de asesoramiento y catálogo por ciclo, botón principal directo a WhatsApp (*"Consultar catálogo y encargos Natura por WhatsApp"*) y enlace secundario discreto a `./productos.html`.
- **Tarjetas de Producto Natura (`natura.js`):** Etiqueta de línea Natura, badge `% OFF` en tono terracota/botánico (jamás mayorista x3), precio anterior tachado + precio final y botón `"Agregar a mi bolsa"`.

### D. Unificación Estricta del Footer en las 4 Vistas Públicas
- Reemplazar el `<footer>` y `.whatsapp-float-btn` de `natura.html` por la estructura exacta `<footer class="footer-lenceria ba-footer">` y `<a class="whatsapp-flotante">` de `index.html`.
- Homogeneizar detalles menores del footer en `productos.html` y `producto.html` (mismo `hr` con `var(--border-subtle)` y mismas 3 columnas equilibradas) para lograr paridad 100% idéntica en las 4 vistas públicas.

## 2. Verificación
1. `node --check` sobre los 6 archivos JS en `backend/src/main/resources/static/js/`.
2. Búsqueda global confirmando 0 menciones a `"boutique"` en `static/` y presencia intacta de `METATAGS_PRODUCTO_START/END` en `producto.html`.
3. `mvn -f backend/pom.xml test` → 50/50 tests en verde.
