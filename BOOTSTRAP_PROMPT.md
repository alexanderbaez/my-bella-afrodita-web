# BOOTSTRAP PROMPT — Inicialización de Arquitectura de Agentes en Proyecto Nuevo

> **Instrucciones de uso:**
> 1. Copiá el contenido de `_AGENT_STARTER_KIT/` en la raíz de tu repositorio destino (`AGENTS.md`, `MEMORY.md`, `docs/`, `specs/`, `.agents/`).
> 2. Abrí una nueva sesión con tu agente de IA en ese repositorio y pegá el prompt que aparece debajo.

---

```text
ACTUÁ COMO ARQUITECTO DE SOFTWARE PRINCIPAL E INICIALIZÁ LA ARQUITECTURA DE AGENTES DE ESTE REPOSITORIO.

Acabo de copiar las plantillas base del Agent Starter Kit en la raíz del proyecto (`AGENTS.md`, `MEMORY.md`, `docs/constitution.md`, `specs/_TEMPLATE/` y `.agents/skills/`).

Tu misión en esta sesión (SIN modificar código de negocio ni dependencias del proyecto) es:

1. **Auditar el repositorio actual:**
   - Detectá automáticamente el nombre del proyecto, el stack real (backend, frontend, base de datos, ORM, framework de tests, linters, CI/CD, Dockerfile o scripts de despliegue).
   - Identificá la arquitectura de carpetas, el modelo de autenticación/autorización, si el proyecto es multi-tenant (y cuál es la clave de tenant) o single-tenant, y qué zona horaria / idioma utiliza la interfaz.
   - Verificá los comandos reales de build, lint y test ejecutando una prueba de lectura/validación sin alterar código productivo.

2. **Adaptar automáticamente todos los archivos del kit reemplazando el 100% de los placeholders `{{...}}`:**
   - `AGENTS.md`: completá stack, comandos exactos de compilación/lint/test, convenciones de código, reglas de UI/UX y guardarraíles reales de este repositorio.
   - `docs/constitution.md`: redactá los principios innegociables adaptados a este proyecto (eliminando lo que no aplique y agregando invariantes críticos detectados en el código).
   - `MEMORY.md`: generá la fotografía técnica inicial del proyecto (módulos existentes, arquitectura, reglas de dominio detectadas, decisiones técnicas observables y baseline actual de tests).
   - `.agents/skills/*`: adaptá las referencias de comandos (`{{TEST_COMMAND}}`, `{{LINT_COMMAND}}`, `{{TENANT_KEY}}`, `{{TIMEZONE}}`, `{{INFRA_PROFILE}}`) en todas las skills locales. Si alguna skill no aplica (por ejemplo, `multitenant-security` en un proyecto single-tenant), consultame si prefiero conservarla como guía de seguridad por usuario o removerla.

3. **Dejar lista la primera spec:**
   - Conservá `specs/_TEMPLATE/` intacta como plantilla reutilizable.
   - Proponeme los 3 posibles primeros objetivos para crear `specs/001-...` según el estado actual del repositorio.

4. **Reporte final:**
   - Entregame un resumen breve con todos los archivos adaptados, el resultado del comando de tests actual y confirmame que no quedó ningún placeholder `{{...}}` pendiente.
```
