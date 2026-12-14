// La cámara del motor: cada cuadro del video es un `page.screenshot` de la app (1366×672 CSS a densidad 1,40625 =
// 1920×945) con la banda de narración debajo (1920×135); las pausas de lectura son una captura con duración. Así no hay esperas
// muertas: lo que no se captura no existe. Modos: «grabar» (cuadros y fotos), «ensayo» (sólo tiempos y verificaciones, sin cuadros)
// y «fotos» (sólo las capturas de la presentación y las guías).
//
// API pública para escenas.cjs: clic, escribir, enfocar, foco, sinFoco, traer, zoomFuera, pausa, rol, insumo, app.
// Lo demás (leyenda, banda, placas, verificación, tiempos fijos) lo maneja grabar.cjs.
"use strict";
const fs = require("fs");
const path = require("path");
const { ZOOM, encuadre, dentro, bajoCamara, sePisan } = require("./reglas.cjs");

async function settle(p, ms = 350) {
  await p.waitForLoadState("networkidle", { timeout: 5000 }).catch(() => {});
  await p.waitForTimeout(ms);
}

const W = 1366, H = 672, DPR = 1.40625, FPS = 25, CUADRO = 1 / FPS;
const PLANO = 1.0; // segundos de plano general después de una pantalla nueva, antes del primer zoom

