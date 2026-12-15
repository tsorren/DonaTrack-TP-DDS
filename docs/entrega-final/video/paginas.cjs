#!/usr/bin/env node
// Genera las páginas de escena (paginas/*.html) desde paginas.datos.cjs: `node docs/entrega-final/video/paginas.cjs`.
// El código se copia de los archivos del repositorio en el momento de generar (nunca a mano), y los componentes de las láminas
// se ubican buscando en el SVG el rectángulo que contiene su nombre. Cada elemento que un beat resalta lleva data-beat="<id del
// beat>" (escenas.cjs recuadra todos los que coinciden). Clases y colores: paginas/estilo.css.
"use strict";
const fs = require("fs");
const path = require("path");

const AQUI = __dirname, REPO = path.resolve(AQUI, "../../.."), SALIDA = path.join(AQUI, "paginas");
const spec = require("./paginas.datos.cjs");
const esc = (s) => String(s).replace(/&/g, "&amp;").replace(/</g, "&lt;").replace(/>/g, "&gt;");
const beat = (b) => (b ? ` data-beat="${b}"` : "");

// --- Láminas: el rectángulo más chico que contiene el texto con ese nombre ---
function cajaEnSvg(svg, nombre) {
  const t = [...svg.matchAll(/<text x="([\d.]+)" y="([\d.]+)"[^>]*>([^<]*)<\/text>/g)].find((m) => m[3].trim() === nombre);
  if (!t) throw new Error(`no está «${nombre}» en la lámina`);
  const x = +t[1], y = +t[2];
  const rects = [...svg.matchAll(/<rect x="([\d.]+)" y="([\d.]+)" width="([\d.]+)" height="([\d.]+)"/g)]
    .map((m) => ({ x: +m[1], y: +m[2], w: +m[3], h: +m[4] }))
    .filter((r) => x >= r.x && x <= r.x + r.w && y >= r.y && y <= r.y + r.h && r.w < 1500);
  if (!rects.length) throw new Error(`«${nombre}» no está dentro de ningún rectángulo`);
  return rects.sort((a, b) => a.w * a.h - b.w * b.h)[0];
}
function lamina(l) {
  const svg = fs.readFileSync(path.join(REPO, "docs/entrega-final/laminas", l.svg), "utf8");
  // Un solo recuadro por componente, con todos los beats que lo nombran (dos recuadros encimados se taparían entre sí).
  const porNombre = new Map();
  for (const [b, nombres] of Object.entries(l.objetivos || {})) for (const n of [].concat(nombres)) porNombre.set(n, [...(porNombre.get(n) || []), b]);
  const objetivos = [...porNombre].map(([n, bs]) => {
    const r = cajaEnSvg(svg, n), m = 6;
    return `<span class="objetivo"${beat(bs.join(" "))} style="--x: ${r.x - m}; --y: ${r.y - m}; --w: ${r.w + 2 * m}; --h: ${r.h + 2 * m}"></span>`;
  }).join("\n    ");
  const img = `<img src="../../laminas/${l.svg}" alt="${esc(l.alt || l.svg)}">`;
  if (l.zona) {
    const [x, y, w, h] = l.zona;
    return `<div class="lamina zona" id="lamina" style="--x: ${x}; --y: ${y}; --w: ${w}; --h: ${h}">\n  <div class="svg">\n    ${img}\n    ${objetivos}\n  </div>\n</div>`;
  }
  return `<div class="lamina zona" id="lamina" style="--x: 0; --y: 0; --w: 1920; --h: 1080">\n  <div class="svg">\n    ${img}\n    ${objetivos}\n  </div>\n</div>`;
}

