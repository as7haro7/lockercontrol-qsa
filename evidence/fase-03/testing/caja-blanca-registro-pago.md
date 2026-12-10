# Análisis de Caja Blanca `CB-001` — Registro de Pago (`PagoService`)

Correspondencia ReqView / kit: **`CP-CB-01` (`CP-18`)**. Formato alineado a `taller complejidad ciclomatica_practica.pdf` y `PRACTICA_COMPLEJIDAD CICLOMATICA.pdf`.

---

## 1. Requerimiento funcional
- **`RF02` — Registrar pago** (`REQ-24`), en conjunto con **`RNF01`** (exactitud financiera y atomicidad transaccional) y las reglas de dominio **`RD-02`**, **`RD-03`** y **`RD-06`**.

## 2. Nombre del sistema
- **LockerControl QSA** — Módulo `PagoService.registrarPago(Long alquilerId, BigDecimal monto, String observacion)`.

## 3. Objetivo
- Registrar un abono parcial o total inmutable en `BOB` asociado a un alquiler existente con saldo pendiente (tanto `ACTIVO` como `FINALIZADO` con deuda pendiente tras liberar casillero según `D05`), impidiendo montos inválidos, alquileres inexistentes, abonos sobre cuentas saldadas, sobrepagos concurrentes y observaciones inválidas.

## 4. Entradas
- `alquilerId` (`Long`): identificador del alquiler al que se acredita el pago.
- `monto` (`BigDecimal`): importe del pago en bolivianos (`BOB`), con escala exacta de hasta 2 decimales y rango `(0.00, 9999999999.99]`.
- `observacion` (`String`, opcional): nota descriptiva opcional (máximo 200 caracteres válidos tras normalizar espacios).

## 5. Procesamiento
1. Verifica que `alquilerId` no sea nulo.
2. Delega en `MonedaUtil.validarImportePositivo(monto, "monto del pago")` para validar obligatoriedad, ausencia de fracciones de centavo (`RoundingMode.UNNECESSARY`), positividad y límite máximo.
3. Bloquea y recupera el registro mediante `alquilerRepository.findByIdForUpdate(alquilerId)` (lanzando `ReglaNegocioException` si no existe).
4. Calcula `deudaActual = deudaService.calcularDeudaAlquiler(alquiler.getId())`.
5. Rechaza la operación si `deudaActual == 0.00` (ya saldado) o si `montoNormalizado > deudaActual` (sobrepago).
6. Normaliza y valida la observación opcional mediante `ValidacionUtil.validarObservacionOpcional(observacion)`.
7. Instancia `Pago` con marca de tiempo actual y lo persiste vía `pagoRepository.save(pago)`.

## 6. Salidas
- **Éxito**: entidad persistida `Pago` con identificador generado, importe normalizado a 2 decimales, fecha/hora y observación limpia (o `null`).
- **Rechazo**: excepción `ReglaNegocioException` con mensaje claro para la interfaz web, produciendo rollback transaccional sin alterar saldos ni insertar pagos.

## 7. Código Java real numerado
Archivo: `app/src/main/java/com/lockercontrol/service/PagoService.java` (líneas 32–56).

```java
32:     @Transactional
33:     public Pago registrarPago(Long alquilerId, BigDecimal monto, String observacion) {
34:         if (alquilerId == null) {
35:             throw new ReglaNegocioException("Debe seleccionar un alquiler válido.");
36:         }
37: 
38:         BigDecimal montoNormalizado = MonedaUtil.validarImportePositivo(monto, "monto del pago");
39: 
40:         Alquiler alquiler = alquilerRepository.findByIdForUpdate(alquilerId)
41:                 .orElseThrow(() -> new ReglaNegocioException("El alquiler seleccionado no existe."));
42: 
43:         BigDecimal deudaActual = deudaService.calcularDeudaAlquiler(alquiler.getId());
44:         if (deudaActual.compareTo(BigDecimal.ZERO) == 0) {
45:             throw new ReglaNegocioException("El alquiler ya está completamente saldado (0.00 BOB).");
46:         }
47:         if (montoNormalizado.compareTo(deudaActual) > 0) {
48:             throw new ReglaNegocioException(
49:                     "El monto (" + montoNormalizado + " BOB) supera la deuda pendiente (" + deudaActual + " BOB).");
50:         }
51: 
52:         String observacionLimpia = ValidacionUtil.validarObservacionOpcional(observacion);
53: 
54:         Pago pago = new Pago(alquiler, montoNormalizado, LocalDateTime.now(), observacionLimpia);
55:         return pagoRepository.save(pago);
56:     }
```

