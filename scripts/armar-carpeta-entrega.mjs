// Arma la carpeta de documentación de la entrega final, lista para subir a Drive.
// Uso: node scripts/armar-carpeta-entrega.mjs <carpeta de salida> [rama de los enlaces]
// Convierte cada Markdown a HTML con la API de GitHub (gh api markdown) y lo imprime a PDF con
// Chrome sin ventana. Manda el texto de los documentos a api.github.com: el repositorio es público.
// Sale con 1 si falta una fuente, si un enlace relativo no existe o si un PDF sale vacío.
import { execFileSync } from 'node:child_process';
import { copyFileSync, existsSync, mkdirSync, readFileSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { tmpdir } from 'node:os';
import { dirname, extname, join, posix, relative, resolve } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';

const raiz = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const [salida, rama = 'ENTREGA_7'] = process.argv.slice(2);
if (!salida) {
  console.error('Uso: node scripts/armar-carpeta-entrega.mjs <carpeta de salida> [rama]');
  process.exit(1);
}
const REPO = 'https://github.com/tsorren/DonaTrack-TP-DDS';
const chrome = process.env.CHROME ?? 'C:/Program Files/Google/Chrome/Application/chrome.exe';
const EF = 'docs/entrega-final';
const DIAG = 'docs/arquitectura/diagramas';
const CONTRATOS = 'docs/arquitectura/contratos';

// [fuente, destino, apaisado]
const documentos = [
  [`${EF}/11-indice-de-la-carpeta.md`, '00-LEEME.pdf'],
  [`${EF}/07-casos-de-uso.md`, '1-casos-de-uso/casos-de-uso.pdf'],
  [`${EF}/09-documentacion-de-la-api.md`, '5-api/documentacion-de-la-api.pdf'],
  ['docs/generated/endpoints-catalog.md', '5-api/catalogo-de-endpoints.pdf', true],
  ['docs/generated/events-catalog.md', '5-api/catalogo-de-mensajes.pdf', true],
  [`${EF}/08-decisiones-de-diseno.md`, '6-decisiones-de-diseno/decisiones-de-diseno.pdf'],
  [`${EF}/10-bocetos-de-interfaz.md`, '7-bocetos/bocetos-de-interfaz.pdf'],
  [`${EF}/04-casos-de-prueba.md`, '8-casos-de-prueba/casos-de-prueba.pdf'],
];

const clases = ['donaciones', 'logistica', 'incentivos', 'notificaciones', 'gateway', 'cliente-liviano', 'auth', 'common-lib'];
const datos = ['donaciones', 'incentivos', 'notificaciones', 'logistica', 'cliente-liviano'];
const copias = [
  [`${EF}/laminas/casos-de-uso-1.png`, '1-casos-de-uso/casos-de-uso-1-visitante-y-donante.png'],
  [`${EF}/laminas/casos-de-uso-2.png`, '1-casos-de-uso/casos-de-uso-2-organizacion-y-administracion.png'],
  ...clases.map((m) => [`${DIAG}/${m}/png/clases-${m}.png`, `2-modelo-de-objetos/clases-${m}.png`]),
  ...datos.map((m) => [`${DIAG}/${m}/png/der-${m}.png`, `3-modelo-de-datos/datos-${m}.png`]),
  [`${DIAG}/sistema/png/componentes-plantuml.png`, '4-componentes-y-despliegue/componentes.png'],
  [`${DIAG}/sistema/png/despliegue.png`, '4-componentes-y-despliegue/despliegue.png'],
  ...['donaciones', 'logistica', 'incentivos', 'notificaciones'].map((s) => [`${CONTRATOS}/openapi-${s}.yaml`, `5-api/openapi-${s}.yaml`]),
  [`${CONTRATOS}/donaciones.graphqls`, '5-api/donaciones.graphqls'],
  ['docs/entregas/1/Justificaciones-de-Decisiones.pdf', '6-decisiones-de-diseno/justificaciones-entrega-1.pdf'],
  ['docs/entregas/1/interfaz/DonaTrack-Bocetos.pdf', '7-bocetos/bocetos-entrega-1.pdf'],
  ['docs/interfaz/guia/guia-y-pantallas.html', '7-bocetos/guia-de-estilo-y-pantallas.html'],
  ['docs/interfaz/identidad/brief-tono-y-comunicacion-v1.0.pdf', '7-bocetos/tono-y-comunicacion.pdf'],
];

const problemas = [];
const TIPOS = { '.png': 'image/png', '.jpg': 'image/jpeg', '.jpeg': 'image/jpeg', '.svg': 'image/svg+xml' };
const ESTILO = `
  body { font: 10.5pt/1.5 'Segoe UI', Arial, sans-serif; color: #1a1a1a; margin: 0; }
  h1 { font-size: 20pt; margin: 0 0 10pt; }
  h2 { font-size: 14pt; margin: 20pt 0 6pt; border-bottom: 1px solid #c8c8c8; padding-bottom: 3pt; }
  h3 { font-size: 11.5pt; margin: 14pt 0 4pt; }
  h1, h2, h3 { break-after: avoid; line-height: 1.25; }
  a { color: #0b57a4; text-decoration: none; }
  blockquote { margin: 8pt 0; padding: 2pt 10pt; border-left: 3px solid #c8c8c8; color: #444; }
  table { border-collapse: collapse; width: 100%; margin: 8pt 0; font-size: 9pt; break-inside: avoid; }
  th, td { border: 1px solid #c8c8c8; padding: 3pt 5pt; text-align: left; vertical-align: top; overflow-wrap: break-word; }
  th { background: #eef1f4; }
  tr { break-inside: avoid; }
  code { font: 88% Consolas, monospace; overflow-wrap: anywhere; }
  pre { background: #f3f4f6; padding: 6pt 8pt; white-space: pre-wrap; }
  /* Una captura más alta que la hoja se corta abajo en vez de achicarse hasta no leerse. */
  img { display: block; width: 100%; max-height: 215mm; object-fit: cover; object-position: top; margin: 6pt 0; border: 1px solid #dcdcdc; }
  p:has(img) { break-inside: avoid; }
  ul, ol { padding-left: 16pt; }`;

// Pasa un enlace relativo del documento a una ruta del repositorio, y anota si no existe.
function enRepo(md, destino) {
  const [ruta, ancla] = destino.split('#');
  const rel = posix.normalize(posix.join(posix.dirname(md), decodeURIComponent(ruta)));
  const existe = !rel.startsWith('..') && existsSync(join(raiz, rel));
  if (!existe) problemas.push(`${md}: no existe ${destino}`);
  return { rel, ancla, existe };
}

function aPdf(md, destino, apaisado) {
  const html = execFileSync('gh', ['api', 'markdown', '-X', 'POST', '-F', `text=@${join(raiz, md)}`], {
    encoding: 'utf8',
    maxBuffer: 64 * 1024 * 1024,
  })
    .replace(/ src="(?!https?:|data:)([^"]+)"/g, (_, src) => {
      const { rel, existe } = enRepo(md, src);
      if (!existe) return ` src="${src}"`;
      return ` src="data:${TIPOS[extname(rel).toLowerCase()]};base64,${readFileSync(join(raiz, rel)).toString('base64')}"`;
    })
    .replace(/ href="(?!https?:|mailto:|#)([^"]+)"/g, (_, href) => {
      const { rel, ancla, existe } = enRepo(md, href);
      const tipo = existe && statSync(join(raiz, rel)).isDirectory() ? 'tree' : 'blob';
      return ` href="${REPO}/${tipo}/${rama}/${encodeURI(rel)}${ancla ? `#${ancla}` : ''}"`;
    });
  const pagina = join(tmpdir(), `carpeta-${destino.replace(/\W/g, '-')}.html`);
  // Apaisado es para los catálogos: rutas largas en cada celda, que hay que poder cortar.
  const hoja = `@page { size: A4${apaisado ? ' landscape' : ''}; margin: 16mm; }${ESTILO}${apaisado ? ' th, td { overflow-wrap: anywhere; }' : ''}`;
  writeFileSync(pagina, `<!doctype html><html lang="es"><meta charset="utf-8"><style>${hoja}</style><body>${html}</body></html>`);
  const pdf = join(salida, destino);
  // Sin borrar el de una corrida anterior, un Chrome que falla deja pasar el PDF viejo como bueno.
  rmSync(pdf, { force: true });
  execFileSync(
    chrome,
    ['--headless=new', '--disable-gpu', '--no-first-run', `--user-data-dir=${join(tmpdir(), 'carpeta-chrome')}`, '--no-pdf-header-footer', `--print-to-pdf=${pdf}`, pathToFileURL(pagina).href],
    { stdio: 'ignore' },
  );
  if (!existsSync(pdf) || !readFileSync(pdf).subarray(0, 4).equals(Buffer.from('%PDF'))) problemas.push(`${destino}: el PDF no se generó`);
}

for (const [fuente, destino, apaisado] of [...documentos, ...copias]) {
  if (!existsSync(join(raiz, fuente))) {
    problemas.push(`falta la fuente ${fuente}`);
    continue;
  }
  mkdirSync(dirname(join(salida, destino)), { recursive: true });
  if (fuente.endsWith('.md')) aPdf(fuente, destino, apaisado);
  else copyFileSync(join(raiz, fuente), join(salida, destino));
  const archivo = join(salida, destino);
  const kb = existsSync(archivo) ? Math.ceil(statSync(archivo).size / 1024) : 0;
  if (kb === 0) problemas.push(`${destino}: vacío`);
  console.log(`${String(kb).padStart(6)} KB  ${relative(salida, archivo).replaceAll('\\', '/')}`);
}

if (problemas.length) {
  console.error(`\n${problemas.length} problema(s):\n- ${problemas.join('\n- ')}`);
  process.exit(1);
}
console.log(`\nCarpeta armada en ${resolve(salida)}: ${documentos.length} PDF y ${copias.length} archivos copiados.`);
