# Capturas para las diapositivas · las saca Nico

Desde `ENTREGA_7`, con el stack de Swarm levantado (`DONATRACK_REPLICAS=2 scripts/swarm/desplegar.sh`).
Capturas a 1280 × 720 o más, en PNG. Mandarlas a Tade con el nombre de la primera columna.

| Archivo | Diapositiva | Qué mostrar | Cómo |
|---|---|---|---|
| `service-ls.png` | Un nodo de Swarm con dos réplicas (Ber) | Todos los módulos propios en 2/2 | `docker service ls --filter name=donatrack` en la terminal |
| `alerta-reinicios.png` | Tableros y alertas (Aylén) | Un tablero de un servicio y la alerta de reinicios en Firing | Correr `scripts/swarm/caos.sh incentivos-service matar` dos veces (la alerta puede no saltar con la primera); Grafana en `http://localhost:3000`, Alerting → Alert rules |
| `traza-tempo.png` | Un pedido en cuatro tramos (Martín) | Una traza con gateway, Donaciones y el consumidor de Incentivos | Dar de alta una donación desde el cliente; Grafana → Explore → Tempo, buscar por `service.name = incentivos-service` |
| `rafaga-429.png` | El gateway responde 429 (Miri) | Respuestas 429 y el encabezado `Retry-After` | Ráfaga en paralelo desde la red del stack (abajo) |
| `encabezados-trivy.png` | Encabezados, escaneo y revisión (Anush) | Los 7 encabezados de una respuesta y el resultado de Trivy en GitHub | Primera parte con el `curl -D -` de abajo; segunda en GitHub → Security → Code scanning, filtro por la rama del último PR |
| `pantalla-graphql.png` | La lista de entidades y necesidades (Sofi) | La pantalla con datos | `http://localhost:8090/publico-entidades`, después de cargar datos de demo con el seeder (`demo/seeder`) |

## Comandos

Ráfaga que da 429 (en paralelo, para que el cupo no se recargue):

```bash
docker run --rm --network donatrack_preprod-network --entrypoint sh curlimages/curl -c \
  'seq 1 200 | xargs -P 10 -I{} curl -s -o /dev/null -w "%{http_code}\n" http://api-gateway:8086/api/donaciones/contadores | sort | uniq -c; curl -s -D - -o /dev/null http://api-gateway:8086/api/donaciones/contadores'
```

Encabezados de seguridad:

```bash
docker run --rm --network donatrack_preprod-network curlimages/curl -s -D - -o /dev/null http://api-gateway:8086/api/donaciones/contadores
```

## Lo que se vio en la máquina de Tade (03/12)

- El stack tardó unos 25 min en converger: Postgres en frío y Grafana arrancan lento. Levantarlo con tiempo.
- Con 8 CPU y 7,7 GB no se sostuvo bajo carga: no correr la ráfaga al mismo tiempo que el caos.
- n8n consumía mucha CPU; para las capturas se puede bajar a 0 (`docker service scale donatrack_n8n=0`).
- Si Grafana no llega a sana, darle más margen: `docker service update --health-start-period 900s --health-retries 60 donatrack_otel-lgtm`.