## 8. Identificación de decisiones
Dentro de `PagoService.registrarPago` se identifican **3 nodos de decisión (`D = 3`)**, todos binarios (`Sí` / `No`):

| ID Decisión | Nodo | Línea | Condición evaluada | Salida `Sí` | Salida `No` |
|---|---|---|---|---|---|
| **D1** | `2` | L34 | `alquilerId == null` | Nodo `3` | Nodo `4` |
| **D2** | `5` | L44 | `deudaActual.compareTo(BigDecimal.ZERO) == 0` | Nodo `6` | Nodo `7` |
| **D3** | `7` | L47 | `montoNormalizado.compareTo(deudaActual) > 0` | Nodo `8` | Nodo `9` |

*(Las validaciones de importe en L38, búsqueda bloqueada `.orElseThrow` en L41 y observación en L52 se delegan respectivamente en `MonedaUtil.validarImportePositivo`, `Optional.orElseThrow` y `ValidacionUtil.validarObservacionOpcional`.)*

## 9. Diagrama de flujo
- Editable Draw.io: [flujo-registro-pago.drawio](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-registro-pago.drawio)
- Vectorial SVG: [flujo-registro-pago.svg](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-registro-pago.svg)
- Imagen PNG inspeccionada: [flujo-registro-pago.png](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/flujo-registro-pago.png)

## 10. Grafo de flujo de control
- Editable Draw.io: [grafo-registro-pago.drawio](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-registro-pago.drawio)
- Vectorial SVG: [grafo-registro-pago.svg](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-registro-pago.svg)
- Imagen PNG inspeccionada: [grafo-registro-pago.png](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/diagramas/grafo-registro-pago.png)

## 11. Tabla de nodos y descripción

| Nodo | Tipo | Líneas | Descripción |
|---|---|---|---|
| **1** | Inicio / Entrada | L33 | Entrada del método `(alquilerId, monto, observacion)`. |
| **2** | Decisión (D1) | L34 | Evalúa `alquilerId == null`. |
| **3** | Proceso / Excepción | L35 | Lanza `ReglaNegocioException("Debe seleccionar un alquiler válido.")`. |
| **4** | Proceso | L38–L43 | Valida importe (`MonedaUtil`), bloquea alquiler (`findByIdForUpdate`) y calcula `deudaActual`. |
| **5** | Decisión (D2) | L44 | Evalúa `deudaActual.compareTo(BigDecimal.ZERO) == 0`. |
| **6** | Proceso / Excepción | L45 | Lanza `ReglaNegocioException("El alquiler ya está completamente saldado (0.00 BOB).")`. |
| **7** | Decisión (D3) | L47 | Evalúa `montoNormalizado.compareTo(deudaActual) > 0`. |
| **8** | Proceso / Excepción | L48–L49 | Lanza `ReglaNegocioException` por sobrepago. |
| **9** | Proceso | L52–L55 | Valida observación (`ValidacionUtil`), construye `Pago` y persiste con `pagoRepository.save`. |
| **10** | Fin | L56 | Nodo terminal virtual único (retorno `Pago` o salida por excepción). |

## 12. Enumeración de aristas
Total de aristas dirigidas **`E = 12`**:

