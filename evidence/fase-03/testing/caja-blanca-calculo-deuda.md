# Análisis de Caja Blanca `CB-002` — Cálculo de Deuda (`DeudaService`)

Correspondencia ReqView / kit: **`CP-CB-02` (`CP-19`)**. Se analizan los dos métodos reales de consulta de deuda del servicio: **Submódulo A (`calcularDeudaAlquiler`)** y **Submódulo B (`calcularDeudaEstudiante`)**.

---

## 1. Requerimiento funcional
- **`RF03` — Consultar deuda pendiente** (`REQ-25`), en conjunto con **`RNF01`** (precisión monetaria exacta `BigDecimal` / `DECIMAL(12,2)`) y la regla de dominio **`RD-04`**.

## 2. Nombre del sistema
- **LockerControl QSA** — Módulo `DeudaService` (`calcularDeudaAlquiler(Long)` y `calcularDeudaEstudiante(Long)`).

## 3. Objetivo
- Calcular de forma determinista y de solo lectura (`@Transactional(readOnly = true)`) la deuda pendiente exacta en `BOB` de un alquiler individual (`importePactado - suma(pagos)`) y el consolidado total de deuda de un estudiante recorriendo sus alquileres registrados.

## 4. Entradas
- **Submódulo A**: `alquilerId` (`Long`) — identificador del alquiler.
- **Submódulo B**: `estudianteId` (`Long`) — identificador del estudiante.

## 5. Procesamiento
- **Submódulo A (`calcularDeudaAlquiler`)**:
  1. Valida que `alquilerId` no sea nulo.
  2. Recupera el `Alquiler` mediante `alquilerRepository.findById(alquilerId)` (o lanza `ReglaNegocioException` si no existe).
  3. Normaliza `importePactado` y `sumMontoByAlquilerId(alquilerId)` a escala 2 sin redondeo (`MonedaUtil.normalizarEscala`).
  4. Calcula `deuda = importePactado.subtract(sumaPagos)`.
  5. Si `deuda < 0`, lanza `IllegalStateException` para no ocultar inconsistencias financieras con un `max(0)` silencioso; en caso contrario, retorna `deuda`.
- **Submódulo B (`calcularDeudaEstudiante`)**:
  1. Valida que `estudianteId` no sea nulo y que el estudiante exista (`existsById`).
  2. Obtiene la lista `alquileres = alquilerRepository.findByEstudianteId(estudianteId)`.
  3. Inicializa `deudaTotal = 0.00` e itera sobre cada `Alquiler` sumando `calcularDeudaAlquiler(alquiler.getId())`.
  4. Retorna `deudaTotal`.

## 6. Salidas
- **Éxito**: `BigDecimal` con escala exacta de 2 decimales (`>= 0.00 BOB`), retornando `0.00` cuando el alquiler está saldado o el estudiante no tiene alquileres.
- **Rechazo / Error**: `ReglaNegocioException` por parámetro nulo o entidad inexistente; `IllegalStateException` si la suma de pagos persistidos superara el importe pactado.

## 7. Código Java real numerado
Archivo: `app/src/main/java/com/lockercontrol/service/DeudaService.java` (líneas 33–65).

```java
33:     public BigDecimal calcularDeudaAlquiler(Long alquilerId) {
34:         if (alquilerId == null) {
35:             throw new ReglaNegocioException("El identificador del alquiler es obligatorio.");
36:         }
37:         Alquiler alquiler = alquilerRepository.findById(alquilerId)
38:                 .orElseThrow(() -> new ReglaNegocioException("El alquiler solicitado no existe."));
39: 
40:         BigDecimal importePactado = MonedaUtil.normalizarEscala(alquiler.getImportePactado());
41:         BigDecimal sumaPagos = MonedaUtil.normalizarEscala(pagoRepository.sumMontoByAlquilerId(alquilerId));
42:         BigDecimal deuda = importePactado.subtract(sumaPagos);
43: 
44:         if (deuda.compareTo(BigDecimal.ZERO) < 0) {
45:             throw new IllegalStateException(
46:                     "Inconsistencia financiera: los pagos superan el importe pactado del alquiler #" + alquilerId);
47:         }
48:         return deuda;
49:     }
50: 
51:     public BigDecimal calcularDeudaEstudiante(Long estudianteId) {
52:         if (estudianteId == null) {
53:             throw new ReglaNegocioException("El identificador del estudiante es obligatorio.");
54:         }
55:         if (!estudianteRepository.existsById(estudianteId)) {
56:             throw new ReglaNegocioException("El estudiante solicitado no existe.");
57:         }
58: 
59:         List<Alquiler> alquileres = alquilerRepository.findByEstudianteId(estudianteId);
60:         BigDecimal deudaTotal = new BigDecimal("0.00");
61:         for (Alquiler alquiler : alquileres) {
62:             deudaTotal = deudaTotal.add(calcularDeudaAlquiler(alquiler.getId()));
63:         }
64:         return deudaTotal;
65:     }
```

