# Plan Técnico — Spec 011 (`011-ambient-spotlight-portada`)

## 1. Cambios en `index.html`
- Dentro de `<section class="ba-hero" id="ba-hero-section">`, insertar como primeros hijos:
  - `<div class="ba-hero-ambient" id="ba-hero-ambient" aria-hidden="true"></div>`
  - `<canvas id="ba-hero-constellation" class="ba-hero-constellation" aria-hidden="true"></canvas>`
- Envolver el `.container` interno con clase `ba-hero-foreground` (`position: relative; z-index: 1;`).
- Añadir la clase `.ba-hero-tab` junto a `.ba-hero-tab-pill` en las 3 píldoras de `#ba-hero-tabs` para exponer el selector canónico `#ba-hero-tabs .ba-hero-tab`.

## 2. Motor Ambiental en `js/script.js`
- Función `inicializarAmbienteHero()` llamada desde `DOMContentLoaded` solo cuando existe `.ba-hero`:
  - **Spotlight Lerp:** sigue `(targetX, targetY)` en `mousemove` sobre `.ba-hero` e interpola `(currentX, currentY, currentOpacity)` con factor `0.11` actualizando `--cursor-x`, `--cursor-y` y `--cursor-opacity` en `.ba-hero-ambient`.
  - **Constelación Canvas:** 34–46 micro-destellos (según ancho del viewport, tope 46 para cero carga de CPU) en tonos champagne/borgoña leídos según `data-theme`, con deriva lenta sinusoidal y micro-atracción elástica dentro de un radio de `150px` del cursor (incrementando levemente opacidad y radio).
  - **Reflejo en Píldoras y Botón Secundario:** actualiza `--btn-glow-x` / `--btn-glow-y` en `mousemove` sobre `#ba-hero-tabs .ba-hero-tab` y `.ba-link-secondary`.
  - **Control de Energía:**
    - `prefers-reduced-motion: reduce` → dibuja un frame estático sutil de destellos y no inicia `requestAnimationFrame`.
    - `IntersectionObserver` sobre `.ba-hero` → inicia `requestAnimationFrame` solo mientras el Hero está visible y lo cancela al salir del viewport.
    - Tracking de puntero y reflejos de botones activos únicamente en `(hover: hover) and (pointer: fine)`.

## 3. Estilos en `css/ux-polish.css`
- Bloque `17. AURA AMBIENTAL & CONSTELACIÓN DE PORTADA (SPEC 011)`:
  - `.ba-hero-ambient` con doble `radial-gradient` en `[data-theme="light"]` (`rgba(197, 160, 101, 0.16)` y `rgba(136, 19, 55, 0.06)`) y `[data-theme="dark"]` (`rgba(212, 175, 115, 0.14)` y `rgba(136, 19, 55, 0.16)`).
  - `.ba-hero-constellation` (`position: absolute; inset: 0; width: 100%; height: 100%; pointer-events: none; z-index: 0;`).
  - `.ba-hero-foreground` (`position: relative; z-index: 1;`).
  - Pseudo-elemento `::before` reactivo en `#ba-hero-tabs .ba-hero-tab` y `.ba-link-secondary` con `radial-gradient` en `--btn-glow-x` / `--btn-glow-y`.
