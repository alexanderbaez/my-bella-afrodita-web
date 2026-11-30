# Plan Técnico — Spec 004 (`004-limpieza-huerfanos-y-modales`)

## 1. Decisiones de Diseño

### 1.1 Eliminación de Activos Huérfanos (RF-1)
- Búsqueda global previa en `backend/src`:
  - `css/catalogo-conjuntos.css`: 0 referencias en todo el repositorio.
  - `css/styles.css`: referenciado únicamente por `catalogo.html`.
  - `catalogo.html`: sin enlaces en HTML/JS; listado en `SecurityConfig.java` (`permitAll`) y verificado en `PublicRoutesSecurityTest.java` con `assertPublic` (el cual verifica `status != 401 && status != 403`). Al eliminar `catalogo.html` sin alterar `SecurityConfig.java`, cualquier petición a `/catalogo.html` devuelve `404 Not Found` (público, sin redirigir a login ni romper `PublicRoutesSecurityTest`), respetando además la regla de no alterar `SecurityConfig` sin necesidad.

### 1.2 Renderizador Compartido en `ux-helpers.js` (RF-2 y RF-3)
- `js/ux-helpers.js` se carga inmediatamente antes de `js/script.js` y `js/producto.js` en las 3 vistas públicas (`index.html`, `productos.html`, `producto.html`), y NO se carga en `login.html` ni `admin.html`.
- Se añadirá la función `window.inyectarComponentesCompartidos()` en `ux-helpers.js` que:
  1. Comprueba por ID (`cart-drawer`, `modalGuiaMedidas`, `modalCentroConfianza`) antes de inyectar mediante `document.body.insertAdjacentHTML('beforeend', ...)`.
  2. Unifica la versión más completa de cada componente:
     - `#cart-drawer-overlay` + `#cart-drawer`: conserva la estética editorial boutique de `index.html` (`var(--color-secondary)`, `var(--bg-rose-subtle)`, `var(--gold-dark)`) y el 100% de los IDs esperados por `script.js` (`drawer-cart-count`, `cart-items-container`, `ux-wholesale-progress-container`, `ux-progress-text`, `ux-progress-percent`, `ux-progress-bar-fill`, `cart-items`, `drawer-shipping-badge`, `card-ship-moto`, `ux-savings-container`, `ux-savings-amount`, `drawer-subtotal`, `drawer-shipping-cost`, `cart-total`).
     - `#modalGuiaMedidas`: tabla completa de talles en cm (Conjuntos & Corpiños, Bombachas & Colaless, Boxers Masculinos) con IDs canónicos (`#tab-conjuntos`, `#tab-bombachas`, `#tab-hombres`).
     - `#modalCentroConfianza`: pestañas con los IDs exactos invocados por `abrirCentroConfianza(tabName)` en `script.js` (`#tab-higiene-btn`, `#tab-cuidados-btn`, `#tab-faq-btn`), la **Política Sanitaria: Prendas Sin Cambio**, los 4 consejos de cuidado de lencería y las 3 preguntas frecuentes completas de `producto.html`.
  3. Se ejecuta sincrónicamente al evaluarse `ux-helpers.js` si `document.body` existe (caso estándar al final de `<body>`), o en `DOMContentLoaded` como fallback, garantizando que el DOM esté listo antes de cualquier handler de `script.js` o `producto.js`.
- Se remueven los bloques duplicados de `index.html`, `productos.html` y `producto.html`, dejando un comentario breve indicando que son inyectados por `js/ux-helpers.js`.

### 1.3 Desacoplamiento de Correo Hardcodeado (RF-4)
- `login.html`: cambiar `placeholder="lopezandre26@gmail.com"` a `placeholder="admin@ejemplo.com"`.
- `login.js`: eliminar la rama `else if (emailInput) { emailInput.value = 'lopezandre26@gmail.com'; }`.
- `admin.html`: cambiar el contenido inicial de `#admin-user-email` de `lopezandre26@gmail.com` a `Administrador` (ya que `admin.js` lo sobreescribe con `adminUser.email` al resolver `/api/auth/me`).
- `script.js`: cambiar el fallback `${data.email || 'lopezandre26@gmail.com'}` en `renderizarAdminQuickBar` por `${data.email || 'Administrador'}`.

---

## 2. Archivos Afectados
- **Eliminar:**
  - `backend/src/main/resources/static/catalogo.html`
  - `backend/src/main/resources/static/css/catalogo-conjuntos.css`
  - `backend/src/main/resources/static/css/styles.css`
- **Modificar:**
  - `backend/src/main/resources/static/js/ux-helpers.js`
  - `backend/src/main/resources/static/index.html`
  - `backend/src/main/resources/static/productos.html`
  - `backend/src/main/resources/static/producto.html`
  - `backend/src/main/resources/static/login.html`
  - `backend/src/main/resources/static/js/login.js`
  - `backend/src/main/resources/static/admin.html`
  - `backend/src/main/resources/static/js/script.js`
  - `MEMORY.md`

---

## 3. Estrategia de Verificación
1. `node --check` sobre los 5 archivos JS en `backend/src/main/resources/static/js/`.
2. Búsqueda global confirmando 0 ocurrencias de `lopezandre26@gmail.com` en `static/` y 0 bloques duplicados de `#cart-drawer`, `#modalGuiaMedidas` y `#modalCentroConfianza` en `index.html`, `productos.html` y `producto.html`.
3. Verificar que `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->` siguen intactos en `producto.html`.
4. `mvn -f backend/pom.xml test` con 46/46 tests en verde contra `bella_afrodita_test`.
5. Revisión de `git status` para confirmar repositorio limpio sin temporales.
