# Traspaso: lo que falta, para seguir en la máquina de Nico

Estado al 03/12/2026, noche. Este archivo alcanza para retomar en una sesión nueva de Claude Code en otra máquina y
otra cuenta: no depende de memorias ni de archivos locales de Tade.

## Hecho

- Resumen, mapa de aportes, reparto a 45 min, guiones, límites conocidos, hojas de repaso y guía del ensayo (archivos
  01 a 07 de esta carpeta), revisados con `qa-gatekeeper` (PASS en la ronda 2).
- 19 diapositivas: fuentes en [`diapositivas/`](diapositivas/README.md); el Artifact publicado es privado de Tade.
- Lista de capturas con comandos ([`08-capturas-para-nico.md`](08-capturas-para-nico.md)) y guía del video
  ([`09-video-de-respaldo.md`](09-video-de-respaldo.md)).

## Falta, en este orden

1. **Levantar el stack** en la máquina de Nico (la de la demo) y cargar datos de demo con el seeder.
2. **Sacar las 6 capturas** de `08-capturas-para-nico.md`.
3. **Cargar las capturas en las diapositivas.** Tade le comparte a Nico su Artifact con permiso de edición, y Nico elige:
   - actualizar ese mismo Artifact (pedirle a Tade el enlace y leerlo antes de publicar);
   - o crear uno propio de tipo Slides desde [`diapositivas/`](diapositivas/README.md), en su cuenta.
   Si crea uno propio, avisar al grupo cuál es el que se proyecta en la defensa, y llevar a `diapositivas/` los cambios
   que haga, para que las fuentes del repo sigan siendo las de la versión final.
4. **Exportar** a PDF y a .pptx (Share › Export) y pasarlos al grupo.
5. **Grabar el video de respaldo** según `09-video-de-respaldo.md`.

## Decisiones tomadas (no volver a preguntarlas)

- 45 min con la demo repartida por bloque: Nico maneja la demo y cada dueño narra su parte.
- Tono descriptivo en las diapositivas, sin marketing; diseño de [`diapositivas/README.md`](diapositivas/README.md).
- Las tareas que escribió el workflow de agentes las defiende el dueño del plan, diciendo que las revisó.
- No se menciona el visto final de Anush ni la respuesta de la cátedra.
- Con la máquina justa: una réplica por servicio y el gateway con dos; las dos réplicas completas van en el video.

## Lo que se aprendió el 03/12 en la máquina de Tade (8 CPU, 7,7 GB)

- El stack tardó unos 25 min en converger (Postgres en frío y Grafana).
- Bajo carga no se sostuvo, ni con dos réplicas ni con una: no mezclar la ráfaga con el caos, y bajar n8n si hace falta.
- Grafana puede necesitar más margen de arranque: `docker service update --health-start-period 900s --health-retries 60 donatrack_otel-lgtm`.
- `probar-rate-limit.sh` no sirve con la validación de tokens encendida (recibe 401): usar la ráfaga con curl de `08`.
- La ráfaga tiene que ir en paralelo; secuencial tarda más de un minuto y el cupo se recarga.

## Reglas

- Playwright se instala en una carpeta fuera del repo, con OK de quien maneja la sesión.
- Sin datos personales reales ni secretos en el repo; el video y las capturas en crudo no se commitean.
- Cambios en el repo: rama `E7_*` desde `ENTREGA_7` y PR contra `ENTREGA_7`.

## Para pegar en la sesión nueva

> Leé `docs/entrega-7/presentacion/10-traspaso-a-nico.md` en `ENTREGA_7` (o en la rama `E7_presentacion_defensa` si el
> PR 1030 no está mergeado) y seguí la lista "Falta" en orden. Las decisiones de ese archivo ya están tomadas: no las
> vuelvas a preguntar. Antes de instalar Playwright, pedime OK. Mandame cada captura y el video apenas estén.
