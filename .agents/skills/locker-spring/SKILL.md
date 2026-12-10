---
name: locker-spring
description: Implementa incrementos Java 21 Spring Boot MVC Thymeleaf H2 de LockerControl, incluyendo persistencia, seguridad y reglas de pago. Usar al escribir código de aplicación, no al auditar UML.
---
# Construcción Spring
1. Lee `requerimientos.md`, `DECISIONES.md` y las fichas de CU/CD pertinentes. Identifica los IDs antes de programar. Reutiliza clases y métodos ya existentes.
2. Controladores MVC delgados, formularios validados, servicios transaccionales, repositorios JPA. Evita DTO/clases/interfaces innecesarios; usa formularios específicos donde prevengan mass assignment. No exponer binding de id, rol, hash o estado no editable.
3. H2 persistente por defecto; H2 de test aislado. Restricciones UNIQUE, NOT NULL, FK y CHECK pertinentes. Bloqueo pesimista en casillero para asignación y alquiler para pago antes de comprobar saldo. Transacción única. Prueba concurrencia con dos transacciones reales y BD independiente. No bloquear solo en memoria.
4. Dinero: BigDecimal, compareTo, escala exacta y rango DECIMAL(12,2); rechazo de centavos fraccionarios según default provisional. Suma vacía = 0.00. No ocultar saldos negativos por inconsistencias con clamp; detectar violación. No modificar pagos registrados.
5. Spring Security con sesión, BCrypt, CSRF, login/logout, rutas protegidas. Bootstrap local, PRG, validación servidor y mensajes claros. Nunca desactivar controles para facilitar tests.
6. Ejecuta Maven Wrapper tras cada incremento y tests relevantes; registra resultados en progress.md. Si hay contradicción de política, no inventar: aislar esa tarea.
