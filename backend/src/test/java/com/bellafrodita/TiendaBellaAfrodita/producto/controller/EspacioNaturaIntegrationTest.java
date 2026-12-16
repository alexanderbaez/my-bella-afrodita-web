package com.bellafrodita.TiendaBellaAfrodita.producto.controller;

import com.bellafrodita.TiendaBellaAfrodita.orden.dto.CheckoutItemRequest;
import com.bellafrodita.TiendaBellaAfrodita.orden.dto.CheckoutRequest;
import com.bellafrodita.TiendaBellaAfrodita.orden.model.TipoEntrega;
import com.bellafrodita.TiendaBellaAfrodita.orden.repository.OrdenRepository;
import com.bellafrodita.TiendaBellaAfrodita.producto.dto.ProductoVarianteDto;
import com.bellafrodita.TiendaBellaAfrodita.producto.model.Producto;
import com.bellafrodita.TiendaBellaAfrodita.producto.repository.ProductoRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.head;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class EspacioNaturaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private OrdenRepository ordenRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final List<Long> productosLimpieza = new ArrayList<>();
    private final List<Long> ordenesLimpieza = new ArrayList<>();

    @AfterEach
    public void cleanup() {
        for (Long ordenId : ordenesLimpieza) {
            try {
                ordenRepository.deleteById(ordenId);
            } catch (Exception ignored) {
            }
        }
        ordenesLimpieza.clear();

        for (Long prodId : productosLimpieza) {
            try {
                productoRepository.deleteById(prodId);
            } catch (Exception ignored) {
            }
        }
        productosLimpieza.clear();
    }

    private Producto crearLenceria(String nombre, BigDecimal minorista, BigDecimal mayorista, boolean destacado) {
        Producto p = Producto.builder()
                .nombre(nombre)
                .categoria("CONJUNTOS")
                .seccion(Producto.SECCION_LENCERIA)
                .precioMinorista(minorista)
                .precioMayorista(mayorista)
                .descuentoPorcentaje(0)
                .stock(true)
                .destacadoInicio(destacado)
                .imagenes(List.of("/images/test-lenceria.jpg"))
                .variantes(new ArrayList<>(List.of(
                        ProductoVarianteDto.builder().talle("90").stock(10).sku("LEN-90").build()
                )))
                .build();
        Producto saved = productoRepository.save(p);
        productosLimpieza.add(saved.getId());
        return saved;
    }

    private Producto crearNatura(String nombre, String categoria, BigDecimal precio, int descuentoPct, boolean destacado) {
        Producto p = Producto.builder()
                .nombre(nombre)
                .categoria(categoria)
                .seccion(Producto.SECCION_NATURA)
                .precioMinorista(precio)
                .precioMayorista(null)
                .descuentoPorcentaje(descuentoPct)
                .stock(true)
                .destacadoInicio(destacado)
                .imagenes(List.of("/images/test-natura.jpg"))
                .variantes(new ArrayList<>())
                .build();
        Producto saved = productoRepository.save(p);
        productosLimpieza.add(saved.getId());
        return saved;
    }

    @Test
    @DisplayName("Aislamiento de catálogos: LENCERIA por defecto no mezcla NATURA y ?seccion=NATURA filtra exclusivamente Natura")
    public void testAislamientoCatalogoLenceriaYNatura() throws Exception {
        crearLenceria("Conjunto Encaje Aislamiento Test", new BigDecimal("12000.00"), new BigDecimal("9000.00"), true);
        crearNatura("Kaiak Clásico Perfume Test", "Perfumería", new BigDecimal("35000.00"), 15, true);
        crearNatura("Tododia Crema Corporal Test", "Cuerpo e Hidratación", new BigDecimal("18000.00"), 0, false);

        // 1. GET /api/productos sin parámetro solo retorna LENCERIA
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Conjunto Encaje Aislamiento Test")))
                .andExpect(content().string(not(containsString("Kaiak Clásico Perfume Test"))))
                .andExpect(content().string(not(containsString("Tododia Crema Corporal Test"))));

        // 2. GET /api/productos?seccion=NATURA solo retorna NATURA
        mockMvc.perform(get("/api/productos").param("seccion", "NATURA"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kaiak Clásico Perfume Test")))
                .andExpect(content().string(containsString("Tododia Crema Corporal Test")))
                .andExpect(content().string(not(containsString("Conjunto Encaje Aislamiento Test"))));

        // 3. Filtro por categoría dentro de NATURA
        mockMvc.perform(get("/api/productos")
                        .param("seccion", "NATURA")
                        .param("categoria", "Perfumería"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kaiak Clásico Perfume Test")))
                .andExpect(content().string(not(containsString("Tododia Crema Corporal Test"))));

        // 4. Destacados aislados por sección
        mockMvc.perform(get("/api/productos/destacados"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Conjunto Encaje Aislamiento Test")))
                .andExpect(content().string(not(containsString("Kaiak Clásico Perfume Test"))));

        mockMvc.perform(get("/api/productos/destacados").param("seccion", "NATURA"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Kaiak Clásico Perfume Test")))
                .andExpect(content().string(not(containsString("Conjunto Encaje Aislamiento Test"))));
    }

    @Test
    @DisplayName("Orden mixta (2 Lencería + 2 Natura 20% OFF): NO activa mayorista en Lencería y aplica % OFF en Natura")
    public void testOrdenMixtaNoActivaMayoristaYAplicaDescuentoNatura() throws Exception {
        Producto lenceria = crearLenceria("Bralette Mixto Test", new BigDecimal("10000.00"), new BigDecimal("7000.00"), false);
        Producto natura = crearNatura("Essencial Oud Test", "Perfumería", new BigDecimal("20000.00"), 20, false);

        CheckoutRequest req = CheckoutRequest.builder()
                .clienteNombre("Camila Prueba Natura")
                .clienteTelefono("2645550199")
                .clienteDireccion("Capital, Av. Libertador 500")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder().productoId(lenceria.getId()).talle("90").cantidad(2).build(),
                        CheckoutItemRequest.builder().productoId(natura.getId()).talle("Único").cantidad(2).build()
                ))
                .build();

        MvcResult result = mockMvc.perform(post("/api/ordenes/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esMayorista").value(false))
                .andExpect(jsonPath("$.subtotal").value(60000.00))
                .andExpect(jsonPath("$.descuentoMayorista").value(8000.00))
                .andExpect(jsonPath("$.total").value(52000.00))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        ordenesLimpieza.add(body.get("id").asLong());

        // Verificar que el detalle del ítem Natura incluya el (20% OFF) y el precio con descuento ($16.000 c/u)
        boolean encontroNaturaConOff = false;
        for (JsonNode item : body.get("items")) {
            if (item.get("productoId").asLong() == natura.getId()) {
                Assertions.assertTrue(item.get("productoNombre").asText().contains("20% OFF"),
                        "El nombre del ítem Natura debe detallar el porcentaje de descuento");
                Assertions.assertEquals(0, new BigDecimal("16000.00").compareTo(item.get("precioUnitario").decimalValue()));
                Assertions.assertEquals(0, new BigDecimal("32000.00").compareTo(item.get("subtotal").decimalValue()));
                encontroNaturaConOff = true;
            } else if (item.get("productoId").asLong() == lenceria.getId()) {
                // Lencería debe haberse cobrado a minorista ($10.000 c/u), NO mayorista ($7.000)
                Assertions.assertEquals(0, new BigDecimal("10000.00").compareTo(item.get("precioUnitario").decimalValue()));
            }
        }
        Assertions.assertTrue(encontroNaturaConOff, "La orden debe contener el ítem de Espacio Natura");
    }

    @Test
    @DisplayName("Orden mixta (3 Lencería + 1 Natura 10% OFF): activa mayorista SOLO en Lencería y mantiene % OFF en Natura")
    public void testOrdenMixtaMayoristaSoloEnLenceria() throws Exception {
        Producto lenceria = crearLenceria("Conjunto Mayorista Mix Test", new BigDecimal("10000.00"), new BigDecimal("7000.00"), false);
        Producto natura = crearNatura("Serum Chronos Test", "Rostro / Maquillaje", new BigDecimal("20000.00"), 10, false);

        CheckoutRequest req = CheckoutRequest.builder()
                .clienteNombre("Lucía Prueba Mix")
                .clienteTelefono("2645550188")
                .clienteDireccion("Rivadavia, Calle Rastreador Calivar 120")
                .tipoEntrega(TipoEntrega.ENVIO_MOTO_SAN_JUAN)
                .costoEnvio(BigDecimal.ZERO)
                .items(List.of(
                        CheckoutItemRequest.builder().productoId(lenceria.getId()).talle("90").cantidad(3).build(),
                        CheckoutItemRequest.builder().productoId(natura.getId()).talle("Único").cantidad(1).build()
                ))
                .build();

        MvcResult result = mockMvc.perform(post("/api/ordenes/checkout")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.esMayorista").value(true))
                // Base minorista: 3 * 10000 + 1 * 20000 = 50000
                // Total final: 3 * 7000 (lencería mayorista) + 1 * 18000 (natura 10% OFF) = 39000
                .andExpect(jsonPath("$.subtotal").value(50000.00))
                .andExpect(jsonPath("$.descuentoMayorista").value(11000.00))
                .andExpect(jsonPath("$.total").value(39000.00))
                .andReturn();

        JsonNode body = objectMapper.readTree(result.getResponse().getContentAsString());
        ordenesLimpieza.add(body.get("id").asLong());
    }

    @Test
    @DisplayName("Seguridad rutas públicas: GET y HEAD /natura.html devuelven 200 OK sin sesión")
    public void testRutaPublicaNaturaHtml() throws Exception {
        mockMvc.perform(get("/natura.html")).andExpect(status().isOk());
        mockMvc.perform(head("/natura.html")).andExpect(status().isOk());
    }
}
