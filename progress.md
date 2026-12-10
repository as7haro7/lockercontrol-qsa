# Progreso — Construcción

Estado inicial del kit: análisis/diseño documentados en exportaciones ReqView 10/12/2026; no se ha comprobado código actual ni ejecución. No marcar tareas como hechas hasta inspeccionar el repositorio local. Este kit no contiene aplicación implementada.

| Tarea | Estado | Evidencia |
|---|---|---|
| Inspección y reconciliación inicial | Hecho | Requerimientos, CU, CD, CP, DECISIONES y preflight revisados |
| Scaffold / Maven Wrapper | Hecho | `app/pom.xml` (Spring Boot 3.5.16, Java 21), Bootstrap 5.3.3 local, `./mvnw test` OK (1/1) |
| H2 y autenticación | Hecho | `schema.sql` validado por Hibernate; `AuthSecurityIntegrationTest` + `LockerControlApplicationTests` 5/5 OK |
| Estudiantes y casilleros | Hecho | `EstudiantesCasillerosIntegrationTest` 4/4 (CP-CN-04..07); suite total 9/9 OK |
| Alquileres | Hecho | `AlquilerIntegrationTest` 3/3 (CP-CN-08, CP-CN-09, concurrencia real 2 hilos); total 12/12 OK |
| Pagos y deudas | Hecho | `PagoDeudaUnitTest` (3) + `PagoDeudaIntegrationTest` (4): CP-CN-10..14 y concurrencia sobrepago; total 19/19 OK |
| 15 CP-CN y subcasos ejecutados | Hecho | 38/38 JUnit/integración (`PersistenciaReinicioTest` incluido) + 9/9 y 1/1 Playwright E2E (`TC-001`..`TC-010`, `CP-CN-01`..`15` y ampliaciones) |
| 2 módulos McCabe + pruebas por camino | Hecho | `CB-001` (`PagoService.registrarPago` V(G)=4) y `CB-002` (`DeudaService` V(G)=3 y 4); 4 diagramas Draw.io/SVG/PNG ANSI/ISO y CFG |
| JaCoCo / PMD / integración | Hecho | `./mvnw verify`: 38/38 tests OK, JaCoCo 100% ramas en `PagoService` y `DeudaService` (84.2% inst. global, 31 clases), PMD 0 violaciones |
| ReqView y diagramas conciliados con código | Pendiente de revisión humana | Mapeo actualizado en `evidence/fase-03/trazabilidad-y-evidencias.md`; falta proyecto `.reqw` nativo |

## Próxima acción
Revisión humana del prototipo, conciliación en ReqView Desktop cuando esté disponible el archivo `.reqw` nativo, y revisión de `D07` y conciliación de `CA 12 vs 17`.

## Registro (añadir una entrada breve por incremento)
- **2026-12-10 / Muestra UMSA reducida**
  - Se retiraron exclusivamente tres casos sintéticos redundantes en las bases locales de los puertos 8080 y 8097. Se conservaron 6 estudiantes ficticios, 7 casilleros, 6 alquileres y 6 pagos de prueba. Los correos usan el prefijo `demo.` y el dominio `@umsa.bo`. Se actualizaron las ubicaciones de los casilleros de la muestra.
  - Se verificó la coincidencia exacta de códigos, contratos y pagos antes de retirar los datos de prueba y se guardó una copia de cada base antes de aplicar los cambios. Ambas instancias volvieron a estar disponibles.
  - Chromium verificó los seis correos, los tres estados de casilleros, la deuda agrupada de 130.25 BOB, el saldo general de 290.25 BOB, el rechazo de sobrepago y los permisos de demostración. La carga reducida se repitió en ambas instancias. Capturas actualizadas en `.impeccable/review/demostracion/`.
