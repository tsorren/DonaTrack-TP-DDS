# Contratos REST Consolidados — DonaTrack

> **Catálogo Canónico de Endpoints, Operaciones HTTP y Especificaciones OpenAPI**  
> **Ámbito:** Microservicios `donaciones-service`, `logistica-service`, `incentivos-service`, `notificaciones-service` y Shared Kernel `common-lib`.

---

## 1. Matriz de Puertos y Documentación Interactiva

Todos los microservicios exponen su documentación interactiva Swagger UI y su definición OpenAPI 3.0 mediante la autoconfiguración de `common-lib` (`DonaTrackOpenApiAutoConfiguration`) y la topología de puertos definida en `docker-compose.yml` y `application.properties`:

| Microservicio | Puerto Local | Context Path | Swagger UI | OpenAPI 3.0 YAML |
|---|:---:|---|---|---|
| **`donaciones-service`** | `8080` | `/` | [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) | [`contratos/openapi-donaciones.yaml`](./contratos/openapi-donaciones.yaml) |
| **`notificaciones-service`** | `8081` | `/` | [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html) | [`contratos/openapi-notificaciones.yaml`](./contratos/openapi-notificaciones.yaml) |
| **`incentivos-service`** | `8082` | `/` | [http://localhost:8082/swagger-ui.html](http://localhost:8082/swagger-ui.html) | [`contratos/openapi-incentivos.yaml`](./contratos/openapi-incentivos.yaml) |
| **`logistica-service`** | `8083` | `/` | [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html) | [`contratos/openapi-logistica.yaml`](./contratos/openapi-logistica.yaml) |

---

## 2. Catálogo de Endpoints por Microservicio

### 2.1 `donaciones-service` (Puerto 8080)

*Documento de Dominio:* [`aggregates-donaciones.md`](./aggregates-donaciones.md)

| Método | Endpoint | Descripción | Request DTO / Schema | Códigos HTTP |
|---|---|---|---|:---:|
| `POST` | `/api/donaciones` | Alta de donación general y desglose en ítems (`409` si el donante está dado de baja) | `DonacionInputDTO` | `201`, `400`, `409` |
| `GET` | `/api/donaciones` | Listado de donaciones registradas | — | `200` |
| `GET` | `/api/donaciones/contadores` | **Ruta pública** (RF-01, HB-02): `ContadoresPublicosDTO` con `donantesActivos` (activos con al menos una donación), `donacionesRealizadas` (donaciones independientes en `ENTREGADA`), `beneficiariosActivos` (las entidades de `/api/entidades/publicas`) y `calculadoEn`. Totales desde el inicio, sin datos personales | — | `200` |
| `GET` | `/api/donaciones/destacadas` | **Ruta pública** (RF-01, HB-01, D28): `DonacionDestacadaDTO` de las entregadas con fotos de recepción replicadas de `entrega.exitosa`, de la más nueva a la más vieja. `periodo` = `SEMANA`, `MES` (por defecto) o `ANIO`; `limite` de 1 a 50 (10 por defecto); header `X-Total-Count`. Sin el donante; una entrega con reporte no sale | — | `200`, `400` |
| `POST` | `/api/donaciones/graphql` | **Ruta abierta, no es REST** (E7, SPEC-11): GraphQL de solo lectura con tres raíces paginadas (tope 50): `necesidades` y `entidades` sin token, `donaciones` con la misma regla que `GET /donaciones-independientes`. Sin mutaciones. Contrato en [`donaciones-graphql.md`](./contratos/donaciones-graphql.md) y esquema en [`donaciones.graphqls`](./contratos/donaciones.graphqls); ver la nota **D8** | `{"query", "variables"}` | `200` (los errores van en `errors`) |
| `GET` | `/api/donaciones/{id}` | Consulta de donación por ID | — | `200`, `404` |
| `POST` | `/api/donaciones/fotos` | URL prefirmada (PUT, 15 min) para subir la foto de un bien a MinIO y referencia para `fotoUrl` | `SolicitudSubidaFotoInputDTO` | `200`, `400` |
| `GET` | `/donaciones-independientes` | Sin `/api`: el gateway la enruta tal cual ([ADR del 2026-11-26](../adr/20261126-api-gateway-enruta-donaciones-independientes-sin-prefijo-api.md), `accepted`). Listado con filtros opcionales y combinables: `estado`, `subcategoriaId`, `categoriaId`, `donanteId`, `entidadId` (entidad asignada), `desde`/`hasta` (fecha de registro ISO, inclusivas) y `necesidadId` (las que cubren esa necesidad, HB-18). El donante y la entidad llegan por parámetro (HB-03, HB-04); con token, el servicio exige que sean los de quien pide ([matriz de permisos](./seguridad/matriz-permisos.md)) | — | `200`, `400` |
| `GET` | `/donaciones-independientes/{id}` | Consulta de donación independiente por UUID; devuelve `necesidadId` (opcional, HB-17) para que el cliente pida la necesidad | — | `200`, `404` |
| `PATCH` | `/donaciones-independientes/{id}/estado` | Transición en máquina de estados (header `X-Actor` obligatorio). Desde HB-22 (OpenAPI de Donaciones 1.8.0) la donación en traslado puede pasar a `EN_PUERTA`: el camión llegó y la entidad todavía no confirmó. Asignar a una necesidad que no admite asignaciones responde `409` `NECESIDAD_INACTIVA` (HB-19). La salida suma `cancelacionPedida` | [`cambio-estado-donacion-request.schema.json`](./contratos/schemas/cambio-estado-donacion-request.schema.json) | `200`, `400`, `404`, `409` |
| `POST` | `/api/necesidades` | Registro de necesidades de entidades beneficiarias (`409` si la entidad está dada de baja). **HB-18, incompatible:** una `EXTRAORDINARIA` exige `fechaLimite` futura y una `RECURRENTE` exige `periodicidad` (`SEMANAL`, `QUINCENAL`, `MENSUAL`); `fechaFin` deprecado como entrada | `NecesidadDTO` | `201`, `400`, `409` |
| `GET` | `/api/necesidades` | Listado de necesidades (filtros `entidadId`, `tipo` y `estado`, uno o varios separados por coma). Sin `estado` devuelve todas, también las dadas de baja. La salida suma `estado`, `version`, `fechaLimite`, `periodicidad`, `unidad` y `ultimoCambio` (HB-18), y desde 1.14.0 `avance` en unidades, del período en curso o del total (HG-04), solo de salida: si llega en el `POST` o el `PUT`, se ignora; también en `GET` y `PUT` de `/api/necesidades/{id}` | — | `200`, `400` |
| `GET` | `/api/necesidades/publicas` | **Ruta pública** (D26, HB-08): necesidades activas, sin vencer (HB-18) y no satisfechas con `NecesidadPublicaDTO` (sin datos internos); filtro opcional `entidadId`. Desde 1.14.0 cada una trae `avance` (HG-04): llegaron, asignadas sin llegar y sin asignar, en unidades | — | `200` |
| `GET` | `/api/necesidades/{id}` | Consulta de necesidad por ID | — | `200`, `404` |
| `PUT` | `/api/necesidades/{id}` | Actualización de necesidad existente. Con `version` distinta de la guardada responde `409`; en una recurrente la cantidad nueva vale para el período en curso (HB-18) | `NecesidadDTO` | `200`, `400`, `404`, `409` |
| `GET` | `/api/necesidades/{id}/periodos` | Historia de períodos de una recurrente: inicio, fin, objetivo, asignado, recibido y resultado (`EN_CURSO`, `CUMPLIDO`, `INCOMPLETO`), en las unidades de la necesidad; vacía en una extraordinaria (HB-18). Desde 1.14.0, el `avance` de cada período (HG-04, [SPEC-HG04](../specs/active/SPEC-HG04-avance-en-unidades.md)) | — | `200`, `404` |
| `DELETE` | `/api/necesidades/{id}` | Baja de necesidad registrada. Las donaciones asignadas que todavía no salieron se cancelan: quedan con `cancelacionPedida` hasta que Logística confirma y vuelven a `EN_DEPOSITO` sin destino; las que salieron llegan (HB-19) | — | `204`, `404` |
| `POST` | `/api/asignaciones/ejecuciones` | Ejecución del algoritmo de asignación | — | `201`, `400` |
| `GET` | `/api/asignaciones/ejecuciones` | Historial de ejecuciones de asignación | — | `200` |
| `GET` | `/api/asignaciones/propuestas` | Listado de propuestas de asignación generadas | — | `200` |
| `PUT` | `/api/asignaciones/propuestas/{id}/estado` | Actualización de estado de propuesta (al aprobar: `409` si la necesidad ya no está activa o si una donación es de la propia entidad) | `ActualizarEstadoRequestDTO` | `200`, `400`, `404`, `409` |
| `POST` | `/api/entidades` | Alta idempotente de entidad beneficiaria (id = `juridicaId`; `200` si ya existía o se reactivó; `409` si la jurídica fue anonimizada) | `EntidadBeneficiariaInputDTO` | `201`, `200`, `400`, `404`, `409` |
| `GET` | `/api/entidades` | Listado de entidades beneficiarias. Opcionales: `nombre` (contiene, sin distinguir mayúsculas), `page` (desde 0) y `size` (1..100, por defecto 20). Sin `page` ni `size` devuelve todas en el orden de siempre; paginando, ordena por razón social. El total va en el header `X-Total-Count` (HB-15) | — | `200`, `400` |
| `GET` | `/api/entidades/publicas` | **Ruta pública** (D26, HB-08): entidades activas con `EntidadPublicaDTO` (`id`, `razonSocial`, `rubro`; sin documento, dirección, contacto ni representantes). Mismos `nombre`/`page`/`size` y header `X-Total-Count` que el listado. Desde R11-12 (OpenAPI de Donaciones 1.10.0), `categoriaId` opcional: solo las que tienen una necesidad activa y no vencida de esa categoría; una categoría que no existe no da error, no coincide ninguna | — | `200`, `400` |
| `GET` | `/api/entidades/{id}` | Consulta de entidad beneficiaria por ID | — | `200`, `404` |
| `PUT` | `/api/entidades/{id}` | Revalidación de entidad beneficiaria (no cambia estado; `409` si está de baja) | `EntidadBeneficiariaInputDTO` | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/entidades/{id}` | Baja lógica e idempotente de entidad beneficiaria (desactiva sus necesidades) | — | `204`, `404` |
| `POST` | `/api/donantes` | Registro idempotente de donante (id = `personaId`; `200` si ya existía o se reactivó; `409` si la persona fue anonimizada) | `DonanteInputDTO` | `201`, `200`, `400`, `404`, `409` |
| `GET` | `/api/donantes` | Listado de donantes (filtro opcional `canal`: con él, solo activos y no anonimizados) | — | `200` |
| `GET` | `/api/donantes/{id}` | Consulta de donante por ID | — | `200`, `404` |
| `DELETE` | `/api/donantes/{id}` | Baja lógica e idempotente de donante | — | `204`, `404` |
| `GET` | `/api/donantes/{id}/entidades` | Entidades activas vistas por un donante (R11-12, OpenAPI de Donaciones 1.10.0): misma búsqueda (`nombre`, sin tildes) y orden que `/api/entidades/publicas`, más `categoriaId` y `soloDonadas` (solo las que recibieron alguna donación de ese donante, en cualquier estado), combinados con Y; `page`/`size` y el total en `X-Total-Count`. `EntidadParaDonanteDTO` suma `yaLeDono`. Solo el propio donante o el administrador | — | `200`, `400`, `401`, `403`, `404` |
| `PATCH` | `/api/donantes/{id}/preferencias` | Si la entidad ve el nombre del donante (HB-20); vale también para sus donaciones pasadas | `PreferenciasDonanteDTO` | `200`, `400`, `403`, `404` |
| `POST` | `/api/donantes/archivos` | Carga asíncrona del padrón CSV de donantes: `multipart/form-data` con la parte `archivo`, guardado en MinIO | `multipart: archivo` | `202`, `400`, `413`, `415` |
| `GET` | `/api/donantes/archivos/{id}` | Consulta de estado y progreso del procesamiento: `totalFilas`, `procesadas`, `creadas`, `actualizadas` y `conError` (HB-14, aditivo) | — | `200`, `404` |
| `GET` | `/api/donantes/archivos/{id}/filas-con-error` | Filas del padrón que no se importaron (línea, motivo y código, sin datos de la persona), ordenadas por línea; paginado con `page` y `size` y el total en `X-Total-Count` (HB-14) | — | `200`, `400`, `404` |
| `POST` | `/api/categorias` | Alta de categoría de donación | `CategoriaInputDTO` | `201`, `400` |
| `GET` | `/api/categorias` | Listado de categorías de donación | — | `200` |
| `GET` | `/api/categorias/{id}` | Consulta de categoría por ID | — | `200`, `404` |
| `PUT` | `/api/categorias/{id}` | Actualización de categoría existente | `CategoriaInputDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/categorias/{id}` | Baja de categoría (retorna entidad eliminada en el cuerpo) | — | `200`, `404` |
| `POST` | `/api/subcategorias` | Alta de subcategoría (`unidad` opcional: sin ella hereda la de su categoría, HB-18) | `SubcategoriaInputDTO` | `201`, `400` |
| `GET` | `/api/subcategorias` | Listado de subcategorías | — | `200` |
| `GET` | `/api/subcategorias/{id}` | Consulta de subcategoría por ID | — | `200`, `404` |
| `PUT` | `/api/subcategorias/{id}` | Actualización de subcategoría existente (sin `unidad`, vuelve a heredar la de su categoría, HB-18) | `SubcategoriaInputDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/subcategorias/{id}` | Baja de subcategoría (retorna entidad eliminada en el cuerpo) | — | `200`, `404` |
| `POST` | `/api/subcategorias/{id}/aliases` | Agregar alias semántico a una subcategoría | `AliasSubcategoriaInputDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/subcategorias/{id}/aliases/{alias}` | Quitar alias semántico de una subcategoría | — | `200`, `404` |
| `GET` | `/api/items-normalizados/pendientes` | Listado de ítems normalizados pendientes de revisión | — | `200` |
| `GET` | `/api/items-normalizados/{id}` | Consulta de ítem normalizado por ID | — | `200`, `404` |
| `PATCH` | `/api/items-normalizados/{id}` | Revisión y reclasificación manual de normalización | `ItemDonacionNormalizadoPatchDTO` | `200`, `400`, `404` |
| `POST` | `/api/personas` | Alta de persona y contactos en donaciones | `PersonaInputDTO` | `201`, `400` |
| `GET` | `/api/personas` | Listado de personas (filtro opcional por `?tipo=HUMANA|JURIDICA`) | — | `200` |
| `PUT` | `/api/personas/{id}` | Actualización de datos de persona (`400` si una jurídica con entidad activa pasaría a EMPRESA o sin dirección; `409` si la persona fue anonimizada) | `PersonaInputDTO` | `200`, `400`, `404`, `409` |
| `DELETE` | `/api/personas/{id}` | Baja y supresión de persona (da de baja sus roles de donante y entidad) | — | `204`, `404` |
| `GET` | `/api/personas/{id}/legales` | Constancia de los legales: versión aceptada, fecha y si aceptó la vigente (HB-20) | — | `200`, `403`, `404` |
| `PUT` | `/api/personas/{id}/legales` | Aceptar la versión vigente de los legales; idempotente (HB-20). El alta de persona no la exige | `AceptarLegalesDTO` | `200`, `400`, `403`, `404` |
| `GET` | `/api/logistica/proveedores` | Broker de logística: proveedores configurados, transporte, disponibilidad y preferido (header `X-API-Key` de administración) | — | `200`, `401` |
| `PUT` | `/api/logistica/proveedor-preferido` | Broker de logística: cambia en caliente el proveedor preferido (header `X-API-Key` de administración) | `PreferenciaProveedorRequestDTO` | `200`, `400`, `401` |

> **Notas de reconciliación con el código fuente Java (`donaciones-service`):**
> - **D1:** `/api/items-normalizados` no implementa un CRUD estándar; expone `GET /pendientes`, `GET /{id}` y `PATCH /{id}` conforme a `ItemDonacionNormalizadoController.java`.
> - **D2:** Se incorporan los endpoints de gestión de alias semánticos de subcategorías: `POST /api/subcategorias/{id}/aliases` y `DELETE /api/subcategorias/{id}/aliases/{alias}` (`SubcategoriasController.java`).
> - **D3:** `GET /api/personas/{id}` no existe en `donaciones-service` (la consulta por ID reside en `notificaciones-service` vía `GET /api/notificaciones/personas/{id}`). En `donaciones-service`, el listado general con filtro `?tipo=` cubre la consulta.
> - **D4:** `DELETE /api/categorias/{id}` y `DELETE /api/subcategorias/{id}` devuelven código `200 OK` retornando el DTO del recurso eliminado (`CategoriaOutputDTO` y `SubcategoriaOutputDTO`), en lugar de `204 No Content`.
> - **D7:** Los dos endpoints `/api/logistica/...` de administración pertenecen al broker de integración con logística ([ADR 20261007](../adr/20261007-broker-de-integracion-con-logistica.md)); el callback de proveedores se quitó ([ADR 20261008](../adr/20261008-vuelta-de-proveedores-de-logistica-por-mensajeria-con-identidad.md)). Los protege `ApiKeyFilter` con la clave de administración; sin clave configurada rechazan todo (`401`). El `401` usa el código provisional `ERR-AUT-401`, que no está en `ErrorCatalog`.
> - **D8 (GraphQL, 2026-11-20, rama `E7_graphql`):** `[OBSERVED]` `POST /api/donaciones/graphql` (`spring.graphql.http.path`) es un adaptador de lectura sobre los servicios de aplicación: los endpoints REST de esta tabla no cambian. El esquema tiene dos copias, la del contrato y la de `donaciones-service/src/main/resources/graphql/`, y `GraphqlEsquemaContractTest` exige que sean iguales (D14). Un error deja la raíz en `null` y suma una entrada en `errors` con `extensions.codigo` y `extensions.traceId`. Los límites son propiedades fijas de `application.properties`: profundidad 6, complejidad 100 (un punto por campo), 5 campos raíz por consulta (alias incluidos) y 5000 ms de tiempo; los rechazos por profundidad, complejidad o raíces usan `ERR-CSR-003` (las raíces, con el motivo `complejidad`) y el tiempo agotado `ERR-CSR-500`, con `extensions.motivo` = `profundidad`, `complejidad` o `tiempo` (`MotivoDeRechazo`). La introspección y GraphiQL (`/graphiql`) vienen apagadas y se encienden solo en `docker-compose.preprod.yml` con `DONACIONES_GRAPHQL_EXPLORAR=true`. Lo que queda abierto, en [DTI-46](../adr/DEUDA_TECNICA.md#dti-46).

---

### 2.2 `logistica-service` (Puerto 8083)

*Documento de Dominio:* [`aggregates-logistica.md`](./aggregates-logistica.md)

| Método | Endpoint | Descripción | Request DTO / Schema | Códigos HTTP |
|---|---|---|---|:---:|
| `POST` | `/api/entregas` | Registrar entrega de donación para planificar. `donanteId` opcional desde el 2026-11-08 (HB-16) | [`crear-entrega-request.schema.json`](./contratos/schemas/crear-entrega-request.schema.json) | `201`, `400`, `409` |
| `GET` | `/api/entregas` | Listar entregas registradas | — | `200` |
| `GET` | `/api/entregas/{id}` | Consulta de entrega por ID | — | `200`, `404` |
| `GET` | `/api/entregas/mapa` | Mapa público de entregas completadas (RF-02): solo `ENTREGADA` con coordenadas válidas, en `EntregaMapaPublicoResponseDTO` (coordenadas exactas, sin el texto de la dirección ni fotos) | — | `200` |
| `GET` | `/api/entregas/seguimiento/donaciones/{idDonacion}` | Seguimiento de la entrega de una donación para el donante (RF-09): estado, ruta, camión, avance por paradas sin direcciones de otras entregas y, desde 1.3.0, `posicionCamion` (`latitud`, `longitud`, `registradaEn`, exacta; `null` si la ruta no está `EN_TRASLADO`, ADR-E6-07) y, desde 1.12.0 (HG-02, [spec](../specs/active/HG-02-hora-estimada-de-llegada-spec.md)), `horaEstimadaLlegada`: opcional, solo con la entrega `EN_TRASLADO`, posición de esta ruta y destino con coordenadas; los dos listados de seguimiento la traen igual | — | `200`, `404` |
| `GET` | `/api/entregas/seguimiento/beneficiarios/{idBeneficiaria}` | Seguimiento de las entregas de una entidad beneficiaria (RF-14): lista de `SeguimientoEntregaResponseDTO`, el mismo DTO que el anterior | — | `200` |
| `GET` | `/api/entregas/seguimiento/donantes/{donanteId}` | Seguimiento de las entregas activas (`PENDIENTE`, `EN_TRASLADO` o `EN_PUERTA`) de un donante, en una llamada (RF-09, HB-16): lista de `SeguimientoEntregaResponseDTO`. Las entregas creadas sin `donanteId` no aparecen. Sin auth, el donante llega por parámetro | — | `200` |
| `PATCH` | `/api/entregas/{id}/estado` | Transición de estado de entrega (`PENDIENTE`, `EN_TRASLADO`, `EN_PUERTA`, etc.). `EN_PUERTA` (HB-22) la informa quien mueve el camión (con su `actor`), solo desde `EN_TRASLADO`, y es idempotente; `ENTREGADA` y `NO_RECIBIDA` se aceptan desde `EN_TRASLADO` o `EN_PUERTA`. Con `ENTREGADA` acepta además `numeroRemito` (1 a 40 caracteres) y `reporte` (`motivo`, `detalle`, `cantidadRecibida`), los dos opcionales; `EntregaResponseDTO` los devuelve (HB-17, DTI-29). Desde 1.13.0 acepta también `recibidoPor` (nombre de quien recibió, hasta 80 caracteres contados sin los espacios de los bordes, opcional; en blanco queda sin nombre): un dato personal que devuelven `EntregaResponseDTO` y `SeguimientoEntregaResponseDTO`, nunca el mapa público ni los eventos (HG-03, DA-10, [ADR](../adr/logistica-service/20261125-nombre-de-quien-recibio-la-entrega.md)) `CANCELADA` no entra por acá (`400`): llega solo por el comando del broker. Las respuestas de entregas pueden traer `CANCELADA`, estado final (HB-19) | [`cambio-estado-entrega-request.schema.json`](./contratos/schemas/cambio-estado-entrega-request.schema.json) | `200`, `400`, `404` |
| `PATCH` | `/api/entregas/{id}/fotos` | Adjuntar URL de foto de recepción | `AdjuntarFotoRecepcionRequestDTO` | `200`, `400`, `404` |
| `POST` | `/api/entregas/{id}/fotos` | Subir fotos de recepción (HB-10, ADR-E6-08): `multipart/form-data` con una o más partes `foto`, JPEG o PNG por magic bytes, hasta 5 MB y 24 MP cada una; se guardan re-codificadas, sin EXIF, en el bucket privado `logistica-fotos-recepcion`. No toca la entrega: devuelve `FotoRecepcionSubidaDTO` (`fotoId`, `url` estable) por foto, para mandar después en `fotosRecepcion` al confirmar | `multipart/form-data` | `201`, `400`, `404`, `409` (ya `ENTREGADA`), `413`, `415` |
| `GET` | `/api/entregas/{id}/fotos/{fotoId}` | URL estable de una foto de recepción: `302` hacia una URL firmada de MinIO de 5 minutos (RNF-PRIV-03) | — | `302`, `404` |
| `GET` | `/api/entregas/{id}/fotos/{fotoId}/publica` | La misma foto sin token, solo de una foto del acta de una entrega `ENTREGADA` sin reporte de recepción ([ADR](../adr/20261211-lectura-publica-de-fotos-de-entregas-confirmadas.md)): `302` hacia la URL firmada; en cualquier otro caso `404` | — | `302`, `404` |
| `GET` | `/api/entregas/{id}/historial` | Historial de transiciones de una entrega | — | `200`, `404` |
| `GET` | `/api/rutas` | Listar rutas planificadas (filtro opcional `camionId`) | — | `200` |
| `GET` | `/api/rutas/{id}` | Consulta de ruta con paradas y URL de seguimiento | — | `200`, `404` |
| `GET` | `/api/rutas/{id}/entregas` | Consulta de ruta detallando entregas asignadas | — | `200`, `404` |
| `POST` | `/api/rutas/{id}/entregas` | Agregar entrega a una ruta planificada | `AgregarEntregaRutaRequestDTO` | `201`, `400`, `404` |
| `PATCH` | `/api/rutas/{id}/estado` | Cambio de estado de ruta | `CambioEstadoRutaRequestDTO` | `200`, `400`, `404` |
| `POST` | `/api/camiones` | Alta de camión en la flota (patente, capacidad, peso) | `CamionRequestDTO` | `201`, `400` |
| `GET` | `/api/camiones` | Listado de camiones, sin los `DESHABILITADO`. Con `incluirDeshabilitados=true`, todos (HB-23; OpenAPI de Logística 1.8.0) | — | `200` |
| `GET` | `/api/camiones/{id}` | Consulta de camión por ID | — | `200`, `404` |
| `PATCH` | `/api/camiones/{id}/estado` | Cambio de estado operativo de camión | `CambioEstadoCamionRequestDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/camiones/{id}` | Baja de camión de la flota | — | `204`, `404` |
| `POST` | `/api/choferes` | Alta de chofer | `ChoferRequestDTO` | `201`, `400` |
| `GET` | `/api/choferes` | Listado de choferes | — | `200` |
| `GET` | `/api/choferes/{id}` | Consulta de chofer por ID | — | `200`, `404` |
| `PATCH` | `/api/choferes/{id}/estado` | Cambio de estado de chofer | `CambioEstadoChoferRequestDTO` | `200`, `400`, `404` |
| `DELETE` | `/api/choferes/{id}` | Baja de chofer | — | `204`, `404` |
| `POST` | `/api/logistica/planificaciones/ejecuciones` | Disparador manual de planificación (habilitado si `manual-enabled=true`) | — | `202` |
| `GET` | `/api/logistica/planificaciones/{id}` | Consulta de estado de solicitud de planificación | — | `200`, `404` |
| `POST` | `/api/logistica/resultados` | Callback webhook para recepción de resultados del optimizador | `CallbackPlanificacionRequestDTO` | `200`, `400` |
| `POST` | `/api/logistica/callback/rutas` | Callback webhook alternativo para recepción de resultados | `CallbackPlanificacionRequestDTO` | `200`, `400` |

---

### 2.3 `incentivos-service` (Puerto 8082)

*Documento de Dominio:* [`aggregates-incentivos.md`](./aggregates-incentivos.md)

| Método | Endpoint | Descripción | Request DTO / Schema | Códigos HTTP |
|---|---|---|---|:---:|
| `GET` | `/api/incentivos/ranking/ultimo` | Último ranking mensual calculado | — | `200`, `204` |
| `GET` | `/api/incentivos/ranking/historial` | Historial de rankings mensuales | — | `200` |
| `POST` | `/api/incentivos/ranking/calcular` | Cálculo y persistencia de ranking mensual (`?periodo=YYYY-MM`) | — | `200`, `400` |
| `GET` | `/api/incentivos/ranking/posicion/{donanteId}` | Posición de un donante en ranking (`?periodo=YYYY-MM`) | — | `200`, `204` |
| `GET` | `/api/incentivos/ranking/{periodo}` | Consulta de ranking mensual por período específico (`YYYY-MM`) | — | `200`, `400`, `404` |
| `POST` | `/api/incentivos/donantes/{donanteId}` | Registro de donante en módulo incentivos | `RegistrarDonanteRequest` | `201`, `400` |
| `DELETE` | `/api/incentivos/donantes/{donanteId}` | Baja de donante en módulo incentivos | — | `204`, `404` |
| `PATCH` | `/api/incentivos/donantes/{donanteId}` | Modificación de datos de donante | `ModificarDonanteRequest` | `200`, `400`, `404` |
| `GET` | `/api/incentivos/donantes/{donanteId}` | Consulta del perfil consolidado del donante en incentivos | — | `200`, `404` |
| `GET` | `/api/incentivos/donantes/{donanteId}/ascensos` | Historial de transiciones de categoría del donante | — | `200`, `404` |
| `GET` | `/api/incentivos/donantes/{donanteId}/metricas` | Métricas de impacto, donaciones completadas y nivel del donante | — | `200`, `404` |
| `GET` | `/api/incentivos/admin/resumen` | Resumen consolidado del sistema de incentivos | — | `200` |
| `GET` | `/api/incentivos/donantes/{donanteId}/misiones` | Misiones asignadas al donante (GoF Template Method) | — | `200`, `404` |
| `GET` | `/api/incentivos/donantes/{donanteId}/insignias` | Insignias obtenidas por el donante (`?soloVisibles=true/false`) | — | `200`, `404` |
| `PUT` | `/api/incentivos/donantes/{donanteId}/insignias/{nombreInsignia}/visibilidad` | Configurar visibilidad pública de insignia (`?visible=true/false`) | — | `200`, `404` |
| `POST` | `/api/incentivos/donaciones` | Notificar donación para evaluación de progreso de misiones | `NuevaDonacionRequest` | `200`, `400` |
| `POST` | `/api/incentivos/donaciones/exitosa` | Notificar donación exitosa para evaluación de misiones | `DonacionExitosaRequest` | `200`, `400` |
| `POST` | `/api/incentivos/evaluaciones-inactividad` | Disparo manual de evaluación de inactividad de donantes (testing/admin) | — | `200` |
| `POST` | `/api/incentivos/verificaciones-racha` | Disparo manual de verificación de vigencia de rachas (testing/admin) | — | `200` |

> **Notas de reconciliación con el código fuente Java (`incentivos-service`):**
> - **D5:** El parámetro de ruta para visibilidad de insignias utiliza la variable `{nombreInsignia}` conforme a `InsigniasController.java` (`@PathVariable String nombreInsignia`).
> - **D6:** Los endpoints de procesos batch (`POST /api/incentivos/evaluaciones-inactividad` y `POST /api/incentivos/verificaciones-racha`) operan como disparadores on-demand para pruebas automatizadas y soporte administrativo, amparados bajo deuda técnica catalogada ([DTI-09](../adr/DEUDA_TECNICA.md#dti-09-seguridad-control-de-acceso-y-asincronia-en-procesos-batch-de-incentivos)).

---

### 2.4 `notificaciones-service` (Puerto 8081)

*Documento de Dominio:* [`aggregates-notificaciones.md`](./aggregates-notificaciones.md)  
*Guía de Migración E4:* [`contratos/guia-migracion-notificaciones-e4.md`](./contratos/guia-migracion-notificaciones-e4.md)

| Método | Endpoint | Descripción | Request DTO / Schema | Códigos HTTP |
|---|---|---|---|:---:|
| `POST` | `/api/notificaciones/eventos` | **[Secundario QA]** Adaptador secundario para testing, QA y disparos manuales vía REST con deduplicación por Transactional Inbox (`eventId`) | [`evento-notificable.schema.json`](./contratos/schemas/evento-notificable.schema.json) | `202`, `400` |
| `POST` | `/notificaciones` | **[Legado, DTI-13]** Alias de `POST /api/notificaciones/eventos`; hoy solo lo invoca `incentivos-service` por Feign (`NotificacionesFeignClient`) y se dará de baja al completar la migración a AMQP | [`evento-notificable.schema.json`](./contratos/schemas/evento-notificable.schema.json) | `202`, `400` |
| `GET` | `/api/notificaciones` | **[Canónico]** Consulta y filtrado de notificaciones por `personaId` (UUID) y/o `estado` (Enum `EstadoNotificacion`). Desde HB-09 (OpenAPI de Notificaciones 1.2.0) cada notificación trae `tipoEvento` y `referenciaId` opcionales | — | `200`, `400` |
| `GET` | `/api/notificaciones/{id}` | **[Canónico]** Consulta de notificación por su identificador unívoco | — | `200`, `404` |
| `GET` | `/api/notificaciones/persona/{personaId}` | **[Canónico]** La bandeja de una persona, de a una página (R11-14, OpenAPI de Notificaciones 1.3.0): `?leida=true|false`, `q` (busca en el mensaje sin distinguir mayúsculas ni tildes, hasta 100 caracteres), `tipo` y `excluirTipo` (repetibles, `TipoEvento`; excluir también trae las que no tienen tipo), `orden=recientes|antiguas`, `page` (desde 0) y `size` (1..100, 20 por defecto). Sin parámetros, la página 0 de 20. El total con esos filtros va en `X-Total-Count`. Cada notificación trae `tipoEvento` y `referenciaId` (HB-09; desde 1.4.0, R11-30, `tipoEvento` suma `IMPORTACION_TERMINADA`, `IMPORTACION_CORTADA` y `MENSAJE_CONTACTO`, y `referenciaId` es el archivo en los de importación); la página no trae el historial de envíos | — | `200`, `400` |
| `GET` | `/notificaciones/persona/{personaId}` | **[Secundario QA]** Alias secundario de la bandeja por persona, con los mismos parámetros, la misma página y el mismo `X-Total-Count` (R11-14) | — | `200`, `400` |
| `GET` | `/api/notificaciones/persona/{personaId}/no-leidas/conteo` | **[Canónico]** Conteo de notificaciones no leídas para badge de UI | — | `200` |
| `PATCH` | `/api/notificaciones/{id}/leida` | **[Canónico]** Marcar notificación como leída o no leída (`?leida=true|false`, default: `true`) | — | `200`, `404` |
| `PATCH` | `/api/notificaciones/persona/{personaId}/marcar-todas-leidas` | **[Canónico]** Marcar todas las notificaciones de una persona como leídas masivamente | — | `204` |
| `PUT` | `/api/notificaciones/personas` | Sincronización idempotente de réplica de persona y contactos (reconciliación diferencial sin Key Churn) | [`persona-replica.schema.json`](./contratos/schemas/persona-replica.schema.json) | `200`, `400` |
| `GET` | `/api/notificaciones/personas/{id}` | Consulta de réplica de persona | — | `200`, `404` |
| `DELETE` | `/api/notificaciones/personas/{id}` | Baja y desasociación de datos de contacto (Crypto-Shredding) | — | `204`, `404` |
| `POST` | `/api/contacto` | Mensaje del formulario de contacto (HB-21, [ADR `proposed`](../adr/notificaciones-service/20261110-recepcion-de-mensajes-de-contacto-en-notificaciones.md)). Público (allowlist del gateway). `{tema, texto (1..2000), codigoError?, correo, claveEnvio}`; la IP del navegador va primera en `X-Forwarded-For`. Primero la clave: si ya estaba, `200` con el número del primero; después el límite (5 por hora por correo y 20 por día por IP, en configuración): `429` `ERR-EST-903`. Cada mensaje nuevo avisa a la Administración en su bandeja | `MensajeContactoInputDTO` | `201`, `200`, `400`, `429` |
| `GET` | `/api/contacto` | Mensajes de contacto, del más nuevo al más viejo, 20 por página (`pagina` desde 0, `estado` opcional: `RECIBIDO`, `RESPONDIDO`, `ENVIO_FALLIDO`); el total en `X-Total-Count`. Solo `ADMIN` con HB-13 | — | `200`, `400` |
| `GET` | `/api/contacto/{numero}` | Un mensaje de contacto con su respuesta. Solo `ADMIN` con HB-13 | — | `200`, `404` |
| `POST` | `/api/contacto/{numero}/respuesta` | Responde por correo con "Respuesta a tu mensaje Nº …": `RESPONDIDO`, o `ENVIO_FALLIDO` si falla el proveedor (se reintenta igual). Solo `ADMIN` con HB-13 | `{texto}` (1..5000) | `200`, `400`, `404` |

> **Notas de migración y compatibilidad (`notificaciones-service`):**
> - **D7 (Hard Cutover Inter-Servicios y Erradicación de Feign — Arquitectura Objetivo Etapa 2):** La comunicación inter-servicios hacia `notificaciones-service` desde `donaciones-service` e `incentivos-service` se especifica como 100% asíncrona mediante eventos AMQP en RabbitMQ (ver SPEC-03). En la arquitectura objetivo de la Etapa 2 se erradicará el cliente síncrono `NotificacionesFeignClient` y se dará de baja el alias legacy `POST /notificaciones`. Estado runtime verificado (auditoría 2026-10-14): `donaciones-service` ya publica hacia notificaciones por AMQP y no tiene cliente Feign; el único `NotificacionesFeignClient` vigente es el de `incentivos-service`, y el alias `POST /notificaciones` sigue expuesto para retrocompatibilidad (deuda técnica [DTI-13](../adr/DEUDA_TECNICA.md#dti-13-migracion-de-clientes-consumidores-de-la-api-rest-deprecada-de-notificaciones-a-ruta-canonica-y-amqp) en estado `in-progress`). El endpoint `POST /api/notificaciones/eventos` se conserva como adaptador secundario de testing, QA y herramientas externas (Postman).
> - **D8 (Ingesta Primaria AMQP y Pub/Sub Canónico):** El canal primario de ingesta para eventos de dominio opera sobre RabbitMQ mediante TopicExchanges de emisores (`donaciones.exchange` e `incentivos.exchange`) enlazados a colas dedicadas segregadas (`notificaciones.donaciones` y `notificaciones.incentivos`) con clúster Dead Letter (`notificaciones.dlx` $\to$ `*.dlq`) y deduplicación atómica $O(1)$ en Transactional Inbox (ver [`eventos-amqp.md`](./eventos-amqp.md) y ADR [`20260911-topologia-pubsub-amqp-y-desacoplamiento-notificaciones.md`](../adr/20260911-topologia-pubsub-amqp-y-desacoplamiento-notificaciones.md)).

---

## 3. Estándar Unificado de Manejo de Errores

Todos los microservicios heredan el manejador global de excepciones provisto por `common-lib` (`GlobalExceptionHandler`), asegurando uniformidad absoluta en los códigos de estado y cuerpo de error JSON estructurado en `ErrorResponse`:

```json
{
  "code": "ERR-VAL-001",
  "type": "ValidationException",
  "details": "El estado es obligatorio",
  "traceId": "c3f81e05-6490-4a82-9c12-ef36c92e1041",
  "timestamp": "2026-09-05T13:48:00.000Z",
  "errors": [
    {
      "field": "estado",
      "message": "El estado es obligatorio",
      "rejectedValue": null
    }
  ]
}
```

* **`code`:** Código canónico estandarizado proveniente de `ErrorCatalog` (ej. `ERR-VAL-001`, `ERR-ENT-001`).
* **`type`:** Nombre de la clase de excepción lanzada (`ValidationException`, `RecursoNoEncontradoException`, etc.).
* **`details`:** Mensaje explicativo amigable para el consumidor de la API.
* **`traceId`:** Identificador correlativo distribuido propagado en el header HTTP `X-Trace-Id` y capturado en el MDC de SLF4J / Logback.
* **`timestamp`:** Marca de tiempo ISO-8601 en UTC del momento de ocurrencia del error.
* **`errors`:** (Opcional) Detalle de fallas a nivel de campo en validaciones de entrada (`FieldErrorDTO`).
