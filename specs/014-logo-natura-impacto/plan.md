# Plan Técnico — Spec 014 (`014-logo-natura-impacto`)

## 1. Cambios de Frontend & Estilos
1. **`index.html` (`#ba-hero-natura-card`):**
   - Bloque protagonista cálido `#FF6B00` → `#E45700` con `<div class="ba-hero-natura-logo-wrap">` conteniendo `<img src="/images/logo-natura.jpg" alt="Natura" class="ba-hero-natura-logo" loading="eager" decoding="async" onerror="...">` + respaldo tipográfico `<span class="ba-natura-logo-fallback d-none">natura</span>`.
   - Debajo del logo: badge discreto `"Consultora • Promos % OFF"`, título corto `"Perfumería, cremas y cuidado diario"` y botón alto contraste `"EXPLORAR NATURA →"`.
2. **`natura.html` (`.ba-natura-hero-stage`):**
   - Incorporar el logo protagonista `/images/logo-natura.jpg` en marco cuadrado redondeado `#FF6B00` con `object-fit: contain` y `onerror` tipográfico limpio, acompañado del subtítulo `"Perfumería, cremas, maquillaje y cuidado diario • Stock en San Juan"`.
3. **`css/ux-polish.css` (Sección 20):**
   - Tokens cálidos Natura (`#FF6B00`, `#EA6A1F`, `#D95814`) herméticos para `:root, [data-theme="light"]` y `[data-theme="dark"]`.
   - Integración sin bordes bruscos del JPG cuadrado naranja de Natura dentro de `#ba-hero-natura-card` y `.ba-natura-hero-stage`.
   - Píldora `.ba-nav-natura-pill` en acento cálido naranja/terracota en `light` y `dark`.
4. **Compatibilidad de servidor (`/images/**`):**
   - `SecurityConfig.java` permite `GET` y `HEAD` en `/images/**` públicamente (sin rutas huérfanas).
   - `WebMvcConfig.java` sirve `/images/**` con caché pública de 30 días desde `file.images-dir` + `classpath:/static/images/` (o `classpath:/static/images/` en dev).

## 2. Validación
- `node --check` sobre los 6 archivos JS.
- Búsqueda estática confirmando 0 `"boutique"` y marcadores Open Graph intactos.
- `mvn -f backend/pom.xml test` → 50/50 tests en verde.
