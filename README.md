# LockerControl QSA — kit de desarrollo para Antigravity

Paquete de contexto listo para iniciar Construcción, no aplicación implementada. Stack elegido: Java 21 + Spring Boot 3.5.x + Thymeleaf + Bootstrap 5 + H2 persistente. Incluye las cinco exportaciones ReqView convertidas a Markdown, tres skills propias y los diagramas revisados como referencia. No contiene proyecto ReqView nativo, secretos, dependencias descargadas ni resultados de pruebas ficticios.

## Si ya tienes el repositorio (recomendado)
Descomprime fuera del repo; desde la raíz de `locker-control-antigravity/`:
```bash
bash /ruta/LockerControl_dev_kit/integrar.sh "$PWD"
bash scripts/preflight-dev.sh
agy
```
Pega el contenido de `PROMPT-INICIO.md`. El script no sobrescribe archivos; si existe AGENTS.md, instala las instrucciones nuevas como `AGENTS.construccion.md`. Si existen otros nombres coincidentes, los conserva y muestra la ruta de origen para comparar. Revisa las reglas antiguas y autoriza explícitamente Fase III en el prompt. No copies respaldos de ReqView ni sustituyas los datos actuales. Si se necesita nueva revisión de las decisiones, ajusta DECISIONES.md.

## Si empiezas en un directorio nuevo
Usa la carpeta del ZIP como raíz, ejecuta `bash scripts/preflight-dev.sh` y `agy`. Lee PROMPT-INICIO.md. El kit permite trabajar con especificaciones exportadas sin ReqView; la trazabilidad nativa se integra después desde el repositorio real. No hace falta instalar un MCP adicional.

## Archivos principales
- AGENTS.md: instrucciones estándar del agente (plural).
- requerimientos.md: REQ íntegro con IDs y reglas.
- progress.md: seguimiento real por incremento.
- DECISIONES.md: supuestos y conflictos pendientes.
- PLAN-DESARROLLO.md: orden de construcción y evidencias.
- referencias-dev/: CU, CA, CD, CP, consigna y arquitectura anterior; diagramas editables de referencia (CUC y ER en última revisión).
- PRODUCT.md y DESIGN.md: contexto breve de producto/UI.
- SKILLS.md: instalación opcional Ponytail e Impeccable y tres skills locales.

No se ejecutó Java ni Antigravity aquí. El preflight solo comprueba herramientas y no modifica el entorno. Las versiones de Spring Boot y dependencias deben verificarse en el equipo. Las pruebas y evidencias se crean únicamente contra código real.
