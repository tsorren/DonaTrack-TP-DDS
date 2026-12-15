#!/usr/bin/env node
// El motor del video final de DonaTrack (adaptado del motor de presentaciones de otro proyecto del grupo). Desde la raíz del repo:
//
//   node scripts/video/motor/grabar.cjs validar    <carpeta-guion>
//   node scripts/video/motor/grabar.cjs cronograma <carpeta-guion> <salida>        → <salida>/tramos.json (para el apuntador)
//   node scripts/video/motor/grabar.cjs ensayar    <carpeta-guion> <salida> [--tramo=<id>]
//   node scripts/video/motor/grabar.cjs grabar     <carpeta-guion> <salida> [--tramo=<id>] [--escenas=<id>,<id>]
//   node scripts/video/motor/grabar.cjs montar     <carpeta-guion> <salida> [--camaras=<carpeta>] [--tramo=<id>]
//
// <carpeta-guion>: guion.json, escenas.cjs y las páginas de las escenas «pagina» (láminas, código, problemas, decisiones).
// <salida>: fuera del repositorio (los videos no van a Git). Cada escena queda en <salida>/escenas/<id>.mp4; cada tramo, con la
// cámara y la voz de su persona, en <salida>/tramos/<id>.mp4; el video, en <salida>/<archivo>.mp4 y -720p.
// --camaras: la carpeta con lo que bajó cada uno del apuntador (tramo-<id>-<persona>.webm); el tramo que no tenga, va mudo.
//
// La app de la demo: DONATRACK_URL (https://…) y las claves de las cuentas en variables de entorno (el rol dice cuál, en
// `clave_env`; nunca se escriben en el guion ni se imprimen). El ingreso es el de Keycloak: #username, #password, #kc-login.
"use strict";
const fs = require("fs");
const path = require("path");
const { pathToFileURL } = require("url");
const reglas = require("./reglas.cjs");
const { Camara, INYECCION, W, H, DPR } = require("./camara.cjs");
const montaje = require("./montaje.cjs");

const MOTOR = __dirname;
const [cmd, guionArg, salidaArg] = process.argv.slice(2).filter((a) => !a.startsWith("--"));
const opcion = (n) => (process.argv.find((a) => a.startsWith(`--${n}=`)) || "").split("=").slice(1).join("=");
const uso = () => { console.error("uso: grabar.cjs validar|cronograma|ensayar|grabar|montar <carpeta-guion> [<salida>] (ver el encabezado)"); process.exit(2); };
if (!cmd || !guionArg) uso();
const CARPETA = path.resolve(guionArg);
const SALIDA = salidaArg ? path.resolve(salidaArg) : null;
const guion = reglas.completar(JSON.parse(fs.readFileSync(path.join(CARPETA, "guion.json"), "utf8")));
const escenas = require(path.join(CARPETA, "escenas.cjs"));
const url = (f) => pathToFileURL(f).href;
const valor = (v) => (typeof v === "string" && v.startsWith("env:") ? process.env[v.slice(4)] : v);

async function sesiones(nav) {
  const paginas = {};
  return async (clave) => {
    if (paginas[clave]) return paginas[clave];
    const ctx = await nav.newContext({ locale: "es-AR", timezoneId: "America/Argentina/Buenos_Aires", viewport: { width: W, height: H }, deviceScaleFactor: DPR });
    await ctx.addInitScript(INYECCION);
    const p = await ctx.newPage();
    p.setDefaultTimeout(30000);
    if (clave !== "_paginas") {
      const rol = guion.roles[clave], base = process.env.DONATRACK_URL;
      if (!base) throw new Error("falta DONATRACK_URL");
      const clave_ = process.env[rol.clave_env || "DEMO_PASSWORD"];
      if (!clave_ && !rol.anonimo) throw new Error(`falta la variable ${rol.clave_env || "DEMO_PASSWORD"} para el rol ${clave}`);
      if (rol.anonimo) await p.goto(base);
      else {
        await p.goto(`${base}/oauth2/authorization/keycloak`);
        await p.fill("#username", valor(rol.usuario));
        await p.fill("#password", clave_);
        await p.click("#kc-login");
        await p.waitForURL((u) => u.origin === new URL(base).origin && !/oauth2|login/.test(u.pathname), { timeout: 60000 });
      }
      await p.waitForLoadState("networkidle").catch(() => {});
    }
    paginas[clave] = p;
    return p;
  };
}

