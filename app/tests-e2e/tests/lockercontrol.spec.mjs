import { test, expect } from '@playwright/test';
import path from 'node:path';
import fs from 'node:fs';

const ADMIN_USER = process.env.LOCKER_ADMIN_USER || 'encargado';
const ADMIN_PASS = process.env.LOCKER_ADMIN_PASSWORD || 'ClaveE2ESintetica#2026';
const SCREENSHOTS_DIR = path.resolve(process.cwd(), '..', '..', 'evidence', 'fase-03', 'screenshots');
const TC_SCREENSHOTS_DIR = path.resolve(process.cwd(), '..', '..', 'evidence', 'fase-03', 'testing', 'screenshots');

fs.mkdirSync(SCREENSHOTS_DIR, { recursive: true });
for (let i = 1; i <= 10; i++) {
  fs.mkdirSync(path.join(TC_SCREENSHOTS_DIR, `TC-${String(i).padStart(3, '0')}`), { recursive: true });
}

function tcShot(tcId, filename) {
  return path.join(TC_SCREENSHOTS_DIR, tcId, filename);
}

async function iniciarSesion(page) {
  await page.goto('/login');
  await page.getByLabel('Usuario').fill(ADMIN_USER);
  await page.getByLabel('Contraseña').fill(ADMIN_PASS);
  await page.getByRole('button', { name: 'Iniciar sesión' }).click();
  await expect(page).toHaveURL(/\/$/);
}

