# Trazabilidad y Evidencias de Ejecución — LockerControl QSA (Fase III)

## 1. Matriz de Trazabilidad `RF → CU → CA/CD → Código → CP/TC → Evidencia`

*(Basada en `requerimientos.md`, `referencias-dev/CU.md`, `referencias-dev/CA.md`, `referencias-dev/CD.md`, `referencias-dev/CP.md` y el código real en `app/`. Los enlaces nativos de ReqView no están disponibles en este kit y quedan pendientes de conciliación en Desktop.)*

| RF | CU | CA / CD | Archivo y método real | CP / TC / CB | Evidencia verificada |
|---|---|---|---|---|---|
| `RF01` (`REQ-23`) | `CU-01` (`CU-1`) | `CA-B02`, `CA-C02`, `CA-E02` / `CD-E02`, `CD-R02`, `CD-S01`, `CD-W02` | `EstudianteService.registrarEstudiante`, `EstudianteService.actualizarEstudiante`, `EstudianteService.cambiarEstado`, `EstudianteController`, `ValidacionUtil` | `TC-003` (`CP-CN-04`), `TC-004` (`CP-CN-05`), comp. edición/baja lógica | `EstudiantesCasillerosIntegrationTest`, `ValidacionYUsuariosIntegrationTest`, `lockercontrol.spec.mjs`, `screenshots/TC-003/`, `screenshots/TC-004/`, `10-editar-estudiante-mobile.png` |
| `RF02` (`REQ-24`) | `CU-04` (`CU-4`) | `CA-B03`, `CA-C03`, `CA-E05` / `CD-E05`, `CD-R05`, `CD-S04`, `CD-W04` | `PagoService.registrarPago`, `AlquilerPagoController.registrarPago`, `MonedaUtil`, `ValidacionUtil` | `TC-008` (`CP-CN-10`), `CP-CN-11`, `CP-CN-12`, `TC-009` (`CP-CN-13`), `CB-001` (`CP-CB-01`) | `PagoDeudaUnitTest`, `PagoDeudaIntegrationTest` (concurrencia), `lockercontrol.spec.mjs`, `screenshots/TC-008/`, `screenshots/TC-009/`, `caja-blanca-registro-pago.md` |
| `RF03` (`REQ-25`) | `CU-05` (`CU-5`) | `CA-B03`, `CA-C04`, `CA-E04`, `CA-E05` / `CD-S05`, `CD-W04` | `DeudaService.calcularDeudaAlquiler`, `DeudaService.calcularDeudaEstudiante`, `DeudaService.ResumenDeudaAlquiler.porcentajePagado`, `AlquilerPagoController.consultarDeudas` | `TC-010` (`CP-CN-14`), `CB-002` (`CP-CB-02`) | `PagoDeudaUnitTest`, `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs`, `screenshots/TC-010/`, `08-deudas-mobile.png`, `caja-blanca-calculo-deuda.md` |
| `RF04` (`REQ-26`) | `CU-02` (`CU-2`) | `CA-B02`, `CA-C02`, `CA-E03` / `CD-E03`, `CD-R03`, `CD-S02`, `CD-W03` | `CasilleroService.registrarCasillero`, `CasilleroService.actualizarCasillero`, `CasilleroService.cambiarEstado`, `CasilleroController`, `ValidacionUtil` | `TC-005` (`CP-CN-06`), `CP-CN-07`, comp. edición/baja lógica | `EstudiantesCasillerosIntegrationTest`, `ValidacionYUsuariosIntegrationTest`, `lockercontrol.spec.mjs`, `screenshots/TC-005/` |
| `RF05` (`REQ-27`) | `CU-03` (`CU-3`) | `CA-B02`, `CA-C02`, `CA-E04` / `CD-E04`, `CD-R04`, `CD-S03`, `CD-W04` | `AlquilerService.asignarCasillero`, `AlquilerService.finalizarAlquiler`, `AlquilerPagoController.asignarCasillero`, `ValidacionUtil` | `TC-006` (`CP-CN-08`), `TC-007` (`CP-CN-09`), comp. `D05` finalización | `AlquilerIntegrationTest` (concurrencia y finalización), `lockercontrol.spec.mjs`, `screenshots/TC-006/`, `screenshots/TC-007/`, `11-alquiler-finalizado-con-deuda.png` |
| `RF06` (`REQ-28`) | `CU-06` (`CU-6`) | `CA-B01`, `CA-C01`, `CA-E01` / `CD-E01`, `CD-R01`, `CD-W01`, `CD-SEC01` | `SecurityConfig.securityFilterChain`, `AuthController.login`, `AuthController.index`, `UsuarioController`, `UsuarioService`, `UsuarioInicialInitializer.run` | `TC-001` (`CP-CN-01`), `TC-002` (`CP-CN-02`), comp. roles `ADMIN`/`ENCARGADO` | `AuthSecurityIntegrationTest`, `ValidacionYUsuariosIntegrationTest`, `lockercontrol.spec.mjs`, `screenshots/TC-001/`, `screenshots/TC-002/` |
| `RNF01` (`REQ-29`) | `CU-03`, `CU-04`, `CU-05` | `CD-E04`, `CD-E05`, `CD-R04`, `CD-S03`, `CD-S04`, `CD-S05` | `MonedaUtil`, `AlquilerService`, `PagoService`, `DeudaService`, `schema.sql` (`DECIMAL(12,2)`, `CHECK`) | `TC-006`..`TC-010` (`CP-CN-08`..`15`), `CB-001`, `CB-002` | `AlquilerIntegrationTest`, `PagoDeudaIntegrationTest`, `PersistenciaReinicioTest`, `persistencia.spec.mjs` |
| `RNF02` (`REQ-30`) | `CU-06` | `CD-E01`, `CD-SEC01` | `SecurityConfig` (BCrypt, sesiones HTTP, CSRF, autorización por rol), `UsuarioService`, `application.properties` (`h2.console.enabled=false`) | `TC-001`, `TC-002`, `CP-CN-03`, comp. `403` en `/usuarios` | `AuthSecurityIntegrationTest`, `ValidacionYUsuariosIntegrationTest`, `lockercontrol.spec.mjs` |

