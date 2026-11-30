---
name: role-security
description: Guía de seguridad RBAC y control de acceso por roles (ROLE_ADMIN vs endpoints públicos/anónimos) en Mi Bella Afrodita.
---

# Reglas de Oro de Seguridad RBAC (`ROLE_ADMIN` vs Público)

`Mi Bella Afrodita` es una aplicación **single-tenant** cuya seguridad se basa en **RBAC** (Control de Acceso Basado en Roles) sobre sesión HTTP (`DaoAuthenticationProvider` + `BCryptPasswordEncoder`).

## Reglas Innegociables
- **Separación estricta `ROLE_ADMIN` vs Público:** Todo endpoint y recurso administrativo (`/admin.html`, `/js/admin.js`, `/api/admin/**`, mutaciones en `/api/productos/**`, gestión en `/api/ordenes/**`, `/api/resenas/admin/**`, `/api/upload/**`) DEBE exigir `hasRole("ADMIN")` en `SecurityConfig`.
- **Orden crítico de matchers en `SecurityConfig`:** `/admin.html` y `/js/admin.js` deben declararse **antes** de los comodines públicos (`/js/**`). Las rutas públicas de lectura deben permitir explícitamente `GET` y `HEAD`.
- **CORS centralizado y restringido:** Prohibido usar `@CrossOrigin(origins = "*")` en controladores o wildcard `*` en producción. Los orígenes permitidos se configuran únicamente vía `app.cors.allowed-origins` en `SecurityConfig`.
- **Rate Limiting en endpoints públicos sensibles:** `POST /api/auth/login`, `POST /api/ordenes`, `POST /api/ordenes/checkout` y `POST /api/resenas` deben estar protegidos contra ráfagas por IP devolviendo `HTTP 429 Too Many Requests` en `es-AR`.
- **Cero secretos hardcodeados en código o configuración:** Credenciales de BD y administrador maestro se leen desde variables de entorno con validación `fail-fast` obligatoria en perfil `prod`.
- **Integridad en servidor:** Precios, descuentos mayoristas (`>= 3 prendas`), totales y stock se calculan exclusivamente desde MySQL; jamás confiar en roles o importes del cliente.

## Checklist de Revisión Antes de Terminar
- [ ] ¿El endpoint está correctamente clasificado en `SecurityConfig` (público vs `hasRole("ADMIN")`)?
- [ ] ¿Se evitó `@CrossOrigin(origins = "*")` en el controlador?
- [ ] ¿Los recursos públicos de lectura permiten `GET` y `HEAD`?
- [ ] ¿Se validan las entradas con Bean Validation y se sanitizan campos públicos contra XSS?
- [ ] ¿Existe un test de integración verificando acceso anónimo (`401`), rol insuficiente (`403`) y `ROLE_ADMIN` (`200`/`201`)?
