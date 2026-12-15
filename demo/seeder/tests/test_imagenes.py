"""Las fotos de recepción: la de la carpeta de la subcategoría, o el dibujo si no hay."""

import io
import tempfile
import unittest
from pathlib import Path

from PIL import Image

from seeder import catalogo, imagenes


class ImagenesTest(unittest.TestCase):
    def test_la_carpeta_es_el_nombre_sin_tildes_ni_espacios(self):
        self.assertEqual("cuadernos-y-papeleria", imagenes.carpeta_de("Cuadernos y papelería"))
        self.assertEqual("no-perecederos", imagenes.carpeta_de("No Perecederos"))

    def test_cada_carpeta_de_fotos_es_de_una_subcategoria_del_catalogo(self):
        esperadas = {imagenes.carpeta_de(s) for s in catalogo.todas_las_subcategorias()}
        carpetas = {c.name for c in imagenes.CARPETA_DE_FOTOS.iterdir()
                    if c.is_dir() and not c.name.startswith(".")}
        self.assertEqual(set(), carpetas - esperadas)

    def test_la_foto_de_la_carpeta_sale_recortada_a_960_por_720(self):
        with tempfile.TemporaryDirectory() as raiz:
            carpeta = Path(raiz) / "frutas"
            carpeta.mkdir()
            Image.new("RGB", (1600, 900), (200, 30, 30)).save(carpeta / "1.jpg")
            Image.new("RGB", (800, 1000), (30, 200, 30)).save(carpeta / "2.png")

            for semilla in (0, 1):
                contenido = imagenes.foto_generada("Frutas", semilla, Path(raiz))
                with Image.open(io.BytesIO(contenido)) as foto:
                    self.assertEqual((imagenes.ANCHO, imagenes.ALTO), foto.size)
                    self.assertEqual("JPEG", foto.format)
            self.assertEqual(imagenes.foto_generada("Frutas", 0, Path(raiz)),
                             imagenes.foto_generada("Frutas", 2, Path(raiz)))

    def test_sin_carpeta_o_sin_fotos_no_hay_foto_y_sale_el_dibujo(self):
        with tempfile.TemporaryDirectory() as raiz:
            (Path(raiz) / "toallas").mkdir()
            self.assertIsNone(imagenes.foto_generada("Toallas", 0, Path(raiz)))
            self.assertIsNone(imagenes.foto_generada("Frutas", 0, Path(raiz)))
        with Image.open(io.BytesIO(imagenes._dibujo(7, "Frutas", "01/12/2026 10:00"))) as dibujo:
            self.assertEqual((imagenes.ANCHO, imagenes.ALTO), dibujo.size)


if __name__ == "__main__":
    unittest.main()
