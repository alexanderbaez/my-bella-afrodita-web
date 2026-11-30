# Plan Técnico — Spec 001: {{FEATURE_TITLE}}

## 1. Archivos a Crear o Modificar
| Archivo | Responsabilidad | RF Cubiertos |
|---|---|---|
| `ruta/al/archivo-backend` | Lógica de dominio / persistencia / endpoint | RF-01, RF-02 |
| `ruta/al/archivo-frontend` | Interfaz de usuario / validaciones / estados | RF-01, RF-03 |
| `ruta/al/test` | Tests unitarios y de integración | RF-01..RF-03 |

## 2. Funciones Puras y Reglas de Negocio
- *(Listar funciones puras testeables sin efectos secundarios; inyectar `now`/`today` explícitamente cuando haya lógica de fechas en `{{TIMEZONE}}`.)*

## 3. Flujo / Algoritmo Principal (Pseudocódigo)
```text
1. Validar autenticación, permisos y {{TENANT_KEY}}.
2. Validar payload de entrada y reglas de negocio.
3. Ejecutar operación transaccional / actualización de estado.
4. Invalidar caché (si aplica) y retornar DTO de respuesta.
```

## 4. Diseño de Interfaz y UX
- Comportamiento en móvil (`360px`–`430px`) y escritorio.
- Compatibilidad hermética con `[data-theme="light"]` y `[data-theme="dark"]`.
- Estados de carga, error y estado vacío.

## 5. Decisiones Técnicas y Alternativas Descartadas
- **Decisión 1:** *(Qué se eligió y por qué)* — *Alternativa descartada:* *(Por qué se descartó).*

## 6. Estrategia de Verificación y Tests
- Tests unitarios de reglas puras y casos límite.
- Tests de integración verificando aislamiento por `{{TENANT_KEY}}` y contratos HTTP.
- Ejecución completa de `{{LINT_COMMAND}}` y `{{TEST_COMMAND}}`.
