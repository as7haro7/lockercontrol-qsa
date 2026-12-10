# Casos de uso — LockerControl QSA

Fuente: exportación `CU.docx` (10/12/2026). Se conservan los identificadores nativos y el contenido de las especificaciones; no equivale a aprobación ni a ejecución.

## CU-01: Registrar estudiante — `CU-1`

Objetivo: Incorporar un estudiante único en el sistema.
Actor principal: Encargado de Casilleros (autenticado).
Prioridad: Alta.
Precondiciones: El encargado tiene sesión activa.
Flujo principal: 1) El encargado accede al formulario de registro de estudiante. 2) Ingresa nombre completo e identificador único (RU/CI sintético). 3) El sistema valida obligatoriedad y unicidad (RD-07). 4) El sistema persiste el estudiante y muestra confirmación.
Flujos alternativos: FA-01 Datos incompletos: muestra error de validación sin persistir. FA-02 Identificador duplicado: rechaza registro sin duplicar.
Postcondiciones: El estudiante queda almacenado y disponible para asignación de casillero.

## CU-02: Registrar casillero — `CU-2`

Objetivo: Dar de alta un casillero en el inventario con estado inicial DISPONIBLE.
Actor principal: Encargado de Casilleros (autenticado).
Prioridad: Alta.
Precondiciones: El encargado tiene sesión activa.
Flujo principal: 1) El encargado accede al formulario de casilleros. 2) Ingresa código único y ubicación. 3) El sistema valida obligatoriedad y unicidad del código (RD-07). 4) El sistema persiste el casillero con estado DISPONIBLE y confirma.
Flujos alternativos: FA-01 Código duplicado o vacío: rechaza el alta sin alterar el inventario.
Postcondiciones: Casillero registrado y habilitado para asignación.

## CU-03: Asignar casillero a estudiante — `CU-3`

Objetivo: Formalizar un alquiler activo vinculando un estudiante registrado y un casillero disponible con importe pactado en BOB.
Actor principal: Encargado de Casilleros (autenticado).
Prioridad: Alta.
Precondiciones: Sesión activa; existe al menos un estudiante registrado y un casillero en estado DISPONIBLE.
Flujo principal: 1) El encargado selecciona estudiante, casillero disponible, periodo e importe pactado en BOB. 2) El sistema valida disponibilidad exclusiva (RD-01) e importe > 0.00 con escala de 2 decimales (RD-02). 3) En una transacción, crea el alquiler activo y actualiza el casillero a OCUPADO. 4) Muestra confirmación y saldo inicial.
Flujos alternativos: FA-01 Casillero ocupado o con alquiler activo: rechaza sin modificar estado. FA-02 Importe <= 0.00 o formato inválido: rechaza registro.
Postcondiciones: Alquiler activo único registrado y casillero en estado OCUPADO.

## CU-04: Registrar pago de alquiler — `CU-4`

Objetivo: Acreditar un pago parcial o total en BOB sobre un alquiler vigente actualizando su saldo exacto.
Actor principal: Encargado de Casilleros (autenticado).
Prioridad: Crítica (Módulo McCabe 1).
Precondiciones: Sesión activa; existe un alquiler vigente con deuda pendiente > 0.00.
Flujo principal: 1) El encargado selecciona el alquiler vigente e ingresa el monto en BOB. 2) Dentro de una transacción, el sistema obtiene la deuda pendiente actual y valida monto > 0.00 y monto <= deuda (RD-02, RD-03). 3) Registra el pago inmutable (RD-06) con fecha/hora. 4) Recalcula y muestra el saldo restante.
Flujos alternativos: FA-01 Monto <= 0.00: rechaza sin efecto. FA-02 Monto > deuda pendiente (sobrepago) o alquiler saldado: rechaza sin efecto. FA-03 Concurrencia: la transacción bloquea y revalida saldo impidiendo sobrepago.
Postcondiciones: Pago persistido de forma inmutable y deuda disminuida exactamente en el monto pagado.

## CU-05: Consultar deuda pendiente — `CU-5`

Objetivo: Mostrar el detalle exacto del importe pactado, pagos aplicados y deuda pendiente por alquiler o estudiante.
Actor principal: Encargado de Casilleros (autenticado).
Prioridad: Crítica (Módulo McCabe 2).
Precondiciones: Sesión activa.
Flujo principal: 1) El encargado busca por estudiante o selecciona un alquiler. 2) El sistema calcula la deuda como importe_pactado - suma(pagos) en BigDecimal (RD-04). 3) Muestra importe pactado, total pagado y saldo pendiente exacto en BOB.
Flujos alternativos: FA-01 Estudiante sin alquileres o con alquileres saldados: informa deuda 0.00 BOB. FA-02 Identificador no encontrado: informa ausencia sin error de sistema.
Postcondiciones: Consulta informada sin modificar registros financieros.

## CU-06: Autenticar usuario — `CU-6`

Objetivo: Verificar identidad del encargado mediante sesión HTTP segura y permitir cierre de sesión.
Actor principal: Encargado de Casilleros.
Prioridad: Alta.
Precondiciones: Existe al menos un usuario encargado registrado con contraseña hasheada (BCrypt).
Flujo principal: 1) El encargado accede a /login e ingresa usuario y contraseña. 2) Spring Security verifica credenciales contra hash BCrypt. 3) Crea sesión HTTP válida con protección CSRF y redirige al panel principal. 4) Al cerrar sesión invalida la sesión HTTP.
Flujos alternativos: FA-01 Credenciales inválidas: rechaza acceso con mensaje genérico sin revelar detalle. FA-02 Acceso directo a ruta protegida sin sesión: redirige a /login.
Postcondiciones: Sesión autenticada activa o invalidada tras cierre de sesión.
