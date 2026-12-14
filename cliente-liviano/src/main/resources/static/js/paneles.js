// Cambiar de panel sin recargar ni volver arriba (ronda 2026-11-10). Lo carga interaccion.html en los
// tres layouts, junto con HTMX; los formularios y enlaces con hx-boost="true" ya los maneja HTMX (ver
// el comentario de interaccion.html). Acá, lo que HTMX no hace solo:
// - Los filtros [data-al-cambiar] se envían al tocar una opción o un interruptor con el mouse o el
//   dedo. Con el teclado no: las flechas recorren las opciones sin cambiar el panel (WCAG 3.2.2) y se
//   confirma con el botón del formulario, que queda siempre a la vista. Se escucha en el documento,
//   así sirve también para los formularios que llegan en un panel nuevo.
// - La entrada de la página en el historial se marca como de HTMX: así, al volver con Atrás hasta la
//   página tal como se abrió, HTMX la trae de nuevo (sin la marca, solo cambiaba la dirección).
// - Los menús desplegables (<details>: la cuenta, la campanita y las pastillas de filtro) se cierran al tocar afuera,
//   con Esc (el foco vuelve a su botón) y al pasar el foco a otro lado; abrir uno cierra el que
//   estaba abierto. Sin JavaScript abren y cierran solo con su botón, como un <details> común.
// - Los menús que quedaron abiertos se cierran al llegar el panel nuevo.
// - La campanita (R11-29, componentes/campanita.html) pide su lista cada vez que se abre: el toggle del <details>
//   dispara campanita:abrir, que es el hx-trigger de su hx-get. Si la respuesta llega con el
//   desplegable ya cerrado, se descarta.
// - Algo elegido que se suelta (R11-37, la maceta de Misiones): el enlace con [data-suelta] es el que
//   lo suelta; con JavaScript, tocar afuera (en un lugar sin enlace, botón ni campo, y fuera de lo que
//   lleva [data-suelta-adentro]) o apretar Esc lo toca, así vale lo mismo que el enlace y HTMX lo
//   maneja igual. Si había un menú o una ventana abiertos, el toque o la tecla se ocupan solo de
//   ellos. Sin JavaScript queda el enlace.
// - La barra de las listas (componentes/listado): un menú de pastilla o el panel "Más filtros" que
//   se cierra sin aplicar (con Esc, tocando afuera o abriendo otro) vuelve a lo que estaba aplicado,
//   así lo que se tocó y no se aplicó no viaja con el próximo envío. Sin JavaScript queda como se
//   dejó.
// - La línea de la barra (ajuste de la diseñadora del 2026-12-12): lo que no entra pasa de a uno, del
//   último al primero, a una tarjeta al principio del panel "Más filtros" (la pastilla con menú, como
//   una sección con sus mismos radios; la de sí o no, como un renglón enlace), y vuelve cuando hay
//   lugar. "Más filtros" suma lo elegido que pasó. Al abrir el panel, sus secciones se despliegan y
//   se pliegan de la última hacia arriba solo si no entran; la primera queda desplegada.
// - Las tablas plegables (.tabla[data-movil="plegable"], pulido del 2026-12-12): en el celular cada
//   fila muestra solo su título y su estado, y un botón (.tabla-plegar) despliega el resto. El botón y
//   el pliegue los pone este script: sin JavaScript la fila se ve entera, como la tabla apilada de
//   siempre. Desde 56 em el botón no se ve y la tabla es una tabla (componentes/tabla.css).
if (!history.state) {
  history.replaceState({ htmx: true }, "", location.href);
}

document.addEventListener(
  "toggle",
  (evento) => {
    const caja = evento.target;
    if (evento.newState !== "closed" || !caja.matches?.(".listado-menu, .listado-panel")) return;
    caja.querySelectorAll("input").forEach((campo) => {
      if (campo.type === "radio" || campo.type === "checkbox") {
        campo.checked = campo.defaultChecked;
      } else {
        campo.value = campo.defaultValue;
      }
    });
  },
  true,
);

let conPuntero = false;
let solicitudesEnCurso = 0;
let temporizadorIndicador;
const CLAVE_PISTAS = "donatrack_pistas";

function indicadorCarga(visible) {
  const indicador = document.getElementById("indicador-carga");
  if (indicador) indicador.setAttribute("aria-hidden", visible ? "false" : "true");
}

