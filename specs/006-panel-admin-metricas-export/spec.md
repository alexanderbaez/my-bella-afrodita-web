# Spec 006 — Panel Admin: Filtros por Rango de Fechas (San Juan), Exportación Contable CSV y Ranking Top 5 de Prendas

> **ID:** `006-panel-admin-metricas-export`  
> **Origen:** Propuesta 3 de `docs/AUDITORIA_COMPLETA.md`  
> **Estado:** Aprobada para ejecución  
> **Fecha:** 2026-11-30  

---

## 1. Contexto y Objetivo
Para potenciar la gestión comercial y contable diaria de **Mi Bella Afrodita** sin incrementar el consumo de RAM del VPS compartido (JVM acotada, HikariCP máx. 3 conexiones, sin nuevas tablas ni dependencias), el panel de pedidos (`admin.html` / `admin.js`) requiere:
1. Filtrado por rango de fechas ("Desde" / "Hasta") con atajos rápidos calculados estrictamente en `America/Argentina/San_Juan`.
2. Recálculo reactivo de métricas superiores sobre el período filtrado.
3. Exportación contable a CSV del lado del cliente compatible con Excel en Windows (UTF-8 con BOM `\uFEFF`, delimitador `;` estándar en Argentina).
4. Ranking compacto "Top 5 Prendas Más Vendidas" del período filtrado (excluyendo órdenes canceladas) para facilitar la reposición de stock con proveedores.

---

## 2. Requisitos Funcionales (Formato EARS)

- **RF-1 (Filtros por Rango de Fechas y Atajos Rápidos en San Juan):**  
  CUANDO la administradora seleccione fechas "Desde" (`#filtro-pedidos-desde`) y/o "Hasta" (`#filtro-pedidos-hasta`) o presione uno de los atajos rápidos ("Hoy", "Últimos 7 días", "Este mes", "Todo") en `#seccion-pedidos`, EL SISTEMA DEBE calcular los límites diarios estrictamente en la zona horaria `America/Argentina/San_Juan` (sin usar `toISOString().slice(0, 10)`) y filtrar la tabla de órdenes en tiempo real combinándolo con búsqueda de texto y filtro de estado.

- **RF-2 (Métricas Reactivas por Período):**  
  CUANDO cambie cualquiera de los filtros de `#seccion-pedidos` (texto, estado, fecha desde/hasta o atajo rápido), EL SISTEMA DEBE recalcular dinámicamente las tarjetas superiores: Total Órdenes, Pendientes (`PENDIENTE` + `PENDIENTE_COTIZACION`), En Proceso/Envío (`EN_PREPARACION` + `ENVIADO`) y Facturado Real acumulado (excluyendo órdenes `CANCELADO`), manteniendo el badge global `#badge-pedidos-count` sincronizado con los pendientes globales.

- **RF-3 (Exportación Contable CSV del Lado del Cliente):**  
  CUANDO la administradora presione el botón "Exportar CSV" (`#btn-exportar-csv`, área táctil `>= 44px`), EL SISTEMA DEBE generar y descargar en el navegador (sin peticiones extra al backend) el archivo `ventas-bella-afrodita-YYYY-MM-DD.csv` (con fecha actual de `America/Argentina/San_Juan`), codificado en UTF-8 con BOM (`\uFEFF`), delimitador `;`, sanitización contra CSV Injection y exactamente las 12 columnas obligatorias:
  `Código;Fecha (San Juan);Cliente;WhatsApp;Departamento;Tipo Entrega;Estado;Cantidad Prendas;Subtotal;Costo Envío;Total;Detalle Ítems`.
  SI no existen órdenes en el filtro actual, ENTONCES EL SISTEMA DEBE informar mediante alerta SweetAlert2 sin generar un archivo vacío.

- **RF-4 (Ranking "Top 5 Prendas Más Vendidas"):**  
  CUANDO se renderice o filtre `#seccion-pedidos`, EL SISTEMA DEBE calcular sobre las órdenes filtradas cuyo estado sea distinto de `CANCELADO` el ranking de las 5 prendas con mayor cantidad de unidades vendidas (desempate por ingresos), mostrando nombre del producto, unidades vendidas (con concordancia singular/plural), ingresos generados en formato `es-AR` y los talles más demandados ordenados de mayor a menor demanda.

---

## 3. Requisitos No Funcionales y Guardarraíles
- **RNF-1 (Cero Impacto en VPS/BD):** Procesamiento 100% en cliente (`admin.js`), cero nuevas dependencias en `pom.xml`, cero cambios de esquema MySQL y cero impacto en `SecurityConfig.java`.
- **RNF-2 (UX Mobile-First y Temas Herméticos):** Compatibilidad total con `[data-theme="light"]`, `[data-theme="dark"]` y viewports `360px`–`414px` (cero desborde horizontal, controles táctiles `>= 44px`).
- **RNF-3 (Validación Obligatoria):** `node --check` 0 errores en los 5 archivos JS y `mvn -f backend/pom.xml test` con 46/46 tests en verde contra `bella_afrodita_test`.
