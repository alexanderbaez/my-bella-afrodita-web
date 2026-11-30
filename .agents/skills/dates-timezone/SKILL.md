---
name: dates-timezone
description: Úsala siempre que escribas, modifiques o revises código que involucre fechas, horas, cierres diarios, vencimientos o reportes en Mi Bella Afrodita.
---

# Manejo Seguro de Fechas y Zona Horaria (`America/Argentina/San_Juan`)

Los errores de zona horaria desplazan reportes, fechas de órdenes, reseñas y cierres diarios. Seguí estas reglas estrictas:

## Reglas Generales
- **Zona Horaria Oficial:** `America/Argentina/San_Juan`.
- **Formato Visual (`es-AR`):** Respetar el formato regional argentino (`DD/MM/YYYY` y `DD/MM/YYYY HH:mm`) de forma consistente en UI y panel de administración.

## Reglas Backend (`Java 21 / Spring Boot 3.4.3`)
- Obtener la fecha/hora actual inyectando explícitamente `ZoneId.of("America/Argentina/San_Juan")` o `Clock` configurado (nunca depender del timezone implícito del contenedor o servidor).
- En funciones puras de cálculo temporal, recibir `now` / `today` o `Clock` como parámetro para facilitar tests deterministas.

## Reglas Frontend (`HTML5 / Vanilla JS`)
- **PROHIBIDO** usar `new Date().toISOString().slice(0, 10)` para calcular "hoy" en zona local: convierte a UTC y al final del día salta al día siguiente.
- Construir fechas locales usando `getFullYear()`, `getMonth() + 1`, `getDate()` o formateadores explícitos con `Intl.DateTimeFormat('es-AR', { timeZone: 'America/Argentina/San_Juan' })`.

## Checklist de Revisión
- [ ] ¿Las fechas mostradas al usuario usan el formato de `es-AR`?
- [ ] ¿Se evitó `toISOString()` para fechas locales de negocio?
- [ ] ¿El backend usa explícitamente `America/Argentina/San_Juan` en creación de órdenes, reseñas, filtros diarios y reportes?
