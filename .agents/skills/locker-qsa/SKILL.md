---
name: locker-qsa
description: Diseña y ejecuta pruebas de LockerControl, JUnit, Playwright, integración H2, McCabe, JaCoCo, PMD y evidencia académica. No usar para decidir funcionalidades nuevas.
---
# Pruebas y evidencia
- Fuente: `referencias-dev/CP.md` contiene CP-CN-01..15 y CP-CB-01/02. Cada subcaso cuenta como ejecución separada; mantener ID lógico, no renumerar. Datos sintéticos reproducibles.
- JUnit para lógica y límites; integración Spring/H2 para restricciones, rollback y concurrencia; Playwright sobre aplicación real para comportamiento visible. CSRF puede comprobarse con HTTP real; persistencia requiere reiniciar sobre el mismo archivo de prueba, no usar BD de producción.
- Además de CP originales, cubrir alquiler inexistente/saldado, fracción de centavo, duplicidad concurrente de asignación, sobrepago concurrente, estudiante inexistente, logout y ruta protegida, hash BCrypt y H2 console deshabilitada. Clasificar pruebas según técnica; no inventar casos ejecutados.
- Aislar datos por prueba, fixtures deterministas; verificar ausencia de efectos secundarios en rechazos. En concurrencia usar conexiones/transacciones diferentes, sincronización controlada y comprobación del estado final. No usar sleeps como prueba.
- McCabe sobre `PagoService.registrarPago` y método real de `DeudaService` (por alquiler, explicar si incluye agregación por estudiante). Numerar código, diagrama de flujo, CFG, N/E/P, V(G)=E-N+2P, D+1 cuando proceda, caminos linealmente independientes factibles y casos ejecutados. Contrastar con JaCoCo, explicar bytecode/excepciones y cortocircuitos; nunca ajustar código para obtener un número deseado. Generar Draw.io y DOT como evidencia.
- Ejecutar `./mvnw verify` cuando configurado, pruebas E2E con script npm y reportes JaCoCo/PMD. Guardar comando, resultado esperado/obtenido, evidencia y estado. No afirmar 100% sin medición ni conformidad ISO.
