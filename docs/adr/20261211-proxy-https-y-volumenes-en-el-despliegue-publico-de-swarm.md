# Proxy HTTPS y volúmenes en el despliegue público de Swarm

- Status: proposed
- Date: 2026-12-11
- Deciders: Tade (elección del proxy y pedido de analizar los volúmenes, 2026-12-11), tras la decisión del grupo de desplegar en una máquina de Azure con Docker Swarm; redacción asistida por agente. Pendiente de la revisión del grupo.
- Tags: despliegue, docker, swarm, https, proxy, caddy, volumenes, entrega-final

> **Relación propuesta:** este ADR **enmienda** dos puntos del
> [ADR de despliegue en Docker Swarm](./20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md)
> (`proposed`), y solo para el despliegue con dirección pública: «sin proxy delante» y los datos sin
> volumen. El stack de las pruebas locales y de la defensa en una PC no cambia. La relación la aprueba
> un revisor humano (AGENTS.md §9.3).

## Contexto y Problema

`[OBSERVED]` El grupo decidió el 2026-12-11 desplegar el sistema en una máquina virtual de Azure con
Docker Swarm, para dar el enlace al sitio que pide la entrega final. El sitio tiene que quedar arriba
varios días, hasta la defensa.

`[OBSERVED]` Punto de partida, en la rama `ENTREGA_7`:

- **Entrada.** El stack publica el cliente liviano (8090), Keycloak (8180) y Grafana (3000) en HTTP,
  pensado para `http://localhost` (`scripts/swarm/generar-stack.js`, `PUERTOS_PUBLICADOS`). El ADR de
  Swarm dice «sin proxy delante».
- **Emisor.** El cliente liviano reenvía el emisor de Keycloak a `keycloak:8080` solo si el emisor es
  `http://localhost` o `127.0.0.1` (`cliente-liviano/docker-entrypoint.sh`). Con otro emisor y esa
  variable puesta, el contenedor no arranca.
- **Fotos.** Las fotos con URL firmada salen de MinIO y las de recepción, del gateway. En Swarm ninguno
  de los dos está publicado, y sus URL públicas apuntan a nombres internos
  (`docker-compose.preprod.yml`: `http://minio:9000` y `http://logistica-service:8083`).
- **Datos.** PostgreSQL, MongoDB, MinIO y RabbitMQ no tienen volumen en el stack
  (`target/swarm/stack.json`, generado el 2026-12-11). El realm de Keycloak vive en PostgreSQL.
- **Antecedente.** La demo pública de la entrega 6 resolvió lo mismo con Docker Compose y cuatro
  túneles de Cloudflare (`docker-compose.publica.yml`, `docs/testing/demo-publica-tunel.md`).

Problema: ¿cómo se abre el stack de Swarm a internet con HTTPS y una dirección que no cambie, y qué
pasa con los datos si la máquina o una base se reinician?

## Atributos de Calidad y Drivers de Decisión

- **Seguridad.** Las claves no viajan sin cifrar. Lo que se abre a internet es lo mínimo.
- **Disponibilidad.** El enlace que se manda al profesor sigue sirviendo después de un reinicio.
- **Costo de cambio.** Faltan tres días para la entrega: lo que se sume tiene que ser poco y reversible.
- **No tocar lo que anda.** El stack de las pruebas locales y el del CI quedan como están.

## Alternativas Consideradas

Entrada:

- **P1. Caddy como proxy inverso**, en un contenedor suelto en la red del stack.
- **P2. Túneles de Cloudflare**, como en la demo pública de la entrega 6.
- **P3. Sin HTTPS**: publicar los puertos en HTTP con el nombre de la máquina.
- **P4. Que Keycloak y el cliente liviano terminen el TLS**, cada uno con su certificado.

Datos:

- **V1. Volúmenes para PostgreSQL, MongoDB y MinIO**, solo en el despliegue público.
- **V2. Sin volúmenes**: si algo se reinicia, se despliega y se siembra de nuevo.
- **V3. Volúmenes también para RabbitMQ.**

## Resultado de la Decisión

Se eligen **P1** y **V1**.

