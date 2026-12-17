# Tasks — Spec 014 (`014-logo-natura-impacto`)

- [x] **T-01:** Asegurar soporte estático `/images/**` en `WebMvcConfig.java` (`file.images-dir` + `classpath:/static/images/` con caché 30 días) y `SecurityConfig.java` (`permitAll()` en GET/HEAD), sin rutas huérfanas. (RF-4)
- [x] **T-02:** Rediseñar `#ba-hero-natura-card` en `index.html` con `/images/logo-natura.jpg` protagonista, `onerror` fallback limpio, badge `"Consultora • Promos % OFF"`, texto `"Perfumería, cremas y cuidado diario"` y CTA `"EXPLORAR NATURA →"`. (RF-1, RF-4)
- [x] **T-03:** Actualizar `.ba-natura-hero-stage` en `natura.html` con `/images/logo-natura.jpg` protagonista, subtítulo *"Perfumería, cremas, maquillaje y cuidado diario • Stock en San Juan"* y `onerror` fallback limpio. (RF-3, RF-4)
- [x] **T-04:** Actualizar `css/ux-polish.css` con la paleta cálida naranja/terracota Natura (`#FF6B00` → `#E45700` / `#EA6A1F` → `#D95814`) e integración sin bordes bruscos del JPG cuadrado en `#ba-hero-natura-card`, `.ba-nav-natura-pill` y `natura.html` (`light` y `dark`). (RF-1, RF-2, RF-3)
- [x] **T-05:** Verificar 0 referencias a rutas obsoletas, ejecutar `node --check` (6/6 JS), verificar 0 `"boutique"` y marcadores Open Graph, ejecutar `mvn -f backend/pom.xml test` (50/50 en verde) y actualizar `tasks.md` y `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