async function correr(modo) {
  const solo = opcion("escenas") ? opcion("escenas").split(",") : null;
  const err = reglas.validar(guion, escenas, { carpeta: CARPETA, solo });
  if (err.length) { err.forEach((e) => console.log(`VALIDAR ${e}`)); throw new Error(`validar: ${err.length} errores`); }
  fs.mkdirSync(SALIDA, { recursive: true });
  const crono = reglas.cronograma(guion);
  const soloTramo = opcion("tramo");
  const { chromium } = require("playwright");
  const nav = await chromium.launch();
  const banda = await (await nav.newContext({ deviceScaleFactor: DPR, viewport: { width: W, height: 96 } })).newPage();
  await banda.goto(url(path.join(MOTOR, "banda.html")));
  const placas = await (await nav.newContext({ deviceScaleFactor: 1.5, viewport: { width: 1280, height: 720 } })).newPage();
  await placas.goto(url(path.join(MOTOR, "placas.html")));
  const pagina = await sesiones(nav);
  const insumos = Object.fromEntries((guion.insumos || []).map((i) => [i.id, path.resolve(CARPETA, i.archivo)]));
  const cam = new Camara({ modo, guion, banda, placas, insumos, dirCuadros: path.join(SALIDA, "cuadros"), dirEncuadres: path.join(SALIDA, "encuadres") });
  let rc = 0;
  try {
    for (const def of guion.escenas) {
      if ((soloTramo && def.tramo !== soloTramo) || (solo && !solo.includes(def.id))) continue;
      const tramo = guion.tramos.find((t) => t.id === def.tramo), ct = crono.tramos.find((t) => t.id === def.tramo);
      const ce = ct.escenas.find((e) => e.id === def.id);
      const parte = (guion.capitulos.find((c) => c.id === def.capitulo) || {}).titulo || "";
      const largo = reglas.largoEscena(def);
      cam.escena(def);
      if (def.tipo === "placa") {
        await cam.placa({ ...def.placa, persona: def.placa.persona || tramo.persona, tema: def.placa.tema || tramo.tema, parte }, largo);
      } else {
        const p = await pagina(def.tipo === "pagina" ? "_paginas" : def.rol);
        cam.app = p;
        const spec = escenas.escenas[def.id];
        if (def.tipo === "pagina") await p.goto(url(path.join(CARPETA, def.pagina)));
        else if (spec.ir) await p.goto(process.env.DONATRACK_URL + spec.ir);
        await p.waitForLoadState("networkidle").catch(() => {});
        await p.evaluate(() => document.fonts.ready);
        await p.evaluate(() => { window.__demoVisto = true; window.__demo.zoom(0, 0, 1); window.__demo.limpiar(); });
        cam.b = { ...cam.b, parte, persona: tramo.persona, tema: tramo.rotulo || tramo.tema, texto: "", opacidad: 1 };
        cam.z = { tx: 0, ty: 0, s: 1 };
        if (spec.preparar) await spec.preparar(cam, p);
        if (def.tipo === "app") await p.evaluate(([x, y]) => window.__demo.puntero(x, y), [cam.ptr.x, cam.ptr.y]);
        let objetivo = 0, b0 = ce.inicio;
        for (const beat of def.beats) {
          const s = (spec.beats || {})[beat.id] || {};
          cam.beatId = beat.id; cam.escalaBeat = 1;
          cam.b.avance = Math.min(1, b0 / ct.largo);
          const tInicio = cam.t;
          objetivo += beat.dur; b0 += beat.dur;
          await cam.sinFoco();
          cam.pisados = false; cam.tapados = false;
          await cam.leyenda(beat.texto);
          if (s.accion) await s.accion(cam, p);
          if (s.resalte) await s.resalte(cam, p);
          const resto = objetivo - cam.t;
          if (resto > 0) await cam.hold(resto);
          await cam.verificar(beat, { real: cam.t - tInicio, excedido: -resto });
          if (s.despues) await s.despues(cam, p);
        }
        await cam.sinFoco(); await cam.zoomFuera(); await cam.sinLeyenda();
      }
      // El largo de la escena es el del guion: lo que agregó el cierre (zoom afuera, leyenda) se saca del último hold.
      const exceso = cam.t - largo;
      if (exceso > 0.001 && cam.recortarHold(exceso) > 0.05) throw new Error(`la escena ${def.id} se pasa ${exceso.toFixed(2)} s de su largo`);
      if (modo === "grabar") montaje.codificarEscena(cam.esc, path.join(SALIDA, "escenas"));
      console.log(`ESCENA ${def.id} ${cam.t.toFixed(2)} s (guion ${largo.toFixed(2)} s)`);
    }
  } catch (e) {
    rc = 1;
    console.log(`FALLA ${cam.esc && cam.esc.id}${cam.beatId ? "/" + cam.beatId : ""}: ${e.message.split("\n")[0]}`);
    if (cam.app) await cam.app.screenshot({ path: path.join(SALIDA, "falla.png") }).catch(() => {});
  }
  await nav.close();
  const v = cam.verificaciones;
  fs.writeFileSync(path.join(SALIDA, "encuadres.tsv"), ["escena\tbeat\tescala\tdur\treal\tok\tfaltan", ...v.map((f) => [f.escena, f.beat, f.escala, f.dur, f.real, f.ok ? "si" : "no", f.faltan.join("; ")].join("\t"))].join("\n") + "\n");
  const malos = v.filter((f) => !f.ok);
  console.log(`VERIFICACION ${v.length - malos.length}/${v.length} beats en verde`);
  return rc || (malos.length ? 1 : 0);
}

