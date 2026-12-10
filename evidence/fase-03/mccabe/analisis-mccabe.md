# Análisis de Caja Blanca y Complejidad Ciclomática de McCabe — Fase III (Actualizado)

Fuente analizada: código Java real compilado y ejecutado con `./mvnw verify` (`38/38` pruebas, JaCoCo `0.8.13`, JUnit 5, Mockito, PMD `7.7.0`). No se ajustó el código para forzar un valor de complejidad.

Informes detallados según taller docente (18 secciones):
- [caja-blanca-registro-pago.md](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/caja-blanca-registro-pago.md) (`CB-001` / `CP-CB-01`)
- [caja-blanca-calculo-deuda.md](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/caja-blanca-calculo-deuda.md) (`CB-002` / `CP-CB-02`)

---

## 1. Módulo McCabe 1 (`CB-001` / `CP-CB-01`): `PagoService.registrarPago`

- **Archivo**: `app/src/main/java/com/lockercontrol/service/PagoService.java` (líneas 32–56).
- **Diagramas Draw.io + SVG + PNG**:
  - Flujo ANSI/ISO: `evidence/fase-03/testing/diagramas/flujo-registro-pago.{drawio,svg,png}`
  - Grafo CFG: `evidence/fase-03/testing/diagramas/grafo-registro-pago.{drawio,svg,png}`

### Cálculo de complejidad ciclomática
- **Nodos (`N`)**: `10` (`1..10`).
- **Aristas (`E`)**: `12`.
- **Decisiones (`D`)**: `3` (`alquilerId == null` L34, `deudaActual == 0` L44, `montoNormalizado > deudaActual` L47).
- **Fórmulas**:
  - `V(G) = E - N + 2 = 12 - 10 + 2 = 4`
  - `V(G) = D + 1 = 3 + 1 = 4`
- **Contraste con JaCoCo (`jacoco.xml`)**:
  - `PagoService.registrarPago`: **`COMPLEXITY = 4/4`**, **`BRANCH = 6/6`**, **`INSTRUCTION = 64/64` (100 %)**, **`LINE = 13/13` (100 %)**.
  - **Explicación bytecode vs código fuente**: `.orElseThrow(() -> ...)` en L41 genera `lambda$registrarPago$0` (`COMPLEXITY = 1/1`) y delega la bifurcación en `Optional`; las validaciones reutilizables de monto y observación se delegan en `MonedaUtil.validarImportePositivo` (`COMPLEXITY = 4/4`, `BRANCH = 6/6`) y `ValidacionUtil.validarObservacionOpcional` (`COMPLEXITY = 4/5`, `BRANCH = 7/8`).
- **4 caminos independientes factibles (`0` inviables)** cubiertos en `PagoDeudaUnitTest` y `PagoDeudaIntegrationTest`.

---

## 2. Módulo McCabe 2 (`CB-002` / `CP-CB-02`): `DeudaService`

- **Archivo**: `app/src/main/java/com/lockercontrol/service/DeudaService.java` (líneas 33–65).
- **Diagramas Draw.io + SVG + PNG**:
  - Flujo ANSI/ISO: `evidence/fase-03/testing/diagramas/flujo-calculo-deuda.{drawio,svg,png}`
  - Grafo CFG: `evidence/fase-03/testing/diagramas/grafo-calculo-deuda.{drawio,svg,png}`

### 2.1 Submódulo A — `calcularDeudaAlquiler(Long alquilerId)` (L33–L49)
- **`N = 8` (`A1..A8`), `E = 9`, `D = 2`** (L34 `alquilerId == null`, L44 `deuda < 0`).
- **`V(G) = 9 - 8 + 2 = 3`** y **`V(G) = 2 + 1 = 3`**.
- **JaCoCo (`jacoco.xml`)**: **`COMPLEXITY = 3/3`**, **`BRANCH = 4/4`**, **`INSTRUCTION = 41/41` (100 %)**, más `lambda$calcularDeudaAlquiler$0` (`COMPLEXITY = 1/1`).
- **3 caminos independientes (`A1..A3`)** cubiertos en `PagoDeudaUnitTest.cb02a_camino1..3`.

### 2.2 Submódulo B — `calcularDeudaEstudiante(Long estudianteId)` (L51–L65)
- **`N = 10` (`B1..B10`), `E = 12`, `D = 3`** (L52 `estudianteId == null`, L55 `!existsById`, L61 bucle `for`).
- **`V(G) = 12 - 10 + 2 = 4`** y **`V(G) = 3 + 1 = 4`**.
- **JaCoCo (`jacoco.xml`)**: **`COMPLEXITY = 4/4`**, **`BRANCH = 6/6`**, **`INSTRUCTION = 47/47` (100 %)**.
- **4 caminos independientes (`B1..B4`)** cubiertos en `PagoDeudaUnitTest.cb02b_camino1..4`.

---

## 3. Cobertura global JaCoCo y análisis estático PMD (última corrida)
- **Comando ejecutado**: `cd app && ./mvnw verify`
- **Tests**: `38` ejecutados, `0` fallos, `0` errores, `0` omitidos.
- **JaCoCo `0.8.13`** (`evidence/fase-03/testing/reportes/jacoco/jacoco.xml`):
  - Paquete global `com.lockercontrol` (31 clases): **3,033 / 3,604 instrucciones (84.2 %)**, **192 / 278 ramas (69.1 %)**, **766 / 888 líneas (86.3 %)**, **198 / 227 métodos**.
  - `PagoService` completo: **90 / 90 instrucciones (100 %)**, **8 / 8 ramas (100 %)**, **21 / 21 líneas (100 %)**.
  - `DeudaService` completo: **173 / 173 instrucciones (100 %)**, **12 / 12 ramas (100 %)**, **41 / 41 líneas (100 %)**.
- **PMD `7.7.0`** (`evidence/fase-03/testing/reportes/pmd.xml`): **0 violaciones**.
