# Video de respaldo de la demo

Se usa si la demo en vivo falla: se pasa el video y el dueño de cada parte la narra en vivo.

## Qué tiene que tener

- **Duración:** 2 a 4 minutos.
- **Sin audio.** Cada escena lleva un título breve y descriptivo arriba, en la marca del cliente liviano (fondo `#2a7035`, texto `#fffaea`).
- **Stack con dos réplicas** si la máquina lo sostiene; si no, una réplica por servicio y el gateway con dos (decirlo en el título de la escena 1).
- **Orden de las escenas:** el mismo que el de la exposición, para que cada dueño narre la suya.

| # | Título en pantalla | Qué se ve | Duración | Narra | Cómo se graba |
|---|---|---|---|---|---|
| 1 | Stack en Docker Swarm | `docker service ls` con las réplicas | 15 s | Ber | Terminal (grabación de pantalla) |
| 2 | Swarm reemplaza una réplica muerta | `caos.sh incentivos-service matar` hasta que vuelve | 30 s (acelerado) | Belén | Terminal |
| 3 | Tablero y alerta de reinicios | Grafana: tablero de Incentivos y la alerta en Firing | 25 s | Aylén | Navegador (Playwright) |
| 4 | Un pedido en cuatro tramos | Tempo: traza gateway → Donaciones → RabbitMQ → Incentivos, y sus logs en Loki | 30 s | Martín | Navegador |
| 5 | El gateway responde 429 | Ráfaga en paralelo y la respuesta con `Retry-After` | 20 s | Miri | Terminal |
| 6 | Encabezados de seguridad | `curl -D -` con los 7 encabezados | 15 s | Anush | Terminal |
| 7 | Consulta GraphQL con filtros | Consulta con filtros y campos elegidos, y su respuesta | 20 s | Nico | Navegador o terminal |
| 8 | Pantalla que lee por GraphQL | `/publico-entidades` con datos | 15 s | Sofi | Navegador |

Los comandos de las escenas 1, 2, 5 y 6 están en [`08-capturas-para-nico.md`](08-capturas-para-nico.md).

## Cómo grabarlo

### Preparar el stack (antes de grabar)

1. Desde `ENTREGA_7`: `DONATRACK_REPLICAS=2 scripts/swarm/desplegar.sh` (detalle en [`scripts/swarm/README.md`](../../../scripts/swarm/README.md)). Contar 25 min: Postgres en frío y Grafana arrancan lento.
2. Cargar datos de demo con el seeder (`demo/seeder`, guía en [`docs/testing/demo-seeder.md`](../../testing/demo-seeder.md)). En Swarm se corre contra la red del stack:
   `docker build -t donatrack/demo-seeder:local demo/seeder && docker run --rm --network donatrack_preprod-network --env-file .env donatrack/demo-seeder:local`.
   El 03/12 se detuvo en Notificaciones ("1 de 74 personas") en una máquina chica; si pasa, alcanza con las entidades y necesidades para la escena 8.
3. Bajar n8n si la CPU no alcanza: `docker service scale donatrack_n8n=0`.
4. No correr la ráfaga al mismo tiempo que el caos.

### Navegador (escenas 3, 4, 7 y 8)

Playwright con `recordVideo`, instalado **en una carpeta de trabajo fuera del repo**, nunca en un `package.json` del repo. Instalarlo pide OK de quien maneja la sesión.

```bash
mkdir -p ~/video-e7 && cd ~/video-e7 && npm init -y && npm i -D playwright && npx playwright install chromium
```

Un script por escena con `browser.newContext({ viewport: { width: 1280, height: 720 }, recordVideo: { dir: 'videos/', size: { width: 1280, height: 720 } } })`. Grafana pide usuario y clave (`GRAFANA_ADMIN_USER` y `GRAFANA_ADMIN_PASSWORD` del `.env`, valores de prueba). Cerrar el contexto al final para que el video se guarde.

### Terminal (escenas 1, 2, 5 y 6)

Grabación de pantalla de la terminal a 1280 × 720 (por ejemplo, la barra de juegos de Windows con `Win + Alt + R`, u OBS). Letra grande, fondo oscuro.

### Armado con ffmpeg

1. Recortar cada escena: `ffmpeg -i entrada.webm -ss 00:00:02 -to 00:00:20 -c:v libx264 -an e3.mp4`.
2. Acelerar el caos: `ffmpeg -i e2.mp4 -filter:v "setpts=0.25*PTS" -an e2-rapido.mp4`.
3. Titular cada escena (franja verde arriba):
   `ffmpeg -i e3.mp4 -vf "drawbox=x=0:y=0:w=iw:h=64:color=0x2a7035:t=fill,drawtext=text='Tablero y alerta de reinicios':fontcolor=0xfffaea:fontsize=34:x=32:y=14" -an e3-t.mp4`
   (en Windows, sumar `fontfile=C\\:/Windows/Fonts/arial.ttf` dentro de `drawtext`).
4. Unir: listar los archivos en `lista.txt` (`file 'e1-t.mp4'` por línea) y `ffmpeg -f concat -safe 0 -i lista.txt -c:v libx264 -an demo-respaldo-e7.mp4`.
5. Verificar duración (2 a 4 min) con `ffprobe` y mirarlo entero una vez.

El video final no se versiona (pesa): se comparte por el canal del grupo y Nico lo tiene en su máquina para la defensa.
