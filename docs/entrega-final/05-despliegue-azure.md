# Despliegue en Azure con Docker Swarm

> **Estado:** desplegado el 2026-12-13 y actualizado el 2026-12-14 con `ENTREGA_7` en `c40e47d5b`:
> **<https://donatrack-grupo5.northcentralus.cloudapp.azure.com>**. Los pasos de abajo son los que se
> corrieron, con las correcciones que salieron al correrlos. Al final está qué se verificó y qué no. Los
> datos de pruebas anteriores salen de la guía de Swarm (`scripts/swarm/README.md`).

Para Belén y Tade, que hacen el despliegue. Decisión del grupo (2026-12-11): una máquina virtual de
Azure con el plan de estudiantes, y el sistema en Docker Swarm con dos réplicas.

## Qué se decidió

| Qué | Decisión | Dónde está |
|---|---|---|
| Qué da el HTTPS | Caddy, como proxy delante del sistema. Pide el certificado solo. | `docker-compose.proxy.yml` y [su registro de decisión](../adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md), que queda propuesto |
| Los datos | Con volumen para PostgreSQL, MongoDB y MinIO: un reinicio no borra las cuentas ni los datos. | `docker-stack.publica.yml` |
| Las fotos de recepción | Corregido en el código (SPEC-12, PR 1033), ya integrado en `ENTREGA_7`. | Ver [Fotos de recepción](#fotos-de-recepción) |
| La máquina | `donatrack-vm` en el grupo de recursos `donatrack-rg`: North Central US, B4as_v2 (4 vCPU, 16 GB), Ubuntu Server 24.04 LTS, SSD prémium de 64 GiB, IP estática. | Portal de Azure, suscripción Azure for Students |

## 1. La máquina

- **Región:** `[OBSERVED]` La suscripción Azure for Students solo deja crear recursos en `newzealandnorth`,
  `brazilsouth`, `northcentralus`, `chilecentral` y `canadacentral` (asignación «Allowed resource deployment
  regions», en Directiva → Tareas → Parámetros). En East US la creación falla con
  `RequestDisallowedByAzure`. Se usó North Central US.
- **Memoria:** 16 GB. `[VERIFIED]` Los topes de memoria de `docker-stack.override.yml` suman 8,5 GB con
  una réplica y 11,7 GB con dos (cuenta del 2026-12-11).
- **Tamaño:** `[OBSERVED]` En North Central US el único de 16 GB disponible para la suscripción fue la
  **B4as_v2** (4 vCPU, US$ 0,15 la hora, 2026-12-13). Es de la serie B: rinde con créditos de CPU que junta
  mientras está quieta. Si un arranque tarda mucho más de lo normal, mirar «CPU Credits Remaining» en
  Supervisión → Métricas.
- **Disco:** SSD prémium. `[DOCUMENTED]` En la prueba del 2 y 3 de diciembre, con un disco lento, PostgreSQL
  tardó 660 segundos en quedar sano y el despliegue completo, 956. `[VERIFIED]` El SSD prémium de 64 GiB dio
  471 escrituras por segundo con `fdatasync` (2026-12-13). El chequeo está en el paso 2.
- **Sistema:** Linux con Docker Engine, Git, Java 21, Maven y Node. Se usó Ubuntu Server 24.04 LTS.
- **Nombre:** etiqueta de DNS en la IP pública (IP pública → Configuración). `[VERIFIED]` Queda como
  `donatrack-grupo5.northcentralus.cloudapp.azure.com`. La IP es estática: no cambia al detener la máquina.
- **Puertos de entrada:** 80, 443, 8443, 9443 y 8444 (regla `donatrack-web` en `donatrack-vm-nsg`), y el 22
  limitado a las IP del grupo. No abrir el 8090, el 8180 ni el 3000: Swarm los publica sin HTTPS.
  `[OBSERVED]` La máquina solo tiene IPv4: en la regla del 22 va la IPv4 de cada uno (la que muestra
  <https://api.ipify.org>), no la IPv6.
- **Acceso:** usuario `azureuser`. La contraseña se pasa por un canal privado.
- **Apagado:** «Detener» desde el portal, hasta que diga «Detenida (desasignada)»: apagada desde la terminal
  sigue cobrando. Tiene apagado automático a las 03:00.

## 2. Preparar la máquina

En una máquina nueva de Ubuntu:

```bash
curl -fsSL https://get.docker.com | sudo sh
sudo usermod -aG docker $USER                                      # salir y volver a entrar por SSH
sudo apt update && sudo apt install -y git openjdk-21-jdk maven nodejs
```

Conviene trabajar dentro de `tmux new -s donatrack`: si se corta el SSH, lo que corre sigue
(`tmux attach -t donatrack` para volver).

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
NOMBRE=donatrack-grupo5.northcentralus.cloudapp.azure.com
sed -i -E '/^(KC_HOSTNAME|CLIENTE_LIVIANO_BASE_URL)=/d' .env.publica
cat >> .env.publica <<EOF
PUBLICA_HOST=$NOMBRE
CLIENTE_LIVIANO_BASE_URL=https://$NOMBRE
KC_HOSTNAME=https://$NOMBRE:8443
PUBLICA_URL_MINIO=https://$NOMBRE:9443
PUBLICA_URL_GATEWAY=https://$NOMBRE:8444
PROXY_OPCIONES="email <correo del grupo>"
DEMO_PASSWORD=$(openssl rand -hex 8)
GRAFANA_ADMIN_USER=admin
GRAFANA_ADMIN_PASSWORD=$(openssl rand -hex 12)
EOF
chmod 600 .env.publica
```

- El bloque se corre **una sola vez**: si se repite, `generar-env-db.sh` no pisa el archivo, pero el
  `cat >>` duplica las líneas. Si pasa, borrar `.env.publica` y empezar el paso de nuevo.
- `DEMO_PASSWORD` es la clave común de las cuentas de la demo. La de administración es
  `AUTH_ADMIN_PASSWORD`. Las dos quedan en `.env.publica`: se le pasan a quien graba por un canal
  privado, nunca por el repositorio. Para verlas:
  `grep -E '^(DEMO_PASSWORD|AUTH_ADMIN_EMAIL|AUTH_ADMIN_PASSWORD)=' .env.publica`.
- `PROXY_OPCIONES` lleva el correo con el que el proxy pide el certificado. Va entre comillas.
- `GRAFANA_ADMIN_USER` y `GRAFANA_ADMIN_PASSWORD`: `[OBSERVED]` `generar-env-db.sh` no las crea y el stack las
  pide; sin ellas, `desplegar.sh` corta con «required variable GRAFANA_ADMIN_PASSWORD is missing a value».
- El ingreso con Google lleva tres variables más: ver [Ingreso con Google](#ingreso-con-google).
- El nombre tiene que estar bien **antes** del primer despliegue: Keycloak guarda las direcciones al
  crear la base. Para cambiarlo hay que [empezar de cero](#6-antes-de-grabar-y-si-algo-se-cae).

## 4. Desplegar, levantar el proxy y cargar los datos

Primero con **una réplica**, después se escala a dos:

```bash
DONATRACK_PUBLICA=true DONATRACK_REPLICAS=1 ENV_FILE=.env.publica scripts/swarm/desplegar.sh
docker compose --env-file .env.publica -f docker-compose.proxy.yml up -d
watch -n 10 docker service ls          # hasta que todo esté en 1/1 (minio-init queda en 0/1: corre una vez)
docker service logs donatrack_donaciones-service 2>&1 | grep -i "catalog data initialized"
bash scripts/swarm/verificar-replicas.sh --sin-desplegar
ENV_FILE=.env.publica bash scripts/swarm/sembrar.sh
for s in donaciones-service logistica-service incentivos-service notificaciones-service api-gateway cliente-liviano; do
  docker service scale donatrack_$s=2
done
```

- `desplegar.sh` termina enseguida: los servicios arrancan en segundo plano. `[OBSERVED]` En la B4as_v2
  tardaron entre 20 y 30 minutos.
- El proxy va enseguida después de desplegar: `[INFERRED]` el sitio no termina de arrancar hasta que
  llega a Keycloak por el nombre público. `[OBSERVED]` Los primeros minutos el proxy registra errores
  «lookup keycloak … server misbehaving» y responde 502: es Keycloak que todavía no arrancó.
- La línea del catálogo tiene que decir «Catalog data initialized successfully with 8 subcategories»
  **antes** de sembrar. `[OBSERVED]` El 2026-12-14, desplegando con dos réplicas desde el principio, el
  catálogo de arranque de Donaciones quedó a medias (solo la categoría Alimentos, sin subcategorías) y
  `sembrar.sh` se detuvo con «El catálogo no tiene estas subcategorías: ['Frutas', 'No Perecederos']».
  `[INFERRED]` Esa carga no va en una transacción: si la réplica se reinicia en el medio, la siguiente ve
  datos y no la completa. Con una réplica no pasó. Si pasa, [empezar de cero](#6-antes-de-grabar-y-si-algo-se-cae).
- `verificar-replicas.sh` termina con «Todas las comprobaciones pasaron». `[OBSERVED]` En el repositorio
  no tiene permiso de ejecución: se corre con `bash`.
- `sembrar.sh` carga seis meses de historia y lo de hoy. Pide la base vacía: corre una sola vez por
  despliegue, y no hay que cortarlo; mientras corre, la terminal no acepta comandos. Al terminar muestra la
  tabla de cuentas.
- Al escalar, cada servicio termina con «converged». Como el catálogo ya existe, las réplicas nuevas no lo
  vuelven a cargar.

## 5. Comprobar

1. El proxy consiguió el certificado: `docker compose --env-file .env.publica -f docker-compose.proxy.yml logs proxy | grep -i "certificate obtained"`
   muestra la línea y `https://<nombre>` abre sin aviso del navegador. `[VERIFIED]` 2026-12-13, de Let's
   Encrypt al primer intento. Si no lo consigue, ver [Si el certificado no sale](#si-el-certificado-no-sale).
2. Desde adentro de la red, Keycloak responde por su dirección pública. Tiene que dar `200`. Va en una sola
   línea: pegado con la `\` en el medio, curl responde `000` («Port number was not a decimal number»).

   ```bash
   docker run --rm --network donatrack_preprod-network curlimages/curl -sS -o /dev/null -w '%{http_code}\n' "https://<nombre>:8443/realms/donatrack/.well-known/openid-configuration"
   ```

3. Desde un navegador de afuera: abrir el sitio, ingresar con una cuenta de la demo (por ejemplo
   `lucia.fernandez@demo.donatrack.test`) y ver una foto de una donación (`comedor.lospibes@demo.donatrack.test`
   tiene entregas con fotos).
4. Correr los [casos de prueba](04-casos-de-prueba.md), empezando por CP-01, CP-03 y CP-04.

Para saber qué versión corre: `git log -1 --format='%h %s'` en la carpeta del repo, y la fecha de la imagen
(en UTC) con `docker image ls donatrack/cliente-liviano --format '{{.Repository}}:{{.Tag}} {{.CreatedAt}}'`.
Tiene que ser posterior al último `git pull` (`git reflog -1 --date=iso`).

El tablero de Grafana no sale a internet. Para verlo desde una PC del grupo (con su IP en la regla del 22):
`ssh -L 3000:localhost:3000 <usuario>@<nombre>` y abrir `http://localhost:3000`, con `GRAFANA_ADMIN_USER` y
`GRAFANA_ADMIN_PASSWORD`.

## 6. Antes de grabar, y si algo se cae

- **Otro camión en la calle**, sin borrar nada (hasta dos veces):
  `ENV_FILE=.env.publica bash scripts/swarm/sembrar.sh vivo`
- **Si la máquina se reinició:** `[INFERRED]` los datos siguen en los volúmenes (sin probar). Mirar con `docker ps` que el proxy esté
  arriba; si no, levantarlo con la segunda línea del paso 4. Después, repetir el paso 5.

- **Si cambió el código:** «Empezar de cero» **no** rearma las imágenes: despliega las `donatrack/*:preprod`
  que haya en la máquina. Primero, en la carpeta del repo:

  ```bash
  git pull && git log -1 --format='%h %s'      # tiene que mostrar el commit que se quiere desplegar
  mvn clean package -DskipTests
  docker compose -f docker-compose.preprod.yml build
  ```

  `[OBSERVED]` Si `git pull` se queja por cambios en los permisos de los scripts: `git config core.fileMode false`.
- **Empezar de cero** (otra carga de datos, cambió el nombre público, cambiaron las variables de Keycloak o de
  Google, o el catálogo quedó a medias):

  ```bash
  git log -1 --oneline                                   # la versión que se va a desplegar
  docker compose -f docker-compose.preprod.yml build     # sin esto se despliegan las imágenes viejas
  docker compose --env-file .env.publica -f docker-compose.proxy.yml down   # sin -v: conserva el certificado
  docker stack rm donatrack
  # esperar a que `docker ps` no muestre contenedores del sistema
  docker volume rm donatrack_datos_postgres donatrack_datos_mongodb donatrack_datos_minio
  ```

  Y después, el [paso 4](#4-desplegar-levantar-el-proxy-y-cargar-los-datos) completo: una réplica, el
  catálogo, sembrar y escalar a dos.

  Las cuentas creadas a mano y lo hecho en los ensayos no vuelven. Los datos de demo tienen fecha: lo
  que el cargador deja para «hoy» envejece, así que conviene empezar de cero el día de la grabación y
  otra vez antes de la defensa. `[OBSERVED]` Todo el ciclo lleva cerca de una hora en la B4as_v2.
- **Lo que gasta datos de la demo:** aprobar la solicitud del Hogar Esperanza, aprobar o descartar
  propuestas, confirmar entregas o mover el camión. Mirar y navegar no gasta nada.
- **Plan B para la grabación:** el entorno local con Docker Compose y el mismo cargador de datos, que
  es el camino ya probado. Está en [04-casos-de-prueba.md](04-casos-de-prueba.md#datos-de-demo).

## Ingreso con Google

El botón «Continuar con Google» aparece solo con las dos credenciales y `GOOGLE_HABILITADO=true`
(`.env.example`, SPEC-06 E2-05). `generar-env-db.sh` las deja vacías y en `false`.

1. Pedirle al equipo de auth el `GOOGLE_CLIENT_ID` y el `GOOGLE_CLIENT_SECRET`, por un canal privado.
2. Ponerlas en **`.env.publica`**, no en `.env.google`: `desplegar.sh` lee un solo archivo (`ENV_FILE`). El
   `.env.google` es para levantar el entorno local con Docker Compose (`auth-service/README.md`).

   ```bash
   sed -i -E '/^GOOGLE_(CLIENT_ID|CLIENT_SECRET|HABILITADO)=/d' .env.publica
   nano .env.publica      # al final: GOOGLE_CLIENT_ID=…, GOOGLE_CLIENT_SECRET=… y GOOGLE_HABILITADO=true, sin espacios después del =
   ```

3. En Google Cloud Console (APIs y servicios → Credenciales → el cliente OAuth), sumar a «URI de
   redireccionamiento autorizados»:
   `https://donatrack-grupo5.northcentralus.cloudapp.azure.com:8443/realms/donatrack/broker/google/endpoint`.
   `[OBSERVED]` Sin eso, el botón aparece y Google responde «Error 400: redirect_uri_mismatch». Se corrige en
   la consola de Google, sin redesplegar.
4. Si la app de Google está en modo «Prueba», sumar como usuarios de prueba los correos que van a ingresar
   (la cuenta de prueba del grupo y la del profesor, si la va a usar).
5. [Empezar de cero](#6-antes-de-grabar-y-si-algo-se-cae): Keycloak solo lee estas variables al crear su base.

`[VERIFIED]` 2026-12-14: con las variables cargadas y desde cero, el botón aparece y lleva a Google.
Falta el paso 3 para que el ingreso termine.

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
| El certificado de una autoridad pública para el nombre de Azure | `[VERIFIED]` Let's Encrypt, 2026-12-13, al primer intento |
| El sistema real detrás del proxy con dos réplicas | `[VERIFIED]` «Todas las comprobaciones pasaron», 2026-12-13 y 2026-12-14 |
| El ingreso de punta a punta | `[VERIFIED]` Keycloak responde `200` por la dirección pública y se ingresa desde un navegador de afuera con las cuentas de la demo, 2026-12-13 |
| El cargador contra un despliegue real | `[VERIFIED]` 2026-12-13 con dos réplicas; 2026-12-14 con una réplica y escalando después (con dos desde el principio falló, ver paso 4) |
| La versión de `c40e47d5b` (pulido de la tanda 2) | `[VERIFIED]` Imagen de `cliente-liviano` armada el 2026-12-14 15:11 UTC después del `git pull`; como el comedor, «Publicar una necesidad» abre `/entidad-necesidades-publicar` |
| Las fotos de recepción desde el navegador | Sin comprobar en Azure |
| El ingreso con Google | Falta la URI de redirección en Google Cloud (ver [Ingreso con Google](#ingreso-con-google)) |
| Un reinicio de la máquina con los volúmenes | Sin probar: el 2026-12-14 se empezó de cero. `[OBSERVED]` Son las rutas que usa el entorno de desarrollo |
