# Requerimientos — LockerControl QSA

Fuente: exportación `REQ.docx` (10/12/2026). Se conservan los identificadores nativos y el contenido de las especificaciones; no equivale a aprobación ni a ejecución.

Lectura rápida: RF01 estudiantes, RF02 pagos, RF03 deuda, RF04 casilleros, RF05 alquiler, RF06 autenticación. RNF01 exactitud financiera, RNF02 seguridad. Leer las reglas RD y `DECISIONES.md` antes de programar.

## RN — Requisitos del Negocio — `REQ-1`

Metas y necesidades organizacionales de alto nivel de LockerControl QSA (separadas de las reglas del dominio RD).

### RN-01: Control del padrón de estudiantes — `REQ-6`

La gestión de casilleros debe mantener un registro único y confiable de los estudiantes que utilizan el servicio. Origen consigna: RF1, RNF2. Estado: Propuesto (Fase I).

### RN-02: Control del inventario y asignación de casilleros — `REQ-7`

La gestión debe controlar los casilleros existentes y su disponibilidad para evitar asignaciones duplicadas. Origen consigna: RF4, RNF1. Estado: Propuesto (Fase I).

### RN-03: Exactitud en cobros y control de deudas — `REQ-8`

La gestión debe registrar los pagos de alquiler y determinar las deudas pendientes con exactitud financiera verificable. Origen consigna: RF2, RF3, RNF1. Estado: Propuesto (Fase I).

### RN-04: Resguardo de la información operativa y financiera — `REQ-9`

La gestión debe restringir el acceso y registro de información de estudiantes, casilleros y pagos únicamente a personal autorizado. Origen consigna: RNF2. Estado: Propuesto (Fase I).

## RU — Requisitos del Usuario — `REQ-2`

Necesidades operativas expresadas desde la perspectiva del usuario del sistema (se completan en Fase II — Elaboración).

### RU-01: Gestionar registro de estudiantes — `REQ-17`

Como encargado, necesito registrar y consultar estudiantes con identificador único para mantener un padrón confiable. Estado: Propuesto (Fase II).

### RU-02: Gestionar registro de casilleros — `REQ-18`

Como encargado, necesito registrar y consultar casilleros con código único y estado de disponibilidad para controlar el inventario. Estado: Propuesto (Fase II).

### RU-03: Asignar casillero en alquiler — `REQ-19`

Como encargado, necesito asignar un casillero disponible a un estudiante registrado con un importe pactado en BOB para formalizar el alquiler. Estado: Propuesto (Fase II).

### RU-04: Registrar pagos de alquiler — `REQ-20`

Como encargado, necesito registrar pagos parciales o totales en BOB sobre un alquiler vigente evitando montos inválidos y sobrepagos. Estado: Propuesto (Fase II).

### RU-05: Consultar deuda pendiente — `REQ-21`

Como encargado, necesito consultar la deuda pendiente exacta de un alquiler o estudiante calculada a partir de los pagos registrados. Estado: Propuesto (Fase II).

### RU-06: Autenticar acceso del encargado — `REQ-22`

Como encargado, necesito iniciar y cerrar sesión con credenciales válidas para proteger la información operativa y financiera. Estado: Propuesto (Fase II).

## RF — Requisitos Funcionales — `REQ-3`

Requisitos funcionales del sistema: RF01–RF04 originales del docente y derivados mínimos aprobados (se completan en Fase II — Elaboración).

### RF01: Registrar estudiante (Original) — `REQ-23`

Tipo: Funcional original del docente. Categoría: Evidente.
Descripción: El sistema debe permitir registrar y consultar estudiantes con identificador único y nombre completo.
Criterios de aceptación: 1) Exige identificador y nombre no vacíos. 2) Rechaza identificadores duplicados (RD-07). 3) Persiste en H2 tras reinicio.

### RF02: Registrar pago (Original) — `REQ-24`

Tipo: Funcional original del docente. Categoría: Evidente.
Descripción: El sistema debe permitir registrar pagos parciales o totales en BOB asociados a un alquiler vigente.
Criterios de aceptación: 1) Valida monto BigDecimal > 0.00 y <= deuda pendiente (RD-02, RD-03). 2) Ejecuta en transacción para prevenir sobrepagos concurrentes. 3) Rechazos no alteran el saldo. 4) Registro inmutable (RD-06).

### RF03: Consultar deuda pendiente (Original) — `REQ-25`

Tipo: Funcional original del docente. Categoría: Evidente.
Descripción: El sistema debe calcular y mostrar la deuda pendiente de un alquiler o estudiante a partir del importe pactado y los pagos válidos.
Criterios de aceptación: 1) Deuda = importe_pactado - suma(pagos) en DECIMAL(12,2)/BigDecimal (RD-04). 2) Devuelve 0.00 BOB cuando está saldado o sin alquileres. 3) Operación de solo lectura.

