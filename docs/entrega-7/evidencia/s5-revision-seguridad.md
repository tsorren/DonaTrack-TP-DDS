# S5: revisión de seguridad, lista para el visto

Tarea S5 del plan de E7 (dueña: Anush). Junta los tres puntos que quedaban abiertos: los hallazgos de Trivy,
el `401` de la Admin API de Keycloak y el ADR del PR 1012. El del PR 1014 ya tiene el visto (opción B, 30/11).
No cambia código. Cada punto termina con un dictamen y, cuando hace falta, la decisión que queda para Anush.
**El visto final es de Anush:** este informe no acepta ni rechaza ningún ADR (AGENTS.md §9.3).

Preparado el 02/12/2026 sobre `ENTREGA_7` en `8560b0037` (merge del PR 1028).

## Resumen

| Punto | Resultado | Dictamen |
|---|---|---|
| Trivy: dependencias e imágenes | 0 `CRITICAL`; 85 hallazgos `HIGH` en total (contados por escaneo), que son 9 problemas distintos; 7 con arreglo publicado | Sin bloqueantes para la defensa; actualizar versiones en un PR aparte (ver tabla) |
| `401` de la Admin API de Keycloak | `RealmTokenContractIT`: 40 de 40 `[VERIFIED]` | Correcto: el scope `kc-admin-api` solo lo pide el token de servicio |
| ADR del PR 1012 (nombre de quien recibió) | Las cuatro afirmaciones de privacidad se cumplen en el código | Sin bloqueantes; queda una decisión abierta para Anush |

## 1. Hallazgos de Trivy

### De dónde salen

- `[OBSERVED en GitHub]` Del SARIF que el CI subió a *Security → Code scanning* en el PR 1028 (`refs/pull/1028/merge`,
  commit `82e11499b`, 02/12 a las 04:38 a 04:42 UTC), descargado con
  `gh api -H "Accept: application/sarif+json" repos/<repo>/code-scanning/analyses/<id>`. No es una corrida local.
- `[OBSERVED]` Entre ese commit y `8560b0037` solo cambian documentos, `scripts/swarm/README.md` y dos líneas de
  `docker-stack.override.yml` (`git diff --stat 82e11499b 8560b0037`). Ningún `pom.xml`, `Dockerfile` ni
  `requirements.txt`: el escaneo vale para lo que hay hoy en `ENTREGA_7`.
- Las alertas no aparecen en la vista por defecto de la pestaña de seguridad: quedan asociadas a la referencia de
  cada PR, como anticipaba [`escaneo-seguridad-ci.md`](../../testing/escaneo-seguridad-ci.md) §2
  (`code-scanning/alerts` devuelve una lista vacía).

### Conteo por escaneo

| Escaneo | `CRITICAL` | `HIGH` | `MEDIUM` | `LOW` |
|---|---|---|---|---|
| Dependencias (`trivy fs`) | 0 | 12 | 10 | 1 |
| `api-gateway` | 0 | 6 | 13 | 12 |
| `cliente-liviano` | 0 | 6 | 12 | 12 |
| `donaciones-service` | 0 | 13 | 21 | 13 |
| `incentivos-service` | 0 | 14 | 20 | 13 |
| `logistica-service` | 0 | 13 | 20 | 13 |
| `notificaciones-service` | 0 | 10 | 18 | 13 |
| `auth-service` (Keycloak) | 0 | 11 | 48 | 22 |

El corte del CI (`CRITICAL` con arreglo) no encontró nada. Los `HIGH` no cortan por diseño (S2).

### Los `HIGH`, agrupados

Paquetes y versiones según el SARIF (`[OBSERVED en GitHub]`). Las de `amqp-client` de los servicios, `snappy-java` y
`commons-fileupload` vienen de los BOM y las dependencias transitivas: no figuran en ningún `pom.xml`.