(async () => {
  let rc = 0;
  try {
    if (cmd === "validar") {
      const err = reglas.validar(guion, escenas, { carpeta: CARPETA });
      err.forEach((e) => console.log(`VALIDAR ${e}`));
      const c = reglas.cronograma(guion);
      for (const t of c.tramos) console.log(`TRAMO ${t.id} ${t.persona} ${Math.floor(t.largo / 60)}:${String(Math.round(t.largo % 60)).padStart(2, "0")}`);
      console.log(`VALIDAR ${err.length} errores; el video dura ${Math.floor(c.largo / 60)}:${String(Math.round(c.largo % 60)).padStart(2, "0")}`);
      rc = err.length ? 1 : 0;
    } else if (cmd === "cronograma") {
      if (!SALIDA) uso();
      fs.mkdirSync(SALIDA, { recursive: true });
      const c = reglas.cronograma(guion);
      fs.writeFileSync(path.join(SALIDA, "tramos.json"), JSON.stringify({ ...c, generado: new Date().toISOString().slice(0, 10) }, null, 1));
      console.log(`CRONOGRAMA ${path.join(SALIDA, "tramos.json")} (${c.tramos.length} tramos)`);
      // El guion para leer: por persona, cada frase con su minuto, lo que se ve y lo que se dice.
      const mmss = (x) => `${Math.floor(x / 60)}:${String(Math.floor(x % 60)).padStart(2, "0")}`;
      const md = [`# Guion del video final`, "", `Generado desde guion.json con \`grabar.cjs cronograma\`; no se edita a mano. El video dura ${mmss(c.largo)}.`, "",
        "Cada uno lee su tramo en el apuntador: el video corre y la frase aparece a su tiempo. El minuto es desde que empieza tu tramo.", ""];
      for (const t of c.tramos) {
        md.push(`## ${t.persona} · ${t.tema} (${t.parte}, ${mmss(t.largo)})`, "", "| Minuto | En pantalla | Decís |", "|---|---|---|");
        for (const fr of t.frases) md.push(`| ${mmss(fr.inicio)} | ${(fr.pantalla || "").replace(/[«»]/g, "")} | ${fr.dice} |`);
        md.push("");
      }
      fs.writeFileSync(path.join(CARPETA, "guion.md"), md.join("\n"));
    } else if (cmd === "ensayar" || cmd === "grabar") {
      if (!SALIDA) uso();
      rc = await correr(cmd === "grabar" ? "grabar" : "ensayo");
    } else if (cmd === "montar") {
      if (!SALIDA) uso();
      const crono = reglas.cronograma(guion), camaras = opcion("camaras") ? path.resolve(opcion("camaras")) : null;
      // --tramo=<id>: solo ese tramo (vista previa, o para que quien habla ensaye encima); sin él, el video entero.
      if (opcion("tramo")) {
        const ct = crono.tramos.find((t) => t.id === opcion("tramo"));
        if (!ct) throw new Error(`no hay tramo ${opcion("tramo")}`);
        montaje.montarTramo(guion, ct, { salida: SALIDA, camaras });
      } else {
        const r = montaje.montar(guion, crono, { salida: SALIDA, camaras });
        console.log(`VIDEO ${r.master} ${r.largo.toFixed(1)} s`);
      }
    } else uso();
  } catch (e) { console.log(`FALLA ${e.message.split("\n")[0]}`); rc = 1; }
  process.exit(rc);
})();