// En las páginas de problema la lámina va en una columna de 700 px: el recorte se lleva a la proporción de esa columna (unos
// 700 × 480) alrededor de los componentes que se nombran (o del recorte pedido, si no nombra ninguno), para que el diagrama use
// todo el alto en vez de quedar como una tira.
const PROPORCION = 1.45;
function zonaParaColumna(l) {
  const svg = fs.readFileSync(path.join(REPO, "docs/entrega-final/laminas", l.svg), "utf8");
  const nombres = Object.values(l.objetivos || {}).flat();
  let [x, y, w, h] = l.zona || [0, 0, 1920, 1080];
  if (nombres.length) {
    const rs = nombres.map((n) => cajaEnSvg(svg, n)), m = 90;
    x = Math.min(...rs.map((r) => r.x)) - m; y = Math.min(...rs.map((r) => r.y)) - m;
    w = Math.max(...rs.map((r) => r.x + r.w)) + m - x; h = Math.max(...rs.map((r) => r.y + r.h)) + m - y;
    // Con un solo componente nombrado, el recorte se cerraba sobre él y se perdía con qué se conecta: al menos 1000 px de ancho.
    if (w < 1000) { x -= (1000 - w) / 2; w = 1000; }
  }
  const proporcion = () => {
    if (w / h > PROPORCION) { const h2 = Math.min(1080, w / PROPORCION); y -= (h2 - h) / 2; h = h2; }
    else { const w2 = Math.min(1920, h * PROPORCION); x -= (w2 - w) / 2; w = w2; }
    x = Math.max(0, Math.min(x, 1920 - w)); y = Math.max(0, Math.min(y, 1080 - h));
  };
  proporcion();
  // Las cajas de componentes que el borde del recorte parte al medio entran enteras (auditoría ciega del 2026-12-14: «Incentiv»,
  // «Notifica»). Una sola pasada: lo que se agrega puede volver a partir otra caja, pero ya del lado de afuera.
  const cajas = [...svg.matchAll(/<rect x="([\d.]+)" y="([\d.]+)" width="([\d.]+)" height="([\d.]+)"/g)]
    .map((m) => ({ x: +m[1], y: +m[2], w: +m[3], h: +m[4] })).filter((r) => r.w > 60 && r.w < 420 && r.h > 30 && r.h < 140);
  const m2 = 16;
  for (const r of cajas) {
    const corta = r.x < x + w && r.x + r.w > x && r.y < y + h && r.y + r.h > y && (r.x < x || r.x + r.w > x + w || r.y < y || r.y + r.h > y + h);
    if (!corta) continue;
    const x2 = Math.min(x, r.x - m2), y2 = Math.min(y, r.y - m2);
    w = Math.max(x + w, r.x + r.w + m2) - x2; h = Math.max(y + h, r.y + r.h + m2) - y2; x = x2; y = y2;
  }
  proporcion();
  // El título del diagrama (hasta y 140) entra entero o no entra: cortado a media altura se leía «espliegue».
  if (y < 140 && (y > 0 || x > 40)) { y = 140; if (y + h > 1080) h = 1080 - y; }
  return { ...l, zona: [x, y, w, h].map(Math.round) };
}

