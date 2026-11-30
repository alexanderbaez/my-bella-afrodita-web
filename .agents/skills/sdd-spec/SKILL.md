---
name: sdd-spec
description: SDD · Entrevista al usuario y genera la especificación funcional en formato EARS (uso: /sdd-spec 001-nombre idea inicial).
---

# SDD · Especificación Funcional (`/sdd-spec`)

**NO escribas código en ningún momento.** Leé `docs/constitution.md`, `MEMORY.md` y `specs/_TEMPLATE/spec.md`, y usá la skill `sdd` (`.agents/skills/sdd/SKILL.md`).

- **Carpeta de la spec:** `specs/<carpeta>/` (primer argumento indicado por el usuario).
- **Idea inicial:** el texto posterior al nombre de la carpeta.

Tu trabajo:
1. Hacé preguntas de **UNA en UNA** para eliminar ambigüedades (casos límite, errores, qué queda fuera de alcance). Máximo 5 preguntas.
2. Con las respuestas, generá `specs/<carpeta>/spec.md` siguiendo `specs/_TEMPLATE/spec.md`, con requisitos en formato EARS y `Estado: borrador`.
3. Solo el **QUÉ** y el **POR QUÉ**: nada de stack, arquitectura ni nombres de archivos.
