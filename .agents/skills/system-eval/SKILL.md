---
name: system-eval
description: Realiza una evaluación arquitectónica completa de Mi Bella Afrodita, sus módulos, seguridad y estado de madurez.
---

# Evaluación Integral del Sistema (`/system-eval`)

Realizá una auditoría técnica integral de `Mi Bella Afrodita` leyendo obligatoriamente `AGENTS.md`, `docs/constitution.md` y `MEMORY.md`.

Entregá un reporte claro y estructurado detallando:
1. Módulos y funcionalidades actualmente en producción.
2. Interacción entre frontend (`HTML5, CSS3, Vanilla JS, Bootstrap 5.3`), backend (`Java 21 / Spring Boot 3.4.3 / JPA / Security`) y base de datos (`MySQL 8 — bella_afrodita_db`).
3. Modelo de seguridad, autenticación y control de acceso por roles (single-tenant, `ROLE_ADMIN` vs rutas públicas).
4. Nivel de madurez, cobertura de tests (`mvn -f backend/pom.xml test`) y riesgos técnicos prioritarios.

**NO escribas ni modifiques código.** Entregá únicamente el diagnóstico técnico.
