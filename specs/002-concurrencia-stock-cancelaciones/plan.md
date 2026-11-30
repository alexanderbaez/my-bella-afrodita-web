# Plan Técnico — Spec 002: Concurrencia de Stock y Restitución Automática en Cancelaciones

## 1. Archivos a Crear o Modificar
| Archivo | Responsabilidad | RF Cubiertos |
|---|---|---|
| `backend/src/main/java/.../producto/repository/ProductoRepository.java` | Agregar método `@Lock(LockModeType.PESSIMISTIC_WRITE)` para obtener `Producto` con bloqueo exclusivo de fila. | RF-01, RF-04, RF-06 |
| `backend/src/main/java/.../orden/model/Orden.java` | Agregar campo `fechaActualizacion` y `@PreUpdate` en `America/Argentina/San_Juan`. | RF-07 |
| `backend/src/main/java/.../orden/dto/OrdenResponse.java` | Incluir opcionalmente `fechaActualizacion` para trazabilidad de cambios de estado. | RF-07 |
| `backend/src/main/java/.../orden/model/EstadoOrden.java` | Normalizar alias en `fromString` (soporte `CANCELADA` / `CANCELADO`) y métodos auxiliares `esCancelado()`. | RF-04, RF-05, RF-06 |
| `backend/src/main/java/.../orden/service/OrdenService.java` | Ordenar ítems por `productoId` para prevenir deadlocks; usar bloqueo pesimista en checkout; implementar métodos privados `restituirStock(...)` y `descontarStock(...)` con idempotencia estricta en `actualizarEstado(...)`. | RF-01..RF-07 |
| `backend/src/main/java/.../config/DataInitializer.java` | Asegurar existencia de columna `fecha_actualizacion` en tabla `ordenes` vía migración DDL transparente para perfil `prod` (`ddl-auto=validate`). | RF-07 |
| `backend/src/test/java/.../InventarioConcurrenciaIntegrationTest.java` | Tests de integración: concurrencia multihilo (2 hilos compitiendo por 1 unidad), rollback ante stock insuficiente, restitución e idempotencia en cancelaciones, y reactivación con validación de stock. | RF-01..RF-07 |

## 2. Funciones Puras y Lógica de Negocio
- `EstadoOrden.esCancelado()`: booleano que indica si el estado representa cancelación.
- Ordenamiento de ítems por `productoId` ascendente (`Comparator.comparing(CheckoutItemRequest::getProductoId)`) antes de interactuar con la base de datos.
- Operación atómica de restitución: `variante.setStock(stockActual + cantidad)`.
- Operación atómica de descuento: `variante.setStock(stockActual - cantidad)`.
- Reevaluación de stock global: `producto.setStock(producto.tieneStockGeneral())`.

## 3. Flujo / Algoritmo Principal (Pseudocódigo)

### A. Checkout Concurrente (`OrdenService.crearOrden`)
```text
1. Validar carrito no vacío y calcular flags mayoristas/envío.
2. Agrupar o ordenar ítems por productoId ascendente para evitar deadlocks entre transacciones concurrentes.
3. Para cada ítem:
   a. Producto p = productoRepository.findByIdForUpdate(item.productoId).orElseThrow(...)
   b. Buscar variante por talle (ignore case).
   c. Si stockDisponible < cantidad -> lanzar StockInsuficienteException (rollback total).
   d. variante.stock = stockDisponible - cantidad;
   e. p.stock = p.tieneStockGeneral();
   f. productoRepository.save(p);
   g. Acumular ítems y totales de la orden.
4. Persistir Orden y retornar respuesta.
```

### B. Transición de Estado (`OrdenService.actualizarEstado`)
```text
1. Orden orden = ordenRepository.findById(ordenId).orElseThrow(...)
2. EstadoOrden estadoAnterior = orden.estado;
3. Si estadoAnterior == nuevoEstado -> retornar sin mutaciones (idempotente).
4. Si nuevoEstado == CANCELADO y estadoAnterior != CANCELADO:
   restituirStock(orden); // Adquiere lock pesimista por producto y suma unidades
5. Sino Si estadoAnterior == CANCELADO y nuevoEstado != CANCELADO:
   descontarStock(orden); // Adquiere lock pesimista, valida disponibilidad y descuenta
6. orden.estado = nuevoEstado;
7. orden.fechaActualizacion = now(America/Argentina/San_Juan);
8. Guardar orden y retornar respuesta.
```

## 4. Decisiones Técnicas y Alternativas Descartadas
- **Decisión 1: Locking pesimista (`LockModeType.PESSIMISTIC_WRITE`) sobre `Producto`** — *Alternativa descartada:* Locking optimista con `@Version`. Con variantes embebidas en JSON y alta competencia por la última unidad, el locking optimista lanza `OptimisticLockException` y requeriría reintentos complejos que pueden saturar conexiones; el lock pesimista en MySQL InnoDB bloquea la fila por pocos milisegundos y resuelve la cola de compras en orden estricto.
- **Decisión 2: Ordenar adquisición de locks por `productoId`** — *Alternativa descartada:* Bloquear en el orden en que el cliente manda los productos. Esto provocaría errores `Deadlock found when trying to get lock; try restarting transaction` ante compras concurrentes multi-ítem.
- **Decisión 3: Migración defensiva en `DataInitializer` para `fecha_actualizacion`** — *Alternativa descartada:* Asumir que Hibernate en `prod` alterará la tabla. En producción `spring.jpa.hibernate.ddl-auto=validate`, por lo que un `ALTER TABLE ... ADD COLUMN` seguro previene fallos al iniciar.

## 5. Estrategia de Verificación y Tests
- Test multihilo con `CountDownLatch` y `ExecutorService` (2 compras concurrentes por 1 sola unidad disponible): exactamente 1 orden creada con éxito (201), exactamente 1 fallo con `StockInsuficienteException`, stock final = 0.
- Test de rollback transaccional: orden con 2 productos (uno con stock y otro sin stock) -> ningún descuento aplicado en BD.
- Test de cancelación: orden activa cancelada -> stock vuelve a su valor original; re-cancelación consecutiva no aumenta el stock.
- Test de reactivación: orden cancelada pasa a activa -> descuenta stock nuevamente; si otra compra consumió el stock mientras estaba cancelada -> rechaza reactivación con `StockInsuficienteException`.
- Suite general `mvn -f backend/pom.xml test` y chequeo de sintaxis JS con `node --check`.
