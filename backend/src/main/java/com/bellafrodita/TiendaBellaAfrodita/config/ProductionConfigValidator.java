package com.bellafrodita.TiendaBellaAfrodita.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

import java.time.ZonedDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Validador fail-fast de configuracion critica para el perfil de produccion (prod).
 * Impide iniciar la aplicacion en VPS si faltan credenciales obligatorias o si CORS usa comodines inseguros.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
@Slf4j
public class ProductionConfigValidator {

    public static final ZoneId SAN_JUAN_ZONE = ZoneId.of("America/Argentina/San_Juan");
    private static final String INSECURE_DEV_ADMIN_PASSWORD = "123456789";

    private final Environment environment;

    @Value("${spring.datasource.url:}")
    private String dbUrl;

    @Value("${spring.datasource.username:}")
    private String dbUser;

    @Value("${spring.datasource.password:}")
    private String dbPassword;

    @Value("${app.admin.email:}")
    private String adminEmail;

    @Value("${app.admin.password:}")
    private String adminPassword;

    @Value("${app.cors.allowed-origins:}")
    private String corsAllowedOrigins;

    public ProductionConfigValidator(Environment environment) {
        this.environment = environment;
    }

    @PostConstruct
    public void validateOnStartup() {
        if (environment.acceptsProfiles(Profiles.of("prod"))) {
            validateProdConfiguration(dbUrl, dbUser, dbPassword, adminEmail, adminPassword, corsAllowedOrigins);
            log.info("[SECURITY-PROD] Validación de variables críticas y CORS superada correctamente ({})",
                    ZonedDateTime.now(SAN_JUAN_ZONE));
        }
    }

    /**
     * Valida en forma pura y determinista los parámetros obligatorios del perfil prod.
     * Lanza IllegalStateException si existe cualquier faltante o configuración insegura.
     */
    public void validateProdConfiguration(String dbUrl,
                                          String dbUser,
                                          String dbPassword,
                                          String adminEmail,
                                          String adminPassword,
                                          String corsAllowedOrigins) {
        List<String> errores = new ArrayList<>();

        if (isBlank(dbUrl)) {
            errores.add("DB_URL (spring.datasource.url)");
        }
        if (isBlank(dbUser)) {
            errores.add("DB_USER (spring.datasource.username)");
        }
        if (isBlank(dbPassword)) {
            errores.add("DB_PASSWORD (spring.datasource.password)");
        }
        if (isBlank(adminEmail)) {
            errores.add("ADMIN_EMAIL (app.admin.email)");
        }
        if (isBlank(adminPassword)) {
            errores.add("ADMIN_PASSWORD (app.admin.password)");
        } else if (INSECURE_DEV_ADMIN_PASSWORD.equals(adminPassword.trim())) {
            errores.add("ADMIN_PASSWORD no puede usar la clave por defecto de desarrollo");
        }

        if (isBlank(corsAllowedOrigins)) {
            errores.add("CORS_ALLOWED_ORIGINS (app.cors.allowed-origins)");
        } else {
            boolean hasWildcard = Arrays.stream(corsAllowedOrigins.split(","))
                    .map(String::trim)
                    .anyMatch(origin -> "*".equals(origin) || origin.contains("*"));
            if (hasWildcard) {
                errores.add("CORS_ALLOWED_ORIGINS no puede contener comodines '*' en producción");
            }
        }

        if (!errores.isEmpty()) {
            String detalle = String.join(", ", errores);
            log.error("[SECURITY-PROD] Arranque abortado (fail-fast) a las {}: configuración faltante o insegura -> {}",
                    ZonedDateTime.now(SAN_JUAN_ZONE), detalle);
            throw new IllegalStateException(
                    "Error de seguridad en perfil 'prod': faltan o son inválidas las siguientes variables críticas: " + detalle
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
