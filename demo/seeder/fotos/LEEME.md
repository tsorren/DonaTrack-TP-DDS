# Fotos de recepción de la demo

> **Pendiente (2026-12-11):** el seeder todavía no usa esta carpeta; sigue dibujando las cajas de
> `seeder/imagenes.py`. Queda en pausa hasta decidir cómo se leen las fotos de recepción desde el
> navegador (hoy Logística pide sesión para servirlas).

La idea: que el seeder use estas fotos como «foto de recepción» de cada entrega confirmada. Son
imágenes generadas, sin personas reales. Si una subcategoría no tiene fotos, el seeder dibuja las
cajas de siempre.

## Dónde va cada una

Una carpeta por subcategoría, con el nombre de la tabla de abajo, y adentro los JPG con cualquier
nombre (`1.jpg`, `2.jpg`, …). Con 3 por subcategoría (54 en total) ya no se nota la repetición.

```text
demo/seeder/fotos/
  no-perecederos/1.jpg 2.jpg 3.jpg
  frutas/…
```

## Formato

- Apaisada, 4:3, de 960 × 720 o más (el tamaño de las fotos que dibuja el seeder).
- JPG.
- Sin caras ni personas reconocibles, sin marcas ni logos legibles, sin texto.

## Prompt base

Se usa igual en todas; solo cambia `[QUÉ SE VE]`.

```text
Foto realista tomada con un celular, apaisada 4:3, dentro del salón de una organización comunitaria
de barrio en Argentina (comedor, club, escuela o parroquia): paredes pintadas, piso de baldosas o
cemento, luz natural de una ventana, algo de desorden cotidiano. En primer plano, recién
entregado y apoyado sobre una mesa o en el piso: [QUÉ SE VE]. Encuadre a la altura de los ojos,
el objeto ocupa el centro. Sin personas ni caras; como mucho, manos o brazos fuera de foco en un
borde. Sin logos, marcas ni texto legible. Colores naturales, sin filtros, aspecto de foto
documental, no publicitaria.
```

Para que las tres de una misma subcategoría no salgan iguales, sumá al final una variación:
«sobre una mesa de madera», «en el piso junto a la puerta», «en un depósito con estantes
metálicos», «en un aula», «en una cocina grande».

## Qué se ve, por subcategoría

| Carpeta | Categoría | `[QUÉ SE VE]` |
|---|---|---|
| `no-perecederos` | Alimentos | cajas de cartón abiertas con paquetes de arroz, fideos, harina, latas y botellas de aceite |
| `frutas` | Alimentos | cajones de madera y de plástico con manzanas, bananas y naranjas |
| `ropa-de-invierno` | Ropa | bolsas grandes y una caja con camperas, buzos y pantalones doblados |
| `ropa-de-verano` | Ropa | pilas de remeras, shorts y mallas dobladas sobre una mesa, junto a bolsas abiertas |
| `muebles-escolares` | Muebles | bancos y sillas escolares apilados y un pizarrón apoyado contra la pared |
| `muebles-de-oficina` | Muebles | un escritorio y dos sillas de oficina recién descargados, con el embalaje a medio sacar |
| `mesa-de-luz` | Muebles | dos mesas de luz de madera, una con el cajón entreabierto |
| `velador` | Muebles | varios veladores con pantalla sobre una mesa, algunos todavía en su caja |
| `higiene-personal` | Higiene | cajas abiertas con jabones, champú, pasta dental, cepillos y pañales |
| `limpieza-del-hogar` | Higiene | bidones de lavandina, botellas de detergente y desinfectante, trapos y escobas |
| `cuadernos-y-papeleria` | Útiles escolares | pilas de cuadernos, resmas de papel y cajas de lápices |
| `mochilas-y-cartucheras` | Útiles escolares | mochilas escolares de colores y cartucheras alineadas sobre una mesa |
| `juegos-de-mesa` | Juguetes | cajas de juegos de mesa y rompecabezas apiladas |
| `peluches-y-pelotas` | Juguetes | una caja grande con peluches y una red con pelotas de fútbol |
| `ropa-de-cama` | Blanquería | frazadas, acolchados y juegos de sábanas doblados en pilas |
| `toallas` | Blanquería | pilas de toallas y toallones doblados, de varios colores |
| `cocina` | Electrodomésticos | una heladera, un microondas y un anafe, en sus cajas o recién desembalados |
| `calefaccion` | Electrodomésticos | estufas y caloventores, algunos en su caja |
