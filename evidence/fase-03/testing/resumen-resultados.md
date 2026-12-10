# Resumen de Resultados — Pruebas Finales LockerControl QSA

Consolidado de la ejecución real de pruebas de **Caja Negra** (Playwright), **Caja Blanca / Integración** (JUnit 5 + Mockito + Spring Boot Test), **Complejidad Ciclomática de McCabe**, **JaCoCo** y **PMD**.

---

## 1. Resumen cuantitativo de ejecución

| Suite / Herramienta | Alcance | Ejecutadas | Exitosas | Fallidas / Violaciones | Reporte real |
|---|---|---|---|---|---|
| **Maven / JUnit 5** (`./mvnw verify`) | 8 clases de prueba (unitarias, seguridad, roles, concurrencia, persistencia H2, validaciones, edición/baja lógica) | **38** | **38** | **0** | [reportes/junit/](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/junit) |
| **Playwright E2E — Instancia 1** | `TC-001`..`TC-010` + `CP-CN-03`, `07`, `11`, `12`, gestión de estudiantes/casilleros, finalización con deuda y rol `ENCARGADO` | **9 bloques** (`10 TC` + comp.) | **9** (`100 %`) | **0** | [playwright-cp-cn-01-14.json](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/playwright-cp-cn-01-14.json) |
| **Playwright E2E — Instancia 2** | `CP-CN-15` (persistencia H2 archivo tras reinicio de JAR) | **1** | **1** | **0** | [playwright-cp-cn-15.json](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/playwright-cp-cn-15.json) |
| **JaCoCo `0.8.13`** | Paquete `com.lockercontrol` (31 clases compiladas) | **31 clases** | **84.2 % inst.** (`3,033/3,604`), **69.1 % ramas** (`192/278`), **86.3 % líneas** (`766/888`) | — | [jacoco.csv](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/jacoco/jacoco.csv) |
| **PMD `7.7.0`** | Reglas estáticas sobre código Java principal | Todo `src/main` | **0 violaciones** | **0** | [pmd.xml](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/pmd.xml) |

### Cobertura específica de los módulos de Caja Blanca (`CB-001` y `CB-002`)
- **`PagoService`** (clase completa): **90/90 instrucciones (100 %)**, **8/8 ramas (100 %)**, **21/21 líneas (100 %)**, **`registrarPago` `V(G) = 4`** (`64/64` inst., `6/6` ramas).
- **`DeudaService`** (clase completa): **173/173 instrucciones (100 %)**, **12/12 ramas (100 %)**, **41/41 líneas (100 %)**, **`calcularDeudaAlquiler` `V(G) = 3`**, **`calcularDeudaEstudiante` `V(G) = 4`**.
- **Diagramas editables Draw.io + SVG + PNG**: [diagramas/](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas).

---

## 2. Resumen de defectos detectados y correcciones aplicadas

| Origen / Detección | Defecto observado | Corrección aplicada y verificación |
|---|---|---|
| **Login inicial (H2 persistente previo)** | Usuario inicial previamente sembrado impedía crear otro alias si `./data` ya tenía fila. | Ajustado `UsuarioInicialInitializer` con arranque vía `.env`; verificado en `AuthSecurityIntegrationTest`. |
| **PMD `7.7.0`** (`UselessParentheses`) | Paréntesis redundante en `ValidacionUtil.validarNombre`. | Simplificada expresión booleana; verificado con `./mvnw verify` (`0` violaciones PMD). |
| **Validación correo (`ValidacionYUsuariosIntegrationTest`)** | `REGEX_CORREO` requería `+` en subdominios, rechazando dominios de un solo punto como `@umsa.bo`. | Ajustado cuantificador a `*`; verificado en `ValidacionYUsuariosIntegrationTest` y `TC-003`. |
| **Thymeleaf SpEL en `/deudas` (`PagoDeudaIntegrationTest`)** | Expresión `T(java.math.RoundingMode)` bloqueada por restricciones de Thymeleaf 3.1. | Movido cálculo a `ResumenDeudaAlquiler.porcentajePagado()` en `DeudaService`; verificado en `./mvnw verify`. |
| **Inspección visual móvil `390×844` (`08-deudas-mobile.png`)** | Columnas de tablas en `deudas.html` sufrían recorte lateral en pantalla de `390px`. | Ajustadas columnas responsivas con resumen compacto en fila; re-verificado en `08-deudas-mobile.png`. |
| **Cierre de alquileres con deuda (`D05`)** | Bloqueo por estado `FINALIZADO` impedía cobrar saldos pendientes tras liberar el casillero. | Habilitado registro de abonos sobre alquileres `FINALIZADO` con deuda (`V(G)=4` en `PagoService.registrarPago`), verificado en `PagoDeudaUnitTest` y Playwright. |

---

## 3. Material docente, ReqView y alcance
- **Material obligatorio revisado**: `Plantilla de Documento de Testing_enriquez.docx`, `PRACTICA_COMPLEJIDAD CICLOMATICA.pdf` y `taller complejidad ciclomatica_practica.pdf`, junto con `requerimientos.md`, `referencias-dev/CP.md`, `progress.md` y el código actual de `app/`.
- **ReqView**: No existe proyecto `.reqw` nativo abierto en ReqView Desktop; los cambios recientes (roles `ADMIN`/`ENCARGADO`, edición/baja lógica de estudiantes/casilleros, finalización de alquiler con deuda cobrable y `V(G) = 4` en `PagoService.registrarPago`) quedan documentados como **pendientes de sincronización** en [trazabilidad-y-evidencias.md](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/trazabilidad-y-evidencias.md), sin afirmar que se modificó el `.reqw`.
- **Informe Word**: No generado en esta etapa; todas las evidencias permanecen organizadas y listas para su incorporación posterior.