// --- Código: las líneas reales, con un resaltado de sintaxis simple ---
const KW = {
  java: /\b(public|private|protected|static|final|void|class|interface|implements|extends|return|if|else|for|new|int|boolean|null|true|false|throw|try|catch)\b/g,
  sql: /\b(SELECT|FROM|WHERE|NOT|EXISTS|AS|ARRAY|REVOKE|CONNECT|ON|DATABASE|CREATE|OWNER|PUBLIC|INSERT|INTO|VALUES|CONFLICT|DO|NOTHING)\b/g,
  yaml: /^(\s*)([\w-]+)(?=:)/gm,
  bash: /\b(if|then|fi|for|do|done|echo|export)\b/g,
};
function resaltar(linea, lenguaje) {
  // Se separan los comentarios y las cadenas antes de marcar las palabras clave, para no marcar adentro de ellos.
  const com = { java: /\/\/.*$/, sql: /--.*$/, yaml: /#.*$/, bash: /#.*$/ }[lenguaje];
  let resto = linea, coment = "";
  const m = com && resto.match(com);
  if (m && !/["']/.test(resto.slice(0, m.index).replace(/"[^"]*"|'[^']*'/g, ""))) { coment = resto.slice(m.index); resto = resto.slice(0, m.index); }
  const partes = resto.split(/("(?:[^"\\]|\\.)*"|'[^']*')/);
  const html = partes.map((p, i) => {
    if (i % 2) return `<span class="str">${esc(p)}</span>`;
    // Una sola pasada sobre el texto crudo: anotaciones y palabras clave, sin volver a tocar lo ya marcado.
    if (lenguaje === "yaml") {
      const m = p.match(/^(\s*)([\w-]+)(:.*)$/);
      return m ? esc(m[1]) + `<span class="kw">${esc(m[2])}</span>` + esc(m[3]) : esc(p);
    }
    const kw = KW[lenguaje] ? KW[lenguaje].source.slice(3, -3) : "(?!)";
    return p.split(new RegExp(`(@\\w+|\\b(?:${kw})\\b)`)).map((t, j) =>
      j % 2 ? `<span class="${t.startsWith("@") ? "fn" : "kw"}">${esc(t)}</span>` : esc(t)).join("");
  }).join("");
  return html + (coment ? `<span class="com">${esc(coment)}</span>` : "");
}
function editor(e) {
  const lineas = fs.readFileSync(path.join(REPO, e.archivo), "utf8").split(/\r?\n/);
  const lenguaje = e.lenguaje || { ".java": "java", ".sql": "sql", ".yml": "yaml", ".sh": "bash" }[path.extname(e.archivo)];
  // Una marca es un tramo [desde, hasta] o una lista de tramos [[a, b], [c, d]].
  const tramos = (v) => (Array.isArray(v[0]) ? v : [v]);
  const marca = (n) => Object.entries(e.marcas || {}).filter(([, v]) => tramos(v).some(([a, b]) => n >= a && n <= b)).map(([k]) => k).join(" ");
  const filas = [];
  // Las líneas salteadas dejan una fila «⋯» para que el salto de numeración no parezca un error (auditoría ciega, ronda 3).
  const salta = (n) => (e.sinLineas || []).includes(n);
  for (let n = e.desde; n <= e.hasta; n++) if (salta(n)) { if (!salta(n - 1)) filas.push(`    <div class="salto"><i>⋯</i><span></span></div>`); } else filas.push(`    <div id="l-${n}"${beat(marca(n))}><i>${n}</i><span>${resaltar(lineas[n - 1] || "", lenguaje)}</span></div>`);
  const dir = path.dirname(e.archivo).split("/").slice(-3).join(" › ");
  return `<div class="editor"${beat(e.beat)}>\n  <div class="pestana"><span>${esc(path.basename(e.archivo))}</span><span>${esc(dir)}</span></div>\n  <div class="codigo">\n${filas.join("\n")}\n  </div>\n</div>`;
}

// --- Piezas de texto ---
// Solo las láminas a lo ancho se acercan: tarjetas, código y cuadros se leen enteros, y al acercarlos el borde cortaba títulos y
// tarjetas a media palabra (auditoría del 2026-12-14). La página lo dice con data-zoom="no" en <body>.
// Las tarjetas se leen sin acercar: con zoom, las de la columna derecha caen bajo la cámara.
const tarjeta = (clase, titulo, t) => `<div class="tarjeta ${clase}" data-zoom="no"${beat(t.beat === undefined ? clase : t.beat)}><b>${titulo}</b>${esc(t.texto || t)}</div>`;
const chips = (a) => `<div class="atributos">${a.map((x) => `<span class="chip">${esc(x)}</span>`).join("")}</div>`;
const css = `<style>
.dos { position: absolute; display: flex; align-items: center; gap: 36px; width: 1086px; }
.lado { width: 350px; flex: none; display: flex; flex-direction: column; gap: 14px; }
.izq { width: 700px; flex: none; display: flex; flex-direction: column; gap: 14px; }
.izq .lamina { width: 100%; }
/* El borde del recorte se funde: un rótulo partido por el corte («or — Docker Swarm») no se lee como texto roto. */
.izq .lamina::after { content: ""; position: absolute; inset: 0; pointer-events: none; box-shadow: inset 0 0 22px 16px var(--crema-claro); border-radius: inherit; }
.atributos { display: flex; flex-wrap: wrap; gap: 10px; margin-top: 4px; }
.cuerpo { position: absolute; width: 1076px; display: flex; flex-direction: column; gap: 22px; }
.ancho { width: 1302px; }
.fila { display: flex; gap: 16px; align-items: stretch; }
.caja { flex: 1; border-radius: var(--radio); background: var(--crema-claro); border: 2px solid var(--linea); padding: 16px 18px; font-size: 22px; line-height: 1.3; }
.caja b { display: block; font: 800 26px/1.15 var(--titulos); margin-bottom: 6px; }
.grande { font: 800 46px/1 var(--titulos); color: var(--verde); }
.editores { position: absolute; width: 1302px; display: flex; flex-direction: column; gap: 14px; }
.editores > .nota { align-self: flex-start; margin-top: 4px; }
.captura { display: block; width: 100%; border-radius: var(--radio); border: 2px solid var(--linea); }
.terminal .codigo { font-size: 18px; }
.terminal .codigo > div > i { color: var(--hoja); }
</style>`;

// Todas las páginas usan el mismo escenario: el bloque .centrar queda centrado en x 40–1126 (lo que deja libre la cámara a la
// derecha) y en el alto entero. Un bloque más ancho (el código a lo ancho) se centra en la pantalla. Si alguna parte del bloque
// pasa de x 1140, su borde de abajo tiene que terminar antes de y 535: el bloque sube lo necesario (la esquina de la cámara).
const CENTRAR = `<script>
for (const el of document.querySelectorAll(".centrar")) {
  const r = el.getBoundingClientRect(), w = r.width, h = r.height;
  const left = w > 1086 ? (1366 - w) / 2 : 583 - w / 2;
  let top = (672 - h) / 2;
  const anchos = [...el.querySelectorAll(":scope > *, .lado > *")].map((c) => c.getBoundingClientRect()).filter((c) => c.right - r.left + left > 1140);
  const fondo = Math.max(0, ...anchos.map((c) => c.bottom - r.top));
  if (anchos.length && top + fondo > 535) top = Math.max(12, 535 - fondo);
  el.style.left = left + "px"; el.style.top = top + "px";
}
</script>`;

function pagina(p) {
  let cuerpo;
  if (p.tipo === "lamina") {
    cuerpo = `<main style="position:absolute;left:0;top:0;width:1166px;height:672px;padding:22px 0;box-sizing:border-box;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:12px">
  <h1 class="titulo" style="width:1000px">${esc(p.titulo)}</h1>
  <div style="width:1000px">${lamina({ ...p.lamina, zona: p.lamina.zona })}</div>
</main>`;
  } else if (p.tipo === "problema") {
    const izq = (p.html || "") + (p.lamina ? lamina(zonaParaColumna(p.lamina)) : "") + (p.htmlDespues || "");
    cuerpo = `<div class="dos centrar"><div class="izq">${p.rotuloIzq ? `<p class="rotulo">${esc(p.rotuloIzq)}</p>` : ""}${izq}</div>
<div class="lado">
  <p class="rotulo">${esc(p.rotulo)}</p>
  ${(p.tarjetas || [["problema", "El problema", p.problema], ["mitigacion", "Cómo lo mitigamos", p.mitigacion], ["costo", "Qué costo aceptamos", p.costo]])
    .filter((t) => t[2]).map(([c, ti, t]) => tarjeta(c, ti, t)).join("\n  ")}
  ${chips(p.atributos || [])}
</div></div>`;
  } else if (p.tipo === "codigo") {
    cuerpo = `<div class="editores centrar"${p.ancho ? ` style="width:${p.ancho}px"` : ""}>${p.antes || ""}${p.editores.map(editor).join("\n")}${p.despues || ""}${p.nota ? `\n<p class="nota"${beat(p.notaBeat)}>${esc(p.nota)}</p>` : ""}</div>`;
  } else if (p.tipo === "html") {
    cuerpo = p.html;
  } else throw new Error(`tipo ${p.tipo}`);
  return `<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8">
<title>${esc(p.titulo || p.id)}</title>
<link rel="stylesheet" href="estilo.css">
${css}${p.css ? `\n<style>${p.css}</style>` : ""}
</head>
<body${p.sinResalte ? ` data-sin-resalte="${p.sinResalte.join(" ")}"` : ""}${p.tipo === "lamina" ? "" : ' data-zoom="no"'}>
<!-- Generada por paginas.cjs desde paginas.datos.cjs: no se edita a mano. -->
${cuerpo}
${CENTRAR}
</body>
</html>
`;
}

const guion = JSON.parse(fs.readFileSync(path.join(AQUI, "guion.json"), "utf8"));
let errores = 0;
for (const p of spec.paginas) {
  const html = pagina(p);
  fs.writeFileSync(path.join(SALIDA, `${p.id}.html`), html);
  const esc_ = guion.escenas.find((e) => e.pagina === `paginas/${p.id}.html`);
  if (!esc_) { console.error(`ERROR ${p.id}: ninguna escena del guion usa esta página`); errores++; continue; }
  const marcados = new Set([...html.matchAll(/data-beat="([^"]+)"/g)].flatMap((m) => m[1].split(" ")));
  const faltan = esc_.beats.map((b) => b.id).filter((b) => !marcados.has(b) && !(p.sinResalte || []).includes(b));
  if (faltan.length) { console.error(`ERROR ${p.id}: sin elemento para ${faltan.join(", ")}`); errores++; }
  console.log(`PAGINA ${p.id}.html`);
}
const usadas = new Set(spec.paginas.map((p) => `paginas/${p.id}.html`));
for (const e of guion.escenas) if (e.tipo === "pagina" && !usadas.has(e.pagina)) { console.error(`ERROR falta la página de ${e.id}: ${e.pagina}`); errores++; }
process.exit(errores ? 1 : 0);