test.describe.serial('Batería E2E LockerControl QSA (CP-CN-01..14 + TC-001..010)', () => {

  test('TC-002 (CP-CN-02): bloqueo de rutas sin sesión y rechazo de credenciales inválidas', async ({ page }) => {
    await page.goto('/estudiantes');
    await expect(page).toHaveURL(/\/login$/);
    await page.screenshot({ path: tcShot('TC-002', '01-redireccion-sin-sesion.png'), fullPage: true, animations: 'disabled' });

    await page.goto('/deudas');
    await expect(page).toHaveURL(/\/login$/);

    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '01-login-desktop.png'), fullPage: true, animations: 'disabled' });

    await page.getByLabel('Usuario').fill(ADMIN_USER);
    await page.getByLabel('Contraseña').fill('ClaveIncorrecta!');
    await page.getByRole('button', { name: 'Iniciar sesión' }).click();
    await expect(page).toHaveURL(/\/login\?error$/);
    await expect(page.getByText('Usuario o contraseña incorrectos.')).toBeVisible();
    await page.screenshot({ path: tcShot('TC-002', '02-error-credenciales.png'), fullPage: true, animations: 'disabled' });
  });

  test('TC-001 (CP-CN-01) y CP-CN-03: inicio de sesión válido, panel operativo y rechazo POST sin CSRF', async ({ page }) => {
    await page.goto('/login');
    await page.getByLabel('Usuario').fill(ADMIN_USER);
    await page.getByLabel('Contraseña').fill(ADMIN_PASS);
    await page.screenshot({ path: tcShot('TC-001', '01-formulario-login.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Iniciar sesión' }).click();
    await expect(page).toHaveURL(/\/$/);

    await expect(page.getByRole('heading', { name: 'Panel de control' })).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Cobranza' })).toBeVisible();
    await expect(page.getByRole('heading', { name: 'Ocupación de casilleros' })).toBeVisible();
    await expect(page.locator('.lc-column-bar')).toHaveCount(0);
    await expect(page.locator('.lc-occupancy-ring')).toHaveClass(/lc-occupancy-empty/);
    await page.getByRole('button', { name: 'Contraer menú lateral' }).click();
    await expect(page.locator('#lcDesktopNav')).toBeHidden();
    const mostrarMenu = page.getByRole('button', { name: 'Mostrar menú lateral' });
    await expect(mostrarMenu).toHaveAttribute('aria-expanded', 'false');
    await mostrarMenu.press('Enter');
    await expect(page.locator('#lcDesktopNav')).toBeVisible();
    await page.screenshot({ path: tcShot('TC-001', '02-panel-autenticado.png'), fullPage: true, animations: 'disabled' });
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '02-panel-desktop.png'), fullPage: true, animations: 'disabled' });

    // CP-CN-03: POST sin token CSRF usando la cookie de sesion del navegador
    const response = await page.request.post('/estudiantes', {
      form: {
        codigoEstudiante: 'EST-CSRF',
        nombreCompleto: 'Sin Token',
      },
    });
    expect(response.status()).toBe(403);
  });

  test('TC-003 (CP-CN-04) y TC-004 (CP-CN-05): registro de estudiante en modal, rechazo duplicado/vacío y filtro', async ({ page }) => {
    await iniciarSesion(page);
    await page.goto('/estudiantes');
    await expect(page.locator('.lc-topbar').getByRole('button', { name: '+ Registrar estudiante' })).toHaveCount(0);
    await expect(page.locator('.lc-main-inner').getByRole('button', { name: '+ Registrar estudiante' })).toBeVisible();

    // TC-003 / CP-CN-04
    await page.getByRole('button', { name: '+ Registrar estudiante' }).click();
    await expect(page.locator('#modalEstudiante')).toBeVisible();
    await page.getByLabel(/Código de estudiante/).fill('EST-1001');
    await page.getByLabel(/Nombre completo/).fill('Ana Pérez');
    await page.getByLabel('Correo electrónico').fill('ana.perez@ejemplo.edu');
    await page.getByLabel('Teléfono').fill('70000001');
    await page.screenshot({ path: tcShot('TC-003', '01-modal-registro-estudiante.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Guardar estudiante' }).click();

    await expect(page.getByText("Estudiante 'EST-1001' registrado correctamente.")).toBeVisible();
    await expect(page.getByRole('cell', { name: 'EST-1001' })).toBeVisible();
    await page.screenshot({ path: tcShot('TC-003', '02-listado-estudiante-registrado.png'), fullPage: true, animations: 'disabled' });

    // Estudiantes adicionales para TC-010 / CP-CN-14
    await page.getByRole('button', { name: '+ Registrar estudiante' }).click();
    await page.getByLabel(/Código de estudiante/).fill('EST-1002');
    await page.getByLabel(/Nombre completo/).fill('Luis Gómez');
    await page.getByRole('button', { name: 'Guardar estudiante' }).click();
    await expect(page.getByRole('cell', { name: 'EST-1002' })).toBeVisible();

    await page.getByRole('button', { name: '+ Registrar estudiante' }).click();
    await page.getByLabel(/Código de estudiante/).fill('EST-1003');
    await page.getByLabel(/Nombre completo/).fill('Marta Quispe');
    await page.getByRole('button', { name: 'Guardar estudiante' }).click();
    await expect(page.getByRole('cell', { name: 'EST-1003' })).toBeVisible();

    // Filtro de tabla funcional
    const filtroEstudiantes = page.getByRole('searchbox', { name: 'Filtrar estudiantes' });
    await filtroEstudiantes.fill('EST-1002');
    await expect(page.locator('#tablaEstudiantes tbody tr:not(.d-none)')).toHaveCount(1);
    await filtroEstudiantes.fill('');
    await expect(page.locator('#tablaEstudiantes tbody tr:not(.d-none)')).toHaveCount(3);

    // TC-004 / CP-CN-05 Caso A: codigo duplicado (el modal reabre automaticamente con error)
    await page.getByRole('button', { name: '+ Registrar estudiante' }).click();
    await page.getByLabel(/Código de estudiante/).fill('EST-1001');
    await page.getByLabel(/Nombre completo/).fill('Ana Duplicada');
    await page.getByRole('button', { name: 'Guardar estudiante' }).click();
    await expect(page.locator('#modalEstudiante')).toBeVisible();
    await expect(page.locator('#modalEstudiante').getByText(/Ya existe un estudiante registrado/)).toBeVisible();
    await page.screenshot({ path: tcShot('TC-004', '01-error-codigo-duplicado.png'), fullPage: true, animations: 'disabled' });

    // TC-004 / CP-CN-05 Caso B: nombre vacio en modal reabierto
    await page.getByLabel(/Código de estudiante/).fill('EST-1004');
    await page.getByLabel(/Nombre completo/).fill('');
    await page.getByRole('button', { name: 'Guardar estudiante' }).click();
    await expect(page.locator('#modalEstudiante')).toBeVisible();
    await expect(page.getByText('El nombre completo es obligatorio.')).toBeVisible();
    await expect(page.getByRole('cell', { name: 'EST-1004' })).toHaveCount(0);
    await page.screenshot({ path: tcShot('TC-004', '02-error-nombre-vacio.png'), fullPage: true, animations: 'disabled' });

    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '03-estudiantes-desktop.png'), fullPage: true, animations: 'disabled' });
  });

  test('TC-005 (CP-CN-06) y CP-CN-07: registro de casillero en modal y rechazo duplicado', async ({ page }) => {
    await iniciarSesion(page);
    await page.goto('/casilleros');

    // TC-005 / CP-CN-06
    await page.getByRole('button', { name: '+ Registrar casillero' }).click();
    await expect(page.locator('#modalCasillero')).toBeVisible();
    await page.getByLabel(/Código único/).fill('CAS-A01');
    await page.getByLabel(/Ubicación/).fill('Bloque A - Piso 1');
    await page.screenshot({ path: tcShot('TC-005', '01-modal-registro-casillero.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Guardar casillero' }).click();
    await expect(page.getByText("Casillero 'CAS-A01' registrado con estado DISPONIBLE.")).toBeVisible();
    await page.screenshot({ path: tcShot('TC-005', '02-listado-casillero-disponible.png'), fullPage: true, animations: 'disabled' });

    await page.getByRole('button', { name: '+ Registrar casillero' }).click();
    await page.getByLabel(/Código único/).fill('CAS-A02');
    await page.getByLabel(/Ubicación/).fill('Bloque A - Piso 2');
    await page.getByRole('button', { name: 'Guardar casillero' }).click();
    await expect(page.getByRole('cell', { name: 'CAS-A02' })).toBeVisible();

    // CP-CN-07
    await page.getByRole('button', { name: '+ Registrar casillero' }).click();
    await page.getByLabel(/Código único/).fill('CAS-A01');
    await page.getByLabel(/Ubicación/).fill('Bloque B');
    await page.getByRole('button', { name: 'Guardar casillero' }).click();
    await expect(page.locator('#modalCasillero')).toBeVisible();
    await expect(page.locator('#modalCasillero').getByText(/Ya existe un casillero registrado/)).toBeVisible();

    await page.getByRole('button', { name: 'Cancelar' }).click();
    await expect(page.locator('#modalCasillero')).toBeHidden();
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '04-casilleros-desktop.png'), fullPage: true, animations: 'disabled' });
  });

  test('TC-006 (CP-CN-08) y TC-007 (CP-CN-09): asignación exitosa, rechazo casillero ocupado e importe <= 0', async ({ page, context }) => {
    await iniciarSesion(page);

    // Segunda pestaña cargada antes de ocupar CAS-A01 para probar rechazo real por casillero ocupado en UI
    const pageSecundaria = await context.newPage();
    await pageSecundaria.goto('/alquileres');
    await pageSecundaria.getByRole('button', { name: '+ Asignar casillero' }).click();
    await pageSecundaria.getByLabel(/Estudiante/).selectOption({ label: 'EST-1002 — Luis Gómez' });
    await pageSecundaria.getByLabel(/Casillero disponible/).selectOption({ label: 'CAS-A01 (Bloque A - Piso 1)' });
    await pageSecundaria.getByLabel(/Importe pactado/).fill('50.00');

    await page.goto('/alquileres');

    // TC-006 / CP-CN-08: asignar CAS-A01 a EST-1001 por 100.00 BOB
    await page.getByRole('button', { name: '+ Asignar casillero' }).click();
    await expect(page.locator('#modalAlquiler')).toBeVisible();
    await page.getByLabel(/Estudiante/).selectOption({ label: 'EST-1001 — Ana Pérez' });
    await page.getByLabel(/Casillero disponible/).selectOption({ label: 'CAS-A01 (Bloque A - Piso 1)' });
    await page.getByLabel(/Importe pactado/).fill('100.00');
    await page.screenshot({ path: tcShot('TC-006', '01-modal-asignacion-casillero.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Formalizar alquiler' }).click();
    await expect(page.getByText(/asignado al casillero 'CAS-A01' por 100.00 BOB/)).toBeVisible();
    await page.screenshot({ path: tcShot('TC-006', '02-alquiler-activo-creado.png'), fullPage: true, animations: 'disabled' });

    // Verificar que CAS-A01 quedo OCUPADO y ya no aparece en el select de disponibles
    await expect(page.locator('#casilleroId option', { hasText: 'CAS-A01' })).toHaveCount(0);
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '05-alquileres-desktop.png'), fullPage: true, animations: 'disabled' });

    // TC-007 / CP-CN-09 Caso A: enviar asignacion en pestaña secundaria sobre CAS-A01 ya ocupado
    await pageSecundaria.getByRole('button', { name: 'Formalizar alquiler' }).click();
    await expect(pageSecundaria.locator('#modalAlquiler')).toBeVisible();
    await expect(pageSecundaria.locator('#modalAlquiler').getByText(/no está disponible/)).toBeVisible();
    await pageSecundaria.screenshot({ path: tcShot('TC-007', '01-error-casillero-ocupado.png'), fullPage: true, animations: 'disabled' });
    await pageSecundaria.close();

    // TC-007 / CP-CN-09 Caso B: asignar CAS-A02 con importe 0.00 BOB
    await page.getByRole('button', { name: '+ Asignar casillero' }).click();
    await page.getByLabel(/Estudiante/).selectOption({ label: 'EST-1001 — Ana Pérez' });
    await page.getByLabel(/Casillero disponible/).selectOption({ label: 'CAS-A02 (Bloque A - Piso 2)' });
    await page.getByLabel(/Importe pactado/).fill('0.00');
    await page.getByRole('button', { name: 'Formalizar alquiler' }).click();
    await expect(page.locator('#modalAlquiler')).toBeVisible();
    await expect(page.locator('#modalAlquiler').getByText(/mayor a 0.00 BOB/)).toBeVisible();
    await page.screenshot({ path: tcShot('TC-007', '02-error-importe-cero.png'), fullPage: true, animations: 'disabled' });
  });

  test('TC-008 (CP-CN-10), TC-009 (CP-CN-13), CP-CN-11 y CP-CN-12: pagos válidos, límites y rechazos', async ({ page }) => {
    await iniciarSesion(page);
    await page.goto('/alquileres');

    // Abrir pagos del primer alquiler (EST-1001 / CAS-A01 / 100.00)
    await page.getByRole('link', { name: 'Pagos' }).first().click();
    await expect(page.getByRole('heading', { name: /Pagos del alquiler/ })).toBeVisible();
    await expect(page.locator('.lc-topbar').getByRole('button', { name: '+ Registrar pago' })).toHaveCount(0);
    await expect(page.locator('.lc-main-inner').getByRole('button', { name: '+ Registrar pago' })).toBeVisible();

    // TC-008 / CP-CN-10: Pago 1 = 0.01 BOB, Pago 2 = 39.99 BOB -> deuda = 60.00 BOB
    await page.getByRole('button', { name: '+ Registrar pago' }).click();
    await expect(page.locator('#modalPago')).toBeVisible();
    await page.getByLabel(/Monto en BOB/).fill('0.01');
    await page.getByLabel('Observación').fill('Pago mínimo límite');
    await page.screenshot({ path: tcShot('TC-008', '01-pago-minimo-001.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByText('Deuda restante: 99.99 BOB.')).toBeVisible();

    await page.getByRole('button', { name: '+ Registrar pago' }).click();
    await page.getByLabel(/Monto en BOB/).fill('39.99');
    await page.getByLabel('Observación').fill('Segundo abono parcial');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByText('Deuda restante: 60.00 BOB.')).toBeVisible();
    await page.screenshot({ path: tcShot('TC-008', '02-resultado-deuda-6000.png'), fullPage: true, animations: 'disabled' });

    // CP-CN-12 antes de saldar: 0.00 y -0.01
    await page.getByRole('button', { name: '+ Registrar pago' }).click();
    await page.getByLabel(/Monto en BOB/).fill('0.00');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.locator('#modalPago')).toBeVisible();
    await expect(page.locator('#modalPago').getByText(/mayor a 0.00 BOB/)).toBeVisible();

    await page.getByLabel(/Monto en BOB/).fill('-0.01');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.locator('#modalPago')).toBeVisible();
    await expect(page.locator('#modalPago').getByText(/mayor a 0.00 BOB/)).toBeVisible();

    // TC-009 / CP-CN-13: sobrepago 60.01 BOB sobre deuda 60.00 BOB
    await page.getByLabel(/Monto en BOB/).fill('60.01');
    await page.getByLabel('Observación').fill('Intento sobrepago');
    await page.screenshot({ path: tcShot('TC-009', '01-modal-sobrepago.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.locator('#modalPago')).toBeVisible();
    await expect(page.locator('#modalPago').getByText(/supera la deuda pendiente/)).toBeVisible();
    await page.screenshot({ path: tcShot('TC-009', '02-error-sobrepago.png'), fullPage: true, animations: 'disabled' });

    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '06-pagos-desktop.png'), fullPage: true, animations: 'disabled' });

    // CP-CN-11: Pago total exacto 60.00 BOB -> deuda = 0.00 BOB
    await page.getByLabel(/Monto en BOB/).fill('60.00');
    await page.getByLabel('Observación').fill('Cancelación total');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByText('Deuda restante: 0.00 BOB.')).toBeVisible();
    await expect(page.getByText(/completamente saldado/)).toBeVisible();
  });

  test('TC-010 (CP-CN-14), usuarios, vista móvil y cierre de sesión', async ({ page }) => {
    await iniciarSesion(page);

    // Asignar CAS-A02 a EST-1002 por 100.00 y abonar 25.50 + 14.50 -> 60.00 BOB
    await page.goto('/alquileres');
    await page.getByRole('button', { name: '+ Asignar casillero' }).click();
    await page.getByLabel(/Estudiante/).selectOption({ label: 'EST-1002 — Luis Gómez' });
    await page.getByLabel(/Casillero disponible/).selectOption({ label: 'CAS-A02 (Bloque A - Piso 2)' });
    await page.getByLabel(/Importe pactado/).fill('100.00');
    await page.getByRole('button', { name: 'Formalizar alquiler' }).click();

    const filaLuis = page.locator('tr', { hasText: 'EST-1002' });
    await filaLuis.getByRole('link', { name: 'Pagos' }).click();

    await page.getByRole('button', { name: '+ Registrar pago' }).click();
    await page.getByLabel(/Monto en BOB/).fill('25.50');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByText('Deuda restante: 74.50 BOB.')).toBeVisible();

    await page.getByRole('button', { name: '+ Registrar pago' }).click();
    await page.getByLabel(/Monto en BOB/).fill('14.50');
    await page.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByText('Deuda restante: 60.00 BOB.')).toBeVisible();

    // TC-010 / CP-CN-14: Consultar /deudas general (A=60.00, B=0.00, C=0.00)
    await page.goto('/deudas');
    await expect(page.locator('tr', { hasText: 'EST-1002' }).first()).toContainText('60.00');
    await expect(page.locator('tr', { hasText: 'EST-1001' }).first()).toContainText('0.00');
    await expect(page.locator('tr', { hasText: 'EST-1003' }).first()).toContainText('0.00');
    await page.screenshot({ path: tcShot('TC-010', '01-consulta-general-deudas.png'), fullPage: true, animations: 'disabled' });
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '07-deudas-desktop.png'), fullPage: true, animations: 'disabled' });

    // TC-010 consulta individual por código EST-1002
    await page.getByLabel(/Consultar estudiante por código/).fill('EST-1002');
    await page.getByRole('button', { name: 'Consultar' }).click();
    await expect(page.getByText('Ficha consultada')).toBeVisible();
    await expect(page.getByText('Deuda: 60.00 BOB')).toBeVisible();
    await page.screenshot({ path: tcShot('TC-010', '02-consulta-individual-est1002.png'), fullPage: true, animations: 'disabled' });

    // TC-010 código inexistente
    await page.getByLabel(/Consultar estudiante por código/).fill('NO-EXISTE');
    await page.getByRole('button', { name: 'Consultar' }).click();
    await expect(page.getByText(/No se encontró ningún estudiante con el código/)).toBeVisible();
    await page.screenshot({ path: tcShot('TC-010', '03-consulta-inexistente.png'), fullPage: true, animations: 'disabled' });

    // Verificar panel actualizado en desktop
    await page.goto('/');
    await expect(page.getByText('60.00 BOB').first()).toBeVisible();
    await expect(page.getByText('140.00 BOB').first()).toBeVisible();
    await expect(page.getByText('70%').first()).toBeVisible();
    await expect(page.getByText('100%').first()).toBeVisible();
    await expect(page.locator('.lc-column-recaudado')).toHaveCSS('--lc-value', '70%');
    await expect(page.locator('.lc-column-pendiente')).toHaveCSS('--lc-value', '30%');
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '09-panel-con-datos-desktop.png'), fullPage: true, animations: 'disabled' });

    // Módulo de administración de usuarios
    await page.goto('/usuarios');
    await page.getByRole('button', { name: '+ Nuevo usuario' }).click();
    await page.locator('#modalUsuario').getByLabel('Usuario', { exact: true }).fill('operador_e2e');
    await page.locator('#modalUsuario').getByLabel('Nombre completo').fill('Carla Méndez');
    await page.locator('#modalUsuario').getByLabel('Contraseña inicial').fill('ClaveE2E#99');
    await page.getByRole('button', { name: 'Guardar usuario' }).click();
    await expect(page.getByText("Usuario 'operador_e2e' registrado correctamente.")).toBeVisible();

    // Vista móvil (390x844) sin desbordamiento horizontal
    await page.setViewportSize({ width: 390, height: 844 });
    await page.goto('/deudas');
    const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
    expect(overflow).toBeFalsy();
    const buscador = await page.getByRole('searchbox', { name: 'Buscar en alquileres' }).boundingBox();
    const filtro = await page.getByRole('combobox', { name: 'Filtrar por saldo' }).boundingBox();
    expect(buscador.y).toBeCloseTo(filtro.y, 0);
    expect(buscador.height).toBeCloseTo(filtro.height, 0);
    await expect(page.locator('#tablaDeudasAlquiler tbody tr').first()).toBeInViewport();
    await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '08-deudas-mobile.png'), fullPage: true, animations: 'disabled' });
    await page.getByRole('button', { name: 'Mostrar menú', exact: true }).click();
    const menuMovil = page.getByRole('dialog', { name: 'LockerControl' });
    await expect(menuMovil).toBeVisible();
    await menuMovil.getByRole('link', { name: 'Inicio', exact: true }).click();
    await expect(page).toHaveURL(/\/$/);

    // Logout desde menu lateral desktop
    await page.setViewportSize({ width: 1280, height: 800 });
    await page.locator('.lc-sidebar').getByRole('button', { name: 'Cerrar sesión' }).click();
    await expect(page).toHaveURL(/\/login\?logout$/);
  });
});