// Lo que se inyecta en la app: sin tooltips; capa de resaltados y puntero sobre <html>, fuera del zoom (que va en <body>).
const INYECCION = `
  addEventListener("DOMContentLoaded", () => {
    const st = document.createElement("style");
    st.textContent = "[role=tooltip], .o-tooltip, .tooltip { display:none !important } #demo-capa .f { position:fixed; border-radius:8px; }" +
      " #demo-capa .ok { outline:4px solid #8fcb4a; outline-offset:4px }" +
      " #demo-capa .dim { box-shadow:0 0 0 9999px rgba(42,42,34,.5) } #demo-capa .r { position:fixed; background:#2a2a22; color:#fbf2d3;" +
      " font:600 15px/1 'Inter', 'Segoe UI', sans-serif; padding:7px 13px; border-radius:999px; white-space:nowrap }" +
      " #demo-capa .num { display:inline-flex; width:21px; height:21px; border-radius:50%; background:#ef7a16; color:#2a2a22; align-items:center;" +
      " justify-content:center; font:700 12px/1 'Inter', sans-serif; margin:-3px 8px -3px -4px }" +
      " #demo-onda { position:fixed; width:44px; height:44px; margin:-22px 0 0 -22px; border:3px solid #8fcb4a; border-radius:50%; pointer-events:none; z-index:2147483647 }";
    document.head.appendChild(st);
  });
  window.__demo = {
    capa() {
      let c = document.getElementById("demo-capa");
      if (!c) { c = document.createElement("div"); c.id = "demo-capa"; c.style.cssText = "position:fixed;inset:0;pointer-events:none;z-index:2147483645"; document.documentElement.appendChild(c); }
      return c;
    },
    focos(items, opacidad, agregar) {
      const c = this.capa();
      if (!agregar) c.innerHTML = "";
      for (const it of items) {
        const d = document.createElement("div");
        d.className = "f nuevo " + it.estilo + (it.dim ? " dim" : "");
        d.style.cssText += ";left:" + it.x + "px;top:" + it.y + "px;width:" + it.w + "px;height:" + it.h + "px";
        c.appendChild(d);
        if (it.rotulo) {
          const r = document.createElement("div");
          r.className = "r nuevo";
          r.innerHTML = (it.num ? '<span class="num">' + it.num + "</span>" : "") + it.rotulo;
          r.style.left = Math.max(6, it.x) + "px"; r.style.top = (it.abajo ? it.y + it.h + 6 : Math.max(6, it.y - 34)) + "px";
          c.appendChild(r);
        }
      }
      this.opacidad(opacidad);
    },
    opacidad(o, todos) { for (const e of this.capa().querySelectorAll(todos ? ".f, .r" : ".nuevo")) e.style.opacity = o; },
    fijar() { for (const e of this.capa().querySelectorAll(".nuevo")) e.classList.remove("nuevo"); },
    limpiar() { this.capa().innerHTML = ""; },
    puntero(x, y) {
      let p = document.getElementById("demo-puntero");
      if (!p) {
        p = document.createElementNS("http://www.w3.org/2000/svg", "svg");
        p.id = "demo-puntero"; p.setAttribute("viewBox", "0 0 22 30");
        p.style.cssText = "position:fixed;width:22px;height:30px;pointer-events:none;z-index:2147483647;filter:drop-shadow(0 2px 3px rgba(0,0,0,.4))";
        p.innerHTML = '<path d="M2 2 L2 24 L8 18.5 L12 28 L15.6 26.4 L11.7 17.2 L19.5 17 Z" fill="#fff" stroke="#2a2a22" stroke-width="1.6" stroke-linejoin="round"/>';
        document.documentElement.appendChild(p);
      }
      p.style.left = (x - 2) + "px"; p.style.top = (y - 2) + "px";
    },
    onda(x, y, t) {
      let o = document.getElementById("demo-onda");
      if (!o) { o = document.createElement("div"); o.id = "demo-onda"; document.documentElement.appendChild(o); }
      o.style.left = x + "px"; o.style.top = y + "px"; o.style.transform = "scale(" + (0.4 + 1.1 * t) + ")"; o.style.opacity = t >= 1 ? 0 : 0.85 * (1 - t);
    },
    zoom(tx, ty, s) { const b = document.body.style; b.transformOrigin = "0 0"; b.transform = s === 1 ? "" : "translate(" + tx + "px," + ty + "px) scale(" + s + ")"; },
    ocultar(si) { for (const id of ["demo-capa", "demo-puntero", "demo-onda"]) { const e = document.getElementById(id); if (e) e.style.visibility = si ? "hidden" : "visible"; } },
    // ¿El término se ve como texto dentro de la ventana? Busca en los nodos de texto visibles (no ocultos ni de opacidad 0).
    seVe(termino, W, H) {
      const t = termino.toLowerCase().replace(/\\s+/g, " ").trim();
      const it = document.createTreeWalker(document.body, NodeFilter.SHOW_ELEMENT);
      for (let e = it.nextNode(); e; e = it.nextNode()) {
        if (e.closest("#demo-capa")) continue;
        const txt = (e.innerText || "").toLowerCase().replace(/\\s+/g, " ");
        if (!txt.includes(t)) continue;
        if ([...e.children].some((h) => (h.innerText || "").toLowerCase().replace(/\\s+/g, " ").includes(t))) continue; // el más chico que lo contiene
        const st = getComputedStyle(e);
        if (st.visibility === "hidden" || st.opacity === "0" || st.display === "none") continue;
        const r = e.getBoundingClientRect();
        if (r.width > 0 && r.height > 0 && r.x >= -2 && r.y >= -2 && r.x + r.width <= W + 2 && r.y + r.height <= H + 2) return true;
      }
      return false;
    },
  };`;

const ease = (t) => (t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2);

// Junta en un solo recuadro las cajas que se tocan o casi (hasta 8 px), hasta que ningún par se toque. Las líneas seguidas de código
// quedan en un recuadro; dos componentes separados de una lámina, en dos (con uno solo, el recuadro encerraba lo de en medio).
function juntarVecinos(items) {
  const tocan = (a, b) => a.x <= b.x + b.w + 8 && b.x <= a.x + a.w + 8 && a.y <= b.y + b.h + 8 && b.y <= a.y + a.h + 8;
  let out = items.map((i) => ({ ...i })), cambio = true;
  while (cambio) {
    cambio = false;
    for (let i = 0; i < out.length && !cambio; i++) for (let j = i + 1; j < out.length && !cambio; j++) if (tocan(out[i], out[j])) {
      const a = out[i], b = out[j], x = Math.min(a.x, b.x), y = Math.min(a.y, b.y);
      out[i] = { x, y, w: Math.max(a.x + a.w, b.x + b.w) - x, h: Math.max(a.y + a.h, b.y + b.h) - y };
      out.splice(j, 1); cambio = true;
    }
  }
  return out;
}

