---
name: sdd-change
description: SDD · Nuevo requisito — primero actualiza la spec en formato EARS, luego evalúa impacto en plan y tareas antes de tocar código (uso: /sdd-change 001-nombre requisito).
---

# SDD · Cambio o Nuevo Requisito (`/sdd-change`)

Nuevo requisito para `specs/<carpeta>/`:

**Regla estricta:** NO toques código. Usá la skill `sdd`.

1. Actualizá `specs/<carpeta>/spec.md`: nuevo RF (o modificación de uno existente) en formato EARS, casos límite y fuera de alcance.
2. Indicá qué secciones de `plan.md` y `tasks.md` deberán actualizarse después.
3. Mostrá el diff de `spec.md` y esperá aprobación del usuario.
