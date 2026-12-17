package com.bellafrodita.TiendaBellaAfrodita.security;

import com.bellafrodita.TiendaBellaAfrodita.config.ProductionConfigValidator;
import com.bellafrodita.TiendaBellaAfrodita.security.filter.RateLimitFilter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecurityHardeningIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RateLimitFilter rateLimitFilter;

    @BeforeEach
    void resetRateLimiter() {
        rateLimitFilter.clearBuckets();
    }

    @Test
    @DisplayName("CORS: debe bloquear orígenes no autorizados y no emitir Access-Control-Allow-Origin")
    void corsBloqueaOrigenNoAutorizado() throws Exception {
        mockMvc.perform(options("/api/productos")
                        .header(HttpHeaders.ORIGIN, "https://sitio-no-autorizado.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }

    @Test
    @DisplayName("CORS: debe permitir orígenes explícitamente configurados")
    void corsPermiteOrigenAutorizado() throws Exception {
        mockMvc.perform(options("/api/productos")
                        .header(HttpHeaders.ORIGIN, "http://localhost:8080")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:8080"));
    }

    @Test
    @DisplayName("Rate Limit Login: debe responder 429 Too Many Requests en español al superar 5 intentos/minuto")
    void rateLimitLoginExcedeLimiteDevuelve429() throws Exception {
        String clientIp = "198.51.100.10";
        String body = "{\"email\":\"invalido@test.com\",\"password\":\"incorrecta\"}";

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/auth/login")
                            .header("X-Forwarded-For", clientIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body))
                    .andExpect(status().isUnauthorized());
        }

        mockMvc.perform(post("/api/auth/login")
                        .header("X-Forwarded-For", clientIp)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.error").value("Demasiadas solicitudes"))
                .andExpect(jsonPath("$.mensaje", containsString("inicio de sesión")))
                .andExpect(jsonPath("$.timestamp", containsString("-03:00")));

        // Lecturas públicas siguen funcionando sin bloqueo
        mockMvc.perform(get("/api/productos").header("X-Forwarded-For", clientIp))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("Rate Limit Checkout: debe responder 429 al superar 10 peticiones/minuto combinadas entre /api/ordenes y /api/ordenes/checkout")
    void rateLimitCheckoutExcedeLimiteDevuelve429() throws Exception {
        String clientIp = "198.51.100.20";
        String invalidPayload = "{}";

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/ordenes/checkout")
                            .header("X-Forwarded-For", clientIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidPayload))
                    .andExpect(status().isBadRequest());
        }

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/ordenes")
                            .header("X-Forwarded-For", clientIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidPayload))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(post("/api/ordenes/checkout")
                        .header("X-Forwarded-For", clientIp)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.mensaje", containsString("pedidos por minuto")));
    }

    @Test
    @DisplayName("Rate Limit Reseñas: debe responder 429 al superar 5 peticiones/minuto en POST /api/resenas")
    void rateLimitResenasExcedeLimiteDevuelve429() throws Exception {
        String clientIp = "198.51.100.30";
        String invalidPayload = "{}";

        for (int i = 0; i < 5; i++) {
            mockMvc.perform(post("/api/resenas")
                            .header("X-Forwarded-For", clientIp)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(invalidPayload))
                    .andExpect(status().isBadRequest());
        }

        mockMvc.perform(post("/api/resenas")
                        .header("X-Forwarded-For", clientIp)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidPayload))
                .andExpect(status().isTooManyRequests())
                .andExpect(header().exists("Retry-After"))
                .andExpect(jsonPath("$.mensaje", containsString("reseñas")));
    }

    @Test
    @DisplayName("Fail-fast prod: debe fallar explícitamente si faltan variables de entorno críticas o CORS tiene wildcard")
    void failFastEnProdCuandoFaltanVariablesOCorsAbierto() {
        ProductionConfigValidator validator = new ProductionConfigValidator(new MockEnvironment());

        IllegalStateException missingSecrets = assertThrows(IllegalStateException.class, () ->
                validator.validateProdConfiguration("", "root", "", "", "", "https://bellaafrodita.baezpos.com")
        );
        assertTrue(missingSecrets.getMessage().contains("DB_URL"));
        assertTrue(missingSecrets.getMessage().contains("DB_PASSWORD"));
        assertTrue(missingSecrets.getMessage().contains("ADMIN_EMAIL"));
        assertTrue(missingSecrets.getMessage().contains("ADMIN_PASSWORD"));

        IllegalStateException devDefaultPass = assertThrows(IllegalStateException.class, () ->
                validator.validateProdConfiguration(
                        "jdbc:mysql://localhost:3306/bella_afrodita_db",
                        "bella_user",
                        "Secr3tDB!",
                        "admin@bellaafrodita.com",
                        "123456789",
                        "https://bellaafrodita.baezpos.com"
                )
        );
        assertTrue(devDefaultPass.getMessage().contains("ADMIN_PASSWORD"));

        IllegalStateException wildcardCors = assertThrows(IllegalStateException.class, () ->
                validator.validateProdConfiguration(
                        "jdbc:mysql://localhost:3306/bella_afrodita_db",
                        "bella_user",
                        "Secr3tDB!",
                        "admin@bellaafrodita.com",
                        "Str0ngPr0dPass!",
                        "*"
                )
        );
        assertTrue(wildcardCors.getMessage().contains("CORS_ALLOWED_ORIGINS"));
    }

    @Test
    @DisplayName("Arranque prod: debe validar correctamente cuando todas las variables de entorno críticas están presentes")
    void validacionProdExitosaConVariablesCompletas() {
        ProductionConfigValidator validator = new ProductionConfigValidator(new MockEnvironment());

        assertDoesNotThrow(() -> validator.validateProdConfiguration(
                "jdbc:mysql://localhost:3306/bella_afrodita_db?useSSL=false&serverTimezone=America/Argentina/San_Juan",
                "bella_user",
                "Str0ngDBPass!",
                "admin@bellaafrodita.com",
                "Str0ngAdminPass!",
                "https://bellaafrodita.baezpos.com"
        ));
    }

    @Test
    @DisplayName("Cabeceras HTTP de seguridad y restricción estricta de POST /api/ordenes/**")
    void cabecerasSeguridadYRestriccionPostOrdenes() throws Exception {
        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(header().string("X-Content-Type-Options", "nosniff"))
                .andExpect(header().string("X-Frame-Options", "DENY"))
                .andExpect(header().string("Referrer-Policy", "strict-origin-when-cross-origin"));

        // Solo POST /api/ordenes y POST /api/ordenes/checkout son públicos; subrutas arbitrarias exigen ROLE_ADMIN
        mockMvc.perform(post("/api/ordenes/999/accion-protegida")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }
}
