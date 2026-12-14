# DonaTrack: carpeta de documentación

> UTN-FRBA, Diseño de Sistemas 2026, grupo 5. Entrega final.
> El código y las fuentes de todo lo que hay acá están en
> [github.com/tsorren/DonaTrack-TP-DDS](https://github.com/tsorren/DonaTrack-TP-DDS).

## Qué hay en cada carpeta

| La consigna pide | Carpeta | Qué hay adentro |
|---|---|---|
| Modelo de casos de uso | `1-casos-de-uso` | El documento con los actores y la tabla de casos, y los dos diagramas |
| Modelo de objetos | `2-modelo-de-objetos` | Un diagrama de clases por módulo: los cuatro servicios, el gateway, el sitio, la configuración de Keycloak y la biblioteca común |
| Modelo de datos | `3-modelo-de-datos` | Un diagrama por base: Donaciones, Incentivos, Notificaciones y el sitio, en PostgreSQL; Logística, en MongoDB |
| Componentes y despliegue | `4-componentes-y-despliegue` | El diagrama de componentes y el de despliegue |
| Documentación de la API | `5-api` | La guía, el catálogo de las 134 operaciones, el catálogo de mensajes, los cuatro contratos OpenAPI y el esquema GraphQL |
| Justificaciones de diseño | `6-decisiones-de-diseno` | El resumen de las doce decisiones principales y las justificaciones de la entrega 1 |
| Bocetos de interfaz | `7-bocetos` | El índice con doce capturas del sitio, los bocetos de la entrega 1, la guía de estilo y el documento de tono |
| Casos de prueba | `8-casos-de-prueba` | Los casos que se muestran en el video, con sus pasos, y la planilla de ejecución |

## De dónde sale cada cosa

| Carpeta | Fuente en el repositorio |
|---|---|
| `1-casos-de-uso` | [`07-casos-de-uso.md`](07-casos-de-uso.md) |
| `2-modelo-de-objetos`, `3-modelo-de-datos`, `4-componentes-y-despliegue` | [`docs/arquitectura/diagramas/`](../arquitectura/diagramas/README.md), con la fuente PlantUML y la versión SVG de cada uno |
| `5-api` | [`09-documentacion-de-la-api.md`](09-documentacion-de-la-api.md), [`docs/generated/`](../generated/README.md) y [`docs/arquitectura/contratos/`](../arquitectura/contratos/) |
| `6-decisiones-de-diseno` | [`08-decisiones-de-diseno.md`](08-decisiones-de-diseno.md); los 180 registros completos están en [`docs/adr/`](../adr/README.md) |
| `7-bocetos` | [`10-bocetos-de-interfaz.md`](10-bocetos-de-interfaz.md) y [`docs/interfaz/`](../interfaz/README.md) |
| `8-casos-de-prueba` | [`04-casos-de-prueba.md`](04-casos-de-prueba.md) |

## Para tener en cuenta al leer

- **Los diagramas de clases y de datos son grandes.** Hay uno completo por módulo. Conviene abrir el PNG
  y ampliar; en el repositorio está la versión SVG, que no pierde nitidez.
- **El diagrama de despliegue no muestra el proxy.** El 11 de diciembre se sumó un proxy que pone el
  HTTPS delante del sitio en el despliegue público. Está descrito en su
  [registro de decisión](../adr/20261211-proxy-https-y-volumenes-en-el-despliegue-publico-de-swarm.md).
- **No hay diagramas de secuencia en la carpeta.** El repositorio tiene cuatro, en
  [`diagramas/secuencias/`](../arquitectura/diagramas/secuencias/).
- **La guía de estilo es una página web.** Se baja y se abre en el navegador.
- **Los enlaces de los PDF llevan al repositorio,** a la rama `ENTREGA_7`.

## Cómo se arma

`node scripts/armar-carpeta-entrega.mjs <carpeta de salida>` convierte los documentos a PDF y copia los
diagramas. Necesita Chrome y la herramienta `gh` de GitHub.
