# Diseño Arquitectónico y Base de Datos — LockerControl QSA (Fase II)

- **Diagramas asociados**:
  - Arquitectura: `diagramas/drawio/02-elaboracion/arquitectura-sistema.drawio` (`diagramas/exportados/arquitectura-sistema.svg`)
  - Modelo ER: `diagramas/drawio/02-elaboracion/modelo-entidad-relacion.drawio` (`diagramas/exportados/modelo-entidad-relacion.svg`)
- **Referencias**: `docs/02-elaboracion/01-decision-arquitectonica-y-stack.md`, `reqview/documents/CD.json`.

## 1. Arquitectura monolítica MVC en capas
1. **Presentación (`templates/`, `static/`)**: Thymeleaf + HTML5 + Bootstrap 5 + JavaScript nativo. Renderizado en servidor con patrón Post-Redirect-Get (PRG) y token CSRF embebido en formularios.
2. **Controladores (`com.lockercontrol.controller`)**: `AuthController`, `EstudianteController`, `CasilleroController`, `AlquilerPagoController`. Reciben solicitudes HTTP, ejecutan Jakarta Validation (`@Valid`) y delegan al servicio correspondiente. No hay API REST separada.
3. **Lógica de negocio (`com.lockercontrol.service`)**: `EstudianteService`, `CasilleroService`, `AlquilerService`, **`PagoService`** (*Módulo McCabe 1*) y **`DeudaService`** (*Módulo McCabe 2*). Encapsulan las reglas `RD-01`–`RD-07` y demarcación `@Transactional`.
4. **Persistencia (`com.lockercontrol.model`, `com.lockercontrol.repository`)**: 5 entidades JPA (sin Lombok) y 5 repositorios Spring Data JPA sobre Hibernate + H2 persistente.
5. **Seguridad transversal (`com.lockercontrol.config.SecurityConfig`)**: Spring Security con sesiones HTTP, `formLogin("/login")`, `logout`, CSRF activo y `BCryptPasswordEncoder`.

## 2. Diseño de base de datos (H2 en modo persistente)
- **URL de ejecución normal**: `jdbc:h2:file:./data/lockercontrol;DB_CLOSE_ON_EXIT=TRUE` (persistencia verificable tras reinicio).
- **Consola H2**: `spring.h2.console.enabled=false` en ejecución normal (`RNF02`).
- **Aislamiento en pruebas**: perfil `test` con H2 independiente (`jdbc:h2:mem:lockercontrol_test` o archivo temporal por suite).
- **Respaldo básico**: copia del archivo `data/lockercontrol.mv.db` con la aplicación detenida o comando `SCRIPT TO 'backup.sql'` de H2.

### Tablas normalizadas y restricciones

| Tabla | Clave primaria | Claves foráneas | Restricciones `UNIQUE`, `NOT NULL`, `CHECK` |
|---|---|---|---|
| `usuarios` | `id BIGINT` | — | `username VARCHAR(60) UNIQUE NOT NULL`, `password_hash VARCHAR(100) NOT NULL` (BCrypt), `nombre_completo VARCHAR(120) NOT NULL`, `rol VARCHAR(30) NOT NULL`, `activo BOOLEAN NOT NULL` |
| `estudiantes` | `id BIGINT` | — | `codigo_estudiante VARCHAR(30) UNIQUE NOT NULL`, `nombre_completo VARCHAR(120) NOT NULL`, `correo VARCHAR(120)`, `telefono VARCHAR(30)` |
| `casilleros` | `id BIGINT` | — | `codigo VARCHAR(20) UNIQUE NOT NULL`, `ubicacion VARCHAR(100) NOT NULL`, `estado VARCHAR(20) NOT NULL CHECK (estado IN ('DISPONIBLE','OCUPADO','INACTIVO'))` |
| `alquileres` | `id BIGINT` | `estudiante_id → estudiantes(id)`, `casillero_id → casilleros(id)` | `fecha_inicio DATE NOT NULL`, `fecha_fin DATE NOT NULL`, `importe_pactado DECIMAL(12,2) NOT NULL CHECK (importe_pactado > 0)`, `estado VARCHAR(20) NOT NULL CHECK (estado IN ('ACTIVO','FINALIZADO'))` |
| `pagos` | `id BIGINT` | `alquiler_id → alquileres(id)` | `monto DECIMAL(12,2) NOT NULL CHECK (monto > 0)`, `fecha_pago TIMESTAMP NOT NULL`, `observacion VARCHAR(200)`. Sin `DELETE` físico en aplicación (`RD-06`). |

### Decisiones financieras y de concurrencia (`RNF01`)
- **Precisión monetaria**: `BigDecimal` en Java (`RoundingMode.HALF_UP`, escala 2) y `DECIMAL(12,2)` en H2 — permite importes hasta `9,999,999,999.99 BOB` con exactitud exacta al centavo; **prohibido** `float` y `double`.
- **Deuda calculada (sin tabla `deudas`)**: `deuda = alquiler.importe_pactado - COALESCE(SUM(pagos.monto), 0.00)` garantizando una sola fuente de verdad sin inconsistencias de caché.
- **Control de concurrencia**:
  - `AlquilerService.asignarCasillero`: `@Transactional` verifica que el casillero esté `DISPONIBLE` y no exista alquiler `ACTIVO` (`RD-01`), actualizando estado a `OCUPADO` atómicamente.
  - `PagoService.registrarPago`: `@Transactional` adquiere bloqueo pesimista sobre el alquiler (`LockModeType.PESSIMISTIC_WRITE` en `AlquilerRepository.findByIdForUpdate`), recalcula la deuda vigente con `DeudaService`, rechaza `monto <= 0` o `monto > deuda` (`RD-03`) y persiste el pago inmutable (`RD-06`).
