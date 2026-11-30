---
name: sdd
description: Úsala siempre que trabajes con Spec-Driven Development en Mi Bella Afrodita (docs/constitution.md o cualquier archivo dentro de specs/) — redactar, revisar o cambiar specs, planes y tareas, o implementar y validar tareas.
---

# Spec-Driven Development (SDD)

## Flujo
Constitución → Spec → Clarificación → Plan → Tareas → Implementación → Validación → Cambio.
- Nunca pases a la siguiente fase sin la aprobación explícita del usuario.
- La spec manda: si algo no está en la spec, no se implementa. Si falta una decisión, frená y preguntá.
- Un cambio de requisitos se hace primero en `spec.md`, luego en `plan.md` y `tasks.md`, y por último en el código.
- Cada spec vive en su carpeta: `specs/NNN-nombre/` con `spec.md`, `plan.md` y `tasks.md` (partiendo de `specs/_TEMPLATE/`).
- Al terminar cada fase relevante, actualizá `MEMORY.md`.

## Requisitos en EARS
- `RF-x:` CUANDO [trigger], EL SISTEMA DEBE [respuesta].
- `RF-x:` SI [condición], ENTONCES EL SISTEMA DEBE [respuesta].
- `RF-x:` MIENTRAS [estado], EL SISTEMA DEBE [respuesta].
- `RF-x:` EL SISTEMA DEBE [respuesta general].
Cada RF debe ser objetivamente verificable (sin adjetivos ambiguos como "rápido" o "bonito" sin métrica).

## Implementación
Una sola tarea a la vez: tests primero (en rojo), después el código, verificación con `mvn -f backend/pom.xml test` en verde, marcar `[x]` en `tasks.md` y detenerse.
