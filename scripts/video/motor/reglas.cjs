// Reglas del motor que se prueban sin navegador: voz, cronograma, encuadre y validación del guion. Las usan grabar.cjs,
// camara.cjs y montaje.cjs; las prueba prueba.cjs.
//
// La pantalla manda: cada beat dura exactamente `dur` segundos. La persona lee `dice` en el apuntador mientras el video corre,
// así que `dice` tiene que entrar en `dur` a un ritmo de lectura en voz alta (VOZ, calibrable desde guion.voz).
"use strict";
const fs = require("fs");
const path = require("path");

// --- Banda: la idea clave, corta ---
const BANDA = { PALABRAS: 14, CARACTERES: 85 };
const palabras = (texto) => (texto || "").split(/\s+/).filter((w) => w && !/^[·—–-]$/.test(w)).length;

// --- Voz: segundos que lleva decir `dice` en voz alta ---
// ponytail: ritmo fijo por persona; si alguien lee más lento, se baja guion.voz.palabras_por_seg y se regenera el cronograma.
const VOZ = { PALABRAS_POR_SEG: 2.3, RESPIRO: 0.8 };
const voz = (dice, { palabras_por_seg = VOZ.PALABRAS_POR_SEG, respiro = VOZ.RESPIRO } = {}) =>
  dice ? palabras(dice) / palabras_por_seg + respiro : 0;

// Un beat sin `dur` dura lo que lleva decir su `dice`, redondeado a medio segundo, más `extra` (lo que tarda la acción que
// se ve mientras se habla, o una pausa a propósito); nunca menos de 2,5 s. Se completa al leer el guion.
function completar(guion) {
  for (const e of guion.escenas || []) for (const b of e.beats || []) if (b.dur === undefined) b.dur = Math.max(2.5, Math.ceil(voz(b.dice, guion.voz) * 2) / 2 + (b.extra || 0));
  return guion;
}

// --- Transiciones entre escenas: el fundido pisa el final de la escena anterior ---
const ENTRADAS = { inicio: null, corte: null, fundido: { tipo: "fade", seg: 0.32 }, capitulo: { tipo: "fade", seg: 0.4 }, "a-negro": { tipo: "fadeblack", seg: 0.6 } };
const solape = (entrada) => (ENTRADAS[entrada] ? ENTRADAS[entrada].seg : 0);
const largoEscena = (esc) => (esc.beats || []).reduce((a, b) => a + (b.dur || 0), 0);

// El cronograma de cada tramo, en segundos desde que empieza el tramo (lo que lee el apuntador) y desde que empieza el video.
// Dentro de un tramo, una escena que entra con fundido empieza `solape` segundos antes de que termine la anterior; entre tramos
// también, con la entrada de la primera escena del tramo nuevo.
function cronograma(guion) {
  const tramos = [];
  let fin = 0;
  for (const tr of guion.tramos) {
    const escenas = guion.escenas.filter((e) => e.tramo === tr.id);
    const inicioVideo = tramos.length ? fin - solape(escenas[0] && escenas[0].entrada) : 0;
    let t = 0;
    const es = [], frases = [];
    escenas.forEach((e, k) => {
      const inicio = k ? t - solape(e.entrada) : 0, largo = largoEscena(e);
      es.push({ id: e.id, inicio: +inicio.toFixed(3), largo: +largo.toFixed(3) });
      let b0 = inicio;
      for (const b of e.beats) {
        if (b.dice) frases.push({ inicio: +b0.toFixed(3), dur: b.dur, dice: b.dice, pantalla: b.texto || b.pantalla || "" });
        b0 += b.dur;
      }
      t = inicio + largo;
    });
    const parte = (guion.capitulos.find((c) => c.id === (escenas[0] || {}).capitulo) || {}).titulo || "";
    tramos.push({ id: tr.id, persona: tr.persona, tema: tr.tema, parte, inicio_video: +inicioVideo.toFixed(3), largo: +t.toFixed(3), escenas: es, frases });
    fin = inicioVideo + t;
  }
  return { titulo: guion.titulo, largo: +fin.toFixed(3), palabras_por_seg: (guion.voz || {}).palabras_por_seg || VOZ.PALABRAS_POR_SEG, tramos };
}

