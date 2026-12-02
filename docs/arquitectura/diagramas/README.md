# Diagramas UML del sistema (Entrega 7)

Diagramas de componentes, despliegue, clases, DER y secuencia de DonaTrack, escritos como código
(PlantUML, más un SVG generado por script para el de componentes) con la estética de los diagramas
de Lucidchart del grupo: fuente Inter, marco negro, título grande arriba a la izquierda, clases rosa,
abstractas e interfaces verdes, enums celestes, paquetes grises con solapa.

Todo sale del código de la rama `ENTREGA_7` (commit `a5d3c9e47`): los DER de las migraciones Flyway
(o de los documentos de MongoDB en Logística), los de clases de los paquetes de dominio, y los de
sistema de `docker-compose.preprod.yml` y `docker-stack.override.yml`, que es de donde
`scripts/swarm/generar-stack.js` arma el stack de Swarm.

## Láminas

| Lámina | Fuente | Imagen |
|---|---|---|
| Componentes (lámina pulida) | [sistema/componentes.py](sistema/componentes.py) | [SVG](sistema/svg/componentes.svg) · [PNG](sistema/png/componentes.png) |
| Componentes (PlantUML) | [sistema/componentes.puml](sistema/componentes.puml) | [PNG](sistema/png/componentes-plantuml.png) |
| Despliegue (Docker Swarm de un nodo) | [sistema/despliegue.puml](sistema/despliegue.puml) | [PNG](sistema/png/despliegue.png) |
| Donaciones: clases del dominio | [donaciones/clases-donaciones.puml](donaciones/clases-donaciones.puml) | [PNG](donaciones/png/clases-donaciones.png) |
| Donaciones: DER | [donaciones/der-donaciones.puml](donaciones/der-donaciones.puml) | [PNG](donaciones/png/der-donaciones.png) |
| Logística: clases del dominio | [logistica/clases-logistica.puml](logistica/clases-logistica.puml) | [PNG](logistica/png/clases-logistica.png) |
| Logística: modelo de documentos (MongoDB) | [logistica/der-logistica.puml](logistica/der-logistica.puml) | [PNG](logistica/png/der-logistica.png) |
| Incentivos: clases del dominio | [incentivos/clases-incentivos.puml](incentivos/clases-incentivos.puml) | [PNG](incentivos/png/clases-incentivos.png) |
| Incentivos: DER | [incentivos/der-incentivos.puml](incentivos/der-incentivos.puml) | [PNG](incentivos/png/der-incentivos.png) |
| Notificaciones: clases del dominio | [notificaciones/clases-notificaciones.puml](notificaciones/clases-notificaciones.puml) | [PNG](notificaciones/png/clases-notificaciones.png) |
| Notificaciones: DER | [notificaciones/der-notificaciones.puml](notificaciones/der-notificaciones.puml) | [PNG](notificaciones/png/der-notificaciones.png) |
| Autenticación (SPI de Keycloak): clases | [auth/clases-auth.puml](auth/clases-auth.puml) | [PNG](auth/png/clases-auth.png) |
| API Gateway: clases | [gateway/clases-gateway.puml](gateway/clases-gateway.puml) | [PNG](gateway/png/clases-gateway.png) |
| Common Lib (shared kernel): clases | [common-lib/clases-common-lib.puml](common-lib/clases-common-lib.puml) | [PNG](common-lib/png/clases-common-lib.png) |
| Cliente Liviano: clases principales por capa | [cliente-liviano/clases-cliente-liviano.puml](cliente-liviano/clases-cliente-liviano.puml) | [PNG](cliente-liviano/png/clases-cliente-liviano.png) |
| Cliente Liviano: tablas de sesión (spring-session-jdbc) | [cliente-liviano/der-cliente-liviano.puml](cliente-liviano/der-cliente-liviano.puml) | [PNG](cliente-liviano/png/der-cliente-liviano.png) |
| Secuencia: de la propuesta aprobada a la entrega | [secuencias/sec-donacion-entrega.puml](secuencias/sec-donacion-entrega.puml) | [PNG](secuencias/png/sec-donacion-entrega.png) |
| Secuencia: hechos de donación hacia Incentivos y Notificaciones | [secuencias/sec-incentivos-notificaciones.puml](secuencias/sec-incentivos-notificaciones.puml) | [PNG](secuencias/png/sec-incentivos-notificaciones.png) |
| Secuencia: login y autorización | [secuencias/sec-login-autorizacion.puml](secuencias/sec-login-autorizacion.puml) | [PNG](secuencias/png/sec-login-autorizacion.png) |
| Secuencia: consulta GraphQL de entidades y necesidades | [secuencias/sec-consulta-graphql.puml](secuencias/sec-consulta-graphql.puml) | [PNG](secuencias/png/sec-consulta-graphql.png) |