- **2026-12-10 / Carga de demostración y repetición de pruebas**
  - Se cargaron 9 estudiantes, 10 casilleros, 9 alquileres y 9 pagos sintéticos mediante los formularios MVC en la base habitual y en una instancia local aislada en el puerto 8097. La base habitual pasó de 2 a 11 estudiantes, de 2 a 12 casilleros y de 1 a 10 alquileres.
  - La instancia aislada permite probar ADMIN, ENCARGADO y rechazo de inicio de sesión de una cuenta inactiva. Sus claves sintéticas se guardaron en un archivo local con permisos 0600. Las tablas, saldos de 450.24 BOB y 130.25 BOB por estudiante, y rechazo de sobrepago de 75.01 BOB se verificaron en Chromium. Se repitió la carga sin duplicar los registros.
  - `cd app && ./mvnw test` ejecutó 38 pruebas sin fallos. La suite Playwright ejecutó 9 escenarios y 1 tras reiniciar H2 sobre una tercera base aislada. Los prefijos, los casos y el comando de carga se documentaron en `app/README.md`. Capturas en `.impeccable/review/demostracion/`.
- **2026-12-10 / Edición, gestión de estados, finalización y roles**
  - Ampliación de estudiantes y casilleros vinculada provisionalmente con RF01/CU-01/CD-W02/CD-S01 y RF04/CU-02/CD-W03/CD-S02. Se reutilizó el formulario de registro para edición. Los estudiantes inactivos conservan historial y quedan fuera de nuevas asignaciones. Los casilleros alternan manualmente entre disponible e inactivo. La ocupación se gobierna por la asignación y el cierre.
  - D05 amplía RF05/CU-03/CD-W04/CD-S03 y el cobro de RF02/CU-04/CD-S04. El cierre libera el casillero en la misma transacción y mantiene el saldo en el contrato original. Una segunda finalización conserva cualquier reasignación posterior. El panel y Deudas incluyen los saldos de alquileres finalizados.
  - D09 amplía RF06/RNF02/CU-06/CD-SEC01. ADMIN administra cuentas y opera el sistema. ENCARGADO opera sin acceso a las rutas de Usuarios. Se documentó el arranque de un administrador para bases existentes en `app/README.md`.
  - `cd app && ./mvnw verify` ejecutó 38 pruebas sin fallos y PMD completó su comprobación. Playwright ejecutó 9 escenarios sobre H2 aislado y 1 tras reiniciar. Se comprobó la migración de estudiantes de una base anterior, edición y estados, cierre con deuda, reasignación y cobro al contrato original, y autorización por rol. Capturas en `.impeccable/review/ampliacion/`.
  - JaCoCo midió 6 de 6 ramas en `PagoService.registrarPago`. Su (V(G)) actual es 4. Grafo editable y contraste en `evidence/fase-03/mccabe/analisis-mccabe.md`. CP-CN originales conservan sus IDs. La conciliación nativa con ReqView y UML sigue pendiente.
- **2026-12-10 / Paleta azul petróleo y revisión de funcionalidades**
  - Se aplicó azul petróleo con plomo, blanco y acentos ocre en las gráficas. Se verificaron siete rutas en cinco anchos y los filtros de deuda. Capturas en `.impeccable/review/petroleo/`.
  - `cd app && ./mvnw verify` completó 32 pruebas. La suite Playwright aislada completó las 8 pruebas, incluido el reinicio de H2 de CP-CN-15.
  - Revisión del alcance. Estudiantes registra, lista y busca, con edición y desactivación pendientes. Casilleros registra y lista, con ocupación automática al asignar, y carece de edición, cambio manual y desactivación. Alquileres asigna y consulta, con finalización pendiente de D05. Pagos registra abonos y muestra historial. Deudas calcula, consulta y filtra. Usuarios crea y lista cuentas, permite activarlas o desactivarlas y cambiar contraseñas. Se asigna rol al crear una cuenta, pero `SecurityConfig` exige autenticación sin distinguir permisos por rol. El panel presenta indicadores agregados y gráficas con datos reales.
  - Próxima tarea académica. Confirmar el alcance de las brechas recomendadas y resolver D05 antes de incorporar la finalización de alquileres.
