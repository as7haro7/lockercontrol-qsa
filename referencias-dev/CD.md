# Clases de diseño — LockerControl QSA

Fuente: exportación `CD.docx` (10/12/2026). Se conservan los identificadores nativos y el contenido de las especificaciones; no equivale a aprobación ni a ejecución.

Los genéricos omitidos por la exportación HTML de los repositorios se recuperan del JSON anterior solo cuando coincide el resto del texto.

## CD-E01: Usuario (model) — `CD-1`

Paquete: com.lockercontrol.model.Usuario (@Entity, tabla usuarios). Atributos: id:Long, username:String (UNIQUE, NOT NULL), passwordHash:String (BCrypt, NOT NULL), nombreCompleto:String, rol:String, activo:boolean. Sin Lombok.

## CD-E02: Estudiante (model) — `CD-2`

Paquete: com.lockercontrol.model.Estudiante (@Entity, tabla estudiantes). Atributos: id:Long, codigoEstudiante:String (UNIQUE, NOT NULL), nombreCompleto:String (NOT NULL), correo:String, telefono:String. Sin Lombok.

## CD-E03: Casillero (model) — `CD-3`

Paquete: com.lockercontrol.model.Casillero (@Entity, tabla casilleros). Atributos: id:Long, codigo:String (UNIQUE, NOT NULL), ubicacion:String (NOT NULL), estado:EstadoCasillero (DISPONIBLE, OCUPADO, INACTIVO). Sin Lombok.

## CD-E04: Alquiler (model) — `CD-4`

Paquete: com.lockercontrol.model.Alquiler (@Entity, tabla alquileres). Atributos: id:Long, estudiante:Estudiante (ManyToOne), casillero:Casillero (ManyToOne), fechaInicio:LocalDate, fechaFin:LocalDate, importePactado:BigDecimal (DECIMAL 12,2), estado:EstadoAlquiler (ACTIVO, FINALIZADO). Sin Lombok.

## CD-E05: Pago (model) — `CD-5`

Paquete: com.lockercontrol.model.Pago (@Entity, tabla pagos). Atributos: id:Long, alquiler:Alquiler (ManyToOne), monto:BigDecimal (DECIMAL 12,2, >0), fechaPago:LocalDateTime, observacion:String. Inmutable tras creación. Sin Lombok.

## CD-R01: UsuarioRepository (repository) — `CD-6`

Paquete: com.lockercontrol.repository.UsuarioRepository (extends JpaRepository<Usuario, Long>). Método: findByUsername(String):Optional<Usuario>.

## CD-R02: EstudianteRepository (repository) — `CD-7`

Paquete: com.lockercontrol.repository.EstudianteRepository (extends JpaRepository<Estudiante, Long>). Métodos: existsByCodigoEstudiante(String), findByCodigoEstudiante(String).

## CD-R03: CasilleroRepository (repository) — `CD-8`

Paquete: com.lockercontrol.repository.CasilleroRepository (extends JpaRepository<Casillero, Long>). Métodos: existsByCodigo(String), findByEstado(EstadoCasillero).

## CD-R04: AlquilerRepository (repository) — `CD-9`

Paquete: com.lockercontrol.repository.AlquilerRepository (extends JpaRepository<Alquiler, Long>). Métodos: existsByCasilleroIdAndEstado(Long, EstadoAlquiler), findByEstudianteId(Long), findByIdForUpdate(Long) con bloqueo pesimista.

## CD-R05: PagoRepository (repository) — `CD-10`

Paquete: com.lockercontrol.repository.PagoRepository (extends JpaRepository<Pago, Long>). Métodos: findByAlquilerIdOrderByFechaPagoAsc(Long), sumMontoByAlquilerId(Long):BigDecimal.

## CD-S01: EstudianteService (service) — `CD-11`

Paquete: com.lockercontrol.service.EstudianteService (@Service). Métodos: registrarEstudiante(Estudiante), listarEstudiantes(), buscarPorId(Long). Valida unicidad (RD-07).

## CD-S02: CasilleroService (service) — `CD-12`

Paquete: com.lockercontrol.service.CasilleroService (@Service). Métodos: registrarCasillero(Casillero), listarCasilleros(), listarDisponibles(). Valida código único (RD-07).

## CD-S03: AlquilerService (service) — `CD-13`

Paquete: com.lockercontrol.service.AlquilerService (@Service, @Transactional). Métodos: asignarCasillero(Long estudianteId, Long casilleroId, BigDecimal importe, LocalDate inicio, LocalDate fin). Garantiza exclusividad RD-01 y precisión RD-02.

## CD-S04: PagoService (service — Módulo McCabe 1) — `CD-14`

Paquete: com.lockercontrol.service.PagoService (@Service, @Transactional). Método principal: registrarPago(Long alquilerId, BigDecimal monto, String observacion):Pago. Módulo separado para pruebas de caja blanca y análisis McCabe; bloquea alquiler, delega cálculo de deuda a DeudaService, valida RD-02/RD-03 y persiste pago inmutable (RD-06).

## CD-S05: DeudaService (service — Módulo McCabe 2) — `CD-15`

Paquete: com.lockercontrol.service.DeudaService (@Service, readOnly). Métodos principales: calcularDeudaAlquiler(Long alquilerId):BigDecimal y calcularDeudaEstudiante(Long estudianteId):BigDecimal. Módulo separado para caja blanca y McCabe; aplica RD-04 con BigDecimal.

## CD-W01: AuthController (controller) — `CD-16`

Paquete: com.lockercontrol.controller.AuthController (@Controller). Rutas: GET /login, GET / (panel principal autenticado). Renderiza plantillas Thymeleaf.

## CD-W02: EstudianteController (controller) — `CD-17`

Paquete: com.lockercontrol.controller.EstudianteController (@Controller). Rutas: GET /estudiantes, POST /estudiantes con @Valid (Jakarta Validation).

## CD-W03: CasilleroController (controller) — `CD-18`

Paquete: com.lockercontrol.controller.CasilleroController (@Controller). Rutas: GET /casilleros, POST /casilleros con @Valid.

## CD-W04: AlquilerPagoController (controller) — `CD-19`

Paquete: com.lockercontrol.controller.AlquilerPagoController (@Controller). Rutas: GET/POST /alquileres, POST /alquileres/{id}/pagos, GET /deudas. Conecta vistas Thymeleaf con AlquilerService, PagoService y DeudaService.

## CD-SEC01: SecurityConfig (config) — `CD-20`

Paquete: com.lockercontrol.config.SecurityConfig (@Configuration, @EnableWebSecurity). Configura SecurityFilterChain con sesiones HTTP, formLogin(/login), logout, CSRF activo, PasswordEncoder BCrypt y autorización de rutas.
