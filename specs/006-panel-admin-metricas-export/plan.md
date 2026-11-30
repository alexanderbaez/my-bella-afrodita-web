# Plan Técnico — Spec 006 (`006-panel-admin-metricas-export`)

## 1. Manejo Seguro de Fechas (`America/Argentina/San_Juan`)
- Definir constante `TZ_SAN_JUAN = 'America/Argentina/San_Juan'` en `admin.js`.
- Helpers puros sin uso de `toISOString().slice(0, 10)`:
  - `obtenerFechaIsoSanJuan(dateObj)`: usa `Intl.DateTimeFormat('en-CA', { timeZone: TZ_SAN_JUAN, year: 'numeric', month: '2-digit', day: '2-digit' }).format(dateObj)` → retorna `YYYY-MM-DD`.
  - `sumarDiasFechaIso(yyyyMmDd, deltaDias)`: opera sobre año/mes/día calendario sin desplazar zonas horarias para calcular `"Últimos 7 días"` (hoy - 6 días hasta hoy) y `"Este mes"` (`YYYY-MM-01` hasta hoy).
  - `extraerFechaOrdenSanJuan(fechaCreacion)`: si el string comienza con `YYYY-MM-DD` sin indicador de zona (`Z` o `±HH:MM`), toma `slice(0, 10)` (el backend persiste en `America/Argentina/San_Juan`); si trae offset/UTC, convierte con `obtenerFechaIsoSanJuan(new Date(fechaCreacion))`.
  - `formatearFechaSanJuan(fechaCreacion)`: formatea en `DD/MM/YYYY HH:mm` con `es-AR`.

## 2. UI en `admin.html` (`#seccion-pedidos`)
- En la barra de herramientas de Pedidos:
  - Fila 1: Buscador de texto (`#filtro-pedidos-busqueda`), selector de estado (`#filtro-pedidos-estado`), botón "Exportar CSV" (`#btn-exportar-csv`, `min-height: 44px`).
  - Fila 2: Selectores de fecha "Desde" (`#filtro-pedidos-desde`) y "Hasta" (`#filtro-pedidos-hasta`), grupo de atajos rápidos (`.btn-date-preset` para `hoy`, `7dias`, `mes`, `todo`) y contador de pedidos mostrados (`#contador-pedidos-mostrados`).
- Bloque visual compacto `#panel-top-prendas` antes de la tabla de órdenes:
  - Encabezado con ícono, título "Top 5 Prendas Más Vendidas", subtítulo de alcance ("Órdenes activas del período — excluye canceladas") y cuerpo `#top-prendas-body` con tarjetas/filas responsivas y estado vacío limpio.

## 3. Lógica en `admin.js`
- Variable de estado `listaOrdenesFiltradas = []`.
- `aplicarAtajoFechaPedidos(preset)`: calcula fechas en San Juan, actualiza inputs `#filtro-pedidos-desde` / `#filtro-pedidos-hasta`, resalta botón activo y llama `filtrarYRenderizarPedidos()`.
- Al editar manualmente cualquiera de los inputs de fecha, se desactiva el preset visual y se vuelve a filtrar.
- `filtrarYRenderizarPedidos()` ejecuta en orden:
  1. Filtra `listaOrdenes` por texto, estado y rango `[desde, hasta]`.
  2. Guarda `listaOrdenesFiltradas = filtrados`.
  3. Llama `actualizarMetricasPedidos(filtrados)` (conservando `#badge-pedidos-count` global).
  4. Llama `renderizarTopPrendasVendidas(filtrados)`.
  5. Llama `renderizarTablaPedidos(filtrados)`.
- `exportarPedidosCsv()`: construye las filas con `\uFEFF` + cabecera de 12 columnas + delimitador `;` + escape RFC 4180 + protección contra formula injection, y dispara descarga `ventas-bella-afrodita-YYYY-MM-DD.csv`.

## 4. Estilos en `ux-polish.css`
- Estilos para `.btn-date-preset`, `.btn-export-csv`, `.top-prendas-card` y `.top-prendas-item` con variables semánticas (`--bg-white`, `--bg-warm-subtle`, `--text-charcoal`, `--text-muted`, `--border-subtle`, `--color-secondary`, `--gold-champagne`) compatibles con `[data-theme="light"]` y `[data-theme="dark"]` y objetivos táctiles `>= 44px` en `< 576px`.