1. **Proxy.** `docker-compose.proxy.yml` levanta Caddy (`caddy:2.10-alpine`) como proyecto aparte, unido
   a la red del stack, que es *attachable*. Queda fuera del stack: `[INFERRED]` un puerto publicado por
   Swarm pasa por su malla de entrada, que cambia la dirección de origen del visitante, y el gateway
   limita pedidos por esa dirección. `scripts/swarm/Caddyfile` define cuatro orígenes sobre el
   nombre público de la máquina, uno por cada cosa que abre el navegador:

   | Puerto | Va a | Para qué |
   |---|---|---|
   | 443 | `cliente-liviano:8090` | El sitio |
   | 8443 | `keycloak:8080` | Ingreso, registro y emisor de los tokens |
   | 9443 | `minio:9000`, menos `/minio/*` | Fotos con URL firmada, para leer y para subir |
   | 8444 | `api-gateway:8086`, solo `GET /api/entregas/{id}/fotos/{fotoId}`; el resto, `404` | Fotos de recepción |

   El 80 queda para el pedido del certificado y para redirigir a HTTPS.
2. **Certificado.** Lo pide y lo renueva Caddy. Se guarda en un volumen propio.
3. **El nombre público, también por dentro.** El proxy lleva el nombre público como alias en la red del
   stack. Así el cliente liviano llega a Keycloak por `KC_HOSTNAME` sin salir a internet y con el mismo
   certificado. `generar-stack.js` le quita `KEYCLOAK_LOCAL_FORWARD_TO` al cliente.
4. **El gateway no se publica.** Sigue la propuesta del ADR de Swarm: del gateway sale a internet una
   sola ruta, y por el proxy. Los puertos que publica Swarm (8090, 8180 y 3000) quedan cerrados en el
   firewall de la máquina.
5. **Volúmenes.** `docker-stack.publica.yml` les da volumen a PostgreSQL, MongoDB y MinIO, con las
   mismas rutas que `docker-compose.yml`. RabbitMQ sigue sin volumen.
6. **Todo es opcional.** Entra con `DONATRACK_PUBLICA=true` en `scripts/swarm/desplegar.sh`. Sin esa
   variable el stack es el de siempre.

Justificación: P1 es la única alternativa que da HTTPS con una dirección fija y una sola pieza nueva.
El proxy es un Adaptador de entrada, fuera del dominio y de los servicios: ninguno cambia su código ni
sus contratos (bajo acoplamiento, y abierto a extensión sin modificar lo que anda). V1 repite una
configuración que el entorno de desarrollo ya usa, así que no introduce un comportamiento nuevo de las
bases.

## Consecuencias

### Positivas

- Las claves y los tokens viajan cifrados, y el navegador no bloquea fotos por contenido mixto.
- De la API solo se abre una ruta de lectura. El límite de pedidos del gateway no queda expuesto a
  encabezados puestos desde afuera.
- La dirección no cambia al reiniciar y, `[INFERRED]` con los volúmenes, el realm y los datos sobreviven
  a un reinicio (sin probar).
- El stack local, el del CI y el de la defensa en una PC no cambian.

### Negativas

- Una imagen nueva (`caddy`) y un contenedor fuera del stack: Swarm no lo vigila ni lo replica. Lo
  reinicia Docker (`restart: unless-stopped`).
- MinIO queda alcanzable por el 9443 con cualquier método, porque el navegador sube fotos con una URL
  firmada. Lo protegen los buckets privados y la clave raíz; el proxy no deja pasar `/minio/*`.
- La consola y la API de administración de Keycloak quedan alcanzables por el 8443, protegidas por la
  clave de `KC_BOOTSTRAP_ADMIN_PASSWORD`, igual que con los túneles.
- Con volúmenes, empezar de cero pide borrarlos a mano. Cambiar las direcciones públicas también: el
  realm las lee solo con la base vacía.
- `[INFERRED]` Con volumen, un PostgreSQL cortado a mitad de su primera inicialización puede quedar a
  medio crear. La guía de Swarm registra ese corte con un disco lento; por eso los pasos de Azure piden
  medir el disco antes.
