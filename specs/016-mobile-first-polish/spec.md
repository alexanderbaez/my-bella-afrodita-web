# Spec 016 — Pulido Mobile-First (360px–767px) (`016-mobile-first-polish`)

## 1. Contexto y Objetivo
Optimizar la experiencia responsive móvil (`360px–767px`) de **Lencería Mi Bella Afrodita** (0 menciones a `"boutique"`) manteniendo intacto el diseño de escritorio (`>= 992px`), reduciendo la altura del header, priorizando la foto del Hero en el primer pantallazo (`384x830`) y compactando bloques verticales largos.

## 2. Requisitos Funcionales (EARS)
- **RF-1 (Header Móvil en 1 Sola Fila `< 768px`):**
  - Mantener el logotipo `"MI BELLA AFRODITA"` compacto a la izquierda y los 4 íconos (tema, búsqueda, bolsa, menú) alineados a la derecha en la misma fila horizontal, logrando una altura total de navbar de `~56–64px` sin saltar a segunda fila en `360px–414px`.
  - En la barra superior de anuncios (`.promo-announcement-bar`), evitar textos cortados en `360px–390px` mediante variantes cortas legibles en una sola línea en móvil sin truncar palabras.
- **RF-2 (Hero Mobile-First Visual en Primer Pantallazo `< 768px`):**
  - En un viewport de `384x830`, el título, la fila de CTAs, las píldoras de lookbook y gran parte de la foto de la modelo DEBEN ser visibles sin hacer scroll.
  - Título `H1` compacto (máx. 2 líneas fluidas con `clamp()`).
  - Reemplazar el párrafo largo de 4 líneas por una línea breve en móvil (`"Minorista y mayorista desde 3 prendas surtidas."`).
  - Ubicar el botón `"VER COLECCIÓN →"` compacto junto al enlace `"MAYORISTA X3"` en una sola fila horizontal.
  - Convertir `#ba-hero-tabs` en una única fila horizontal deslizable (`overflow-x: auto; flex-wrap: nowrap; white-space: nowrap;`), sin salto a 2 líneas.
  - Conservar `#ba-hero-natura-card` compacta inmediatamente debajo de la foto de la modelo.
- **RF-3 (Compactación de Bloques Verticales en Móvil `< 768px`):**
  - Transformar `.ba-trust-strip` (3 beneficios) en un carrusel horizontal compacto (`scroll-snap-type: x mandatory`) con padding reducido.
  - Compactar `.ba-wholesale-band` (`01`, `02`, `03`) reduciendo padding y márgenes internos en móvil para que los 3 pasos se lean de un vistazo en menos de una pantalla.
- **RF-4 (Estabilidad Móvil y Botón WhatsApp):**
  - Cero scroll horizontal (`overflow-x: hidden`) en `360px`, `384px`, `390px` y `414px`.
  - Botón flotante de WhatsApp discreto en móvil sin tapar precios ni botones críticos de la última card visible.

## 3. Requisitos No Funcionales
- **RNF-1:** Diseño desktop (`>= 992px`) intacto; 0 dependencias nuevas.
- **RNF-2:** `node --check` 6/6 JS sin errores; `mvn -f backend/pom.xml test` 50/50 tests en verde.
- **RNF-3:** 0 menciones a `"boutique"` en `static/`, `METATAGS_PRODUCTO_START/END` intactos en `producto.html`.