## 8. Identificación de decisiones

**Submódulo A (`calcularDeudaAlquiler`, `D = 2`)**:

| ID Decisión | Nodo | Línea | Condición evaluada | Salida `Sí` | Salida `No` |
|---|---|---|---|---|---|
| **DA1** | `A2` | L34 | `alquilerId == null` | `A3` | `A4` |
| **DA2** | `A5` | L44 | `deuda.compareTo(BigDecimal.ZERO) < 0` | `A6` | `A7` |

**Submódulo B (`calcularDeudaEstudiante`, `D = 3`)**:

| ID Decisión | Nodo | Línea | Condición evaluada | Salida `Sí` | Salida `No` |
|---|---|---|---|---|---|
| **DB1** | `B2` | L52 | `estudianteId == null` | `B3` | `B4` |
| **DB2** | `B4` | L55 | `!estudianteRepository.existsById(estudianteId)` | `B5` | `B6` |
| **DB3** | `B7` | L61 | Bucle `for (Alquiler alquiler : alquileres)` (`hasNext()`) | `B8` | `B9` |

## 9. Diagrama de flujo
- Editable Draw.io: [flujo-calculo-deuda.drawio](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-calculo-deuda.drawio)
- Vectorial SVG: [flujo-calculo-deuda.svg](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-calculo-deuda.svg)
- Imagen PNG inspeccionada: [flujo-calculo-deuda.png](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-calculo-deuda.png)

## 10. Grafo de flujo de control
- Editable Draw.io: [grafo-calculo-deuda.drawio](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-calculo-deuda.drawio)
- Vectorial SVG: [grafo-calculo-deuda.svg](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-calculo-deuda.svg)
- Imagen PNG inspeccionada: [grafo-calculo-deuda.png](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-calculo-deuda.png)

## 11. Tabla de nodos y descripción

| Submódulo | Nodo | Tipo | Líneas | Descripción |
|---|---|---|---|---|
| A | **A1** | Inicio / Entrada | L33 | Entrada `(alquilerId)`. |
| A | **A2** | Decisión (DA1) | L34 | Evalúa `alquilerId == null`. |
| A | **A3** | Proceso / Excepción | L35 | Lanza `ReglaNegocioException("El identificador del alquiler es obligatorio.")`. |
| A | **A4** | Proceso | L37–L42 | Busca alquiler (`orElseThrow`), normaliza importes y resta `importePactado - sumaPagos`. |
| A | **A5** | Decisión (DA2) | L44 | Evalúa `deuda.compareTo(BigDecimal.ZERO) < 0`. |
| A | **A6** | Proceso / Excepción | L45–L46 | Lanza `IllegalStateException("Inconsistencia financiera...")`. |
| A | **A7** | Entrada/Salida | L48 | Retorna `deuda`. |
| A | **A8** | Fin | L49 | Nodo terminal único de `calcularDeudaAlquiler`. |
| B | **B1** | Inicio / Entrada | L51 | Entrada `(estudianteId)`. |
| B | **B2** | Decisión (DB1) | L52 | Evalúa `estudianteId == null`. |
| B | **B3** | Proceso / Excepción | L53 | Lanza `ReglaNegocioException("El identificador del estudiante es obligatorio.")`. |
| B | **B4** | Decisión (DB2) | L55 | Evalúa `!estudianteRepository.existsById(estudianteId)`. |
| B | **B5** | Proceso / Excepción | L56 | Lanza `ReglaNegocioException("El estudiante solicitado no existe.")`. |
| B | **B6** | Proceso | L59–L60 | Consulta `findByEstudianteId(estudianteId)` e inicializa `deudaTotal = 0.00`. |
| B | **B7** | Decisión (DB3) | L61 | Condición del bucle `for-each`: ¿existe siguiente `Alquiler`? |
| B | **B8** | Proceso (cuerpo bucle) | L62 | Acumula `deudaTotal = deudaTotal.add(calcularDeudaAlquiler(alquiler.getId()))`. |
| B | **B9** | Entrada/Salida | L64 | Retorna `deudaTotal`. |
| B | **B10** | Fin | L65 | Nodo terminal único de `calcularDeudaEstudiante`. |

