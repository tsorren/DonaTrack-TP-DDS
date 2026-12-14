"""Arma vista-previa.html con las 21 diapositivas a 1280 x 720, para revisarlas o capturarlas.

Uso, desde esta carpeta:  python armar-vista-previa.py
Captura de todas (Edge sin interfaz; si sale vacía, repetir con otro --user-data-dir):
  msedge --headless=new --disable-gpu --hide-scrollbars --user-data-dir=<carpeta temporal> \
         --window-size=1280,15400 --virtual-time-budget=8000 --screenshot=todas.png file:///<ruta>/vista-previa.html
Cada diapositiva ocupa 720 px más 12 de separación: ffmpeg -i todas.png -vf "crop=1280:720:0:<n*732>" sNN.png
"""
import json
import sys
from pathlib import Path

sys.stdout.reconfigure(encoding="utf-8", newline="\n")
AQUI = Path(__file__).parent
DIAGRAMAS = "../../../arquitectura/diagramas/sistema/png/"
EN_REPO = {  # asset del Artifact -> archivo del repo
    "/_blob/ffde2014562a2a85c65d8a3adcf3a213": "../../../../cliente-liviano/src/main/resources/static/img/logo.svg",
    "/_blob/2223a01e4671383f2f1799ba3d87fb6b": DIAGRAMAS + "componentes.png",
    "/_blob/b3a4dcd3161c79b098e66883d0a8671c": DIAGRAMAS + "despliegue.png",
}

indice = json.loads((AQUI / "deck.json").read_text(encoding="utf-8"))
css = (AQUI / "deck.css").read_text(encoding="utf-8")
partes = [
    '<!doctype html><meta charset="utf-8">'
    '<link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Archivo:wght@400..700'
    '&family=DM+Sans:wght@400;500;700&display=swap">'
    "<style>*{margin:0;box-sizing:content-box} body{background:#888}"
    " .w{width:1280px;height:720px;overflow:hidden;margin:0 0 12px}"
    " .w>section{position:relative;width:1920px;height:1080px;transform:scale(.6667);"
    "transform-origin:0 0;overflow:hidden} aside{display:none} " + css + "</style>"
]
for ident in indice["order"]:
    html = (AQUI / "slides" / f"{ident}.html").read_text(encoding="utf-8")
    for asset, archivo in EN_REPO.items():
        html = html.replace(asset, archivo)
    partes.append(f'<div class="w">{html}</div>')
(AQUI / "vista-previa.html").write_text("\n".join(partes), encoding="utf-8")
print("vista-previa.html armada con", len(indice["order"]), "diapositivas")
