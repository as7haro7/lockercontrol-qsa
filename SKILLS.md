# Skills: instalar solo lo necesario

Antigravity descubre skills del proyecto en `.agents/skills/<nombre>/SKILL.md`. Las tres incluidas son locales, sin dependencias, y no son plugins externos.

| Skill | Uso |
|---|---|
| locker-spring | Java/Spring MVC/JPA/H2, autenticación y reglas financieras |
| locker-qsa | Playwright, JUnit, JaCoCo, McCabe y evidencias |
| locker-traceability | Correspondencia REQ/CU/CA/CD/CP y auditoría segura |
| Ponytail (externa, opcional) | Cambios mínimos, evitar sobreingeniería |
| Impeccable (externa, opcional) | Consistencia UI, accesibilidad y auditoría visual |

## Instalación externa opcional (desde el proyecto)
Revisar código y manifiestos de origen antes de instalar; no activar hooks ni permisos globales innecesarios. No se han instalado ni ejecutado aquí.

Ponytail, instalación documentada por su autor para Antigravity CLI:
```bash
agy plugin install https://github.com/DietrichGebert/ponytail
```
Si la versión local no admite ese comando, no actualizar automáticamente: consultar `agy plugin --help` y el INSTALL.md oficial. Alternativa: instalar solo la skill mediante el instalador oficial interactivo `npx skills add DietrichGebert/ponytail`, elegir Antigravity si aparece y ámbito proyecto. No reemplazar AGENTS.md por el del plugin. Invocar `/ponytail` y `/ponytail-review` si aparecen; no usar modo que omita controles.

Impeccable:
```bash
npx impeccable install
```
Elegir Antigravity y ámbito del proyecto. Revisar archivos creados. Usar `/impeccable` cuando esté disponible; dar contexto con PRODUCT.md y DESIGN.md. No permitir que cambie de stack ni introduzca funcionalidades. Si no aparece, reiniciar `agy`; versiones actuales documentan `/skills reload`, comprobar si está disponible localmente.

Fuentes consultadas (10/12/2026):
- https://antigravity.google/docs/skills/
- https://github.com/DietrichGebert/ponytail/blob/main/INSTALL.md
- https://impeccable.style/tutorials/getting-started/

No instalar más skills generales, browser MCP o agentes paralelos por defecto. Playwright ya permite pruebas de navegador. Las skills no sustituyen dependencias de Maven/npm ni validación de código.