| # | Paquete | Versión | Dónde | CVE | Arreglo | Recomendación |
|---|---|---|---|---|---|---|
| 1 | `openssl`, `libssl3`, `libcrypto3` (Alpine) | 3.5.9-r1 | Base `eclipse-temurin:21-jre-alpine` de los seis módulos Java | CVE-2026-107494, CVE-2026-124709 | 3.5.10-r0 | Reconstruir con la base al día (sin cambiar el `Dockerfile`, el tag ya la trae) o sumar `apk upgrade --no-cache` |
| 2 | `com.rabbitmq:amqp-client` | 5.27.1 (servicios), 5.25.0 (SPI de correo de Keycloak) | Donaciones, Incentivos, Logística, Notificaciones y `auth-service/spi` | CVE-2026-63337, CVE-2026-69219, CVE-2026-69220, CVE-2026-75516 | 5.34.0 | Fijar 5.34.0 en `dependencyManagement` y en el `pom.xml` del SPI |
| 3 | `io.minio:minio` | 8.5.17 | Donaciones, Incentivos y Logística | CVE-2025-59952 | 8.6.0 | Subir a 8.6.x; revisar si deja de hacer falta fijar `bcprov` 1.85 |
| 4 | `org.xerial.snappy:snappy-java` | 1.1.10.7 | Donaciones, Incentivos y Logística (solo en la imagen) | CVE-2026-108106, CVE-2026-93451 | 1.1.10.9 | Fijar 1.1.10.9 en `dependencyManagement` |
| 5 | `commons-fileupload` | 1.5 | Incentivos (solo en la imagen) | CVE-2025-48976 | 1.6.0 | Fijar 1.6.0 o ver qué la trae (`mvn dependency:tree -pl incentivos-service`) |
| 6 | `pymongo` | 4.10.1 | `demo/seeder/requirements.txt` | CVE-2026-106435, CVE-2026-96749 | 4.18.3 | Subir; es solo el sembrador de la demo |
| 7 | `sqlite-libs` (UBI 9) | 3.34.1-11.el9_8 | Base de Keycloak 26.8.2 | CVE-2026-119373, CVE-2026-119379, CVE-2026-119586 | 3.34.1-12.el9_9 | Esperar una base nueva de Keycloak; el `Dockerfile` la fija por digest |
| 8 | `glibc` (UBI 9) | 2.34-290.el9_9 | Base de Keycloak | CVE-2026-84243 | Sin arreglo publicado | Aceptar y seguir |
| 9 | `java-21-openjdk-headless` (UBI 9) | 21.0.13.1.2 | Base de Keycloak | CVE-2026-91403 | Sin arreglo publicado | Aceptar y seguir |

`[INFERRED]` Ninguno es explotable desde afuera con la exposición de la defensa: en Swarm solo se publican el
cliente liviano, Keycloak y Grafana (`scripts/swarm/README.md`), y RabbitMQ y MinIO quedan en la red interna. No se
analizó cada CVE uno por uno.

