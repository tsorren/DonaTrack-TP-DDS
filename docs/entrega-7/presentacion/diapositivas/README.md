# Fuentes de las diapositivas

Las 21 diapositivas de la defensa, en el formato del tipo de Artifact "Slides" de Claude (versión 5 del índice).
El Artifact publicado es privado de Tade; estas fuentes permiten rehacerlo o editarlo desde otra cuenta.

| Archivo | Qué es |
|---|---|
| `deck.json` | Índice: título, orden, secciones y tipografías (Archivo y DM Sans) |
| `deck.css` | Estilos compartidos con los colores de `cliente-liviano/.../css/tokens.css` |
| `slides/<id>.html` | Una diapositiva por archivo; las notas del orador van en el `<aside>` |
| `armar-vista-previa.py` | Arma `vista-previa.html` a 1280 × 720 para revisarlas o capturarlas (no se commitea) |

## Cosas a saber

- **Logo:** las diapositivas lo piden como `/_blob/ffde2014562a2a85c65d8a3adcf3a213`, el asset del Artifact de Tade. En
  otro Artifact hay que subir `cliente-liviano/src/main/resources/static/img/logo.svg` como asset y reemplazar esa ruta
  en `slides/portada.html` (su `viewBox` es 12,95 × 17: mantener la proporción).
- **Diagramas:** `componentes` y `despliegue` muestran los diagramas UML de
  [`docs/arquitectura/diagramas/sistema/png/`](../../../arquitectura/diagramas/sistema/png/) tal cual, sin resaltados. Los piden
  como `/_blob/2223a01e4671383f2f1799ba3d87fb6b` y `/_blob/b3a4dcd3161c79b098e66883d0a8671c`, los assets del Artifact de Tade. En
  otro Artifact hay que subir `componentes.png` y `despliegue.png` como assets y reemplazar esas rutas. En la sala las etiquetas
  chicas no se leen: si piden detalle, Nico abre el archivo y lo amplía.
- **Línea "Problema:":** las cinco diapositivas de decisión dicen, debajo del título, qué problema resuelve la decisión
  (clase `.problema` de `deck.css`).
- **Capturas que faltan:** son recuadros `[captura: …]` en `swarm-stack`, `tableros-alertas`, `rl-429`, `seguridad` y
  `graphql-pantalla` (lista y comandos en [`../08-capturas-para-nico.md`](../08-capturas-para-nico.md)). Cada captura se sube
  como asset y reemplaza el `<div class="captura">` por un `<img src="/_blob/<id>" alt="…" style="width:…; height:…; object-fit:contain">`.
- **Tono decidido:** títulos descriptivos que dicen qué se hizo, sin frases de marketing.
- **Diseño decidido:** banda superior con bloque y dueño, avance por requisito abajo, decisiones como "elegida contra
  descartada" con una cifra, antes/después en dos columnas, traza como cascada. Las dos de diagramas no llevan el avance
  de abajo, para darle todo el alto al diagrama.
- **Revisión:** texto de 24 px o más en el lienzo de 1920 (las etiquetas de adentro de los dos diagramas son parte de
  la imagen y quedan más chicas) y contraste de 5,8:1 a 13,9:1. El estado de la revisión con `qa-gatekeeper` está en
  [`../README.md`](../README.md).
- **Exportar:** desde el Artifact, Share › Export a PDF (para compartir pantalla) y a .pptx (para editar).
