# Clases de análisis — LockerControl QSA

Fuente: exportación `CA.docx` (10/12/2026). Se conservan los identificadores nativos y el contenido de las especificaciones; no equivale a aprobación ni a ejecución.

## CA-B01: <<boundary>> FormularioAutenticacion — `CA-1`

Responsabilidad: Capturar credenciales del encargado, presentar mensajes de acceso y solicitar inicio/cierre de sesión. Independiente de tecnología.

## CA-B02: <<boundary>> VistaEstudiantesYCasilleros — `CA-2`

Responsabilidad: Capturar datos de estudiantes, casilleros y solicitudes de asignación, mostrando confirmaciones y errores de validación.

## CA-B03: <<boundary>> VistaPagosYDeudas — `CA-3`

Responsabilidad: Capturar abonos de alquiler y presentar el detalle actualizado de pagos y deuda pendiente.

## CA-C01: <<control>> GestorAutenticacion — `CA-4`

Responsabilidad: Coordinar verificación de credenciales, control de acceso a operaciones y gestión del ciclo de sesión.

## CA-C02: <<control>> GestorEstudiantesYCasilleros — `CA-5`

Responsabilidad: Coordinar alta y unicidad de estudiantes y casilleros, y formalización exclusiva de alquileres.

## CA-C03: <<control>> GestorRegistroPago — `CA-6`

Responsabilidad: Validar elegibilidad del alquiler y monto del pago (sin sobrepago), registrar el pago y coordinar actualización de saldo.

## CA-C04: <<control>> GestorCalculoDeuda — `CA-7`

Responsabilidad: Calcular la deuda pendiente exacta por alquiler y por estudiante a partir de importes pactados y pagos válidos.

## CA-E01: <<entity>> Usuario — `CA-8`

Responsabilidad: Representar la identidad y credenciales protegidas del personal autorizado del sistema.

## CA-E02: <<entity>> Estudiante — `CA-9`

Responsabilidad: Representar los datos de identificación única y contacto del estudiante.

## CA-E03: <<entity>> Casillero — `CA-10`

Responsabilidad: Representar un casillero físico, su código único, ubicación y estado de disponibilidad.

## CA-E04: <<entity>> Alquiler — `CA-11`

Responsabilidad: Representar el contrato de uso de un casillero por un estudiante, su periodo, estado e importe pactado.

## CA-E05: <<entity>> Pago — `CA-12`

Responsabilidad: Representar un abono monetario inmutable con fecha y monto exacto aplicado a un alquiler.
