# Plan Técnico — Spec 009 (`009-rediseno-estructural-portada`)

## 1. Arquitectura Desacoplada (`ba-*`)
- Para evitar colisiones con reglas heredadas de `index.css` (que causaban solapamientos de la trust bar y el hero oscuro centrado), las nuevas secciones de `index.html` usarán clases semánticas limpias con prefijo `ba-` estilizadas en el bloque `15. REDISEÑO ESTRUCTURAL PORTADA (SPEC 009)` de `ux-polish.css`:
  - `.ba-brand-wordmark` / `.ba-brand-name` / `.ba-brand-tagline`: logotipo tipográfico editorial en header y footer (`index.html`, `productos.html`, `producto.html`).
  - `.ba-hero` / `.ba-hero-grid` / `.ba-hero-copy` / `.ba-hero-media` / `.ba-hero-frame` / `.ba-hero-float-card`: Hero split 2 columnas en escritorio y apilado compacto en móvil (`padding-top` limpio compensando header fijo, sin overlays oscuros a pantalla completa).
  - `.ba-trust-strip` / `.ba-trust-grid` / `.ba-trust-item`: cinta contenida con `overflow: hidden; position: relative; z-index: 1;` que nunca pisa el navbar (`z-index: 1030`).
  - `.ba-categories` / `.ba-cat-grid` / `.ba-cat-card` / `.ba-cat-media`: 5 accesos homogéneos (`Conjuntos`, `Bombachas`, `Masculino`, `Medias`, `Ver Todo`), 5 columnas en escritorio y carrusel horizontal `scroll-snap` en móvil (`< 768px`), con etiqueta editorial limpia debajo de la fotografía `3:4`.
  - `.ba-wholesale-band` (`#beneficio-mayorista`): bloque limpio de 3 pasos (1. Elegí 3+ prendas surtidas, 2. Descuento automático en tu bolsa, 3. Coordiná envío discreto por WhatsApp) + botón borgoña directo a `productos.html`.
  - `.ba-footer`: footer compacto de 3 columnas con logotipo tipográfico, Centro de Confianza y redes sociales.

## 2. Refinamiento de Vitrina y Tarjetas (`script.js` + `ux-polish.css`)
- Actualizar copy del precio mayorista en `script.js` (`renderizarProductos` y `cargarDestacadosInicio`) a `3+ prendas: $X c/u`.
- En `ux-polish.css`, estilizar `.product-card-lenceria` sin bordes gruesos ni sombras pesadas (superficie limpia, foto `3:4` con zoom suave `scale(1.03)` en hover, `gap: 12px` en 2 columnas `< 576px`, botón táctil limpio `Elegir talle`).

## 3. Verificación
1. `node --check` sobre los 5 archivos JS.
2. Búsqueda global de 0 `"boutique"` en `static/`.
3. Verificar marcadores Open Graph en `producto.html`.
4. `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`.
