# Spec 014 — Impacto Visual con Logo Natura (`/images/logo-natura.jpg`) (`014-logo-natura-impacto`)

## 1. Contexto y Objetivo
Reemplazar la estética plana y oscura actual de **Espacio Natura** por una presencia visual cálida, luminosa e inmediatamente reconocible usando el **logo completo de Natura** (`/images/logo-natura.jpg`), preservando la marca general **"Lencería Mi Bella Afrodita"** (0 menciones a `"boutique"`).

## 2. Requisitos Funcionales (EARS)
- **RF-1 (Tarjeta `#ba-hero-natura-card` en Portada `index.html`):**
  - Eliminar el aspecto plano/oscuro y aplicar identidad cálida inspirada en Natura: degradado naranja/terracota Natura (`#FF6B00` → `#E45700`), borde luminoso sutil y contraste WCAG AA en `[data-theme="light"]` y `[data-theme="dark"]`.
  - Mostrar `/images/logo-natura.jpg` de forma protagonista en la zona superior/central de la tarjeta con `object-fit: contain` (integrado sin bordes bruscos sobre el bloque naranja cálido, sin recortes ni deformaciones en desktop ni móvil).
  - Debajo del logo: badge discreto `"Consultora • Promos % OFF"`, texto corto `"Perfumería, cremas y cuidado diario"` y botón de alto contraste `"EXPLORAR NATURA →"`.
  - Mantener composición dual junto al lookbook `#ba-hero-stage` en desktop (`>= 992px`) y vista compacta inmediata al abrir en móvil (`360px–767px`).
- **RF-2 (Píldora de Cabecera `ba-nav-natura-pill`):**
  - En las 4 vistas públicas (`index.html`, `productos.html`, `producto.html`, `natura.html`) y menú móvil, reemplazar el acento verde apagado por un **acento cálido naranja/terracota Natura** sutil (fondo tintado suave + borde cálido + punto/ícono luminoso) que haga juego real con el logo en `light` y `dark`.
- **RF-3 (Hero de `natura.html`):**
  - Mostrar `/images/logo-natura.jpg` de forma protagonista dentro de `.ba-natura-hero-stage`, acompañado del subtítulo *"Perfumería, cremas, maquillaje y cuidado diario • Stock en San Juan"*, armonizando botones, badges activos y acentos de `natura.html` con la paleta cálida naranja/terracota Natura.
- **RF-4 (Respaldo sin Imagen Rota):**
  - Todo `<img>` que apunte a `/images/logo-natura.jpg` DEBE incluir manejo `onerror` limpio que oculte el elemento roto y muestre un respaldo tipográfico elegante (`natura`), garantizando cero íconos de imagen rota si el archivo aún no fue subido al servidor.

## 3. Requisitos No Funcionales
- **RNF-1:** Cero dependencias nuevas, `node --check` 6/6 JS sin errores.
- **RNF-2:** `mvn -f backend/pom.xml test` 50/50 tests en verde.
- **RNF-3:** 0 menciones a `"boutique"` en `static/`, marcadores Open Graph intactos en `producto.html`.
