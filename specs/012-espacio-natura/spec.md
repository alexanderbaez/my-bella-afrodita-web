# Spec 012 — Espacio Natura en Lencería Mi Bella Afrodita

> **ID:** `012-espacio-natura`  
> **Marca Oficial:** Exclusivamente **"Lencería Mi Bella Afrodita"** (0 menciones a "boutique")  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-12-16  

---

## 1. Contexto y Objetivo
Incorporar **Espacio Natura** como una línea comercial independiente dentro de **Lencería Mi Bella Afrodita**, compartiendo el carrito unificado y el checkout por WhatsApp, pero con aislamiento total de catálogos, reglas de precios independientes, gestión administrativa separada en una pestaña dedicada y una página pública editorial propia (`natura.html`) + bloque de descubrimiento en portada (`index.html`).

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Modelo de Datos y Migración SQL `ddl-auto=validate`):**  
  EL SISTEMA DEBE extender la entidad `Producto` con:
  - `seccion` (`VARCHAR(20) NOT NULL DEFAULT 'LENCERIA'`, valores soportados: `"LENCERIA"` y `"NATURA"`).
  - `descuentoPorcentaje` (`INT NOT NULL DEFAULT 0`, rango validado `0` a `90`) para promociones puntuales en productos Natura.  
  EL SISTEMA DEBE incluir `specs/012-espacio-natura/migration.sql` idempotente para ejecutar en MySQL de producción antes de desplegar.

- **RF-2 (Aislamiento Estricto de Catálogos en API):**  
  - CUANDO se consulte `GET /api/productos` o `GET /api/productos/destacados` sin parámetro `seccion`, EL SISTEMA DEBE retornar exclusivamente productos con `seccion = 'LENCERIA'`.
  - CUANDO se consulte `GET /api/productos?seccion=NATURA` (y opcionalmente `&categoria=...`) o `GET /api/productos/destacados?seccion=NATURA`, EL SISTEMA DEBE retornar exclusivamente productos con `seccion = 'NATURA'`.

- **RF-3 (Reglas de Precios Independientes y Carrito Unificado en `OrdenService`):**  
  CUANDO se procese una orden en `OrdenService.crearOrden`:
  - Las unidades de productos `LENCERIA` cuentan para el umbral mayorista (`>= 3` unidades de lencería activan `precioMayorista` únicamente en ítems `LENCERIA`).
  - Los productos `NATURA` **NO** suman al umbral mayorista x3 de lencería y **NO** usan `precioMayorista`; aplican su `precioMinorista` regular o el precio promocional `precioMinorista * (100 - descuentoPorcentaje) / 100` cuando `descuentoPorcentaje > 0`.
  - El carrito unificado DEBE permitir combinar ítems `LENCERIA` y `NATURA` en una misma orden y en el mensaje de WhatsApp, detallando el `% OFF` aplicado cuando corresponda.

- **RF-4 (Pestaña Independiente "Espacio Natura" en Panel Admin):**  
  EL SISTEMA DEBE agregar una pestaña separada **`Espacio Natura`** en `admin.html` / `admin.js` (protegida bajo `ROLE_ADMIN`), permitiendo gestionar exclusivamente productos `seccion = 'NATURA'`: listado con buscador, filtro por categoría cerrada (`Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`), stock, badge de `% OFF`, alta/edición/eliminación, gestión de fotos y campo `Descuento Promocional (% OFF)` con vista previa en vivo del precio final, ocultando campos exclusivos de lencería (precio mayorista x3 y curva de talles de lencería).

- **RF-5 (Tienda Pública `natura.html`, Navegación y Bloque en Portada):**  
  - EL SISTEMA DEBE agregar el enlace **`ESPACIO NATURA`** (`/natura.html`) en el header de todas las vistas públicas (`index.html`, `productos.html`, `producto.html`, `natura.html`) y habilitar `GET`/`HEAD /natura.html` en `SecurityConfig`.
  - EL SISTEMA DEBE proveer `natura.html` (con `js/natura.js` y estilos editoriales botánico/champagne en `ux-polish.css`, soporte hermético `light`/`dark`, mobile-first `360px–1440px`) con filtros por categoría (`Todos`, `Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`), badge `% OFF` con precio tachado y precio final, vista de detalle y botón para sumar al carrito unificado.
  - EL SISTEMA DEBE agregar en `index.html` (debajo de los destacados de lencería) el bloque editorial *"Completá tu ritual • Espacio Natura"* mostrando hasta 4 productos destacados de Natura (cuando existan) y un CTA directo a `natura.html`.

---

## 3. Requisitos No Funcionales y Verificación
- **RNF-1:** Cero menciones a `"boutique"` en archivos visibles; 0 dependencias nuevas en `pom.xml`.
- **RNF-2:** Tests de integración verificando aislamiento `LENCERIA` vs `NATURA` y cálculo de orden mixta (2 lencería + 2 Natura no activa mayorista y sí aplica `% OFF` en Natura).
- **RNF-3:** `node --check` 0 errores en todos los archivos JS y `mvn -f backend/pom.xml test` 100% en verde contra `bella_afrodita_test`.