class Camara {
  // ctx: {modo, dirCuadros, dirCapturas, dirEncuadres, banda (página), placas (página), guion, insumos, shell(script)}
  constructor(ctx) {
    Object.assign(this, ctx);
    this.cacheBanda = new Map(); this.n = 0; this.z = { tx: 0, ty: 0, s: 1 };
    this.ptr = { x: W * 0.6, y: H * 0.55 };
    this.b = { parte: "", persona: "", tema: "", avance: 0, texto: "", opacidad: 1 };
    this.verificaciones = []; this.eventos = []; this.resaltadas = [];
  }
  get grabando() { return this.modo === "grabar"; }

  // --- Escenas y cuadros ---
  escena(def) {
    this.esc = { id: def.id, tipo: def.tipo, entrada: def.entrada, capitulo: def.capitulo, entries: [], dir: path.join(this.dirCuadros, def.id) };
    if (this.grabando) { fs.rmSync(this.esc.dir, { recursive: true, force: true }); fs.mkdirSync(this.esc.dir, { recursive: true }); }
    this.t = 0; this.ultimaApp = null; this.tPlano = 0; this.conFoco = false; this.resaltadas = [];
  }
  async capturaApp() {
    const f = path.join(this.esc.dir, `a${String(++this.n).padStart(6, "0")}.jpg`);
    await this.app.screenshot({ path: f, type: "jpeg", quality: 93 });
    this.ultimaApp = f;
  }
  async capturaBanda() {
    const clave = JSON.stringify(this.b);
    if (!this.cacheBanda.has(clave)) {
      await this.banda.evaluate((x) => window.poner(x), this.b);
      const f = path.join(this.dirCuadros, `banda-${this.cacheBanda.size}.png`);
      await this.banda.screenshot({ path: f });
      this.cacheBanda.set(clave, f);
    }
    return this.cacheBanda.get(clave);
  }
  async push(dur, { app = true } = {}) {
    if (this.grabando) {
      if (app || !this.ultimaApp) await this.capturaApp();
      this.esc.entries.push([this.ultimaApp, await this.capturaBanda(), dur]);
    }
    this.t += dur;
  }
  async hold(seg) { // tramos de medio segundo con la misma captura de la app
    let resto = Math.max(0, seg), primero = true;
    this.ultimoHold = [];
    while (resto > 0.001) {
      const d = Math.min(0.5, resto);
      await this.push(d, { app: primero });
      this.ultimoHold.push(this.grabando ? this.esc.entries[this.esc.entries.length - 1] : [null, null, d]);
      primero = false; resto -= d;
    }
  }
  // Saca `seg` segundos del último hold (para que la escena dure exactamente lo que dice el guion). Devuelve lo que no pudo sacar.
  recortarHold(seg) {
    let resto = seg;
    for (const e of [...(this.ultimoHold || [])].reverse()) { const q = Math.min(resto, e[2] - 0.04); if (q > 0) { e[2] -= q; resto -= q; } }
    this.t -= seg - resto;
    return resto;
  }
  pausa(seg) { return this.hold(seg); }

  // --- Leyenda: fundido cruzado de 160 ms ---
  async sinLeyenda() {
    if (!this.b.texto) return;
    for (const o of [0.5, 0]) { this.b.opacidad = o; await this.push(CUADRO, { app: false }); }
    this.b.texto = ""; this.b.opacidad = 1;
  }
  async leyenda(texto) {
    await this.sinLeyenda();
    this.b.texto = texto;
    for (const o of [0.5, 1]) { this.b.opacidad = o; await this.push(CUADRO, { app: false }); }
  }