- **2026-12-10 / Paleta monocromática y acciones junto a los listados**
  - Grafito, plomo y blanco en navegación, formularios, tarjetas y gráficas. Las acciones de registro de estudiantes, casilleros, alquileres, usuarios y pagos pasan del encabezado a la barra de herramientas de su listado.
  - `cd app && ./mvnw verify` completó 32 pruebas. La suite aislada de Playwright completó 8 pruebas, incluido el reinicio de H2 y la ubicación de los botones de registro.
  - Chromium verificó siete rutas en cinco anchos y comprobó los cinco botones fuera del encabezado. Capturas en `.impeccable/review/plomo/`.
  - Próxima tarea académica. Revisión humana y conciliación en ReqView cuando esté disponible el proyecto nativo.
- **2026-12-10 / Encabezado, navegación y gráficas del panel**
  - Vista inicial de RF02, RF03, RF05 y RNF01. Se integraron el encabezado persistente, el menú lateral plegable en escritorio, la navegación móvil y la paleta menta. El panel compara importes en BOB y representa los estados de ocupación con los agregados existentes del controlador CD-W01.
  - `cd app && ./mvnw verify` completó 32 pruebas. La suite aislada `E2E_PORT=8096 bash run-e2e.sh` completó 8 pruebas, con casos para el menú, las gráficas vacías y los porcentajes con datos, incluido el reinicio H2 de CP-CN-15.
  - Chromium verificó siete rutas a 320, 390, 768, 992 y 1280 px. Capturas en `.impeccable/review/dashboard/` y detector de distribución sin hallazgos en `app/target/dashboard-detector.json`.
  - Próxima tarea académica. Revisión humana y conciliación en ReqView cuando esté disponible el proyecto nativo.
- **2026-12-10 / Alineación y reducción de texto**
  - Se unificaron encabezados y filtros, se eliminó la cabecera de escritorio que duplicaba la navegación y se compactaron el panel, Deudas y Pagos. Se mantuvieron las consultas, filtros, acciones, montos y estados escritos.
  - `cd app && ./mvnw verify` completó 32 pruebas. La suite `E2E_PORT=8096 bash run-e2e.sh` desde la copia aislada completó 8 pruebas, incluido el reinicio de H2. La prueba móvil comprueba que los filtros compartan altura y que la primera cuenta esté visible.
  - Chromium verificó siete rutas a 320, 390, 768, 992 y 1280 px. A 390 px la primera cuenta empieza a 599 px del borde superior. Capturas en `.impeccable/review/alineacion/` y detector de distribución sin hallazgos en `app/target/alineacion-detector.json`.
  - Próxima tarea académica. Revisión humana y conciliación de ReqView cuando esté disponible el proyecto nativo.
- **2026-12-10 / Paleta lila y agrupación del acceso**
  - Se adoptó una paleta lila, lavanda e índigo en los estilos comunes. El acceso (RF06, RNF02, CU-06 y CD-W01) agrupa los campos en dos filas con foco visible y conserva el formulario de autenticación existente.
  - `cd app && ./mvnw verify` completó 32 pruebas. `E2E_PORT=8096 bash run-e2e.sh` desde la copia aislada en `app/target/neobrutalismo/app/tests-e2e` completó las 8 pruebas de Playwright, con reinicio de H2 para CP-CN-15.
  - Chromium verificó el acceso a 320, 390 y 1280 px, el foco con Tab y el panel y Deudas con datos sintéticos. Capturas en `.impeccable/review/lila/` y guía en `DESIGN.md`.
  - Próxima tarea académica. Revisión humana y conciliación de ReqView cuando esté disponible el proyecto nativo.
