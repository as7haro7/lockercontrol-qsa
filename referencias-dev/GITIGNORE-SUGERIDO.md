# Exclusiones a incorporar si no están presentes
No reemplazar .gitignore existente. Revisar rutas del proyecto.
```
app/target/
app/data/
*.mv.db
*.trace.db
.env
.env.*
!.env.example
node_modules/
app/tests-e2e/test-results/
app/tests-e2e/playwright-report/
```
Exportar solo evidencias necesarias a evidence/fase-03/ con datos sintéticos. No ignorar código de pruebas ni lockfiles.
