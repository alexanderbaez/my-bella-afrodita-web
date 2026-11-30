# Spec 008 — Rediseño Visual Mobile-First e Identidad "Lencería Mi Bella Afrodita"

> **ID:** `008-rediseno-visual-mobile-first`  
> **Marca Oficial:** **Lencería Mi Bella Afrodita** (o **Mi Bella Afrodita**)  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Regla de Marca Innegociable
- La tienda se denomina exclusivamente **"Lencería Mi Bella Afrodita"** o **"Mi Bella Afrodita"**.
- Se elimina por completo cualquier ocurrencia de la palabra **"boutique"** (en textos visibles, títulos, metadatos, clases CSS, comentarios, scripts JS, `AGENTS.md`, `MEMORY.md` y `.agents/skills/frontend-boutique-ux/SKILL.md`).

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Identidad Visual, Nitidez del Logo y Eliminación del Logo Fantasma):**  
  EL SISTEMA DEBE mejorar el contraste y nitidez del logo de **Lencería Mi Bella Afrodita** en header y footer en ambos modos (`light`/`dark`) y eliminar el elemento `.manifesto-emblem` que aparecía flotando cortado entre la sección de reseñas y "Nuestra Esencia" en `index.html`.

- **RF-2 (Hero Mobile-First de Alta Conversión):**  
  EL SISTEMA DEBE reemplazar el botón verde chillón (`#198754`) de WhatsApp en el Hero de `index.html` por un botón secundario translúcido (`glass` con borde sutil acorde a borgoña/marfil/champagne), actualizar el CTA principal a *"Ver Colección"* y ajustar la altura del Hero en móvil (`< 768px`) a `62vh–70vh` con tipografía escalada (`clamp`) para mostrar titular, CTA e inicio de la siguiente sección sin scroll excesivo.

- **RF-3 (Cinta de Beneficios sin Cortes):**  
  CUANDO se visualice la cinta de beneficios en escritorio (`>= 992px`), EL SISTEMA DEBE mostrar 3 columnas equilibradas con texto 100% legible sin truncar ni desbordar; y CUANDO se visualice en móvil (`< 992px`), DEBE mostrarse como tarjetas compactas apiladas limpiamente (o carrusel con `scroll-snap`) sin cortar texto en los bordes.

- **RF-4 (Colecciones Esenciales en Carrusel Táctil Móvil):**  
  CUANDO el viewport sea `< 768px` en `index.html`, EL SISTEMA DEBE convertir las 4 tarjetas de "Colecciones Esenciales" en un carrusel horizontal deslizable con `scroll-snap-type: x mandatory` mostrando ~1.6 tarjetas a la vez (`flex: 0 0 62%`), con tratamiento visual uniforme (overlay degradado sutil en la base y marco fino).

- **RF-5 (Tarjetas de Producto 2 Columnas en Móvil y CTA "Elegir talle"):**  
  CUANDO el viewport sea `< 576px`, EL SISTEMA DEBE renderizar las grillas de productos (`#featured-products-home` y `#contenedor-productos`) en **2 columnas reales** (`grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 10px;`), reemplazando el cartel negro `FAVORITO` por una etiqueta sutil (`Destacado`), eliminando el botón circular flotante sobre la foto (`.btn-product-float-action`), añadiendo debajo del precio un botón táctil claro *"Elegir talle"* (`min-height: 40px`) y mostrando el precio mayorista como `"Llevando 3+: $X c/u"` en tono borgoña/champagne.

- **RF-6 (Reseñas, Footer y Botón Flotante WhatsApp):**  
  EL SISTEMA DEBE estilizar las estrellas de reseñas en oro champagne (`var(--gold-champagne)`), reemplazar la píldora verde brillante de "Compra verificada" por un sello sutil acorde a la paleta de marca, mostrar las reseñas en móvil (`< 768px`) como carrusel horizontal táctil (`scroll-snap`), compactar el padding excesivo del footer alineando sus 3 columnas y mantener el botón flotante de WhatsApp compacto (`48px`) y discreto.

- **RF-7 (Erradicación Global de "boutique"):**  
  EL SISTEMA NO DEBE contener ninguna ocurrencia visible ni técnica de la palabra `"boutique"` en HTML, CSS, JS, `AGENTS.md`, `MEMORY.md` ni en el contenido de la skill de diseño.

---

## 3. Guardarraíles Técnicos
- **RNF-1:** Conservar intactos todos los IDs, `data-*`, contratos DOM de `script.js`, `producto.js`, `ux-helpers.js`, `admin.js`, `login.js` y los marcadores `<!-- METATAGS_PRODUCTO_START/END -->` en `producto.html`.
- **RNF-2:** Cero desbordes horizontales (`overflow-x: hidden`) en `360px`, `390px` y `414px` en `[data-theme="light"]` y `[data-theme="dark"]`.
- **RNF-3:** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`.
