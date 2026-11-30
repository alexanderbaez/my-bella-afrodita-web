# Agent Starter Kit — Arquitectura de Agentes, Reglas y Metodología SDD

Kit reutilizable de ingeniería asistida por agentes (Spec-Driven Development + Reglas Operativas + Skills Locales + Memoria Persistente).

## Estructura del Kit

```text
_AGENT_STARTER_KIT/
├── README.md                  # Esta guía de uso rápido
├── BOOTSTRAP_PROMPT.md        # Prompt de inicialización automática en un proyecto nuevo
├── AGENTS.md                  # Reglas operativas, guardarraíles de UI/UX, seguridad y verificación
├── MEMORY.md                  # Plantilla de memoria técnica viva del proyecto
├── docs/
│   └── constitution.md        # Principios innegociables del proyecto
├── specs/
│   └── _TEMPLATE/             # Plantilla base para crear specs/001-nombre-feature/
│       ├── spec.md
│       ├── plan.md
│       └── tasks.md
└── .agents/
    └── skills/                # Skills locales reutilizables (SDD, feature, auditoría, seguridad, fechas)
```

## Cómo usarlo en un proyecto nuevo

1. Copiá el contenido de `_AGENT_STARTER_KIT/` en la raíz de tu nuevo repositorio (`AGENTS.md`, `MEMORY.md`, `docs/`, `specs/`, `.agents/`).
2. Abrí una conversación con tu agente de programación y pegá el contenido completo de `BOOTSTRAP_PROMPT.md`.
3. El agente inspeccionará tu repositorio, reemplazará todos los placeholders `{{...}}` con datos reales de tu stack y dejará la arquitectura lista para trabajar con `/sdd-spec 001-...`.

## Placeholders incluidos

| Placeholder | Descripción | Ejemplo |
|---|---|---|
| `{{PROJECT_NAME}}` | Nombre del proyecto / producto | `MiApp SaaS` |
| `{{TECH_STACK}}` | Resumen del stack tecnológico | `Next.js 15 + NestJS + PostgreSQL` |
| `{{BACKEND_STACK}}` | Lenguaje, framework y ORM backend | `TypeScript / NestJS / Prisma` |
| `{{FRONTEND_STACK}}` | Framework UI, estilos y estado | `React 19 + Tailwind CSS` |
| `{{DATABASE}}` | Motor de base de datos principal | `PostgreSQL 16` |
| `{{BUILD_COMMAND}}` | Comando de compilación | `npm run build` |
| `{{TEST_COMMAND}}` | Comando de suite completa de tests | `npm test` |
| `{{LINT_COMMAND}}` | Comando de linter / chequeo estático | `npm run lint` |
| `{{DEPLOY_COMMAND}}` | Pipeline o comando de despliegue | `docker compose up -d --build` |
| `{{TENANT_KEY}}` | Clave de aislamiento multi-tenant (o `N/A`) | `organization_id` |
| `{{TIMEZONE}}` | Zona horaria de negocio | `America/Argentina/Buenos_Aires` |
| `{{LOCALE}}` | Idioma y variante de UI/copy | `es-AR` |
| `{{INFRA_PROFILE}}` | Perfil de recursos en producción | `VPS 2GB RAM / 1 vCPU` |