test('Ampliación: editar, desactivar y reactivar estudiantes y casilleros', async ({ page }) => {
  await iniciarSesion(page);
  await page.setViewportSize({ width: 390, height: 844 });
  await page.goto('/estudiantes');
  const estudiante = page.getByRole('row', { name: /EST-1001/ });
  await estudiante.getByRole('link', { name: 'Editar' }).click();
  const editorEstudiante = page.getByRole('dialog', { name: 'Editar estudiante' });
  await editorEstudiante.getByLabel('Nombre completo').fill('Ana Rojas');
  await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '10-editar-estudiante-mobile.png'), animations: 'disabled' });
  await editorEstudiante.getByRole('button', { name: 'Guardar estudiante' }).click();
  await expect(estudiante).toContainText('Ana Rojas');
  await estudiante.getByRole('button', { name: 'Desactivar' }).click();
  await expect(estudiante).toContainText('INACTIVO');
  await estudiante.getByRole('button', { name: 'Reactivar' }).click();
  await expect(estudiante.getByRole('button', { name: 'Desactivar' })).toBeVisible();

  await page.goto('/casilleros');
  await page.getByRole('button', { name: '+ Registrar casillero' }).click();
  const altaCasillero = page.getByRole('dialog', { name: 'Registrar casillero' });
  await altaCasillero.getByLabel('Código', { exact: false }).fill('CAS-X01');
  await altaCasillero.getByLabel('Ubicación').fill('Bloque X');
  await altaCasillero.getByRole('button', { name: 'Guardar casillero' }).click();
  const casillero = page.getByRole('row', { name: /CAS-X01/ });
  await casillero.getByRole('link', { name: 'Editar' }).click();
  const editorCasillero = page.getByRole('dialog', { name: 'Editar casillero' });
  await editorCasillero.getByLabel('Ubicación').fill('Bloque X - Piso 2');
  await editorCasillero.getByRole('button', { name: 'Guardar casillero' }).click();
  await expect(casillero).toContainText('Bloque X - Piso 2');
  await casillero.getByRole('button', { name: 'Desactivar' }).click();
  await expect(casillero).toContainText('INACTIVO');
  await casillero.getByRole('button', { name: 'Reactivar' }).click();
  await expect(casillero).toContainText('DISPONIBLE');
});

