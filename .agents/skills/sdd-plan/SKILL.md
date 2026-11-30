---
name: sdd-plan
description: SDD · Genera el plan técnico (plan.md) a partir de una spec aprobada sin escribir código (uso: /sdd-plan 001-nombre).
---

# SDD · Plan Técnico (`/sdd-plan`)

Leé `docs/constitution.md`, `AGENTS.md`, `specs/_TEMPLATE/plan.md` y `specs/<carpeta>/spec.md`. Usá la skill `sdd` (`.agents/skills/sdd/SKILL.md`).

**NO escribas código.**

Generá `specs/<carpeta>/plan.md` cubriendo:
- Archivos que se crean o modifican y responsabilidad de cada uno.
- Funciones puras de lógica (inyectando fecha/hora cuando aplique a `America/Argentina/San_Juan`).
- Algoritmo principal en pseudocódigo.
- Diseño de interfaz y responsividad.
- Decisiones técnicas justificadas (con alternativa descartada).
- Estrategia de tests con `mvn -f backend/pom.xml test` y chequeo con `mvn -f backend/pom.xml test-compile` + `node --check`.

Si la spec no está aprobada o tiene dudas abiertas, frená y avisá al usuario.
