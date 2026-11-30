# Plan Técnico — Spec 010 (`010-portada-interactiva-lookbook`)

## 1. Estructura HTML en `index.html`
- En `.ba-hero-copy` (debajo de `.ba-hero-actions`):
  - Agregar `#ba-hero-tabs` (`role="tablist"`) con 3 píldoras accesibles (`data-scene="0"`, `data-scene="1"`, `data-scene="2"`):
    1. `Encaje & Seducción`
    2. `Confort Segunda Piel`
    3. `Esenciales & Detalles`
- En `.ba-hero-media` / `.ba-hero-frame` (`#ba-hero-stage`):
  - Mantener la imagen principal (`#ba-hero-img`) con transición suave (`opacity` + `transform`).
  - Agregar capa de reflejo de luz `.ba-hero-sheen` (`aria-hidden="true"`).
  - Agregar contenedor de hotspots `#ba-hero-hotspots` (1–2 `.ba-hotspot-pin` pulsantes).
  - Agregar tarjeta flotante glassmorphism `#ba-hero-hotspot-card` (`.ba-hotspot-card`, inicialmente oculta con `.d-none` / `aria-hidden="true"`).
  - Agregar controles discretos de navegación (`.ba-hero-nav-btn` prev/next) e indicadores de progreso `#ba-hero-dots` en la base junto a la etiqueta de escena.

## 2. Lógica Interactiva en `js/script.js`
- Módulo `inicializarLookbookHero()` invocado en `DOMContentLoaded` solo cuando existe `#ba-hero-stage` (portada `index.html`):
  - Define las 3 escenas base con imágenes de fallback locales y coordenadas porcentuales de hotspots (`top`, `left`).
  - Reutiliza los productos ya cargados (`window.PRODUCTOS`) o hace `fetch(API_PRODUCTOS)` ligero en segundo plano para enriquecer cada escena con productos reales por categoría (`conjuntos`, tops/sin costura/conjuntos alternativos, `bombachas`).
  - Gestiona:
    - Cambio de escena (`cambiarEscenaHero(idx)`) con transición `is-switching`, sincronizando `#ba-hero-tabs`, `#ba-hero-dots`, `#ba-hero-img`, `#ba-hero-hotspots` y cerrando cualquier hotspot abierto.
    - Gestos *swipe* táctiles (`touchstart` / `touchend` con umbral horizontal `>= 40px`).
    - Apertura de tarjeta `.ba-hotspot-card` en `mouseenter` (si `(hover: hover) and (pointer: fine)`) y `click`/`tap` (móvil y PC), cierre al hacer clic fuera o presionar `Escape`.
    - Efecto magnético 3D (`max 4deg`) + posición de reflejo `--sheen-x` / `--sheen-y` en `mousemove` sobre `#ba-hero-stage` únicamente en dispositivos con puntero fino y sin `prefers-reduced-motion: reduce`, restaurando en `mouseleave`.

## 3. Estilos GPU-Accelerated en `css/ux-polish.css`
- Bloque `16. PORTADA INTERACTIVA LOOKBOOK (SPEC 010)`:
  - `#ba-hero-tabs` y `.ba-hero-tab-pill` (altura táctil `>= 40px`, estados activo/hover en `light` y `dark`).
  - `.ba-hero-frame` con `perspective` en `.ba-hero-media`, transición suave de `transform`, y `.ba-hero-sheen` radial sutil.
  - `.ba-hotspot-pin` (`width: 44px; height: 44px;`, punto central visible con animación `@keyframes baHotspotPulse` GPU-friendly).
  - `.ba-hotspot-card` con `backdrop-filter: blur(14px)`, contraste AA en `[data-theme="light"]` y `[data-theme="dark"]`, miniatura `3:4`, precios y CTA *"Ver prenda y talles"*.
  - Indicadores de progreso `#ba-hero-dots` y botones prev/next discretos (`44x44px`).
