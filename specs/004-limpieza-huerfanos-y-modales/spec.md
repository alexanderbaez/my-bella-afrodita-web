# Spec 004 — Limpieza de Activos Huérfanos, Componentización de Modales y Desacoplamiento de Credenciales Visuales

> **ID:** `004-limpieza-huerfanos-y-modales`  
> **Origen:** Hallazgos **H-01**, **H-02**, **H-03** y **H-06** de `docs/AUDITORIA_COMPLETA.md`  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Contexto y Objetivo
La auditoría integral del sistema detectó deuda técnica de mantenibilidad en el frontend estático de **Mi Bella Afrodita**:
1. Existen archivos huérfanos sin enlaces activos en la navegación (`catalogo.html`, `css/catalogo-conjuntos.css`, `css/styles.css`) que generan confusión y contienen markup obsoleto.
2. Los componentes transversales de la tienda (`#cart-drawer-overlay` / `#cart-drawer`, `#modalGuiaMedidas` y `#modalCentroConfianza`) están duplicados literalmente en `index.html`, `productos.html` y `producto.html`, provocando divergencias de copy y duplicando más de 700 líneas de HTML. *(Nota de auditoría: `#modalConsultarSeguimiento` no existe en ninguna vista pública; el código de seguimiento se entrega vía checkout/WhatsApp y API `/api/ordenes/tracking/{codigo}`, por lo que no se inyecta markup inexistente).*
3. El correo personal del administrador (`lopezandre26@gmail.com`) aparece hardcodeado en `login.html`, `login.js`, `admin.html` y el fallback de la barra rápida de `script.js`.

El objetivo es sanear estos 4 hallazgos sin alterar reglas de negocio, rutas protegidas, estética editorial ni la suite de tests.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Eliminación de activos huérfanos — H-01 y H-02):**  
  EL SISTEMA DEBE eliminar del repositorio los archivos huérfanos `backend/src/main/resources/static/catalogo.html`, `backend/src/main/resources/static/css/catalogo-conjuntos.css` y `backend/src/main/resources/static/css/styles.css`, verificando previamente que ninguna vista pública ni controlador backend dependa de su contenido y manteniendo la suite de seguridad pública (`PublicRoutesSecurityTest`) 100% en verde.

- **RF-2 (Inyección compartida e idempotente de Drawer y Modales — H-03):**  
  CUANDO se cargue cualquier vista pública que incluya `js/ux-helpers.js` (`index.html`, `productos.html`, `producto.html`), EL SISTEMA DEBE inyectar una única vez en el DOM (antes de que `script.js` y `producto.js` enlacen eventos) los componentes compartidos:
  1. `#cart-drawer-overlay` y `#cart-drawer` (con todos sus IDs internos de gamificación mayorista, logística San Juan, ahorro y totales).
  2. `#modalGuiaMedidas` (con las 3 pestañas de medidas en cm: Conjuntos & Corpiños, Bombachas & Colaless, Boxers Masculinos).
  3. `#modalCentroConfianza` (con las pestañas `tab-higiene-btn`, `tab-cuidados-btn`, `tab-faq-btn` y los textos íntegros de la **Política Sanitaria: Prendas Sin Cambio**).

- **RF-3 (Idempotencia y Cero Duplicación HTML — H-03):**  
  SI alguno de los contenedores `#cart-drawer`, `#modalGuiaMedidas` o `#modalCentroConfianza` ya existe en el DOM, ENTONCES `ux-helpers.js` NO DEBE duplicarlo. Asimismo, `index.html`, `productos.html` y `producto.html` NO DEBEN contener bloques HTML estáticos duplicados de dichos componentes, preservando intactos en `producto.html` los marcadores `<!-- METATAGS_PRODUCTO_START -->` y `<!-- METATAGS_PRODUCTO_END -->`.

- **RF-4 (Desacoplamiento de correo de administrador en cliente — H-06):**  
  EL SISTEMA NO DEBE contener el literal `lopezandre26@gmail.com` en `login.html`, `login.js`, `admin.html` ni `script.js`:
  - `login.html` DEBE mostrar un placeholder genérico (`admin@ejemplo.com`).
  - `login.js` NO DEBE pre-rellenar el campo email con una dirección personal cuando `remember-me` no esté activo.
  - `admin.html` DEBE inicializar `#admin-user-email` con el texto genérico `Administrador` y poblarlo dinámicamente con `adminUser.email` desde `/api/auth/me` en `admin.js`.
  - `script.js` DEBE usar `'Administrador'` como fallback en `renderizarAdminQuickBar(data)` si `data.email` no estuviera presente.

---

## 3. Requisitos No Funcionales y Guardarraíles
- **RNF-1 (Codificación):** Todos los archivos modificados deben permanecer en UTF-8 sin BOM, sin Mojibake.
- **RNF-2 (Cero Regresiones):** `node --check` sobre los 5 archivos JS en `backend/src/main/resources/static/js/` debe pasar con 0 errores y `mvn -f backend/pom.xml test` debe pasar con **46/46 tests en verde** contra `bella_afrodita_test`.
- **RNF-3 (Cero Cambios en Seguridad/BD):** No se modifican `SecurityConfig.java`, entidades JPA ni dependencias en `pom.xml`.
