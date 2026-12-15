# Video de la entrega final

> **Estado:** 2026-12-14, versión final. El grupo votó el reparto por área de trabajo. Las páginas de diseño y
> código están grabadas; faltan la demo, las voces y las cámaras del grupo, y el montaje final. Reemplaza al [guion anterior](../06-guion-video.md) y a la
> [grabación en la Mac de Nico](../12-grabacion.md).

El video dura unos 32 minutos y sigue una donación de punta a punta. Cada persona cuenta la parte del
sistema en la que trabajó, con su diseño, su código y su demo, y habla entre 2:45 y 2:51. Los textos siguen
el [estilo del guion](estilo-guion.md).

| Tramo | Persona | Tema |
|---|---|---|
| t01 | Tade | El problema, los requerimientos, los casos de uso y la arquitectura |
| t02 | Ber | Eventos, bases, límite de pedidos y traza |
| t03 | Nico | Donaciones: paquetes, dominio, DER, algoritmos y outbox |
| t04 | Belén | Necesidades y carga de donantes por CSV |
| t05 | Sofi | El sitio, el alta de una donante, el registro de una donación y la asignación |
| t06 | Martín | Logística: documento en MongoDB, rutas, ShedLock, servicios externos y MinIO |
| t07 | Aylén | Logística en el sitio, puertos y pruebas |
| t08 | Anush | Notificaciones, inbox y seguridad |
| t09 | Belén | Swarm, prueba de caos y Azure |
| t10 | Miri | Incentivos, n8n y cierre |

La pantalla tiene los tiempos fijos y cada persona lee su parte encima, desde un apuntador en el
navegador que graba su voz y su cámara. El apuntador está publicado en un repositorio aparte, fuera de
DonaTrack.

## Qué hay en esta carpeta

| Archivo | Qué es |
|---|---|
| `estilo-guion.md` | Cómo están escritos los textos: voz, contenido y qué evitar. |
| `guion.json` | Los diez tramos y sus escenas. Cada frase tiene un texto corto para la banda (`texto`) y lo que dice la persona (`dice`). |
| `guion.md` | El guion para leer: lo genera `validar`. |
| `escenas.cjs` | Qué hace la cámara en cada frase de las escenas del sitio (clics y texto que completa); en las páginas, qué líneas de código marca. |
| `paginas.datos.cjs` | Qué muestra cada página que no es el sitio: láminas, código, problemas con su mitigación y su costo. |
| `paginas.cjs` | Arma `paginas/<id>.html` desde `paginas.datos.cjs`. El código se copia de los archivos reales del repositorio. |
| `insumos/` | Capturas opcionales (`humo-jwt.md`, `grafana-traza.png`) y la foto de la recepción. La foto no se versiona. |

El motor está en [`scripts/video/motor/`](../../../scripts/video/motor/). Usa Playwright y ffmpeg.

## Cómo se usa

Desde la raíz del repositorio. `<salida>` va fuera del repositorio: los videos no se suben a Git.

```bash
cd scripts/video && npm install && npx playwright install --only-shell chromium && cd ../..
node docs/entrega-final/video/paginas.cjs                                     # rearma las páginas
node scripts/video/motor/grabar.cjs validar    docs/entrega-final/video       # controla el guion y genera guion.md
node scripts/video/motor/grabar.cjs cronograma docs/entrega-final/video <salida>   # tramos.json para el apuntador
node scripts/video/motor/grabar.cjs ensayar    docs/entrega-final/video <salida> --escenas=<id>
node scripts/video/motor/grabar.cjs grabar     docs/entrega-final/video <salida> --tramo=<id>
node scripts/video/motor/grabar.cjs montar     docs/entrega-final/video <salida> --tramo=<id> --camaras=<carpeta>
```

- **La demo** corre contra el sitio de `DONATRACK_URL`. Las claves de las cuentas van en variables de
  entorno: nunca se escriben en el guion ni se imprimen.
- **El orden:** los tramos con demo se graban en orden (t04, t05, t07, t08 y t10), porque cada uno usa
  lo que dejó el anterior. Antes de grabar conviene empezar de cero los datos del sitio
  ([05-despliegue-azure.md §6](../05-despliegue-azure.md#6-antes-de-grabar-y-si-algo-se-cae)). Un ensayo
  de la recepción gasta la donación que está en camino.
- **Las cámaras:** son los archivos que baja cada persona del apuntador, con el nombre
  `tramo-<id>-<persona>.webm`. El tramo que no tiene archivo sale mudo.
- **La verificación:** cada frase tiene que dejar a la vista lo que la banda nombra. Una frase que falla
  sale como `FALLA` o `FALLA-ENCUADRE`.

## Versión final

Después de las revisiones, el grupo pidió menos movimiento y un reparto más parejo:

- sin recuadros, sin acercamientos, sin tipeo letra por letra y sin tarjetas que aparecen de a una: las
  láminas se ven enteras y la voz guía;
- en el código se marcan las líneas de las que se habla;
- la banda muestra solo el tema y el nombre de quien habla;
- el reparto es por área de trabajo, con hasta 15 segundos de diferencia entre personas.

## Cómo se revisó

Tres revisiones ciegas el mismo 2026-12-14, cada una con tres revisores (un profesor, alguien de afuera y
un editor de video) que vieron solo los cuadros y el texto. Por lo que encontraron se hizo esto:

- las tarjetas aparecían de a una (la versión final lo quitó);
- los recortes de las láminas muestran las cajas enteras;
- las láminas `despliegue` y `componentes-entrada` muestran Caddy, la máquina virtual de Azure y las dos
  réplicas;
- se sumó la parte de dominio y lógica de negocio (Donaciones e Incentivos) al tramo de código.
