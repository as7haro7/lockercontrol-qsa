# LockerControl QSA — Aplicación Web

Prototipo académico administrativo en Java 21, Spring Boot `3.5.16`, Spring MVC, Thymeleaf, Bootstrap 5 local, Spring Security y H2 persistente.

## Requisitos previos
- Java 21 (`./mvnw` incluido en `app/`)
- Node.js / npm y Chromium local para pruebas E2E (`app/tests-e2e/`)

## Compilación
```bash
cd app
./mvnw compile
```

## Arranque con H2 persistente y usuario inicial
Configura `LOCKER_ADMIN_USER` y `LOCKER_ADMIN_PASSWORD` por variables de entorno o en el archivo local `app/.env` excluido de Git. En el arranque se crea una cuenta `ADMIN` si el nombre configurado todavía está disponible. En una base existente que solo tenga cuentas `ENCARGADO`, configura un nombre nuevo y una contraseña para crear el administrador sin cambiar las cuentas previas.

```bash
cd app
./mvnw spring-boot:run
```

También puede ejecutarse el JAR empaquetado:
```bash
cd app
java -jar target/lockercontrol-0.0.1-SNAPSHOT.jar
```

Abrir `http://localhost:8080/login`. La base de datos se guarda en `./data/lockercontrol.mv.db` y la consola H2 permanece deshabilitada (`spring.h2.console.enabled=false`).

`ADMIN` tiene acceso a Usuarios y a los módulos operativos. `ENCARGADO` tiene acceso a los módulos operativos.

## Pruebas unitarias, integración, JaCoCo y PMD
```bash
cd app
./mvnw verify
```
- Reporte JaCoCo: `app/target/site/jacoco/index.html`
- Reporte PMD: `app/target/pmd.xml`

## Pruebas E2E con Playwright (sobre servidor real y BD temporal aislada)
```bash
cd app/tests-e2e
npm install
npm run test:e2e
```

## Datos de demostración

El conjunto `EST-DEMO-*` y `CAS-DEMO-*` incluye 6 estudiantes ficticios con correos de ejemplo `@umsa.bo`, 7 casilleros, 6 alquileres y 6 pagos. Con la aplicación local abierta y las dependencias de Playwright instaladas, carga los casos mediante los formularios de la aplicación.

```bash
cd app
node tests-e2e/cargar-demo.mjs
```

El script usa `http://127.0.0.1:8080` por defecto y lee las credenciales de `app/.env` o del entorno. Puedes indicar otro puerto local con `DEMO_URL`. Con una cuenta `ADMIN` y `DEMO_OPERATOR_PASSWORD` configurado, también crea un encargado activo y otro inactivo.

| Datos | Caso que puedes probar |
|---|---|
| `EST-DEMO-02` | Deuda de 130.25 BOB repartida entre dos alquileres y pagos parciales con centavos. |
| `EST-DEMO-03` | Alquiler activo ya saldado. El casillero sigue ocupado hasta finalizar el alquiler. |
| `EST-DEMO-04` y `CAS-DEMO-04` | Alquiler finalizado con 75.00 BOB pendientes y casillero reasignado. Prueba 75.01 BOB para ver el rechazo de sobrepago. |
| `EST-DEMO-08` y `EST-DEMO-09` | Estudiante sin alquiler y estudiante inactivo que conserva una deuda. |
| `CAS-DEMO-08` y `CAS-DEMO-09` | Casillero disponible e inactivo para probar cambios de estado. |
