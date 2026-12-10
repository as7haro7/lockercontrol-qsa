# Casos de prueba — LockerControl QSA

Fuente: exportación `CP.docx` (10/12/2026). Se conservan los identificadores nativos y el contenido de las especificaciones; no equivale a aprobación ni a ejecución.

## 1. Pruebas de Caja Negra — `CP-1`

Casos de prueba funcionales y de seguridad diseñados desde especificaciones (automatización planificada con Playwright en Fase III).

### CP-CN-01: Inicio de sesión válido del encargado — `CP-3`

Requisito: RF06, RNF02.
Técnica: Partición de equivalencia.
Objetivo: Verificar acceso autenticado con credenciales válidas.
Precondiciones: Usuario encargado registrado con hash BCrypt; sin sesión previa.
Datos: usuario válido, contraseña válida.
Procedimiento: 1) Abrir /login. 2) Enviar formulario con credenciales válidas.
Resultado esperado: Sesión HTTP creada, redirección al panel principal y menú operativo visible.
Estado: No ejecutada (Fase II).

### CP-CN-02: Rechazo de credenciales inválidas y acceso sin sesión — `CP-4`

Requisito: RF06, RNF02, RD-05.
Técnica: Partición de equivalencia / Seguridad.
Objetivo: Confirmar denegación ante contraseña incorrecta y bloqueo de rutas protegidas sin sesión.
Precondiciones: Sin sesión activa.
Datos: contraseña errónea; acceso directo a /estudiantes y /deudas.
Procedimiento: 1) Intentar acceder a /estudiantes sin sesión. 2) Enviar contraseña incorrecta en /login.
Resultado esperado: Redirección a /login en ambos casos; mensaje genérico sin exponer detalles internos.
Estado: No ejecutada (Fase II).

### CP-CN-03: Rechazo de petición POST sin token CSRF — `CP-5`

Requisito: RNF02.
Técnica: Seguridad (prueba negativa).
Objetivo: Verificar que Spring Security rechaza envíos POST sin token CSRF válido.
Precondiciones: Sesión autenticada activa.
Datos: POST /estudiantes sin parámetro _csrf.
Procedimiento: 1) Enviar solicitud POST sin token CSRF.
Resultado esperado: Respuesta HTTP 403 Forbidden y ningún registro creado.
Estado: No ejecutada (Fase II).

### CP-CN-04: Registro exitoso de estudiante válido — `CP-6`

Requisito: RF01.
Técnica: Partición de equivalencia.
Objetivo: Verificar alta correcta de un estudiante con identificador único.
Precondiciones: Sesión activa; código EST-1001 inexistente.
Datos: codigoEstudiante='EST-1001', nombreCompleto='Ana Pérez'.
Procedimiento: 1) Abrir /estudiantes. 2) Completar y enviar formulario.
Resultado esperado: Estudiante persistido y visible en el listado.
Estado: No ejecutada (Fase II).

### CP-CN-05: Rechazo de estudiante duplicado o con campos vacíos — `CP-7`

Requisito: RF01, RD-07.
Técnica: Partición de equivalencia y valores límite.
Objetivo: Verificar rechazo por código duplicado o nombre vacío.
Precondiciones: Existe estudiante 'EST-1001'.
Datos: Caso A: codigo='EST-1001'; Caso B: codigo='EST-1002', nombre=''.
Procedimiento: 1) Enviar ambos formularios inválidos.
Resultado esperado: Mensajes de error claros y cantidad de registros sin cambios.
Estado: No ejecutada (Fase II).

### CP-CN-06: Registro exitoso de casillero disponible — `CP-8`

Requisito: RF04.
Técnica: Partición de equivalencia.
Objetivo: Verificar alta de casillero con código único y estado inicial DISPONIBLE.
Precondiciones: Sesión activa; código 'CAS-A01' inexistente.
Datos: codigo='CAS-A01', ubicacion='Bloque A - Piso 1'.
Procedimiento: 1) Abrir /casilleros. 2) Registrar casillero.
Resultado esperado: Casillero creado con estado DISPONIBLE.
Estado: No ejecutada (Fase II).

### CP-CN-07: Rechazo de casillero con código duplicado — `CP-9`

Requisito: RF04, RD-07.
Técnica: Partición de equivalencia.
Objetivo: Impedir duplicación de códigos de casillero.
Precondiciones: Existe casillero 'CAS-A01'.
Datos: codigo='CAS-A01', ubicacion='Bloque B'.
Procedimiento: 1) Intentar registrar código repetido.
Resultado esperado: Error de duplicidad y ningún registro nuevo.
Estado: No ejecutada (Fase II).

### CP-CN-08: Asignación exitosa de casillero disponible a estudiante — `CP-10`

Requisito: RF05, RNF01.
Técnica: Partición de equivalencia.
Objetivo: Crear alquiler activo y cambiar casillero a OCUPADO con importe exacto.
Precondiciones: Estudiante 'EST-1001' registrado; casillero 'CAS-A01' DISPONIBLE.
Datos: estudiante='EST-1001', casillero='CAS-A01', importe='100.00'.
Procedimiento: 1) Registrar asignación en /alquileres.
Resultado esperado: Alquiler ACTIVO creado con deuda inicial 100.00 BOB y casillero en estado OCUPADO.
Estado: No ejecutada (Fase II).

### CP-CN-09: Rechazo de asignación sobre casillero ocupado o importe <= 0 — `CP-11`

