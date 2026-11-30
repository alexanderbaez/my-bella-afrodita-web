---
name: sdd-tasks
description: SDD · Divide el plan técnico aprobado en tareas pequeñas y verificables en tasks.md (uso: /sdd-tasks 001-nombre).
---

# SDD · Desglose de Tareas (`/sdd-tasks`)

A partir de `specs/<carpeta>/spec.md` y `specs/<carpeta>/plan.md`, generá `specs/<carpeta>/tasks.md` siguiendo `specs/_TEMPLATE/tasks.md` y la skill `sdd`:

- Tareas pequeñas (máx. 20–30 min cada una), ordenadas por dependencia.
- Cada tarea indica los RF que cubre y un criterio `"Hecho cuando:"` verificable.
- Checkboxes (`- [ ]`).
- Máximo 10 tareas; si surgen más, proponé dividir la spec o agrupar por fases coherentes.