- El certificado depende de que la autoridad lo emita para el nombre de la máquina. No se probó. Let's
  Encrypt da hasta 50 certificados por semana por dominio registrado
  ([límites](https://letsencrypt.org/docs/rate-limits/)); `[INFERRED]` el nombre regional de Azure cuenta
  dentro de `azure.com`, que comparten todos sus clientes. Si falla, Caddy prueba con ZeroSSL. Si
  ninguna lo emite, queda apuntar a la máquina un nombre de otro dominio.
- Bajar el stack pide bajar antes el proxy: la red no se borra con un contenedor enganchado.

## Validación

- `[VERIFIED]` (2026-12-11) `caddy validate` acepta `scripts/swarm/Caddyfile` con `caddy:2.10-alpine`.
- `[VERIFIED]` (2026-12-11) Prueba local en Swarm, con cuatro servicios de mentira con los nombres del
  stack y certificados locales: cada puerto llega a su servicio; el 8444 responde `404` a todo lo que no
  es el `GET` de una foto de recepción; el 80 redirige a HTTPS; y un contenedor de un servicio de la red llega al
  proxy por el nombre público.
- `[VERIFIED]` (2026-12-11) En la misma prueba, el proxy reemplaza un `X-Forwarded-For` inventado por
  quien pide: al servicio le llega la dirección desde la que se conectó.
- `[VERIFIED]` (2026-12-11) `docker stack config` combina los tres archivos: cada servicio recibe su
  dirección pública y PostgreSQL, MongoDB y MinIO suman su volumen a los montajes que ya tenían.
- `[VERIFIED]` (2026-12-11) `docker stack config` ignora un valor vacío en un override: por eso
  `KEYCLOAK_LOCAL_FORWARD_TO` se quita en `generar-stack.js` y no en `docker-stack.publica.yml`.
- Sin probar: el stack real detrás del proxy, el certificado de una autoridad pública, el ingreso de
  punta a punta y un reinicio con los volúmenes.

## Análisis por alternativa

### P1. Caddy como proxy inverso

- A favor: certificado automático; dirección fija; un archivo de configuración corto; las fotos pasan
  por el mismo lugar; el gateway no se publica.
- En contra: imagen nueva; queda fuera de Swarm; sin probar en un servidor.

### P2. Túneles de Cloudflare

- A favor: ya están en el repositorio y se usaron con Compose; no piden abrir puertos.
- En contra: la dirección cambia cada vez que se recrea un túnel, y el realm y las fotos sembradas la
  guardan; no hay garantía de disponibilidad; en Swarm habría que publicar MinIO y el gateway en el
  host, contra lo que propone el ADR de Swarm.

### P3. Sin HTTPS

- A favor: no suma nada.
- En contra: las claves viajan sin cifrar; hay que publicar el gateway; `[INFERRED]` Keycloak pide
  HTTPS a quien no llega de una red privada, y que ande dependería de que Swarm cambia la dirección de
  origen.

### P4. TLS en Keycloak y en el cliente liviano

- A favor: sin pieza nueva.
- En contra: hay que conseguir y renovar los certificados con otra herramienta y montarlos en dos
  imágenes; MinIO y el gateway quedan sin resolver.

### V1. Volúmenes para PostgreSQL, MongoDB y MinIO

- A favor: un reinicio no borra el realm, las cuentas ni las fotos; son las rutas que ya usa
  `docker-compose.yml`.
- En contra: empezar de cero pide borrarlos; un primer arranque cortado puede dejarlos a medias.

### V2. Sin volúmenes

- A favor: cada despliegue arranca limpio; es lo que se probó en la entrega 7.
- En contra: un reinicio de la máquina o de PostgreSQL deja el sitio sin cuentas hasta que alguien
  despliega y siembra de nuevo, y lo hecho a mano se pierde.

### V3. Volúmenes también para RabbitMQ

- A favor: los mensajes en cola sobreviven.
- En contra: `[INFERRED]` RabbitMQ guarda sus datos por nombre de nodo, que en Swarm cambia con cada
  tarea; y una cola persistida choca con una redeclaración con otros argumentos, que el ADR de Swarm ya
  registra. Los servicios vuelven a declarar sus colas al reconectar.

## Links

- [ADR de despliegue en Docker Swarm](./20261118-despliegue-en-docker-swarm-de-un-nodo-con-replicas.md)
- [ADR de rate limiting en el gateway](./20261115-rate-limiting-en-el-api-gateway-por-cuenta-o-por-ip.md)
- [Guía del stack de Swarm](../../scripts/swarm/README.md#dirección-pública-y-datos-de-demo)
- [Pasos para la máquina de Azure](../entrega-final/05-despliegue-azure.md)
- [Demo pública por túnel](../testing/demo-publica-tunel.md)
