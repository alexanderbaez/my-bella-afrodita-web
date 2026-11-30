---
name: sdd-constitution
description: SDD · Propone o revisa la constitución del proyecto (docs/constitution.md) con principios innegociables cortos y verificables.
---

# SDD · Constitución del Proyecto (`/sdd-constitution`)

Vamos a crear o revisar `docs/constitution.md` para `Mi Bella Afrodita`. Usá la skill `sdd` (`.agents/skills/sdd/SKILL.md`).

Antes de proponer nada, leé `AGENTS.md`, `MEMORY.md` y la estructura actual del repositorio.

Proponé 6 a 8 principios innegociables, cortos y verificables que cubran:
- Simplicidad, estabilidad del stack (`Java 21 + Spring Boot 3.4.3 + MySQL 8 + HTML5/CSS3/Vanilla JS + Bootstrap 5.3`) y eficiencia en VPS
- Relación entre spec y código
- Seguridad, autorización por rol (`ROLE_ADMIN`) e integridad comercial en servidor
- Política de tests (`mvn -f backend/pom.xml test`) y chequeo estático (`mvn -f backend/pom.xml test-compile` + `node --check`)
- UX mobile-first, identidad de marca y Social Previews
- Idioma (`es-AR`), codificación UTF-8 y zona horaria (`America/Argentina/San_Juan`)

**NO escribas el archivo todavía:** esperá aprobación del usuario.