  // --- Puntero y clic ---
  async mover(x, y, { rapido = false } = {}) {
    // En las páginas (láminas, código, tarjetas) no hay nada que cliquear: el puntero no se dibuja (los auditores lo vieron quieto
    // en cinco tramos, aparecido al correrse de un resaltado).
    if (this.esc?.tipo !== "app") { this.ptr = { x, y }; return; }
    const { x: x0, y: y0 } = this.ptr, dist = Math.hypot(x - x0, y - y0);
    const n = rapido ? 4 : Math.max(8, Math.min(16, Math.round((320 + (400 * dist) / W) / 40)));
    for (let k = 1; k <= n; k++) {
      const t = ease(k / n);
      await this.app.evaluate(([a, b]) => window.__demo.puntero(a, b), [x0 + (x - x0) * t, y0 + (y - y0) * t]);
      await this.push(CUADRO);
    }
    this.ptr = { x, y };
  }
  async objetivo(loc) {
    await loc.waitFor({ state: "visible", timeout: 30000 });
    await this.traer([loc]);
    const r = await loc.boundingBox();
    return { x: r.x + r.width - Math.min(14, r.width * 0.3), y: r.y + r.height - Math.min(8, r.height * 0.35) };
  }
  // pantalla: true cuando el clic abre una pantalla o un panel nuevo (el próximo zoom espera un plano general).
  async clic(loc, { rapido = false, esperar, pantalla = false, marcar = false } = {}) {
    const { x, y } = await this.objetivo(loc);
    await this.mover(x, y, { rapido });
    // `marcar`: el botón que la leyenda nombra se recuadra un segundo antes del clic, para verlo antes de que cambie la pantalla.
    if (marcar && !rapido) { await this.foco([loc]); await this.hold(1.0); await this.sinFoco(); }
    await this.push(rapido ? 0.04 : 0.16);
    const n = rapido ? 4 : 7;
    for (let k = 1; k <= n; k++) { await this.app.evaluate(([a, b, t]) => window.__demo.onda(a, b, t), [x, y, k / n]); await this.push(CUADRO); }
    // Un clic real en un <select> abre el menú nativo, y con el menú abierto page.screenshot se cuelga (grabación del 2026-12-14,
    // necesidad/que y contacto/mensaje): la lista solo toma el foco; la escena elige la opción con selectOption.
    if (await loc.evaluate((e) => e.tagName === "SELECT").catch(() => false)) await loc.focus();
    else await loc.click();
    await this.app.evaluate(() => window.__demo.onda(0, 0, 1)).catch(() => {});
    if (esperar) await esperar();
    await settle(this.app);
    await this.paginaNueva();
    await this.mover(Math.min(W - 30, x + 40), Math.min(H - 30, y + 30), { rapido: true });
    if (pantalla) this.tPlano = this.t;
  }
  // Si el documento cambió (navegación completa o redirección de Keycloak), el zoom y los resaltados se perdieron: se reinicia
  // el estado y se dibuja el puntero de nuevo.
  async paginaNueva() {
    const nueva = await this.app.evaluate(() => { const n = !window.__demoVisto; window.__demoVisto = true; return n; });
    if (!nueva) return false;
    this.z = { tx: 0, ty: 0, s: 1 }; this.conFoco = false; this.anillos = []; this.tPlano = this.t;
    if (this.esc?.tipo === "app") await this.app.evaluate(([x, y]) => window.__demo.puntero(x, y), [this.ptr.x, this.ptr.y]);
    return true;
  }
  async escribir(loc, texto, { rapido = false } = {}) {
    await this.clic(loc, { rapido });
    // Se escribe sobre el campo vacío: si traía un valor (un «10» por defecto), tipear lo sumaría al final («1040»).
    // El grupo pidió sacar el texto que «se escribe» solo (2026-12-14): el campo se llena de una vez. `rapido` queda por compatibilidad.
    await loc.fill(texto);
    await settle(this.app, 600);
    await this.push(CUADRO);
  }

