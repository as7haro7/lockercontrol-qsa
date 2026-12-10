import { chromium } from 'playwright';
import { expect } from '@playwright/test';

const baseURL = process.env.DEMO_URL ?? 'http://127.0.0.1:8080';
const url = new URL(baseURL);
if (!['localhost', '127.0.0.1', '[::1]'].includes(url.hostname)) {
  throw new Error('La carga de datos de prueba solo está prevista para una instancia local.');
}

if (!process.env.LOCKER_ADMIN_USER || !process.env.LOCKER_ADMIN_PASSWORD) {
  process.loadEnvFile(new URL('../.env', import.meta.url));
}

const estudiantes = new Map([
  ['EST-DEMO-02', ['Mateo Valverde', 'demo.mateo.valverde@umsa.bo']],
  ['EST-DEMO-03', ['Sofía Montaño', 'demo.sofia.montano@umsa.bo']],
  ['EST-DEMO-04', ['Diego Ledezma', 'demo.diego.ledezma@umsa.bo']],
  ['EST-DEMO-07', ['Camila Ugarte', 'demo.camila.ugarte@umsa.bo']],
  ['EST-DEMO-08', ['Joaquín Paredes', 'demo.joaquin.paredes@umsa.bo']],
  ['EST-DEMO-09', ['Renata Soria', 'demo.renata.soria@umsa.bo']],
]);

const casilleros = new Map([
  ['CAS-DEMO-02', 'Bloque Académico A - Planta Baja'],
  ['CAS-DEMO-03', 'Bloque Académico A - Planta Baja'],
  ['CAS-DEMO-04', 'Bloque Académico A - Piso 1'],
  ['CAS-DEMO-07', 'Biblioteca - Planta Baja'],
  ['CAS-DEMO-08', 'Biblioteca - Planta Baja'],
  ['CAS-DEMO-09', 'Biblioteca - Planta Baja'],
  ['CAS-DEMO-10', 'Bloque Académico B - Planta Baja'],
]);

const alquileres = [
  { codigoEst: 'EST-DEMO-02', codigoCas: 'CAS-DEMO-02', pactado: '150.00', pagos: ['50.00', '35.25'], saldo: '64.75' },
  { codigoEst: 'EST-DEMO-03', codigoCas: 'CAS-DEMO-03', pactado: '80.00', pagos: ['80.00'], saldo: '0.00' },
  { codigoEst: 'EST-DEMO-04', codigoCas: 'CAS-DEMO-04', pactado: '100.00', pagos: ['25.00'], saldo: '75.00', finalizado: true },
  { codigoEst: 'EST-DEMO-02', codigoCas: 'CAS-DEMO-07', pactado: '65.50', pagos: [], saldo: '65.50' },
  { codigoEst: 'EST-DEMO-07', codigoCas: 'CAS-DEMO-04', pactado: '55.00', pagos: ['10.00'], saldo: '45.00' },
  { codigoEst: 'EST-DEMO-09', codigoCas: 'CAS-DEMO-10', pactado: '60.00', pagos: ['20.00'], saldo: '40.00' },
];

const browser = await chromium.launch({ executablePath: process.env.CHROMIUM_PATH ?? '/usr/sbin/chromium' });
const page = await browser.newPage({ baseURL, viewport: { width: 1280, height: 800 } });

function fila(tabla, codigo) {
  return page.locator(`${tabla} tbody tr`).filter({
    has: page.getByRole('cell', { name: codigo, exact: true }),
  });
}

async function login(pagina, usuario, clave) {
  await pagina.goto('/login');
  await pagina.getByLabel('Usuario', { exact: true }).fill(usuario);
  await pagina.getByLabel('Contraseña', { exact: true }).fill(clave);
  await pagina.getByRole('button', { name: 'Iniciar sesión' }).click();
}

async function altaEstudiantes() {
  await page.goto('/estudiantes');
  for (const [codigo, [nombre, correo]] of estudiantes) {
    const registro = fila('#tablaEstudiantes', codigo);
    if (await registro.count()) {
      await expect(registro).toContainText(nombre);
      continue;
    }
    await page.getByRole('button', { name: '+ Registrar estudiante', exact: true }).click();
    const modal = page.getByRole('dialog', { name: 'Registrar estudiante', exact: true });
    await modal.getByLabel('Código de estudiante').fill(codigo);
    await modal.getByLabel('Nombre completo').fill(nombre);
    await modal.getByLabel('Correo electrónico').fill(correo);
    await modal.getByRole('button', { name: 'Guardar estudiante' }).click();
    await expect(registro).toContainText(nombre);
  }
}

async function altaCasilleros() {
  await page.goto('/casilleros');
  for (const [codigo, ubicacion] of casilleros) {
    const registro = fila('#tablaCasilleros', codigo);
    if (await registro.count()) {
      await expect(registro).toContainText(ubicacion);
      continue;
    }
    await page.getByRole('button', { name: '+ Registrar casillero', exact: true }).click();
    const modal = page.getByRole('dialog', { name: 'Registrar casillero', exact: true });
    await modal.getByLabel('Código único').fill(codigo);
    await modal.getByLabel('Ubicación').fill(ubicacion);
    await modal.getByRole('button', { name: 'Guardar casillero' }).click();
    await expect(registro).toContainText(ubicacion);
  }
}

