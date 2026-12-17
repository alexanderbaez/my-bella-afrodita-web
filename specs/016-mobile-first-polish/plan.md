# Plan Técnico — Spec 016 (`016-mobile-first-polish`)

## 1. Ajustes de Markup Mínimos (`index.html`, `productos.html`, `producto.html`, `natura.html`)
- **Barra de anuncios (`.promo-announcement-bar`):** Agregar texto conciso exclusivo móvil (`d-sm-none`) junto al texto completo desktop (`d-none d-sm-inline`) para que cada anuncio entre completo en `360px–390px` sin cortarse.
- **Subtítulo del Hero (`index.html`):** Mantener el párrafo completo en `d-none d-md-block` y mostrar una sola línea breve (`"Minorista y mayorista desde 3 prendas surtidas."`) en `d-md-none`, más copy corto en el enlace secundario (`"Mayorista x3"` en móvil / `"Precios Mayoristas x3"` en desktop).

## 2. Reglas Mobile-First Aisladas (`css/ux-polish.css` — Sección 22, exclusivamente bajo `@media (max-width: 767.98px)`)
- **Header 1 fila (`~56–62px`):**
  - `.ba-navbar`: `padding: 6px 0 !important;`
  - `.ba-brand-wordmark`: `flex: 1 1 auto; min-width: 0; gap: 1px; padding: 0;`
  - `.ba-brand-name`: `font-size: clamp(0.82rem, 3.6vw, 0.98rem); letter-spacing: 0.09em;`
  - `.ba-brand-tagline`: `font-size: 0.48rem; letter-spacing: 0.16em;`
  - `.header-actions-wrap`: `flex: 0 0 auto; gap: 2px !important;` con iconos compactos (`width: 36px; height: 38px; min-width: 36px; min-height: 38px;` en `< 576px`) para garantizar 1 sola fila incluso en `360px`.
  - Compensación superior `.ba-main-home`, `.ba-natura-main-compact`, `.catalogo-main-section` ajustada al nuevo header compacto (`~84px`).
- **Hero Mobile-First (`#ba-hero-section`):**
  - Padding compacto (`8px 0 18px`), `.ba-hero-grid` gap `12px`, `.ba-hero-copy` gap `8px`.
  - `.ba-hero-title`: `font-size: clamp(1.48rem, 6.1vw, 1.88rem); line-height: 1.08;` (máx. 2 líneas).
  - `.ba-hero-actions`: `flex-wrap: nowrap; gap: 10px;` con `.ba-btn-primary` compacto (`min-height: 42px; padding: 8px 16px;`) junto a `.ba-link-secondary` en la misma fila.
  - `#ba-hero-tabs`: `display: flex; flex-wrap: nowrap; overflow-x: auto; white-space: nowrap; scrollbar-width: none;` (1 sola fila deslizable).
  - `.ba-hero-tabs-label`: oculta en `< 576px` para ganar 22px verticales y subir la foto al primer pantallazo.
- **Tira de 3 Beneficios (`.ba-trust-strip`):**
  - Carrusel horizontal `scroll-snap-type: x mandatory` (`flex: 0 0 78%`, padding compacto `10px 0`).
- **3 Pasos Mayoristas (`.ba-wholesale-band`):**
  - Padding reducido (`22px 0`), `.ba-wholesale-box` (`padding: 18px 14px`), pasos en layout horizontal compacto (`grid-template-columns: 34px 1fr`) para leer `01`, `02`, `03` de un vistazo.
- **Estabilidad & WhatsApp:**
  - `html, body { overflow-x: hidden; max-width: 100%; }`
  - `.whatsapp-flotante`: `44x44px` en `< 576px`, `bottom: 12px; right: 12px;` + padding inferior suficiente en grids/footer para que nunca tape precios ni botones de la última card.

## 3. Validación
- `node --check` 6/6 JS.
- `mvn -f backend/pom.xml test` → 50/50 tests en verde.
- 0 `"boutique"` en `static/` y marcadores Open Graph intactos.
