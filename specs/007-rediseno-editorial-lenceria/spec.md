# Spec 007 — Rediseño Editorial de Alta Costura para Lencería Boutique (`Mi Bella Afrodita`)

> **ID:** `007-rediseno-editorial-lenceria`  
> **Skill de Referencia:** `.agents/skills/frontend-boutique-ux/SKILL.md`  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Diagnóstico Visual Previo
1. **Atmósfera y señalética en portada (`index.html`):** Presencia de emojis nativos de sistema (`🛵`, `📦`, `💬`, `💕`) en Hero, cinta de confianza y botón de reseñas que rompen la consistencia tipográfica editorial entre sistemas operativos, además de estilos inline (`background-color: #FFFFFF`) en `#destacados`.
2. **Tarjetas de producto (`script.js` + `index.css`/`ux-polish.css`):** Los talles disponibles calculados en `script.js` (`tallesHtml`) no se renderizaban sobre la base de la foto; el precio mayorista aparecía comprimido al costado del minorista sin jerarquía escalonada; faltaba reforzar `aspect-ratio: 3 / 4; object-fit: cover; object-position: center top;` de forma uniforme en catálogo y destacados.
3. **Ficha de producto (`producto.html` + `producto.js`):** Faltaba el sello discreto de **Política Sanitaria: Prendas Sin Cambio** dentro del bloque de confianza (con acceso directo al modal `#modalCentroConfianza`), y algunos componentes específicos de `producto.css` (`.wholesale-incentive-badge`, `.pdp-trust-card`, `.pdp-wa-link`, `.zoom-hint-badge`) necesitaban adaptación completa para `[data-theme="dark"]`.
4. **Coherencia entre `light` y `dark` en tienda, login y backoffice:** Paleta refinable hacia tonos de alta costura (marfil cálido + borgoña profundo + champagne en `light`; terciopelo oscuro `#110E10` + rosa empolvado `#E88B9A` + champagne `#DFC08A` + marfil suave `#F6EFEA` en `dark`), y ausencia de botón de tema en `login.html`.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Paleta Editorial Hermética Light/Dark — WCAG AA >= 4.5:1):**  
  EL SISTEMA DEBE refinar los bloques herméticos `:root, [data-theme="light"]` (marfil cálido `#FAF7F4`, borgoña profundo `#6E182F`, champagne `#C5A059`, tinta carbón `#1F1A1C`) y `[data-theme="dark"]` (terciopelo oscuro `#110E10`, superficies `#1B1619`/`#241D21`, rosa empolvado `#E88B9A`, champagne `#DFC08A`, marfil suave `#F6EFEA`) en `ux-polish.css`, garantizando contraste >= 4.5:1 en vistas públicas, ficha de producto, drawer, SweetAlert2, `login.html` y `admin.html`.

- **RF-2 (Tarjetas de Producto 3:4 y Jerarquía Comercial):**  
  CUANDO se rendericen tarjetas de producto en `productos.html` y en `#featured-products-home` de `index.html`, EL SISTEMA DEBE exhibir fotografía en proporción `aspect-ratio: 3 / 4` (`object-fit: cover; object-position: center top;`), badges minimalistas (`Nuevo`/etiqueta, `Agotado` si sin stock, indicador de precio mayorista), barra translúcida de talles disponibles en la base de la imagen, nombre editorial, precio minorista protagonista y precio mayorista (`>= 3 prendas`) claro debajo.

- **RF-3 (Hero Editorial, Categorías Táctiles y Confianza Sobria en `index.html`):**  
  EL SISTEMA DEBE reemplazar los emojis informales del Hero, cinta de beneficios y CTA de reseñas por iconografía fina Font Awesome 6.5, eliminar estilos inline conflictivos en `#destacados` y refinar la tipografía editorial (*Cormorant Garamond* + *Plus Jakarta Sans*), el aire entre secciones y las tarjetas táctiles de categorías.

- **RF-4 (Ficha de Producto Boutique en `producto.html` / `producto.js`):**  
  CUANDO se renderice la ficha de producto, EL SISTEMA DEBE preservar `object-fit: contain` en el visor principal y los marcadores `<!-- METATAGS_PRODUCTO_START -->` / `<!-- METATAGS_PRODUCTO_END -->`, ofreciendo galería limpia con miniaturas táctiles (`>= 44px`), matriz de talles con feedback inmediato, enlace a Guía de Talles, bloque de beneficio mayorista (`>= 3 prendas`) y un sello discreto de **Política Sanitaria (Prendas Sin Cambio)** enlazado a `abrirCentroConfianza('higiene')`.

- **RF-5 (Drawer de Carrito, Login y Refinamiento Coherente de Backoffice):**  
  EL SISTEMA DEBE refinar el drawer de carrito (`ux-helpers.js` + `ux-polish.css`) con barra de progreso mayorista elegante y CTA WhatsApp de alta conversión, añadir un toggle de tema discreto (`44x44px`) en `login.html` y armonizar las superficies, pestañas y acentos de `admin.html` con la nueva paleta editorial en ambos modos.

---

## 3. Requisitos No Funcionales y Guardarraíles
- **RNF-1 (Cero Ruptura de Lógica JS):** Conservar el 100% de IDs, clases funcionales, atributos `data-*` y callbacks de `script.js`, `producto.js`, `ux-helpers.js`, `admin.js` y `login.js`.
- **RNF-2 (Cero Dependencias Nuevas):** Mantener Bootstrap 5 + CSS propio ligero, apto para VPS compartido.
- **RNF-3 (Validación Obligatoria):** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` con 46/46 tests en verde contra `bella_afrodita_test`.
