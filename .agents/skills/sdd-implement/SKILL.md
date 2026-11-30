---
name: sdd-implement
description: SDD · Implementa UNA tarea de tasks.md con enfoque TDD (tests primero) y se detiene al finalizar (uso: /sdd-implement 001-nombre T-01).
---

# SDD · Implementación de Tarea (`/sdd-implement`)

Implementá **SOLO** la tarea indicada (ej. `T-01`) de `specs/<carpeta>/tasks.md`, siguiendo `specs/<carpeta>/plan.md`, `AGENTS.md` y la skill `sdd`.

1. Escribí primero los tests y comprobá que fallan.
2. Escribí el código mínimo necesario hasta que pasen.
3. Ejecutá `mvn -f backend/pom.xml test-compile`, `node --check` sobre los `.js` modificados y `mvn -f backend/pom.xml test`, mostrando el resultado real.
4. Marcá la tarea como hecha (`[x]`) en `tasks.md` indicando los RF cubiertos.

Después **DETENETE**. No inicies la siguiente tarea sin aprobación.