  // --- Resaltados: anillo verde hoja; con `atenuar`, el resto de la pantalla se oscurece ---
  async foco(locs, opts = {}) {
    const { atenuar = false, rotulos = [], agregar = false, union = false, sinAnillo = false } = opts;
    // Lo que se resalta tiene que estar a la vista: se desplaza la página antes (traer no hace nada si ya se ve). Sin esto, un
    // resalte sin zoom de algo que está más abajo quedaba fuera de cuadro.
    await this.traer(locs);
    const cajas = [];
    for (const l of locs) { const r = await l.boundingBox(); if (r) cajas.push(r); }
    if (!cajas.length) throw new Error(`foco: ningún objetivo visible en ${this.esc.id}/${this.beatId}`);
    // Un objetivo (o la unión de varios) más alto que la pantalla no entra entero con ningún desplazamiento: se dice cuál, en
    // vez de dejar que la verificación lo marque como «fuera de cuadro» sin explicar por qué.
    const alto = union ? Math.max(...cajas.map((r) => r.y + r.height)) - Math.min(...cajas.map((r) => r.y)) : Math.max(...cajas.map((r) => r.height));
    if (alto > H - 16) throw new Error(`foco: lo resaltado mide ${Math.round(alto)} px de alto y la pantalla ${H} (${this.esc.id}/${this.beatId}): resaltar algo más chico`);
    let items = cajas.map((r) => ({ x: r.x - 6, y: r.y - 6, w: r.width + 12, h: r.height + 12 }));
    if (union) items = juntarVecinos(items);
    // En las pantallas del sitio no se dibujan recuadros: quedan solo para los diagramas (pedido del grupo, 2026-12-14).
    if (this.esc?.tipo === "app") opts = { ...opts, sinAnillo: true };
    const estilo = opts.sinAnillo ? "" : "ok";
    const rot = rotulos.map((r) => (typeof r === "string" ? { texto: r } : r));
    items = items.map((it, k) => ({ ...it, estilo, dim: atenuar && items.length === 1, rotulo: rot[k]?.texto, num: rot[k]?.num, abajo: !!rot[k]?.abajo }));
    this.resaltadas.push(...cajas.map((r) => ({ x: r.x, y: r.y, w: r.width, h: r.height })));
    // Dos recuadros a la vista que se pisan son una falla del beat: se muestran de a uno o en uno solo (reglas.md, Cámara).
    this.anillos = [...(agregar ? this.anillos || [] : []), ...(opts.sinAnillo ? [] : items)];
    if (sePisan(this.anillos).length) this.pisados = true;
    // Lo resaltado no puede quedar tapado (un encabezado o una barra fija encima): se mira qué elemento hay en cinco puntos de
    // cada objetivo (el centro y cerca de cada borde); si en alguno no es el objetivo, uno de sus hijos o uno de sus padres, el beat
    // falla. Un encabezado fijo que tapa sólo la franja de arriba (el título de una tarjeta) cae en el punto de arriba.
    for (const l of locs) {
      const n = await l.evaluate((el) => {
        // Lo que no recibe el puntero (la cinta de Odoo) no aparece en elementFromPoint: se lo habilita mientras se mira.
        const sinPuntero = [el, ...el.querySelectorAll("*")].filter((x) => getComputedStyle(x).pointerEvents === "none");
        sinPuntero.forEach((x) => x.style.setProperty("pointer-events", "auto", "important"));
        const r = el.getBoundingClientRect(); let tapados = 0, por = "";
        for (const [fx, fy] of [[0.5, 0.5], [0.1, 0.5], [0.9, 0.5], [0.5, 0.1], [0.5, 0.9]]) {
          const x = r.left + r.width * fx, y = r.top + r.height * fy;
          if (x < 0 || y < 0 || x > innerWidth || y > innerHeight) continue;
          const t = document.elementFromPoint(x, y);
          if (t && !el.contains(t) && !t.contains(el)) { tapados++; por = t.tagName.toLowerCase() + (t.className && typeof t.className === "string" ? "." + t.className.trim().split(/\s+/).slice(0, 2).join(".") : ""); }
        }
        sinPuntero.forEach((x) => x.style.removeProperty("pointer-events"));
        return [tapados, por];
      }).catch(() => [0, ""]);
      // Dice qué lo tapa, para corregir el encuadre sin adivinar.
      if (n[0] >= 1) this.tapados = n[1] || true;
    }
    await this.app.evaluate(([it, ag]) => window.__demo.focos(it, 0, ag), [items, agregar]);
    // El puntero no tapa lo que se lee.
    const encima = items.some((i) => this.ptr.x > i.x - 10 && this.ptr.x < i.x + i.w + 10 && this.ptr.y > i.y - 10 && this.ptr.y < i.y + i.h + 10);
    if (encima) {
      const b = items.reduce((a, i) => ({ x: Math.max(a.x, i.x + i.w), y: Math.max(a.y, i.y + i.h) }), { x: 0, y: 0 });
      await this.mover(Math.min(W - 24, b.x + 36), Math.min(H - 24, b.y + 28), { rapido: true });
    }
    for (const o of [0.25, 0.5, 0.75, 1, 1]) { await this.app.evaluate((x) => window.__demo.opacidad(x), o); await this.push(CUADRO); }
    await this.app.evaluate(() => window.__demo.fijar());
    this.conFoco = true;
  }
  async sinFoco() {
    if (!this.conFoco) return;
    for (const o of [0.6, 0.25]) { await this.app.evaluate((x) => window.__demo.opacidad(x, true), o); await this.push(CUADRO); }
    await this.app.evaluate(() => window.__demo.limpiar());
    this.conFoco = false; this.resaltadas = []; this.anillos = [];
  }

