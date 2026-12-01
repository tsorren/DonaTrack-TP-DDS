# Adaptador GraphQL de Entidades y necesidades, con clave propia y armado compartido

- Status: proposed
- Date: 2026-11-30
- Deciders: Sofía (tareas P1 a P3 de E7; eligió A + D entre cuatro opciones, 2026-11-30); los
  detalles de implementación, el agente. Pendiente de aprobación del equipo en el PR de
  `E7_graphql_pantalla` a `ENTREGA_7`
- Tags: cliente-liviano, graphql, adaptadores, configuracion, entrega-7

## Contexto y Problema

`[DOCUMENTED]` El [ADR del GraphQL de solo lectura en Donaciones](../donaciones-service/20261117-graphql-de-solo-lectura-en-donaciones.md)
decide que lo consume "una pantalla existente del cliente liviano que cambia su adaptador en
`cliente/rest/`" y deja abiertas dos cosas: qué pantalla, y si el adaptador REST anterior "sale o
queda sin uso". La pantalla elegida (P1) es la lista pública de Entidades y necesidades.

`[OBSERVED]` En `cliente-liviano` cada puerto elige su adaptador con una clave
`cliente.datos.<clave>` (`@ConditionalOnProperty`), que hoy vale `rest` o `maqueta` (y
`parametro` en la cuenta de los tests). `cliente-liviano/AGENTS.md` lo describe como "un adaptador
de `maqueta` y uno `rest` por puerto (`cliente.datos.<puerto>`)", pero en el código las claves se
agrupan por frente: `cliente.datos.entidad`, `donante` y `avisos` eligen varios puertos cada una
(14, 10 y 6 anotaciones). `cliente.datos.publico` elige a la vez los adaptadores de la portada
(`PublicoRest`), el mapa (`PublicoMapaRest`) y Entidades y necesidades (`PublicoEntidadesRest`),
y sus tres maquetas. Mientras todos los puertos de un frente cambian juntos (maqueta o API), la
agrupación no molesta. Esta tarea es la primera que necesita cambiar el transporte de una sola
pantalla de un frente.

`[OBSERVED]` `PublicoEntidadesRest` hace dos cosas: trae los datos (dos GET y las subcategorías) y
arma la `PublicoEntidadesVista` (grupo por rubro, textos de cada pedido, qué entidades se
muestran, si hay categorías). Un adaptador GraphQL solo cambia la primera.

Problema: (1) ¿con qué clave se elige el adaptador GraphQL, si la clave actual elige tres
pantallas? (2) ¿el adaptador GraphQL copia el armado de la vista o lo comparte con el REST?

**Gate A:** es una decisión nueva: suma un tercer valor de adaptador, cambia una clave de
configuración y separa una responsabilidad del adaptador REST. **Gate B:** cambia el mecanismo con
que el cliente elige sus fuentes de datos, que todas las pantallas comparten, y fija cómo convive un
segundo protocolo con REST en la capa `rest/`.

## Alternativas Consideradas

Las opciones A, B y C responden la pregunta (1); la D responde la (2) y se combina con A o B.

| Opción | Cambia el transporte de una sola pantalla | La configuración dice lo que pasa | Clases de otras pantallas tocadas | Volver a REST y comparar (P3) |
|---|---|---|---|---|
| **A. Clave propia `cliente.datos.publico-entidades`** (elegida) | Sí | Sí | 0 | Sí, una línea |
| B. `cliente.datos.publico=graphql`, y portada y mapa también se activan con `graphql` | No: la clave sigue eligiendo tres | No: dice graphql y dos pantallas usan REST | 2 | Sí |
| C. GraphQL reemplaza al REST, sin interruptor | Sí, pero el puerto queda sin adaptador `rest` | Sí | 0 | No |
| **D. Armado compartido** (elegida, con A) | — | — | 0 | Sí: la vista es la misma por construcción |

### Análisis por alternativa

