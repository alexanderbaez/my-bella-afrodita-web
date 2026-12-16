package com.bellafrodita.TiendaBellaAfrodita.orden.service;

import com.bellafrodita.TiendaBellaAfrodita.orden.dto.*;
import com.bellafrodita.TiendaBellaAfrodita.orden.exception.StockInsuficienteException;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.EstadoOrden;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.MetodoPago;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.Orden;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.OrdenItem;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.TipoEntrega;
import com.bellafrodita.TiendaBellaAfrodita.orden.repository.OrdenRepository;
import com.bellafrodita.TiendaBellaAfrodita.producto.dto.ProductoVarianteDto;
import com.bellafrodita.TiendaBellaAfrodita.producto.model.Producto;
import com.bellafrodita.TiendaBellaAfrodita.producto.repository.ProductoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class OrdenService {

    private static final String WHATSAPP_PHONE = "5492646121771";
    public static final BigDecimal COSTO_SAN_JUAN = new BigDecimal("2500.00");
    public static final BigDecimal COSTO_NACIONAL = new BigDecimal("6500.00");

    private final OrdenRepository ordenRepository;
    private final ProductoRepository productoRepository;

    public OrdenService(OrdenRepository ordenRepository,
                        ProductoRepository productoRepository) {
        this.ordenRepository = ordenRepository;
        this.productoRepository = productoRepository;
    }

    @Transactional
    public OrdenResponse crearOrden(CheckoutRequest request) {
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new IllegalArgumentException("El carrito no contiene productos.");
        }

        // 1. Ordenar ítems por productoId ascendente para evitar deadlocks y bloquear filas en BD
        List<CheckoutItemRequest> itemsOrdenados = new ArrayList<>(request.getItems());
        itemsOrdenados.sort(Comparator.comparing(CheckoutItemRequest::getProductoId));

        record ItemBloqueado(CheckoutItemRequest req, Producto producto, int cantidad) {}
        List<ItemBloqueado> itemsBloqueados = new ArrayList<>(itemsOrdenados.size());
        int unidadesLenceria = 0;

        for (CheckoutItemRequest itemReq : itemsOrdenados) {
            int cantidad = itemReq.getCantidad() != null && itemReq.getCantidad() > 0 ? itemReq.getCantidad() : 1;
            Producto producto = productoRepository.findByIdForUpdate(itemReq.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + itemReq.getProductoId()));
            if (!producto.esNatura()) {
                unidadesLenceria += cantidad;
            }
            itemsBloqueados.add(new ItemBloqueado(itemReq, producto, cantidad));
        }

        // El umbral mayorista (>= 3 prendas) aplica EXCLUSIVAMENTE a productos de sección LENCERIA
        boolean esMayorista = unidadesLenceria >= 3;

        // 2. Determinar tipo de entrega y costo logístico (100% Online San Juan)
        TipoEntrega tipoEntrega = request.getTipoEntrega() != null ? request.getTipoEntrega() : TipoEntrega.ENVIO_MOTO_SAN_JUAN;
        BigDecimal costoEnvio = BigDecimal.ZERO;
        if (request.getCostoEnvio() != null && request.getCostoEnvio().compareTo(BigDecimal.ZERO) >= 0) {
            costoEnvio = request.getCostoEnvio();
        } else if (tipoEntrega == TipoEntrega.ENVIO_MOTO_SAN_JUAN) {
            costoEnvio = COSTO_SAN_JUAN;
        } else if (tipoEntrega == TipoEntrega.ENVIO_NACIONAL) {
            costoEnvio = COSTO_NACIONAL;
        }

        // 3. Generar código de seguimiento único
        String timestampPart = String.valueOf(System.currentTimeMillis()).substring(7);
        String randomPart = UUID.randomUUID().toString().substring(0, 4).toUpperCase();
        String codigoSeguimiento = "BA-" + timestampPart + "-" + randomPart;

        Orden orden = Orden.builder()
                .codigoSeguimiento(codigoSeguimiento)
                .clienteNombre(request.getClienteNombre().trim())
                .clienteTelefono(request.getClienteTelefono().trim())
                .clienteEmail(request.getClienteEmail() != null && !request.getClienteEmail().isBlank() ? request.getClienteEmail().trim() : null)
                .clienteDireccion(request.getClienteDireccion() != null ? request.getClienteDireccion().trim() : null)
                .metodoPago(request.getMetodoPago() != null ? request.getMetodoPago() : MetodoPago.WHATSAPP_EFECTIVO)
                .tipoEntrega(tipoEntrega)
                .costoEnvio(costoEnvio)
                .estado(EstadoOrden.PENDIENTE)
                .esMayorista(esMayorista)
                .items(new ArrayList<>())
                .build();

        BigDecimal subtotalCalculado = BigDecimal.ZERO;
        BigDecimal totalCalculado = BigDecimal.ZERO;

        for (ItemBloqueado bloqueado : itemsBloqueados) {
            CheckoutItemRequest itemReq = bloqueado.req();
            Producto producto = bloqueado.producto();
            int cantidad = bloqueado.cantidad();

            String talleSolicitado = itemReq.getTalle() != null && !itemReq.getTalle().isBlank()
                    ? itemReq.getTalle().trim()
                    : "Único";

            // Validar stock físico disponible por variante en el JSON de Producto
            ProductoVarianteDto variante = null;
            if (producto.getVariantes() != null && !producto.getVariantes().isEmpty()) {
                variante = producto.getVariantes().stream()
                        .filter(v -> v.getTalle() != null && v.getTalle().equalsIgnoreCase(talleSolicitado))
                        .findFirst()
                        .orElse(null);
            }

            if (variante != null) {
                int stockDisponible = variante.getStock() != null ? variante.getStock() : 0;
                if (stockDisponible < cantidad) {
                    throw new StockInsuficienteException(
                            "Stock insuficiente para el producto '" + producto.getNombre() +
                            "' en talle '" + talleSolicitado + "'. Disponibles: " + stockDisponible +
                            ", solicitados: " + cantidad + "."
                    );
                }

                // Descuento atómico de stock directamente en la fila del producto
                variante.setStock(stockDisponible - cantidad);

                // Actualizar bandera de stock general y persistir producto
                producto.setStock(producto.tieneStockGeneral());
                productoRepository.save(producto);
            } else if (!Boolean.TRUE.equals(producto.getStock())) {
                throw new StockInsuficienteException(
                        "El producto '" + producto.getNombre() + "' se encuentra sin stock disponible."
                );
            }

            BigDecimal precioMinorista = producto.getPrecioMinorista() != null ? producto.getPrecioMinorista() : BigDecimal.ZERO;
            BigDecimal precioAplicado;
            String nombreItem = producto.getNombre();

            if (producto.esNatura()) {
                // Espacio Natura: NO usa precio mayorista; aplica precio regular o % OFF promocional
                precioAplicado = producto.calcularPrecioFinal();
                int descPct = producto.getDescuentoPorcentaje() != null ? producto.getDescuentoPorcentaje() : 0;
                if (descPct > 0) {
                    nombreItem = producto.getNombre() + " (" + descPct + "% OFF)";
                }
            } else {
                // Lencería: mantiene regla mayorista >= 3 prendas de lencería
                BigDecimal precioMayorista = (producto.getPrecioMayorista() != null && producto.getPrecioMayorista().compareTo(BigDecimal.ZERO) > 0)
                        ? producto.getPrecioMayorista()
                        : null;
                precioAplicado = (esMayorista && precioMayorista != null) ? precioMayorista : precioMinorista;
            }

            BigDecimal itemSubtotalBase = precioMinorista.multiply(BigDecimal.valueOf(cantidad));
            BigDecimal itemSubtotalFinal = precioAplicado.multiply(BigDecimal.valueOf(cantidad));

            subtotalCalculado = subtotalCalculado.add(itemSubtotalBase);
            totalCalculado = totalCalculado.add(itemSubtotalFinal);

            OrdenItem ordenItem = OrdenItem.builder()
                    .productoId(producto.getId())
                    .productoNombre(nombreItem)
                    .talle(talleSolicitado)
                    .cantidad(cantidad)
                    .precioUnitario(precioAplicado.setScale(2, RoundingMode.HALF_UP))
                    .subtotal(itemSubtotalFinal.setScale(2, RoundingMode.HALF_UP))
                    .build();

            orden.addItem(ordenItem);
        }

        BigDecimal descuentoMayorista = subtotalCalculado.subtract(totalCalculado);
        if (descuentoMayorista.compareTo(BigDecimal.ZERO) < 0) {
            descuentoMayorista = BigDecimal.ZERO;
        }

        BigDecimal totalConEnvio = totalCalculado.add(costoEnvio);

        orden.setSubtotal(subtotalCalculado.setScale(2, RoundingMode.HALF_UP));
        orden.setTotal(totalConEnvio.setScale(2, RoundingMode.HALF_UP));
        orden.setDescuentoMayorista(descuentoMayorista.setScale(2, RoundingMode.HALF_UP));
        orden.setCostoEnvio(costoEnvio.setScale(2, RoundingMode.HALF_UP));
        orden.setTipoEntrega(tipoEntrega);

        Orden ordenGuardada = ordenRepository.save(orden);

        // 4. Generar enlace codificado de WhatsApp
        String whatsappUrl = generarEnlaceWhatsApp(ordenGuardada);

        return mapearAResponse(ordenGuardada, whatsappUrl);
    }

    @Transactional
    public OrdenResponse actualizarEstado(Long ordenId, EstadoOrden nuevoEstado) {
        if (nuevoEstado == null) {
            throw new IllegalArgumentException("El nuevo estado no puede ser nulo.");
        }

        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada con ID: " + ordenId));

        EstadoOrden estadoAnterior = orden.getEstado();
        // Idempotencia estricta: si el estado no cambia, retornar sin mutaciones
        if (estadoAnterior == nuevoEstado) {
            return mapearAResponse(orden, null);
        }

        // 1. Transición hacia CANCELADO desde un estado activo -> Restituir stock atómicamente
        if (nuevoEstado == EstadoOrden.CANCELADO && estadoAnterior != EstadoOrden.CANCELADO) {
            restituirStock(orden);
        }
        // 2. Reactivación desde CANCELADO hacia un estado activo -> Validar y volver a descontar stock
        else if (estadoAnterior == EstadoOrden.CANCELADO && nuevoEstado != EstadoOrden.CANCELADO) {
            descontarStock(orden);
        }

        orden.setEstado(nuevoEstado);
        orden.setFechaActualizacion(LocalDateTime.now(ZoneId.of("America/Argentina/San_Juan")));
        Orden actualizada = ordenRepository.save(orden);
        return mapearAResponse(actualizada, null);
    }

    private void restituirStock(Orden orden) {
        if (orden.getItems() == null || orden.getItems().isEmpty()) {
            return;
        }

        // Ordenar por productoId ascendente para evitar deadlocks entre transacciones concurrentes
        List<OrdenItem> itemsOrdenados = new ArrayList<>(orden.getItems());
        itemsOrdenados.sort(Comparator.comparing(OrdenItem::getProductoId));

        for (OrdenItem item : itemsOrdenados) {
            if (item.getProductoId() == null) continue;
            int cantidad = item.getCantidad() != null && item.getCantidad() > 0 ? item.getCantidad() : 1;
            String talleSolicitado = item.getTalle() != null && !item.getTalle().isBlank()
                    ? item.getTalle().trim()
                    : "Único";

            Producto producto = productoRepository.findByIdForUpdate(item.getProductoId()).orElse(null);
            if (producto != null) {
                if (producto.getVariantes() != null && !producto.getVariantes().isEmpty()) {
                    ProductoVarianteDto variante = producto.getVariantes().stream()
                            .filter(v -> v.getTalle() != null && v.getTalle().equalsIgnoreCase(talleSolicitado))
                            .findFirst()
                            .orElse(null);

                    if (variante != null) {
                        int stockActual = variante.getStock() != null ? variante.getStock() : 0;
                        variante.setStock(stockActual + cantidad);
                    } else {
                        producto.addVariante(ProductoVarianteDto.builder()
                                .talle(talleSolicitado)
                                .stock(cantidad)
                                .build());
                    }
                }
                producto.setStock(producto.tieneStockGeneral());
                productoRepository.save(producto);
            }
        }
    }

    private void descontarStock(Orden orden) {
        if (orden.getItems() == null || orden.getItems().isEmpty()) {
            return;
        }

        // Ordenar por productoId ascendente para evitar deadlocks entre transacciones concurrentes
        List<OrdenItem> itemsOrdenados = new ArrayList<>(orden.getItems());
        itemsOrdenados.sort(Comparator.comparing(OrdenItem::getProductoId));

        for (OrdenItem item : itemsOrdenados) {
            if (item.getProductoId() == null) continue;
            int cantidad = item.getCantidad() != null && item.getCantidad() > 0 ? item.getCantidad() : 1;
            String talleSolicitado = item.getTalle() != null && !item.getTalle().isBlank()
                    ? item.getTalle().trim()
                    : "Único";

            Producto producto = productoRepository.findByIdForUpdate(item.getProductoId())
                    .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + item.getProductoId()));

            if (producto.getVariantes() != null && !producto.getVariantes().isEmpty()) {
                ProductoVarianteDto variante = producto.getVariantes().stream()
                        .filter(v -> v.getTalle() != null && v.getTalle().equalsIgnoreCase(talleSolicitado))
                        .findFirst()
                        .orElse(null);

                if (variante != null) {
                    int stockDisponible = variante.getStock() != null ? variante.getStock() : 0;
                    if (stockDisponible < cantidad) {
                        throw new StockInsuficienteException(
                                "No es posible reactivar la orden: Stock insuficiente para el producto '" + producto.getNombre() +
                                "' en talle '" + talleSolicitado + "'. Disponibles: " + stockDisponible +
                                ", solicitados: " + cantidad + "."
                        );
                    }
                    variante.setStock(stockDisponible - cantidad);
                }
            }
            producto.setStock(producto.tieneStockGeneral());
            productoRepository.save(producto);
        }
    }

    @Transactional
    public OrdenResponse cotizarEnvio(Long ordenId, BigDecimal costoEnvio) {
        if (costoEnvio == null || costoEnvio.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El costo de envío debe ser mayor o igual a cero.");
        }

        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada con ID: " + ordenId));

        orden.setCostoEnvio(costoEnvio);

        // Subtotal de prendas menos descuento mayorista
        BigDecimal subtotal = orden.getSubtotal() != null ? orden.getSubtotal() : BigDecimal.ZERO;
        BigDecimal descuento = orden.getDescuentoMayorista() != null ? orden.getDescuentoMayorista() : BigDecimal.ZERO;
        BigDecimal subtotalPrendas = subtotal.subtract(descuento);
        if (subtotalPrendas.compareTo(BigDecimal.ZERO) < 0) {
            subtotalPrendas = BigDecimal.ZERO;
        }

        orden.setTotal(subtotalPrendas.add(costoEnvio));

        // Si estaba pendiente de cotización, avanza a PENDIENTE
        if (orden.getEstado() == EstadoOrden.PENDIENTE_COTIZACION) {
            orden.setEstado(EstadoOrden.PENDIENTE);
        }

        Orden actualizada = ordenRepository.save(orden);
        return mapearAResponse(actualizada, generarEnlaceWhatsApp(actualizada));
    }

    @Transactional(readOnly = true)
    public List<OrdenResponse> listarOrdenes() {
        return ordenRepository.findAllByOrderByFechaCreacionDesc()
                .stream()
                .map(o -> mapearAResponse(o, null))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorId(Long ordenId) {
        Orden orden = ordenRepository.findById(ordenId)
                .orElseThrow(() -> new IllegalArgumentException("Orden no encontrada con ID: " + ordenId));
        return mapearAResponse(orden, generarEnlaceWhatsApp(orden));
    }

    @Transactional(readOnly = true)
    public OrdenResponse obtenerPorCodigoSeguimiento(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código de seguimiento no puede estar vacío.");
        }
        Orden orden = ordenRepository.findByCodigoSeguimiento(codigo.trim())
                .orElseThrow(() -> new IllegalArgumentException("No se encontró ninguna orden con el código: " + codigo));
        return mapearAResponse(orden, generarEnlaceWhatsApp(orden));
    }

    private String generarEnlaceWhatsApp(Orden orden) {
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(new Locale("es", "AR"));
        symbols.setGroupingSeparator('.');
        symbols.setDecimalSeparator(',');
        DecimalFormat df = new DecimalFormat("#,##0", symbols);

        StringBuilder sb = new StringBuilder();
        sb.append("¡Hola Mi Bella Afrodita! 👋 Acabo de registrar mi pedido en la web:\n");
        sb.append("📦 Pedido: #").append(orden.getCodigoSeguimiento()).append("\n");
        sb.append("🛍️ Detalle:\n");

        for (OrdenItem item : orden.getItems()) {
            sb.append("• ").append(item.getProductoNombre())
                    .append(" (Talle: ").append(item.getTalle() != null ? item.getTalle() : "Único").append(")")
                    .append(" x").append(item.getCantidad())
                    .append(" - $").append(df.format(item.getSubtotal()))
                    .append("\n");
        }

        BigDecimal subtotal = orden.getSubtotal() != null ? orden.getSubtotal() : BigDecimal.ZERO;
        BigDecimal descuento = orden.getDescuentoMayorista() != null ? orden.getDescuentoMayorista() : BigDecimal.ZERO;
        BigDecimal totalPrendas = subtotal.subtract(descuento);
        if (totalPrendas.compareTo(BigDecimal.ZERO) < 0) {
            totalPrendas = BigDecimal.ZERO;
        }

        sb.append("💵 Total Prendas: $").append(df.format(totalPrendas)).append("\n");

        String dirCliente = (orden.getClienteDireccion() != null && !orden.getClienteDireccion().isBlank())
                ? orden.getClienteDireccion()
                : "San Juan";
        sb.append("📍 Entrega en San Juan: ").append(dirCliente).append("\n");
        sb.append("👤 Mi nombre: ").append(orden.getClienteNombre()).append("\n\n");
        sb.append("¿Me confirman disponibilidad y el valor del envío en moto para coordinar? ¡Muchas gracias!");

        String textoCodificado = URLEncoder.encode(sb.toString(), StandardCharsets.UTF_8);
        return "https://wa.me/" + WHATSAPP_PHONE + "?text=" + textoCodificado;
    }

    private OrdenResponse mapearAResponse(Orden orden, String whatsappUrl) {
        List<OrdenItemResponse> itemsResponse = orden.getItems().stream()
                .map(i -> OrdenItemResponse.builder()
                        .id(i.getId())
                        .productoId(i.getProductoId())
                        .productoNombre(i.getProductoNombre())
                        .talle(i.getTalle())
                        .cantidad(i.getCantidad())
                        .precioUnitario(i.getPrecioUnitario())
                        .subtotal(i.getSubtotal())
                        .build())
                .collect(Collectors.toList());

        return OrdenResponse.builder()
                .id(orden.getId())
                .codigoSeguimiento(orden.getCodigoSeguimiento())
                .fechaCreacion(orden.getFechaCreacion())
                .fechaActualizacion(orden.getFechaActualizacion())
                .clienteNombre(orden.getClienteNombre())
                .clienteTelefono(orden.getClienteTelefono())
                .clienteEmail(orden.getClienteEmail())
                .clienteDireccion(orden.getClienteDireccion())
                .total(orden.getTotal())
                .subtotal(orden.getSubtotal())
                .descuentoMayorista(orden.getDescuentoMayorista())
                .costoEnvio(orden.getCostoEnvio())
                .tipoEntrega(orden.getTipoEntrega())
                .esMayorista(orden.isEsMayorista())
                .estado(orden.getEstado())
                .metodoPago(orden.getMetodoPago())
                .items(itemsResponse)
                .whatsappUrl(whatsappUrl)
                .build();
    }
}