### RF04: Registrar casillero (Original) — `REQ-26`

Tipo: Funcional original del docente. Categoría: Evidente.
Descripción: El sistema debe permitir registrar y consultar casilleros con código único, ubicación y estado.
Criterios de aceptación: 1) Exige código único no vacío (RD-07). 2) Asigna estado inicial DISPONIBLE. 3) Rechaza códigos duplicados.

### RF05: Asignar casillero a estudiante (Derivado) — `REQ-27`

Tipo: Funcional derivado (justificado como puente indispensable entre RF01/RF04 y RF02/RF03). Categoría: Evidente.
Descripción: El sistema debe permitir crear un alquiler activo asignando un casillero disponible a un estudiante registrado con un importe pactado en BOB.
Criterios de aceptación: 1) Solo admite casilleros DISPONIBLE sin otro alquiler activo (RD-01). 2) Importe pactado > 0.00 con 2 decimales (RD-02). 3) Cambia estado a OCUPADO en la misma transacción.

### RF06: Autenticar usuario (Derivado) — `REQ-28`

Tipo: Funcional derivado (justificado como habilitador operativo de RNF02 y RD-05). Categoría: Evidente.
Descripción: El sistema debe autenticar al encargado mediante sesiones HTTP en Spring Security y permitir cierre de sesión.
Criterios de aceptación: 1) Verifica usuario y contraseña contra hash BCrypt. 2) Protege todas las rutas operativas redirigiendo sin sesión a /login. 3) Aplica protección CSRF en formularios POST.

## RNF — Requisitos No Funcionales — `REQ-4`

Atributos de calidad: RNF1 Exactitud financiera, RNF2 Seguridad de la información y complementarios justificados (se completan en Fase II — Elaboración).

### RNF01: Exactitud financiera (Original) — `REQ-29`

Tipo: No funcional original del docente (ISO 25010: Adecuación funcional / Exactitud y Fiabilidad).
Criterios verificables: 1) 100% de importes y cálculos usan BigDecimal en Java y DECIMAL(12,2) en H2 (cero float/double). 2) Registro de pago y asignación de casillero ejecutados en transacciones ACID que impiden sobrepagos y alquileres duplicados. 3) Persistencia verificable en archivo H2 tras reinicio de la aplicación.

### RNF02: Seguridad de la información (Original) — `REQ-30`

Tipo: No funcional original del docente (ISO 25010: Seguridad).
Criterios verificables: 1) Autenticación obligatoria por sesiones HTTP con Spring Security en rutas protegidas. 2) Contraseñas almacenadas exclusivamente con hash BCrypt (cero texto plano). 3) Protección CSRF activa en formularios POST. 4) Consola administrativa de H2 deshabilitada en ejecución normal.

## RD — Reglas del Dominio — `REQ-5`

Políticas y restricciones operativas del dominio que gobiernan la validez de las operaciones (propuestas sujetas a aprobación en D01–D07).

### RD-01: Exclusividad de alquiler activo — `REQ-10`

Un casillero puede tener como máximo un alquiler activo a la vez. Decisión asociada: D01. Estado: Propuesto (Fase I).

### RD-02: Precisión monetaria exacta — `REQ-11`

Todo importe pactado, pago y saldo se maneja en bolivianos (BOB) con exactitud de dos decimales (centavos exactos). Decisión asociada: D02. Estado: Propuesto (Fase I).

### RD-03: Validez de pagos y prohibición de sobrepago — `REQ-12`

Todo pago debe tener monto estrictamente mayor a cero y no superar el saldo pendiente del alquiler; se permiten pagos parciales y totales. Decisión asociada: D03. Estado: Propuesto (Fase I).

### RD-04: Fórmula de deuda pendiente — `REQ-13`

La deuda pendiente de un alquiler es igual al importe pactado menos la suma de pagos válidos aplicados, siempre mayor o igual a cero. Decisiones asociadas: D02, D03. Estado: Propuesto (Fase I).

### RD-05: Operación exclusiva de personal autorizado — `REQ-14`

Solo un trabajador del negocio debidamente autenticado puede registrar datos, acreditar pagos o consultar saldos. Decisión asociada: D04. Estado: Propuesto (Fase I).

### RD-06: Preservación de registros financieros — `REQ-15`

Los pagos registrados no se eliminan físicamente; cualquier corrección requiere un procedimiento formal aprobado. Decisión asociada: D07. Estado: Propuesto (Fase I).

### RD-07: Unicidad de identificadores clave — `REQ-16`

Cada estudiante y cada código de casillero deben ser únicos en el padrón e inventario. Decisión asociada: D06. Estado: Propuesto (Fase I).
