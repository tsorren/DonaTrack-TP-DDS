// Qué muestra cada página de escena del video. `node paginas.cjs` arma paginas/<id>.html y controla que cada beat de la escena
// (guion.json) tenga su elemento con data-beat. Tipos:
// - lamina: una lámina de docs/entrega-final/laminas a lo ancho; `objetivos` = { beat: nombre o nombres de componentes }.
// - problema: a la izquierda html y/o una lámina recortada (`zona` = x, y, ancho, alto en px del SVG de 1920×1080); a la
//   derecha las tarjetas problema, mitigación y costo (o `tarjetas`) y los atributos de calidad.
// - codigo: editores con líneas reales (`archivo`, `desde`, `hasta`, `marcas` = { beat: [desde, hasta] }).
// - html: el cuerpo tal cual.
// Regla de la cámara: nada en x > 1140 e y > 549 (px CSS de 1366×672).
"use strict";
const fs = require("fs");
const path = require("path");
// Capturas reales (insumos/): si están, la escena las muestra; si no, queda lo de antes, con el mismo beat y la misma duración.
const INSUMOS = path.join(__dirname, "insumos");
const insumo = (nombre) => fs.existsSync(path.join(INSUMOS, nombre));
const escHtml = (x) => String(x).replace(/&/g, "&amp;").replace(/</g, "&lt;");
// La salida de scripts/swarm/humo-jwt.sh (target/swarm/evidencia-humo-jwt.md): las filas de la tabla con 401, 200 o 403.
function salidaHumo() {
  if (!insumo("humo-jwt.md")) return "";
  const filas = fs.readFileSync(path.join(INSUMOS, "humo-jwt.md"), "utf8").split(/\r?\n/)
    .filter((l) => /^\|.*\|\s*(401|200|403)\s*\|/.test(l)).slice(0, 8)
    .map((l) => l.split("|").map((c) => c.trim()).filter(Boolean).join("   "));
  return `<div class="editor terminal" data-beat="prueba"><div class="pestana"><span>humo-jwt.sh</span><span>salida en el servidor de Azure</span></div>
  <div class="codigo">${filas.map((l) => `<div><i>$</i><span>${escHtml(l)}</span></div>`).join("")}</div></div>`;
}

const ENTRADA = "componentes-entrada.svg", DATOS = "componentes-datos.svg", DESPLIEGUE = "despliegue.svg";
const SERVICIOS = ["Notificaciones", "Donaciones", "Logística", "Incentivos"];

const paso = (beat, titulo, texto, clase = "") => `<div class="caja ${clase}" data-beat="${beat}"><b>${titulo}</b>${texto}</div>`;