1. `1 → 2` — Inicio hacia D1.
2. `2 → 3` — D1 = `Sí` (`alquilerId == null`).
3. `2 → 4` — D1 = `No` (`alquilerId != null`).
4. `3 → 10` — Salida por excepción de nodo 3.
5. `4 → 5` — Deuda calculada hacia D2.
6. `5 → 6` — D2 = `Sí` (`deudaActual == 0`).
7. `5 → 7` — D2 = `No` (`deudaActual > 0`).
8. `6 → 10` — Salida por excepción de nodo 6.
9. `7 → 8` — D3 = `Sí` (`montoNormalizado > deudaActual`).
10. `7 → 9` — D3 = `No` (`montoNormalizado <= deudaActual`).
11. `8 → 10` — Salida por excepción de nodo 8.
12. `9 → 10` — Retorno exitoso hacia Fin.

## 13. Complejidad ciclomática
- **Conteo estructural**:
  - Número de nodos (`N`): **`10`**
  - Número de aristas (`E`): **`12`**
  - Número de decisiones (`D`): **`3`** (`N2`, `N5`, `N7`)
  - Componentes conexos (`P`): **`1`**
- **Método 1 — Aristas y nodos**:
  $$V(G) = E - N + 2 = 12 - 10 + 2 = 4$$
- **Método 2 — Decisiones**:
  $$V(G) = D + 1 = 3 + 1 = 4$$
- **Interpretación**: `V(G) = 4` corresponde al rango **1–10 (programa simple / bien estructurado)**, con exactamente 4 caminos independientes necesarios para cobertura básica completa.
- **Contraste separado con JaCoCo (`jacoco.xml`)**:
  - Método `PagoService.registrarPago`: **`COMPLEXITY = 4/4` (`100 %`)**, **`BRANCH = 6/6` (`100 %`)**, **`INSTRUCTION = 64/64` (`100 %`)**, **`LINE = 13/13` (`100 %`)**.
  - Explicación bytecode vs código fuente: Coincidencia exacta `1:1` entre `V(G) = 4` del código fuente y la métrica `COMPLEXITY = 4` de JaCoCo en `registrarPago`. Además, `.orElseThrow(() -> ...)` en L41 genera un método sintético `lambda$registrarPago$0` (`COMPLEXITY = 1/1`), `Optional.orElseThrow` resuelve su salto fuera del método, y las validaciones delegadas se contabilizan en `MonedaUtil.validarImportePositivo` (`COMPLEXITY = 4/4`, `BRANCH = 6/6`) y `ValidacionUtil.validarObservacionOpcional` (`COMPLEXITY = 4/5`, `BRANCH = 7/8`).

## 14. Caminos independientes
Conjunto base de **4 caminos linealmente independientes** (todos factibles; **0 caminos inviables**):

- **Camino 1 (`C1`)**: `1-2-3-10` (`alquilerId == null`)
- **Camino 2 (`C2`)**: `1-2-4-5-6-10` (`deudaActual == 0.00`)
- **Camino 3 (`C3`)**: `1-2-4-5-7-8-10` (`montoNormalizado > deudaActual`)
- **Camino 4 (`C4`)**: `1-2-4-5-7-9-10` (pago válido persistido para alquiler `ACTIVO` o `FINALIZADO` con deuda)

## 15. Diseño de casos de prueba
Tablas simples **Campo / Valor** siguiendo `taller complejidad ciclomatica_practica.pdf`:

**Caso C1 (`cb01_camino1_alquilerIdNulo`)** — Camino `1-2-3-10`

| Campo | Valor |
|---|---|
| `alquilerId` | `null` |
| `monto` | `10.00` |
| `observacion` | `"Cuota 1"` |
| Resultado esperado | `ReglaNegocioException` (`"Debe seleccionar un alquiler válido."`) |

**Caso C2 (`cb01_camino3_alquilerYaSaldado`)** — Camino `1-2-4-5-6-10`

