# Spec 010 — Portada Interactiva Lookbook ("Comprá el Look", Hotspots y Micro-Interacción 3D)

> **ID:** `010-portada-interactiva-lookbook`  
> **Marca Oficial:** Exclusivamente **"Lencería Mi Bella Afrodita"** (0 menciones a "boutique")  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Contexto y Objetivo
Para transformar la portada (`index.html`) de **Lencería Mi Bella Afrodita** en una experiencia interactiva de alta conversión tanto en escritorio (hover/cursor) como en celular (tap/swipe) sin sumar dependencias pesadas al VPS, se incorpora:
1. Un **Showcase Interactivo de 3 Escenas** en el Hero (`.ba-hero-media`) conectado a productos reales de `/api/productos` con fallback instantáneo a imágenes locales.
2. **Hotspots interactivos ("Comprá el Look")** sobre la fotografía con tarjeta flotante *glassmorphism* que enlaza directamente a `producto.html?id={id}`.
3. **Micro-interacción magnética 3D** sutil (`max 4deg`) y reflejo de luz en dispositivos con puntero fino.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Showcase Interactivo de 3 Escenas + Controles Táctiles):**  
  CUANDO se cargue `index.html`, EL SISTEMA DEBE renderizar un Lookbook interactivo de 3 escenas en `.ba-hero-media`:
  1. *Encaje & Seducción* (Conjuntos)
  2. *Confort Segunda Piel* (Tops / Sin costura / Conjuntos suaves)
  3. *Esenciales & Detalles* (Bombachas / Less)
  Enlazadas a productos reales desde `/api/productos` (con fallback a imágenes locales `./images/session-Conjuntos.jpg`, `./images/session-bombis.jpg` si la API demora o no hay coincidencias).  
  EL SISTEMA DEBE proveer:
  - Selector de 3 píldoras de colección (`#ba-hero-tabs`) debajo de los CTAs del Hero.
  - Indicadores de progreso y controles anterior/siguiente sobre la imagen + soporte de gesto *swipe* izquierda/derecha en pantallas táctiles, con transición suave mediante `opacity` y `transform`.

- **RF-2 (Hotspots Interactivos "Comprá el Look"):**  
  CUANDO se muestre una escena en el Hero, EL SISTEMA DEBE posicionar de 1 a 2 botones pulsantes (`.ba-hotspot-pin`, área táctil mínima `44x44px`, `type="button"`, `aria-label`) sobre las prendas de la imagen.  
  CUANDO el usuario haga `mouseenter` (escritorio) o `click`/`tap` (móvil y escritorio) sobre un hotspot, EL SISTEMA DEBE desplegar una tarjeta flotante *glassmorphism* (`.ba-hotspot-card`) mostrando:
  - Miniatura de la prenda, nombre del producto real, precio minorista y precio mayorista (`3+ prendas: $X c/u`).
  - Botón/enlace directo a `./producto.html?id={id}` con texto *"Ver prenda y talles"*.  
  CUANDO el usuario haga clic fuera de la tarjeta o presione la tecla `Escape`, EL SISTEMA DEBE cerrar la tarjeta limpiamente.

- **RF-3 (Micro-Interacción Magnética 3D en Escritorio):**  
  SI el dispositivo soporta puntero fino (`window.matchMedia('(hover: hover) and (pointer: fine)')`) y no tiene activado `prefers-reduced-motion: reduce`, CUANDO el usuario mueva el cursor sobre `.ba-hero-frame`, EL SISTEMA DEBE aplicar un *tilt* 3D sutil (`max 4deg` en X/Y) y un reflejo de luz radial suave, restaurando suavemente la posición inicial al dispararse `mouseleave`.

---

## 3. Guardarraíles Técnicos
- **RNF-1:** 100% Vanilla JS + CSS puro con aceleración GPU (`transform`/`opacity`), cero dependencias nuevas y 0 menciones a `"boutique"`.
- **RNF-2:** Compatibilidad total con `[data-theme="light"]`, `[data-theme="dark"]` y viewports `360px`–`414px` sin desbordes horizontales.
- **RNF-3:** Conserva todos los IDs existentes, `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`.