- **A. Clave propia.** Pro: sigue el texto de `cliente-liviano/AGENTS.md` (una clave por puerto) y
  el precedente de `contacto`, que es del frente público y tiene su propia clave. Agregar GraphQL no modifica adaptadores de
  otras pantallas (abierto/cerrado). La configuración es honesta: `graphql` aparece donde se usa.
  Contra: toca la condición de la maqueta y del REST de la misma pantalla, suma una línea en cada
  archivo de propiedades y una en `SitioConApisTest`; se aparta del texto de la tarea, que pedía
  `cliente.datos.publico=graphql`.
- **B. Reusar `cliente.datos.publico`.** Pro: es el texto de la tarea; no suma claves. Contra: la
  configuración miente (`graphql` con dos pantallas por REST); cambiar una pantalla obliga a
  modificar otras dos; sería el único `@ConditionalOnExpression` del módulo; el valor `graphql` no
  dice de qué servicio, y el mapa podría usar algún día el de Logística (reservado en el ADR de
  Donaciones).
- **C. Reemplazar.** Pro: lo más simple, sin interruptor ni duplicación. Contra: el puerto queda
  sin adaptador `rest`, contra el texto de `cliente-liviano/AGENTS.md`, se pierde la vuelta atrás si el GraphQL falla en la demo y P3 no tiene
  contra qué comparar.
- **D. Armado compartido.** Pro: las reglas de presentación de la pantalla quedan en un solo lugar
  (DRY, alta cohesión): un cambio de texto no puede dejar a los dos adaptadores distintos. Cada
  adaptador queda con una sola responsabilidad, traer los datos (SRP; la variación es el
  transporte, no la vista). Contra: toca `PublicoEntidadesRest`; se aparta del texto de la tarea,
  que pedía copiar el armado. Alternativa descartada: copiar, que duplica unas 80 líneas sin nada
  que avise si divergen.

## Decisión

`[OBSERVED]` A + D.

- **Clave:** `cliente.datos.publico-entidades`, con `maqueta`, `rest` o `graphql`.
  `PublicoEntidadesMaqueta` y `PublicoEntidadesRest` pasan a esa clave; la portada y el mapa siguen
  con `cliente.datos.publico`. `application.properties` la fija en `graphql`; el perfil maqueta, en
  `maqueta`.
- **Armado:** `ArmadoDeEntidadesPublicas` (paquete `rest`, `final`, estático) arma la vista y lee
  las subcategorías (por REST: piden sesión y el esquema no las tiene). `PublicoEntidadesRest` y
  `PublicoEntidadesGraphQl` solo traen entidades y necesidades y le pasan los datos.
- **Adaptador GraphQL:** `PublicoEntidadesGraphQl` hace un POST a `/api/donaciones/graphql` por el
  gateway con las dos raíces públicas, `entidades` y `necesidades`, en un solo pedido y solo con los
  campos que muestra la pantalla. Pagina de a 50 (el tope de SPEC-11) y vuelve a pedir solo la raíz
  que falta, con `@include`; corta a los 20 pedidos. `fechaFin` llega como texto ISO y se convierte
  a fecha. Si la respuesta trae `errors` (GraphQL responde 200 igual), falla como una llamada REST y
  la pantalla muestra su página de falla.
- **Cliente HTTP:** una interfaz `@HttpExchange` propia, `DonacionesGraphQlApi`, sobre el mismo
  `RestClient` (URL, token, `X-Trace-Id` y `X-Forwarded-For`, ver `ClientesHttp`). Sin
  dependencias nuevas: no se suma `spring-graphql` al cliente para un solo POST
  (`AGENTS.md`, §6). `DonacionesApi` no cambia: la declara el esqueleto de SPEC-08.
- El adaptador REST no sale: queda como alternativa, una línea de configuración atrás. Esto cierra
  la segunda pregunta abierta del ADR de Donaciones.

## Consecuencias

- Buena: la pantalla pide en un pedido lo que antes eran dos, solo con los campos que usa: es lo
  que la opción 2 de E7 pide mostrar.
- Buena: la vista es la misma por los dos caminos; `PublicoEntidadesGraphQlTest` lo comprueba con
  los mismos datos, y los cuatro tests de `PublicoEntidadesRestTest` siguen sin cambios.
- Buena: sin dependencias nuevas, y el GraphQL lleva el mismo token y las mismas cabeceras que el
  resto del cliente.