  // --- Zoom: escala por el tamaño del objetivo, traer a la vista antes de medir, verificar, plano general, curva seno sobre log(escala) ---
  async cajasSinZoom(locs) {
    const { tx, ty, s } = this.z, out = [];
    for (const l of locs) { const r = await l.boundingBox(); if (r) out.push({ x: (r.x - tx) / s, y: (r.y - ty) / s, w: r.width / s, h: r.height / s }); }
    return out;
  }
  async traer(locs) { // desplazamiento grabado del contenedor que corresponda, sólo si hace falta
    const cajas = await this.cajasSinZoom(locs);
    if (!cajas.length) return;
    const y1 = Math.min(...cajas.map((c) => c.y)), y2 = Math.max(...cajas.map((c) => c.y + c.h));
    const base = locs.find((l) => l.evaluate);
    // La franja visible es la del contenedor que se desplaza (el cuerpo de una ventana modal termina antes del pie), no la pantalla.
    const caja = base ? await base.evaluate((e) => {
      let x = e.parentElement;
      while (x && x !== document.body) { if (x.scrollHeight > x.clientHeight + 4 && /auto|scroll/.test(getComputedStyle(x).overflowY)) break; x = x.parentElement; }
      if (!x || x === document.body) return null;
      const r = x.getBoundingClientRect(); return { y: r.y, h: r.height };
    }) : null;
    const { ty, s } = this.z;
    const banda = caja ? [Math.max(0, (caja.y - ty) / s), Math.min(H, (caja.y + caja.h - ty) / s)] : [0, H];
    const libre = this.z.s === 1 ? (caja ? 8 : ZOOM.M) : 0;
    if (y1 * s + ty >= Math.max(libre, banda[0] * s + ty + (caja ? libre : 0)) && y2 * s + ty <= Math.min(H - libre, banda[1] * s + ty - (caja ? libre : 0))) return;
    await this.zoomFuera();
    const delta = (y1 + y2) / 2 - (banda[0] + banda[1]) / 2;
    const n = Math.max(6, Math.round(Math.min(0.9, 0.3 + Math.abs(delta) / 1200) * FPS));
    if (!base) return;
    let hecho = 0;
    for (let k = 1; k <= n; k++) {
      const paso = delta * ease(k / n) - hecho; hecho += paso;
      await base.evaluate((e, d) => {
        let x = e.parentElement;
        while (x && x !== document.body) { if (x.scrollHeight > x.clientHeight + 4 && /auto|scroll/.test(getComputedStyle(x).overflowY)) break; x = x.parentElement; }
        (x && x !== document.body ? x : document.scrollingElement).scrollTop += d;
      }, paso);
      await this.push(CUADRO);
    }
    await settle(this.app, 200);
  }
  async moverCamara(dest, seg) {
    const o = { ...this.z }, n = Math.max(1, Math.round(seg * FPS));
    const fo = { x: (W / 2 - o.tx) / o.s, y: (H / 2 - o.ty) / o.s }, fd = { x: (W / 2 - dest.tx) / dest.s, y: (H / 2 - dest.ty) / dest.s };
    const lim = (z) => ({ s: z.s, tx: Math.min(0, Math.max(W - W * z.s, z.tx)), ty: Math.min(0, Math.max(H - H * z.s, z.ty)) });
    for (let k = 1; k <= n; k++) {
      const t = 0.5 - Math.cos(Math.PI * (k / n)) / 2, s = Math.exp(Math.log(o.s) + (Math.log(dest.s) - Math.log(o.s)) * t);
      const z = k === n ? dest : lim({ s, tx: W / 2 - (fo.x + (fd.x - fo.x) * t) * s, ty: H / 2 - (fo.y + (fd.y - fo.y) * t) * s });
      await this.app.evaluate(([a, b, c]) => window.__demo.zoom(a, b, c), [z.tx, z.ty, z.s]);
      await this.push(CUADRO);
    }
    this.z = { ...dest };
  }
  // enfocar(objetivos): decide si hace falta zoom, cuánto y cómo llegar. sMax por encima de 1,8 (hasta 2,0) sólo con `motivo`.
  async enfocar(locs, { sMax = ZOOM.S_MAX, ancla, motivo } = {}) {
    if (sMax > ZOOM.S_MAX && !motivo) throw new Error(`enfocar: sMax ${sMax} pide un motivo (${this.esc.id}/${this.beatId})`);
    // En las pantallas del sitio no hay zoom (pedido del grupo, 2026-12-14): solo se desplaza hasta lo que se nombra.
    if (this.esc?.tipo === "app") { await this.traer(locs); this.escalaBeat = 1; return false; }
    if (this.z.s === 1 && this.t - this.tPlano < PLANO) await this.hold(PLANO - (this.t - this.tPlano));
    await this.traer(locs);
    const cajas = await this.cajasSinZoom(locs);
    if (!cajas.length) throw new Error(`enfocar: ningún objetivo visible en ${this.esc.id}/${this.beatId}`);
    const dest = encuadre(cajas, W, H, { sMax, ancla });
    this.eventos.push({ escena: this.esc.id, beat: this.beatId, t: this.t, tipo: "zoom", escala: dest ? +dest.s.toFixed(2) : 1 });
    this.escalaBeat = dest ? dest.s : 1;
    if (!dest) { await this.zoomFuera(); return false; }
    const { tx, ty, s } = this.z;
    const ya = s > 1 && cajas.every((c) => c.x * s + tx >= ZOOM.M / 2 && (c.x + c.w) * s + tx <= W - ZOOM.M / 2 && c.y * s + ty >= ZOOM.M / 2 && (c.y + c.h) * s + ty <= H - ZOOM.M / 2);
    if (ya) return true; // ya se ve con margen: la cámara no se mueve, sólo cambia el anillo
    await this.sinFoco();
    const razon = Math.max(dest.s / s, s / dest.s);
    const salto = Math.hypot((W / 2 - dest.tx) / dest.s - (W / 2 - tx) / s, (H / 2 - dest.ty) / dest.s - (H / 2 - ty) / s);
    if (s === 1) await this.moverCamara(dest, 0.8);
    // De un foco a otro, un paneo directo: salir a la vista completa (ilegible) y volver a entrar duraba casi 2 s y se veía como
    // un ida y vuelta (auditoría del 2026-12-14). El paneo largo o con mucho cambio de escala dura un poco más.
    else await this.moverCamara(dest, Math.min(1.1, 0.5 + salto / 1600 + (razon >= 1.25 ? 0.2 : 0)));
    return true;
  }
  async zoomFuera() { if (this.z.s !== 1) { await this.sinFoco(); await this.moverCamara({ tx: 0, ty: 0, s: 1 }, 0.6); } }
  async sinZoomYa() { await this.app.evaluate(() => window.__demo.zoom(0, 0, 1)); this.z = { tx: 0, ty: 0, s: 1 }; }

