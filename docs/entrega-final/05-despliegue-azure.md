# Despliegue en Azure con Docker Swarm

> **Estado:** `[PROPOSED]` pasos preparados, sin correr en un servidor. Al final está qué se verificó
> y qué no. Los datos de pruebas anteriores salen de la guía de Swarm (`scripts/swarm/README.md`).

Para Belén y Tade, que hacen el despliegue. Decisión del grupo (2026-12-11): una máquina virtual de
Azure con el plan de estudiantes, y el sistema en Docker Swarm con dos réplicas.

## Qué se decidió

| Qué | Decisión | Dónde está |
|---|---|---|
| Qué da el HTTPS | Caddy, como proxy delante del sistema. Pide el certificado solo. | `docker-compose.proxy.yml` y [su registro de decisión](../adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md), que queda propuesto |
| Los datos | Con volumen para PostgreSQL, MongoDB y MinIO: un reinicio no borra las cuentas ni los datos. | `docker-stack.publica.yml` |
| Las fotos de recepción | Corregido en el código (SPEC-12, PR 1033), ya integrado en `ENTREGA_7`. | Ver [Fotos de recepción](#fotos-de-recepción) |

## 1. La máquina

- **Memoria:** 16 GB. `[VERIFIED]` Los topes de memoria de `docker-stack.override.yml` suman 8,5 GB con
  una réplica y 11,7 GB con dos (cuenta del 2026-12-11).
- **Disco:** SSD. `[DOCUMENTED]` En la prueba del 2 y 3 de diciembre, con un disco lento, PostgreSQL tardó
  660 segundos en quedar sano y el despliegue completo, 956. El chequeo está en el paso 2.
- **Sistema:** Linux con Docker Engine, Git, Java 21, Maven y Node.
- **Nombre:** ponerle una etiqueta de DNS a la IP pública. `[INFERRED]` Queda como
  `<etiqueta>.<región>.cloudapp.azure.com` y no cambia aunque la máquina se reinicie.
- **Puertos de entrada:** 80, 443, 8443, 9443 y 8444, y el 22 limitado a las IP del grupo. No abrir el
  8090, el 8180 ni el 3000: Swarm los publica sin HTTPS.

## 2. Preparar la máquina

```bash
git clone <repositorio> && cd DonaTrack-TP-DDS && git switch <rama a entregar>   # con esta rama y la de las fotos ya integradas
docker swarm init
docker run --rm --entrypoint sh postgres:16-alpine -c 'pg_test_fsync -s 2 -f /var/lib/postgresql/data/f | head -12'
mvn clean package -DskipTests
docker compose -f docker-compose.preprod.yml build
docker compose -f docker-compose.preprod.yml pull --ignore-buildable
docker pull curlimages/curl
```

La tercera línea mide el disco. `[DOCUMENTED]` La PC donde el arranque tardó 956 segundos dio unas 30
escrituras por segundo: si la máquina da un número parecido, cambiar el disco antes de seguir.

## 3. Las variables

No usar el `.env` del repositorio: tiene claves de desarrollo. Crear uno aparte, que git ignora, y
ponerle el nombre público:

```bash
bash scripts/generar-env-db.sh .env.publica
NOMBRE=<etiqueta>.<región>.cloudapp.azure.com
sed -i -E '/^(KC_HOSTNAME|CLIENTE_LIVIANO_BASE_URL)=/d' .env.publica
cat >> .env.publica <<EOF
PUBLICA_HOST=$NOMBRE
CLIENTE_LIVIANO_BASE_URL=https://$NOMBRE
KC_HOSTNAME=https://$NOMBRE:8443
PUBLICA_URL_MINIO=https://$NOMBRE:9443
PUBLICA_URL_GATEWAY=https://$NOMBRE:8444
PROXY_OPCIONES="email <correo del grupo>"
DEMO_PASSWORD=$(openssl rand -hex 8)
EOF
```

- `DEMO_PASSWORD` es la clave común de las cuentas de la demo. La de administración es
  `AUTH_ADMIN_PASSWORD`. Las dos quedan en `.env.publica`: se le pasan a quien graba por un canal
  privado, nunca por el repositorio.
- `PROXY_OPCIONES` lleva el correo con el que el proxy pide el certificado. Va entre comillas.
- El nombre tiene que estar bien **antes** del primer despliegue: Keycloak guarda las direcciones al
  crear la base. Para cambiarlo hay que [empezar de cero](#6-antes-de-grabar-y-si-algo-se-cae).

## 4. Desplegar, levantar el proxy y cargar los datos

```bash
DONATRACK_PUBLICA=true DONATRACK_REPLICAS=2 ENV_FILE=.env.publica scripts/swarm/desplegar.sh
docker compose --env-file .env.publica -f docker-compose.proxy.yml up -d
scripts/swarm/verificar-replicas.sh --sin-desplegar
ENV_FILE=.env.publica scripts/swarm/sembrar.sh
```

- El proxy va enseguida después de desplegar: `[INFERRED]` el sitio no termina de arrancar hasta que
  llega a Keycloak por el nombre público.
- La tercera línea termina con «Todas las comprobaciones pasaron».
- La cuarta carga seis meses de historia y lo de hoy. Pide la base vacía: corre una sola vez por
  despliegue.
- `[DOCUMENTED]` En la prueba de diciembre, dos réplicas no arrancaron de una vez en un disco lento. Si
  pasa, desplegar con `DONATRACK_REPLICAS=1` y subir de a un servicio:
  `docker service scale donatrack_<servicio>=2`.

## 5. Comprobar

1. El proxy consiguió el certificado: `docker compose --env-file .env.publica -f docker-compose.proxy.yml logs proxy` no muestra
   errores y `https://<nombre>` abre sin aviso del navegador. Si no lo consigue, ver
   [Si el certificado no sale](#si-el-certificado-no-sale).
2. Desde adentro de la red, Keycloak responde por su dirección pública. Tiene que dar `200`:

   ```bash
   docker run --rm --network donatrack_preprod-network curlimages/curl -s -o /dev/null -w '%{http_code}\n' \
     "https://<nombre>:8443/realms/donatrack/.well-known/openid-configuration"
   ```

3. Desde un navegador de afuera: abrir el sitio, ingresar con una cuenta de la demo y ver una foto de
   una donación.
4. Correr los [casos de prueba](04-casos-de-prueba.md), empezando por CP-01, CP-03 y CP-04.

El tablero de Grafana no sale a internet. Para verlo desde una PC del grupo:
`ssh -L 3000:localhost:3000 <usuario>@<nombre>` y abrir `http://localhost:3000`.

## 6. Antes de grabar, y si algo se cae

- **Otro camión en la calle**, sin borrar nada (hasta dos veces):
  `ENV_FILE=.env.publica scripts/swarm/sembrar.sh vivo`
- **Si la máquina se reinició:** `[INFERRED]` los datos siguen en los volúmenes (sin probar). Mirar con `docker ps` que el proxy esté
  arriba; si no, levantarlo con la segunda línea del paso 4. Después, repetir el paso 5.
- **Empezar de cero** (otra carga de datos, otra versión del código, o cambió el nombre público):

  ```bash
  git log -1 --oneline                                   # la versión que se va a desplegar
  docker compose -f docker-compose.preprod.yml build     # sin esto se despliegan las imágenes viejas
  docker compose --env-file .env.publica -f docker-compose.proxy.yml down   # sin -v: conserva el certificado
  docker stack rm donatrack
  # esperar a que `docker ps` no muestre contenedores del sistema
  docker volume rm donatrack_datos_postgres donatrack_datos_mongodb donatrack_datos_minio
  DONATRACK_PUBLICA=true DONATRACK_REPLICAS=2 ENV_FILE=.env.publica scripts/swarm/desplegar.sh
  docker compose --env-file .env.publica -f docker-compose.proxy.yml up -d
  ENV_FILE=.env.publica scripts/swarm/sembrar.sh
  ```

  Las cuentas creadas a mano y lo hecho en los ensayos no vuelven. Los datos de demo tienen fecha: lo
  que el cargador deja para «hoy» envejece, así que conviene empezar de cero el día de la grabación y
  otra vez antes de la defensa.

  El stack corre las imágenes `donatrack/*:preprod` construidas en la máquina: actualizar el repo no
  cambia lo que corre hasta volver a construirlas.
- **Plan B para la grabación:** el entorno local con Docker Compose y el mismo cargador de datos, que
  es el camino ya probado. Está en [04-casos-de-prueba.md](04-casos-de-prueba.md#datos-de-demo).

## Si el certificado no sale

El proxy prueba primero con Let's Encrypt y después con ZeroSSL
([documentación de Caddy](https://caddyserver.com/docs/automatic-https)). `[INFERRED]` El nombre de Azure
comparte el cupo semanal de Let's Encrypt con todos los que usan `azure.com`, así que puede fallar sin
que haya nada mal en la máquina.

1. Leer el motivo: `docker compose --env-file .env.publica -f docker-compose.proxy.yml logs proxy | grep -i error`.
2. Si dice que no pudo validar el nombre: revisar que el 80 y el 443 estén abiertos y que el nombre
   apunte a la máquina.
3. Si dice que se pasó de un límite: esperar a que pruebe con la otra autoridad. Lo reintenta solo.
4. Si ninguna lo emite: apuntar a la IP un nombre de otro dominio, cambiar el nombre en `.env.publica`
   y [empezar de cero](#6-antes-de-grabar-y-si-algo-se-cae).

`[INFERRED]` Sin certificado válido el ingreso no anda: el sitio le habla a Keycloak por HTTPS.

## Fotos de recepción

`[OBSERVED]` Las fotos que sube la organización al confirmar una entrega se ven en la portada y en los
historiales, pero el servicio de Logística pedía sesión para servirlas. Con la seguridad encendida, que
es como viene Swarm, el navegador recibía un error y la foto no aparecía.

La corrección ([SPEC-12](../specs/active/SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md), PR 1033)
ya está en `ENTREGA_7`: la foto de una entrega confirmada se ve sin sesión, y la de una sin confirmar
sigue siendo de su organización. Hay que desplegar una rama que la incluya.

## Qué está verificado y qué no

| Qué | Cómo |
|---|---|
| Los tres archivos del despliegue se combinan: cada servicio recibe su dirección pública y las tres bases, su volumen | `[VERIFIED]` `docker stack config`, 2026-12-11 |
| El proxy reparte bien: cada puerto a su servicio, del gateway solo las fotos, el nombre público llega también desde adentro de la red y una dirección de visitante inventada no pasa | `[VERIFIED]` Prueba local en Swarm con cuatro servicios de mentira y certificados locales, 2026-12-11 |
| El cargador entra a la red del despliegue, recibe las claves por variable y corta si falta la dirección de las fotos | `[VERIFIED]` Pruebas con un Docker simulado (`scripts/tests/test_swarm_publica.py`) |
| El certificado de una autoridad pública para el nombre de Azure | Sin probar |
| El sistema real detrás del proxy, el ingreso de punta a punta y el cargador contra un despliegue real | Sin probar. `[DOCUMENTED]` Con Docker Compose y túneles hay una receta, usada en la demo del 2026-11-12 |
| Un reinicio de la máquina con los volúmenes | Sin probar. `[OBSERVED]` Son las rutas que usa el entorno de desarrollo |
