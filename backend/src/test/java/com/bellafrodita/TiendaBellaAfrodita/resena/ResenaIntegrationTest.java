package com.bellafrodita.TiendaBellaAfrodita.resena;

import com.bellafrodita.TiendaBellaAfrodita.resena.dto.CrearResenaDTO;
import com.bellafrodita.TiendaBellaAfrodita.resena.model.Resena;
import com.bellafrodita.TiendaBellaAfrodita.resena.repository.ResenaRepository;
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

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class ResenaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ResenaRepository resenaRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private final List<Long> resenasLimpieza = new ArrayList<>();

    @AfterEach
    public void cleanup() {
        for (Long id : resenasLimpieza) {
            try {
                resenaRepository.deleteById(id);
            } catch (Exception ignored) {}
        }
        resenasLimpieza.clear();
    }

    @Test
    @DisplayName("Público: POST /api/resenas crea reseña no aprobada y sanitiza ataques XSS")
    public void testCrearResenaPublicaSanitizada() throws Exception {
        CrearResenaDTO dto = new CrearResenaDTO();
        dto.setNombreCliente("<script>alert('hack')</script> Sofia");
        dto.setDepartamento("Capital");
        dto.setEstrellas(5);
        dto.setComentario("Me encantó <b>la puntilla</b> <img src=x onerror=alert(1)>");

        String responseJson = mockMvc.perform(post("/api/resenas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.mensaje", containsString("Tu reseña será visible una vez validada")))
                .andReturn().getResponse().getContentAsString();

        Long idCreado = objectMapper.readTree(responseJson).get("id").asLong();
        resenasLimpieza.add(idCreado);

        Resena enDb = resenaRepository.findById(idCreado).orElseThrow();
        Assertions.assertFalse(enDb.isAprobada(), "La reseña pública debe iniciar como no aprobada");
        Assertions.assertFalse(enDb.isDestacadaHome(), "La reseña pública no debe figurar en home inicialmente");
        Assertions.assertFalse(enDb.getNombreCliente().contains("<script>"), "El nombre no debe contener etiquetas script vivas");
        Assertions.assertTrue(enDb.getNombreCliente().contains("&lt;script&gt;"), "El nombre debe estar escapado HTML");
        Assertions.assertFalse(enDb.getComentario().contains("<img"), "El comentario no debe contener etiquetas img vivas");
        Assertions.assertTrue(enDb.getComentario().contains("&lt;img"), "El comentario debe estar escapado HTML");
    }

    @Test
    @DisplayName("Público: GET /api/resenas/destacadas sólo devuelve reseñas aprobadas Y destacadas")
    public void testListarResenasDestacadasPublico() throws Exception {
        // Reseña 1: Aprobada y destacada -> DEBE aparecer
        Resena destacada = resenaRepository.save(Resena.builder()
                .nombreCliente("Cliente Visible")
                .departamento("Rivadavia")
                .estrellas(5)
                .comentario("Excelente atención y calce")
                .aprobada(true)
                .destacadaHome(true)
                .fechaCreacion(LocalDateTime.now())
                .build());
        resenasLimpieza.add(destacada.getId());

        // Reseña 2: Aprobada pero NO destacada -> NO debe aparecer en /destacadas
        Resena aprobadaNoDestacada = resenaRepository.save(Resena.builder()
                .nombreCliente("Cliente Aprobado Sin Destacar")
                .departamento("Rawson")
                .estrellas(4)
                .comentario("Muy lindo conjunto")
                .aprobada(true)
                .destacadaHome(false)
                .fechaCreacion(LocalDateTime.now())
                .build());
        resenasLimpieza.add(aprobadaNoDestacada.getId());

        // Reseña 3: No aprobada -> NO debe aparecer
        Resena pendiente = resenaRepository.save(Resena.builder()
                .nombreCliente("Cliente Pendiente")
                .departamento("Chimbas")
                .estrellas(5)
                .comentario("Esperando moderación")
                .aprobada(false)
                .destacadaHome(false)
                .fechaCreacion(LocalDateTime.now())
                .build());
        resenasLimpieza.add(pendiente.getId());

        mockMvc.perform(get("/api/resenas/destacadas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.nombreCliente == 'Cliente Visible')]").exists())
                .andExpect(jsonPath("$[?(@.nombreCliente == 'Cliente Aprobado Sin Destacar')]").doesNotExist())
                .andExpect(jsonPath("$[?(@.nombreCliente == 'Cliente Pendiente')]").doesNotExist());
    }

    @Test
    @DisplayName("Seguridad: Endpoints administrativos de reseñas exigen ROLE_ADMIN (401 anónimo)")
    public void testAdminEndpointsRequierenRolAdmin() throws Exception {
        mockMvc.perform(get("/api/resenas/admin")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/resenas/admin/1/toggle-aprobada")).andExpect(status().isUnauthorized());
        mockMvc.perform(patch("/api/resenas/admin/1/toggle-destacada")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/resenas/admin/1")).andExpect(status().isUnauthorized());
    }

    @Test
    @DisplayName("Admin: Moderación completa de reseñas (toggle aprobada, toggle destacada y delete)")
    @WithMockUser(username = "admin@bellafrodita.com", roles = {"ADMIN"})
    public void testAdminModeracionResenas() throws Exception {
        Resena resena = resenaRepository.save(Resena.builder()
                .nombreCliente("Cliente Moderable")
                .departamento("Santa Lucía")
                .estrellas(5)
                .comentario("Comentario a moderar")
                .aprobada(false)
                .destacadaHome(false)
                .fechaCreacion(LocalDateTime.now())
                .build());
        resenasLimpieza.add(resena.getId());

        // 1. Listar todas para admin -> 200 OK
        mockMvc.perform(get("/api/resenas/admin"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == " + resena.getId() + ")]").exists());

        // 2. Toggle aprobada -> ahora true
        mockMvc.perform(patch("/api/resenas/admin/" + resena.getId() + "/toggle-aprobada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobada").value(true));

        // 3. Toggle destacada -> ahora true
        mockMvc.perform(patch("/api/resenas/admin/" + resena.getId() + "/toggle-destacada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.destacadaHome").value(true));

        // 4. Si se desaprueba, destacada se remueve automáticamente
        mockMvc.perform(patch("/api/resenas/admin/" + resena.getId() + "/toggle-aprobada"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.aprobada").value(false))
                .andExpect(jsonPath("$.destacadaHome").value(false));

        // 5. Eliminar reseña -> 200 OK
        mockMvc.perform(delete("/api/resenas/admin/" + resena.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.mensaje", containsString("eliminada")));

        Assertions.assertTrue(resenaRepository.findById(resena.getId()).isEmpty(), "La reseña debe haber sido eliminada");
    }
}
