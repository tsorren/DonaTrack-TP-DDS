# Video de la entrega final

> **Estado:** 2026-12-14. Las imágenes de los diez tramos están grabadas, sin voz todavía. Faltan las voces
> y las cámaras del grupo, y el montaje final. Reemplaza al [guion anterior](../06-guion-video.md) y a la
> [grabación en la Mac de Nico](../12-grabacion.md).

El video dura unos 26 minutos y tiene tres partes: diseño, demo y código. Sigue una donación de punta a
punta. La pantalla tiene los tiempos fijos y cada persona lee su parte encima, desde un apuntador en el
navegador que graba su voz y su cámara. El apuntador está publicado en un repositorio aparte, fuera de
DonaTrack.

## Qué hay en esta carpeta

| Archivo | Qué es |
|---|---|
| `guion.json` | Los diez tramos y sus escenas. Cada frase tiene un texto corto para la banda (`texto`) y lo que dice la persona (`dice`). |
| `guion.md` | El guion para leer: lo genera `validar`. |
| `escenas.cjs` | Qué hace la cámara en cada frase de las escenas del sitio (clics, texto que escribe, qué resalta). |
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
- **El orden:** los tramos de la demo se graban en orden (Sofi, Belén, Martín, Anush), porque cada uno usa
  lo que dejó el anterior. Antes de grabar conviene empezar de cero los datos del sitio
  ([05-despliegue-azure.md §6](../05-despliegue-azure.md#6-antes-de-grabar-y-si-algo-se-cae)). Un ensayo
  de la recepción gasta la donación que está en camino.
- **Las cámaras:** son los archivos que baja cada persona del apuntador, con el nombre
  `tramo-<id>-<persona>.webm`. El tramo que no tiene archivo sale mudo.
- **La verificación:** cada frase tiene que dejar a la vista lo que la banda nombra. Una frase que falla
  sale como `FALLA` o `FALLA-ENCUADRE`.

## Cómo se revisó

Tres revisiones ciegas el mismo 2026-12-14, cada una con tres revisores (un profesor, alguien de afuera y
un editor de video) que vieron solo los cuadros y el texto. Por lo que encontraron se hizo esto:

- las tarjetas aparecen de a una;
- los recortes de las láminas muestran las cajas enteras;
- las láminas `despliegue` y `componentes-entrada` muestran Caddy, la máquina virtual de Azure y las dos
  réplicas;
- se sumó la parte de dominio y lógica de negocio (Donaciones e Incentivos) al tramo de código.
