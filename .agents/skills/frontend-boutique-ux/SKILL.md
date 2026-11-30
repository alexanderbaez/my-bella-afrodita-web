---
name: frontend-boutique-ux
description: Reglas de diseño editorial de alta costura para e-commerce de lencería, proporción 3:4 de fotografía, accesibilidad WCAG AA, mobile-first (360px-414px) y hermetismo light/dark en Mi Bella Afrodita.
---

# Guía de Diseño Editorial & UX Boutique (`Mi Bella Afrodita`)

Úsala siempre que diseñes, rediseñes o refines vistas HTML, hojas CSS o renderizados DOM en `backend/src/main/resources/static/`.

## 1. Identidad Editorial de Lencería & Atmósfera de Marca
- **Tipografía:**
  - Titulares, nombres editoriales y precios protagonistas: `Cormorant Garamond`, Georgia, serif.
  - UI, navegación, controles, badges, precios secundarios y formularios: `Plus Jakarta Sans`, sans-serif.
- **Paleta Hermética (WCAG AA >= 4.5:1 en ambos modos):**
  - **`:root, [data-theme="light"]`:**
    - Fondos: marfil cálido `#FAF7F4` / `#FDFBF9`, superficie blanca `#FFFFFF`, arena/seda suave `#F4ECE6`, rubor tenue `#FDF3F5`.
    - Tinta: carbón profundo `#1F1A1C`, topo `#5E5356`, texto secundario `#73666A`.
    - Acentos: borgoña editorial `#6E182F` / `#8C2340`, rosa empolvado `#D96B7B`, champagne `#C5A059` / `#9E7B3B`.
  - **`[data-theme="dark"]`:**
    - Fondos: terciopelo carbón `#110E10`, superficie elevada `#1B1619`, superficie secundaria `#241D21`, acento rubor oscuro `#2D1B22`.
    - Tinta: marfil suave `#F6EFEA`, topo claro `#D0C5C8`, texto secundario `#A99DA1`.
    - Acentos: rosa empolvado luminoso `#E88B9A`, borgoña luminoso `#D45A7C`, champagne cálido `#DFC08A`.
- **Aire, Bordes y Sombras:**
  - Preferir líneas capilares (`1px solid var(--border-subtle)`) y sombras difusas cálidas en lugar de bordes gruesos o sombras grises frías.
  - Respetar espacios respirables (whitespace editorial) entre secciones, sin saturar con emojis repetidos ni badges chillones.

## 2. Fotografía y Tarjetas de Producto
- **Tarjetas de Catálogo / Destacados:**
  - Relación de aspecto obligatoria `aspect-ratio: 3 / 4;` con `object-fit: cover; object-position: center top;` para exhibir prendas verticales completas sin recortes deformes.
  - Badges minimalistas y legibles (`Nuevo`, `Sin Stock`, `Precio Mayorista` / etiqueta promocional) con tipografía uppercase espaciada (`letter-spacing: 0.08em`).
  - Jerarquía comercial clara: Nombre editorial (serif o medium limpio) → Precio minorista protagonista → Precio mayorista (`>= 3 prendas`) visible debajo con contraste nítido.
- **Ficha de Producto (`producto.html`):**
  - Preservar `object-fit: contain` en el visor principal para mostrar cada prenda íntegra sin recortar encajes ni breteles.
  - Preservar intactos `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->`.
  - Galería con miniaturas táctiles (`>= 44px`), matriz de talles con feedback inmediato, enlace visible a Guía de Talles, bloque destacado de beneficio mayorista (`>= 3 prendas`) y sello discreto de Política Sanitaria (Prendas Sin Cambio).

## 3. Ergonomía Mobile-First (`360px` – `414px`) & Accesibilidad
- **Cero scroll horizontal:** `max-width: 100%; overflow-x: hidden;` en `html, body`.
- **Objetivos táctiles:** Mínimo `44px x 44px` en botones, chips de talle, toggles de tema, controles de carrito, filtros y acciones del backoffice.
- **Anti-FOUC:** Toda vista HTML incluye `<meta name="color-scheme" content="light dark">` y el script síncrono en `<head>` leyendo `localStorage.getItem('ba_theme')`.
- **Contratos DOM inviolables:** Nunca renombrar ni eliminar IDs, atributos `data-*` ni handlers que consumen `script.js`, `producto.js`, `ux-helpers.js`, `admin.js` y `login.js`.
- **Cero dependencias pesadas nuevas:** Mantener el stack liviano (Bootstrap 5 + CSS propio) apto para el VPS compartido.
