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

`[OBSERVED]` Esa ruta responde `302` hacia una URL firmada de MinIO de 5 minutos. En el stack local
y en la demo por túnel, el almacén solo se alcanza desde adentro de la red (`http://minio:9000`),
igual que el gateway: el navegador pide la foto y no la recibe. En el despliegue público de Swarm el
proxy deja pasar ese `GET`, así que ahí sí llega.

Problema: ¿cómo se ve la foto de la portada y de «Entregas» en cualquier despliegue, sin depender
de que el navegador alcance el gateway y el almacén?

## Alternativas Consideradas

Puntajes de 1 a 5, estimados por el agente (`[INFERRED]`).

| Alternativa | Simplicidad | Aditivo | Funciona en todo despliegue | **Total** |
|---|:-:|:-:|:-:|:-:|
| **A. El cliente liviano trae la foto y la sirve** | 3 | 5 | 5 | **4,3** |
| B. El navegador usa directo la dirección de Logística | 5 | 5 | 2 | 4,0 |
| C. Publicar el gateway y MinIO hacia el navegador en cada ambiente | 2 | 4 | 3 | 3,0 |

## Resultado de la Decisión

Se elige **A**. Lo aprobó el usuario el 2026-12-11; el alcance reducido, el 2026-12-12.

1. **Cliente liviano** suma `GET /fotos/{entrega}/{foto}`, sin sesión: le pide la foto a Logística
   por la ruta estable de SPEC-12, sigue la redirección desde adentro de la red y devuelve la imagen
   (solo JPEG o PNG, con `nosniff` y una hora de caché).
2. Las páginas públicas cambian la dirección que llega en las destacadas por esa ruta.
3. El cliente no decide qué foto es pública: si Logística no la entrega, responde `404`.
4. Las pantallas con sesión (donante y entidad) quedan como están.

`[OBSERVED]` El código de esta rama ya implementa esta decisión.

## Consecuencias

### Positivas

- Las fotos de la portada y de «Entregas» se ven en local, por túnel y en el despliegue público, sin
  configurar nada distinto.
- La regla de qué es público vive en un solo lugar (Logística, SPEC-12).

### Negativas

- Cada foto pasa por el cliente liviano: suma tráfico y memoria. El cliente corta la lectura en
  5 MB, el mismo tope de la subida; lo que lo pasa no se sirve.
- Cada foto es un pedido de lectura más al gateway. El cliente manda la IP del navegador
  (`X-Forwarded-For`), así que cuenta contra el cupo de cada visitante (120 lecturas por minuto).
- La foto guardada en el navegador sigue visible hasta una hora aunque dejara de ser pública.
- Donde el navegador sí alcanza el almacén (Swarm público), el salto por el cliente es redundante.

## Análisis por alternativa

- **A.** Pro: aditiva; funciona con la red cerrada. Contra: un salto más y código en el cliente.
- **B.** Pro: sin código nuevo; es lo que hace `ENTREGA_7`. Contra: en local y por túnel la foto no
  se ve, porque la URL firmada apunta adentro de la red.
- **C.** Pro: no toca el cliente. Contra: obliga a publicar dos servicios y a firmar con la dirección
  de afuera en cada ambiente.

## Trabajo futuro

- Mostrar la foto en las pantallas con sesión por la misma ruta del cliente.
- Límite de pedidos por IP para `/fotos/**` en el cliente, si hiciera falta.
