# Spec 002 — Concurrencia de Stock y Restitución Automática en Cancelaciones

Estado: implementada

## 1. Contexto y Objetivo
En una tienda de lencería online con unidades limitadas por talle y variantes embebidas en JSON, el proceso de checkout y gestión de estados presenta dos desafíos críticos:
1. **Condiciones de carrera (Race Conditions):** Si dos clientas intentan comprar la última unidad del mismo talle simultáneamente, lecturas concurrentes sin bloqueo a nivel de fila podrían permitir sobreventa (*overselling*) con stock negativo o inconsistente.
2. **Desincronización de inventario en cancelaciones:** Cuando una orden se cancela desde el panel de administración (por falta de pago, caducidad o desistimiento), el stock previamente descontado debe reincorporarse de forma atómica e idempotente al talle correspondiente del producto. Del mismo modo, si una orden cancelada se reactiva, el stock debe descontarse nuevamente validando disponibilidad en tiempo real.

El objetivo de esta spec es blindar la integridad del inventario ante concurrencia mediante locking pesimista (`SELECT ... FOR UPDATE`) y automatizar la restitución/redescuento idempotente de stock según el ciclo de vida de la orden, preservando la eficiencia en VPS (HikariCP máx. 3 conexiones en prod).

## 2. Usuarios / Actores
- **Actor principal (Cliente):** Realiza compras concurrentes desde la tienda web sin riesgo de sobreventa.
- **Actor administrativo (Admin):** Modifica el estado de las órdenes desde el panel de administración (`/admin.html` o API), esperando que el inventario se sincronice fielmente.

## 3. Historias de Usuario
- **HU-1:** Como cliente de la tienda, quiero que el sistema me informe de inmediato si otra persona compró la última prenda antes que yo (`StockInsuficienteException`), para no pagar ni generar una orden por un producto sin stock físico.
- **HU-2:** Como administrador, quiero que al cancelar una orden el stock de cada prenda y talle vuelva automáticamente al inventario, para que vuelva a estar disponible para la venta sin intervención manual.
- **HU-3:** Como administrador, quiero que marcar repetidas veces una orden como `CANCELADO` no duplique el stock restituido (idempotencia estricta), y que reactivar una orden cancelada valide y descuente nuevamente el stock requerido.
- **HU-4:** Como auditor del sistema, quiero que toda actualización de orden y cambio de estado registre su marca temporal en `America/Argentina/San_Juan`.

## 4. Definiciones
- **Locking Pesimista (`PESSIMISTIC_WRITE`):** Bloqueo exclusivo a nivel de fila (`FOR UPDATE`) en MySQL durante la transacción activa, garantizando que transacciones competidoras esperen su turno antes de leer o modificar el stock del producto.
- **Estado Activo:** Cualquier estado de orden que retiene stock físico (`PENDIENTE_COTIZACION`, `PENDIENTE`, `PAGADO`, `EN_PREPARACION`, `ENVIADO`, `ENTREGADO`).
- **Estado Inactivo / Cancelado:** `CANCELADO`.

## 5. Requisitos Funcionales (Formato EARS)
- **RF-01 (Locking Pesimista en Checkout):** CUANDO se procese una solicitud de checkout (`POST /api/ordenes` o `POST /api/ordenes/checkout`), EL SISTEMA DEBE adquirir un bloqueo pesimista de escritura (`PESSIMISTIC_WRITE`) sobre cada fila de `Producto` antes de consultar y descontar el stock de la variante solicitada.
- **RF-02 (Prevención de Deadlocks):** EL SISTEMA DEBE procesar los ítems de compra ordenados por `productoId` ascendente antes de adquirir bloqueos pesimistas para prevenir interbloqueos entre transacciones concurrentes.
- **RF-03 (Atomicidad y Rollback ante Stock Insuficiente):** SI el stock disponible de cualquier talle/producto solicitado es menor a la cantidad demandada, ENTONCES EL SISTEMA DEBE lanzar `StockInsuficienteException` y revertir íntegramente la transacción sin persistir orden ni aplicar descuentos parciales en otros ítems.
- **RF-04 (Restitución Automática en Cancelación):** CUANDO una orden en estado activo cambie a `CANCELADO`, EL SISTEMA DEBE restituir atómicamente la cantidad de cada ítem al stock del talle correspondiente en `Producto`, recalculando la disponibilidad general del producto bajo bloqueo pesimista.
- **RF-05 (Idempotencia en Cancelaciones):** MIENTRAS una orden permanezca en estado `CANCELADO`, SI se vuelve a solicitar el cambio a `CANCELADO`, ENTONCES EL SISTEMA DEBE retornar el estado actual sin volver a restituir unidades al inventario.
- **RF-06 (Reactivación de Órdenes Canceladas):** CUANDO una orden en estado `CANCELADO` cambie a un estado activo, EL SISTEMA DEBE verificar la disponibilidad y descontar atómicamente el stock requerido para cada ítem bajo bloqueo pesimista; SI falta stock en algún ítem, ENTONCES EL SISTEMA DEBE abortar el cambio de estado con `StockInsuficienteException`.
- **RF-07 (Auditoría Temporal San Juan):** EL SISTEMA DEBE registrar la fecha de última actualización (`fechaActualizacion`) de la orden utilizando explícitamente `ZoneId.of("America/Argentina/San_Juan")`.

## 6. Requisitos No Funcionales
- **RNF-01 — Eficiencia en VPS y Pool Hikari:** Las transacciones con bloqueo pesimista deben ser de corta duración (solo validación y cálculo en memoria) para liberar de inmediato las conexiones de HikariCP (máx. 3 en prod).
- **RNF-02 — Integridad Referencial y JSON:** La modificación de stock debe mantener sincronizada la lista de variantes JSON y el indicador global `stock = producto.tieneStockGeneral()`.
- **RNF-03 — Compatibilidad con Clientes Anónimos y Panel Admin:** No se alteran los contratos de API existentes para checkout ni para actualización de estado.

## 7. Casos Límite
- Dos hilos compiten por 1 unidad física: 1 triunfa con HTTP 201 y el otro falla con HTTP 400 (`StockInsuficienteException`), quedando el stock final exactamente en 0.
- Una orden contiene múltiples productos distintos y uno no tiene stock: ningún producto sufre descuento.
- Cancelar una orden cuyo producto fue eliminado físicamente o no tiene la variante: se maneja de forma segura sin romper la actualización de la orden.
- Re-enviar consecutivamente el estado `CANCELADO` N veces: el stock resultante debe ser exactamente el mismo que tras la primera cancelación.

## 8. Fuera de Alcance
- Reservas temporales de stock con tiempo de expiración (carrito abandonado) — el descuento se produce en el checkout efectivo.
- Notificaciones automáticas por email al cancelar orden.

## 9. Criterios de Finalización
- Todos los RF (RF-01 a RF-07) cubiertos por tests automatizados.
- Test de concurrencia multihilo (`ExecutorService` / `CountDownLatch`) validando 0 sobreventas.
- Test de idempotencia y reactivación de cancelación en verde.
- Suite completa `mvn -f backend/pom.xml test` 100% en verde y `node --check` sin errores.
- `MEMORY.md` y `tasks.md` actualizados.
