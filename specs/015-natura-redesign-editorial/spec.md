# Spec 015 — Rediseño Editorial de Perfumería y Cosmética en Espacio Natura (`015-natura-redesign-editorial`)

## 1. Contexto y Objetivo
Eliminar la saturación visual y la duplicación de filtros en `natura.html`, logrando una página de perfumería y cosmética editorial limpia, original y de alta legibilidad tanto en `[data-theme="light"]` como en `[data-theme="dark"]`, manteniendo la identidad de **"Lencería Mi Bella Afrodita"** (0 menciones a `"boutique"`).

## 2. Requisitos Funcionales (EARS)
- **RF-1 (Hero Compacto Editorial en 2 Columnas):**
  - Reducir la altura de `.ba-natura-hero-stage` para que el catálogo comience visible dentro del primer pantallazo en desktop y con mínimo scroll en móvil (`360px–414px`).
  - Columna izquierda: badge discreto `"ESPACIO NATURA"`, logo `/images/logo-natura.jpg` (con respaldo `onerror` tipográfico limpio), titular breve y beneficios en una sola línea (`Stock en San Juan • Mismo envío con Lencería`).
  - Columna derecha: tarjeta visual destacada de acento cálido (degradado editorial terracota/naranja/crema o preview dinámico del primer producto destacado cuando exista stock).
- **RF-2 (Barra de Categorías Única y Unificada):**
  - Remover por completo el bloque duplicado de 4 tarjetas grandes (`#natura-universos-grid`).
  - Mantener una sola barra de herramientas unificada: fila horizontal deslizable de píldoras (`Todos`, `Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`) con contador discreto dinámico, junto al buscador compacto y selector de orden en la misma línea en desktop (y apilados limpios en móvil).
- **RF-3 (Cards de Producto con Estándar de Cosmética):**
  - Zona de imagen con lienzo claro suave (`#FBF8F5`) permanente incluso en `[data-theme="dark"]`, bordes redondeados, `padding` interno cómodo y `object-fit: contain` para que frascos, perfumes y cremas destaquen sin recortarse ni perderse en fondo oscuro.
  - Jerarquía limpia: (1) micro-etiqueta de categoría en mayúsculas sutiles, (2) nombre en máximo 2 líneas (`line-clamp`), (3) bloque de precio con precio anterior tachado (si `descuentoPorcentaje > 0`), precio final protagonista y pill compacto `-X% OFF` cálido a la derecha del precio, y (4) botón outline `"Agregar a mi bolsa"` con relleno suave en hover conectado al carrito unificado (sin activar mayorista x3).
- **RF-4 (Estado Vacío Editorial Liviano):**
  - Cuando haya 0 productos en la categoría o en toda la sección, mostrar un bloque compacto y sobrio (sin bordes punteados ni cajas sobredimensionadas) con texto breve y botón directo a WhatsApp para consultar stock/encargos del ciclo.
- **RF-5 (Coherencia de Plataforma):**
  - Conservar intactos el header con `.ba-nav-natura-pill`, el footer unificado (`<footer class="footer-lenceria ba-footer">`) y el botón flotante `.whatsapp-flotante`.

## 3. Requisitos No Funcionales
- **RNF-1:** Cero dependencias nuevas, `node --check` 6/6 JS sin errores.
- **RNF-2:** `mvn -f backend/pom.xml test` 50/50 tests en verde.
- **RNF-3:** 0 menciones a `"boutique"` en `static/`, objetivos táctiles `>= 44px` y cero desborde horizontal en `360px–414px`.