// --- Encuadre: escala por el tamaño del objetivo, con margen ---
const ZOOM = { M: 40, S_MAX: 1.8, S_TOPE: 2.0, S_UTIL: 1.25, BORDE: 8, ANILLO: 9 };
// La cámara de quien habla tapa la esquina de abajo a la derecha (280 px a 1080p, a 36 px del borde y 28 de abajo): en
// coordenadas de la app (1366×672 CSS, ×1,40625), lo resaltado no puede caer ahí.
const CAMARA = { x: 1140, y: 549 };
function encuadre(cajas, W, H, { sMax = ZOOM.S_MAX, ancla } = {}) {
  if (sMax > ZOOM.S_TOPE) throw new Error(`encuadre: sMax ${sMax} pasa el tope ${ZOOM.S_TOPE}`);
  const x1 = Math.min(...cajas.map((c) => c.x)), y1 = Math.min(...cajas.map((c) => c.y));
  const x2 = Math.max(...cajas.map((c) => c.x + c.w)), y2 = Math.max(...cajas.map((c) => c.y + c.h));
  const b = ZOOM.BORDE + ZOOM.ANILLO, mi = Math.min(b, x1), md = Math.min(b, W - x2), ma = Math.min(b, y1), mb = Math.min(b, H - y2);
  for (let s = Math.min(sMax, (W - 2 * ZOOM.M) / (x2 - x1), (H - 2 * ZOOM.M) / (y2 - y1)); s >= ZOOM.S_UTIL; s -= 0.05) {
    const ty0 = ancla === "arriba" ? 0 : H / 2 - ((y1 + y2) / 2) * s;
    const z = { s, tx: Math.min(0, Math.max(W - W * s, W / 2 - ((x1 + x2) / 2) * s)), ty: Math.min(0, Math.max(H - H * s, ty0)) };
    const bajoCamara = x2 * s + z.tx > CAMARA.x && y2 * s + z.ty > CAMARA.y;
    if (!bajoCamara && x1 * s + z.tx >= mi && x2 * s + z.tx <= W - md && y1 * s + z.ty >= ma && y2 * s + z.ty <= H - mb) return z;
  }
  return null;
}
const dentro = (cajas, W, H, margen = 2) => cajas.every((c) => c.x >= -margen && c.y >= -margen && c.x + c.w <= W + margen && c.y + c.h <= H + margen);
const bajoCamara = (cajas) => cajas.some((c) => c.x + c.w > CAMARA.x && c.y + c.h > CAMARA.y);
function sePisan(cajas) {
  const pares = [];
  for (let i = 0; i < cajas.length; i++) for (let j = i + 1; j < cajas.length; j++) {
    const a = cajas[i], b = cajas[j];
    if (Math.min(a.x + a.w, b.x + b.w) - Math.max(a.x, b.x) > 0 && Math.min(a.y + a.h, b.y + b.h) - Math.max(a.y, b.y) > 0) pares.push([i, j]);
  }
  return pares;
}

// --- Validación del guion (antes de abrir el navegador) ---
const TIPOS = ["placa", "pagina", "app"];
const PLACAS = ["titulo", "parte", "persona", "cierre"];
// Lo que se dice y se lee va en palabras, nunca con códigos internos del repositorio.
const CODIGOS = /\b(ADR-\d+|DTI-\d+|E\d-[A-Z]+\d*|HB-\d+|SPEC-\d+|CP-\d+|CA-\d+|RM-\d+)\b|@demo\.donatrack/;
const MAX_ARCHIVO = 5 * 1024 * 1024;

