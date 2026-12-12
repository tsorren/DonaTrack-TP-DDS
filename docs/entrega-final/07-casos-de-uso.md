# Modelo de casos de uso

> **Estado:** hecho el 2026-12-12. Reemplaza al diagrama de la entrega 1
> ([PDF](../entregas/1/diagramas/Diagrama%20de%20Casos%20de%20Uso.pdf)), que tenía dos actores y ocho casos.

Son dos diagramas: uno para el visitante, el usuario con cuenta y el donante, y otro para la organización
y la administración. Cada caso sale de un requerimiento de la
[tabla por actor](../requerimientos/requerimientos-e6.md#61-requerimientos-funcionales-de-pantalla-documented)
o de una pantalla del [mapa del sitio](../interfaz/mapa-del-sitio.md#pantallas). Los 22 requerimientos de
esa tabla tienen un caso.

## Actores

| Actor | Quién es | Rol en el sistema |
|---|---|---|
| Visitante | Cualquiera que entra al sitio sin cuenta | Ninguno |
| Usuario con cuenta | Lo que tienen en común el donante, la organización y el administrador | Cualquiera de los tres |
| Donante | Persona o empresa que dona | `DONANTE` |
| Organización | Entidad que recibe donaciones, ya aprobada | `ENTIDAD` |
| Administrador | Personal de DonaTrack | `ADMIN` |

## Visitante y donante

![Casos de uso del visitante, el usuario con cuenta y el donante](laminas/casos-de-uso-1.png)

| Caso de uso | Actor | Requerimiento | Pantalla | Prueba |
|---|---|---|---|---|
| Ver las entregas realizadas y su mapa | Visitante | RF-01, RF-02 | Donaciones realizadas, Mapa de entregadas | CP-01 |
| Ver organizaciones y sus necesidades | Visitante | RF-22 | Organizaciones y necesidades | CP-01 |
| Registrarse como donante | Visitante | RF-03 | Registro de donante | CP-02 |
| Pedir el alta de una organización | Visitante | RF-03 | Registro de organización | — |
| Enviar un mensaje de contacto | Visitante | HB-21 | Contacto | CP-15 |
| Iniciar sesión | Usuario con cuenta | RF-04 | Iniciar sesión | CP-03, en parte |
| Recuperar la contraseña | Usuario con cuenta | RF-AUTH-13 | Recuperar contraseña | CA-06 |
| Leer sus notificaciones | Usuario con cuenta | RF-08, RF-13 | Notificaciones | CP-14 |
| Editar su perfil | Usuario con cuenta | — | Mi perfil | — |
| Consultar sus donaciones | Donante | RF-05 | Mis donaciones | CP-04 |
| Recorrer las organizaciones | Donante | RF-06 | Organizaciones | — |
| Ver sus misiones e insignias | Donante | RF-07 | Misiones e insignias | CP-04 |
| Seguir sus entregas | Donante | RF-09 | Seguir entregas | CP-05 |

«Recuperar la contraseña» extiende a «Iniciar sesión»: se llega desde esa pantalla. Las misiones son
solo para el donante que es una persona; una empresa no las ve.

## Organización y administración

![Casos de uso de la organización y el administrador](laminas/casos-de-uso-2.png)

| Caso de uso | Actor | Requerimiento | Pantalla | Prueba |
|---|---|---|---|---|
| Publicar una necesidad | Organización | RF-10 | Necesidades | CP-11 |
| Ver las donaciones recibidas | Organización | RF-11 | Donaciones recibidas | — |
| Seguir las entregas que va a recibir | Organización | RF-14 | Seguir entregas | CP-13, en parte |
| Confirmar la recepción con fotos | Organización | RF-12 | Confirmar recepción | CP-12 |
| Registrar donantes y organizaciones | Administrador | RF-15 | Donantes, Organizaciones | — |
| Importar donantes desde un archivo | Administrador | RF-20 | Importar CSV, Importaciones | CP-09 |
| Aprobar solicitudes de organizaciones | Administrador | RF-21 | Aprobar organizaciones | CP-08 |
| Registrar donaciones | Administrador | RF-15 | Registrar donación | CP-06 |
| Marcar donaciones vencidas | Administrador | RF-16 | Detalle y vencimiento | — |
| Aprobar propuestas de asignación | Administrador | RF-17 | Asignaciones | CP-07 |
| Administrar camiones | Administrador | RF-18 | Camiones | CP-10 |
| Ver el ranking mensual | Administrador | RF-19 | Ranking | — |
| Dar de alta administradores y ver su actividad | Administrador | RF-AUTH-07 | Administradores, Actividad | — |

Las pruebas `CP` y `CA` son las de [04-casos-de-prueba.md](04-casos-de-prueba.md). Un guion en esa
columna quiere decir que el caso no tiene una prueba preparada para el video. CP-03 inicia sesión para probar
que una cuenta de donante no entra a la administración. CP-13 abre una entrega que no se
pudo hacer: el mapa de las entregas en camino de la organización no tiene prueba.

## Qué cambió desde la entrega 1

- **Actores:** había dos, Administrador y Entidad Beneficiaria. Se sumaron el visitante y el donante, y
  la entidad pasó a llamarse organización.
- **Altas:** el donante y la organización ahora se registran solos. La organización queda pendiente
  hasta que un administrador la aprueba. El administrador sigue pudiendo cargarlos.
- **Fotos:** «Cargar foto» era parte de registrar la donación. Hoy, además, la organización sube fotos
  al confirmar que recibió.
- **Correo:** «Enviar correo» era un caso. Hoy los avisos llegan a una bandeja dentro del sitio y el
  correo es uno de los medios por los que sale un aviso.
- **Importación:** «Actualizar donante» colgaba de «Importar donantes». Hoy cada usuario edita su perfil.

## Qué queda afuera

Los diagramas muestran lo que hace una persona en el sitio. No muestran lo que el sistema hace solo:

- La planificación de las entregas, todas las madrugadas.
- El cálculo del ranking, el último día de cada mes.
- El envío de avisos cuando cambia el estado de una donación.
- Los cambios de estado de una entrega en camino, que llegan por la API de Logística: el mapa del
  sitio no tiene una pantalla para eso.

## Cómo se hicieron

Con el mismo generador de las [láminas del video](06-guion-video.md#láminas): las posiciones se escriben
a mano y un programa revisa que ninguna línea cruce un caso y que cada texto entre en su elipse. Otro
compara los casos con la tabla de requerimientos: `22 de 22 requerimientos con caso de uso`. El
generador no está en el repositorio. De cada lámina hay un PNG y un SVG en [`laminas/`](laminas/); estas
dos no tienen versión editable en draw.io.
