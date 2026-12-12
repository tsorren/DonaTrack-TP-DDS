# Despliegue en Azure con Docker Swarm

> **Estado:** `[PROPOSED]` pasos preparados, sin correr en un servidor. Al final está qué se verificó
> y qué no. Los datos de pruebas anteriores salen de la guía de Swarm (`scripts/swarm/README.md`).
> Hay tres decisiones abiertas que cambian los pasos 3 y 4: están en
> [Decisiones abiertas](#decisiones-abiertas).

Para Belén y Tade, que hacen el despliegue. Decisión del grupo (2026-12-11): una máquina virtual de
Azure con el plan de estudiantes, y el sistema en Docker Swarm con dos réplicas.

## Decisiones abiertas

| Qué | Por qué importa | Estado |
|---|---|---|
| Qué termina el HTTPS delante del sistema | Sin HTTPS el ingreso no es seguro, y el navegador bloquea fotos por HTTP en un sitio HTTPS. El repositorio no trae esa pieza para Swarm. | Sin decidir |
| Las fotos de las actas de entrega | `[OBSERVED]` El sitio las pide sin sesión y el servicio de Logística exige sesión: con la seguridad encendida, que es como viene Swarm, no se ven. | Sin decidir |
| Los datos no tienen volumen | `[OBSERVED]` En Swarm, PostgreSQL, MongoDB, MinIO y RabbitMQ guardan todo dentro del contenedor. Si la máquina o uno de esos contenedores se reinicia, se pierden las cuentas y los datos. | Sin decidir |

## 1. La máquina

- **Memoria:** 16 GB. `[VERIFIED]` Los topes de memoria de `docker-stack.override.yml` suman 8,5 GB con
  una réplica y 11,7 GB con dos (cuenta del 2026-12-11).
- **Disco:** SSD. `[DOCUMENTED]` En la prueba del 2 y 3 de diciembre, con un disco lento, PostgreSQL tardó
  660 segundos en quedar sano y el despliegue completo, 956. El chequeo está en el paso 2.
- **Sistema:** Linux con Docker Engine, Git, Java 21, Maven y Node.
- **Nombre:** ponerle una etiqueta de DNS a la IP pública. `[INFERRED]` Queda como
  `<etiqueta>.<región>.cloudapp.azure.com` y no cambia aunque la máquina se reinicie.
- **Puertos de entrada:** solo los de la pieza que termine el HTTPS, y el 22 limitado a las IP del
  grupo. No abrir el 8090, el 8180 ni el 3000: Swarm los publica sin HTTPS.

## 2. Preparar la máquina

```bash
git clone <repositorio> && cd DonaTrack-TP-DDS && git switch <rama a entregar>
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

No usar el `.env` del repositorio: tiene claves de desarrollo. Crear uno aparte, que git ignora:

```bash
bash scripts/generar-env-db.sh .env.publica
```

Después, en `.env.publica`:

1. Reemplazar `KC_HOSTNAME` y `CLIENTE_LIVIANO_BASE_URL` por las direcciones públicas, con `https://`.
2. Agregar `PUBLICA_URL_MINIO` y `PUBLICA_URL_GATEWAY`, también públicas.
3. Agregar `DEMO_PASSWORD`, la clave común de las cuentas de la demo: de 10 a 128 caracteres, sin `@`.

Las cuatro direcciones tienen que estar bien **antes** del primer despliegue: Keycloak las guarda al
crear la base, y cambiarlas después obliga a borrar todo y desplegar de nuevo.

## 4. Desplegar y cargar los datos

```bash
DONATRACK_PUBLICA=true DONATRACK_REPLICAS=2 ENV_FILE=.env.publica scripts/swarm/desplegar.sh
scripts/swarm/verificar-replicas.sh --sin-desplegar
ENV_FILE=.env.publica scripts/swarm/sembrar.sh
```

- La segunda línea termina con «Todas las comprobaciones pasaron».
- La tercera carga seis meses de historia y lo de hoy. Pide la base vacía: corre una sola vez por
  despliegue.
- `[DOCUMENTED]` En la prueba de diciembre, dos réplicas no arrancaron de una vez en un disco lento. Si
  pasa, desplegar con `DONATRACK_REPLICAS=1` y subir de a un servicio:
  `docker service scale donatrack_<servicio>=2`.

## 5. Comprobar

1. Desde adentro de la red, Keycloak responde por su dirección pública. Tiene que dar `200`:

   ```bash
   docker run --rm --network donatrack_preprod-network curlimages/curl -s -o /dev/null -w '%{http_code}\n' \
     "<KC_HOSTNAME>/realms/donatrack/.well-known/openid-configuration"
   ```

   Si no da `200`, el sitio no va a dejar ingresar: el sitio habla con Keycloak por esa dirección.
2. Desde un navegador de afuera: abrir el sitio, ingresar con una cuenta de la demo y ver una foto de
   una donación.
3. Correr los [casos de prueba](04-casos-de-prueba.md), empezando por CP-01, CP-03 y CP-04.

## 6. Antes de grabar, y si algo se cae

- **Otro camión en la calle**, sin borrar nada (hasta dos veces):
  `ENV_FILE=.env.publica scripts/swarm/sembrar.sh vivo`
- **Si se perdieron los datos** (reinicio de la máquina o de la base):

  ```bash
  docker stack rm donatrack
  # esperar a que `docker service ls` quede vacío
  DONATRACK_PUBLICA=true DONATRACK_REPLICAS=2 ENV_FILE=.env.publica scripts/swarm/desplegar.sh
  ENV_FILE=.env.publica scripts/swarm/sembrar.sh
  ```

  Las cuentas creadas a mano y lo hecho en los ensayos no vuelven.
- **Plan B para la grabación:** el entorno local con Docker Compose y el mismo cargador de datos, que
  es el camino ya probado. Está en [04-casos-de-prueba.md](04-casos-de-prueba.md#datos-de-demo).

## Qué está verificado y qué no

| Qué | Cómo |
|---|---|
| Los tres archivos del despliegue se combinan y cada servicio recibe su dirección pública | `[VERIFIED]` `docker stack config`, 2026-12-11 |
| El cargador entra a la red del despliegue, recibe las claves por variable y corta si falta la dirección de las fotos | `[VERIFIED]` 9 pruebas con un Docker simulado (`scripts/tests/test_swarm_publica.py`) |
| El cargador contra un despliegue real en Swarm | Sin probar |
| El ingreso por una dirección pública con HTTPS en Swarm | Sin probar. `[DOCUMENTED]` Con Docker Compose y túneles hay una receta, usada en la demo del 2026-11-12 |
| Que la máquina llegue a su propia dirección pública desde adentro | Sin probar: es el paso 5.1 |