// solo: si se graban escenas sueltas, las páginas que faltan de las demás no son error.
function validar(guion, escenas, { carpeta, solo } = {}) {
  const err = [];
  const e = (m) => err.push(m);
  for (const k of ["titulo", "archivo", "roles", "capitulos", "tramos", "escenas"]) if (guion[k] === undefined) e(`falta «${k}» en la raíz`);
  if (err.length) return err;
  const caps = new Set(guion.capitulos.map((c) => c.id)), tramos = new Set(guion.tramos.map((t) => t.id));
  for (const t of guion.tramos) {
    if (!t.persona || !t.tema) e(`tramo ${t.id}: falta persona o tema`);
    if (!guion.escenas.some((x) => x.tramo === t.id)) e(`tramo ${t.id}: sin escenas`);
  }
  for (const [k, r] of Object.entries(guion.roles)) if (!r.nombre || !r.usuario) e(`rol ${k}: falta nombre o usuario`);
  const ids = new Set(), especificadas = (escenas && escenas.escenas) || {};
  let tramoAnterior = null;
  const vistos = new Set();
  for (const esc of guion.escenas) {
    if (ids.has(esc.id)) e(`escena ${esc.id} repetida`);
    ids.add(esc.id);
    if (!tramos.has(esc.tramo)) e(`escena ${esc.id}: tramo «${esc.tramo}» no existe`);
    if (esc.tramo !== tramoAnterior) { if (vistos.has(esc.tramo)) e(`escena ${esc.id}: el tramo ${esc.tramo} no es contiguo`); vistos.add(esc.tramo); tramoAnterior = esc.tramo; }
    if (!caps.has(esc.capitulo)) e(`escena ${esc.id}: capítulo «${esc.capitulo}» no existe`);
    if (!(esc.entrada in ENTRADAS)) e(`escena ${esc.id}: entrada «${esc.entrada}» (${Object.keys(ENTRADAS).join(", ")})`);
    if (!TIPOS.includes(esc.tipo)) { e(`escena ${esc.id}: tipo «${esc.tipo}» (${TIPOS.join(", ")})`); continue; }
    if (esc.tipo === "placa" && (!esc.placa || !PLACAS.includes(esc.placa.tipo))) e(`escena ${esc.id}: placa sin tipo válido (${PLACAS.join(", ")})`);
    if (esc.tipo === "pagina" && carpeta && (!solo || solo.includes(esc.id)) && !fs.existsSync(path.join(carpeta, esc.pagina || ""))) e(`escena ${esc.id}: no existe ${esc.pagina}`);
    if (esc.tipo === "app" && !guion.roles[esc.rol]) e(`escena ${esc.id}: rol «${esc.rol}» no existe`);
    if (esc.tipo !== "placa" && !especificadas[esc.id]) e(`escena ${esc.id}: no está en escenas.cjs`);
    if (!(esc.beats || []).length) e(`escena ${esc.id}: sin beats`);
    const bids = new Set();
    for (const beat of esc.beats || []) {
      const donde = `${esc.id}/${beat.id}`;
      if (bids.has(beat.id)) e(`${donde}: beat repetido`);
      bids.add(beat.id);
      if (!(beat.dur > 0)) e(`${donde}: sin dur`);
      if (esc.tipo !== "placa" && !beat.texto) e(`${donde}: sin texto para la banda`);
      if (beat.texto && palabras(beat.texto) > BANDA.PALABRAS) e(`${donde}: banda de ${palabras(beat.texto)} palabras (máx. ${BANDA.PALABRAS})`);
      if (beat.texto && beat.texto.length > BANDA.CARACTERES) e(`${donde}: banda de ${beat.texto.length} caracteres (máx. ${BANDA.CARACTERES})`);
      for (const t of [beat.texto, beat.dice]) if (t && CODIGOS.test(t)) e(`${donde}: código interno en «${t.slice(0, 50)}»`);
      const v = voz(beat.dice, guion.voz);
      if (v > beat.dur + 0.05) e(`${donde}: «dice» lleva ${v.toFixed(1)} s y el beat dura ${beat.dur} s`);
    }
    const spec = especificadas[esc.id];
    if (spec) for (const k of Object.keys(spec.beats || {})) if (!bids.has(k)) e(`${esc.id}/${k}: está en escenas.cjs y no en el guion`);
  }
  for (const k of Object.keys(especificadas)) if (!ids.has(k)) e(`escena ${k}: está en escenas.cjs y no en el guion`);
  if (carpeta && fs.existsSync(carpeta)) {
    const rec = (d) => { for (const x of fs.readdirSync(d, { withFileTypes: true })) { const f = path.join(d, x.name); if (x.isDirectory()) rec(f); else if (fs.statSync(f).size > MAX_ARCHIVO) e(`${f} pesa más de 5 MB`); } };
    rec(carpeta);
  }
  return err;
}

module.exports = { BANDA, palabras, VOZ, voz, completar, ENTRADAS, solape, largoEscena, cronograma, ZOOM, CAMARA, encuadre, dentro, bajoCamara, sePisan, PLACAS, CODIGOS, validar };