test('Ampliación: el encargado finaliza un alquiler con saldo sin administrar cuentas', async ({ page }) => {
  await page.goto('/login');
  await page.getByLabel('Usuario').fill('operador_e2e');
  await page.getByLabel('Contraseña').fill('ClaveE2E#99');
  await page.getByRole('button', { name: 'Iniciar sesión' }).click();
  await expect(page).toHaveURL(/\/$/);
  await expect(page.getByRole('navigation', { name: 'Navegación principal' }).getByRole('link', { name: 'Usuarios' })).toHaveCount(0);
  expect((await page.goto('/usuarios')).status()).toBe(403);

  await page.goto('/alquileres');
  await page.getByRole('row', { name: /EST-1002/ }).getByRole('link', { name: 'Pagos' }).click();
  await page.getByRole('button', { name: 'Finalizar alquiler', exact: true }).click();
  const confirmacion = page.getByRole('dialog', { name: 'Finalizar alquiler' });
  await expect(confirmacion).toContainText('seguirá disponible para cobro');
  await confirmacion.getByRole('button', { name: 'Confirmar finalización' }).click();
  await expect(page.getByText('Alquiler finalizado.', { exact: false }).first()).toBeVisible();
  await expect(page.getByRole('button', { name: '+ Registrar pago' })).toBeVisible();
  await page.screenshot({ path: path.join(SCREENSHOTS_DIR, '11-alquiler-finalizado-con-deuda.png'), animations: 'disabled' });

  await page.goto('/deudas');
  await expect(page.locator('#tablaDeudasAlquiler').getByRole('row', { name: /EST-1002/ })).toContainText('60.00');
  await page.goto('/casilleros');
  await expect(page.getByRole('row', { name: /CAS-A02/ })).toContainText('DISPONIBLE');
});
