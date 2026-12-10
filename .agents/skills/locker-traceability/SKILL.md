---
name: locker-traceability
description: Contrasta requisitos, casos de uso, BCE, clases Java, pruebas y diagramas UML con ReqView; actualiza trazabilidad controladamente. No usar para generar código sin relación con especificaciones.
---
# Trazabilidad y revisión
- Usar IDs nativos y lógicos de `requerimientos.md` y `referencias-dev/`. Verificar proyecto vigente mediante MCP si está disponible. No utilizar respaldos vacíos ni tratar secciones como requisitos.
- Construir mapeo comprobable RN → RU → CU → RF → CA → CD → CP, y CD → archivo/método real, CP → prueba/evidencia. Enlaces semánticos, no cobertura inflada por transitividad. CA de exportación = 12, diagrama revisado = 17: conciliar explícitamente, no renumerar ni crear clases Java innecesarias.
- Antes de escribir ReqView: cerrar Desktop, comprobar procesos y locks, validar, respaldo fuera de Git, MCP global para escritura, MCP local para auditoría, validar de nuevo. Si falta una capacidad, dejar cambio propuesto y pendiente; no editar JSON manualmente ni borrar locks.
- Para diagramas, conservar Draw.io editable, UML adecuado al tipo y exportación SVG de Desktop con tema claro. Revisar visualmente las vistas y correspondencia con código. No considerar XML válido como UML aprobado.
- Actualizar solo los artefactos afectados; registrar evidencia breve y cambios de línea base. No repetir auditorías extensas.
