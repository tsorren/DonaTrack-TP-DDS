// Las abejas de la portada: las del hero, entre las tres láminas, y las de "Cómo funciona", que van
// de maceta en maceta por los cuatro pasos.
// - Hero (recorridos de la diseñadora del 2026-12-12: path-map.svg, con las tres láminas dibujadas, y
//   path1, 2 y 3.svg con el rótulo de cada tramo): cada abeja da una vuelta cerrada y simple entre las
//   tres láminas, sin rulos chicos. Cada recorrido es la línea media de los tramos rellenos del dibujo
//   (trazos expandidos de unas 3 unidades), encadenada con las líneas finas, suavizada en las uniones,
//   llevada al encuadre de las láminas (x de 4 a 254, y de 2 a 152, el de componentes/huerta.css; la
//   lámina del medio del mapa, 187,61 × 234,54 en x 228,92 y 104,16, cae justo sobre la del hero) y
//   remuestreada cada 2 unidades.
//   Formato: RUTAS tiene un ciclo por abeja, en tramos; cada tramo dice su `capa` y en `d` trae los
//   puntos en décimas de unidad, de a pares x y: el primero del ciclo es absoluto y los demás son
//   diferencias con el anterior.
// - Capas por lámina (data-capa, componentes/huerta.css): las láminas de los costados van en la capa
//   1 y la del medio en la 3. Una abeja "debajo" (capa 0) pasa por detrás de las tres; "entre" (2), por
//   delante de las de los costados y por detrás de la del medio; "encima" (4), por delante de todas.
//   Verde (path1): "entre" en el tramo relleno y "debajo" en la línea fina. Turquesa (path2): "encima"
//   en los dos rellenos y "debajo" en las dos líneas. Rosa (path3): "entre" toda la vuelta. Cada cambio
//   de capa cae fuera de las láminas que hay entre una capa y la otra, con al menos 11 unidades de
//   aire desde el centro de la abeja (más que media diagonal de su caja): la abeja nunca aparece ni
//   desaparece sobre una lámina, la tapa el borde. Los seis cambios del dibujo quedaban algo cerca de
//   alguna lámina y se corrieron de 2 a 8 unidades por el recorrido.
// - Cómo funciona ([data-abejas-camino]): las abejas pasean sobre la copa del árbol del final de la
//   sección con un vaivén suave, más lento que el del hero, cada una con su recorrido. La trayectoria
//   se calcula con la posición real del árbol, así sirve en fila (pantalla ancha) y en columna.
// - Las del hero giran siguiendo el recorrido (docs/interfaz/identidad/fuentes/DonaTrack_Flight
//   logic.svg): la cabeza apunta hacia donde vuelan, en cualquier ángulo, y las alas quedan siempre
//   arriba (hacia la izquierda, el perfil se espeja de arriba abajo). En los tramos casi verticales se
//   ve la abeja desde arriba con las alas abiertas (la pose "giro"), que tapa el cambio de lado. La
//   vista que corresponde cambia con histéresis (entra pasados GIRO_ENTRA grados y sale debajo de
//   GIRO_SALE) y el paso de una a la otra es un rolido falso en 3D de ROLIDO_S (pedido de la diseñadora,
//   2026-12-12: que la de arriba no aparezca de golpe, sin fundidos): la que sale se aplasta hasta
//   quedar de canto y la que entra se abre desde el canto, nunca las dos a la vez. Un morph de los
//   trazos no sirve: las dos vistas son dibujos distintos (otras piezas, otros contornos compuestos,
//   un ojo contra dos). En las vueltas muy cerradas el rolido se da vuelta a mitad de camino.
//   Las de "Cómo funciona" se dan vuelta de lado a lado y se inclinan poco, como antes.
// - El cuerpo se inclina según la concavidad del recorrido (abeja-partes.svg): es un solo cuerpo, el de
//   "arriba", que gira unos 13° hasta la pose de "abajo" cuando la curva se cierra, con un paso suave.
// - Sin fundidos (2026-12-12): la abeja se ve siempre entera; al cambiar de capa no se desvanece, la
//   tarjeta la tapa o la deja ver.
// - Mejora progresiva: sin JavaScript, con "reducir movimiento" o con la pausa, las abejas quedan
//   quietas (las del hero, donde las pone la hoja de estilos, sobre su recorrido y fuera de las
//   láminas; las del camino no se muestran).
// - Se ejecuta una sola vez: la portada lo carga dentro del main, que HTMX puede traer de nuevo.
(() => {
  if (window.raicesAbejas) {
    return;
  }
  window.raicesAbejas = true;
  /* Verde (path1), turquesa (path2) y rosa (path3), en el orden de las abejas del hero. */
  const RUTAS = [
    [
      { capa: "entre", d: "1783 1337 17 10 18 8 18 8 20 5 19 5 20 4 20 2 19 2 20 1 20 0 20 -2 20 -3 20 -4 19 -6 18 -8 17 -10 16 -13 14 -14 13 -15 10 -17 8 -19 7 -19 4 -19 3 -20 1 -20 0 -20 -2 -20 -2 -20 -4 -19 -4 -20 -5 -19 -6 -19 -6 -19 -7 -19 -8 -19 -8 -18 -9 -18 -9 -17 -10 -18 -10 -17 -11 -17 -11 -16 -12 -17 -12 -16 -13 -15 -13 -15 -13 -15 -14 -14 -15 -14 -15 -13 -15 -13 -16 -12 -17 -11 -16 -11 -18 -10 -18 -9 -18 -8 -19 -6 -19 -6 -20 -4 -20 -3 -19 -2 -20 0 -20 0 -20 2 -20 2 -20 2 -20 3 -20 4 -19 3 -20 5 -19 4 -20 5 -19 6 -19 5 -19 6 -19 6 -19 6 -19 7 -19 7 -19 7 -19 7 -18 7 -19 7 -18 8 -19 8 -18 7 -18 8 -19 8 -18 9 -18 8 -18 8 -18 9 -18 9 -18 8 -18 9 -18 9 -18 9 -18 9 -18 10 -17 9 -18 9 -17 10 -18 10 -17 9 -18 10 -17 10 -18 10 -17 10 -18 9 -17 10 -18 9 -18 8 -19 7 -19 8 -18 6 -19 7 -19 6 -20 5 -19 5 -19 5 -20 4 -20 3 -20 3 -19 2 -20 2 -20 0 -20 -1 -20 -1 -20 -3 -20 -4 -19 -5 -19 -7 -18 -9 -17 -9 -17 -12 -15 -13 -14 -14 -13 -15 -11 -17 -10 -17 -9 -18 -8 -18 -6 -19 -6 -20 -4 -19 -4 -20 -2 -20 -2 -19 -2 -20 0 -20 -1 -20 1 -20 0 -20 2 -20 1 -20 2 -20 3 -20 2 -20 4 -20 4 -19 4 -20 5 -19 6 -19 6 -19 7 -19 8 -18 8 -19 9 -17 11 -18 10 -16 12 -17 13 -15 13 -15 15 -14 15 -13 16 -12 16 -11 17 -11 18 -9 18 -8 19 -8 19 -6 19 -6 19 -6 19 -6 19 -5 20 -5 19 -4 20 -3 20 -3 20 -2 20 0 20 1 19 3 20 6 18 8 16 11 15 14 12 16" },
      { capa: "debajo", d: "10 17 8 19 6 19 4 19 5 20 4 19 4 20 4 19 5 20 5 19 5 20 6 19 6 19 6 19 6 19 6 19 7 19 7 18 8 19 8 18 8 19 8 18 9 18 9 18 9 17 10 18 10 17 11 17 11 17 11 16 12 16 12 16 13 15 14 15 14 14 15 13 16 13 17 11 17 9 19 8 19 6 19 4 20 3 20 3 20 1 20 1 20 0 20 0 20 0 20 0 20 1 20 1 20 2 19 3 20 4 19 5 19 7 19 7 18 9 17 11 15 12 15 14 14 14 12 16 12 16 10 17 10 18 9 18 7 18 7 19 5 19 6 20 5 19 5 19 8 20 10 18 12 16 14 14" },
    ],
    [
      { capa: "encima", d: "1914 296 -12 -15 -14 -15 -16 -12 -17 -11 -18 -8 -20 -5 -19 -2 -20 1 -20 3 -19 6 -19 7 -18 10 -17 10 -16 11 -16 12 -15 13 -15 13 -15 14 -14 14 -14 15 -13 15 -13 15 -13 15 -13 15 -13 16 -13 15 -14 15 -13 14 -15 14 -14 13 -16 13 -15 13 -16 12 -17 11 -17 10 -17 10 -18 9 -18 9 -19 8 -19 7 -19 6 -19 5 -19 5 -20 3 -20 3 -20 2 -20 1 -20 1 -20 -1 -20 -1 -19 -2 -20 -3 -20 -3 -20 -5 -19 -5 -19 -5 -19 -6 -19 -7 -18 -8 -18 -10 -17 -11 -15 -12 -15 -13 -14 -14 -14 -15 -12 -16 -12 -16 -10 -17 -10 -18 -9 -17 -9 -19 -7 -18 -7 -19 -6 -19 -5 -19 -5 -20 -4 -19 -3 -20 -3 -20 -2 -20 -1 -20 0 -20 1 -20 3 -20 3 -19 6 -19 7 -19 10 -18 11 -16 14 -15 15 -13 16 -11 18 -9 19 -7 19 -5 20 -3 20 0 20 2 19 5 19 7 18 9 17 10 16 11 16 13 14 14 14 14 13 16 12 16 11 17 10 17 9 18 7 18 6 20" },
      { capa: "debajo", d: "4 19 2 20 1 20 1 20 0 20 2 20 2 20 2 20 3 19 4 20 4 20 4 19 5 20 6 19 5 19 7 19 6 19 7 19 7 19 7 18 7 19 8 18 8 18 9 19 9 18 9 17 9 18 10 17 11 17 11 17 12 15 13 16 14 14 14 15 14 14 15 13 15 14 15 12 16 13 16 12 16 11 17 11 18 10 17 9 18 9 18 8 19 8 19 6 19 6 19 5 20 4 20 3 20 2 20 1 20 1 20 0 20 1 20 1 19 2 20 3 20 2 20 4 19 4 20 4 19 5 20 4 19 6 19 5 20 5 19 6 19 5 20 5 19 5 19 5 20 4 19 4 20 3 20 3 20 2 20 1 20 1 20 -1 20 -2 20 -3 19 -4 19 -7 18 -9" },
      { capa: "encima", d: "16 -11 15 -13 14 -15 12 -16 9 -18 5 -19 1 -20 -3 -20 -8 -18 -12 -16 -16 -13 -17 -9 -20 -5 -19 -2 -20 1 -20 3 -20 5 -18 6 -19 8 -18 9 -17 10 -17 11 -16 12 -15 13 -15 13 -14 14 -14 15 -13 15 -13 15 -13 16 -12 15 -11 17 -11 16 -11 17 -11 17 -11 17 -11 16 -12 17 -12 16 -12 15 -13 16 -13 15 -13 15 -13 15 -14 15 -13 14 -15 14 -15 14 -15 12 -16 12 -17 11 -17 10 -18 10 -18 9 -18 8 -19 7 -19 7 -19 6 -19 5 -19 4 -20 4 -20 3 -20 3 -20 1 -20 1 -20 0 -20 -1 -19 -2 -20 -4 -19 -6 -18 -8 -16 -12 -13 -16 -8 -18 -4 -19 -1 -20 3 -20 5 -19 7 -19 9 -18" },
      { capa: "debajo", d: "10 -18 11 -16 12 -16 14 -15 13 -14 14 -15 14 -14 14 -14 14 -15 14 -14 13 -15 14 -15 13 -14 14 -15 13 -15 14 -15 13 -15 13 -15 13 -15 13 -15 13 -15 13 -16 13 -15 13 -15 13 -16 12 -15 13 -16 12 -16 12 -16 12 -15 12 -16 12 -17 12 -16 11 -16 12 -17 11 -16 11 -17 11 -17 10 -17 10 -17 10 -17 10 -18 9 -18 9 -18 8 -18 8 -18 7 -19 6 -19 6 -19 4 -20 3 -20 1 -19 -1 -20 -4 -20 -6 -19 -8 -20 -10 -18" },
    ],
    [
      { capa: "entre", d: "1786 947 -20 3 -20 2 -20 2 -20 1 -20 1 -20 1 -20 1 -20 0 -20 -1 -20 0 -20 -1 -20 -2 -20 -2 -20 -2 -19 -3 -20 -3 -20 -4 -19 -4 -20 -4 -19 -5 -20 -5 -19 -5 -19 -5 -19 -6 -19 -6 -19 -7 -19 -6 -19 -7 -19 -7 -18 -8 -19 -7 -18 -8 -19 -8 -18 -8 -18 -8 -18 -9 -18 -8 -18 -9 -18 -9 -18 -9 -18 -9 -18 -9 -17 -10 -18 -9 -18 -10 -17 -9 -18 -8 -19 -8 -19 -6 -20 -4 -19 -3 -20 -1 -20 0 -20 2 -20 3 -20 4 -19 6 -19 6 -18 8 -18 9 -17 10 -17 11 -16 12 -16 13 -14 13 -14 15 -12 15 -12 17 -10 17 -9 18 -8 18 -6 19 -4 20 -3 19 -1 20 1 20 2 20 4 20 6 19 7 19 9 18 10 17 10 17 12 16 13 16 13 15 14 14 14 14 15 13 15 13 16 13 16 12 16 12 16 11 17 11 17 11 17 10 18 10 18 9 18 8 18 8 19 7 19 6 19 6 20 4 19 4 20 2 20 1 20 -1 20 -2 20 -3 19 -5 19 -7 18 -8 17 -10 17 -11 15 -13 15 -14 13 -15 11 -16 11 -18 8 -18 7 -18 5 -20 4 -19 3 -20 2 -20 3 -20 3 -20 4 -19 3 -20 4 -20 4 -19 5 -20 4 -19 5 -19 6 -20 6 -19 6 -19 6 -19 7 -18 8 -19 7 -19 8 -18 9 -18 8 -18 9 -18 9 -18 9 -18 9 -18 9 -17 9 -19 8 -18 8 -18 7 -19 7 -18 6 -19 6 -20 5 -19 5 -19 4 -20 3 -20 3 -20 3 -19 2 -20 1 -20 1 -20 1 -20 1 -20 0 -20 1 -20 1 -20 2 -20 3 -20 5 -19 6 -19 9 -18 11 -17 12 -15 15 -14 16 -12 18 -10 18 -8 19 -6 19 -6 20 -4 19 -3 20 -3 20 -1 20 -1 20 -1 20 0 20 1 20 1 20 1 20 2 20 2 20 3 19 3 20 4 19 4 20 5 19 6 19 7 18 7 18 9 18 9 17 10 17 11 16 12 16 13 14 13 14 15 13 15 11 16 11 17 10 18 9 18 8 18 6 19 6 19 5 20 3 19 3 20 1 20 1 20 0 20 -1 20 -2 20 -3 20 -3 19 -4 20 -5 19 -6 19 -6 19 -7 19 -8 19 -8 18 -9 18 -10 17 -10 17 -11 17 -11 17 -12 16 -13 15 -13 15 -14 14 -15 14 -15 13 -15 13 -16 12 -17 11 -17 10 -18 9 -18 8 -19 8 -19 6 -19 5 -20 5 -19 3" },
    ],
  ];
  /* Dónde arranca cada abeja del hero en su vuelta (fracción del ciclo): el mismo punto en que la
     deja quieta la hoja de estilos (.huerta-abeja:nth-of-type), así al arrancar no salta. */
  const FASES_HEROE = [0.5771, 0.0089, 0.4674];
  /* El tamaño de la abeja en unidades del dibujo; velocidad (unidades por segundo) e inclinación. */
  const ABEJA_ANCHO = 14;
  const ABEJA_ALTO = (ABEJA_ANCHO * 37) / 34;
  const VELOCIDAD = 34;
  const INCLINACION = 28;
  /* El giro del hero: RUMBO_S, cuánto tarda la abeja en acomodar la dirección; la pose de giro
     aparece pasados GIRO_ENTRA grados de inclinación sobre la horizontal y se va debajo de
     GIRO_SALE. GIRO_ENTRA era 80 y bajó a 74 con el rolido, así el canto cae antes de la vertical y
     el perfil no llega a verse al revés. */
  const RUMBO_S = 0.12;
  const GIRO_ENTRA = 74;
  const GIRO_SALE = 60;
  /* El paso de una vista a la otra es un rolido falso en 3D sobre el largo del cuerpo: la vista que
     sale se aplasta de arriba abajo hasta quedar de canto y la que entra se abre desde el canto, como
     si la abeja girara sobre sí misma. ROLIDO_S es lo que tarda el rolido entero (de perfil a vista
     desde arriba); EJE_Y, la altura del eje en el dibujo (el centro, alto 12,99), la misma sobre la
     que se espeja el perfil para volar hacia la izquierda. */
  const ROLIDO_S = 0.22;
  const EJE_Y = 12.99 / 2;
  /* CURVA es la curvatura (1/radio, en 1/unidad) a partir de la cual la pose es plena; POSE_S, cuánto
     tarda la pose en acomodarse; VECINO, cuántos puntos a cada lado miden la curva. */
  const CURVA = 1 / 90;
  const POSE_S = 0.18;
  const VECINO = 4;

  const pausa = document.getElementById("pausar-movimiento");
  const reducir = window.matchMedia("(prefers-reduced-motion: reduce)");

  function suave(desde, hasta, x) {
    const u = Math.max(0, Math.min(1, (x - desde) / (hasta - desde)));
    return u * u * (3 - 2 * u);
  }

  /* Hacia dónde se curva el recorrido en cada punto: de 0 (pose de abajo) a 1 (pose de arriba). */
  function concavidades(puntos) {
    const n = puntos.length;
    const poses = new Float32Array(n);
    for (let i = 0; i < n; i++) {
      const [px, py] = puntos[(i - VECINO + n) % n];
      const [cx, cy] = puntos[i];
      const [sx, sy] = puntos[(i + VECINO) % n];
      const tx = sx - px;
      const ty = sy - py;
      const largo = Math.hypot(tx, ty) || 1;
      /* La normal de la curva (segunda diferencia sin su parte tangente) y su componente vertical:
         en pantalla y crece hacia abajo, así que una normal hacia arriba es una curva que se abre
         hacia arriba. */
      const ax = sx + px - 2 * cx;
      const ay = sy + py - 2 * cy;
      const a = (ax * tx + ay * ty) / (largo * largo);
      const ny = ay - a * ty;
      const curvatura = (-ny * 4) / (largo * largo);
      poses[i] = suave(-1, 1, curvatura / CURVA);
    }
    return poses;
  }

  /* Un punto del ciclo para la fracción t (0 a 1): posición, dirección, capa y pose. La capa es la
     del punto de atrás, sin mezclas: cambia de un cuadro al otro. */
  function punto(ruta, t) {
    const n = ruta.puntos.length;
    const f = (((t % 1) + 1) % 1) * n;
    const i = Math.floor(f) % n;
    const j = (i + 1) % n;
    const u = f - Math.floor(f);
    const [ax, ay] = ruta.puntos[i];
    const [bx, by] = ruta.puntos[j];
    const k = (i + 3) % n;
    return {
      x: ax + (bx - ax) * u,
      y: ay + (by - ay) * u,
      dx: ruta.puntos[k][0] - ax,
      dy: ruta.puntos[k][1] - ay,
      capa: ruta.capas ? ruta.capas[i] : null,
      pose: ruta.poses[i] + (ruta.poses[j] - ruta.poses[i]) * u,
    };
  }

  /* La pose del cuerpo: 1 es la de "arriba" (abeja-arriba.svg), 0 la de "abajo". Las dos poses son el
     mismo cuerpo inclinado unos 13° más o menos (la cola baja y la cabeza sube), así que se dibuja uno
     solo, el de arriba, y se lo gira y corre hacia la de abajo: nunca hay dos cuerpos a la vez ni
     transparencias. Las alas no cambian. */
  const GIRO = 13.3;
  const CENTRO_ARRIBA = "5.11 8.26";
  const CORRIDA = [-0.1, 0.86];
  function posar(abeja, pose) {
    const cuerpo = abeja.querySelector('[data-cuerpo="arriba"]');
    if (!cuerpo) {
      return;
    }
    const resto = 1 - pose;
    cuerpo.setAttribute(
      "transform",
      `translate(${(CORRIDA[0] * resto).toFixed(3)} ${(CORRIDA[1] * resto).toFixed(3)}) rotate(${(-GIRO * resto).toFixed(2)} ${CENTRO_ARRIBA})`,
    );
  }

  /* Una abeja en reposo, como la deja la hoja de estilos: sin posición, giro, capa ni vista puestos a
     mano y con la pose de "arriba". */
  function reposo(abeja) {
    abeja.removeAttribute("style");
    delete abeja.dataset.capa;
    abeja.querySelectorAll("[data-cuerpo]").forEach((cuerpo) => cuerpo.removeAttribute("transform"));
    abeja.querySelectorAll("[data-pose]").forEach((vista) => {
      vista.removeAttribute("transform");
      vista.style.removeProperty("opacity");
    });
  }

  /* Aplasta una vista de arriba abajo sobre el eje del cuerpo: 1 es la vista entera, 0 de canto y -1
     espejada (el perfil hacia la izquierda). */
  function aplastar(vista, escala) {
    vista.setAttribute("transform", `matrix(1 0 0 ${escala.toFixed(3)} 0 ${(EJE_Y * (1 - escala)).toFixed(3)})`);
  }

  /* La abeja apunta a `rumbo` (grados, 0 hacia la derecha, en sentido de las agujas). `estado` guarda
     la vista que corresponde (`giro`, con histéresis), el lado del perfil y el `rolido`: de 0 (de
     perfil) a 1 (desde arriba), que avanza hacia la vista que corresponde en ROLIDO_S y, si la vuelta
     es tan cerrada que la vista cambia otra vez antes de terminar, se da vuelta desde donde está, sin
     saltos. Cada vista se ve con el alto del coseno del ángulo de rolido, como un giro parejo en 3D:
     el perfil hasta la mitad y la de arriba desde la mitad, las dos de canto en el cambio, así nunca
     se ven las dos a la vez ni hay transparencias a medias. */
  function girar(abeja, rumbo, estado, dt) {
    const perfil = abeja.querySelector('[data-pose="perfil"]');
    const giro = abeja.querySelector('[data-pose="giro"]');
    const radianes = (rumbo * Math.PI) / 180;
    const coseno = Math.cos(radianes);
    const inclinacion = (Math.acos(Math.min(1, Math.abs(coseno))) * 180) / Math.PI;
    const izquierda = coseno < 0;
    if (estado.giro === null) {
      estado.giro = inclinacion > GIRO_ENTRA;
      estado.izquierda = izquierda;
      estado.rolido = estado.giro ? 1 : 0;
    } else if (estado.giro ? inclinacion < GIRO_SALE : inclinacion > GIRO_ENTRA) {
      estado.giro = !estado.giro;
    }
    /* Si el perfil quedó mirando al otro lado, rola al menos hasta ponerse de canto para darse
       vuelta: un tonel, sin la vista de arriba si la vuelta no la pide. */
    const objetivo = estado.giro || izquierda !== estado.izquierda ? 1 : 0;
    const paso = dt / ROLIDO_S;
    estado.rolido = objetivo > estado.rolido ? Math.min(objetivo, estado.rolido + paso) : Math.max(objetivo, estado.rolido - paso);
    const deCanto = estado.rolido >= 0.5;
    /* Con el perfil oculto, el lado sigue al rumbo sin que se vea. */
    if (deCanto) {
      estado.izquierda = izquierda;
    }
    const alto = Math.cos(Math.PI * estado.rolido);
    abeja.style.transform = `rotate(${rumbo.toFixed(2)}deg)`;
    if (perfil) {
      aplastar(perfil, deCanto ? 0 : alto * (estado.izquierda ? -1 : 1));
      perfil.style.opacity = deCanto ? "0" : "1";
    }
    if (giro) {
      aplastar(giro, deCanto ? -alto : 0);
      giro.style.opacity = deCanto ? "1" : "0";
    }
  }

  /* Una bandada: abejas que recorren rutas en un contenedor. `colocar(abeja, p)` las ubica (cada
     bandada mide distinto); `rutas()` devuelve las rutas vigentes (se rehacen al cambiar el tamaño).
     `gira`: la abeja sigue el recorrido en cualquier ángulo (hero); si no, se da vuelta de lado a lado
     y se inclina hasta INCLINACION. */
  function bandada(contenedor, abejas, rutas, fases, colocar, gira = false) {
    const poses = abejas.map(() => null);
    const rumbos = abejas.map(() => null);
    const vistas = abejas.map(() => ({ giro: null, izquierda: false, rolido: 0 }));
    let tiempo = 0;
    let anterior = null;
    let pedido = null;

    function ubicar(abeja, i, t, dt) {
      const lista = rutas();
      if (lista.length === 0) {
        return;
      }
      const ruta = lista[i % lista.length];
      const p = punto(ruta, fases[i % fases.length] + t / ruta.duracion);
      colocar(abeja, p);
      if (gira) {
        const hacia = (Math.atan2(p.dy, p.dx) * 180) / Math.PI;
        if (rumbos[i] === null) {
          rumbos[i] = hacia;
        } else {
          const diferencia = ((((hacia - rumbos[i]) % 360) + 540) % 360) - 180;
          rumbos[i] += diferencia * (1 - Math.exp(-dt / RUMBO_S));
        }
        girar(abeja, rumbos[i], vistas[i], dt);
      } else {
        const haciaIzquierda = p.dx < 0;
        let angulo = (Math.atan2(p.dy, Math.abs(p.dx) || 0.001) * 180) / Math.PI;
        angulo = Math.max(-INCLINACION, Math.min(INCLINACION, angulo));
        abeja.style.transform = `scaleX(${haciaIzquierda ? -1 : 1}) rotate(${angulo}deg)`;
      }
      if (p.capa) {
        abeja.dataset.capa = p.capa;
      }
      const pose = poses[i] === null ? p.pose : poses[i] + (p.pose - poses[i]) * (1 - Math.exp(-dt / POSE_S));
      poses[i] = pose;
      posar(abeja, pose);
    }

    function cuadro(ahora) {
      const dt = anterior === null ? 0 : Math.min(ahora - anterior, 100) / 1000;
      tiempo += dt;
      anterior = ahora;
      abejas.forEach((abeja, i) => ubicar(abeja, i, tiempo, dt));
      pedido = requestAnimationFrame(cuadro);
    }

    function quieto() {
      return reducir.matches || (pausa && pausa.checked);
    }

    function actualizar() {
      if (quieto()) {
        if (pedido !== null) {
          cancelAnimationFrame(pedido);
          pedido = null;
          anterior = null;
        }
        /* Con "reducir movimiento" quedan quietas donde las pone la hoja de estilos; con la pausa,
           donde estaban. */
        if (reducir.matches) {
          abejas.forEach(reposo);
          poses.fill(null);
          vistas.forEach((vista) => {
            vista.giro = null;
          });
          contenedor.dataset.abejas = "quietas";
        }
        return;
      }
      if (pedido === null) {
        contenedor.dataset.abejas = "vuelan";
        pedido = requestAnimationFrame(cuadro);
      }
    }

    /* Con la pausa desde el principio, quedan quietas; si se pausa en vuelo, quedan donde estaban. */
    if (!quieto()) {
      contenedor.dataset.abejas = "vuelan";
      abejas.forEach((abeja, i) => ubicar(abeja, i, 0, 0));
    }
    pausa?.addEventListener("change", actualizar);
    reducir.addEventListener("change", actualizar);
    actualizar();
  }

  /* --- Hero: las tres láminas ------------------------------------------------------------------ */
  const X0 = 4;
  const Y0 = 2;
  const ANCHO = 250;
  const ALTO = 150;
  const laminas = document.querySelector("[data-abejas]");
  if (laminas) {
    const rutasHeroe = RUTAS.map((tramos) => {
      const puntos = [];
      const capas = [];
      let x = 0;
      let y = 0;
      tramos.forEach(({ capa, d }) => {
        const numeros = d.split(" ").map(Number);
        for (let i = 0; i < numeros.length; i += 2) {
          x += numeros[i];
          y += numeros[i + 1];
          puntos.push([x / 10, y / 10]);
          capas.push(capa);
        }
      });
      return {
        puntos,
        capas,
        poses: concavidades(puntos),
        duracion: (puntos.length * 2) / VELOCIDAD,
      };
    });
    bandada(laminas, [...laminas.querySelectorAll(".huerta-abeja")], () => rutasHeroe, FASES_HEROE, (abeja, p) => {
      abeja.style.left = `${((p.x - X0 - ABEJA_ANCHO / 2) / ANCHO) * 100}%`;
      abeja.style.top = `${((p.y - Y0 - ABEJA_ALTO / 2) / ALTO) * 100}%`;
    }, true);
  }

  /* --- Cómo funciona: de maceta en maceta ------------------------------------------------------ */
  const camino = document.querySelector("[data-abejas-camino]");
  if (camino) {
    const abejasCamino = [...camino.querySelectorAll(".huerta-abeja")];
    const arbol = camino.querySelector(".huerta-como-arbol");
    let rutasCamino = [];
    let escala = 1;

    /* Más lentas que las del hero (unidades por segundo) y, en las curvas cerradas, todavía más. */
    const VELOCIDAD_CAMINO = 20;
    const FRENO_EN_CURVA = 0.45;
    /* Un recorrido por abeja, en unidades de la copa (de -1 a 1): un vaivén de lado a lado (el seno
       de base) con armónicos que lo tuercen. Sin rulos (2026-12-12), como las del hero. */
    const VUELOS = [
      {
        x: [[1, 0.82, 0], [3, 0.16, 1.1], [5, 0.06, 0.4]],
        y: [[2, 0.42, 0.3], [1, 0.22, 2.0], [3, 0.12, 0.9]],
      },
      {
        x: [[1, 0.78, 2.4], [2, 0.14, 0.7], [4, 0.07, 1.9]],
        y: [[2, 0.38, 1.6], [1, 0.26, 0.2], [3, 0.1, 2.6]],
      },
    ];

    function armonicos(lista, a) {
      return lista.reduce((suma, [k, amplitud, fase]) => suma + amplitud * Math.sin(k * a + fase), 0);
    }

    /* El recorrido muestreado fino y después remuestreado por distancia: cada 2 unidades en lo recto
       y más juntos en las curvas cerradas, así la abeja afloja en las vueltas. */
    function vuelo(forma, centro, radioX, radioY) {
      const finos = [];
      const muestras = 900;
      for (let i = 0; i < muestras; i++) {
        const a = (i / muestras) * Math.PI * 2;
        const x = armonicos(forma.x, a);
        const y = armonicos(forma.y, a);
        finos.push([centro[0] + x * radioX, centro[1] + y * radioY]);
      }
      const puntos = [finos[0]];
      let falta = 2;
      for (let i = 1; i <= muestras; i++) {
        const [ax, ay] = finos[i - 1];
        const [bx, by] = finos[i % muestras];
        const [cx, cy] = finos[(i + 1) % muestras];
        const giro = Math.abs(Math.atan2((bx - ax) * (cy - by) - (by - ay) * (cx - bx), (bx - ax) * (cx - bx) + (by - ay) * (cy - by)));
        const paso = 2 * (1 - FRENO_EN_CURVA * suave(0.02, 0.12, giro));
        falta -= Math.hypot(bx - ax, by - ay);
        if (falta <= 0 && i < muestras) {
          puntos.push([bx, by]);
          falta = paso;
        }
      }
      return { puntos, poses: concavidades(puntos), duracion: (puntos.length * 2) / VELOCIDAD_CAMINO };
    }

    function rehacer() {
      const caja = camino.getBoundingClientRect();
      const ancho = abejasCamino[0].getBoundingClientRect().width || 40;
      escala = ancho / ABEJA_ANCHO;
      if (!arbol || escala <= 0) {
        rutasCamino = [];
        return;
      }
      /* La copa: la mitad de arriba del árbol, un poco más ancha que el dibujo. */
      const r = arbol.getBoundingClientRect();
      const centro = [(r.left + r.width / 2 - caja.left) / escala, (r.top + r.height * 0.36 - caja.top) / escala];
      const radioX = (r.width / 2 + ancho) / escala;
      const radioY = (r.height * 0.34) / escala;
      rutasCamino = VUELOS.map((forma) => vuelo(forma, centro, radioX, radioY));
    }

    if (abejasCamino.length > 0 && arbol) {
      rehacer();
      new ResizeObserver(rehacer).observe(camino);
      bandada(camino, abejasCamino, () => rutasCamino, [0, 0.4], (abeja, p) => {
        abeja.style.left = `${(p.x - ABEJA_ANCHO / 2) * escala}px`;
        abeja.style.top = `${(p.y - ABEJA_ALTO / 2) * escala}px`;
      });
    }
  }
})();
