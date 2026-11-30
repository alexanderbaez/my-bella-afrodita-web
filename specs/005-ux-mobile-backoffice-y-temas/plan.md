# Plan Técnico — Spec 005 (`005-ux-mobile-backoffice-y-temas`)

## 1. Arquitectura de Temas Herméticos (`ux-polish.css` + Anti-FOUC)
- Como `ux-polish.css` se carga **siempre como último CSS** en las 5 vistas (`index.html`, `productos.html`, `producto.html`, `admin.html`, `login.html`), centralizar en `ux-polish.css` los bloques `:root, [data-theme="light"]` y `[data-theme="dark"]` garantiza cobertura uniforme sin duplicar reglas entre archivos.
- Tokens semánticos clave en `[data-theme="dark"]`:
  - `--bg-ivory: #121011` (fondo de página)
  - `--bg-white: #1C181A` (tarjetas, modales, navbar, tablas)
  - `--bg-warm-subtle: #241F22` (secciones alternadas, cabeceras de tabla)
  - `--bg-rose-subtle: #2A1B21` / `--bg-rose-light: #352028` (badges suaves y hover)
  - `--text-charcoal: #F5EFEA` (texto principal — contraste ~15.5:1 sobre `#121011`, ~13.9:1 sobre `#1C181A`)
  - `--text-taupe: #C9BFC2` (texto secundario — contraste ~9.5:1 sobre `#1C181A`)
  - `--text-muted: #A69A9E` (microcopy — contraste ~6.3:1 sobre `#1C181A`)
  - `--color-primary: #E88796` / `--color-secondary: #D4587A` / `--color-secondary-hover: #E36B8C`
  - `--gold-champagne: #D8B982` / `--gold-dark: #E3C690`
  - `--border-subtle: rgba(245, 239, 234, 0.12)` / `--border-control: rgba(245, 239, 234, 0.24)`
  - `--swal-bg`, `--swal-color`, `--swal-border` para estilizar `.swal2-popup`, `.swal2-title`, `.swal2-html-container` automáticamente según `[data-theme]`.
- Overrides dirigidos bajo `[data-theme="dark"]` para clases de Bootstrap (`bg-white`, `bg-light`, `text-dark`, `text-muted`, `form-control`, `form-select`, `input-group-text`, `btn-outline-dark`, `modal-content`, `offcanvas`, `accordion`, `table`), secciones de `index.css` (`.quick-categories-section`, `.favorites-week-section`, `.testimonials-section`, `.boutique-values-section`, `#mainNav`, `.footer-boutique`, `.cart-drawer`), `admin.html` (`.stat-card`, `.table-container`, `.atelier-card`, `.admin-tab-btn`, `#modalProducto`) y `login.html` (`.login-card`, `.input-group-atelier`).

## 2. Anti-FOUC y Toggle de Tema
- En `<head>` de las 5 vistas HTML:
  - `<meta name="color-scheme" content="light dark">`
  - Script inline síncrono que lee `localStorage.getItem('ba_theme')`, aplica fallback a `prefers-color-scheme` (o `light`) y setea `document.documentElement.setAttribute('data-theme', theme)`.
  - En `producto.html`, ubicado después de `<!-- METATAGS_PRODUCTO_END -->`.
- Control de cambio de tema (`.btn-theme-toggle`, `min-width: 44px; min-height: 44px;`):
  - En `.header-actions-wrap` de `index.html`, `productos.html`, `producto.html`.
  - En el navbar de `admin.html` junto a "Ver Tienda en Vivo".
- Lógica en `ux-helpers.js` (tienda pública) y `admin.js` (backoffice): `window.alternarTemaBoutique()` alterna `light` ↔ `dark`, guarda en `localStorage.setItem('ba_theme', next)` y actualiza el icono (`fa-moon` / `fa-sun`), `aria-pressed` y `title`.

## 3. Backoffice Mobile-First (`admin.html` + `admin.js` + `ux-polish.css`)
- Agregar IDs `#tabla-productos`, `#tabla-pedidos` y `#tabla-resenas` a los elementos `<table>` en `admin.html`.
- En `admin.js`, añadir `data-label="..."` en cada `<td>` de:
  - `renderizarTabla` (Foto, Prenda, Categoría, Precio Min., Precio May., Talles, Inicio, Stock, Acciones)
  - `renderizarTablaPedidos` (Código, Fecha, Cliente, Destino, Prendas, Cadete ($), Estado, Acciones)
  - `renderizarTablaResenas` (Fecha, Clienta, Departamento, Estrellas, Comentario, Aprobada, Portada, Eliminar)
  - Añadir clase `admin-empty-row` en filas vacías (`colspan`).
- En `ux-polish.css` bajo `@media (max-width: 575.98px)`:
  - Ocultar `thead` en `#tabla-productos`, `#tabla-pedidos`, `#tabla-resenas`.
  - Renderizar cada `tbody tr:not(.admin-empty-row)` como tarjeta vertical (`display: block`, bordes redondeados, margen inferior, fondo `--bg-white`).
  - Cada `td` se muestra en flex con etiqueta `::before { content: attr(data-label); }` a la izquierda y valor/control a la derecha (o columna completa en acciones/talles/destino).
  - Altura mínima `44px` en `.admin-tab-btn`, `.btn-action-pill`, `.btn-action-del`, inputs y selects del backoffice.

## 4. Ergonomía Táctil en Tienda Pública
- En `ux-polish.css` bajo `@media (max-width: 575.98px)`:
  - `.btn-clear-clean`: `min-width: 44px; min-height: 44px; display: inline-flex; align-items: center; justify-content: center;`.
  - `#drawer-filtro-talles-container button, #drawer-filtro-talles-container .filter-pill-luxury`: `min-width: 44px; min-height: 44px;`.
