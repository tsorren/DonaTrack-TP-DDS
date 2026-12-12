# Documentación de la API

> **Estado:** guía del 2026-12-12 sobre la rama `ENTREGA_7`. Dice dónde está cada parte de la
> documentación de la API y cómo leerla. Los contratos son los archivos enlazados, no este texto.

La API tiene tres caras: operaciones REST, una consulta GraphQL y mensajes entre servicios.

## REST

Cada servicio tiene su contrato en formato OpenAPI. Son 134 operaciones.

| Servicio | Contrato | Operaciones |
|---|---|---|
| Donaciones | [`openapi-donaciones.yaml`](../arquitectura/contratos/openapi-donaciones.yaml) | 68 |
| Logística | [`openapi-logistica.yaml`](../arquitectura/contratos/openapi-logistica.yaml) | 31 |
| Incentivos | [`openapi-incentivos.yaml`](../arquitectura/contratos/openapi-incentivos.yaml) | 19 |
| Notificaciones | [`openapi-notificaciones.yaml`](../arquitectura/contratos/openapi-notificaciones.yaml) | 16 |

Para leerlas sin abrir cuatro archivos:

- **[Catálogo de endpoints](../generated/endpoints-catalog.md):** una tabla por servicio con método,
  ruta, cuerpo y códigos de respuesta. Se genera de los contratos con
  `node scripts/generate-repo-knowledge.js`; no se edita a mano.
- **Swagger UI:** con el sistema levantado en local, cada servicio muestra su contrato en
  `/swagger-ui/index.html` (puertos 8080 a 8083). Esa página no pide token.
- **[Contratos REST](../arquitectura/contratos-rest.md):** el resumen escrito a mano, con los puertos
  y las operaciones agrupadas por tema.

El sitio no llama a los servicios directo. Pasa por el gateway, que es la única entrada y reparte por
ruta: [`api-gateway/README.md`](../../api-gateway/README.md).

## Quién puede llamar a qué

La [matriz de permisos](../arquitectura/seguridad/matriz-permisos.md) tiene una fila por operación: qué
rol hace falta y de quién tienen que ser los datos. Todo sale del token; ningún parámetro dice quién
llama.

## GraphQL

Una sola ruta, `POST /api/donaciones/graphql`, de solo lectura, con tres consultas: necesidades,
organizaciones y donaciones. Las dos primeras se pueden pedir sin token.

- [Cómo se usa](../arquitectura/contratos/donaciones-graphql.md).
- [El esquema](../arquitectura/contratos/donaciones.graphqls).
- [La consulta que hace el sitio](../arquitectura/contratos/consultas-del-cliente/entidades-y-necesidades.graphql),
  para la pantalla de organizaciones y necesidades.

## Mensajes entre servicios

Los servicios se avisan por RabbitMQ. El [catálogo de eventos](../generated/events-catalog.md) dice,
para cada mensaje, quién lo publica y quién lo escucha. La forma de los mensajes y de algunos pedidos está en 30
esquemas JSON, en [`contratos/schemas/`](../arquitectura/contratos/schemas/).

## Para probarla

- **Postman:** nueve colecciones en [`postman/`](../../postman/README.md), una por recorrido. Casi todas
  crean sus propios datos; la octava pide los cuatro servicios levantados.
- **Pruebas de contrato:** en Donaciones, Logística e Incentivos, una prueba arma respuestas del
  servicio y falla si no cumplen el contrato (`OpenApiContractDriftTest`). Otra, sobre el sistema
  levantado, valida las respuestas reales contra los contratos (`ContractIT`).

## Lo que no está al día

En el catálogo generado, la línea «Descripción» de cada servicio sale cortada: es una falla del
generador al leer textos de varias líneas. Las tablas no la tienen.
