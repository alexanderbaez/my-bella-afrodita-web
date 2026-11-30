package com.bellafrodita.TiendaBellaAfrodita.producto.controller;

import com.bellafrodita.TiendaBellaAfrodita.producto.dto.ProductoVarianteDto;
import com.bellafrodita.TiendaBellaAfrodita.producto.model.Producto;
import com.bellafrodita.TiendaBellaAfrodita.producto.repository.ProductoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ProductoIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final List<Long> productosLimpieza = new ArrayList<>();

    @AfterEach
    public void cleanup() {
        for (Long id : productosLimpieza) {
            try {
                productoRepository.deleteById(id);
            } catch (Exception ignored) {}
        }
        productosLimpieza.clear();
    }

    private Producto crearProductoBase(String nombre, String categoria, BigDecimal precio) {
        Producto p = Producto.builder()
                .nombre(nombre)
                .categoria(categoria)
                .precioMinorista(precio)
                .precioMayorista(precio.multiply(new BigDecimal("0.8")))
                .stock(true)
                .destacadoInicio(false)
                .imagenes(List.of("/images/test.jpg"))
                .variantes(new ArrayList<>(List.of(
                        ProductoVarianteDto.builder().talle("90").stock(5).sku("TEST-90").build()
                )))
                .build();
        Producto guardado = productoRepository.save(p);
        productosLimpieza.add(guardado.getId());
        return guardado;
    }

    @Test
    @DisplayName("Público: GET y HEAD en catálogo y ficha de productos devuelven 200 OK sin autenticación")
    public void testLecturaPublicaCatalogo() throws Exception {
        Producto p = crearProductoBase("Bralette Encaje Catalogo Test", "CONJUNTOS", new BigDecimal("15000.00"));

        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(head("/api/productos")).andExpect(status().isOk());
        mockMvc.perform(get("/api/productos/destacados")).andExpect(status().isOk());
        mockMvc.perform(head("/api/productos/destacados")).andExpect(status().isOk());
        mockMvc.perform(get("/api/productos/" + p.getId())).andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(String.valueOf(p.getId())))
                .andExpect(jsonPath("$.nombre").value("Bralette Encaje Catalogo Test"));
    }

    @Test
    @DisplayName("Seguridad: Mutaciones de productos (POST, PUT, DELETE, PATCH) son rechazadas con 401 a anónimos")
    public void testMutacionesRequierenAdmin() throws Exception {
        Producto p = crearProductoBase("Producto Protegido", "BOMBACHAS", new BigDecimal("5000.00"));

        mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(put("/api/productos/" + p.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/productos/" + p.getId() + "/toggle-stock"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(patch("/api/productos/" + p.getId() + "/toggle-destacado"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(delete("/api/productos/" + p.getId()))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Admin: Flujo CRUD completo de productos con autenticación ROLE_ADMIN")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testCrudCompletoAdmin() throws Exception {
        // 1. Crear nuevo producto
        Producto nuevo = Producto.builder()
                .nombre("Body Encaje Transparente")
                .descripcion("Body sensual con espalda descubierta")
                .categoria("BODIES")
                .precioMinorista(new BigDecimal("18500.00"))
                .precioMayorista(new BigDecimal("14000.00"))
                .stock(true)
                .variantes(List.of(
                        ProductoVarianteDto.builder().talle("85").stock(3).sku("BD-85").build()
                ))
                .build();

        String postRes = mockMvc.perform(post("/api/productos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(nuevo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.nombre").value("Body Encaje Transparente"))
                .andReturn().getResponse().getContentAsString();

        Long idCreado = Long.parseLong(objectMapper.readTree(postRes).get("id").asText());
        productosLimpieza.add(idCreado);

        // 2. Alternar destacado en inicio
        mockMvc.perform(patch("/api/productos/" + idCreado + "/toggle-destacado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destacadoInicio").value(true));

        // 3. Alternar stock
        mockMvc.perform(patch("/api/productos/" + idCreado + "/toggle-stock"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock").value(false));

        // 4. Actualizar producto (PUT)
        Producto modificacion = Producto.builder()
                .nombre("Body Encaje Transparente Edición Especial")
                .categoria("BODIES")
                .precioMinorista(new BigDecimal("21000.00"))
                .precioMayorista(new BigDecimal("16000.00"))
                .stock(true)
                .build();

        mockMvc.perform(put("/api/productos/" + idCreado)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(modificacion)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Body Encaje Transparente Edición Especial"))
                .andExpect(jsonPath("$.precioMinorista").value(21000.00));

        // 5. Eliminar producto
        mockMvc.perform(delete("/api/productos/" + idCreado))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsString("eliminado correctamente")));

        Assertions.assertTrue(productoRepository.findById(idCreado).isEmpty(), "El producto debe haberse eliminado de la BD");
    }
}