## 12. Enumeración de aristas
- **Submódulo A (`E = 9`)**: `(A1, A2)`, `(A2, A3)`, `(A2, A4)`, `(A3, A8)`, `(A4, A5)`, `(A5, A6)`, `(A5, A7)`, `(A6, A8)`, `(A7, A8)`.
- **Submódulo B (`E = 12`)**: `(B1, B2)`, `(B2, B3)`, `(B2, B4)`, `(B3, B10)`, `(B4, B5)`, `(B4, B6)`, `(B5, B10)`, `(B6, B7)`, `(B7, B8)`, `(B8, B7)` *(retorno del bucle)*, `(B7, B9)`, `(B9, B10)`.

## 13. Complejidad ciclomática

| Métrica / Método | `calcularDeudaAlquiler` (A) | `calcularDeudaEstudiante` (B) |
|---|---|---|
| Nodos (`N`) | `8` | `10` |
| Aristas (`E`) | `9` | `12` |
| Decisiones (`D`) | `2` (`DA1`, `DA2`) | `3` (`DB1`, `DB2`, `DB3`) |
| Método 1: `V(G) = E - N + 2` | `9 - 8 + 2 = 3` | `12 - 10 + 2 = 4` |
| Método 2: `V(G) = D + 1` | `2 + 1 = 3` | `3 + 1 = 4` |
| Interpretación | **1–10 (simple)** | **1–10 (simple)** |

- **Contraste separado con JaCoCo (`jacoco.xml`)**:
  - `calcularDeudaAlquiler`: **`COMPLEXITY = 3/3`**, **`BRANCH = 4/4`**, **`INSTRUCTION = 41/41`** (`100 %`), más `lambda$calcularDeudaAlquiler$0` (`COMPLEXITY = 1/1`, derivada de `.orElseThrow` en L38).
  - `calcularDeudaEstudiante`: **`COMPLEXITY = 4/4`**, **`BRANCH = 6/6`**, **`INSTRUCTION = 47/47`** (`100 %`). En bytecode, el bucle `for-each` compila a `Iterator.hasNext()` con 2 ramas (`0` iteraciones vs `>=1` iteraciones), coincidiendo exactamente con la decisión `DB3` del grafo.
  - Clase `DeudaService` completa: **`INSTRUCTION = 173/173` (`100 %`)**, **`BRANCH = 12/12` (`100 %`)**, **`LINE = 41/41` (`100 %`)**, **`COMPLEXITY = 15/15`**.

## 14. Caminos independientes
Todos los caminos independientes de ambos submódulos son factibles (**0 caminos inviables**):

- **Submódulo A (`3` caminos)**:
  - `A1`: `A1 → A2 → A3 → A8` (`alquilerId == null`)
  - `A2`: `A1 → A2 → A4 → A5 → A6 → A8` (`sumaPagos > importePactado`, deuda `< 0`)
  - `A3`: `A1 → A2 → A4 → A5 → A7 → A8` (cálculo normal `deuda >= 0.00`)
- **Submódulo B (`4` caminos)**:
  - `B1`: `B1 → B2 → B3 → B10` (`estudianteId == null`)
  - `B2`: `B1 → B2 → B4 → B5 → B10` (`!existsById`)
  - `B3`: `B1 → B2 → B4 → B6 → B7 → B9 → B10` (`0` alquileres, `0` iteraciones -> `0.00 BOB`)
  - `B4`: `B1 → B2 → B4 → B6 → B7 → B8 → B7 → B9 → B10` (`>= 1` alquileres, acumulación iterativa)

## 15. Diseño de casos de prueba
Tablas simples **Campo / Valor**, siguiendo el formato de `taller complejidad ciclomatica_practica.pdf`:

**Caso A1 (`cb02a_camino1_alquilerIdNulo`)** — Camino `A1 → A2 → A3 → A8`

| Campo | Valor |
|---|---|
| `alquilerId` | `null` |
| Resultado esperado | `ReglaNegocioException` (`"El identificador del alquiler es obligatorio."`) |

**Caso A2 (`cb02a_camino2_inconsistenciaNegativa`)** — Camino `A1 → A2 → A4 → A5 → A6 → A8`

| Campo | Valor |
|---|---|
| `alquilerId` | `1L` |
| `importePactado` | `100.00` |
| `sumaPagos` | `100.01` |
| Resultado esperado | `IllegalStateException` (`"Inconsistencia financiera..."`) |

