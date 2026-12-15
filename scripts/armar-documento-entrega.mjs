// Arma el PDF del documento de la entrega final (docs/entrega-final/13-entrega-final.html).
// Uso:
//   AUTH_ADMIN_EMAIL=… AUTH_ADMIN_PASSWORD=… DEMO_PASSWORD=… node scripts/armar-documento-entrega.mjs <salida.pdf>
// Completa los marcadores {{VARIABLE}} con variables de entorno y lo imprime con Chrome sin ventana.
// Las claves quedan solo en el PDF: por eso se niega a escribirlo dentro del repositorio.
// Sale con 1 si falta una variable, si la salida cae en el repositorio o si el PDF sale vacío.
import { execFileSync } from 'node:child_process';
import { existsSync, mkdtempSync, readFileSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, isAbsolute, join, relative, resolve, sep } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const raiz = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const fuente = join(raiz, 'docs/entrega-final/13-entrega-final.html');
const chrome = process.env.CHROME ?? 'C:/Program Files/Google/Chrome/Application/chrome.exe';

function fallar(mensaje) {
  console.error(mensaje);
  process.exit(1);
}

const escapar = (texto) =>
  texto.replace(/[&<>"]/g, (c) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;' })[c]);

if (!process.argv[2]) fallar('Uso: node scripts/armar-documento-entrega.mjs <salida.pdf>');
const salida = resolve(process.argv[2]);
// En una worktree, el repositorio principal la contiene: se revisan los dos.
const comun = execFileSync('git', ['rev-parse', '--path-format=absolute', '--git-common-dir'], { cwd: raiz })
  .toString().trim();
for (const repo of [raiz, dirname(comun)]) {
  const dentro = relative(repo, salida);
  if (dentro !== '..' && !dentro.startsWith(`..${sep}`) && !isAbsolute(dentro)) {
    fallar('El PDF lleva las claves de las cuentas: guardalo fuera del repositorio.');
  }
}
if (!existsSync(chrome)) fallar(`No encuentro Chrome en ${chrome}; indicá otro con la variable CHROME.`);

const faltan = new Set();
let html = readFileSync(fuente, 'utf8').replace(/\{\{([A-Z_]+)\}\}/g, (_, variable) => {
  if (!process.env[variable]) faltan.add(variable);
  return escapar(process.env[variable] ?? '');
});
if (faltan.size) fallar(`Faltan variables de entorno: ${[...faltan].join(', ')}`);

// La copia se escribe en una carpeta temporal; <base> hace que sus rutas relativas (estilos, letras y
// logo del sitio) se sigan leyendo desde docs/entrega-final/.
html = html.replace('<head>', `<head>\n<base href="${pathToFileURL(dirname(fuente)).href}/">`);
const temporal = mkdtempSync(join(tmpdir(), 'donatrack-documento-'));
try {
  const pagina = join(temporal, 'documento.html');
  writeFileSync(pagina, html);
  execFileSync(chrome, [
    '--headless=new', '--disable-gpu', '--no-first-run', `--user-data-dir=${join(temporal, 'chrome')}`,
    '--no-pdf-header-footer', '--virtual-time-budget=5000', `--print-to-pdf=${salida}`,
    pathToFileURL(pagina).href,
  ], { stdio: 'ignore' });
} finally {
  rmSync(temporal, { recursive: true, force: true });
}

if (!existsSync(salida) || statSync(salida).size === 0) fallar(`El PDF salió vacío: ${salida}`);
console.log(`PDF listo: ${salida}`);
