# Construcción rápida — orden recomendado

| Incremento | Alcance | Pruebas / salida |
|---|---|---|
| 0 | Inspeccionar repo, dependencias, contraste REQ/CU/CD/CP; scaffold solo si no existe | Wrapper + arranque real |
| 1 | H2, entidades, seguridad, login y layout | RF06/RNF02, CP-CN-01..03, logout |
| 2 | Estudiantes y casilleros (formularios y listados) | RF01/RF04, CP-CN-04..07 |
| 3 | Asignación de alquiler, bloqueo de casillero, datos válidos | RF05, CP-CN-08..09, integración concurrencia |
| 4 | Pago y deuda, BigDecimal, transacciones y bloqueo | RF02/RF03/RNF01, CP-CN-10..14; JUnit de módulos |
| 5 | Persistencia tras reinicio; revisar interfaz y ejecutar batería | CP-CN-15 y todos los casos anteriores |
| 6 | Caja blanca, McCabe, JaCoCo, PMD y evidencias | CP-CB-01/02, grafo y caminos factibles |
| 7 | Trazabilidad, conciliación documental, cierre | Mapeo código/pruebas, auditoría, pendientes |

## Estructura esperada (si no existe ya)
```
app/
  pom.xml
  mvnw / mvnw.cmd / .mvn/wrapper/
  src/main/java/com/lockercontrol/{config,controller,service,model,repository}/
  src/main/resources/{templates,static,application.properties}
  src/test/java/com/lockercontrol/
  src/test/resources/
  tests-e2e/       # package.json, lockfile, playwright.config, specs
```
No crear directorios vacíos salvo que un build los requiera. No añadir API ni dashboard complejo. Para esquema H2 usar mecanismo sencillo reproducible y restricciones reales; nunca `create-drop` en perfil persistente; en tests puede ser apropiado. Documentar cómo arrancar y crear usuario inicial. Un comando de compilación, uno de arranque y uno de tests, comprobados antes de escribir README de aplicación.

## Evidencias
Guardar en `evidence/fase-03/` únicamente los resultados necesarios (ID CP, comando, fecha, esperado, obtenido, estado, ruta de captura/reporte, commit o versión del código). Datos sintéticos; excluir secretos. Generar un resumen de trazabilidad `RF → CU → CA/CD → archivo#método → CP → evidencia`. No confundir cobertura de enlaces con cobertura de ejecución.
