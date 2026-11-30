# Plan Técnico — Spec 008 (`008-rediseno-visual-mobile-first`)

## 1. Limpieza Global de Marca ("Lencería Mi Bella Afrodita")
- Reemplazar sistemáticamente todas las clases, comentarios y textos con `"boutique"` en:
  - HTML: `index.html`, `productos.html`, `producto.html`, `admin.html`, `login.html` (actualizar títulos `<title>` a `Lencería Mi Bella Afrodita`).
  - CSS: `index.css`, `producto.css`, `ux-polish.css`.
  - JS: `script.js`, `producto.js`, `ux-helpers.js`, `admin.js`.
  - Docs: `AGENTS.md`, `MEMORY.md`, `.agents/skills/frontend-boutique-ux/SKILL.md`.
- Renombre consistente de clases CSS (cero ruptura de IDs ni `data-*`):
  - `header-boutique-wrapper` → `header-lenceria-wrapper`
  - `boutique-values-section` / `boutique-value-*` → `values-strip-section` / `value-strip-*`
  - `product-card-boutique` → `product-card-lenceria`
  - `testimonial-card-boutique` → `testimonial-card-lenceria`
  - `footer-boutique` → `footer-lenceria`
  - `breadcrumb-boutique` → `breadcrumb-lenceria`
  - `modal-boutique-card` → `modal-lenceria-card`
  - `boutique-input` → `lenceria-input`
  - `dropzone-boutique` → `dropzone-lenceria`
  - `btn-boutique-add` → `btn-lenceria-add`
  - `alternarTemaBoutique` → `alternarTemaTienda`

## 2. Rediseño Visual Mobile-First (`index.html`, `script.js`, `ux-polish.css`)
- **Logo:** En `ux-polish.css`, aplicar nitidez y contraste controlado en `.navbar-logo` y `.footer-logo` (en modo claro `filter: contrast(1.18) saturate(1.12);` y en modo oscuro placa sutil o `brightness(1.12) contrast(1.1)` para evitar aspecto pálido/lavado). Eliminar `<img ... class="manifesto-emblem">` de `index.html`.
- **Hero (`index.html` + `ux-polish.css`):**
  - Cambiar CTA principal a `VER COLECCIÓN`.
  - Estilizar `.hero-btn-whatsapp` como botón glass translúcido (`rgba(250, 247, 244, 0.14)`, borde `rgba(223, 192, 138, 0.55)`, `backdrop-filter: blur(8px)`), eliminando el verde `#198754`.
  - En `< 768px`, `min-height: 62vh; max-height: 70vh;` y titular con `clamp(1.65rem, 6vw, 2.25rem)`.
- **Trust Bar (`index.html` + `ux-polish.css`):**
  - Desktop (`>= 992px`): 3 columnas equilibradas (`grid-template-columns: repeat(3, minmax(0, 1fr))`), `white-space: normal`, cero texto cortado.
  - Móvil (`< 992px`): tarjetas compactas apiladas (`grid-template-columns: 1fr; gap: 8px;`) con texto completo y legible al 100%.
- **Colecciones Esenciales (`index.html` + `ux-polish.css`):**
  - Añadir clase `.categories-scroll-track` al `.row` de categorías en `index.html`.
  - En `< 768px`: `display: flex; flex-wrap: nowrap; overflow-x: auto; scroll-snap-type: x mandatory; gap: 12px;`, cada ítem `flex: 0 0 62%; scroll-snap-align: start;`.
  - Overlay degradado uniforme en la base + borde fino champagne.
- **Tarjetas de Producto 2 Columnas (`script.js` + `ux-polish.css`):**
  - En `< 576px`: `#featured-products-home` y `#contenedor-productos` con `display: grid !important; grid-template-columns: repeat(2, minmax(0, 1fr)) !important; gap: 10px !important;`, hijos `.product-item-card` con `width: 100%; max-width: 100%; padding: 0;`.
  - En `script.js` (`cargarDestacadosInicio` y `renderizarProductos`):
    - Eliminar `.btn-product-float-action` sobre la foto.
    - Reemplazar badge `Favorito` negro por etiqueta sutil `Destacado` (`.badge-featured-subtle`).
    - Mostrar precio mayorista como `Llevando 3+: $X c/u`.
    - Agregar botón táctil `.btn-card-choose-size` (*"Elegir talle"*, `min-height: 40px`) debajo del precio.
- **Reseñas, Footer y WhatsApp (`ux-polish.css`):**
  - `.testimonial-stars i`: `color: var(--gold-champagne) !important;`.
  - `.badge-verified-purchase`: sello sutil en `--bg-rose-subtle` + `--color-secondary` + borde champagne (en dark: `--color-primary`).
  - En `< 768px`: `#reviewsCarouselViewport` con `overflow-x: auto; scroll-snap-type: x mandatory;`, `#contenedor-resenas` como `display: flex; gap: 12px; transform: none !important;`, cada `.review-slide-item` `flex: 0 0 84%; scroll-snap-align: start;`.
  - Footer `.footer-lenceria`: padding compacto (`40px 0 24px`), `<hr class="my-4">`, 3 columnas centradas en móvil y alineadas en desktop.
  - `.whatsapp-flotante`: compacto `48px x 48px`, sombra discreta y `bottom: 14px; right: 14px;`.
