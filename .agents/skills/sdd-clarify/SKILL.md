---
name: sdd-clarify
description: SDD · Revisa y audita una spec como un QA estricto (solo detecta ambigüedades, contradicciones, casos límite y conflictos con la constitución, no resuelve).
---

# SDD · Clarificación y Auditoría QA (`/sdd-clarify`)

Revisá `specs/<carpeta>/spec.md` como un QA estricto usando la skill `sdd` (`.agents/skills/sdd/SKILL.md`).

Listá en formato numerado:
1. Ambigüedades restantes (requisitos no verificables).
2. Contradicciones entre requisitos.
3. Casos límite no cubiertos.
4. Conflictos con `docs/constitution.md` y `AGENTS.md`.

No propongas soluciones todavía: solo detectá y reportá.