  // --- Verificación del beat (después de su resalte): lo resaltado entra en cuadro y lo que la leyenda nombra entre «» se ve ---
  async verificar(beat, { real, excedido }) {
    const faltan = [];
    if (!dentro(this.resaltadas || [], W, H)) faltan.push("resaltado fuera de cuadro");
    if (bajoCamara(this.resaltadas || [])) faltan.push("resaltado bajo la cámara de quien habla");
    if (excedido > 0.05) faltan.push(`la acción se pasa del beat por ${excedido.toFixed(2)} s`);
    if (this.pisados) faltan.push("dos recuadros se pisan");
    if (this.tapados) faltan.push("un resaltado queda tapado" + (typeof this.tapados === "string" ? ` (por ${this.tapados})` : ""));
    this.pisados = false; this.tapados = false;
    if (beat.en_cuadro !== false) {
      for (const m of beat.texto.matchAll(/«([^»]+)»/g)) {
        const ok = await this.app.evaluate(([t, w, h]) => window.__demo.seVe(t, w, h), [m[1], W, H]).catch(() => false);
        if (!ok) faltan.push(`«${m[1]}» no se ve`);
      }
    }
    const fila = { escena: this.esc.id, beat: beat.id, escala: +(this.escalaBeat || 1).toFixed(2), dur: beat.dur, real: +real.toFixed(2), ok: !faltan.length, faltan };
    this.verificaciones.push(fila);
    if (this.dirEncuadres) {
      fs.mkdirSync(this.dirEncuadres, { recursive: true });
      await this.app.screenshot({ path: path.join(this.dirEncuadres, `${this.esc.id}__${beat.id}.png`), scale: "css" });
    }
    console.log(`${fila.ok ? "ENCUADRE" : "FALLA-ENCUADRE"} ${this.esc.id}/${beat.id} ${fila.escala}× ${faltan.join("; ")}`);
    return fila;
  }

