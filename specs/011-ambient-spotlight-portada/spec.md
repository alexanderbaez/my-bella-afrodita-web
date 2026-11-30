# Spec 011 — Aura Luminosa Ambiental, Constelación Reactiva y Reflejos de Luz en Portada

> **ID:** `011-ambient-spotlight-portada`  
> **Marca Oficial:** Exclusivamente **"Lencería Mi Bella Afrodita"** (0 menciones a "boutique")  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Contexto y Objetivo
Extender el reflejo luminoso del Lookbook a **toda la sección de portada (`.ba-hero`)** de `index.html`, logrando un campo ambiental interactivo de lujo (inspirado en el spotlight y micro-destellos de Antigravity) con paleta editorial cálida de **Lencería Mi Bella Afrodita**, 100% Vanilla JS + CSS sin dependencias externas y con pausado inteligente por visibilidad (`IntersectionObserver`) y accesibilidad (`prefers-reduced-motion`).

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Aura Luminosa Continua `.ba-hero-ambient`):**  
  EL SISTEMA DEBE incluir dentro de `.ba-hero` una capa de fondo `.ba-hero-ambient` (`position: absolute; inset: 0; pointer-events: none; z-index: 0; overflow: hidden;`) que proyecte un spotlight radial doble controlado por `--cursor-x`, `--cursor-y` y `--cursor-opacity` interpolados suavemente (*lerp*) mediante `requestAnimationFrame`:
  - En `[data-theme="light"]`: resplandor doble cálido oro champagne (`rgba(197, 160, 101, 0.16)`) + rosa seda sutil (`rgba(136, 19, 55, 0.06)`).
  - En `[data-theme="dark"]`: resplandor sutil borgoña profundo (`rgba(136, 19, 55, 0.16)`) + champagne (`rgba(212, 175, 115, 0.14)`).

- **RF-2 (Campo de Micro-Destellos Reactivos `<canvas id="ba-hero-constellation">`):**  
  EL SISTEMA DEBE renderizar un `<canvas id="ba-hero-constellation" aria-hidden="true">` liviano (`pointer-events: none`) dentro de `.ba-hero` con micro-partículas/destellos finos de deriva orgánica ultra lenta en reposo; CUANDO el puntero se mueva por `.ba-hero`, las partículas cercanas al radio del cursor DEBEN incrementar suavemente su brillo/opacidad y reaccionar con una micro-atracción elástica suave, manteniendo el contenido textual e interactivo del Hero por encima (`position: relative; z-index: 1;`).

- **RF-3 (Reflejo de Luz en Píldoras y Botón Secundario):**  
  CUANDO el puntero fino se mueva sobre `#ba-hero-tabs .ba-hero-tab` o `.ba-link-secondary`, EL SISTEMA DEBE proyectar un reflejo/borde reactivo sutil (`radial-gradient` en `--btn-glow-x` / `--btn-glow-y`) acorde a `[data-theme="light"]` y `[data-theme="dark"]`.

- **RF-4 (Optimización de Rendimiento y Accesibilidad):**  
  EL SISTEMA DEBE activar el tracking de cursor exclusivamente cuando `window.matchMedia('(hover: hover) and (pointer: fine)')` sea verdadero, pausar el loop `requestAnimationFrame` automáticamente cuando `.ba-hero` salga del viewport (`IntersectionObserver`) y desactivar animaciones continuas si `prefers-reduced-motion: reduce` está activo.

---

## 3. Guardarraíles Técnicos
- **RNF-1:** Cero dependencias externas, 0 menciones a `"boutique"`, sin romper IDs existentes ni layout móvil (`360px–414px`).
- **RNF-2:** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`.