// Lo que se va a reemplazar, mientras llega (esqueletos en uso real, tanda 2, 2026-12-13): pasados
// los mismos 300 ms, la parte queda ocupada (aria-busy) y carga.css dibuja el esqueleto encima.
const esperando = new Set();

function marcarEsperando(destino, ocupado) {
  if (!destino?.setAttribute) return;
  if (ocupado) {
    destino.setAttribute("aria-busy", "true");
    destino.dataset.esperando = "si";
    esperando.add(destino);
  } else {
    destino.removeAttribute("aria-busy");
    delete destino.dataset.esperando;
    esperando.delete(destino);
  }
}

document.addEventListener("htmx:beforeRequest", (evento) => {
  solicitudesEnCurso += 1;
  const destino = evento.detail?.target;
  if (solicitudesEnCurso === 1) {
    clearTimeout(temporizadorIndicador);
    temporizadorIndicador = setTimeout(() => {
      indicadorCarga(true);
      marcarEsperando(destino, true);
    }, 300);
  }
});

document.addEventListener("htmx:afterRequest", () => {
  solicitudesEnCurso = Math.max(0, solicitudesEnCurso - 1);
  if (solicitudesEnCurso === 0) {
    clearTimeout(temporizadorIndicador);
    indicadorCarga(false);
    [...esperando].forEach((destino) => marcarEsperando(destino, false));
  }
});

function pistasCerradas() {
  const cookie = document.cookie.split("; ").find((parte) => parte.startsWith(`${CLAVE_PISTAS}=`));
  if (!cookie) return new Set();
  return new Set(decodeURIComponent(cookie.slice(CLAVE_PISTAS.length + 1)).split(",").filter(Boolean));
}

function actualizarPistas() {
  const cerradas = pistasCerradas();
  document.querySelectorAll("[data-pista]").forEach((pista) => {
    const cerrada = cerradas.has(pista.dataset.pistaId);
    pista.hidden = cerrada;
    pista.setAttribute("aria-hidden", String(cerrada));
  });
}

function cerrarPista(pista) {
  const cerradas = pistasCerradas();
  cerradas.add(pista.dataset.pistaId);
  document.cookie = `${CLAVE_PISTAS}=${encodeURIComponent([...cerradas].join(","))}; Max-Age=31536000; Path=/; SameSite=Lax`;
  actualizarPistas();
}

document.addEventListener("click", (evento) => {
  const boton = evento.target.closest("[data-pista-cerrar]");
  const pista = boton && boton.closest("[data-pista]");
  if (pista) cerrarPista(pista);
});

document.addEventListener("DOMContentLoaded", actualizarPistas);
document.addEventListener("htmx:afterSettle", actualizarPistas);

document.addEventListener("pointerdown", () => {
  conPuntero = true;
});
document.addEventListener("keydown", () => {
  conPuntero = false;
});
document.addEventListener("change", (evento) => {
  const formulario = evento.target.closest("form[data-al-cambiar]");
  if (formulario && conPuntero && ["radio", "checkbox"].includes(evento.target.type)) {
    formulario.requestSubmit();
  }
});

const MENUS = "details.navegacion-cuenta, details.campanita, details.filtros-pildora";
const ABIERTO = `details.navegacion-cuenta[open], details.campanita[open], details.filtros-pildora[open], dialog[open]${
  CSS.supports("selector(:popover-open)") ? ", :popover-open" : ""
}`;
const ELEMENTO_DE_USO = "a, button, summary, input, select, textarea, label, [data-suelta-adentro]";

function soltarLoElegido() {
  document.querySelector("a[data-suelta]")?.click();
}

// Se anota al empezar el toque, antes de que el menú abierto se cierre: ese toque es solo para
// cerrarlo.
let habiaAlgoAbierto = false;
document.addEventListener("pointerdown", () => {
  habiaAlgoAbierto = document.querySelector(ABIERTO) !== null;
});
// Un toque (no un arrastre para desplazar) en un lugar sin nada que hacer suelta lo elegido.
document.addEventListener("click", (evento) => {
  if (evento.button === 0 && !habiaAlgoAbierto && !evento.target.closest(ELEMENTO_DE_USO)) {
    soltarLoElegido();
  }
  habiaAlgoAbierto = false;
});

function cerrarMenus(excepto) {
  document.querySelectorAll(MENUS).forEach((menu) => {
    if (menu.open && menu !== excepto) {
      menu.open = false;
    }
  });
}

