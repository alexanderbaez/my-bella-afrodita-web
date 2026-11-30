package com.bellafrodita.TiendaBellaAfrodita.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Filtro HTTP liviano de Rate Limiting en memoria para VPS de bajos recursos.
 * Usa ConcurrentHashMap con ventana fija de 60s y purga periódica TTL sin dependencias externas.
 */
@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    public static final ZoneId SAN_JUAN_ZONE = ZoneId.of("America/Argentina/San_Juan");
    private static final long WINDOW_MILLIS = 60_000L;
    private static final int MAX_TRACKED_ENTRIES = 5_000;

    private final int loginMaxPerMinute;
    private final int checkoutMaxPerMinute;
    private final int resenasMaxPerMinute;
    private final Clock clock;

    private final ConcurrentHashMap<String, WindowCounter> buckets = new ConcurrentHashMap<>();
    private final AtomicLong lastCleanupMillis = new AtomicLong(0L);

    @Autowired
    public RateLimitFilter(
            @Value("${app.rate-limit.login-per-minute:5}") int loginMaxPerMinute,
            @Value("${app.rate-limit.checkout-per-minute:10}") int checkoutMaxPerMinute,
            @Value("${app.rate-limit.resenas-per-minute:5}") int resenasMaxPerMinute) {
        this(loginMaxPerMinute, checkoutMaxPerMinute, resenasMaxPerMinute, Clock.system(SAN_JUAN_ZONE));
    }

    RateLimitFilter(int loginMaxPerMinute, int checkoutMaxPerMinute, int resenasMaxPerMinute, Clock clock) {
        this.loginMaxPerMinute = loginMaxPerMinute;
        this.checkoutMaxPerMinute = checkoutMaxPerMinute;
        this.resenasMaxPerMinute = resenasMaxPerMinute;
        this.clock = clock;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        RateLimitRule rule = resolveRule(request.getMethod(), request.getRequestURI());
        if (rule == null) {
            filterChain.doFilter(request, response);
            return;
        }

        long nowMillis = clock.millis();
        cleanupExpiredIfNeeded(nowMillis);

        String clientIp = extractClientIp(request);
        String key = rule.bucketName() + ":" + clientIp;

        WindowCounter counter = buckets.compute(key, (k, existing) -> {
            if (existing == null || nowMillis - existing.windowStartMillis >= WINDOW_MILLIS) {
                return new WindowCounter(nowMillis, 1);
            }
            return new WindowCounter(existing.windowStartMillis, existing.count + 1);
        });

        if (counter.count > rule.maxRequests()) {
            long remainingMillis = Math.max(1_000L, (counter.windowStartMillis + WINDOW_MILLIS) - nowMillis);
            long retryAfterSeconds = (remainingMillis + 999L) / 1_000L;
            String timestamp = ZonedDateTime.ofInstant(clock.instant(), SAN_JUAN_ZONE)
                    .format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);

            log.warn("[RATE-LIMIT] Bloqueo 429 en bucket={} uri={} ip={} intentos={} timestamp={}",
                    rule.bucketName(), request.getRequestURI(), clientIp, counter.count, timestamp);

            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", String.valueOf(retryAfterSeconds));
            response.setCharacterEncoding(StandardCharsets.UTF_8.name());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8");

            String body = String.format(
                    "{\"error\":\"Demasiadas solicitudes\",\"mensaje\":\"%s\",\"retryAfterSeconds\":%d,\"timestamp\":\"%s\"}",
                    rule.errorMessage(),
                    retryAfterSeconds,
                    timestamp
            );
            response.getWriter().write(body);
            return;
        }

        filterChain.doFilter(request, response);
    }

    RateLimitRule resolveRule(String method, String uri) {
        if (!"POST".equalsIgnoreCase(method) || uri == null) {
            return null;
        }
        String normalizedPath = uri.endsWith("/") && uri.length() > 1
                ? uri.substring(0, uri.length() - 1)
                : uri;

        if ("/api/auth/login".equals(normalizedPath)) {
            return new RateLimitRule(
                    "LOGIN",
                    loginMaxPerMinute,
                    "Demasiados intentos de inicio de sesión. Por favor, aguardá un minuto antes de volver a intentar."
            );
        }
        if ("/api/ordenes".equals(normalizedPath) || "/api/ordenes/checkout".equals(normalizedPath)) {
            return new RateLimitRule(
                    "CHECKOUT",
                    checkoutMaxPerMinute,
                    "Superaste el límite de pedidos por minuto. Por favor, aguardá unos segundos e intentá nuevamente."
            );
        }
        if ("/api/resenas".equals(normalizedPath)) {
            return new RateLimitRule(
                    "RESENAS",
                    resenasMaxPerMinute,
                    "Superaste el límite de reseñas enviadas por minuto. Por favor, aguardá un momento e intentá nuevamente."
            );
        }
        return null;
    }

    String extractClientIp(HttpServletRequest request) {
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.isBlank()) {
            String firstIp = forwarded.split(",")[0].trim();
            if (!firstIp.isEmpty()) {
                return firstIp;
            }
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.isBlank()) {
            return realIp.trim();
        }
        return request.getRemoteAddr() != null ? request.getRemoteAddr() : "unknown";
    }

    private void cleanupExpiredIfNeeded(long nowMillis) {
        long lastCleanup = lastCleanupMillis.get();
        boolean timeDue = (nowMillis - lastCleanup) >= WINDOW_MILLIS;
        boolean sizeExceeded = buckets.size() >= MAX_TRACKED_ENTRIES;

        if ((timeDue || sizeExceeded) && lastCleanupMillis.compareAndSet(lastCleanup, nowMillis)) {
            buckets.entrySet().removeIf(entry -> (nowMillis - entry.getValue().windowStartMillis) >= WINDOW_MILLIS);
            if (buckets.size() >= MAX_TRACKED_ENTRIES) {
                buckets.clear();
            }
        }
    }

    public void clearBuckets() {
        buckets.clear();
    }

    private record WindowCounter(long windowStartMillis, int count) {}

    record RateLimitRule(String bucketName, int maxRequests, String errorMessage) {}
}
