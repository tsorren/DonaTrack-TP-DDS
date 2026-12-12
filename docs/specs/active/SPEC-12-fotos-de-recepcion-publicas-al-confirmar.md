# Spec: SPEC-12 — Fotos de recepción públicas al confirmar la entrega

> **Estado:** PROPOSED (2026-12-11). La aprobación de esta spec es el merge de su PR. Ningún ADR se promueve.
> **Nivel:** ARCHITECTURAL (AGENTS.md §7.0): cambia una regla de acceso.
> **Fecha:** 2026-12-11
> **Base:** `ENTREGA_7` (`0b97e2a6c`). Rama: `E7_fotos_recepcion_publicas`.
> **Relación:** implementa dos ADR `proposed`: el de las [fotos de recepción](../../adr/logistica-service/20261106-fotos-de-recepcion-en-almacenamiento-de-objetos.md) y el del [gateway](../../adr/20261107-api-gateway-validacion-jwt-en-doble-capa-y-rutas-publicas.md).
> **Nota:** `[OBSERVED]` esta spec se escribió junto con el código, no antes.

---

## 1. Objetivo Funcional (Goal)

Que las fotos de recepción se vean en el sitio con la seguridad encendida.

`[OBSERVED]` La portada, el historial del donante y las recibidas de la entidad muestran la foto con
`<img>`, que no manda token. `GET /api/entregas/{id}/fotos/{fotoId}` pedía sesión de la entidad dueña
y no estaba entre las rutas públicas: con la seguridad encendida respondía `401` y la foto no aparecía.

**Criterio de hecho:** sin token, la foto de una entrega confirmada responde `302`; la de una entrega
sin confirmar, `403`. Subir y adjuntar siguen pidiendo token.

## 2. Alcance Delimitado (Scope Boundaries)

### In-Scope

- **Logística:** la ruta `/api/entregas/*/fotos/*` se abre en la cadena de seguridad, y la lectura usa
  la regla nueva `VER_LA_FOTO_PUBLICADA_O_DE_SU_ENTREGA`.
- **Gateway:** `GET /api/entregas/*/fotos/*` entra a las rutas públicas.
- Tests de las dos capas, matriz de permisos, contrato y la nota de la demo pública.

### Out-of-Scope

- El bucket sigue privado y la URL firmada sigue venciendo a los 5 minutos (RNF-PRIV-03).
- No cambia la respuesta, el evento `entrega.exitosa` ni ningún DTO.
- El sitio no cambia.
- Que una ruta abierta responda `403` y no `401` a quien no trae token: es el comportamiento común
  de `common-lib`, igual que en `GET /api/contacto`.

## 3. Decisiones Acordadas y Trade-offs

Pedido del usuario (2026-12-11): corregirlo de la mejor forma posible.

| Alternativa | A favor | En contra |
| --- | --- | --- |
| **a. Abrir la ruta y que la regla deje pasar sin token solo la foto de una entrega confirmada** | Es lo que dice el ADR de las fotos («pública mientras la foto esté publicada»); la foto sin confirmar sigue siendo de su entidad | Una consulta más a la entrega por cada foto; primera entrada con comodines en el gateway |
| b. Abrir la lectura a cualquiera (`permitAll`) | El cambio más corto; es lo que se hizo en un merge local para la demo del 2026-11-12 | Cualquiera que conozca los dos ids lee una foto sin confirmar; contradice HB-13 |
| c. Que el sitio sirva la foto con la sesión del usuario | No abre nada en la API | La portada es pública y no tiene sesión: haría falta una credencial de servicio; cambia la URL estable, que ya viaja en eventos y está guardada |
| d. Bucket de lectura pública | Sin pasar por Logística | Descartada en el ADR de las fotos: incumple RNF-PRIV-03 |

Se elige **a**. Una foto está **publicada** cuando figura entre las fotos de recepción de su entrega,
que solo se cargan al confirmarla o después (`FotosRecepcionService.publicada`).

## 4. Invariantes

- La ruta se abre sin distinguir método, como las demás (ADR del gateway). Bajo ese patrón hay un solo
  endpoint, el `GET`: la subida (`POST .../fotos`) y el adjunto (`PATCH .../fotos`) tienen un segmento
  menos y no quedan abiertos.
