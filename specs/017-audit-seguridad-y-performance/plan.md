# Plan Técnico — Spec 017 (`017-audit-seguridad-y-performance`)

## 1. Cambios de Código
1. **`SecurityConfig.java`:**
   - Cambiar `.requestMatchers(HttpMethod.POST, "/api/ordenes/checkout", "/api/ordenes", "/api/ordenes/**").permitAll()` por `.requestMatchers(HttpMethod.POST, "/api/ordenes/checkout", "/api/ordenes").permitAll()`.
   - Agregar `.headers(headers -> headers.contentTypeOptions(Customizer.withDefaults()).frameOptions(HeadersConfigurer.FrameOptionsConfig::deny).referrerPolicy(r -> r.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN)))`.
2. **`FileStorageService.java` y `FileUploadController.java`:**
   - Agregar `ALLOWED_CONTENT_TYPES` (`image/jpeg`, `image/jpg`, `image/png`, `image/webp`) y `MAX_FILE_SIZE_BYTES = 15L * 1024 * 1024`.
   - Validar `originalFilename != null && !blank`, tamaño <= 15 MB, extensión y `contentType` real antes de escribir con `UUID + extension` y check de path traversal.
   - En `FileUploadController`, registrar error con SLF4J y devolver mensaje genérico seguro en HTTP 500.
3. **Frontend XSS (`script.js` y `producto.js`):**
   - Definir `escapeHtml(value)` en `script.js` (`window.escapeHtml = escapeHtml`) y aplicarlo en `renderizarProductos`, `cargarDestacadosInicio`, `renderizarListaCarrito`, `renderizarResenasCards` y `abrirHotspotHero`.
   - Aplicar `escapeHtmlProducto()` en `renderizarFichaProducto` y `renderizarCrossSell` en `producto.js`.
4. **Optimización VPS (`application-prod.properties`):**
   - `spring.datasource.hikari.maximum-pool-size=5`, `minimum-idle=2`.
   - `server.tomcat.threads.max=25`.
   - `server.compression.enabled=true`, `server.compression.min-response-size=1024`, `server.compression.mime-types=text/html,text/xml,text/plain,text/css,text/javascript,application/javascript,application/json,image/svg+xml`.
   - `server.servlet.session.cookie.secure=true`.
5. **Tests de Regresión:**
   - `SecurityHardeningIntegrationTest`: verificar cabeceras `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY`, `Referrer-Policy: strict-origin-when-cross-origin` y rechazo `401` en `POST /api/ordenes/999/accion-no-publica`.
   - `FileUploadIntegrationTest`: verificar rechazo `400` ante archivo con extensión `.jpg` pero MIME `text/html` (spoofing).

---

## 2. Bloque Recomendado de Nginx para Producción (VPS)

Agregar la zona de rate limiting en `/etc/nginx/nginx.conf` (dentro del bloque `http { ... }`):

```nginx
# Protección anti fuerza bruta en login (5 req/min por IP, ráfaga de 3)
limit_req_zone $binary_remote_addr zone=bella_login_limit:10m rate=5r/m;
```

Y dentro del `server { ... }` de `/etc/nginx/sites-available/bellaafrodita.baezpos.com`:

```nginx
server {
    listen 443 ssl http2;
    server_name bellaafrodita.baezpos.com;

    # Cabeceras de seguridad adicionales en capa edge
    add_header X-Content-Type-Options "nosniff" always;
    add_header X-Frame-Options "DENY" always;
    add_header Referrer-Policy "strict-origin-when-cross-origin" always;
    add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

    client_max_body_size 30M;

    # 1. Servir imágenes estáticas directamente desde disco (libera hilos Tomcat y RAM JVM)
    location /images/ {
        alias /opt/bella-afrodita/images/;
        expires 30d;
        add_header Cache-Control "public, max-age=2592000, immutable";
        access_log off;
        try_files $uri @spring_backend;
    }

    location /uploads/ {
        alias /opt/bella-afrodita/uploads/;
        expires 30d;
        add_header Cache-Control "public, max-age=2592000, immutable";
        access_log off;
        try_files $uri =404;
    }

    location /thumbnails/ {
        alias /opt/bella-afrodita/thumbnails/;
        expires 30d;
        add_header Cache-Control "public, max-age=2592000, immutable";
        access_log off;
        try_files $uri @spring_backend;
    }

    # 2. Rate limiting estricto en login antes de llegar a Spring Boot
    location = /api/auth/login {
        limit_req zone=bella_login_limit burst=3 nodelay;
        limit_req_status 429;
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # 3. Proxy inverso hacia Spring Boot
    location / {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    location @spring_backend {
        proxy_pass http://127.0.0.1:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }
}
```
