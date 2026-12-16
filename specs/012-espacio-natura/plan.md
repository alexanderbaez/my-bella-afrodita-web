# Plan Técnico — Spec 012 (`012-espacio-natura`)

## 1. Persistencia y Migración SQL
- **`Producto.java`:**
  - `seccion`: `@Column(name = "seccion", nullable = false, length = 20)` con `@Builder.Default private String seccion = "LENCERIA";`.
  - `descuentoPorcentaje`: `@Min(0) @Max(90) @Column(name = "descuento_porcentaje", nullable = false)` con `@Builder.Default private Integer descuentoPorcentaje = 0;`.
  - `@PrePersist` / `@PreUpdate` para normalizar `seccion` (`"NATURA"` o `"LENCERIA"` por defecto) y `descuentoPorcentaje` (`0..90`).
  - Método helper `@JsonProperty(value = "precioFinal", access = JsonProperty.Access.READ_ONLY)` calculando el precio efectivo de venta al público (con `% OFF` si `NATURA` y `descuentoPorcentaje > 0`).
- **`specs/012-espacio-natura/migration.sql`:**
  - Script SQL idempotente (verificando `INFORMATION_SCHEMA.COLUMNS`) para agregar `seccion VARCHAR(20) NOT NULL DEFAULT 'LENCERIA'` y `descuento_porcentaje INT NOT NULL DEFAULT 0` en `productos`.

## 2. Backend (`ProductoRepository`, `ProductoService`, `ProductoController`, `OrdenService`, `SecurityConfig`)
- **`ProductoRepository`:**
  - `findBySeccionIgnoreCase(String seccion)`
  - `findBySeccionIgnoreCaseAndCategoriaIgnoreCase(String seccion, String categoria)`
  - `findBySeccionIgnoreCaseAndDestacadoInicioTrue(String seccion)`
- **`ProductoService` y `ProductoController`:**
  - `GET /api/productos?seccion=...&categoria=...` → si `seccion` es null/blank, usa `"LENCERIA"`.
  - `GET /api/productos/destacados?seccion=...` → si `seccion` es null/blank, usa `"LENCERIA"`.
  - `crearProducto` y `actualizarProducto` normalizan `seccion` y `descuentoPorcentaje`, y limpian `precioMayorista = null` cuando `seccion = 'NATURA'`.
- **`OrdenService`:**
  - Primero carga todos los productos (ordenados por `productoId` ascendente con `findByIdForUpdate` para mantener prevención de deadlocks).
  - Cuenta `unidadesLenceria` exclusivamente sobre ítems cuya `producto.getSeccion()` sea `"LENCERIA"` (ignorando `"NATURA"`).
  - `esMayorista = unidadesLenceria >= 3`.
  - Para cada ítem:
    - Si `NATURA`: precio unitario = `descuentoPorcentaje > 0 ? precioMinorista * (100 - desc) / 100 : precioMinorista`. Nunca aplica `precioMayorista`. Si tiene `% OFF`, incluye etiqueta ` (X% OFF)` en `productoNombre` o en el resumen de WhatsApp para claridad total del cliente.
    - Si `LENCERIA`: mantiene regla intacta (`esMayorista && precioMayorista > 0 ? precioMayorista : precioMinorista`).
  - `descuentoMayorista` refleja el ahorro total (mayorista en lencería + promocional Natura) para que `subtotal - descuento = totalPrendas`.
- **`SecurityConfig`:**
  - Permitir `GET` y `HEAD` en `/natura.html` junto al resto de vistas públicas.

## 3. Panel de Administración (`admin.html`, `admin.js`)
- Nueva pestaña `#tab-btn-natura` ("Espacio Natura") y sección `#seccion-natura` independiente de `#seccion-productos`, `#seccion-pedidos` y `#seccion-resenas`.
- Tabla `#tabla-natura` (responsive mobile-first en `< 576px` con `data-label`), buscador, filtro de categorías cerradas (`Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`), stat cards propias (`Total Natura`, `En Stock`, `Con % OFF`, `Sin Stock`) y modal dedicado `#modalNatura` con campo `Descuento Promocional (% OFF)` (`0`–`90`), vista previa en vivo del precio final, carga/gestión de fotos reutilizando `/api/upload`, y sin campos de precio mayorista ni talles de lencería.

## 4. Tienda Pública (`natura.html`, `js/natura.js`, `js/script.js`, `index.html`, `productos.html`, `producto.html`, `css/ux-polish.css`)
- Enlace `ESPACIO NATURA` (`./natura.html`) en el navbar de las 4 vistas públicas.
- `natura.html` + `js/natura.js`:
  - Paleta editorial armonizada con acento botánico salvia/oliva + champagne (`light` y `dark`).
  - Filtros de categoría (`Todos`, `Perfumería`, `Cuerpo e Hidratación`, `Rostro / Maquillaje`, `Cabello`), búsqueda, badge `% OFF` con precio tachado + precio final, modal/detalle rápido de producto y botón "Sumar a la bolsa".
- Carrito unificado (`script.js`):
  - Cada ítem guarda `seccion` (`'LENCERIA'` o `'NATURA'`) y `descuentoPorcentaje`.
  - `calcularTotalCarrito()` cuenta `unidadesLenceria` únicamente sobre ítems `LENCERIA` para la barra de progreso mayorista x3; los ítems `NATURA` aplican su `% OFF` individual y muestran su badge promocional en el drawer y en el mensaje de WhatsApp.
- Portada (`index.html` + `script.js`):
  - Bloque editorial `#espacio-natura-home` (*"Completá tu ritual • Espacio Natura"*) debajo de `#destacados`, ocultándose automáticamente si no hay productos Natura cargados, o mostrando hasta 4 destacados con botón directo a `natura.html`.

## 5. Tests de Integración
- Nueva clase `EspacioNaturaIntegrationTest`:
  1. `aislamientoCatalogoLenceriaYNatura`: verifica que `GET /api/productos` y `/destacados` sin parámetro solo devuelvan `LENCERIA`, y `?seccion=NATURA` solo devuelva `NATURA` (con y sin filtro de categoría).
  2. `ordenMixtaNoActivaMayoristaYAplicaDescuentoNatura`: crea orden con 2 prendas `LENCERIA` + 2 productos `NATURA` (uno con `20% OFF` y otro con `0% OFF`), verifica `esMayorista == false`, precios de lencería a tarifa minorista y precio promocional exacto en Natura.
  3. `ordenMixtaConTresLenceriaActivaMayoristaSoloEnLenceria`: crea orden con 3 prendas `LENCERIA` + 1 producto `NATURA` (`10% OFF`), verifica `esMayorista == true`, tarifa mayorista solo en lencería y `10% OFF` en Natura.
