# Tasks — Spec 001: {{FEATURE_TITLE}}

> Implementar UNA tarea a la vez siguiendo TDD (test en rojo -> código -> test en verde -> marcar `[x]`).

- [ ] **T-01:** *(RF-01)* Crear modelos / DTOs / migración base.
  - **Hecho cuando:** Compila limpio (`{{BUILD_COMMAND}}`) y los tests de validación pasan.
- [ ] **T-02:** *(RF-01, RF-02)* Implementar lógica de servicio y consultas filtradas por `{{TENANT_KEY}}`.
  - **Hecho cuando:** Tests unitarios e integración de negocio y aislamiento multi-tenant pasan en verde.
- [ ] **T-03:** *(RF-02, RF-03)* Implementar interfaz de usuario responsiva (claro/oscuro + estados vacíos).
  - **Hecho cuando:** Linter (`{{LINT_COMMAND}}`) pasa sin errores y la vista funciona en móvil y escritorio.
- [ ] **T-04:** *(RNF-01, RNF-02)* Ejecutar regresión completa y actualizar `MEMORY.md`.
  - **Hecho cuando:** `{{TEST_COMMAND}}` termina 100% en verde y `MEMORY.md` refleja la nueva spec.
