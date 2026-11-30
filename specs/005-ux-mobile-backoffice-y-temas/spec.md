# Spec 005 — UX Mobile-First del Backoffice, Ergonomía Táctil y Sistema Hermético de Temas Light/Dark

> **ID:** `005-ux-mobile-backoffice-y-temas`  
> **Origen:** Hallazgos **H-04**, **H-05** y oportunidades de ergonomía táctil de `docs/AUDITORIA_COMPLETA.md`  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Contexto y Objetivo
La auditoría integral identificó tres brechas clave de experiencia móvil y accesibilidad en **Mi Bella Afrodita**:
1. **Backoffice en móvil (H-05):** Las tablas de Productos, Pedidos y Reseñas en `admin.html` contienen 8–9 columnas que obligan a hacer scroll horizontal en viewports `< 576px` para llegar a acciones críticas (Editar, Borrar, Cambiar Estado, Cotizar Envío, Aprobar/Destacar).
2. **Ergonomía táctil en tienda pública:** En pantallas móviles `< 576px`, los chips de talle rápido dentro del offcanvas de filtros (`#drawer-filtro-talles-container`) y el botón limpiar búsqueda (`.btn-clear-clean`) en `productos.html` pueden quedar por debajo del mínimo WCAG AA de `44px x 44px`.
3. **Ausencia de tema oscuro hermético (H-04):** El sitio depende exclusivamente de tema claro con colores hexadecimales hardcodeados en CSS y estilos embebidos, sin soporte para `[data-theme="dark"]` ni protección anti-FOUC.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Tarjetas Móviles en Tablas del Backoffice — H-05):**  
  CUANDO el viewport sea menor a `576px` en `admin.html`, EL SISTEMA DEBE transformar las filas de `#tabla-productos`, `#tabla-pedidos` y `#tabla-resenas` en tarjetas verticales apiladas usando atributos `data-label` generados por `admin.js` y reglas responsive en `ux-polish.css`, eliminando el scroll horizontal forzado para acceder a acciones críticas (Editar, Borrar, Cambiar Estado, Cotizar Cadete, Enviar WhatsApp, Ver Detalle, Aprobar y Destacar).

- **RF-2 (Ergonomía Táctil en Backoffice y Tienda Pública):**  
  CUANDO el viewport sea menor a `576px`, EL SISTEMA DEBE garantizar un área táctil mínima de `44px` de alto en todos los controles interactivos del backoffice (pestañas `.admin-tab-btn`, selects de estado, inputs de cotización, switches y botones de acción) y un área táctil mínima de `44px x 44px` en los chips de talle del offcanvas (`#drawer-filtro-talles-container`) y el botón limpiar búsqueda (`.btn-clear-clean`) en `productos.html`.

- **RF-3 (Sistema Hermético de Temas `light` / `dark` — H-04):**  
  EL SISTEMA DEBE definir dos bloques herméticos de tokens semánticos en `ux-polish.css`:
  - `:root, [data-theme="light"]` preservando la paleta boutique editorial (marfil `#FDFBF9`/`#FAF9F6`, carbón `#2C2627`, vino `#9E2A4B`, oro champaña `#C5A059`).
  - `[data-theme="dark"]` con superficies carbón profundo (`#121011`, `#1C181A`, `#241F22`), texto marfil (`#F5EFEA`), textos secundarios legibles (`#C9BFC2`, `#A69A9E`) y acentos rosa/borgoña luminosos (`#E88796`, `#D4587A`, `#D8B982`) garantizando contraste WCAG AA >= 4.5:1 en vistas públicas, backoffice, login y modales de SweetAlert2.

- **RF-4 (Anti-FOUC y Persistencia de Preferencia de Tema):**  
  CUANDO el navegador cargue cualquiera de las 5 vistas (`index.html`, `productos.html`, `producto.html`, `admin.html`, `login.html`), EL SISTEMA DEBE incluir `<meta name="color-scheme" content="light dark">` y ejecutar un script síncrono anti-FOUC en `<head>` (siempre fuera de `METATAGS_PRODUCTO_START/END` en `producto.html`) que lea `localStorage.getItem('ba_theme')` (con fallback a `prefers-color-scheme` o `light`) y aplique `data-theme` en `<html>` antes del primer pintado.

- **RF-5 (Control Accesible de Cambio de Tema):**  
  EL SISTEMA DEBE ofrecer un botón accesible de cambio de tema (Sol/Luna, mínimo `44x44px`, con `aria-label` y `aria-pressed`) en el header de las vistas públicas (`index.html`, `productos.html`, `producto.html`) y en el navbar del panel administrativo (`admin.html`), sincronizando `localStorage` (`ba_theme`), el atributo `data-theme` y los modales de SweetAlert2.

---

## 3. Requisitos No Funcionales y Guardarraíles
- **RNF-1 (Cero Desborde Horizontal):** Cero `overflow-x` en viewports de `360px` y `414px` tanto en `light` como en `dark`.
- **RNF-2 (Integridad de Marca y SEO):** Preservar `object-fit: contain` en el visor principal de `producto.html`, marcadores `METATAGS_PRODUCTO_START/END` intactos y cero cambios en `SecurityConfig.java` o dependencias de `pom.xml`.
- **RNF-3 (Validación Obligatoria):** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` con 46/46 tests en verde contra `bella_afrodita_test`.
