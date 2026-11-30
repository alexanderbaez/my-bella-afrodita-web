# Tasks — Spec 006 (`006-panel-admin-metricas-export`)

- [x] **T-01:** Agregar selectores de fecha "Desde"/"Hasta", atajos rápidos ("Hoy", "Últimos 7 días", "Este mes", "Todo"), botón "Exportar CSV" y bloque visual "Top 5 Prendas Más Vendidas" en `#seccion-pedidos` de `admin.html`. (RF-1, RF-3, RF-4)
- [x] **T-02:** Implementar helpers de fechas en `America/Argentina/San_Juan`, filtrado por rango, recálculo reactivo de métricas, exportación contable CSV (UTF-8 BOM + `;`) y cálculo/renderizado del Top 5 en `js/admin.js`. (RF-1, RF-2, RF-3, RF-4)
- [x] **T-03:** Añadir estilos responsivos mobile-first (`>= 44px`) y soporte hermético `light`/`dark` para los nuevos controles y el bloque Top 5 en `css/ux-polish.css`. (RNF-2)
- [x] **T-04:** Ejecutar validación completa (`node --check` sobre los 5 archivos JS, `mvn -f backend/pom.xml test` 46/46 en verde contra `bella_afrodita_test`, verificación `git status`) y actualizar `MEMORY.md`. (RNF-1, RNF-3)