---

## 2. Registro de ejecución (`TC-001`–`TC-010`, `CP-CN-01`–`15`, `CB-001`/`CB-002`)

Fecha de última ejecución verificada: `2026-12-10` (`./mvnw verify` = `38/38`, Playwright = `9/9` + `1/1`, PMD = `0`).

| ID Informe | ID Kit (`CP.md`) | Resultado | Suite / Evidencia principal |
|---|---|---|---|
| `TC-001` | `CP-CN-01` | **Pass** | `AuthSecurityIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-001/` |
| `TC-002` | `CP-CN-02` | **Pass** | `AuthSecurityIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-002/` |
| *(Comp.)* | `CP-CN-03` | **Pass** | `AuthSecurityIntegrationTest`, `lockercontrol.spec.mjs` (POST sin CSRF `403`) |
| `TC-003` | `CP-CN-04` | **Pass** | `EstudiantesCasillerosIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-003/` |
| `TC-004` | `CP-CN-05` | **Pass** | `EstudiantesCasillerosIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-004/` |
| `TC-005` | `CP-CN-06` | **Pass** | `EstudiantesCasillerosIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-005/` |
| *(Comp.)* | `CP-CN-07` | **Pass** | `EstudiantesCasillerosIntegrationTest`, `lockercontrol.spec.mjs` (`CAS-A01` duplicado) |
| `TC-006` | `CP-CN-08` | **Pass** | `AlquilerIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-006/` |
| `TC-007` | `CP-CN-09` | **Pass** | `AlquilerIntegrationTest`, `lockercontrol.spec.mjs` (Caso A ocupado + Caso B `0.00`), `testing/screenshots/TC-007/` |
| `TC-008` | `CP-CN-10` | **Pass** | `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-008/` |
| *(Comp.)* | `CP-CN-11` | **Pass** | `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs` (pago total `60.00`) |
| *(Comp.)* | `CP-CN-12` | **Pass** | `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs` (`0.00` y `-0.01`) |
| `TC-009` | `CP-CN-13` | **Pass** | `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-009/` |
| `TC-010` | `CP-CN-14` | **Pass** | `PagoDeudaIntegrationTest`, `lockercontrol.spec.mjs`, `testing/screenshots/TC-010/` |
| *(Comp.)* | `CP-CN-15` | **Pass** | `PersistenciaReinicioTest`, `persistencia.spec.mjs` (reinicio real sobre H2) |
| *(Comp.)* | Ampliación gestión y `D05` | **Pass** | `EstudiantesCasillerosIntegrationTest`, `AlquilerIntegrationTest`, `ValidacionYUsuariosIntegrationTest`, `lockercontrol.spec.mjs` (`10-editar-estudiante-mobile.png`, `11-alquiler-finalizado-con-deuda.png`) |
| `CB-001` | `CP-CB-01` | **Pass** | `PagoDeudaUnitTest` (`V(G) = 4`, JaCoCo `100 %`), `caja-blanca-registro-pago.md`, `testing/diagramas/` |
| `CB-002` | `CP-CB-02` | **Pass** | `PagoDeudaUnitTest` (`V(G) = 3` y `4`, JaCoCo `100 %`), `caja-blanca-calculo-deuda.md`, `testing/diagramas/` |

---

## 3. Cambios pendientes de sincronización en ReqView y conciliaciones

1. **ReqView nativo (`.reqw` no presente)**: La actualización de trazabilidad bidireccional (`RN → RU → CU → RF → CA → CD → CP`) y el registro de las extensiones incorporadas durante construcción (`ValidacionUtil`, `UsuarioController` / `UsuarioService` con diferenciación `ADMIN`/`ENCARGADO`, edición/desactivación de estudiantes y casilleros, finalización de alquiler `D05` conservando cobro de saldo pendiente, mapeo `TC-001`..`TC-010` ↔ `CP-CN-*`, y actualización de `PagoService.registrarPago` a `V(G)=4`) quedan **pendientes** hasta disponer del archivo `.reqw` nativo en ReqView Desktop y auditar con `reqview-local`. **No se afirma sincronización realizada sobre `.reqw`.**
2. **CA 12 vs 17 clases BCE**: La aplicación sigue `CD.md` sin añadir clases BCE sobrantes; conciliación visual de diagramas UML en `CA.docx` / `clases-analisis-bce.drawio` permanece **pendiente**.
3. **Políticas provisionales `DECISIONES.md`**: `D02` (`RoundingMode.UNNECESSARY`), `D05` (finalización manual liberando el casillero a `DISPONIBLE` mientras el saldo pendiente sigue cobrable en `PagoService`) y `D07` (pagos inmutables). Sobre `D08`, el docente confirmó los entregables finales: `10` fichas de caja negra (`TC-001..010`), `2` análisis completos de caja blanca (`CB-001..002`), McCabe por ambos métodos y evidencias reales de ejecución.
4. **Revisión humana**: Requerida antes de emitir el informe final Word.