async function cargarAlquiler({ codigoEst, codigoCas, pactado, pagos, saldo, finalizado }) {
  const [nombre] = estudiantes.get(codigoEst);
  const ubicacion = casilleros.get(codigoCas);
  const contrato = () => page.locator('#tablaAlquileres tbody tr')
    .filter({ hasText: codigoEst }).filter({ hasText: codigoCas });
  await page.goto('/alquileres');
  if (!(await contrato().count())) {
    await page.getByRole('button', { name: '+ Asignar casillero' }).click();
    const modal = page.getByRole('dialog', { name: 'Asignar casillero' });
    await modal.getByLabel('Estudiante', { exact: true }).selectOption({ label: `${codigoEst} — ${nombre}` });
    await modal.getByLabel('Casillero disponible').selectOption({ label: `${codigoCas} (${ubicacion})` });
    await modal.getByLabel('Inicio', { exact: true }).fill('2026-12-01');
    await modal.getByLabel('Fin', { exact: true }).fill('2027-03-31');
    await modal.getByLabel('Importe pactado (BOB)').fill(pactado);
    await modal.getByRole('button', { name: 'Formalizar alquiler' }).click();
  }
  await expect(contrato()).toHaveCount(1);
  await expect(contrato()).toContainText(pactado);
  await contrato().getByRole('link', { name: 'Pagos', exact: true }).click();

  for (const [i, monto] of pagos.entries()) {
    const nota = `Demo ${codigoEst}/${codigoCas} abono ${i + 1}`;
    if (await page.getByRole('cell', { name: nota, exact: true }).count()) continue;
    await page.getByRole('button', { name: '+ Registrar pago', exact: true }).click();
    const modal = page.getByRole('dialog', { name: /Registrar pago/ });
    await modal.getByLabel('Monto en BOB').fill(monto);
    await modal.getByLabel('Observación').fill(nota);
    await modal.getByRole('button', { name: 'Acreditar pago' }).click();
    await expect(page.getByRole('cell', { name: nota, exact: true })).toBeVisible();
  }

  const finalizar = page.getByRole('button', { name: 'Finalizar alquiler', exact: true });
  if (finalizado && await finalizar.isVisible()) {
    await finalizar.click();
    await page.getByRole('dialog', { name: 'Finalizar alquiler', exact: true })
      .getByRole('button', { name: 'Confirmar finalización' }).click();
  }
  await expect(page.locator('.lc-metric-cell').filter({ hasText: 'Deuda pendiente' })).toContainText(`${saldo} BOB`);
  if (finalizado) await expect(finalizar).toHaveCount(0);
  console.log(`${codigoEst} · ${codigoCas} · ${finalizado ? 'finalizado' : 'activo'} · ${saldo} BOB pendientes`);
}

async function desactivar(tabla, codigo) {
  const registro = fila(tabla, codigo);
  const boton = registro.getByRole('button', { name: 'Desactivar', exact: true });
  if (await boton.isVisible()) await boton.click();
  await expect(registro.getByText('INACTIVO', { exact: true })).toBeVisible();
}

async function cargarUsuarios() {
  const clave = process.env.DEMO_OPERATOR_PASSWORD;
  if (!clave) return;
  const respuesta = await page.goto('/usuarios');
  if (respuesta.status() !== 200) throw new Error('Se necesita un administrador para cargar cuentas de prueba.');
  for (const [usuario, nombre] of [['demo_operador', 'Esteban Duarte'], ['demo_inactivo', 'Paula Rivera']]) {
    const registro = fila('#tablaUsuarios', usuario);
    if (await registro.count()) continue;
    await page.getByRole('button', { name: '+ Nuevo usuario' }).click();
    const modal = page.getByRole('dialog', { name: 'Nuevo usuario' });
    await modal.getByLabel('Usuario', { exact: true }).fill(usuario);
    await modal.getByLabel('Nombre completo').fill(nombre);
    await modal.getByLabel('Rol').selectOption('ENCARGADO');
    await modal.getByLabel('Contraseña inicial').fill(clave);
    await modal.getByRole('button', { name: 'Guardar usuario' }).click();
    await expect(registro).toBeVisible();
  }
  await desactivar('#tablaUsuarios', 'demo_inactivo');
  const otroContexto = await browser.newContext({ baseURL });
  try {
    const operador = await otroContexto.newPage();
    await login(operador, 'demo_operador', clave);
    await expect(operador).toHaveURL(/\/$/);
    const respuestaOperador = await operador.goto('/usuarios');
    expect(respuestaOperador.status()).toBe(403);
  } finally {
    await otroContexto.close();
  }

  const cuentaInactiva = await browser.newPage({ baseURL });
  try {
    await login(cuentaInactiva, 'demo_inactivo', clave);
    await expect(cuentaInactiva).toHaveURL(/\/login\?error$/);
  } finally {
    await cuentaInactiva.close();
  }
  console.log('Usuarios: encargado activo con acceso a Usuarios denegado y cuenta inactiva sin inicio de sesión.');
}

try {
  await login(page, process.env.LOCKER_ADMIN_USER, process.env.LOCKER_ADMIN_PASSWORD);
  await expect(page).toHaveURL(/\/$/);
  await altaEstudiantes();
  await altaCasilleros();
  for (const alquiler of alquileres) await cargarAlquiler(alquiler);
  await page.goto('/estudiantes');
  await desactivar('#tablaEstudiantes', 'EST-DEMO-09');
  await page.goto('/casilleros');
  await desactivar('#tablaCasilleros', 'CAS-DEMO-09');
  await page.goto('/deudas?codigo=EST-DEMO-02');
  await expect(page.getByText('Deuda: 130.25 BOB', { exact: true })).toBeVisible();
  await cargarUsuarios();
  console.log(`Carga verificada en ${baseURL} con 6 estudiantes, 7 casilleros, 6 alquileres y 6 pagos de demostración.`);
} finally {
  await browser.close();
}
