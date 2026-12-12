# Lectura pública de las fotos de entregas confirmadas sin reporte

- Status: proposed
- Date: 2026-12-11
- Deciders: Nicolas Delorte
- Tags: logistica, cliente-liviano, gateway, entregas, privacidad, seguridad, entrega-7

> **Origen:** pulido de la demo de la entrega final. Completa el
> [ADR de entregas con problema](./20261108-entregas-con-problema-fotos-privadas-y-cantidad-recibida.md)
> (`proposed`), que decide qué fotos **no** van a lo público, con la forma en que las que sí van
> llegan al navegador. No lo reemplaza ni cambia la lectura con sesión.

## Contexto y Problema

`[OBSERVED]` La portada y «Entregas» muestran la foto de cada entrega destacada
(`GET /api/donaciones/destacadas`, HB-01). La dirección de la foto es la URL estable de Logística,
`GET /api/entregas/{id}/fotos/{fotoId}`, que:

1. pide sesión de la entidad dueña de la entrega (`VER_SU_ENTREGA`): sin token responde `401`;
2. responde `302` hacia una URL firmada de MinIO, que en el stack desplegado solo se alcanza desde
   adentro de la red (`http://minio:9000`), igual que el gateway.

`[OBSERVED]` Resultado: en las páginas públicas el navegador pide la foto sin token y no la
recibe. Las fotos de la portada no se ven.

`[DOCUMENTED]` El ADR del 2026-11-08 decide que una entrega con `reporte` no aporta fotos a lo
público; las de una entrega confirmada sin reporte sí (es lo que muestra HB-01).

Problema: ¿cómo llega al navegador, sin sesión, la foto de una entrega que ya es pública?

## Alternativas Consideradas

Puntajes de 1 a 5, estimados por el agente (`[INFERRED]`).

| Alternativa | Privacidad | Simplicidad | Aditivo | Despliegue | **Total** |
|---|:-:|:-:|:-:|:-:|:-:|
| **A. Ruta pública nueva en Logística, que decide qué es público, y el cliente liviano sirve la imagen** | 5 | 4 | 5 | 5 | **4,8** |
| B. Abrir sin token la ruta estable que ya existe | 2 | 5 | 3 | 2 | 3,0 |
| C. Bucket de MinIO con lectura pública para las fotos destacadas | 3 | 2 | 3 | 2 | 2,5 |
| D. Publicar el gateway y MinIO hacia el navegador y firmar con la dirección de afuera | 4 | 2 | 5 | 2 | 3,3 |

## Resultado de la Decisión

Se elige **A**. Lo aprobó el usuario el 2026-12-11.

1. **Logística** suma `GET /api/entregas/{id}/fotos/{fotoId}/publica`, sin token. Responde `302`
   hacia la misma URL firmada de 5 minutos, solo si la entrega está `ENTREGADA`, no tiene reporte
   de recepción y la foto quedó en su acta (`fotosRecepcion`). En cualquier otro caso responde `404`, sin decir el motivo. La ruta con sesión
   (`/api/entregas/{id}/fotos/{fotoId}`) no cambia.
2. **Gateway y reglas de acceso:** la ruta entra en la lista pública de Logística
   (`ReglasDeAccesoLogistica`) y en la del gateway (`donatrack.gateway.rutas-publicas`), en el mismo
   cambio.
3. **Cliente liviano** suma `GET /fotos/{entrega}/{foto}`, sin sesión: le pide la foto a Logística,
   sigue la redirección desde adentro de la red y devuelve la imagen (solo JPEG o PNG). Las páginas
   públicas cambian la dirección que llega en las destacadas por esa ruta. El navegador no necesita
   alcanzar ni el gateway ni MinIO.
4. Las pantallas con sesión (donante y entidad) quedan como están: es trabajo futuro.

`[OBSERVED]` El código de esta rama ya implementa esta decisión.

## Consecuencias

### Positivas

- Las fotos de la portada y de «Entregas» se ven en cualquier despliegue, sin publicar el gateway
  ni el almacén.
- Qué foto es pública lo decide Logística, que es dueña de la entrega y de su reporte: el cliente
  no repite la regla.
- La lectura con sesión y el bucket privado quedan iguales; la URL firmada sigue venciendo a los 5
  minutos y no sale de la red.

### Negativas

- Quien conozca el id de una entrega confirmada y el de su foto puede leerla sin sesión. Los dos
  son UUID al azar y solo se publican en las destacadas.
- Cada foto pasa por el cliente liviano: suma tráfico y memoria al cliente. El cliente corta la
  lectura en 5 MB, el mismo tope de la subida; lo que lo pasa no se sirve.
  Se compensa con una hora de caché en el navegador.
- Hay dos rutas para la misma foto, con reglas distintas.
- Cada foto es un pedido de lectura más al gateway. El cliente manda la IP del navegador
  (`X-Forwarded-For`), así que cuenta contra el cupo de cada visitante (120 lecturas por minuto):
  «Entregas» muestra hasta 50 fotos y las carga a medida que entran en pantalla.
- Si una entrega confirmada pudiera recibir un reporte después, la foto ya guardada en el
  navegador seguiría visible hasta una hora.

## Análisis por alternativa

- **A.** Pro: aditiva; la regla de privacidad vive en un solo lugar; funciona con la red cerrada.
  Contra: una ruta y un salto más.
- **B.** Pro: sin código nuevo en el cliente. Contra: expone también las fotos de entregas con
  reporte y sin confirmar, contra el ADR del 2026-11-08; además, el navegador sigue sin alcanzar el
  gateway ni MinIO.
- **C.** Pro: el navegador lee directo. Contra: hay que mover o copiar objetos al confirmar y
  publicar MinIO; cambia la estrategia de almacenamiento del ADR-E6-08.
- **D.** Pro: no toca el cliente. Contra: publica dos servicios más y obliga a firmar con la
  dirección pública en cada ambiente; la demo local y la pública se configuran distinto.

## Trabajo futuro

- Mostrar la foto en las pantallas con sesión (donante y entidad) por la misma ruta del cliente,
  usando el permiso de siempre.
- Límite de pedidos por IP para `/fotos/**` en el cliente, si hiciera falta.
