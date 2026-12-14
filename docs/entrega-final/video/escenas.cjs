// Las acciones de cada escena del guion (guion.json). Dos clases:
// - «pagina» (láminas, código, problemas): cada beat resalta el elemento de la página cuyo id es el del beat, si existe; con
//   `data-zoom="no"` en el elemento se recuadra sin acercar. No hace falta escribirlas acá.
// - «app» (la demo sobre el sitio desplegado): los clics y lo que se escribe, con los textos reales de las pantallas (los mismos
//   que usaba scripts/grabacion/Grabacion.java). `ir` es la ruta del sitio donde empieza la escena (con sesión, el inicio del rol: después de ingresar, el sitio vuelve a la portada pública).
"use strict";
const fs = require("fs");
const path = require("path");

const guion = JSON.parse(fs.readFileSync(path.join(__dirname, "guion.json"), "utf8"));

// Resalta los elementos con data-beat="<beat>" (paginas.cjs los marca; una línea de código puede llevar varios). Que falte es
// error: paginas.cjs ya exige que cada beat tenga su elemento, salvo los que paginas.datos.cjs lista en «sinResalte» (data-sin-resalte).
// Recuadro verde solo para los componentes de las láminas (.objetivo); las líneas de código se marcan con resaltador (.marcado) y
// el resto (tarjetas, cajas, notas) queda sin marca: la banda dice de qué se habla. Se sigue registrando lo resaltado, sin
// anillo, para que la verificación de encuadre lo mire igual.
// Las piezas de texto (tarjetas, cajas, capas) aparecen de a una cuando su beat llega: al entrar a la página se ocultan las de los
// beats que todavía no pasaron (auditoría ciega del 2026-12-14: cuadros de 45 a 59 s con todo a la vista y sin saber de qué se habla).
const REVELA = ".tarjeta, .caja, .capa, .fila, .pila, section, .editor";
const resaltar = (id, beatsDeLaPagina) => ({
  resalte: async (cam, p) => {
    await p.evaluate(([actual, todos, sel]) => {
      document.querySelectorAll(".marcado").forEach((x) => x.classList.remove("marcado"));
      if (!document.body.dataset.revelando) {
        document.body.dataset.revelando = "1";
        const st = document.createElement("style");
        st.textContent = ".por-venir { opacity: 0; } .revela { transition: opacity .45s ease; }";
        document.head.appendChild(st);
        const desde = todos.indexOf(actual);
        for (const el of document.querySelectorAll(sel)) {
          const bs = (el.dataset.beat || "").split(" ").filter(Boolean);
          if (!bs.length) continue;
          const primero = Math.min(...bs.map((b) => (todos.includes(b) ? todos.indexOf(b) : -1)).filter((i) => i >= 0));
          if (Number.isFinite(primero) && primero > desde) el.classList.add("revela", "por-venir");
        }
      }
      document.querySelectorAll(`.por-venir[data-beat~="${actual}"]`).forEach((x) => x.classList.remove("por-venir"));
    }, [id, beatsDeLaPagina, REVELA]);
    const el = p.locator(`[data-beat~="${id}"]`);
    const n = await el.count();
    if (!n) {
      if (await p.locator(`body[data-sin-resalte~="${id}"]`).count()) return;
      throw new Error(`la página no tiene data-beat="${id}"`);
    }
    const todos = [...Array(n).keys()].map((i) => el.nth(i));
    const sinZoom = (await todos[0].getAttribute("data-zoom")) === "no" || (await p.locator('body[data-zoom="no"]').count());
    // En las láminas a lo ancho el acercamiento es leve: con 1,8× el borde partía cajas vecinas («iente Liviano», «or Web»).
    if (!sinZoom) await cam.enfocar(todos, { sMax: 1.4 });
    else await cam.zoomFuera();
    const clase = await todos[0].evaluate((x) => (x.classList.contains("objetivo") ? "anillo" : x.matches(".codigo > div") ? "linea" : "nada"));
    if (clase === "linea") await el.evaluateAll((xs) => xs.forEach((x) => x.classList.add("marcado")));
    await cam.foco(todos, { union: true, sinAnillo: clase !== "anillo" });
  },
});

