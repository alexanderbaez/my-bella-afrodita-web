# Spec 009 — Rediseño Estructural Editorial de la Portada (`Lencería Mi Bella Afrodita`)

> **ID:** `009-rediseno-estructural-portada`  
> **Referentes Visuales:** Lounge, Intimissimi, Caro Cuore (estética limpia, luminosa, editorial y mobile-first)  
> **Marca Oficial:** Exclusivamente **"Lencería Mi Bella Afrodita"** (0 menciones a "boutique")  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Diagnóstico y Motivación
La revisión visual del dueño de marca evidenció que los ajustes previos seguían montados sobre la misma estructura vieja:
- Hero oscuro a pantalla completa con texto y botones centrados que desperdiciaban espacio móvil.
- Isotipo circular rosado lavado/ilegible en header y footer.
- Cinta de confianza con estilos heredados de `index.css` que generaban desbordes o solapamientos al scrollear.
- Cuatro tarjetas de categorías con fotos desparejas y aspecto genérico.

Esta spec reconstruye desde cero la estructura HTML y los estilos propios de la portada (`index.html` + capa dedicada en `ux-polish.css`) con clases nuevas (`ba-*`) desacopladas del CSS heredado, manteniendo intactos el 100% de los contratos JS y los 46 tests del backend.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Nuevo Header y Logotipo Tipográfico Editorial):**  
  EL SISTEMA DEBE reemplazar el isotipo circular lavado en header y footer (de `index.html`, `productos.html` y `producto.html`) por un logotipo tipográfico nítido de dos líneas: `MI BELLA AFRODITA` en *Cormorant Garamond* (tracking amplio, semi-bold) y `LENCERÍA · SAN JUAN` en *Plus Jakarta Sans*, con contraste WCAG AA en `[data-theme="light"]` y `[data-theme="dark"]`, acompañado de buscador rápido, toggle de tema, bolsa con contador (`#cart-count`) y menú hamburguesa ordenado.

- **RF-2 (Nuevo Hero Editorial Split 2 Columnas):**  
  EL SISTEMA DEBE eliminar por completo el antiguo `.hero-editorial-banner` oscuro centrado en `index.html` y construir un Hero Split (`ba-hero`) de 2 columnas en escritorio y apilado compacto en móvil (`< 768px`):
  - Columna izquierda: Eyebrow `NUEVA COLECCIÓN · SAN JUAN`, titular `"Suavidad, calce real y diseño pensado para vos"`, subtítulo breve (minorista y mayorista automático desde 3 prendas surtidas), 1 CTA principal sólido en borgoña (`"Ver Colección"` → `productos.html`) y 1 enlace secundario limpio (`"Precios Mayoristas x3"` → `#beneficio-mayorista`).
  - Columna derecha: Fotografía vertical `4:5` en marco editorial limpio con esquinas suaves y tarjeta flotante sutil (`"Envíos discretos en el día · San Juan"`).

- **RF-3 (Cinta de Confianza Contenida sin Superposiciones):**  
  EL SISTEMA DEBE reemplazar la vieja cinta de confianza por un componente contenido (`ba-trust-strip`, `overflow: hidden`, `position: relative`, `z-index: 1`) que nunca pise el navbar al scrollear, con 3 pilares breves e iconos finos: `Envíos en el día en San Juan`, `Empaque 100% discreto` y `Mayorista desde 3 prendas`.

- **RF-4 (Categorías Lookbook Compacto y Homogéneo):**  
  EL SISTEMA DEBE reemplazar las 4 tarjetas grandes desparejas por un lookbook editorial homogéneo (`ba-categories`) con 5 accesos (`Conjuntos`, `Bombachas`, `Masculino`, `Medias`, `Ver Todo`), proporción controlada (`3:4`), tratamiento visual uniforme (overlay cálido sutil) y tipografía editorial limpia debajo/en la base, desplazable horizontalmente con `scroll-snap` en móvil (`< 768px`) y en 5 columnas limpias en escritorio.

- **RF-5 (Vitrina "Favoritos de la Semana" Moderna):**  
  EL SISTEMA DEBE refinar las tarjetas de `#featured-products-home` y `#contenedor-productos` (en `script.js` y `ux-polish.css`) eliminando bordes y sombras pesadas, con superficie limpia, foto `3:4` con zoom suave en hover, badge discreto, nombre de prenda, talles legibles, precio minorista claro, línea de precio mayorista (`3+ prendas: $X c/u`) y botón táctil limpio (`Elegir talle`), en 2 columnas perfectas (`gap: 12px`) en `< 576px`.

- **RF-6 (Nueva Sección Propuesta Mayorista `#beneficio-mayorista`, Reseñas y Footer Limpio):**  
  EL SISTEMA DEBE incorporar la sección `#beneficio-mayorista` explicando en 3 pasos simples cómo funciona el descuento automático al llevar 3+ prendas surtidas con CTA directo a `productos.html`; conservar las reseñas con estrellas oro champagne (`var(--gold-champagne)`), sello verificado sutil y carrusel táctil en móvil; y presentar un footer compacto y alineado con el nuevo logotipo tipográfico, enlaces al Centro de Confianza y redes sociales.

---

## 3. Guardarraíles Técnicos
- **RNF-1:** 0 menciones a `"boutique"` en todos los archivos visibles de la tienda.
- **RNF-2:** Cero ruptura de IDs, handlers ni contratos DOM de `script.js`, `producto.js`, `ux-helpers.js`, `admin.js`, `login.js`, y marcadores `<!-- METATAGS_PRODUCTO_START/END -->` intactos en `producto.html`.
- **RNF-3:** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` 46/46 tests en verde contra `bella_afrodita_test`.