module.exports = { paginas: [
  // --- Versión final, reparto B (2026-12-14): páginas nuevas. Sin recuadros: las láminas no marcan nada y la voz guía. ---
  { id: "casos-de-uso", tipo: "lamina", titulo: "Casos de uso: visitante y donante", sinResalte: ["visitante", "donante"],
    lamina: { svg: "casos-de-uso-1.svg", alt: "Casos de uso del visitante y del donante" } },
  { id: "casos-de-uso-2", tipo: "lamina", titulo: "Casos de uso: organización y administración", sinResalte: ["organizacion", "admin"],
    lamina: { svg: "casos-de-uso-2.svg", alt: "Casos de uso de la organización y de la administración" } },
  { id: "donaciones-paquetes", tipo: "lamina", titulo: "Donaciones: paquetes del dominio", sinResalte: ["paquetes", "leer"],
    lamina: { svg: "donaciones-paquetes.svg", alt: "Paquetes del dominio de Donaciones" } },
  { id: "logistica-documentos", tipo: "lamina", titulo: "Logística: una entrega, un documento", sinResalte: ["decision", "documento", "lectura"],
    lamina: { svg: "logistica-documentos.svg", alt: "Colecciones y subdocumentos de Logística en MongoDB" } },
  { id: "notificaciones-medios", tipo: "lamina", titulo: "Dominio de Notificaciones", sinResalte: ["escucha", "medios", "subclase"],
    lamina: { svg: "notificaciones-medios.svg", alt: "Personas y medios de contacto de Notificaciones" } },
  { id: "incentivos-ranking", tipo: "lamina", titulo: "Incentivos: ranking mensual", sinResalte: ["gestor", "agregado"],
    lamina: { svg: "incentivos-ranking.svg", alt: "Ranking mensual de Incentivos" } },

  { id: "eventos", tipo: "html", titulo: "Eventos entre servicios",
    css: `.caja code { font: 600 17px var(--mono, monospace); display: block; margin-top: 6px; }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Lo que viaja por RabbitMQ son eventos</h1>
  <div class="fila">
    <div class="caja" data-beat="viaje"><b>Donaciones publica</b><code>donacion.asignada.v1</code><code>donacion.en-camino.v1</code><code>donacion.recibida.v1</code></div>
    <div class="caja" data-beat="escuchan"><b>Notificaciones escucha</b>y le escribe al donante en cada paso</div>
    <div class="caja" data-beat="escuchan"><b>Incentivos escucha</b>y cuenta las donaciones para sus misiones</div>
  </div>
  <div class="tarjeta mitigacion" data-beat="version"><b>La versión va en el nombre</b>Un evento se puede cambiar sin romper a quien ya lo escucha.</div>
</div>` },

  { id: "algoritmos", tipo: "html", titulo: "Asignación: método plantilla",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">La asignación es un método plantilla</h1>
  <div class="caja" data-beat="plantilla"><b>La clase base, AlgoritmoAsignacion</b>Recorre las necesidades y arma las propuestas. Cada algoritmo decide el orden y qué donaciones le sirven.</div>
  <div class="fila" data-beat="dos">
    <div class="caja"><b>Prioridad a subatendidos</b>Primero las organizaciones que menos recibieron en el último trimestre</div>
    <div class="caja"><b>Compatibilidad semántica</b>Misma subcategoría; primero las descripciones con más palabras en común</div>
  </div>
  <div class="caja" data-beat="planificador"><b>Un planificador los corre según un horario</b>Una persona aprueba o rechaza cada propuesta</div>
</div>` },

  { id: "necesidades", tipo: "html", titulo: "Dos tipos de necesidad",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Una necesidad puede ser de dos tipos</h1>
  <div class="fila" data-beat="tipos">
    <div class="caja"><b>Extraordinaria</b>Tiene una fecha límite. Por ejemplo: 40 kg de no perecederos, una sola vez.</div>
    <div class="caja"><b>Recurrente</b>Se repite cada cierto tiempo. Por ejemplo: cada quince días.</div>
  </div>
  <div class="tarjeta mitigacion" data-beat="usa"><b>Lo que mira la asignación</b>Las dos piden una subcategoría y una cantidad.</div>
</div>` },

  { id: "csv", tipo: "html", titulo: "Carga de donantes por CSV",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Muchos donantes de una vez, con un archivo CSV</h1>
  <div class="fila">
    <div class="caja" data-beat="carga"><b>1. La administración sube el archivo</b>donantes.csv</div>
    <div class="caja" data-beat="clave"><b>2. Se guarda con una clave propia</b>nunca con el nombre con que llegó</div>
    <div class="caja" data-beat="clave"><b>3. Se lee fila por fila</b></div>
  </div>
  <div class="tarjeta mitigacion" data-beat="errores"><b>Una fila con error no frena la carga</b>Queda listada con su motivo, para corregirla.</div>
</div>` },

  { id: "sitio", tipo: "html", titulo: "El sitio: cliente liviano",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">El sitio: cliente liviano y sistema visual cerrado</h1>
  <div class="fila" data-beat="cliente">
    <div class="caja"><b>Thymeleaf</b>La página se arma en el servidor</div>
    <div class="caja"><b>htmx</b>Cambia solo la parte que hace falta</div>
  </div>
  <div class="fila" data-beat="bocetos">
    <div class="caja"><b>Bocetos</b>De cada pantalla, antes de programar</div>
    <div class="caja"><b>Un solo archivo de estilos</b>Colores, letras y espacios</div>
  </div>
  <div class="tarjeta mitigacion" data-beat="iguales estilos"><b>Todas las pantallas se ven iguales</b>Una página de estilos muestra todos los componentes, y cada pantalla nueva se arma con esos.</div>
</div>` },

  { id: "entregas-rutas", tipo: "html", titulo: "Estados de una entrega y rutas",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Una entrega, de pendiente a entregada</h1>
  <div class="fila" data-beat="estados">
    <div class="caja"><b>Pendiente</b></div><div class="caja"><b>En traslado</b></div><div class="caja"><b>En la puerta</b></div><div class="caja"><b>Entregada</b>o no recibida, si no había nadie</div>
  </div>
  <div class="caja" data-beat="rutas"><b>Cada noche a las dos se arman las rutas</b>Las entregas se reparten entre los camiones según la capacidad que les queda, y después se ordenan.</div>
  <div class="caja" data-beat="posicion"><b>Mientras el camión viaja</b>Una tarea guarda su posición; al llegar, la entrega pasa sola a en la puerta y la organización confirma.</div>
</div>` },

  { id: "minio", tipo: "html", titulo: "Fotos y archivos en MinIO",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Las fotos no van a las bases</h1>
  <div class="fila">
    <div class="caja" data-beat="enlace"><b>Navegador</b>pide un enlace firmado</div>
    <div class="caja" data-beat="enlace"><b>Enlace firmado</b>la foto se sube directo</div>
    <div class="caja" data-beat="bases"><b>MinIO</b>compatible con S3 · bucket privado</div>
  </div>
  <div class="tarjeta mitigacion" data-beat="clave"><b>La base guarda solo la clave del archivo</b>Lo mismo pasa con los archivos CSV de donantes.</div>
</div>` },

  { id: "n8n", tipo: "html", titulo: "n8n y la red social simulada",
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Publicar afuera, con n8n</h1>
  <div class="fila">
    <div class="caja" data-beat="que webhook"><b>Incentivos</b>insignia ganada o ranking del mes</div>
    <div class="caja" data-beat="webhook"><b>Webhook</b>de n8n</div>
    <div class="caja" data-beat="flujo"><b>Flujo de n8n</b>texto con hashtags, imagen, publicar</div>
    <div class="caja" data-beat="flujo"><b>Red social simulada</b>un servicio de prueba que devuelve lo que recibe</div>
  </div>
  <div class="tarjeta mitigacion" data-beat="codigo"><b>Cambiar la publicación no toca el código</b>Se cambia en el flujo.</div>
</div>` },

  { id: "codigo-algoritmo", tipo: "codigo", nota: "Prioridad a subatendidos redefine solo el orden",
    editores: [{ archivo: "donaciones-service/src/main/java/grupo5/donaciones/models/algoritmos/AlgoritmoPrioridadSubAtendidos.java", desde: 12, hasta: 25,
      sinLineas: [13, 14, 15, 16, 17], marcas: { orden: [19, 24] } }] },
  { id: "codigo-reparto", tipo: "codigo", nota: "Cada entrega va al primer camión al que le entra",
    editores: [{ archivo: "logistica-service/src/main/java/grupo5/logistica/models/entities/planificacion/AsignadorDeEntregasPorDimension.java", desde: 30, hasta: 39,
      marcas: { capacidad: [[31, 31], [35, 37]], sin: [32, 34] } }] },
  { id: "codigo-medio", tipo: "codigo", nota: "Doble despacho: el medio le pide al emisor que le mande a él",
    editores: [
      { archivo: "notificaciones-service/src/main/java/grupo5/notificaciones/models/entities/personas/Correo.java", desde: 13, hasta: 16, marcas: { despacho: [14, 16] } },
      { archivo: "notificaciones-service/src/main/java/grupo5/notificaciones/models/ports/NotificacionSender.java", desde: 6, hasta: 10, marcas: { emisor: [7, 9] } }] },
  { id: "codigo-ascenso", tipo: "codigo", nota: "Con todas las misiones de su categoría, sube a la siguiente",
    editores: [{ archivo: "incentivos-service/src/main/java/grupo5/incentivos/models/entities/donante/DonanteIncentivos.java", desde: 138, hasta: 150,
      marcas: { ascenso: [139, 146], evento: [147, 148] } }] },
  { id: "codigo-tareas-incentivos", tipo: "codigo", nota: "Un candado por tarea y una traza por corrida",
    editores: [{ archivo: "incentivos-service/src/main/java/grupo5/incentivos/infrastructure/schedulers/InactividadJob.java", desde: 19, hasta: 29,
      marcas: { candado: [20, 21], traza: [24, 27] } }] },

  { id: "problema", tipo: "html", titulo: "El problema", html: `<div class="cuerpo centrar">
  <h1 class="titulo">Una donación tiene que llegar</h1>
  <div class="caja" data-beat="donacion" style="flex:none"><b>Una donación cualquiera</b>Leche y cacao que alguien juntó en su edificio, para un comedor del barrio.</div>
  <div class="fila" data-beat="manos">
    <div class="caja"><b>Quien dona</b>junta y entrega</div>
    <div class="caja"><b>La organización</b>pide y recibe</div>
    <div class="caja"><b>La ruta</b>se planifica</div>
    <div class="caja"><b>El camión</b>la lleva</div>
  </div>
  <div class="tarjeta problema" data-zoom="no" data-beat="riesgo"><b>Sin seguimiento</b>Se pierde, se duplica o llega tarde. Y quien donó no se entera.</div>
  <div class="tarjeta mitigacion" data-zoom="no" data-beat="solucion"><b>DonaTrack</b>Registra cada donación, la asigna a una necesidad, planifica la entrega y avisa cuando algo cambia.</div>
</div>` },

  { id: "requerimientos", tipo: "html", titulo: "Qué tiene que hacer",
    css: `.caja small { display: block; margin-top: 6px; font-size: 17px; color: var(--entregada); font-weight: 600; }
.pila { display: flex; flex-wrap: wrap; gap: 10px; }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Quién lo usa y qué pesó más</h1>
  <div class="fila" data-beat="actores">
    <div class="caja"><b>Visitante</b>ve entregas y necesidades, sin cuenta</div>
    <div class="caja"><b>Donante</b>dona y sigue sus entregas</div>
    <div class="caja"><b>Organización</b>pide lo que le falta y confirma lo que recibe</div>
    <div class="caja"><b>Administración</b>registra, aprueba y asigna</div>
  </div>
  <div class="fila" data-beat="atributos">
    <div class="caja"><b>Confiabilidad</b>si un servicio falla, el aviso no se pierde ni se repite<small>Nico</small></div>
    <div class="caja"><b>Seguridad</b>cada uno ve solo lo suyo<small>Miri</small></div>
    <div class="caja"><b>Disponibilidad</b>sigue andando si se cae una copia<small>Ber</small></div>
    <div class="caja"><b>Observabilidad</b>se puede seguir cada pedido<small>Aylén</small></div>
  </div>
  <div class="pila" data-beat="stack">${["Java 21", "Spring Boot", "Thymeleaf y htmx", "PostgreSQL", "MongoDB", "RabbitMQ", "Redis", "Keycloak", "Docker Swarm"].map((x) => `<span class="chip">${x}</span>`).join("")}</div>
</div>` },

  { id: "arquitectura", tipo: "lamina", titulo: "Cómo está armado",
    lamina: { svg: ENTRADA, alt: "Componentes: entrada y servicios", objetivos: {
      cliente: ["Navegador Web", "Cliente Liviano"], gateway: "API Gateway", keycloak: "Keycloak + SPI", servicios: SERVICIOS } } },

  { id: "datos", tipo: "lamina", titulo: "Datos y mensajería",
    lamina: { svg: DATOS, alt: "Componentes: datos y mensajería", objetivos: { rabbit: "RabbitMQ", bases: ["PostgreSQL", "MongoDB"] } } },

  { id: "decision-bases", tipo: "html", titulo: "Decisión: una base por servicio",
    css: `.cambio { display: flex; gap: 20px; align-items: stretch; }
.cambio > section { flex: 1; border-radius: var(--radio); padding: 18px 20px; display: flex; flex-direction: column; gap: 12px; }
#antes { background: var(--crema-claro); border: 2px solid var(--linea); opacity: .7; }
#ahora { background: var(--verde-claro); border: 3px solid var(--verde); }
#ahora .rotulo { color: var(--entregada); }
.flecha { align-self: center; width: 52px; height: 28px; fill: none; stroke: var(--verde); stroke-width: 4; stroke-linecap: round; stroke-linejoin: round; }
.una { border: 2px solid var(--tinta); border-radius: var(--radio-chico); padding: 12px; display: flex; flex-direction: column; gap: 10px; text-align: center; }
.cuatro { display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 8px; font-size: 18px; line-height: 1.25; text-align: center; }
.cuatro span { border-radius: var(--radio-chico); padding: 8px 0; }
#antes .cuatro span { border: 1.5px dashed var(--tinta); }
#ahora .cuatro span { border: 2px solid var(--verde); background: var(--crema-claro); padding: 10px 0; }
#ahora .cuatro span.aparte { border-style: dashed; background: none; }
.abajo { display: flex; gap: 16px; }
.abajo > * { flex: 1; }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">¿Dónde guarda sus datos cada servicio?</h1>
  <div class="cambio">
    <section id="antes" data-beat="antes">
      <p class="rotulo">Antes</p>
      <div class="una">Una sola base
        <div class="cuatro"><span>donaciones</span><span>logística</span><span>incentivos</span><span>notificaciones</span></div>
      </div>
      <p>Un esquema por servicio: un permiso mal puesto cruzaba de uno a otro</p>
    </section>
    <svg class="flecha" viewBox="0 0 52 28" aria-hidden="true"><path d="M3 14h44M35 3l12 11-12 11"/></svg>
    <section id="ahora" data-beat="ahora">
      <p class="rotulo">Ahora</p>
      <div class="cuatro"><span>base<br>donaciones</span><span>base<br>incentivos</span><span>base<br>notificaciones</span><span class="aparte">Logística<br>en MongoDB</span></div>
      <p>Una base por servicio en el mismo PostgreSQL; cada base acepta solo a su dueño</p>
    </section>
  </div>
  <div class="abajo">
    <div class="tarjeta costo" data-zoom="no" data-beat="descartada" style="background:var(--crema-claro);border:2px solid var(--linea)"><b>Lo que descartamos</b>Un motor por servicio: aísla más, pero suma unos 200 MB por motor.</div>
    <div class="tarjeta costo" data-zoom="no" data-beat="costo"><b>Qué costo aceptamos</b>Un solo motor: si se cae, se caen todas las bases.</div>
  </div>
</div>` },

  { id: "codigo-bases", tipo: "codigo", nota: "Una base por servicio, y solo su dueño se conecta",
    editores: [{ archivo: "persistencia/init-db/01-init-schemas-roles.sql", desde: 25, hasta: 32, sinLineas: [31], marcas: { crear: [27, 29], revoke: [32, 32] } }] },

  { id: "problema-outbox", tipo: "problema", rotulo: "Mensajería · avisos perdidos",
    lamina: { svg: DATOS, alt: "Donaciones, RabbitMQ y Logística", zona: [0, 90, 1920, 990], objetivos: { flujo: ["Donaciones", "RabbitMQ", "Logística"] } },
    problema: "Si Donaciones se cae entre guardar y avisar, el aviso se pierde.",
    mitigacion: "Bandeja de salida: el aviso se guarda en la misma transacción que el cambio.",
    costo: "Consistencia eventual: unos segundos de demora, y algún aviso repetido.",
    atributos: ["Confiabilidad", "Consistencia eventual"] },

  { id: "codigo-relay", tipo: "codigo", nota: "Cada diez segundos publica lo pendiente",
    editores: [{ archivo: "donaciones-service/src/main/java/grupo5/donaciones/infrastructure/outbox/LogisticaOutboxRelay.java", desde: 49, hasta: 58, marcas: { relay: [53, 57] } }] },

  { id: "problema-inbox", tipo: "problema", rotulo: "Mensajería · avisos repetidos",
    lamina: { svg: DATOS, alt: "RabbitMQ, Notificaciones e Incentivos", zona: [0, 90, 1920, 990], objetivos: { efecto: ["Notificaciones", "Incentivos"] } },
    problema: "RabbitMQ entrega cada mensaje al menos una vez, no exactamente una.",
    mitigacion: "Cada aviso se anota en una tabla antes de procesarlo; si ya estaba, se ignora.",
    costo: "Una escritura más por mensaje, y una tabla que crece.",
    atributos: ["Idempotencia", "Confiabilidad"] },

  { id: "codigo-inbox", tipo: "codigo", nota: "Si la inserción no agrega filas, ya se había procesado",
    editores: [{ archivo: "notificaciones-service/src/main/java/grupo5/notificaciones/services/impl/NotificacionService.java", desde: 207, hasta: 216, marcas: { insert: [[209, 210], [213, 213]] } }] },

  { id: "problema-broker", tipo: "problema", rotulo: "Integración · servicios externos de logística",
    html: `<h1 class="titulo">Selector de servicio externo</h1>
<div class="caja" style="flex:none"><b>Donaciones</b>elige el servicio externo y le manda el pedido, por RabbitMQ o por HTTP</div>
<div class="fila">
  <div class="caja" data-beat="acuse"><b>Rechazado</b>no llegó a ninguna cola: se prueba con el siguiente</div>
  <div class="caja" data-beat="incierto"><b>Incierto</b>no hubo respuesta a tiempo: reintenta con el mismo, que descarta el repetido</div>
</div>`,
    problema: "Servicios externos de logística que reciben los pedidos de formas distintas.",
    mitigacion: "Un selector, dentro de Donaciones, elige el servicio externo y el canal.",
    costo: "Lo que sigue dudoso tras varios intentos queda fallido y se revisa a mano.",
    atributos: ["Interoperabilidad", "Confiabilidad"] },

  { id: "problema-sesion", tipo: "problema", rotulo: "Seguridad · sesión y roles",
    rotuloIzq: "Cuentas que entran al sistema",
    html: `<div class="atributos" data-beat="roles"><span class="chip">Donante</span><span class="chip">Organización</span><span class="chip">Administración</span><span class="chip">Servicios</span></div>`,
    lamina: { svg: ENTRADA, alt: "Cliente, gateway, Keycloak y servicios", zona: [280, 190, 1600, 760], objetivos: {
      keycloak: "Keycloak + SPI", token: ["Cliente Liviano", "API Gateway"], doble: ["API Gateway", ...SERVICIOS] } },
    tarjetas: [["problema", "El problema", { texto: "Cada cuenta puede hacer cosas distintas, y programar el ingreso en cada servicio era repetirlo en todos.", beat: "roles" }],
      ["mitigacion", "Cómo lo mitigamos", { texto: "Keycloak firma un token con los roles; el gateway y cada servicio lo validan.", beat: "keycloak" }],
      ["costo", "Qué costo aceptamos", "Algo de trabajo de más en cada pedido, y sin Keycloak nadie inicia sesión."]],
    atributos: ["Seguridad", "Defensa en profundidad"] },

  { id: "codigo-humo", tipo: "codigo", nota: insumo("humo-jwt.md") ? "" : "Sin token 401 · administración 200 · sin el rol 403",
    editores: [{ archivo: "scripts/swarm/humo-jwt.sh", desde: 4, hasta: 7, marcas: { prueba: [4, 6] } }], despues: salidaHumo() },

  { id: "problema-limite", tipo: "problema", rotulo: "Seguridad · límite de pedidos",
    lamina: { svg: ENTRADA, alt: "Cliente liviano, API Gateway y Redis", zona: [380, 230, 780, 400], objetivos: { limite: "API Gateway", mitigacion: "Redis" } },
    problema: "Con dos réplicas del gateway, cada una cuenta aparte: el límite real es el doble.",
    mitigacion: "El contador vive en Redis, compartido por todas las réplicas.",
    costo: "Si Redis no responde, los pedidos pasan sin contar.",
    atributos: ["Disponibilidad", "Seguridad"] },

  { id: "codigo-limite", tipo: "codigo", nota: "300 lecturas y 60 escrituras por minuto, por usuario",
    editores: [{ archivo: "api-gateway/src/main/resources/application.yml", desde: 53, hasta: 59, marcas: { cupos: [55, 59] } }] },

  { id: "problema-swarm", tipo: "problema", rotulo: "Despliegue · réplicas",
    lamina: { svg: DESPLIEGUE, alt: "Despliegue en Docker Swarm", zona: [300, 170, 1300, 640], objetivos: {
      replicas: ["notificaciones-service", "donaciones-service", "incentivos-service", "logistica-service", "api-gateway", "cliente-liviano"] } },
    htmlDespues: `<div class="tarjeta" data-zoom="no" data-beat="kubernetes" style="background:var(--crema-claro);border:2px solid var(--linea)"><b>Lo que descartamos</b>Kubernetes: lo más completo, pero unos seis días de trabajo.</div>`,
    problema: "Con una sola copia de cada servicio, si una se cae, esa parte deja de atender.",
    mitigacion: "Docker Swarm en una máquina, con los archivos de Compose de siempre.",
    costo: "Es una sola máquina: si se cae, se cae todo.",
    atributos: ["Disponibilidad"] },

  { id: "caos", tipo: "html", titulo: "Prueba de caos",
    css: `.caja.mala { background: var(--camino-fondo); border-color: color-mix(in srgb, var(--camino) 35%, transparent); }
.grande.malo { color: var(--camino); }
.fallidos { display: block; margin-top: 10px; font: 800 26px/1.15 var(--titulos); color: var(--problema); }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo" data-beat="prueba">Réplicas de Incentivos, a propósito</h1>
  <div class="fila">
    ${paso("muerta", "Matada", '<span class="grande">27 s</span><br>en volver, sin pedidos fallidos')}
    ${paso("congelada", "Congelada", '<span class="grande malo">28 s</span><br>hasta que Swarm la sacó (dejó de responder sin caerse)<span class="fallidos">5 de 35 pedidos fallaron</span>', "mala")}
  </div>
</div>` },

  { id: "problema-shedlock", tipo: "problema", rotulo: "Despliegue · tareas diarias",
    lamina: { svg: DESPLIEGUE, alt: "Servicios en Swarm", zona: [360, 470, 1240, 330], objetivos: {} },
    problema: "Con dos réplicas, la planificación de las dos de la mañana corría dos veces.",
    mitigacion: "Un candado compartido en MongoDB, con ShedLock: una sola réplica la corre.",
    costo: "Una colección más, y decidir cuánto dura cada candado.",
    atributos: ["Consistencia", "Disponibilidad"] },

  { id: "codigo-shedlock", tipo: "codigo", nota: "Un nombre único por tarea",
    editores: [{ archivo: "logistica-service/src/main/java/grupo5/logistica/schedulers/PlanificadorDeEntregas.java", desde: 17, hasta: 24, marcas: { anotacion: [17, 20] } }] },

  { id: "problema-azure", tipo: "problema", rotulo: "Despliegue · recursos",
    rotuloIzq: "Cómo quedó publicado",
    html: `<div class="vm" data-beat="mitigacion">
  <p class="vm-t">Máquina virtual de Azure · 16 GB</p>
  <div class="vm-caddy">Caddy · https</div>
  <div class="vm-fila"><span>cliente liviano ×2</span><span>gateway ×2</span><span>4 servicios ×2</span></div>
  <div class="vm-fila"><span class="vol">PostgreSQL · volumen</span><span class="vol">MongoDB · volumen</span><span class="vol">MinIO · volumen</span><span class="sinvol" data-beat="costo">RabbitMQ · sin volumen</span></div>
</div>`,
    css: `.vm { border: 2px solid var(--tinta); border-radius: var(--radio); padding: 18px; display: flex; flex-direction: column; gap: 14px; background: var(--crema-claro); }
.vm-t { font: 800 22px/1.2 var(--titulos); }
.vm-caddy { align-self: center; padding: 10px 22px; border-radius: var(--radio-chico); background: var(--verde-claro); border: 2px solid var(--verde); font: 700 20px/1.2 var(--texto); }
.vm-fila { display: grid; grid-template-columns: repeat(auto-fit, minmax(0, 1fr)); gap: 10px; }
.vm-fila span { padding: 14px 8px; border-radius: var(--radio-chico); border: 2px solid var(--linea); background: var(--crema); text-align: center; font: 600 18px/1.25 var(--texto); }
.vm-fila span.vol { border-color: var(--verde); }
.vm-fila span.sinvol { border: 2px dashed var(--problema); color: var(--problema); }`,
    problema: "Con dos réplicas, los topes de memoria suman casi 12 GB.",
    mitigacion: "Una VM de Azure de 16 GB; Caddy pone el https y las bases usan volúmenes.",
    costo: "RabbitMQ sin volumen: si se reinicia, se pierde lo que esperaba en una cola.",
    atributos: ["Costo", "Confiabilidad"] },

  { id: "dominio-donacion", tipo: "lamina", titulo: "Dominio de Donaciones",
    lamina: { svg: "donacion.svg", alt: "Clases del dominio de Donaciones", objetivos: {
      donacion: ["Donacion", "ItemDonacion", "Bien"], estado: ["EstadoDonacion", "CambioEstadoDonacion"], eventos: "EventoDonacion" } } },

  { id: "codigo-estado", tipo: "codigo", nota: "Cada paso controla desde qué estado se llega",
    editores: [{ archivo: "donaciones-service/src/main/java/grupo5/donaciones/models/entities/donaciones/Donacion.java", desde: 114, hasta: 133,
      sinLineas: [121, 122, 123, 124, 125, 126, 127, 128, 129], marcas: { guarda: [115, 117], historial: [130, 133] } }] },

  { id: "der-donaciones", tipo: "lamina", titulo: "Tablas de Donaciones", sinResalte: ["partir", "version"],
    lamina: { svg: "donaciones-tablas.svg", alt: "DER del servicio de Donaciones", objetivos: { tablas: ["Donacion", "Item_donacion", "Cambio_estado_donacion"] } } },

  { id: "dominio-misiones", tipo: "lamina", titulo: "Dominio de Incentivos",
    lamina: { svg: "incentivos-misiones.svg", alt: "Misiones del servicio de Incentivos", objetivos: {
      mision: "Mision", tipos: ["MisionRacha", "MisionCompletitud", "MisionHabilDonador", "MisionDonacionesExitosas"] } } },

  { id: "codigo-mision", tipo: "codigo", nota: "Método plantilla: cada misión cambia solo el cálculo",
    editores: [{ archivo: "incentivos-service/src/main/java/grupo5/incentivos/models/entities/misiones/Mision.java", desde: 77, hasta: 98,
      sinLineas: [81, 83, 88, 89, 90, 91, 92, 93, 94, 95, 96], marcas: { plantilla: [77, 87], abstracto: [97, 98] } }] },

  { id: "incentivos-reglas", tipo: "html", titulo: "Incentivos: categorías y tareas",
    css: `.caja ul { margin: 8px 0 0; padding-left: 18px; font-size: 18px; line-height: 1.35; }
.caja small { display: block; margin-top: 6px; font-size: 16px; color: var(--entregada); font-weight: 600; }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Incentivos: tres categorías, dos misiones cada una</h1>
  <div class="fila" data-beat="categorias">
    <div class="caja"><b>Colaborador</b><ul><li>Racha Inicial: 3 meses seguidos</li><li>Explorador: 3 categorías</li></ul></div>
    <div class="caja"><b>Sostenedor</b><ul><li>Gran Aporte: 50 bienes en una donación</li><li>Constancia: 6 meses seguidos</li></ul></div>
    <div class="caja"><b>Transformador</b><ul><li>Impacto Real: 10 donaciones confirmadas</li><li>Diversidad Solidaria: 8 categorías</li></ul></div>
  </div>
  <div class="tarjeta mitigacion" data-zoom="no" data-beat="ascenso"><b>Cómo se sube</b>Con todas las misiones de su categoría completas, pasa a la siguiente. Cada misión cumplida y cada ascenso le llegan como aviso.</div>
  <div class="fila" data-beat="tareas">
    <div class="caja"><b>Ranking del mes</b>el último día, a las 23:59</div>
    <div class="caja"><b>Rachas</b>el primero de cada mes</div>
    <div class="caja"><b>Inactividad</b>todos los días a las 8, avisa a quien dejó de donar</div>
  </div>
</div>` },

  { id: "codigo-puertos", tipo: "codigo", ancho: 1076,
    antes: `<div class="atributos" data-beat="capas"><span class="chip">Controladores: reciben y responden</span><span class="chip">Servicios: la lógica</span><span class="chip">Puertos: hacia afuera</span></div>`,
    editores: [
      { archivo: "cliente-liviano/src/main/java/grupo5/cliente/puertos/DonacionesPuerto.java", desde: 19, hasta: 19, beat: "puerto" },
      { archivo: "cliente-liviano/src/main/java/grupo5/cliente/maqueta/DonacionesMaqueta.java", desde: 30, hasta: 34, beat: "elegir" },
      { archivo: "cliente-liviano/src/main/java/grupo5/cliente/rest/DonacionesRest.java", desde: 65, hasta: 66, beat: "elegir" }] },

  { id: "problema-traza", tipo: "problema", rotulo: "Observabilidad · trazas",
    ...(insumo("grafana-traza.png")
      ? { html: `<img class="captura" data-beat="grafana" src="../insumos/grafana-traza.png" alt="Grafana: los registros de una traza">` }
      : { lamina: { svg: DESPLIEGUE, alt: "Cliente, gateway, servicios y Grafana", zona: [60, 220, 1480, 380], objetivos: {
        grafana: "grafana/otel-lgtm 0.8.2" } } }),
    problema: "Con tantos servicios, un error en Notificaciones podía venir de un clic en el cliente.",
    mitigacion: "Cada pedido lleva un identificador de traza: lo crea el cliente y lo propaga el gateway.",
    tarjetas: [["problema", "El problema", "Con tantos servicios, un error en Notificaciones podía venir de un clic en el cliente."],
      ["mitigacion", "Cómo lo mitigamos", "Cada pedido lleva un identificador de traza: lo crea el cliente y lo propaga el gateway."]],
    atributos: ["Observabilidad"] },

  { id: "codigo-traza", tipo: "codigo", nota: "El gateway le pasa la traza al servicio",
    editores: [{ archivo: "api-gateway/src/main/java/grupo5/gateway/RutasGateway.java", desde: 127, hasta: 133, marcas: { gateway: [129, 131] } }] },

  { id: "pruebas", tipo: "html", sinResalte: ["ci"], titulo: "Pruebas",
    css: `.capa { border-radius: var(--radio); padding: 14px 20px; font-size: 22px; background: var(--crema-claro); border: 2px solid var(--linea); }
.capa b { font: 800 24px/1.2 var(--titulos); margin-right: 10px; }`,
    html: `<div class="cuerpo centrar">
  <h1 class="titulo">Pruebas en capas</h1>
  <div class="capa" data-beat="e2e" style="margin:0 220px"><b>Punta a punta</b>todo levantado con Docker</div>
  <div class="capa" data-beat="contrato" style="margin:0 110px"><b>Contrato</b>la API contra su especificación OpenAPI</div>
  <div class="capa" data-beat="unitarias"><b>Unitarias e integración</b>con Testcontainers: PostgreSQL y RabbitMQ de verdad</div>
  <div class="tarjeta mitigacion" data-zoom="no" data-beat="casos"><b>Casos de prueba</b>21 casos documentados: 15 sobre el sitio y 6 automáticos</div>
</div>` },
] };
