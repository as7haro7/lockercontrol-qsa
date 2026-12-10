# Decisiones y límites para construir

Stack Java 21 + Spring Boot + Thymeleaf + H2 elegido por el usuario. Las siguientes reglas provienen del proyecto exportado, pero varias conservan estado «Propuesto». Para poder construir sin demoras se ofrecen defaults de prototipo reversibles; no son políticas institucionales confirmadas.

| ID | Criterio de trabajo | Estado |
|---|---|---|
| D01 | Un alquiler activo por casillero; bloquear fila de casillero antes de comprobar disponibilidad y crear alquiler en una transacción. | RD-01, propuesta técnica de implementación |
| D02 | BOB, importe positivo de máximo 10 dígitos enteros y 2 decimales; rechazar fracciones de centavo no representables exactamente, nunca redondear silenciosamente. `setScale(2, UNNECESSARY)` y validación de rango. | RD-02; default provisional que resuelve tensión con HALF_UP de la arquitectura anterior |
| D03 | Pago parcial o total, >0 y <= saldo; sin sobrepagos; saldo no negativo. | RD-03/04, especificado |
| D04 | Solo encargado autenticado; estudiante sin portal. | RD-05, especificado |
| D05 | Finalizar un alquiler mediante una acción explícita libera el casillero en la misma transacción. El saldo y los pagos quedan asociados al contrato original, que sigue admitiendo abonos hasta saldar la deuda. La fecha pactada y el pago total por sí solos no liberan el casillero. | Confirmado por el usuario para esta ampliación |
| D06 | Código estudiantil único (cadena, datos ficticios), código de casillero único; nombre y ubicación obligatorios según CU. No pedir CI real. | RD-07; tipo de identificador institucional pendiente |
| D07 | Pagos inmutables en prototipo: sin editar, eliminar o anular. No equiparar dos pagos de igual monto con un duplicado; PRG evita reenvío al refrescar, no sustituye idempotencia si posteriormente se exige. | RD-06, default provisional; corrección formal pendiente |
| D08 | Ejecutar los 15 CP-CN definidos, todos sus subcasos y pruebas complementarias necesarias. | Mínimo docente no confirmado |
| D09 | ADMIN gestiona cuentas y opera el sistema. ENCARGADO opera los demás módulos. | Confirmado por el usuario para esta ampliación |
| D10 | La desactivación de un estudiante bloquea nuevas asignaciones y conserva contratos y deudas existentes. El estado manual de casilleros alterna entre DISPONIBLE e INACTIVO. La ocupación solo cambia al asignar o finalizar un alquiler. | Criterio de implementación de la ampliación |

No convertir estos defaults en requisitos originales del docente. Si el usuario decide otra política, modificar las especificaciones, pruebas y trazabilidad de forma controlada. Para código que no dependa de D05/D07, continuar; si un conflicto impide una operación crítica, detener solo ese incremento y documentarlo.

## Conciliaciones pendientes
- CA exportado tiene 12 clases; diagrama BCE mejorado contiene 17. Usar CD y CU como base de implementación, no agregar clases Java por el dibujo; conciliar CA y enlaces antes del informe.
- Las matrices/enlaces nativos del último proyecto no se entregaron con los DOCX. Auditar el ReqView actual cuando esté disponible.
- `fechaFin` es parte del modelo original; validar periodo coherente (fin no anterior a inicio, como propuesta técnica) sin introducir vencimiento automático. Confirmar si cambia la política.
- Diagrama ER simplificado no elimina campos del CD; no agregar `casillero_activo_id` como columna extra sin decisión de diseño.
