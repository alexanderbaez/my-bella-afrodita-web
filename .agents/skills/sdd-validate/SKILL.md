---
name: sdd-validate
description: SDD · Valida la spec requisito por requisito (RF por RF) ejecutando la suite de tests y verificando la interfaz (uso: /sdd-validate 001-nombre).
---

# SDD · Validación de Especificación (`/sdd-validate`)

Recorré `specs/<carpeta>/spec.md` requisito por requisito:

1. Para cada RF indicá qué test lo cubre y el resultado real de ejecutar `mvn -f backend/pom.xml test`.
2. Para los RF visuales o de UX, verificá en navegador / DevTools (incluyendo viewport móvil `375px` y accesibilidad táctil).
3. Si algún RF falla o no está cubierto, reportalo explícitamente. **NO arregles nada todavía.**
4. Evaluá los criterios de finalización y emití veredicto final: ¿la spec está cumplida?