- **2026-12-10 / Rediseño neobrutalista de LockerControl**
  - Alcance visual de RF01–RF06, RNF01–RNF02 y CU-01..06. Se aplicaron estilos comunes al acceso, la navegación, el panel, los listados, los diálogos y los formularios. Se conservaron los controladores CD-W01..04 y la configuración CD-SEC01.
  - `cd app && ./mvnw verify` completó 32 pruebas sin fallos y generó los informes de JaCoCo y PMD. `E2E_PORT=8096 bash run-e2e.sh`, ejecutado desde la copia de pruebas en `app/target/neobrutalismo/app/tests-e2e`, completó 7 pruebas de CP-CN-01..14 y 1 de CP-CN-15 con H2 aislada.
  - Chromium verificó 7 rutas a 320, 390, 768, 992 y 1280 px, el menú móvil y el cierre de un diálogo con Escape. En escritorio a 420 px de alto, la cabecera y el menú siguen visibles al desplazar la página y el menú permite alcanzar «Cerrar sesión». A 390 px los enlaces «Cobrar» y «Ver pagos» mantienen 44 px de alto y la tabla cabe en su contenedor.
  - Evidencia visual en `.impeccable/review/` y resultados de la ejecución en `app/target/neobrutalismo/`. Las capturas académicas previas conservan su estado histórico.
  - Próxima tarea académica. Revisión humana y conciliación en ReqView cuando esté disponible el proyecto nativo.
- **2026-12-10 / Re-verificación Pruebas Finales alineada a material docente y código actual (`38/38` JUnit, `9+1` Playwright, `PagoService` `V(G)=4`)**:
  - Cambios: Revisados e inspeccionados visualmente los 3 documentos obligatorios (`PRACTICA_COMPLEJIDAD CICLOMATICA.pdf`, `taller complejidad ciclomatica_practica.pdf`, `Plantilla de Documento de Testing_enriquez.docx`). Regenerados `flujo-registro-pago.{drawio,svg,png}` y `grafo-registro-pago.{drawio,svg,png}` (`10` nodos, `12` aristas, `V(G) = 4`) para reflejar el código actual de `PagoService.registrarPago` (admisión de abonos sobre alquileres `FINALIZADO` con deuda pendiente, `D05`); alineadas tablas `Campo | Valor` en `caja-blanca-calculo-deuda.md` y actualizados `caja-blanca-registro-pago.md`, `caja-negra.md`, `resumen-resultados.md`, `analisis-mccabe.md` y `trazabilidad-y-evidencias.md`.
  - Comandos y resultados reales: `cd app && ./mvnw verify` -> `Tests run: 38, Failures: 0, Errors: 0, Skipped: 0`, JaCoCo `3,033/3,604` inst. (`84.2 %`), `192/278` ramas (`69.1 %`), `PagoService` `90/90` (`100 %`), `DeudaService` `173/173` (`100 %`), PMD `0` violaciones; `cd app/tests-e2e && npm run test:e2e` -> `9 passed` (`29.2s`) + `1 passed` (`2.0s`).
  - Evidencias: `evidence/fase-03/testing/{caja-negra.md,caja-blanca-registro-pago.md,caja-blanca-calculo-deuda.md,resumen-resultados.md}`, `evidence/fase-03/testing/screenshots/TC-001..TC-010/`, `evidence/fase-03/testing/diagramas/*`, `evidence/fase-03/testing/reportes/*`.
  - Bloqueos/decisiones: Sincronización de cambios en archivo nativo `.reqw` de ReqView Desktop pendiente de revisión humana.
  - Próxima tarea: Incorporación al informe final Word cuando sea solicitada.
- **2026-12-10 / Refinamiento UI (menú lateral, modales, tablas funcionales y KPIs RNF01/RNF02)**:
  - Cambios: Implementado menú lateral fijo en escritorio / offcanvas móvil ([layout.html](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/main/resources/templates/fragments/layout.html)), modales con reapertura automática ante errores ([app.js](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/main/resources/static/js/app.js)), tablas a ancho completo con búsqueda y filtro de estado/saldo, y panel de control con KPIs reales en BOB y verificación de controles RNF01/RNF02 ([AuthController.java](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/main/java/com/lockercontrol/controller/AuthController.java), `index.html`).
  - Comandos y resultados reales: `cd app && ./mvnw verify` -> `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`, PMD `0` violaciones; `cd app/tests-e2e && npm run test:e2e` -> `7 passed` + `1 passed` (`CP-CN-15` tras reinicio H2).
  - Evidencias: `evidence/fase-03/screenshots/01..09.png`.
