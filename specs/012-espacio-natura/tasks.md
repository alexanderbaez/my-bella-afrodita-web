# Tasks — Spec 012 (`012-espacio-natura`)

- [x] **T-01:** Crear `specs/012-espacio-natura/migration.sql` idempotente y agregar `seccion` + `descuentoPorcentaje` en `Producto.java`. (RF-1)
- [x] **T-02:** Implementar aislamiento `LENCERIA` vs `NATURA` en `ProductoRepository`, `ProductoService`, `ProductoController` y habilitar `/natura.html` en `SecurityConfig`. (RF-2, RF-5)
- [x] **T-03:** Implementar cálculo independiente de precios (mayorista x3 solo sobre `LENCERIA`, `% OFF` en `NATURA`, carrito mixto y resumen WhatsApp) en `OrdenService`. (RF-3)
- [x] **T-04:** Agregar pestaña independiente **`Espacio Natura`** (`#seccion-natura` y modal `#modalNatura`) en `admin.html` y `js/admin.js`. (RF-4)
- [x] **T-05:** Crear `natura.html`, `js/natura.js`, agregar enlace `ESPACIO NATURA` en todos los headers públicos, bloque *"Completá tu ritual • Espacio Natura"* en `index.html`, soporte de carrito unificado en `js/script.js` y estilos botánico/champagne en `css/ux-polish.css`. (RF-3, RF-5)
- [x] **T-06:** Crear `EspacioNaturaIntegrationTest`, ejecutar `node --check` sobre todos los archivos JS y `mvn -f backend/pom.xml test` (100% en verde), y actualizar `AGENTS.md` y `MEMORY.md`. (RNF-1, RNF-2, RNF-3)