  rol(clave) { const r = this.guion.roles[clave]; if (!r) throw new Error(`rol «${clave}» no está en el guion`); return r; }
  insumo(id) { const f = this.insumos[id]; if (!f) throw new Error(`insumo «${id}» no está en el guion`); return f; }

  // --- Placas: placas.html expone mostrar(placa) y avanzar(ms); la entrada dura 560 ms y la placa queda quieta hasta `seg` ---
  async placaCuadro(dur) {
    if (this.grabando) {
      const f = path.join(this.esc.dir, `p${String(++this.n).padStart(6, "0")}.png`);
      await this.placas.screenshot({ path: f });
      this.esc.entries.push([f, null, dur]);
      this.ultimoHold = [this.esc.entries[this.esc.entries.length - 1]];
    }
    this.t += dur;
  }
  async placa(placa, seg) {
    await this.placas.evaluate((p) => window.mostrar(p), placa);
    await this.placas.evaluate(() => document.fonts.ready);
    let usado = 0;
    for (let ms = 0; ms <= 560 && usado < seg; ms += 40) { await this.placas.evaluate((x) => window.avanzar(x), ms); await this.placaCuadro(CUADRO); usado += CUADRO; }
    if (seg - usado > 0.001) await this.placaCuadro(seg - usado);
  }
}

module.exports = { Camara, INYECCION, W, H, DPR, FPS, CUADRO };