- **2026-12-10 / Incrementos 6 y 7 / CP-CB-01..02, McCabe, Trazabilidad y Cierre técnico**:
  - Cambios: Generado análisis McCabe (`evidence/fase-03/mccabe/analisis-mccabe.md`), grafos DOT, SVG y Draw.io editables (`cp-cb-01-pago-service-cfg.*`, `cp-cb-02-deuda-service-cfg.*`), matriz y evidencias (`evidence/fase-03/trazabilidad-y-evidencias.md`) y `app/README.md`.
  - Comandos y resultados reales: `cd app && ./mvnw verify` -> `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`; JaCoCo `PagoService` (113/113 inst., 14/14 ramas) y `DeudaService` (173/173 inst., 12/12 ramas); global 84.4% inst. / 68.2% ramas; PMD `0` violaciones. `cd app/tests-e2e && npm run test:e2e` -> `7 passed` + `1 passed` (reinicio H2).
  - Evidencias: `evidence/fase-03/mccabe/*`, `evidence/fase-03/screenshots/01..08.png`, `evidence/fase-03/trazabilidad-y-evidencias.md`.
  - Bloqueos/decisiones: ReqView nativo (`.reqw`) y aprobación de `D05`/`D07`/`CA 12 vs 17` pendientes de revisión humana.
  - Próxima tarea: Revisión humana y sincronización ReqView.
- **2026-12-10 / Incremento 5 / CP-CN-01..15, E2E Playwright, JaCoCo, PMD**:
  - Cambios: Agregado `PersistenciaReinicioTest` (H2 archivo temporal con reinicio de Spring Boot), suite E2E en `app/tests-e2e/` (`lockercontrol.spec.mjs`, `persistencia.spec.mjs`, `run-e2e.sh`) y plugins `jacoco-maven-plugin` (`0.8.13`) y `maven-pmd-plugin` (`3.26.0`) en `app/pom.xml`.
  - Comandos y resultados reales: `cd app && ./mvnw verify` -> `Tests run: 20, Failures: 0, Errors: 0, Skipped: 0`, PMD `0` violaciones; `cd app/tests-e2e && npm run test:e2e` -> `7 passed` (`CP-CN-01..14`, móvil y logout) + `1 passed` (`CP-CN-15` tras reinicio real del JAR sobre mismo H2).
  - Evidencias: `evidence/fase-03/screenshots/01..08.png`, `app/target/site/jacoco/jacoco.csv`, `app/target/pmd.xml`.
  - Bloqueos/decisiones: Ninguno.
  - Próxima tarea: Incremento 6 (análisis McCabe + grafos editables + contraste JaCoCo).
- **2026-12-10 / Incremento 4 / RF02, RF03, RNF01, RD-02..04, RD-06, CU-04, CU-05, CP-CN-10..14**:
  - Cambios: Implementados `DeudaService` (Módulo McCabe 2), `PagoService` (Módulo McCabe 1 con bloqueo pesimista `PESSIMISTIC_WRITE`), `PagoForm`, endpoints `/alquileres/{id}/pagos` y `/deudas` en `AlquilerPagoController`, vistas `alquiler-pagos.html` y `deudas.html`.
  - Comandos y resultados reales: `cd app && ./mvnw test` -> `Tests run: 19, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
  - Evidencias: `PagoDeudaUnitTest` (caminos de decisión y detección de inconsistencia negativa sin clamp) y `PagoDeudaIntegrationTest` (CP-CN-10..14, fracción de centavo y concurrencia de sobrepago con 2 hilos reales).
  - Bloqueos/decisiones: Ninguno.
  - Próxima tarea: Incremento 5 (persistencia H2 tras reinicio + Playwright E2E + revisión visual).
- **2026-12-10 / Incremento 3 / RF05, RD-01, RD-02, CU-03, CP-CN-08..09**:
  - Cambios: Implementados `MonedaUtil` (`setScale(2, UNNECESSARY)` según D02), `AlquilerService` (bloqueo pesimista sobre casillero), `AlquilerForm`, `AlquilerPagoController` (`/alquileres`), `alquileres.html` y `messages.properties`.
  - Comandos y resultados reales: `cd app && ./mvnw test` -> `Tests run: 12, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
  - Evidencias: `AlquilerIntegrationTest` (CP-CN-08, CP-CN-09 con casillero ocupado, importe 0.00, fracción de centavo y fechas inválidas, más prueba concurrente con 2 hilos/transacciones reales).
  - Bloqueos/decisiones: Se aplicó D02 (`UNNECESSARY`) y D05 (sin liberación automática).
  - Próxima tarea: Incremento 4 (pagos, deudas y precisión BigDecimal).
