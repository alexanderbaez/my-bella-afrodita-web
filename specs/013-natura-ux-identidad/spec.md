# Spec 013 — UX e Identidad Editorial de Espacio Natura (`013-natura-ux-identidad`)

## 1. Contexto y Objetivo
Elevar la visibilidad, deseabilidad y coherencia visual de **Espacio Natura** dentro de **Lencería Mi Bella Afrodita** (cero menciones a "boutique"), garantizando que cualquier visitante en celular o escritorio descubra de inmediato la propuesta Natura, perciba una identidad botánica editorial propia en `natura.html` y experimente un footer 100% unificado en toda la plataforma.

## 2. Requisitos Funcionales (EARS)
- **RF-1 (Píldora Destacada en Cabecera y Menú Móvil):** En todas las páginas públicas (`index.html`, `productos.html`, `producto.html`, `natura.html`), el enlace `ESPACIO NATURA` DEBE mostrarse como una píldora editorial destacada (`ba-nav-natura-pill`) con ícono botánico sutil (`fa-leaf`), borde y fondo tintado en tonos oliva/salvia + acento champagne/terracota cálido y micro-brillo en hover, compatible con `[data-theme="light"]` y `[data-theme="dark"]` y visible tanto en navbar desktop como en menú colapsado móvil.
- **RF-2 (Tarjeta Espacio Natura en el Hero de Portada):** Dentro de `#ba-hero-section` en `index.html`, junto al bloque visual del lookbook (`#ba-hero-stage`), DEBE existir una tarjeta visual dedicada `#ba-hero-natura-card` con estética botánica Natura, badge `"NUEVO • ESPACIO NATURA"`, título *"Perfumería, cremas y cuidado diario"*, subtítulo *"Promociones % OFF • Sumalos a tu bolsa en un solo envío"* y CTA `"Explorar Natura →"` apuntando a `./natura.html`.
  - En Desktop (`>= 992px`), DEBE integrarse en composición dual junto al lookbook sin romper la altura ni tapar a la modelo.
  - En Celular (`360px–767px`), DEBE ser visible inmediatamente junto/debajo compacta del bloque visual del Hero sin requerir scroll largo.
- **RF-3 (Rediseño Editorial Completo de `natura.html` y `natura.js`):**
  - **Hero Editorial Botánico:** Banner inmersivo con paleta Natura (oliva profundo, terracota cálido, crema sedoso y oro champagne), ornamento botánico SVG sutil, luz ambiental reactiva al cursor en tonos cálidos Natura (en puntero fino, respetando `prefers-reduced-motion`), y pills de propuesta de valor (*"Stock inmediato en San Juan"*, *"Descuentos % OFF de ciclo"*, *"Envío unificado con Lencería"*).
  - **4 Tarjetas Visuales de Universos Natura:** Antes del buscador, mostrar 4 tarjetas interactivas para **`Perfumería`**, **`Cuerpo e Hidratación`**, **`Rostro / Maquillaje`** y **`Cabello`** con ícono editorial, descripción breve y contador dinámico de productos disponibles, filtrando el catálogo al hacer clic (y toggle a "Todos" al volver a tocar o desde la barra).
  - **Estado Vacío Inteligente:** Cuando haya 0 productos cargados, reemplazar el recuadro punteado y CTA de lencería por una tarjeta editorial de Espacio Natura con CTA principal a **WhatsApp** (*"Consultar catálogo y encargos Natura por WhatsApp"*) y enlace secundario discreto a Lencería.
  - **Tarjetas de Producto Natura:** Mostrar etiqueta de línea Natura, badge destacado de `% OFF` en tono botánico/terracota (nunca badge mayorista x3), precio anterior tachado + precio final y botón `"Agregar a mi bolsa"`.
- **RF-4 (Unificación Estricta del Footer):** Las 4 vistas públicas (`index.html`, `productos.html`, `producto.html`, `natura.html`) DEBEN compartir exactamente la misma estructura `<footer class="footer-lenceria ba-footer">`, mismos estilos (`index.css`, `ux-polish.css`) y botón flotante `.whatsapp-flotante`, eliminando desalineaciones en desktop y móvil.

## 3. Requisitos No Funcionales
- **RNF-1 (Cero dependencias nuevas / Rendimiento VPS):** 100% HTML/CSS/Vanilla JS + SVG inline liviano; `node --check` 0 errores en los 6 JS.
- **RNF-2 (Accesibilidad y Mobile-First):** Contraste WCAG AA (`>= 4.5:1`) en `light` y `dark`, objetivos táctiles `>= 44px`, cero desbordamiento horizontal en `360px–430px`.
- **RNF-3 (Integridad Backend & Marca):** 50/50 tests Maven en verde, marcadores `<!-- METATAGS_PRODUCTO_START/END -->` intactos en `producto.html`, 0 menciones a `"boutique"` en `static/`.