- En el gateway, un `*` solo vale como segmento entero, en el lugar de un id de un endpoint cuya regla
  se evalúa sin token. Ninguna entrada usa `**`.
- Las rutas abiertas en el gateway, en Logística y en la matriz de permisos son las mismas.
- Una foto publicada no pide el permiso `VER_ENTREGAS`: es la imagen que ya muestra la portada.

## 5. Criterios de Aceptación

```gherkin
Escenario: foto de una entrega confirmada, sin token
  Dado una entrega ENTREGADA que se confirmó con una foto
  Cuando alguien pide GET /api/entregas/{id}/fotos/{fotoId} sin token
  Entonces la respuesta es 302 hacia la URL firmada

Escenario: foto subida, entrega sin confirmar
  Dado una foto subida a una entrega que todavía no se confirmó
  Cuando alguien la pide sin token, o con el token de otra organización
  Entonces la respuesta es 403
  Y la entidad dueña con VER_ENTREGAS recibe 302

Escenario: la subida no queda abierta
  Dado la ruta de lectura abierta
  Cuando alguien sube o adjunta una foto sin token
  Entonces la respuesta es 401
```

## 6. Validación (Validation)

| Regla | Test |
| --- | --- |
| Publicada, sin publicar y subida | `SeguridadLogisticaTest` |
| Cuándo una foto está publicada | `FotosRecepcionServiceTest` |
| La foto pasa el gateway sin token con ids reales, y lo que cuelga al lado sigue en `401` | `SeguridadGatewayTest#unaRutaPublicaNoAbreLasQueCuelganDelMismoPrefijo` |
| Las tres listas coinciden y el comodín tiene dueño | `scripts/tests/test_gateway_seguridad.py`, `scripts/tests/test_logistica_seguridad.py` |

En esos dos scripts cambia una guarda y se reemplaza una comprobación:

- «la allowlist no lleva comodines» pasa a «un `*` solo en el lugar de un id de un endpoint con regla
  que se evalúa sin token, y nunca `**`»;
- «la foto se lee con la regla del historial» pasa a «la regla de la foto contiene la del historial».

Sin probar: el flujo de punta a punta con un Keycloak real y un navegador.

## 7. Especificación Técnica de Diseño (Technical Design)

- **Two-Gate (AGENTS.md §9.1):**
  - Gate A: no hay decisión nueva. El ADR de las fotos ya dice que la URL estable es pública mientras
    la foto esté publicada y que la lectura de una entrega no confirmada es de su entidad; el del
    gateway, que la ruta de una pantalla pública entra a la allowlist en el mismo cambio.
  - Sin ADR nuevo. Los dos ADR siguen `proposed`.
  - `[OBSERVED]` Divergencia con una nota del ADR del gateway (2026-11-11): dice que un test estático
    exige que la allowlist sea «exactamente» los endpoints `@PreAuthorize(PUBLICO)`. Desde SPEC-11 suma
    la ruta de GraphQL y, con esta spec, la de la foto: las dos con regla propia. El ADR no se edita;
    queda para quien lo revise.
- **Plan de tests:** `SeguridadLogisticaTest` (tres casos nuevos; los de la entidad dueña no cambian),
  `FotosRecepcionServiceTest` y los dos scripts estáticos.
- **Código:**
  1. `FotosRecepcionService.publicada(idEntrega, fotoId)`: la entrega tiene una foto cuya URL termina
     en la ruta estable, que arma ese mismo servicio al subirla. El dominio no cambia;
  2. `DuenioDe.fotoPublicada`, para el SpEL;
  3. `Acceso.VER_LA_FOTO_PUBLICADA_O_DE_SU_ENTREGA = "@duenioDe.fotoPublicada(#id, #fotoId) or " + VER_SU_ENTREGA`;
  4. el patrón en `ReglasDeAccesoLogistica` y en `donatrack.gateway.rutas-publicas`.
- **Patrones:** el mismo de GraphQL (SPEC-11): se abre la ruta y decide el `@PreAuthorize`.

## 8. Riesgos

- Quien conoce los dos ids de una foto publicada la ve sin sesión. Es lo que pide RF-01 y RF-02: esas
  fotos ya salen en la portada.
- `[INFERRED]` Una página con muchas fotos consume lecturas del cupo por IP del gateway (120 por minuto):
  cada foto es un pedido del navegador.