// Tocar (mouse, dedo o lápiz) fuera de un menú abierto lo cierra. El botón de otro menú también es
// "afuera": abrirlo cierra el anterior. El botón del propio menú lo abre y lo cierra el navegador.
document.addEventListener("pointerdown", (evento) => {
  cerrarMenus(evento.target.closest(MENUS));
});
document.addEventListener("keydown", (evento) => {
  if (evento.key !== "Escape") {
    return;
  }
  const conElFoco = document.activeElement?.closest(MENUS);
  const estabaAbierto = conElFoco?.open;
  const habiaAlgo = document.querySelector(ABIERTO) !== null;
  cerrarMenus(null);
  if (estabaAbierto) {
    conElFoco.querySelector("summary")?.focus();
  }
  if (!habiaAlgo) {
    soltarLoElegido();
  }
});
// Al pasar el foco a otro elemento de la página (con Tab, por ejemplo) el menú se cierra. Se decide
// después del evento, cuando el foco ya llegó a destino: cerrar en medio del cambio de foco hacía caer
// el navegador al tocar el título de un menú de filtro. Sin destino (otra ventana o un toque en un
// lugar sin foco) no se cierra: de lo segundo se ocupa pointerdown.
document.addEventListener("focusout", (evento) => {
  const menu = evento.target.closest(MENUS);
  if (!menu || !evento.relatedTarget) {
    return;
  }
  setTimeout(() => {
    if (menu.open && !menu.contains(document.activeElement)) {
      menu.open = false;
    }
  }, 0);
});
// La lista de la campanita llega por HTMX adentro del propio menú: ese intercambio no lo cierra.
document.addEventListener("htmx:afterSettle", (evento) => {
  if (evento.target instanceof Element && evento.target.closest(MENUS)) {
    return;
  }
  cerrarMenus(null);
});

// El toggle no burbujea: se escucha en la captura.
document.addEventListener(
  "toggle",
  (evento) => {
    const campanita = evento.target;
    if (campanita instanceof HTMLDetailsElement && campanita.matches(".campanita") && campanita.open) {
      globalThis.htmx?.trigger(campanita, "campanita:abrir");
    }
  },
  true,
);
document.addEventListener("htmx:beforeSwap", (evento) => {
  const campanita = evento.detail.elt?.closest?.("details.campanita");
  if (campanita && !campanita.open) {
    evento.detail.shouldSwap = false;
  }
});

// Tablas plegables: cada fila empieza plegada, con su botón al final del título.
function plegarTablas() {
  document.querySelectorAll('.tabla[data-movil="plegable"] tbody tr:not([data-plegada])').forEach((fila) => {
    const titulo = fila.querySelector(':scope > th[scope="row"]');
    if (!titulo) {
      return;
    }
    fila.dataset.plegada = "si";
    const boton = document.createElement("button");
    boton.type = "button";
    boton.className = "tabla-plegar";
    boton.setAttribute("aria-expanded", "false");
    boton.setAttribute("aria-label", `Ver los datos de ${titulo.textContent.replace(/\s+/g, " ").trim()}`);
    titulo.append(boton);
  });
}
document.addEventListener("DOMContentLoaded", plegarTablas);
document.addEventListener("htmx:afterSettle", plegarTablas);
document.addEventListener("click", (evento) => {
  const boton = evento.target.closest?.(".tabla-plegar");
  if (!boton) {
    return;
  }
  const fila = boton.closest("tr");
  const abierta = fila.dataset.plegada === "si";
  fila.dataset.plegada = abierta ? "no" : "si";
  boton.setAttribute("aria-expanded", String(abierta));
});

// La línea de la barra: lo que no entra pasa al panel "Más filtros" y vuelve cuando hay lugar.
function devolverALaLinea(panel) {
  panel.querySelectorAll("[data-gemela]").forEach((gemela) => {
    const original = document.getElementById(gemela.dataset.gemela);
    const menu = original && document.getElementById(original.getAttribute("popovertarget"));
    const opciones = gemela.querySelector(".listado-opciones");
    if (menu && opciones) {
      const leyenda = opciones.querySelector("legend");
      leyenda?.classList.remove("solo-lectores");
      menu.prepend(opciones);
    }
    if (original) {
      original.hidden = false;
    }
  });
  panel.querySelector("[data-gemelas]")?.remove();
}

