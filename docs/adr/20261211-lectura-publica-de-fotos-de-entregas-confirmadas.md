# El cliente liviano sirve las fotos de las páginas públicas

- Status: proposed
- Date: 2026-12-11
- Deciders: Nicolas Delorte
- Tags: cliente-liviano, entregas, fotos, despliegue, entrega-7

> **Origen:** pulido de la demo de la entrega final. Qué foto se lee sin sesión lo decide
> [SPEC-12](../specs/active/SPEC-12-fotos-de-recepcion-publicas-al-confirmar.md) (PR 1033): la de una
> entrega ya confirmada, por la ruta estable de Logística. Este ADR solo decide cómo llega esa foto al
> navegador en las páginas públicas.
>
> **Alcance reducido el 2026-12-12:** la primera versión de este ADR proponía además una ruta pública
> propia en Logística (`…/fotos/{fotoId}/publica`). Se retiró antes de integrarse, al adoptar
> SPEC-12, que resuelve lo mismo abriendo la ruta que ya existía.

## Contexto y Problema

`[DOCUMENTED]` Desde SPEC-12, `GET /api/entregas/{id}/fotos/{fotoId}` se lee sin token cuando la
entrega ya se confirmó con esa foto.

`[OBSERVED]` Esa ruta responde `302` hacia una URL firmada de MinIO de 5 minutos, firmada con la
dirección pública del almacén que tenga configurada cada despliegue (`AlmacenFotosConfig`):

- **Preprod y stack de Swarm local** (`docker-compose.preprod.yml`): firma con `http://minio:9000`,
  que solo se alcanza desde adentro de la red, igual que el gateway. El navegador pide la foto y no
  la recibe. Es el caso que resuelve este ADR.
- **Demo por túnel y Swarm público:** el gateway y el almacén se publican y se firma con la
  dirección de afuera. El navegador llega; el salto por el cliente es redundante pero funciona.
- **Compose de desarrollo** (`docker-compose.yml`): firma con `http://localhost:9000`, que el
  navegador alcanza pero el contenedor del cliente no. `[INFERRED]` Ahí el salto por el cliente no
  puede seguir la redirección y la foto pública no se ve (sin ejecutar).

`[OBSERVED]` SPEC-12 no distingue las entregas confirmadas con reporte de recepción: su foto también
se lee sin token, aunque no figure en ninguna lista pública. El
[ADR de entregas con problema](./20261108-entregas-con-problema-fotos-privadas-y-cantidad-recibida.md)
(`proposed`) las reservaba para quien donó y el equipo: queda en divergencia, a resolver en
Logística. El cliente sirve lo que Logística sirva.

Problema: ¿cómo se ve la foto de la portada y de «Entregas» en cualquier despliegue, sin depender
de que el navegador alcance el gateway y el almacén?

## Alternativas Consideradas

Puntajes de 1 a 5, estimados por el agente (`[INFERRED]`).

| Alternativa | Simplicidad | Aditivo | Funciona en todo despliegue | **Total** |
|---|:-:|:-:|:-:|:-:|
| **A. El cliente liviano trae la foto y la sirve** | 3 | 5 | 4 | **4,0** |
| B. El navegador usa directo la dirección de Logística | 5 | 5 | 3 | 4,3 |
| C. Publicar el gateway y MinIO hacia el navegador en cada ambiente | 2 | 4 | 3 | 3,0 |

## Resultado de la Decisión

Se elige **A**, aunque B puntúa apenas mejor: el stack con el que se graba y se prueba la demo es el
de preprod (y el Swarm local que sale de él), donde B no muestra fotos. Lo aprobó el usuario el
2026-12-11; el alcance reducido, el 2026-12-12.

1. **Cliente liviano** suma `GET /fotos/{entrega}/{foto}`, sin sesión: le pide la foto a Logística
   por la ruta estable de SPEC-12, sigue la redirección desde adentro de la red y devuelve la imagen
   (solo JPEG o PNG, con `nosniff` y una hora de caché).
2. Las páginas públicas cambian la dirección que llega en las destacadas por esa ruta.
3. El cliente no decide qué foto es pública: si Logística no la entrega, responde `404`.
4. Las pantallas con sesión (donante y entidad) quedan como están.

`[OBSERVED]` El código de esta rama ya implementa esta decisión.

## Consecuencias

### Positivas

- Las fotos de la portada y de «Entregas» se ven en preprod, por túnel y en el despliegue público,
  sin configurar nada distinto.
- La regla de qué es público vive en un solo lugar (Logística, SPEC-12).

### Negativas

- Cada foto pasa por el cliente liviano: suma tráfico y memoria. El cliente corta la lectura en
  5 MB, el mismo tope de la subida; lo que lo pasa no se sirve.
- Cada foto es un pedido de lectura más al gateway. El cliente manda la IP del navegador
  (`X-Forwarded-For`), así que cuenta contra el cupo de cada visitante (120 lecturas por minuto).
- En el compose de desarrollo la foto pública no se ve (ver Contexto).
- La respuesta se puede guardar una hora en el navegador y en cachés intermedias.
- Donde el navegador sí alcanza el almacén (Swarm público), el salto por el cliente es redundante.

## Análisis por alternativa

- **A.** Pro: aditiva; funciona con la red cerrada. Contra: un salto más y código en el cliente.
- **B.** Pro: sin código nuevo; es lo que hace `ENTREGA_7`; anda en desarrollo, túnel y Swarm
  público. Contra: en preprod la foto no se ve, porque la URL firmada apunta adentro de la red.
- **C.** Pro: no toca el cliente. Contra: obliga a publicar dos servicios y a firmar con la dirección
  de afuera en cada ambiente.

## Trabajo futuro

- Mostrar la foto en las pantallas con sesión por la misma ruta del cliente.
- Que el cliente use la dirección directa donde el navegador alcanza el almacén (desarrollo).
- Límite de pedidos por IP para `/fotos/**` en el cliente, si hiciera falta.
