# Plan Técnico — Spec 015 (`015-natura-redesign-editorial`)

## 1. Cambios de Markup (`natura.html`)
- **Hero Compacto (`.ba-natura-hero-stage`):** Layout grid de 2 columnas en desktop (`minmax(0, 1.35fr) minmax(240px, 0.85fr)`), padding compacto (`18px–26px`):
  - Izquierda: fila compacta con logo cuadrado `/images/logo-natura.jpg` (56px, con respaldo `onerror`) + badge `"ESPACIO NATURA"`, titular breve (`"Perfumería, piel y cuidado diario"`) y línea de 2 beneficios (`Stock en San Juan • Mismo envío con Lencería`).
  - Derecha: `#natura-hero-spotlight` — tarjeta visual cálida editorial por defecto (degradado terracota/naranja/crema con mensaje de ciclo y promos `% OFF`) que se enriquece automáticamente en `natura.js` con la preview del producto destacado si hay stock cargado.
- **Eliminación de Duplicados:** Borrar la sección `<section class="ba-natura-universos">` (`#natura-universos-grid`).
- **Toolbar Unificada (`.ba-natura-toolbar-unified`):** En desktop, una sola línea limpia con las píldoras de categoría (`Todos`, `Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`, cada una con `<span class="natura-pill-cnt">`) a la izquierda y buscador compacto + select de orden a la derecha; en móvil, píldoras con scroll horizontal suave + controles compactos debajo.
- **Header, Modal Detalle, Footer y WhatsApp:** Conservados 100% intactos y unificados.

## 2. Cambios de Lógica (`js/natura.js`)
- Actualizar contadores discretos en las píldoras (`#natura-pill-cnt-*`) tras cargar `/api/productos?seccion=NATURA`.
- Poblar `#natura-hero-spotlight` con el primer producto destacado (o con mayor `% OFF`) si existe al menos 1 producto en stock, permitiendo abrir su detalle rápido al hacer clic.
- Rediseñar `construirTarjetaNaturaHtml(prod)` con estándar de cosmética: lienzo `#FBF8F5` (`object-fit: contain`), micro-etiqueta de categoría, nombre 2 líneas, bloque de precio `[tachado] $final [-X% OFF]` y botón outline `"Agregar a mi bolsa"`.
- Rediseñar estado vacío a formato editorial compacto y liviano con CTA directo a WhatsApp.

## 3. Cambios de Estilos (`css/ux-polish.css`)
- Agregar Sección `21. SPEC 015 — REDISEÑO EDITORIAL COSMÉTICA ESPACIO NATURA` gobernando el Hero compacto 2 columnas, toolbar unificada en 1 línea (desktop), lienzo claro `#FBF8F5` permanente en cards (incluso en `[data-theme="dark"]`), pill `-X% OFF` inline junto al precio, botón outline con relleno suave en hover y estado vacío liviano.