**Caso A3 (`cb02a_camino3_calculoValidoYDelegada`)** — Camino `A1 → A2 → A4 → A5 → A7 → A8`

| Campo | Valor |
|---|---|
| `alquilerId` | `1L` |
| `importePactado` | `100.00` |
| `sumaPagos` | `40.00` |
| Resultado esperado | Retorna `60.00 BOB` (y `99L` inexistente lanza `ReglaNegocioException`) |

**Caso B1 (`cb02b_camino1_estudianteIdNulo`)** — Camino `B1 → B2 → B3 → B10`

| Campo | Valor |
|---|---|
| `estudianteId` | `null` |
| Resultado esperado | `ReglaNegocioException` (`"El identificador del estudiante es obligatorio."`) |

**Caso B2 (`cb02b_camino2_estudianteInexistente`)** — Camino `B1 → B2 → B4 → B5 → B10`

| Campo | Valor |
|---|---|
| `estudianteId` | `99L` (`existsById = false`) |
| Resultado esperado | `ReglaNegocioException` (`"El estudiante solicitado no existe."`) |

**Caso B3 (`cb02b_camino3_sinAlquileres`)** — Camino `B1 → B2 → B4 → B6 → B7 → B9 → B10`

| Campo | Valor |
|---|---|
| `estudianteId` | `1L` (`existsById = true`) |
| `alquileres` | `[]` (0 elementos) |
| Resultado esperado | Retorna `0.00 BOB` |

**Caso B4 (`cb02b_camino4_multiplesAlquileres`)** — Camino `B1 → B2 → B4 → B6 → B7 → B8 → B7 → B9 → B10`

| Campo | Valor |
|---|---|
| `estudianteId` | `2L` (`existsById = true`) |
| `alquiler 10L` | Pactado `100.00`, pagado `25.50` (`deuda = 74.50`) |
| `alquiler 11L` | Pactado `50.00`, pagado `50.00` (`deuda = 0.00`) |
| Resultado esperado | Retorna `74.50 BOB` |

## 16. Ejecución de pruebas
Ejecutado con JUnit 5 y Mockito en [PagoDeudaUnitTest.java](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/test/java/com/lockercontrol/PagoDeudaUnitTest.java) e integración H2 en [PagoDeudaIntegrationTest.java](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/test/java/com/lockercontrol/PagoDeudaIntegrationTest.java):

| Método JUnit ejecutado | Camino | Resultado obtenido | Estado |
|---|---|---|---|
| `cb02a_camino1_alquilerIdNulo` | `A1` | Lanzó `ReglaNegocioException` esperada | **Pass** |
| `cb02a_camino2_inconsistenciaNegativa` | `A2` | Lanzó `IllegalStateException` sin ocultar deuda negativa | **Pass** |
| `cb02a_camino3_calculoValidoYDelegada` | `A3` | Retornó `60.00`; `99L` inexistente lanzó `ReglaNegocioException`; `null` en total pagado retornó `0.00` | **Pass** |
| `cb02b_camino1_estudianteIdNulo` | `B1` | Lanzó `ReglaNegocioException` esperada | **Pass** |
| `cb02b_camino2_estudianteInexistente` | `B2` | Lanzó `ReglaNegocioException` esperada | **Pass** |
| `cb02b_camino3_sinAlquileres` | `B3` | Retornó `0.00` BOB con 0 iteraciones | **Pass** |
| `cb02b_camino4_multiplesAlquileres` | `B4` | Retornó `74.50` BOB sumando dos alquileres (`74.50 + 0.00`) | **Pass** |

## 17. Análisis de resultados
- Se recorrió el **100 % de los caminos independientes** (`3` en `calcularDeudaAlquiler` y `4` en `calcularDeudaEstudiante`) logrando cobertura total de instrucciones (`173/173`) y ramas (`12/12`) en `DeudaService`.
- En el camino `A2` se confirmó el principio de auditoría financiera (`RD-04`): si una anomalía externa produjera `sumaPagos > importePactado`, el servicio falla explícitamente con `IllegalStateException` en lugar de devolver `0.00` silenciosamente.

## 18. Conclusión
`DeudaService` presenta complejidad ciclomática simple (`V(G) = 3` y `V(G) = 4`), coincidencia exacta entre los métodos de aristas/nodos, decisiones y el reporte JaCoCo, y cobertura verificada al `100 %` en sus dos métodos nucleares.
