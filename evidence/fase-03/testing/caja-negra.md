# Informe de Pruebas de Caja Negra — LockerControl QSA

Pruebas funcionales y de seguridad ejecutadas con **Playwright** sobre la aplicación real (`Spring Boot 3.5.16` + H2 persistente aislada en `app/target/e2e-db/`), siguiendo el formato de la plantilla docente (`Plantilla de Documento de Testing_enriquez.docx`) y conservando la correspondencia con `referencias-dev/CP.md`.

- **Comando de ejecución**: `cd app/tests-e2e && npm run test:e2e`
- **Entorno**: Chromium headless (`1280×800` escritorio, `390×844` móvil), usuario operador sintético `encargado`.
- **Reportes reales**: [playwright-cp-cn-01-14.json](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/playwright-cp-cn-01-14.json), [playwright-cp-cn-15.json](file:///home/as7haro7/umsa/umsa-2026-2/IngSoftIII/FINAL/LockerControl_dev_kit/evidence/fase-03/testing/reportes/playwright-cp-cn-15.json).

---

## Casos de Prueba Principales (`TC-001` – `TC-010`)

### TC-001: Inicio de sesión válido (`CP-CN-01`)

La prueba verifica que un operador autorizado pueda autenticarse en `/login` con credenciales válidas almacenadas con hash BCrypt y acceder al panel principal operativo.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-001 (`CP-CN-01` / ReqView `CP-3`) |
| **DESCRIPCIÓN** | Inicio de sesión válido del encargado y redirección al panel operativo (`RF06`, `RNF02`). |
| **PRECONDICIONES** | Aplicación en ejecución en `http://127.0.0.1:8089`; usuario `encargado` inicializado con hash BCrypt; sin sesión HTTP previa. |
| **DATOS DE ENTRADA** | `usuario = "encargado"`, `contraseña = ClaveE2ESintetica#2026` (variable de entorno E2E). |
| **PASOS A SEGUIR** | 1. Abrir `/login`. 2. Ingresar usuario y contraseña válidos. 3. Hacer clic en `Iniciar sesión`. |
| **RESULTADO ESPERADO** | Sesión HTTP autenticada, redirección a `/` y visualización de `Panel de control`, `Cobranza`, `Ocupación de casilleros` y menú lateral. |
| **RESULTADO OBTENIDO** | Redirección inmediata a `/`, usuario `encargado` visible en cabecera y menú lateral, y gráficas operativas renderizadas sin errores. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 1 (`screenshots/TC-001/01-formulario-login.png`): Formulario `/login` con credenciales válidas ingresadas.
- Figura 2 (`screenshots/TC-001/02-panel-autenticado.png`): Panel de control autenticado tras el envío.

---

### TC-002: Credenciales incorrectas y bloqueo sin sesión (`CP-CN-02`)

La prueba confirma que las rutas protegidas redirigen a `/login` sin sesión activa y que el envío de una contraseña incorrecta deniega el acceso con un mensaje genérico seguro.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-002 (`CP-CN-02` / ReqView `CP-4`) |
| **DESCRIPCIÓN** | Bloqueo de rutas protegidas sin sesión y rechazo de credenciales inválidas (`RF06`, `RNF02`, `RD-05`). |
| **PRECONDICIONES** | Navegador sin cookie de sesión `JSESSIONID`. |
| **DATOS DE ENTRADA** | Rutas protegidas: `/estudiantes`, `/deudas`. Login inválido: `usuario = "encargado"`, `contraseña = "ClaveIncorrecta!"`. |
| **PASOS A SEGUIR** | 1. Navegar directamente a `/estudiantes` sin sesión. 2. Navegar a `/deudas` sin sesión. 3. En `/login`, ingresar usuario válido con contraseña incorrecta y pulsar `Iniciar sesión`. |
| **RESULTADO ESPERADO** | Redirección a `/login` en los accesos directos; ante contraseña inválida, redirección a `/login?error` con alerta `"Usuario o contraseña incorrectos."`. |
| **RESULTADO OBTENIDO** | `/estudiantes` y `/deudas` redirigieron a `/login`; el intento con contraseña errónea mostró `/login?error` y la alerta genérica esperada. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 3 (`screenshots/TC-002/01-redireccion-sin-sesion.png`): Redirección a `/login` al intentar acceder a `/estudiantes` sin sesión.
- Figura 4 (`screenshots/TC-002/02-error-credenciales.png`): Mensaje de error `"Usuario o contraseña incorrectos."` en `/login?error`.

---

### TC-003: Registro de estudiante (`CP-CN-04`)

La prueba comprueba el registro exitoso de un estudiante mediante el modal de `/estudiantes` con datos sintéticos válidos y su persistencia inmediata en el padrón.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-003 (`CP-CN-04` / ReqView `CP-6`) |
| **DESCRIPCIÓN** | Registro exitoso de un estudiante con código único, nombre completo, correo y teléfono de Bolivia (`RF01`, `CU-01`). |
| **PRECONDICIONES** | Sesión iniciada; código `EST-1001` no registrado previamente en BD. |
| **DATOS DE ENTRADA** | `codigoEstudiante = "EST-1001"`, `nombreCompleto = "Ana Pérez"`, `correo = "ana.perez@ejemplo.edu"`, `telefono = "70000001"`. |
| **PASOS A SEGUIR** | 1. Abrir `/estudiantes`. 2. Pulsar `+ Registrar estudiante`. 3. Completar el formulario modal con los datos válidos. 4. Pulsar `Guardar estudiante`. |
| **RESULTADO ESPERADO** | Registro guardado en H2, mensaje `"Estudiante 'EST-1001' registrado correctamente."` y fila `EST-1001` visible en la tabla. |
| **RESULTADO OBTENIDO** | El sistema mostró la confirmación de éxito y listó a `Ana Pérez` (`EST-1001`) en la tabla de padrón registrado. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 5 (`screenshots/TC-003/01-modal-registro-estudiante.png`): Modal `+ Registrar estudiante` completado con datos válidos.
- Figura 6 (`screenshots/TC-003/02-listado-estudiante-registrado.png`): Alerta de confirmación y registro visible en la tabla.

---

### TC-004: Estudiante duplicado o datos vacíos (`CP-CN-05`)

La prueba verifica que el sistema rechace tanto el registro de un código de estudiante ya existente como el envío con nombre completo vacío, manteniendo íntegra la base de datos.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-004 (`CP-CN-05` / ReqView `CP-7`) |
| **DESCRIPCIÓN** | Rechazo de alta por código de estudiante duplicado (Caso A) y por nombre completo vacío (Caso B) (`RF01`, `RD-07`). |
| **PRECONDICIONES** | Sesión iniciada; estudiante `EST-1001` ya existe en H2. |
| **DATOS DE ENTRADA** | **Caso A**: `codigoEstudiante = "EST-1001"`, `nombreCompleto = "Ana Duplicada"`. **Caso B**: `codigoEstudiante = "EST-1004"`, `nombreCompleto = ""`. |
| **PASOS A SEGUIR** | 1. Abrir modal `+ Registrar estudiante` en `/estudiantes`. 2. Enviar datos del Caso A y verificar modal reabierto con error. 3. Reemplazar por datos del Caso B y pulsar `Guardar estudiante`. |
| **RESULTADO ESPERADO** | Rechazo de ambos envíos con reapertura automática del modal, mensajes claros de error y ausencia de `EST-1004` en la tabla. |
| **RESULTADO OBTENIDO** | Caso A mostró `"Ya existe un estudiante registrado con el código 'EST-1001'."`; Caso B mostró `"El nombre completo es obligatorio."` y `EST-1004` no fue insertado. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 7 (`screenshots/TC-004/01-error-codigo-duplicado.png`): Error de unicidad en modal reabierto (Caso A).
- Figura 8 (`screenshots/TC-004/02-error-nombre-vacio.png`): Error por nombre vacío en modal reabierto (Caso B).

---

### TC-005: Registro de casillero (`CP-CN-06`)

La prueba verifica el registro de un casillero nuevo desde el modal de `/casilleros`, comprobando que se inicialice con estado `DISPONIBLE`.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-005 (`CP-CN-06` / ReqView `CP-8`) |
| **DESCRIPCIÓN** | Registro de casillero válido con código único y estado inicial `DISPONIBLE` (`RF04`, `CU-02`). |
| **PRECONDICIONES** | Sesión iniciada; código `CAS-A01` inexistente en BD. |
| **DATOS DE ENTRADA** | `codigo = "CAS-A01"`, `ubicacion = "Bloque A - Piso 1"`. |
| **PASOS A SEGUIR** | 1. Ir a `/casilleros`. 2. Pulsar `+ Registrar casillero`. 3. Ingresar código y ubicación. 4. Pulsar `Guardar casillero`. |
| **RESULTADO ESPERADO** | Mensaje `"Casillero 'CAS-A01' registrado con estado DISPONIBLE."` y nueva fila en el inventario con etiqueta `DISPONIBLE`. |
| **RESULTADO OBTENIDO** | Casillero `CAS-A01` persistido y visible en el inventario con estado `DISPONIBLE`. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 9 (`screenshots/TC-005/01-modal-registro-casillero.png`): Modal `+ Registrar casillero` completado.
- Figura 10 (`screenshots/TC-005/02-listado-casillero-disponible.png`): Confirmación y fila `CAS-A01` en estado `DISPONIBLE`.

---

### TC-006: Asignación de casillero disponible (`CP-CN-08`)

La prueba comprueba la formalización de un alquiler asignando un casillero disponible a un estudiante con un importe pactado exacto en `BOB`.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-006 (`CP-CN-08` / ReqView `CP-10`) |
| **DESCRIPCIÓN** | Creación de alquiler `ACTIVO` y transición atómica del casillero a `OCUPADO` (`RF05`, `RNF01`, `CU-03`). |
| **PRECONDICIONES** | Sesión iniciada; estudiante `EST-1001` registrado; casillero `CAS-A01` en estado `DISPONIBLE`. |
| **DATOS DE ENTRADA** | `estudiante = "EST-1001 — Ana Pérez"`, `casillero = "CAS-A01 (Bloque A - Piso 1)"`, `importePactado = "100.00"`. |
| **PASOS A SEGUIR** | 1. Ir a `/alquileres`. 2. Pulsar `+ Asignar casillero`. 3. Seleccionar estudiante, casillero disponible e importe `100.00`. 4. Pulsar `Formalizar alquiler`. |
| **RESULTADO ESPERADO** | Alquiler `ACTIVO` registrado con deuda `100.00 BOB` y casillero `CAS-A01` retirado del selector de disponibles (`OCUPADO`). |
| **RESULTADO OBTENIDO** | Se mostró `"Estudiante 'EST-1001' asignado al casillero 'CAS-A01' por 100.00 BOB."`, fila activa creada y `CAS-A01` dejó de aparecer como disponible. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 11 (`screenshots/TC-006/01-modal-asignacion-casillero.png`): Modal `+ Asignar casillero` completado.
- Figura 12 (`screenshots/TC-006/02-alquiler-activo-creado.png`): Confirmación y registro `ACTIVO` en el listado.

---

### TC-007: Rechazo de asignación de casillero ocupado o importe inválido (`CP-CN-09`)

La prueba verifica las reglas de exclusividad y validez monetaria de la asignación rechazando un intento concurrente sobre `CAS-A01` ocupado (Caso A) y un importe igual a `0.00` sobre `CAS-A02` disponible (Caso B).

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-007 (`CP-CN-09` / ReqView `CP-11`) |
| **DESCRIPCIÓN** | Rechazo de asignación sobre casillero `OCUPADO` (Caso A) y con importe pactado `<= 0.00 BOB` (Caso B) (`RF05`, `RD-01`, `RD-02`). |
| **PRECONDICIONES** | Sesión iniciada; `CAS-A01` ocupado tras TC-006 (una segunda pestaña cargó el formulario previo); `CAS-A02` disponible. |
| **DATOS DE ENTRADA** | **Caso A**: `estudiante = "EST-1002"`, `casillero = "CAS-A01"` (ya ocupado), `importePactado = "50.00"`. **Caso B**: `estudiante = "EST-1001"`, `casillero = "CAS-A02"`, `importePactado = "0.00"`. |
| **PASOS A SEGUIR** | 1. En pestaña secundaria que cargó `CAS-A01` antes de TC-006, enviar asignación de `CAS-A01` por `50.00`. 2. En pestaña principal, intentar asignar `CAS-A02` con `0.00`. |
| **RESULTADO ESPERADO** | Ambas asignaciones rechazadas con mensajes de negocio claros; ningún alquiler duplicado ni cambio en el estado de `CAS-A02`. |
| **RESULTADO OBTENIDO** | Caso A mostró `"El casillero 'CAS-A01' no está disponible para alquiler."`; Caso B mostró `"El importe pactado debe ser mayor a 0.00 BOB."`. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 13 (`screenshots/TC-007/01-error-casillero-ocupado.png`): Rechazo real por casillero ocupado en modal (Caso A).
- Figura 14 (`screenshots/TC-007/02-error-importe-cero.png`): Rechazo por importe `0.00 BOB` en modal (Caso B).

---

### TC-008: Pago parcial con precisión decimal (`CP-CN-10`)

La prueba verifica el registro secuencial de dos pagos parciales exactos (`0.01 BOB` en el límite inferior y `39.99 BOB`), validando la resta decimal exacta sobre un alquiler de `100.00 BOB`.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-008 (`CP-CN-10` / ReqView `CP-12`) |
| **DESCRIPCIÓN** | Pago mínimo límite (`0.01 BOB`) y segundo pago parcial (`39.99 BOB`) con precisión `BigDecimal` (`RF02`, `RNF01`, `RD-02`). |
| **PRECONDICIONES** | Sesión iniciada; alquiler #1 (`EST-1001` / `CAS-A01`) activo con deuda inicial `100.00 BOB`. |
| **DATOS DE ENTRADA** | Pago 1: `monto = "0.01"`, `observacion = "Pago mínimo límite"`. Pago 2: `monto = "39.99"`, `observacion = "Segundo abono parcial"`. |
| **PASOS A SEGUIR** | 1. Ingresar a `/alquileres/1/pagos`. 2. Registrar Pago 1 por `0.01` BOB. 3. Registrar Pago 2 por `39.99` BOB. |
| **RESULTADO ESPERADO** | Ambos pagos acreditados; Total pagado = `40.00 BOB` y Deuda pendiente exacta = `60.00 BOB`. |
| **RESULTADO OBTENIDO** | Confirmaciones `"Deuda restante: 99.99 BOB."` y `"Deuda restante: 60.00 BOB."`; historial con `0.01` y `39.99` y saldo `60.00 BOB`. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 15 (`screenshots/TC-008/01-pago-minimo-001.png`): Modal de pago parcial límite `0.01 BOB`.
- Figura 16 (`screenshots/TC-008/02-resultado-deuda-6000.png`): Panel de pagos tras ambos abonos con deuda exacta de `60.00 BOB`.

---

### TC-009: Rechazo de sobrepago (`CP-CN-13`)

La prueba comprueba que el sistema impida acreditar un pago que supere la deuda pendiente por un centavo (`60.01 BOB` frente a `60.00 BOB`), preservando intacto el saldo.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-009 (`CP-CN-13` / ReqView `CP-15`) |
| **DESCRIPCIÓN** | Rechazo de sobrepago en valor límite `deuda + 0.01 BOB` (`RF02`, `RNF01`, `RD-03`). |
| **PRECONDICIONES** | Sesión iniciada; alquiler #1 con deuda pendiente de `60.00 BOB` tras TC-008. |
| **DATOS DE ENTRADA** | `monto = "60.01"`, `observacion = "Intento sobrepago"`. |
| **PASOS A SEGUIR** | 1. En `/alquileres/1/pagos`, pulsar `+ Registrar pago`. 2. Ingresar `60.01`. 3. Pulsar `Acreditar pago`. |
| **RESULTADO ESPERADO** | Modal reabierto con mensaje de sobrepago; 0 registros nuevos insertados y deuda pendiente intacta en `60.00 BOB`. |
| **RESULTADO OBTENIDO** | Se mostró `"El monto (60.01 BOB) supera la deuda pendiente (60.00 BOB)."` y el saldo continuó en `60.00 BOB` con 2 pagos previos. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 17 (`screenshots/TC-009/01-modal-sobrepago.png`): Modal con monto de sobrepago `60.01 BOB`.
- Figura 18 (`screenshots/TC-009/02-error-sobrepago.png`): Error de sobrepago mostrado sin alterar la deuda pendiente.

---

### TC-010: Consulta de deuda pendiente (`CP-CN-14`)

La prueba valida la exactitud de la consulta de deudas en `/deudas` tanto en vista general (con deuda, saldado y sin alquileres) como en búsqueda individual e inexistente.

| Campo | Detalle |
|---|---|
| **IDENTIFICADOR** | TC-010 (`CP-CN-14` / ReqView `CP-16`) |
| **DESCRIPCIÓN** | Consulta de deuda pendiente general, por código de estudiante y con código inexistente (`RF03`, `RNF01`, `RD-04`). |
| **PRECONDICIONES** | Sesión iniciada; `EST-1001` saldado (`0.00 BOB`), `EST-1002` con alquiler `100.00 BOB` y abonos `25.50 + 14.50` (`60.00 BOB`), `EST-1003` sin alquileres (`0.00 BOB`). |
| **DATOS DE ENTRADA** | Vista general `/deudas`; búsqueda `codigo = "EST-1002"`; búsqueda `codigo = "NO-EXISTE"`. |
| **PASOS A SEGUIR** | 1. Abrir `/deudas` y verificar resumen, cuentas por cobrar y consolidado. 2. Consultar código `EST-1002`. 3. Consultar código `NO-EXISTE`. |
| **RESULTADO ESPERADO** | Vista general muestra `EST-1002 = 60.00`, `EST-1001 = 0.00`, `EST-1003 = 0.00`; búsqueda individual muestra ficha `60.00 BOB`; `NO-EXISTE` muestra alerta informativa. |
| **RESULTADO OBTENIDO** | Totales, estado por alquiler (`CON DEUDA`/`SALDADO`), consolidado (`CON DEUDA`/`AL DÍA`/`SIN ALQUILER`), ficha individual y alerta de no encontrado coincidieron exactamente. |
| **ESTADO** | **Pass** |

**Evidencias de la prueba:**
- Figura 19 (`screenshots/TC-010/01-consulta-general-deudas.png`): Vista general de `/deudas` con resumen financiero y ambas tablas.
- Figura 20 (`screenshots/TC-010/02-consulta-individual-est1002.png`): Ficha consultada de `EST-1002` (`60.00 BOB`).
- Figura 21 (`screenshots/TC-010/03-consulta-inexistente.png`): Alerta para código `NO-EXISTE`.

---

## Casos Complementarios Ejecutados (Sin Eliminar Cobertura Previa)

| ID Original | Descripción | Resultado / Evidencia | Estado |
|---|---|---|---|
| **CP-CN-03** | Rechazo de `POST /estudiantes` sin token CSRF con sesión activa | Respuesta HTTP `403 Forbidden` verificada en `lockercontrol.spec.mjs` | **Pass** |
| **CP-CN-07** | Rechazo de casillero duplicado (`CAS-A01`) | Error de duplicidad en `#modalCasillero` (`lockercontrol.spec.mjs`) | **Pass** |
| **CP-CN-11** | Pago total exacto (`60.00 BOB`) igual a la deuda restante | Saldo `0.00 BOB` y mensaje `"completamente saldado"` (`lockercontrol.spec.mjs`) | **Pass** |
| **CP-CN-12** | Rechazo de pagos `0.00` y `-0.01 BOB` | Error `"mayor a 0.00 BOB"` sin inserciones (`lockercontrol.spec.mjs`) | **Pass** |
| **CP-CN-15** | Persistencia en H2 archivo tras reinicio de Spring Boot | Instancia 2 verificó `EST-1002=60.00`, `EST-1001=0.00`, `EST-1003=0.00` (`persistencia.spec.mjs`) | **Pass** |
| **Comp. Gestión** | Edición, desactivación y reactivación de estudiantes y casilleros (`390×844`) | Flujo completo validado sobre `EST-1001` y `CAS-X01` (`lockercontrol.spec.mjs`, `10-editar-estudiante-mobile.png`) | **Pass** |
| **Comp. D05 y Roles** | Rol `ENCARGADO` finaliza alquiler con saldo (`403` en `/usuarios`) y el casillero vuelve a `DISPONIBLE` | `CAS-A02` pasa a `DISPONIBLE`, deuda `60.00` sigue cobrable y `/usuarios` devuelve HTTP `403` (`11-alquiler-finalizado-con-deuda.png`) | **Pass** |
| **Comp. UI/Seg.** | Alta en `/usuarios`, vista móvil `390×844` sin desbordamiento y logout | Verificado en `lockercontrol.spec.mjs` (`08-deudas-mobile.png`, redirección `/login?logout`) | **Pass** |
