# Tasks — Spec 002: Concurrencia de Stock y Restitución Automática en Cancelaciones

> Implementar siguiendo el plan técnico y verificando con `mvn -f backend/pom.xml test` y `node --check`.

- [x] **T-01:** *(RF-01, RF-07)* Agregar método con bloqueo pesimista en `ProductoRepository` (`findByIdForUpdate`), campo `fechaActualizacion` y `@PreUpdate` en `Orden` con zona horaria San Juan, y soporte DDL transparente en `DataInitializer`.
  - **Hecho cuando:** `mvn -f backend/pom.xml test-compile` compila limpio y `ProductoRepository` expone `findByIdForUpdate`.
- [x] **T-02:** *(RF-01, RF-02, RF-03)* Refactorizar `OrdenService.crearOrden`: ordenar ítems por `productoId` ascendente y emplear `findByIdForUpdate` para descuento atómico con rollback total ante stock insuficiente.
  - **Hecho cuando:** El checkout adquiere lock pesimista en orden determinista de IDs y revierte la transacción completa si falta stock.
- [x] **T-03:** *(RF-04, RF-05, RF-06)* Implementar en `OrdenService.actualizarEstado` la restitución atómica al cancelar (`restituirStock`), la validación y descuento al reactivar (`descontarStock`) y la idempotencia estricta ante estados iguales.
  - **Hecho cuando:** Cancelar una orden restituye el stock por talle, re-cancelar no duplica stock, y reactivar descuenta o lanza `StockInsuficienteException`.
- [x] **T-04:** *(RF-01..RF-07)* Crear `InventarioConcurrenciaIntegrationTest` verificando compras concurrentes simultáneas (`CountDownLatch`), idempotencia de cancelaciones y reactivación de órdenes.
  - **Hecho cuando:** Todos los tests de concurrencia e integración pasan en verde en la suite (34/34 tests totales).
- [x] **T-05:** *(Criterios de Finalización)* Ejecutar suite completa `mvn -f backend/pom.xml test` (100% en verde), `node --check` sobre JS estáticos, marcar todas las tareas `[x]` y actualizar `MEMORY.md`.
  - **Hecho cuando:** 100% tests en verde y documentación sincronizada.
