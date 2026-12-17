# Spec 017 — Auditoría AppSec, Hardening XSS y Optimización VPS (`017-audit-seguridad-y-performance`)

## 1. Contexto y Objetivo
Ejecutar una auditoría integral de seguridad de aplicación (backend + frontend XSS) y rendimiento para VPS compartido sobre **"Lencería Mi Bella Afrodita"** (0 menciones a `"boutique"`), corrigiendo hallazgos concretos detectados en el código y documentando las medidas operativas a nivel infraestructura (Nginx/SSH/firewall).

## 2. Hallazgos Detectados y Requisitos Funcionales (EARS)
- **RF-1 (Restricción RBAC de Órdenes y Cabeceras HTTP de Seguridad en `SecurityConfig`):**
  - Eliminar el comodín `POST /api/ordenes/**` de `permitAll()`, restringiendo el acceso anónimo exclusivamente a `POST /api/ordenes/checkout` y `POST /api/ordenes`.
  - Configurar explícitamente cabeceras HTTP de seguridad en `SecurityConfig`: `X-Content-Type-Options: nosniff`, `X-Frame-Options: DENY` y `Referrer-Policy: strict-origin-when-cross-origin`, manteniendo CORS restringido por `app.cors.allowed-origins`.
  - Verificar integridad de cálculo server-side en `OrdenService` (precios minorista, mayorista x3 solo en `LENCERIA` y `% OFF` en `NATURA` calculados estrictamente desde MySQL).
- **RF-2 (Hardening de Subida de Archivos en `FileStorageService` y `FileUploadController`):**
  - Validar extensión permitida (`.jpg`, `.jpeg`, `.png`, `.webp`), tipo MIME real permitido (`image/jpeg`, `image/png`, `image/webp`), nombre no nulo/vacío, tamaño máximo explícito (`15 MB`), nombre UUID y protección contra path traversal.
  - Evitar exposición de mensajes internos de excepciones en respuestas HTTP 500 de `FileUploadController`.
- **RF-3 (Mitigación XSS en Frontend `script.js` y `producto.js`):**
  - Centralizar `escapeHtml()` en `script.js` y sanitizar toda interpolación dinámica en `innerHTML` dentro de `script.js` (tarjetas catálogo, destacados portada, carrito desde `localStorage`, reseñas y hotspots) y `producto.js` (ficha de producto y cross-sell).
- **RF-4 (Optimización de Recursos VPS en `application-prod.properties` + Guía Nginx):**
  - Ajustar `application-prod.properties` con `hikari.maximum-pool-size=5`, `minimum-idle=2`, `server.tomcat.threads.max=25`, `server.compression.enabled=true` y `server.servlet.session.cookie.secure=true` sin exponer secretos.
  - Documentar en `plan.md` el bloque recomendado de Nginx para servir `/images/**` directo con caché de 30 días y `limit_req` para `/api/auth/login`.

## 3. Requisitos No Funcionales
- **RNF-1:** `node --check` 6/6 JS sin errores.
- **RNF-2:** `mvn -f backend/pom.xml test` 100% en verde, sumando tests de regresión para cabeceras HTTP de seguridad, bloqueo de `POST /api/ordenes/**` arbitrario y rechazo de MIME spoofing en `/api/upload`.
- **RNF-3:** 0 menciones a `"boutique"` en `static/` y marcadores Open Graph intactos en `producto.html`.
