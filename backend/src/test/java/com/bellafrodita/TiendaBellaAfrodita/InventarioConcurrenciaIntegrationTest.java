package com.bellafrodita.TiendaBellaAfrodita;

import com.bellafrodita.TiendaBellaAfrodita.orden.dto.CheckoutItemRequest;
import com.bellafrodita.TiendaBellaAfrodita.orden.dto.CheckoutRequest;
import com.bellafrodita.TiendaBellaAfrodita.orden.dto.OrdenResponse;
import com.bellafrodita.TiendaBellaAfrodita.orden.exception.StockInsuficienteException;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.EstadoOrden;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.TipoEntrega;
import com.bellafrodita.TiendaBellaAfrodita.orden.repository.OrdenRepository;
import com.bellafrodita.TiendaBellaAfrodita.orden.service.OrdenService;
import com.bellafrodita.TiendaBellaAfrodita.producto.dto.ProductoVarianteDto;
import com.bellafrodita.TiendaBellaAfrodita.producto.model.Producto;
import com.bellafrodita.TiendaBellaAfrodita.producto.repository.ProductoRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

@SpringBootTest
public class InventarioConcurrenciaIntegrationTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private OrdenService ordenService;

    private final List<Long> productosLimpieza = new ArrayList<>();
    private final List<Long> ordenesLimpieza = new ArrayList<>();

    @AfterEach
    public void cleanup() {
        for (Long ordenId : ordenesLimpieza) {
            try {
                ordenRepository.deleteById(ordenId);
            } catch (Exception ignored) {}
        }
        ordenesLimpieza.clear();

        for (Long prodId : productosLimpieza) {
            try {
                productoRepository.deleteById(prodId);
            } catch (Exception ignored) {}
        }
        productosLimpieza.clear();
    }

    private Producto crearProductoPrueba(String nombre, String talle, int stockInicial) {
        Producto producto = Producto.builder()
                .nombre(nombre)
                .descripcion("Test concurrencia y stock")
                .categoria("conjuntos")
                .precioMinorista(new BigDecimal("12000.00"))
                .precioMayorista(new BigDecimal("9000.00"))
                .stock(stockInicial > 0)
                .imagenes(List.of("/images/test.jpg"))
                .variantes(new ArrayList<>(List.of(
                        ProductoVarianteDto.builder()
                                .talle(talle)
                                .stock(stockInicial)
                                .sku("TEST-" + talle)
                                .build()
                )))
                .build();
        Producto guardado = productoRepository.save(producto);
        productosLimpieza.add(guardado.getId());
        return guardado;
    }

    @Test
    @DisplayName("Concurrencia: 2 compras simultáneas por la última unidad -> 1 triunfa, 1 falla con 400 y stock queda en 0")
    public void testComprasSimultaneasUltimaUnidad() throws Exception {
        Producto producto = crearProductoPrueba("Conjunto Concurrente Exclusivo", "95", 1);
        Long productoId = producto.getId();

        int numHilos = 2;
        ExecutorService executor = Executors.newFixedThreadPool(numHilos);
        CountDownLatch startGate = new CountDownLatch(1);
        CountDownLatch endGate = new CountDownLatch(numHilos);

        AtomicInteger exitos = new AtomicInteger(0);
        AtomicInteger fallosStock = new AtomicInteger(0);

        for (int i = 0; i < numHilos; i++) {
            final int clienteNum = i + 1;
            executor.submit(() -> {
                try {
                    startGate.await(); // Sincroniza el disparo de ambos hilos al mismo instante

                    CheckoutRequest request = CheckoutRequest.builder()
                            .clienteNombre("Cliente Concurrente " + clienteNum)
                            .clienteTelefono("264411122" + clienteNum)
                            .clienteDireccion("San Juan Centro")
                            .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                            .costoEnvio(BigDecimal.ZERO)
                            .items(List.of(
                                    CheckoutItemRequest.builder()
                                            .productoId(productoId)
                                            .talle("95")
                                            .cantidad(1)
                                            .build()
                            ))
                            .build();

                    OrdenResponse res = ordenService.crearOrden(request);
                    if (res != null && res.getId() != null) {
                        exitos.incrementAndGet();
                        synchronized (ordenesLimpieza) {
                            ordenesLimpieza.add(res.getId());
                        }
                    }
                } catch (StockInsuficienteException e) {
                    fallosStock.incrementAndGet();
                } catch (Exception e) {
                    // Si ocurre cualquier otra excepción imprevista
                    e.printStackTrace();
                } finally {
                    endGate.countDown();
                }
            });
        }

        startGate.countDown(); // Disparo simultáneo
        boolean terminoEnTiempo = endGate.await(10, TimeUnit.SECONDS);
        executor.shutdown();

        Assertions.assertTrue(terminoEnTiempo, "La prueba de concurrencia debe finalizar en menos de 10 segundos");
        Assertions.assertEquals(1, exitos.get(), "Exactamente 1 compra concurrente debe triunfar");
        Assertions.assertEquals(1, fallosStock.get(), "Exactamente 1 compra concurrente debe fallar por StockInsuficienteException");

        Producto productoActualizado = productoRepository.findById(productoId).orElseThrow();
        int stockFinal = productoActualizado.getVariantes().getFirst().getStock();
        Assertions.assertEquals(0, stockFinal, "El stock final de la variante debe quedar exactamente en 0 (sin sobreventa)");
        Assertions.assertFalse(productoActualizado.tieneStockGeneral(), "El producto no debe tener stock general disponible");
    }

    @Test
    @DisplayName("Rollback: Si un ítem de la orden no tiene stock, se revierte toda la transacción sin descuentos parciales")
    public void testRollbackTransaccionalOrdenMultiItem() {
        Producto prodDisponible = crearProductoPrueba("Prenda Con Stock", "M", 5);
        Producto prodAgotado = crearProductoPrueba("Prenda Agotada", "L", 0);

        CheckoutRequest request = CheckoutRequest.builder()
                .clienteNombre("Cliente Rollback")
                .clienteTelefono("2644000111")
                .clienteDireccion("Rivadavia")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder()
                                .productoId(prodDisponible.getId())
                                .talle("M")
                                .cantidad(2)
                                .build(),
                        CheckoutItemRequest.builder()
                                .productoId(prodAgotado.getId())
                                .talle("L")
                                .cantidad(1)
                                .build()
                ))
                .build();

        Assertions.assertThrows(StockInsuficienteException.class, () -> ordenService.crearOrden(request));

        // Verificar que el producto disponible no sufrió descuento parcial
        Producto prodDisponibleDespues = productoRepository.findById(prodDisponible.getId()).orElseThrow();
        Assertions.assertEquals(5, prodDisponibleDespues.getVariantes().getFirst().getStock(),
                "El stock del producto con disponibilidad debe permanecer intacto tras el rollback");
    }

    @Test
    @DisplayName("Restitución: Cancelar orden restituye el stock de la variante; re-cancelar es idempotente")
    public void testRestitucionStockEIdempotenciaEnCancelacion() {
        Producto producto = crearProductoPrueba("Conjunto Para Cancelar", "100", 4);
        Long productoId = producto.getId();

        // 1. Crear la orden por 2 unidades
        CheckoutRequest request = CheckoutRequest.builder()
                .clienteNombre("Cliente Cancelacion")
                .clienteTelefono("2644223344")
                .clienteDireccion("Santa Lucía")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder()
                                .productoId(productoId)
                                .talle("100")
                                .cantidad(2)
                                .build()
                ))
                .build();

        OrdenResponse ordenCreada = ordenService.crearOrden(request);
        ordenesLimpieza.add(ordenCreada.getId());

        // Comprobar descuento tras compra: 4 - 2 = 2
        Producto productoTrasCompra = productoRepository.findById(productoId).orElseThrow();
        Assertions.assertEquals(2, productoTrasCompra.getVariantes().getFirst().getStock());

        // 2. Cancelar la orden: el stock debe volver a 4
        OrdenResponse ordenCancelada = ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.CANCELADO);
        Assertions.assertEquals(EstadoOrden.CANCELADO, ordenCancelada.getEstado());
        Assertions.assertNotNull(ordenCancelada.getFechaActualizacion());

        Producto productoTrasCancelacion = productoRepository.findById(productoId).orElseThrow();
        Assertions.assertEquals(4, productoTrasCancelacion.getVariantes().getFirst().getStock(),
                "El stock debe restituirse a 4 tras cancelar la orden");

        // 3. Idempotencia: reenviar CANCELADO no debe volver a sumar stock
        OrdenResponse reCancelada = ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.CANCELADO);
        Assertions.assertEquals(EstadoOrden.CANCELADO, reCancelada.getEstado());

        Producto productoTrasReCancelacion = productoRepository.findById(productoId).orElseThrow();
        Assertions.assertEquals(4, productoTrasReCancelacion.getVariantes().getFirst().getStock(),
                "Idempotencia: El stock debe mantenerse en 4 sin duplicar restituciones");
    }

    @Test
    @DisplayName("Reactivación: Reactivar orden cancelada vuelve a descontar stock; si falta stock rechaza con 400")
    public void testReactivacionOrdenCancelada() {
        Producto producto = crearProductoPrueba("Conjunto Reactivable", "85", 3);
        Long productoId = producto.getId();

        // Crear orden por 2 unidades -> stock baja a 1
        CheckoutRequest request = CheckoutRequest.builder()
                .clienteNombre("Cliente Reactivacion")
                .clienteTelefono("2644556677")
                .clienteDireccion("Chimbas")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder()
                                .productoId(productoId)
                                .talle("85")
                                .cantidad(2)
                                .build()
                ))
                .build();

        OrdenResponse ordenCreada = ordenService.crearOrden(request);
        ordenesLimpieza.add(ordenCreada.getId());

        // Cancelar -> stock vuelve a 3
        ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.CANCELADO);
        Assertions.assertEquals(3, productoRepository.findById(productoId).orElseThrow().getVariantes().getFirst().getStock());

        // Reactivar a PENDIENTE -> stock vuelve a descontarse a 1
        OrdenResponse reactivada = ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.PENDIENTE);
        Assertions.assertEquals(EstadoOrden.PENDIENTE, reactivada.getEstado());
        Assertions.assertEquals(1, productoRepository.findById(productoId).orElseThrow().getVariantes().getFirst().getStock());

        // Volver a cancelar -> stock vuelve a 3
        ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.CANCELADO);

        // Agotar el stock del producto mediante otra compra externa
        CheckoutRequest compraExterna = CheckoutRequest.builder()
                .clienteNombre("Cliente Externo")
                .clienteTelefono("2644990011")
                .clienteDireccion("Rawson")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder()
                                .productoId(productoId)
                                .talle("85")
                                .cantidad(3)
                                .build()
                ))
                .build();
        OrdenResponse ordenExterna = ordenService.crearOrden(compraExterna);
        ordenesLimpieza.add(ordenExterna.getId());

        // Ahora el stock es 0. Intentar reactivar la primera orden (que pedía 2 unidades) debe fallar
        Assertions.assertThrows(StockInsuficienteException.class, () ->
                ordenService.actualizarEstado(ordenCreada.getId(), EstadoOrden.PENDIENTE)
        );

        // La orden original debe conservar su estado CANCELADO
        OrdenResponse ordenSigueCancelada = ordenService.obtenerPorId(ordenCreada.getId());
        Assertions.assertEquals(EstadoOrden.CANCELADO, ordenSigueCancelada.getEstado());
    }
}
