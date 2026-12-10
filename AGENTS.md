# LockerControl QSA — instrucciones del agente

## Misión
Construir el prototipo web académico de control de pagos de alquiler de casilleros, rápido y verificable. Java 21, Spring Boot 3.5.x estable compatible, MVC, Thymeleaf, Bootstrap 5 local, H2 persistente, JPA, Spring Security (sesiones, BCrypt, CSRF), Jakarta Validation, Maven Wrapper. Sin Lombok ni SPA, REST separada, microservicios, Docker, Redis o JWT. Python solo para herramientas previas.

## Orden de lectura
1. `progress.md` y `DECISIONES.md` (estado y supuestos).
2. `requerimientos.md` (RF/RNF/RD) y `referencias-dev/CU.md`.
3. `referencias-dev/CD.md` y `referencias-dev/CP.md` según el incremento. CA y diagramas solo cuando sea necesario.
4. `PLAN-DESARROLLO.md`, `DESIGN.md` y las skills locales pertinentes.

Si existe ReqView nativo más reciente, leerlo con los MCP existentes y comparar antes de implementar. No sobrescribir sus datos con exportaciones. La consigna original prevalece; discrepancias de comportamiento se registran en DECISIONES.md y progress.md. Para discrepancias puramente gráficas, conservar la especificación y dejar pendiente la conciliación. Las decisiones de seguridad e integridad no se relajan por rapidez. No asumir que la línea base fue aprobada formalmente.

## Forma de trabajo
- Leer `git status --short`, estructura y estado real. No reinicializar Git, borrar código existente, usar reset/clean destructivos ni hacer push. Conservar cambios ajenos. Trabajar en `app/` (o la ubicación existente si ya hay código y está justificada).
- Implementar incrementos verticales pequeños, sin pedir permiso entre tareas ordinarias. Primero una aplicación real, después evidencias; no gastar sesiones regenerando documentación. Usar `ponytail` si está instalada para evitar sobreingeniería, sin omitir pruebas ni controles.
- Para cada incremento: identificar RF/CU/CD/CP, escribir prueba relevante, implementar, ejecutar, corregir, registrar resultado real y continuar. Una clase explícita por responsabilidad justificada; no crear interfaces propias si JPA o el framework ya las ofrecen.
- Si no existe app, generar scaffold con Spring Initializr oficial (Java 21, Maven, Spring Boot 3.5.x, web, thymeleaf, data-jpa, security, validation, h2, test). Verificar disponibilidad, fijar versiones compatibles, incluir wrapper. No actualizar a otra línea mayor sin justificar y consultar.
- Usar datos sintéticos. Credenciales iniciales por variable de entorno o procedimiento documentado, nunca contraseña real en código/Git. Recursos CSS/JS locales para ejecución offline tras instalar dependencias. No exponer H2 console. No desactivar CSRF.
- No inventar pruebas ejecutadas, cobertura, capturas, resultados ni McCabe. Los CP existentes son diseño, no resultados. No declarar aprobado si hay fallos o si falta una prueba.
- H2: perfil normal en archivo, pruebas en BD aislada; dinero BigDecimal/DECIMAL(12,2), transacciones y bloqueos para asignación y pago; leer DECISIONES.md antes de modificar políticas.
- Actualizar `progress.md` al terminar cada incremento con comandos, resultado, evidencia y siguiente tarea. Si hay Git y se autoriza commit local, solo cambios propios, nunca secretos ni BD; si no, dejar diff revisable.

## ReqView y UML
No bloquear el desarrollo por una discrepancia gráfica que no cambie comportamiento. No afirmar trazabilidad final mientras no se concilien CA (12 vs 17), CD, diagramas y código. Antes de editar ReqView: cerrar Desktop, comprobar procesos/locks, validar, respaldar, usar MCP global, auditar con reqview-local y validar otra vez. Si no está disponible, producir mapeo provisional en Markdown y marcar pendiente, nunca fabricar enlaces ni editar JSON a ciegas. Mantener RN → RU → CU → RF → CA → CD → CP. No recrear el proyecto.

## Definición de terminado
Compila con Maven Wrapper; se ejecuta con H2 persistente; RF01–RF06 y RNF01–RNF02 verificados; 15 CP-CN originales ejecutados con sus subcasos y brechas adicionales necesarias; JUnit e integración real para transacciones, JaCoCo; McCabe sobre dos métodos reales y grafos editables; evidencias reproducibles, mapeo de IDs y defectos pendientes explícitos. No avanzar al informe final como si estuviera aprobado sin revisión humana.