const enlace = (p, nombre) => p.getByRole("link", { name: nombre }).first();
// Las entradas del menú, por su nombre exacto: con coincidencia parcial, «Donaciones» también agarra «Registrar donaciones».
const menu = (p, nombre) => p.getByRole("link", { name: nombre, exact: true }).first();
const boton = (p, nombre) => p.getByRole("button", { name: nombre }).first();
const enMain = (p, texto) => p.locator("main").getByText(texto).first();
// Lo que confirma una acción: después de un envío, el aviso breve aparece en #avisos (abajo al centro, fuera de <main>) y se va
// a los 6 s; en otras pantallas el texto está en la página. Se busca en los dos lados, y al aparecer se pausa la cola de avisos
// (la misma pausa que hace el mouse encima) para que siga a la vista mientras se resalta.
const listo = (p, texto) => p.locator("#avisos, main").getByText(texto).first();
const esperarListo = async (p, texto) => { await listo(p, texto).waitFor(); await p.locator("#avisos").dispatchEvent("mouseenter").catch(() => {}); };
const hoyMas = (dias) => { const d = new Date(Date.now() + dias * 864e5 - 3 * 36e5); return d.toISOString().slice(0, 10); };

let seguida = null; // el nombre de la donación de Lucía que se sigue en el mapa y después se ve confirmada
// Su enlace queda en un archivo: cada tramo corre en otro proceso, y por nombre se confundía con otra igual del sembrado
// (grabación del 2026-12-14: «Shampoo familiar…», donación 0016 seguida y 0029 mostrada como entregada).
const ARCHIVO_SEGUIDA = path.join(require("os").tmpdir(), "donatrack-video-seguida.txt");