function pasarAlPanel(pastilla, tarjeta) {
  const menu = document.getElementById(pastilla.getAttribute("popovertarget"));
  const opciones = menu?.querySelector(".listado-opciones");
  let gemela;
  if (opciones) {
    gemela = document.createElement("details");
    gemela.className = "listado-seccion";
    gemela.open = true;
    const resumen = document.createElement("summary");
    const nombre = document.createElement("span");
    const valor = document.createElement("span");
    const leyenda = opciones.querySelector("legend");
    nombre.textContent = leyenda?.textContent.trim() ?? "";
    valor.className = "listado-valor";
    valor.textContent = opciones.querySelector("input:checked + span")?.textContent.trim() ?? "";
    leyenda?.classList.add("solo-lectores");
    resumen.append(nombre, valor);
    gemela.append(resumen, opciones);
  } else {
    gemela = pastilla.cloneNode(true);
    gemela.removeAttribute("id");
    gemela.className = "listado-opcion";
  }
  gemela.dataset.gemela = pastilla.id;
  pastilla.hidden = true;
  tarjeta.prepend(gemela);
}

function contarElegidos(boton, panel) {
  const base = Number(boton.dataset.base ?? 0);
  const pasados = [...panel.querySelectorAll("[data-gemela]")].filter((gemela) => {
    const original = document.getElementById(gemela.dataset.gemela);
    return original?.dataset.elegida === "si" || original?.getAttribute("aria-current") === "true";
  }).length;
  const total = base + pasados;
  boton.querySelector(".listado-contador")?.remove();
  if (total > 0) {
    const contador = document.createElement("span");
    const lectores = document.createElement("span");
    contador.className = "listado-contador";
    lectores.className = "solo-lectores";
    lectores.textContent = total === 1 ? " elegido" : " elegidos";
    contador.append(String(total), lectores);
    boton.append(contador);
    boton.dataset.elegida = "si";
  } else {
    delete boton.dataset.elegida;
  }
}

function acomodarLinea(barra) {
  const linea = barra.querySelector(":scope > .listado-linea");
  const panel = barra.querySelector(":scope > .listado-panel");
  const boton = panel && linea?.querySelector(`[popovertarget="${panel.id}"]`);
  if (!boton || panel.matches(":popover-open")) {
    return;
  }
  if (boton.dataset.base === undefined) {
    boton.dataset.base = boton.querySelector(".listado-contador")?.firstChild?.textContent ?? "0";
  }
  devolverALaLinea(panel);
  const movibles = [...linea.querySelectorAll(":scope > .listado-pastilla")].filter((p) => p !== boton);
  movibles.forEach((pastilla, i) => {
    pastilla.id ||= `${panel.id}-pastilla-${i}`;
  });
  let tarjeta = null;
  while (linea.scrollWidth > linea.clientWidth + 1 && movibles.length > 0) {
    if (!tarjeta) {
      tarjeta = document.createElement("div");
      tarjeta.className = "listado-tarjeta";
      tarjeta.dataset.gemelas = "";
      panel.querySelector(".listado-panel-cuerpo")?.prepend(tarjeta);
    }
    pasarAlPanel(movibles.pop(), tarjeta);
  }
  contarElegidos(boton, panel);
}

const anchosDeBarras = new WeakMap();
const observadorDeBarras = new ResizeObserver((entradas) => {
  entradas.forEach(({ target, contentRect }) => {
    if (anchosDeBarras.get(target) !== contentRect.width) {
      anchosDeBarras.set(target, contentRect.width);
      requestAnimationFrame(() => acomodarLinea(target));
    }
  });
});
function observarBarras() {
  // Suelta las barras que HTMX reemplazó y observa las de ahora.
  observadorDeBarras.disconnect();
  document.querySelectorAll("form.listado").forEach((barra) => observadorDeBarras.observe(barra));
}
document.addEventListener("DOMContentLoaded", observarBarras);
document.addEventListener("htmx:afterSettle", observarBarras);

// Al abrir el panel: todas las secciones desplegadas; si no entran, se pliegan de la última hacia
// arriba hasta que entren, y la primera queda siempre desplegada.
document.addEventListener(
  "toggle",
  (evento) => {
    const panel = evento.target;
    if (evento.newState !== "open" || !panel.matches?.(".listado-panel")) return;
    const cuerpo = panel.querySelector(".listado-panel-cuerpo");
    const secciones = [...cuerpo.querySelectorAll("details.listado-seccion")];
    secciones.forEach((seccion) => {
      seccion.open = true;
    });
    for (let i = secciones.length - 1; i > 0 && cuerpo.scrollHeight > cuerpo.clientHeight; i--) {
      secciones[i].open = false;
    }
  },
  true,
);