Auth, gateway y `common-lib` no tienen modelo de datos propio, por eso no llevan DER. Las tablas que
crean las librerías (la base de Keycloak, Spring Session) no se diagraman, salvo las de sesión del
cliente liviano, que se muestran por ser la infraestructura que permite replicarlo.

## Criterios de notación

- **Enums:** nunca composición. Asociación dirigida si la clase guarda un atributo de ese tipo;
  dependencia punteada si solo lo devuelve o lo usa.
- **Referencias por id:** entre agregados el código guarda un `UUID`, no el objeto. Se dibujan como
  dependencia punteada (`«por id»`), no como asociación navegable.
- **Agregados:** las raíces llevan el estereotipo `<<AggregateRoot>>`; las jerarquías cerradas, `<<sealed>>`.
- **Colaboradores inyectados:** asociación dirigida con rol. Composición solo si la clase crea la
  parte y no la comparte. En el cliente liviano las asociaciones repetidas (`*Controller → Pantallas`,
  `*Rest → *Api`) van sin rol para no recargar la lámina.
- **Paquetes:** llevan nombres lógicos en mayúsculas; cuando agrupan más de un paquete Java, o cuando
  usan el nombre Java (gateway y auth), la leyenda de la lámina lo aclara.
- **Punteadas entre paquetes:** van sin etiqueta por una limitación de Graphviz. Pueden ser
  dependencias de uso o referencias por id; la leyenda de cada lámina dice cuáles son por id.
- **Tipos de otros módulos o del framework:** en un paquete propio de color gris, nunca dentro de un
  paquete del módulo.
- **DER:** las claves únicas se marcan `UQ` y los índices van en la leyenda. Las referencias sin
  integridad referencial se dibujan con línea punteada.
- **Componentes:** los cuatro servicios de negocio van dentro del componente compuesto «Servicios de
  negocio». Cada protocolo hacia afuera sale por un único puerto del compuesto, con su interfaz
  dibujada una sola vez. Hacia la infraestructura compartida (JDBC, AMQP, S3, OTLP) no se dibujan
  delegaciones; la nota anclada al compuesto dice qué servicio usa cada puerto. Sí se dibuja la
  delegación cuando el puerto lo usa un solo servicio (Mongo, proveedor de logística, N8N) y la del
  puerto REST hacia los cuatro. La validación del JWT contra Keycloak es una dependencia `«use» JWKS`.
- **Despliegue:** rutas de comunicación sin flecha, con el protocolo como estereotipo (`«JDBC»`,
  `«AMQP»`, `«HTTP»`…). Cada base es un artefacto `«database»` dentro del nodo de su motor y se une
  a su servicio. Las rutas compartidas (REST desde el gateway, AMQP, S3, OTLP) salen una sola vez
  del nodo «Servicios de negocio»; S3 lleva una nota porque Notificaciones no la usa. La validación
  del JWT es `«use» JWKS`.
- **Secuencias:** `break` para los caminos de error que terminan el pedido; flecha azul abierta para
  los mensajes AMQP y las llamadas asíncronas. No se dibujan activaciones.

## Cómo regenerar

Requiere PlantUML, Graphviz y la fuente Inter:

```bash
brew install plantuml graphviz && brew install --cask font-inter
```

```bash
./render.sh                              # todos los .puml -> png/ y svg/ de cada carpeta
./render.sh donaciones/der-donaciones.puml   # uno solo
python3 sistema/componentes.py && rsvg-convert -o sistema/png/componentes.png sistema/svg/componentes.svg
```

## Tema

- [common/tema-lucid.puml](common/tema-lucid.puml): paleta, marco, `$titulo(...)` y los procedimientos
  `$pk`, `$col`, `$fk` para las tablas de los DER.
- [common/tema-clases.puml](common/tema-clases.puml): colores de clases y paquetes
  (`$ABSTRACTA`, `$ENUM`, `$PLANTILLA`, `$SERVICIO`).

Notas de layout para Graphviz: las relaciones entre paquetes van al final y sin etiqueta. Llevan
`[norank]` solo en Donaciones, Notificaciones y el cliente liviano, donde quitarlo empeora la lámina;
en Logística, Incentivos, Auth, Gateway y `common-lib` se quitó porque reduce los cruces a la mitad
y el largo de las líneas en un tercio, medido sobre el SVG. Los enums se ubican al costado de su clase con `-right->`; los paquetes se ordenan en
grilla con enlaces `-[hidden]->`.