Requisito: RF05, RD-01, RD-02.
Técnica: Tabla de decisión y valores límite.
Objetivo: Impedir doble alquiler activo y rechazar importe pactado 0.00 o negativo.
Precondiciones: 'CAS-A01' OCUPADO; 'CAS-A02' DISPONIBLE.
Datos: Caso A: asignar 'CAS-A01' con 50.00; Caso B: asignar 'CAS-A02' con 0.00.
Procedimiento: 1) Enviar ambas solicitudes.
Resultado esperado: Ambas rechazadas sin alterar estados ni crear alquileres.
Estado: No ejecutada (Fase II).

### CP-CN-10: Pago mínimo válido (0.01 BOB) y pago parcial exacto — `CP-12`

Requisito: RF02, RNF01, RD-02.
Técnica: Análisis de valores límite.
Objetivo: Verificar precisión de centavos en límite inferior válido y pago parcial.
Precondiciones: Alquiler activo con deuda 100.00 BOB.
Datos: Pago 1: '0.01'; Pago 2: '39.99'.
Procedimiento: 1) Registrar pago de 0.01. 2) Registrar pago de 39.99.
Resultado esperado: Ambos registrados; deuda resultante exactamente 60.00 BOB.
Estado: No ejecutada (Fase II).

### CP-CN-11: Pago total exacto igual a la deuda pendiente — `CP-13`

Requisito: RF02, RNF01, RD-03.
Técnica: Análisis de valores límite.
Objetivo: Verificar cancelación exacta de saldo en límite superior válido.
Precondiciones: Alquiler activo con deuda 60.00 BOB.
Datos: monto='60.00'.
Procedimiento: 1) Registrar pago por 60.00 BOB.
Resultado esperado: Pago aceptado y deuda pendiente exactamente 0.00 BOB.
Estado: No ejecutada (Fase II).

### CP-CN-12: Rechazo de pago igual a cero o negativo — `CP-14`

Requisito: RF02, RD-03.
Técnica: Análisis de valores límite.
Objetivo: Rechazar montos 0.00 y -0.01 sin efectos secundarios.
Precondiciones: Alquiler activo con deuda 50.00 BOB.
Datos: Caso A: '0.00'; Caso B: '-0.01'.
Procedimiento: 1) Intentar registrar ambos montos.
Resultado esperado: Rechazo con mensaje de validación; 0 pagos insertados y deuda intacta en 50.00 BOB.
Estado: No ejecutada (Fase II).

### CP-CN-13: Rechazo de sobrepago (deuda + 0.01 BOB) — `CP-15`

Requisito: RF02, RNF01, RD-03.
Técnica: Análisis de valores límite.
Objetivo: Impedir pagos superiores al saldo pendiente por un centavo.
Precondiciones: Alquiler activo con deuda 50.00 BOB.
Datos: monto='50.01'.
Procedimiento: 1) Enviar pago de 50.01 BOB.
Resultado esperado: Rechazo por sobrepago; saldo permanece en 50.00 BOB sin registro nuevo.
Estado: No ejecutada (Fase II).

### CP-CN-14: Consulta de deuda pendiente con pagos parciales y sin deuda — `CP-16`

Requisito: RF03, RNF01, RD-04.
Técnica: Tabla de decisión.
Objetivo: Verificar exactitud del cálculo de deuda en distintos escenarios.
Precondiciones: Estudiante A con alquiler 100.00 y pagos 25.50 + 14.50; Estudiante B con alquiler saldado; Estudiante C sin alquileres.
Datos: Consultas sobre A, B y C.
Procedimiento: 1) Consultar deuda para A, B y C en /deudas.
Resultado esperado: A=60.00 BOB, B=0.00 BOB, C=0.00 BOB sin alterar datos.
Estado: No ejecutada (Fase II).

### CP-CN-15: Persistencia en H2 tras reinicio de la aplicación — `CP-17`

Requisito: RNF01.
Técnica: Prueba funcional de fiabilidad/persistencia.
Objetivo: Verificar que estudiantes, casilleros, alquileres y pagos persisten en archivo H2 tras reiniciar Spring Boot.
Precondiciones: Datos creados en BD persistente de prueba.
Datos: Registros previos de estudiante, casillero, alquiler y pago.
Procedimiento: 1) Detener aplicación. 2) Reiniciar aplicación. 3) Iniciar sesión y consultar registros y deuda.
Resultado esperado: Todos los registros y saldos coinciden exactamente con el estado previo al reinicio.
Estado: No ejecutada (Fase II).

## 2. Pruebas de Caja Blanca y McCabe — `CP-2`

Planificación de análisis estructural, caminos básicos y cobertura (JUnit 5, Mockito, JaCoCo y Graphviz sobre código real en Fase III).

### CP-CB-01: Caja blanca y McCabe — Registro de pago (PagoService) — `CP-18`

Módulo obligatorio McCabe 1: PagoService.registrarPago.
Herramientas planificadas (Fase III): JUnit 5, Mockito, JaCoCo (cobertura de instrucciones/ramas y complejidad) y Graphviz (diagrama de flujo + CFG dirigido).
Criterio: Calcular V(G)=E-N+2P sobre el código Java real, contrastar con D+1 y JaCoCo (explicando diferencias código fuente vs bytecode), derivar caminos independientes factibles y ejecutar casos de prueba.
Estado: Planificada (sin V(G) ni ejecución hasta Fase III).

### CP-CB-02: Caja blanca y McCabe — Cálculo de deuda (DeudaService) — `CP-19`

Módulo obligatorio McCabe 2: DeudaService.calcularDeudaAlquiler / calcularDeudaEstudiante.
Herramientas planificadas (Fase III): JUnit 5, Mockito, JaCoCo y Graphviz.
Criterio: Calcular V(G)=E-N+2P sobre el código Java real, contrastar con D+1 y JaCoCo, identificar caminos independientes factibles y ejecutar pruebas unitarias con cobertura de ramas.
Estado: Planificada (sin V(G) ni ejecución hasta Fase III).