- **2026-12-10 / Incremento 2 / RF01, RF04, CU-01, CU-02, CP-CN-04..07**:
  - Cambios: Implementados `ReglaNegocioException`, `EstudianteService`, `CasilleroService`, `EstudianteForm`, `CasilleroForm`, `EstudianteController`, `CasilleroController`, `estudiantes.html`, `casilleros.html`.
  - Comandos y resultados reales: `cd app && ./mvnw test` -> `Tests run: 9, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
  - Evidencias: `EstudiantesCasillerosIntegrationTest` (CP-CN-04..07: altas válidas, rechazo duplicados y vacíos sin alterar conteo).
  - Bloqueos/decisiones: Ninguno.
  - Próxima tarea: Incremento 3 (alquileres y concurrencia).
- **2026-12-10 / Incremento 1 / RF06, RNF02, CU-06, CP-CN-01..03**:
  - Cambios: Creado `schema.sql` (5 tablas con `DECIMAL(12,2)`, `UNIQUE`, `FK` y `CHECK`), entidades JPA (`Usuario`, `Estudiante`, `Casillero`, `Alquiler`, `Pago`), repositorios Spring Data JPA, `SecurityConfig` (sesiones HTTP, BCrypt, CSRF activo), `UsuarioInicialInitializer` (por env var), `AuthController`, `layout.html`, `login.html`, `index.html`, `app.css`.
  - Comandos y resultados reales: `cd app && ./mvnw test` -> `Tests run: 5, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS`.
  - Evidencias: `AuthSecurityIntegrationTest` (CP-CN-01 login válido + hash BCrypt, CP-CN-02 rechazo sin sesión y clave inválida, CP-CN-03 rechazo POST sin CSRF 403, logout e inexistencia de `/h2-console`).
  - Bloqueos/decisiones: Ninguno.
  - Próxima tarea: Incremento 2 (estudiantes y casilleros).
- **2026-12-10 / Incremento 0 / Scaffold inicial**:
  - Cambios: Inspección del kit (`preflight-dev.sh`, Java 21.0.13.1, sin `.git` ni `app/` previo). Generado scaffold oficial en `app/` con Maven Wrapper y fijado `spring-boot-starter-parent` `3.5.16` (latest 3.5.x). Descargado Bootstrap 5.3.3 local en `app/src/main/resources/static/vendor/bootstrap/`. Configurado H2 persistente en `application.properties` (`h2.console.enabled=false`) y perfil `test` aislado en `application-test.properties`.
  - Comandos y resultados reales: `bash scripts/preflight-dev.sh` (exit 0); `cd app && ./mvnw test` -> `Tests run: 1, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` (Spring Boot 3.5.16).
  - Evidencias: `app/pom.xml`, `app/mvnw`, `app/src/main/resources/static/vendor/bootstrap/*`.
  - Bloqueos/decisiones: `start.spring.io` solo ofrece 4.x en catálogo actual; se generó base y se fijó `3.5.16` desde Maven Central conforme a `AGENTS.md`.
  - Próxima tarea: Incremento 1 (H2 schema, entidades, seguridad, login, layout).

## Pendientes no bloqueantes para comenzar
CA 12 vs 17, validación final de diagramas en Desktop, mínimo docente CP-CN, vigencia licencia TEAM-1. D07 sigue pendiente de aprobación. D05 y D09 se confirmaron para la ampliación.