- Mala: con un archivo de propiedades viejo, que tenga `cliente.datos.publico` pero no la clave
  nueva, Entidades y necesidades muestra los datos de la maqueta sin ningún aviso:
  `PublicoEntidadesMaqueta` se activa cuando la clave falta (`matchIfMissing`). Los dos archivos
  del repo ya la tienen.
- Mala: si se llega al corte de 20 pedidos, la pantalla muestra lo leído hasta ahí. Queda un aviso
  en el log (`warn`), no en la pantalla.
- Mala: la consulta queda en dos copias, la del adaptador y la publicada en
  [`consultas-del-cliente/`](../../arquitectura/contratos/consultas-del-cliente/entidades-y-necesidades.graphql).
  Un test del cliente exige que sean idénticas y uno de Donaciones corre la publicada contra el
  esquema y los límites reales, así que un cambio del esquema que la rompa falla en el build de
  Donaciones ([DTI-46](../DEUDA_TECNICA.md#dti-46), ítem 15, saldado).
- Neutra: el REST traía hasta 100 entidades; el GraphQL trae todas, hasta 1000.
- Neutra: la paginación es por número de página. Si entre un pedido y el siguiente cambia una
  entidad o una necesidad, puede saltearse o repetirse un elemento hasta la próxima carga. Es
  aceptable para una lista pública.
- Neutra: el REST no ordenaba las necesidades (`findAll()`), y por eso, al principio, los pedidos
  de cada organización salían en otro orden por cada camino. `listarPublicas` ahora ordena con el
  mismo comparador que la raíz `necesidades` (`CriterioNecesidades.ORDEN`: descripción e id), y
  los dos caminos dan el mismo orden ([DTI-46](../DEUDA_TECNICA.md#dti-46), ítem 16, saldado).
  `[INFERRED]` Con Postgres, el REST ordena en Java y GraphQL en SQL: descripciones con espacios o
  signos podrían salir en otro orden, por la intercalación de la base.

## Validación

`[VERIFIED]` `PublicoEntidadesGraphQlTest` (14 tests: un pedido con las dos raíces y solo los
campos de la pantalla, subcategorías por REST, paginado de la raíz que falta (entidades o necesidades), el corte a los 20
pedidos, errores de GraphQL, una lista de errores vacía, respuesta vacía o sin la raíz pedida,
una fecha mal escrita, lista vacía, y la misma vista
que el REST con los mismos datos), `PublicoEntidadesRestTest` (4,
sin cambios), `SitioConApisTest` y `EntidadesPorGraphQlTest` (el contexto con `graphql`: un
solo adaptador por puerto, la portada sigue andando y con Donaciones caída la pantalla da 502).

`[VERIFIED]` Contra la API real (P3, 2026-11-30): `docker compose up --build` con el seeder de
demo (10 entidades, 34 necesidades vigentes). Con `graphql`, el gateway registra un solo
`POST /api/donaciones/graphql` (200) y el `GET /api/subcategorias`; con `rest`, los dos GET de
antes. El HTML de `/publico-entidades` tiene las mismas organizaciones, en el mismo orden, con los
mismos pedidos; solo cambiaba el orden de los pedidos dentro de cada una, porque el REST no
ordenaba (ver Consecuencias). Desde el 2026-12-01 el REST ordena igual.

`[VERIFIED]` (2026-12-01) `ConsultaDeEntidadesPublicadaTest`, en el cliente, y
`ConsultaDelClienteLivianoTest`, en Donaciones: la consulta del adaptador es la publicada, y la
publicada se resuelve contra el esquema y los límites reales.

## Referencias

- [ADR del GraphQL de solo lectura en Donaciones](../donaciones-service/20261117-graphql-de-solo-lectura-en-donaciones.md)
- [SPEC-11](../../specs/active/SPEC-11-graphql-de-solo-lectura-en-donaciones.md)
- [Esquema](../../arquitectura/contratos/donaciones.graphqls)
- [Consulta del cliente](../../arquitectura/contratos/consultas-del-cliente/entidades-y-necesidades.graphql)
- [`cliente-liviano/AGENTS.md`](../../../cliente-liviano/AGENTS.md)