| Campo | Valor |
|---|---|
| `alquilerId` | `3L` (`ACTIVO`, pactado `50.00`, pagado `50.00`) |
| `monto` | `0.01` |
| `observacion` | `null` |
| Resultado esperado | `ReglaNegocioException` (`"...completamente saldado..."`) |

**Caso C3 (`cb01_camino4_sobrepago`)** — Camino `1-2-4-5-7-8-10`

| Campo | Valor |
|---|---|
| `alquilerId` | `4L` (`ACTIVO`, pactado `50.00`, pagado `0.00`) |
| `monto` | `50.01` |
| `observacion` | `"Sobrepago"` |
| Resultado esperado | `ReglaNegocioException` (`"...supera la deuda pendiente..."`) |

**Caso C4 (`cb01_camino5_pagoValido` + `alquilerFinalizadoAdmiteAbonos`)** — Camino `1-2-4-5-7-9-10`

| Campo | Valor |
|---|---|
| `alquilerId` | `4L` (`ACTIVO`, deuda `40.00`) y `2L` (`FINALIZADO`, deuda `60.00`) |
| `monto` | `20.00`, `5.00` y `10.00` |
| `observacion` | `"  Cuota 1  "`, `"   "` y `null` |
| Resultado esperado | Persiste `Pago` con observación recortada o `null` incluso si el alquiler fue finalizado |

**Caso complementario (`cb01_validacionesDelegadas`)**: verifica las rutas delegadas desde N4 y N9 (`monto = null`, `10.005` fracción de centavo, `> MAX_IMPORTE`, `alquilerId = 99L` inexistente, observación `> 200` chars y observación `"@@@"`).

## 16. Ejecución de pruebas
Ejecución real mediante `./mvnw verify` (Surefire `3.5.6`, JUnit 5 + Mockito) en [PagoDeudaUnitTest.java](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/test/java/com/lockercontrol/PagoDeudaUnitTest.java) y [PagoDeudaIntegrationTest.java](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/app/src/test/java/com/lockercontrol/PagoDeudaIntegrationTest.java):

| Método JUnit ejecutado | Camino | Resultado obtenido | Estado |
|---|---|---|---|
| `cb01_camino1_alquilerIdNulo` | C1 | Lanzó `ReglaNegocioException`; `save` nunca invocado | **Pass** |
| `cb01_camino3_alquilerYaSaldado` | C2 | Lanzó `ReglaNegocioException` por deuda `0.00`; `save` nunca invocado | **Pass** |
| `cb01_camino4_sobrepago` | C3 | Lanzó `ReglaNegocioException` (`50.01 > 50.00`); `save` nunca invocado | **Pass** |
| `cb01_camino5_pagoValido` | C4 | Persistió `Pago` (`20.00`, `"Cuota 1"`) y `5.00` con `observacion = null` | **Pass** |
| `alquilerFinalizadoAdmiteAbonos` | C4 (D05) | Persistió `Pago` (`10.00`) sobre alquiler `FINALIZADO` con deuda `60.00` | **Pass** |
| `cb01_validacionesDelegadas` | Delegadas | Rechazó `null`, `10.005`, exceso máximo, `99L` inexistente y observación inválida | **Pass** |

## 17. Análisis de resultados
- El 100 % de los caminos independientes factibles (`4/4`) y el 100 % de las instrucciones y ramas de `PagoService.registrarPago` (`64/64` inst., `6/6` ramas, `4/4` complejidad) fueron cubiertos sin alterar artificialmente el código.
- La eliminación de la restricción `estado != ACTIVO` respecto al diseño inicial responde a `D05` (permitir finalizar un alquiler liberando el casillero sin condonar la deuda pendiente), lo cual simplificó el método a `V(G) = 4`.

## 18. Conclusión
`PagoService.registrarPago` cumple con `RF02`, `RNF01`, `RD-02`, `RD-03` y `RD-06`, presenta complejidad ciclomática simple (`V(G) = 4`, idéntica por ambos métodos y en JaCoCo) y supera las pruebas unitarias por camino básico y de integración transaccional/concurrente.
