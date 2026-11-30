# Plan Técnico — Spec 007 (`007-rediseno-editorial-lenceria`)

## 1. Capa de Diseño Editorial Centralizada (`css/ux-polish.css`)
- Actualizar tokens en `:root, [data-theme="light"]` y `[data-theme="dark"]` siguiendo `.agents/skills/frontend-boutique-ux/SKILL.md`:
  - Light: `--bg-ivory: #FAF7F4`, `--bg-white: #FFFFFF`, `--bg-warm-subtle: #F4ECE6`, `--text-charcoal: #1F1A1C`, `--color-secondary: #6E182F`, `--color-secondary-hover: #8C2340`, `--gold-champagne: #C5A059`, `--gold-dark: #9E7B3B`.
  - Dark: `--bg-ivory: #110E10`, `--bg-white: #1B1619`, `--bg-warm-subtle: #241D21`, `--text-charcoal: #F6EFEA`, `--color-primary: #E88B9A`, `--color-secondary: #D45A7C`, `--gold-champagne: #DFC08A`.
- Añadir bloque `13. REDISEÑO EDITORIAL DE ALTA COSTURA (SPEC 007)` en `ux-polish.css` cubriendo:
  - Tarjetas de producto `.product-card-boutique`: `.product-media-container` con `aspect-ratio: 3 / 4;`, `img` con `object-fit: cover; object-position: center top;`, overlay translúcido `.product-sizes-overlay`, badges minimalistas `.badge-luxury-tag` / `.badge-stock-out` / `.badge-wholesale-tag`, título editorial `.product-title-luxury`, jerarquía apilada de `.price-retail-highlight` y `.price-wholesale-subtle`.
  - Hero editorial (`.hero-editorial-eyebrow`, `.hero-editorial-title`, `.hero-btn-primary`, `.hero-btn-whatsapp`), cinta de confianza `.boutique-values-section` con iconos Font Awesome y tarjetas de categorías `.category-story-card` en proporción 3:4.
  - Ficha de producto (`producto.html`): `.product-main-viewport` (`object-fit: contain`), `.wholesale-incentive-badge`, `.pdp-trust-card`, `.pdp-sanitary-seal`, `.pdp-wa-link`, `.product-editorial-accordion`, con cobertura completa en `[data-theme="dark"]`.
  - Drawer de carrito (`#cart-drawer`): cabecera editorial, barra de progreso mayorista `.progress-wholesale-bar` / `.progress-wholesale-fill`, tarjetas de ítems y botón CTA `.btn-whatsapp-checkout`.
  - Refinamiento de `login.html` (`.login-theme-toggle-wrap`, `.login-card`) y `admin.html` (`.admin-navbar`, `.stat-card`, `#btnNuevoProducto`, `.atelier-card`).

## 2. Actualización de Vistas y Renderizado JS (Cero Ruptura de Contratos)
- `index.html`: sustituir emojis en Hero, Trust Bar y botón de reseña por iconos Font Awesome 6.5 sobrios y remover estilo inline redundante en `#destacados`.
- `script.js`: incluir `${tallesHtml}` dentro de `.product-media-container` en `renderizarProductos()` (y también en `cargarDestacadosInicio()` si usa markup propio — verificar antes de editar) y mejorar el bloque de precios con jerarquía vertical clara minorista → mayorista.
- `producto.js`: agregar sello discreto `.pdp-sanitary-seal` dentro de `.pdp-trust-card` enlazado a `abrirCentroConfianza('higiene')`.
- `login.html`: añadir botón discreto `.btn-theme-toggle` en la esquina superior derecha de `.login-card` y sincronizarlo en `login.js`.
- `admin.html`: limpiar referencias a `--color-pasión` no definida reemplazándolas por `var(--color-secondary)` para coherencia editorial en ambos temas.

## 3. Verificación
1. `node --check` sobre los 5 archivos JS (`ux-helpers.js`, `script.js`, `producto.js`, `login.js`, `admin.js`).
2. Comprobar `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->` intactos en `producto.html`.
3. `mvn -f backend/pom.xml test` con 46/46 tests en verde contra `bella_afrodita_test`.
4. Actualizar `tasks.md` y `MEMORY.md`.