**Dictamen:** sin bloqueantes para la defensa. Los arreglos 1 a 6 son subidas de versión que tocan `pom.xml` o
imágenes (AGENTS.md §6 pide aprobación) y conviene hacerlos en un PR aparte, después del 04/12, con el CI como
validación. Van a la deuda como [DTI-57](../../adr/DEUDA_TECNICA.md#dti-57).

### Límite del escaneo

`[OBSERVED]` El CI escanea las imágenes propias y las dependencias, no las de infraestructura que se bajan tal
cual (Postgres, Mongo, RabbitMQ, Redis, MinIO, n8n y `otel-lgtm`). Es un límite de S2, no un hallazgo.

## 2. El `401` de la Admin API de Keycloak

Desde Keycloak 26.8.2 (CVE-2026-19688) la Admin API responde `401` a todo token sin el scope `kc-admin-api`. El
cambio entró con S2 y está explicado en [`escaneo-seguridad-ci.md`](../../testing/escaneo-seguridad-ci.md) §7.1 y en
[`auth-service/README.md`](../../../auth-service/README.md).

Qué se revisó `[OBSERVED]`:

- El realm le da `kc-admin-api` a `cliente-liviano` como scope **opcional** (`auth-service/realm/donatrack-realm.json`).
  Solo lo pide el registro `servicio` del cliente liviano
  (`spring.security.oauth2.client.registration.servicio.scope=kc-admin-api`, `cliente-liviano/.../application.properties`).
  Los tokens del inicio de sesión no lo piden, así que siguen con `aud` = `donatrack-api` (`[INFERRED]` de la configuración).
- `donatrack-pruebas` (la cuenta ADMIN de las pruebas) no lo tiene asignado; que no lo puede pedir lo comprueba el contrato de abajo.
- `RealmTokenContractIT` cubre los tres casos: token de servicio con el scope (entra a la Admin API), sin el scope
  (`401`) y `donatrack-pruebas` pidiéndolo (`400 invalid_scope`; sin él, `401` en `/roles` y `/users`).

Corrida del contrato:

```bash
mvn -B -f auth-service/pom.xml -Pcontrato-auth verify -Dit.test=RealmTokenContractIT
```

`[VERIFIED]` 02/12, exit code 0: `Tests run: 40, Failures: 0, Errors: 0, Skipped: 0` (422 s, Keycloak 26.8.2 construido del `Dockerfile` con Testcontainers). Incluye `laCuentaDeServicioObtieneUnTokenConElRolServicio` (con el scope, audiencia de la Admin API), `sinElScopeDeLaAdminApiLaCuentaDeServicioNoEntra` (`401`) y `laCuentaDePruebasNoAdministraElRealm` (`401` y `400 invalid_scope`).

Riesgo residual `[INFERRED]`: como el scope es opcional en `cliente-liviano`, una persona que arme a mano un pedido
de inicio de sesión con `scope=kc-admin-api` recibe un token con la audiencia de la Admin API. Sin roles de
`realm-management` la Admin API le responde `403`, así que no gana nada. Si se quiere cerrar del todo, la
alternativa es un cliente confidencial aparte para la cuenta de servicio.

**Dictamen:** correcto. A tener en cuenta `[DOCUMENTED]` en un entorno con la base de Keycloak persistente: el realm no se
reimporta y el scope hay que asignarlo a mano o recrear el realm.

## 3. ADR del PR 1012: nombre de quien recibió la entrega

ADR: [`20261125-nombre-de-quien-recibio-la-entrega.md`](../../adr/logistica-service/20261125-nombre-de-quien-recibio-la-entrega.md)
(`proposed`). Elige guardar el nombre como campo opcional de la entrega en Logística, visible solo en lecturas
autenticadas.

Afirmaciones del ADR contrastadas con el código de `ENTREGA_7`:

| Afirmación | Evidencia `[OBSERVED]` | ¿Se cumple? |
|---|---|---|
| No viaja en el evento `entrega.exitosa` | `dto/eventos/EventoEntregaExitosa.java` no tiene el campo | Sí |
| No sale por `GET /api/entregas/mapa`, la única ruta pública de Logística | `EntregaMapaPublicoResponseDTO.java` no tiene el campo; la única ruta de Logística en la lista abierta del gateway es `/api/entregas/mapa`, y el servicio solo la expone por `GET` (`api-gateway/.../application.yml`) | Sí |
| No va a los logs | Los `log.*` de `EntregasService` y `EntregasController` no reciben el pedido ni la entidad; `Entrega` usa `@Getter`, sin `@ToString` ni `@Data` | Sí |
| Las lecturas que lo devuelven son autenticadas | `GET /{id}` y los tres seguimientos tienen `@PreAuthorize` (`EntregasController.java`) | Sí |

Además `[OBSERVED]`: la tabla de solicitudes de transición no guarda el nombre (`SolicitudesTransicionEntregaRepositoryJpaAdapter`
copia actor, fotos y tipo); queda solo en la entrega. `ConfirmacionRecepcion` es un `record` y su `toString` lo
incluiría, pero no se loguea en ningún lado.

**Dictamen:** el ADR describe lo que hace el código y su análisis de privacidad es coherente con el
[ADR de réplicas por evento](../../adr/20261106-replicas-por-evento-fotos-de-recepcion-y-donante-de-la-entrega.md).
La deuda de supresión ya está registrada ([DTI-55](../../adr/DEUDA_TECNICA.md#dti-55)).

**Decisión abierta para Anush:** quien dona ve el nombre de quien recibió en su seguimiento. El ADR lo deja
explícito (Consecuencias negativas) y dice que limitarlo es un filtro en la lectura por donante. Opciones: aceptarlo
como está, o pedir que el seguimiento del donante muestre solo la organización.

## 4. Qué falta para cerrar S5

- El visto de Anush sobre los tres dictámenes y la decisión abierta del §3.
- Pasar el ADR del PR 1012 a `accepted` o `rejected`: solo una persona del grupo (AGENTS.md §9.3).