const app = {
  portada: { ir: "/", beats: {
    publico: { accion: async (cam, p) => { await cam.pausa(1); await cam.enfocar([p.locator("main h1, main h2").first()]); } },
  } },
  necesidad: { ir: "/entidad-inicio", beats: {
    entrar: { accion: async (cam, p) => { await cam.clic(menu(p, "Necesidades"), { pantalla: true }); await cam.clic(p.getByRole("link", { name: /^Publicar (otra|una) necesidad$/ }).first(), { pantalla: true }); await p.locator("#que").waitFor(); } },
    que: { accion: async (cam, p) => {
      const que = p.locator("#que");
      // Las opciones son subcategorías agrupadas por categoría (optgroup «Alimentos» > «No Perecederos (…)»). Se lee la lista que
      // sirve el sitio y se elige por texto: la leche si está, si no los no perecederos; si no hay ninguna, el error dice cuáles hay.
      const opciones = await que.locator("option").evaluateAll((os) => os.map((o) => ({ v: o.value, t: o.textContent.trim() })).filter((o) => o.v));
      const elegida = opciones.find((o) => /leche/i.test(o.t)) || opciones.find((o) => /perecedero/i.test(o.t));
      if (!elegida) throw new Error(`no hay leche ni no perecederos entre: ${opciones.map((o) => o.t).join(" | ")}`);
      const opcion = elegida.v;
      await cam.clic(que); await que.selectOption(opcion);
      await cam.escribir(p.locator("#cuanto"), "40");
      await cam.clic(p.getByLabel("Una sola vez").first());
      await p.locator("#hasta").fill(hoyMas(21));
      await cam.foco([p.locator("#que"), p.locator("#cuanto")], { union: true });
    } },
    motivo: { accion: async (cam, p) => { await cam.escribir(p.locator("#motivo"), "Leche y cacao para la merienda de los chicos"); } },
    publicar: { accion: async (cam, p) => { await cam.clic(boton(p, "Publicar necesidad"), { pantalla: true }); await esperarListo(p, "Publicamos tu necesidad"); },
      resalte: async (cam, p) => { const t = listo(p, "Publicamos tu necesidad"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  "necesidad-publica": { ir: "/publico-entidades", beats: {
    ver: { accion: async (cam, p) => {
      await cam.clic(p.locator("summary").filter({ hasText: "Comedor Los Pibes" }).first());
      const t = p.getByText("Leche y cacao para la merienda de los chicos").first();
      await t.waitFor(); await cam.enfocar([t]); await cam.foco([t]);
    } },
  } },
  "alta-donante": { ir: "/", beats: {
    quiero: { accion: async (cam, p) => { await cam.clic(enlace(p, "Quiero donar"), { pantalla: true }); await p.locator("#email, #username").first().waitFor().catch(() => {}); } },
    registro: { accion: async (cam, p) => {
      const correo = "valeria." + (Date.now() % 100000) + "@demo.donatrack.test";
      if (await p.locator("#email").count()) await cam.escribir(p.locator("#email"), correo, { rapido: true });
      if (await p.locator("#firstName").count()) await cam.escribir(p.locator("#firstName"), "Valeria");
      if (await p.locator("#lastName").count()) await cam.escribir(p.locator("#lastName"), "Prueba");
      // La clave de la cuenta nueva sale de una variable de entorno: no se escribe en el guion.
      for (const c of ["#password", "#password-confirm"]) if (await p.locator(c).count()) await p.locator(c).fill(process.env.DEMO_PASSWORD || "");
      await cam.clic(p.locator("input[type=submit], button[type=submit]").first(), { pantalla: true });
    } },
    perfil: { accion: async (cam, p) => {
      // Después del registro, Keycloak vuelve al cliente: esperar la elección de tipo antes de seguir.
      const tipo = p.getByText("Persona donante").first();
      await tipo.waitFor();
      await cam.clic(tipo);
      await boton(p, "Guardar mi perfil").waitFor();
      const campos = [["^nombre", "Valeria"], ["apellido", "Prueba"], ["documento", "90" + (100000 + (Date.now() % 899999))], ["nacimiento", "1994-05-17"], ["tel[eé]fono", "1155550600"], ["calle|direcci", "Av. Siempre Viva 742"]];
      for (const [et, v] of campos) {
        const l = p.getByLabel(new RegExp(et, "i")).first();
        if (!(await l.count()) || !(await l.isVisible()) || (await l.inputValue())) continue;
        if ((await l.getAttribute("type")) === "date") await l.fill(v); else await cam.escribir(l, v, { rapido: true });
      }
      const terminos = p.getByLabel(/acepto/i).first();
      if ((await terminos.count()) && !(await terminos.isChecked())) await cam.clic(terminos);
    } },
    listo: { accion: async (cam, p) => { await cam.clic(boton(p, "Guardar mi perfil"), { pantalla: true }); await p.getByRole("heading", { name: /Hola, Valeria/ }).first().waitFor(); } },
  } },
  "registrar-donacion": { ir: "/admin-inicio", beats: {
    donaciones: { accion: async (cam, p) => { await cam.clic(menu(p, "Donaciones"), { pantalla: true }); await cam.clic(p.getByText("Registrar donación").first(), { pantalla: true }); } },
    quien: { accion: async (cam, p) => {
      await cam.escribir(p.locator("main form[role=search] input[type=search]").first(), "Fernández");
      await cam.clic(p.locator("form[role=search] button[type=submit]").first(), { pantalla: true });
      await cam.clic(p.locator("main a[href*='admin-donaciones-registrar?donante=']").first(), { pantalla: true });
      // El formulario llega después de un esqueleto de carga: escribir antes perdía lo escrito y el envío no salía.
      await p.getByText("Lucía Fernández").first().waitFor();
      await p.locator("#descripcion").waitFor();
      await p.waitForLoadState("networkidle").catch(() => {});
    } },
    que: { accion: async (cam, p) => {
      await cam.escribir(p.locator("#descripcion"), "Cajas de leche larga vida para el comedor", { rapido: true });
      await cam.escribir(p.locator("#que-1"), "Leche larga vida", { rapido: true });
      await cam.escribir(p.locator("#cantidad-1"), "12");
      await p.locator("#vence-1").fill(hoyMas(120));
      await p.locator("#recepcion").fill(hoyMas(0));
      await cam.foco([p.locator("#que-1"), p.locator("#cantidad-1")], { union: true });
    } },
    listo: { accion: async (cam, p) => { await cam.clic(boton(p, "Registrar donación"), { pantalla: true }); await esperarListo(p, "Registraste la donación"); },
      resalte: async (cam, p) => { const t = listo(p, "Registraste la donación"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  asignacion: { ir: "/admin-inicio", beats: {
    inicio: { accion: async (cam) => { await cam.pausa(1); } },
    correr: { accion: async (cam, p) => { await cam.clic(boton(p, "Correr la asignación"), { pantalla: true, marcar: true }); await enMain(p, "La asignación").waitFor(); } },
    propuestas: { accion: async (cam, p) => {
      const ver = enlace(p, "Ver cuáles son");
      if (await ver.count()) await cam.clic(ver, { pantalla: true });
    } },
    aprobar: { accion: async (cam, p) => {
      const casilla = p.locator("input[type=checkbox][name=propuesta]").first();
      if (await casilla.count()) { await cam.clic(casilla); await cam.clic(boton(p, "Aprobar las elegidas")); }
      else await cam.clic(p.locator("main button").filter({ hasText: "Aprobar" }).first());
      const dlg = p.locator("dialog[open] button, [role=dialog] button").filter({ hasText: "Aprobar" }).first();
      if (await dlg.isVisible().catch(() => false)) await cam.clic(dlg, { pantalla: true });
      await esperarListo(p, "Aprobaste la propuesta");
    }, resalte: async (cam, p) => { const t = listo(p, "Aprobaste la propuesta"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  camion: { ir: "/admin-inicio", beats: {
    camiones: { accion: async (cam, p) => { await cam.clic(menu(p, "Camiones"), { pantalla: true }); } },
    agregar: { accion: async (cam, p) => {
      await cam.clic(p.getByText("Agregar camión").first(), { pantalla: true });
      const patente = "AF" + (100 + (Date.now() % 900)) + "VD";
      await cam.escribir(p.getByLabel(/patente/i).first(), patente);
      await cam.escribir(p.getByLabel(/capacidad/i).first(), "1500", { rapido: true });
      await cam.escribir(p.getByLabel(/volumen/i).first(), "12", { rapido: true });
      const altura = p.getByLabel(/altura/i).first(); if (await altura.count()) await altura.fill("2.8");
      const modelo = p.getByLabel(/modelo|marca/i).first(); if (await modelo.count()) await modelo.fill("Utilitario mediano");
    } },
    // El botón de la página y el del diálogo se llaman igual: se envía con el del diálogo abierto (el otro queda tapado).
    listo: { accion: async (cam, p) => { await cam.clic(p.locator("dialog[open], [role=dialog]").getByRole("button", { name: "Agregar camión" }).first(), { pantalla: true }); await esperarListo(p, "Agregaste el camión"); },
      resalte: async (cam, p) => { const t = listo(p, "Agregaste el camión"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  seguimiento: { ir: "/donante-inicio", beats: {
    detalle: { accion: async (cam, p) => {
      await cam.clic(menu(p, "Donaciones"), { pantalla: true });
      const fila = p.locator("main tr, main li").filter({ hasText: "Comedor Los Pibes" }).filter({ hasText: "En camino" }).first();
      const enlace_ = fila.locator("a").first();
      seguida = (await enlace_.innerText()).trim();
      fs.writeFileSync(ARCHIVO_SEGUIDA, (await enlace_.getAttribute("href")) || "");
      await cam.clic(enlace_, { pantalla: true });
      await cam.clic(p.locator("main a[href*='donante-seguimiento']").first(), { pantalla: true });
      await p.locator(".maplibregl-marker").first().waitFor({ timeout: 15000 }).catch(() => {});
    } },
    mapa: { resalte: async (cam, p) => {
      // El estado ya se resaltó en «detalle»: acá, solo el mapa (estado y mapa juntos no entran en pantalla).
      await cam.foco([p.locator(".maplibregl-map").first()]);
    } },
  } },
  recepcion: { ir: "/entidad-inicio", beats: {
    llega: { accion: async (cam, p) => {
      await cam.clic(menu(p, "Entregas"), { pantalla: true });
      await cam.clic(p.locator("main a[href*='entidad-seguimiento-confirmar']").first(), { pantalla: true });
    } },
    foto: { accion: async (cam, p) => {
      await p.locator("input[type=file]").first().setInputFiles(cam.insumo("foto"));
      await cam.pausa(0.6);
      await cam.escribir(p.getByLabel(/remito/i).first(), "R-0001-" + (1000 + (Date.now() % 9000)));
    } },
    confirmada: { accion: async (cam, p) => { await cam.clic(boton(p, "Confirmar recepción"), { pantalla: true }); await esperarListo(p, "Recepción confirmada"); },
      resalte: async (cam, p) => { const t = listo(p, "Recepción confirmada"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  "problema-entrega": { ir: "/entidad-inicio", beats: {
    problema: { accion: async (cam, p) => {
      // El inicio de la organización se refresca solo («Actualizado hoy…»): si el refresco cae justo en el clic, la tarjeta se
      // reemplaza y el clic se pierde (grabación del 2026-12-14). Si a los 8 s no cambió la dirección, se abre el mismo enlace.
      const enlace = p.locator("main a[href*='entidad-entrega-problema']").first();
      const href = await enlace.getAttribute("href");
      await cam.clic(enlace, { pantalla: true });
      await p.waitForURL(/entidad-entrega-problema/, { timeout: 8000 }).catch(() => p.goto(new URL(href, p.url()).href));
      await p.waitForURL(/entidad-entrega-problema/);
    } },
    // Toda la sección «Qué sigue» (título y datos), no solo el título: lo que se lee es «Todavía sin fecha de nueva salida».
    sigue: { resalte: async (cam, p) => { const t = p.locator("section[aria-labelledby='sigue-titulo']").first(); await t.waitFor(); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  "entregas-publicas": { ir: "/", beats: {
    ver: { accion: async (cam, p) => { await cam.clic(menu(p, "Entregas"), { pantalla: true }); await cam.pausa(1); } },
  } },
  novedad: { ir: "/donante-inicio", beats: {
    campanita: { accion: async (cam, p) => { await cam.clic(p.locator("summary[aria-label^='Notificaciones']").first()); } },
    entregada: { accion: async (cam, p) => {
      await cam.clic(menu(p, "Donaciones"), { pantalla: true });
      // La misma donación que se siguió en «seguimiento» (o, si esa escena no corrió, la más reciente del comedor).
      const href = fs.existsSync(ARCHIVO_SEGUIDA) ? fs.readFileSync(ARCHIVO_SEGUIDA, "utf8").trim() : "";
      const porEnlace = href ? p.locator(`main a[href="${href}"]`).first() : null;
      const fila = p.locator("main tr, main li").filter({ hasText: seguida || "Comedor Los Pibes" }).first();
      await cam.clic(porEnlace && (await porEnlace.count()) ? porEnlace : fila.locator("a").first(), { pantalla: true });
      const t = listo(p, "Entrega confirmada"); await t.waitFor(); await cam.enfocar([t]); await cam.foco([t]);
    } },
    misiones: { accion: async (cam, p) => { await cam.clic(menu(p, "Misiones"), { pantalla: true }); const t = enMain(p, "Sostenedor"); if (await t.count()) { await cam.enfocar([t]); await cam.foco([t]); } } },
  } },
  contacto: { ir: "/publico-contacto", beats: {
    form: { accion: async (cam) => { await cam.pausa(1); } },
    mensaje: { accion: async (cam, p) => {
      const tema = p.getByLabel("Sobre qué es").first();
      if ((await tema.evaluate((e) => e.tagName)) === "SELECT") { await cam.clic(tema); await tema.selectOption({ label: "Una entrega" }); }
      else await cam.clic(p.getByText("Una entrega", { exact: true }).first());
      await cam.escribir(p.locator("#mensaje"), "Hola. Quería saber si la entrega de ayer al comedor llegó completa. Gracias.", { rapido: true });
      await cam.escribir(p.locator("#correo"), "contacto.video@demo.donatrack.test", { rapido: true });
    } },
    enviado: { accion: async (cam, p) => { await cam.clic(boton(p, "Enviar mensaje"), { pantalla: true }); await esperarListo(p, "Recibimos tu mensaje"); },
      resalte: async (cam, p) => { const t = listo(p, "Recibimos tu mensaje"); await cam.enfocar([t]); await cam.foco([t]); } },
  } },
  "novedades-admin": { ir: "/admin-inicio", beats: {
    ver: { accion: async (cam, p) => {
      await cam.clic(p.locator("summary[aria-label^='Notificaciones'], summary[aria-label^='Novedades']").first());
      const todas = p.getByRole("link", { name: /Ver todas las (novedades|notificaciones)/ }).first();
      if (await todas.count()) await cam.clic(todas, { pantalla: true });
      // El título exacto de la fila: con coincidencia parcial agarraba la etiqueta oculta de la casilla de selección. Sin zoom, para
      // que el título «Novedades» de la página siga a la vista.
      const t = p.locator("main").getByText("Nuevo mensaje de contacto", { exact: true }).first();
      await t.waitFor();
      await cam.foco([t]);
    } },
  } },
};

const escenas = {};
for (const e of guion.escenas) {
  if (e.tipo === "pagina") escenas[e.id] = { beats: Object.fromEntries(e.beats.map((b) => [b.id, resaltar(b.id, e.beats.map((x) => x.id))])) };
  else if (e.tipo === "app") escenas[e.id] = app[e.id];
}
module.exports = { escenas };
