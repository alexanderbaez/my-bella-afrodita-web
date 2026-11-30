---
name: audit-infra
description: Audita el sistema o una funcionalidad propuesta para garantizar eficiencia de recursos (RAM, base de datos, CPU y red) en VPS compartido de bajos recursos.
---

# Auditoría de Rendimiento e Infraestructura (`/audit-infra`)

Realizá una auditoría estricta de consumo de recursos sobre el sistema actual o la funcionalidad propuesta, considerando la infraestructura objetivo: **`VPS compartido de bajos recursos (perfil prod: HikariCP máx. 3 conexiones, Tomcat máx. 20 hilos, JMX desactivado, GZIP, assets externos en /opt/bella-afrodita/*)`**.

Evaluá críticamente:
1. **Memoria (RAM):** Políticas de caché (TTL/tamaño máximo), procesamiento de imágenes (`BufferedImage` en `ProductoViewController`), riesgo de fugas de memoria o cargas masivas sin paginación.
2. **Base de Datos (`MySQL 8 — bella_afrodita_db`):** Índices faltantes, riesgo de consultas N+1 (con `spring.jpa.open-in-view=false`), tamaño del pool HikariCP (máx. 3 conexiones en prod) y escaneos completos de tabla.
3. **CPU y Red:** Concurrencia/bloqueos en descuento de stock, tamaño de payloads JSON, compresión GZIP, `Cache-Control` en estáticos y rate limiting en endpoints públicos (`POST /api/ordenes`, `POST /api/resenas`, `POST /api/auth/login`).

Indicá si la funcionalidad pone en riesgo la estabilidad bajo concurrencia y proponé mejoras concretas. **NO escribas código todavía.**
