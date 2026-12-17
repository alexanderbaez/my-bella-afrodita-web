package com.bellafrodita.TiendaBellaAfrodita.security.config;

import com.bellafrodita.TiendaBellaAfrodita.security.filter.RateLimitFilter;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final CustomUserDetailsService customUserDetailsService;
    private final RateLimitFilter rateLimitFilter;

    @Value("${app.cors.allowed-origins:http://localhost:8080,http://127.0.0.1:8080}")
    private String corsAllowedOrigins;

    public SecurityConfig(CustomUserDetailsService customUserDetailsService, RateLimitFilter rateLimitFilter) {
        this.customUserDetailsService = customUserDetailsService;
        this.rateLimitFilter = rateLimitFilter;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(customUserDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .headers(headers -> headers
                .contentTypeOptions(Customizer.withDefaults())
                .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                .referrerPolicy(referrer -> referrer
                    .policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
            )
            .addFilterAfter(rateLimitFilter, CorsFilter.class)
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // 1. Endpoints PÚBLICOS de Checkout y creación de órdenes (clientes anónimos)
                .requestMatchers(HttpMethod.POST, "/api/ordenes/checkout", "/api/ordenes").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/ordenes/tracking/**", "/api/ordenes/seguimiento/**").permitAll()

                // 2. Endpoints de autenticación públicos
                .requestMatchers("/api/auth/login", "/api/auth/status", "/api/auth/logout", "/api/auth/me", "/api/auth/verify").permitAll()

                // 3. Catálogo público y reseñas destacadas (Lectura GET/HEAD).
                // HEAD debe permitirse explícitamente: `curl -I`, health checks, CDN y crawlers lo usan,
                // y sin esto caía en anyRequest().authenticated() (401 en producción).
                .requestMatchers(HttpMethod.GET, "/api/productos", "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/api/productos", "/api/productos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/resenas/destacadas").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/api/resenas/destacadas").permitAll()

                // 4. Envío público de reseñas
                .requestMatchers(HttpMethod.POST, "/api/resenas").permitAll()

                // 5. Recursos de administración: DEBEN evaluarse ANTES de los comodines públicos (/js/**)
                .requestMatchers("/admin.html", "/admin/**", "/js/admin.js").hasRole("ADMIN")

                // 6. Recursos estáticos y páginas web públicas
                .requestMatchers(HttpMethod.GET, "/", "/index.html", "/login.html", "/productos.html", "/producto.html", "/producto", "/producto/**", "/natura.html", "/catalogo.html", "/favicon.ico", "/error").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/", "/index.html", "/login.html", "/productos.html", "/producto.html", "/producto", "/producto/**", "/natura.html", "/catalogo.html", "/favicon.ico").permitAll()
                .requestMatchers("/error").permitAll()
                .requestMatchers(HttpMethod.GET, "/css/**", "/js/**", "/assets/**", "/images/**", "/static/**", "/uploads/**", "/thumbnails/**").permitAll()
                .requestMatchers(HttpMethod.HEAD, "/css/**", "/js/**", "/assets/**", "/images/**", "/static/**", "/uploads/**", "/thumbnails/**").permitAll()

                // 7. Endpoints de administración protegidos estrictamente para ROLE_ADMIN
                .requestMatchers("/api/admin", "/api/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/ordenes", "/api/ordenes/**").hasRole("ADMIN")
                .requestMatchers("/api/productos/admin", "/api/productos/admin/**").hasRole("ADMIN")
                .requestMatchers("/api/resenas/admin", "/api/resenas/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/upload", "/api/upload/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/productos", "/api/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/productos/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/productos/**").hasRole("ADMIN")

                // Todo lo demás requiere autenticación
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex
                // Si intenta acceder a /admin.html sin autenticación, redirige inmediatamente a /login.html
                // Para llamadas API o recursos protegidos, devuelve 401 Unauthorized
                .authenticationEntryPoint((request, response, authException) -> {
                    String uri = request.getRequestURI();
                    if ("/admin.html".equalsIgnoreCase(uri) || uri.endsWith("/admin.html")) {
                        response.sendRedirect("/login.html");
                    } else {
                        response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "No autorizado");
                    }
                })
                // Si no tiene el rol ADMIN para /admin.html, redirige a login con aviso de acceso denegado
                .accessDeniedHandler((request, response, accessDeniedException) -> {
                    String uri = request.getRequestURI();
                    if ("/admin.html".equalsIgnoreCase(uri) || uri.endsWith("/admin.html")) {
                        response.sendRedirect("/login.html?error=forbidden");
                    } else {
                        response.sendError(HttpServletResponse.SC_FORBIDDEN, "Acceso denegado: se requiere rol de administrador");
                    }
                })
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> allowedOrigins = Arrays.stream(corsAllowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toList();

        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(allowedOrigins);
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS", "HEAD"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept", "Origin", "X-Requested-With"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Evita que Spring Boot registre RateLimitFilter por fuera de la cadena de Spring Security,
     * asegurando que siempre se ejecute inmediatamente después de CorsFilter.
     */
    @Bean
    public FilterRegistrationBean<RateLimitFilter> rateLimitFilterRegistration(RateLimitFilter filter) {
        FilterRegistrationBean<RateLimitFilter> registration = new FilterRegistrationBean<>(filter);
        registration.setEnabled(false);
        return registration;
    }
}
