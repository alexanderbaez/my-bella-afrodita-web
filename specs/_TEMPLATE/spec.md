# Spec 001 — {{FEATURE_TITLE}}

Estado: borrador | aprobada | implementada

## 1. Contexto y Objetivo
Describí el problema real de negocio o usuario que resuelve esta spec y cuál es el resultado esperado. *(Solo el QUÉ y el POR QUÉ; sin detalles de implementación ni nombres de archivos.)*

## 2. Usuarios / Actores
- **Actor principal:** *(ej. Administrador, Cliente final, Operador)*
- **Actor secundario:** *(opcional)*

## 3. Historias de Usuario
- **HU-1:** Como [rol], quiero [acción] para [valor de negocio].
- **HU-2:** Como [rol], quiero [acción] para [valor de negocio].

## 4. Definiciones
*(Solo si existen términos de negocio que puedan interpretarse de más de una manera.)*

## 5. Requisitos Funcionales (Formato EARS)
- **RF-01:** CUANDO [evento/disparador], EL SISTEMA DEBE [respuesta verificable].
- **RF-02:** SI [condición], ENTONCES EL SISTEMA DEBE [respuesta verificable].
- **RF-03:** MIENTRAS [estado], EL SISTEMA DEBE [respuesta verificable].

## 6. Requisitos No Funcionales
- **RNF-01 — Seguridad / Aislamiento:** Toda operación respeta autorización y aislamiento por `{{TENANT_KEY}}`.
- **RNF-02 — Rendimiento / UX:** Respuesta fluida en móvil (`360px`–`430px`) y escritorio con contraste WCAG AA.

## 7. Casos Límite
- Entrada vacía, inválida o duplicada.
- Concurrencia / doble clic / timeout de red.
- Usuario sin permisos o recurso inexistente.

## 8. Fuera de Alcance
- *(Listar explícitamente lo que NO se implementa en esta iteración.)*

## 9. Criterios de Finalización
- Todos los RF cubiertos por tests automatizados (`{{TEST_COMMAND}}`) en verde.
- Chequeo estático / linter (`{{LINT_COMMAND}}`) sin errores.
- `MEMORY.md` actualizado con el resumen de la spec.

## 10. Dudas Abiertas
- [NECESITA ACLARACIÓN] *(Eliminar esta sección o resolver cada punto antes de pasar a `Estado: aprobada`.)*
