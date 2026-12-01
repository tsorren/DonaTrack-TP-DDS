#!/usr/bin/env python3
"""Genera componentes.svg: diagrama de componentes UML de DonaTrack con la estética de Lucid.

Fuente: rama ENTREGA_7 (a5d3c9e47). Conexiones tomadas de docker-compose.preprod.yml (variables de
conexión y exportación OTLP), docker-compose.demo.yml (proveedor de logística externo) y del código
de cada servicio (adapters simulados de Notificaciones, planificador simulado de Logística).
Uso: python3 componentes.py   (escribe svg/componentes.svg junto a este archivo)
"""
import os

W, H = 2780, 2080
BW, BH = 340, 120  # tamaño de cada componente

INTERNO, EXTERNO, NAVEGADOR = "#FCD5F3", "#B5F3EC", "#FFF4A3"
POSTGRES, MONGO, RABBIT, MINIO, REDIS, OBS = "#DC8BFA", "#F08BE0", "#6DB1FF", "#C3F5C5", "#FFC9A8", "#E3E5E8"
N8N = "#D7DBFF"  # infraestructura propia del stack (automatización)
L_HTTP, L_SQL, L_AMQP, L_S3, L_NEGRO, L_OTLP = "#F58BE0", "#B63BE8", "#6DB1FF", "#5CC466", "#111111", "#8A8F98"

# id: (x, y, color, [líneas de texto])
C = {
    "nav":   (60,   900, NAVEGADOR, ["Navegador Web"]),
    "cli":   (480,  900, INTERNO,   ["Servicio de Vistas", "(Cliente Liviano)"]),
    "auth":  (600,  1200, INTERNO,  ["Servicio de Autenticación", "(Keycloak + SPI)"]),
    "gw":    (940,  900, INTERNO,   ["API Gateway"]),
    "redis": (1030, 1200, REDIS,    ["Rate limiting", "(Redis)"]),
    "noti":  (1520, 330, INTERNO,   ["Servicio de", "Notificaciones"]),
    "dona":  (1520, 620, INTERNO,   ["Servicio de", "Donaciones"]),
    "prov":  (1520, 850, EXTERNO,   ["Proveedor de", "Logística Externo"]),
    "logi":  (1520, 1090, INTERNO,  ["Servicio de", "Logística"]),
    "ince":  (1520, 1500, INTERNO,  ["Servicio de", "Incentivos"]),
    "n8n":   (1520, 1740, N8N,      ["N8N", "(automatización)"]),
    "red":   (1960, 1740, EXTERNO,  ["Red Social", "(simulada: httpbin.org)"]),
    "pg":    (2370, 300, POSTGRES,  ["Base de Datos", "(PostgreSQL)"]),
    "mongo": (2370, 600, MONGO,     ["Base de Datos", "(MongoDB)"]),
    "mq":    (2370, 900, RABBIT,    ["Message Broker", "(RabbitMQ)"]),
    "minio": (2370, 1200, MINIO,    ["Almacenamiento de", "Archivos (MinIO)"]),
    "obs":   (2370, 1500, OBS,      ["Observabilidad", "(Grafana otel-lgtm)"]),
}

# Subcomponentes dibujados dentro de un componente: id -> (ancho, [líneas])
SUB = {
    "noti": (126, ["ADAPTERS", "simulados: SMS,", "WhatsApp, Correo"]),
    "dona": (126, ["BROKER", "integración", "logística"]),
    "logi": (126, ["PLANIFICADOR", "de rutas", "(simulado)"]),
}

out = []


def lado(cid, lado_, t=0.5):
    x, y, _, _ = C[cid]
    return {
        "L": (x, y + BH * t), "R": (x + BW, y + BH * t),
        "T": (x + BW * t, y), "B": (x + BW * t, y + BH),
    }[lado_]


def trazo(d, color, ancho=3.2, dash=None):
    extra = f' stroke-dasharray="{dash}"' if dash else ""
    out.append(f'<path d="{d}" fill="none" stroke="{color}" stroke-width="{ancho}" stroke-linecap="round" stroke-linejoin="round"{extra}/>')


def curva(p1, p2, color, horizontal=True, ancho=3.2, k=0.5, dash=None):
    (x1, y1), (x2, y2) = p1, p2
    if horizontal:
        dx = (x2 - x1) * k
        d = f"M{x1},{y1} C{x1 + dx},{y1} {x2 - dx},{y2} {x2},{y2}"
    else:
        dy = (y2 - y1) * k
        d = f"M{x1},{y1} C{x1},{y1 + dy} {x2},{y2 - dy} {x2},{y2}"
    trazo(d, color, ancho, dash)


def lollipop(p, color, direccion):
    """Interfaz provista (círculo) + requerida (media luna) en el punto p; direccion = lado del que llega la línea."""
    x, y = p
    r, R = 11, 17
    out.append(f'<circle cx="{x}" cy="{y}" r="{r}" fill="#fff" stroke="{color}" stroke-width="3"/>')
    arcos = {
        "L": f"M{x},{y - R} A{R},{R} 0 0 0 {x},{y + R}",
        "R": f"M{x},{y - R} A{R},{R} 0 0 1 {x},{y + R}",
        "T": f"M{x - R},{y} A{R},{R} 0 0 1 {x + R},{y}",
        "B": f"M{x - R},{y} A{R},{R} 0 0 0 {x + R},{y}",
    }
    out.append(f'<path d="{arcos[direccion]}" fill="none" stroke="{color}" stroke-width="3"/>')


def etiqueta(x, y, texto, ancla="middle"):
    out.append(f'<text x="{x}" y="{y}" class="lbl" text-anchor="{ancla}">{texto}</text>')


def interfaz(destino, ld, td, sep, color):
    """Dibuja el tramo componente–lollipop y devuelve el punto del lollipop."""
    px, py = lado(destino, ld, td)
    off = {"L": (-sep, 0), "R": (sep, 0), "T": (0, -sep), "B": (0, sep)}[ld]
    lp = (px + off[0], py + off[1])
    out.append(f'<line x1="{lp[0]}" y1="{lp[1]}" x2="{px}" y2="{py}" stroke="{color}" stroke-width="3.2"/>')
    return lp


def conectar(origen, destino, color, lo="R", ld="L", to=0.5, td=0.5, texto=None, sep=46, dt=(0, -14),
             modo=None, ancla="middle", ancho=3.2, dash=None):
    """Línea desde `origen` hasta la interfaz (lollipop) que expone `destino`."""
    p1 = lado(origen, lo, to)
    lp = interfaz(destino, ld, td, sep, color)
    if modo == "VH":  # sale vertical y llega horizontal
        trazo(f"M{p1[0]},{p1[1]} C{p1[0]},{lp[1]} {p1[0]},{lp[1]} {lp[0]},{lp[1]}", color, ancho, dash)
    else:
        curva(p1, lp, color, lo in "LR" and ld in "LR", ancho, dash=dash)
    lollipop(lp, color, ld)
    if texto:
        etiqueta(lp[0] + dt[0], lp[1] + dt[1] - 12, texto, ancla)


def componente(cid):
    x, y, color, lineas = C[cid]
    out.append(f'<rect x="{x}" y="{y}" width="{BW}" height="{BH}" rx="4" fill="{color}" stroke="#111" stroke-width="2.4"/>')
    for ty in (y + 22, y + BH - 38):  # ícono de componente UML
        out.append(f'<rect x="{x - 12}" y="{ty}" width="24" height="14" rx="4" fill="{color}" stroke="#111" stroke-width="2.2"/>')
    y0 = y + BH / 2 - (len(lineas) - 1) * 13 + 7
    corrimiento = 76 if cid in SUB else 6
    for i, linea in enumerate(lineas):
        out.append(f'<text x="{x + BW / 2 + corrimiento}" y="{y0 + i * 27}" class="comp" text-anchor="middle">{linea}</text>')
    if cid in SUB:  # subcomponente interno
        ancho, textos = SUB[cid]
        sx, sy = x + 24, y + 30
        out.append(f'<rect x="{sx}" y="{sy}" width="{ancho}" height="60" rx="4" fill="#fff" stroke="#111" stroke-width="2"/>')
        for ty in (sy + 10, sy + 36):
            out.append(f'<rect x="{sx - 8}" y="{ty}" width="16" height="9" rx="3" fill="#fff" stroke="#111" stroke-width="1.8"/>')
        for i, t in enumerate(textos):
            out.append(f'<text x="{sx + ancho / 2 + 4}" y="{sy + 22 + i * 14}" class="mini" text-anchor="middle">{t}</text>')


# ---------------------------------------------------------------- conexiones
# Navegación y seguridad (negro)
conectar("nav", "cli", L_NEGRO, texto="HTTPS vía túnel", dt=(0, -63))
conectar("nav", "auth", L_NEGRO, lo="B", ld="L", modo="VH", texto="HTTPS vía túnel (login OIDC)", dt=(-150, 44))
conectar("cli", "gw", L_NEGRO, sep=75, texto="HTTP", dt=(0, 52))
conectar("cli", "auth", L_NEGRO, lo="B", ld="T", to=0.5, td=0.147, texto="OIDC", dt=(64, 18))
conectar("gw", "redis", L_NEGRO, lo="B", ld="T", to=0.65, td=0.385, texto="RESP", dt=(60, 18))
conectar("gw", "auth", L_NEGRO, lo="B", ld="R", to=0.12, sep=40, modo="VH", texto="JWKS", dt=(8, 46))

# Gateway -> servicios (rosa)
for destino, texto in (("noti", "HTTP/REST"), ("dona", "HTTP/REST · GraphQL"), ("logi", "HTTP/REST"), ("ince", "HTTP/REST")):
    conectar("gw", destino, L_HTTP, texto=texto, sep=60, dt=(-24, -6), ancla="end")

# Proveedor de logística externo: adapter HTTP real, proveedor levantado solo en la demo (punteado)
conectar("dona", "prov", L_NEGRO, lo="B", ld="T", texto="HTTP · POST /api/entregas",
         dt=(30, 8), ancla="start", dash="9 7")
etiqueta(C["prov"][0] + BW / 2 + 30, C["prov"][1] - 46 + 18, "opcional (solo demo)", "start")

# Planificador simulado dentro de Logística: responde con un callback HTTP al propio servicio
lx, ly = C["logi"][0], C["logi"][1] + BH
trazo(f"M{lx + 60},{ly} C{lx + 60},{ly + 70} {lx + 170},{ly + 70} {lx + 170},{ly}", L_NEGRO)
out.append(f'<path d="M{lx + 162},{ly + 14} L{lx + 170},{ly} L{lx + 178},{ly + 14}" fill="none" stroke="{L_NEGRO}" stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>')
etiqueta(lx + 190, ly + 44, "HTTP · callback a sí misma", "start")
etiqueta(lx + 190, ly + 66, "POST /api/logistica/callback/rutas", "start")

# Automatización
conectar("ince", "n8n", L_NEGRO, lo="B", ld="T", texto="HTTP (webhooks)", dt=(110, 18))
conectar("n8n", "red", L_NEGRO, sep=50, texto="HTTPS (httpbin.org)", dt=(60, -63))

# Persistencia relacional (violeta)
for origen, t in (("noti", 0.2), ("dona", 0.2), ("ince", 0.2)):
    conectar(origen, "pg", L_SQL, to=t, sep=60)
etiqueta(2310, 410, "TCP/IP (JDBC)", "end")
conectar("logi", "mongo", L_SQL, to=0.2, sep=60)
etiqueta(2310, 710, "TCP/IP", "end")

# Mensajería (celeste)
for origen in ("noti", "dona", "logi", "ince"):
    conectar(origen, "mq", L_AMQP, to=0.5, sep=60)
etiqueta(2310, 1010, "AMQP", "end")

# Archivos (verde)
for origen in ("dona", "logi", "ince"):
    conectar(origen, "minio", L_S3, to=0.8, sep=60)
etiqueta(2310, 1310, "HTTP (S3)", "end")

# Observabilidad (gris): los seis módulos propios exportan por OTLP/HTTP a otel-lgtm
for origen in ("noti", "dona", "logi", "ince"):
    conectar(origen, "obs", L_OTLP, to=0.95, sep=60, ancho=2)
etiqueta(2310, 1610, "OTLP/HTTP :4318", "end")
etiqueta(2310, 1632, "(métricas, trazas, logs)", "end")
# Gateway y cliente liviano: un bus por debajo de la lámina hasta una segunda toma de la misma interfaz
bx, by = lado("obs", "B", 0.5)
lp = interfaz("obs", "B", 0.5, 46, L_OTLP)
gx, gy = lado("gw", "R", 0.97)
cx, cy = lado("cli", "B", 0.08)
r = 18
trazo(f"M{gx},{gy} H{1410 - r} Q1410,{gy} 1410,{gy + r} V{1950 - r} Q1410,1950 {1410 + r},1950 "
      f"H{lp[0] - r} Q{lp[0]},1950 {lp[0]},{1950 - r} V{lp[1]}", L_OTLP, 2)
trazo(f"M{cx},{cy} V{1968 - r} Q{cx},1968 {cx + r},1968 H{lp[0] + 12 - r} Q{lp[0] + 12},1968 {lp[0] + 12},{1968 - r} V{lp[1] + 14}", L_OTLP, 2)
lollipop(lp, L_OTLP, "B")
etiqueta(1900, 1936, "OTLP/HTTP :4318 — API Gateway (métricas, trazas, logs) y Cliente Liviano (métricas)", "middle")

# ---------------------------------------------------------------- componentes
for cid in C:
    componente(cid)

# ---------------------------------------------------------------- leyenda
leyenda = [("EXTERNO", EXTERNO), ("INTERNO", INTERNO), ("INFRAESTRUCTURA", "url(#infra)"), ("AUTOMATIZACIÓN", "#D7DBFF")]
for i, (t, color) in enumerate(leyenda):
    y = 40 + i * 86
    out.append(f'<rect x="60" y="{y + 150}" width="330" height="66" rx="4" fill="{color}" stroke="#111" stroke-width="2"/>')
    out.append(f'<text x="225" y="{y + 191}" class="comp" text-anchor="middle">{t}</text>')
out.append('<line x1="60" y1="556" x2="150" y2="556" stroke="#111" stroke-width="3.2" stroke-dasharray="9 7"/>')
out.append('<text x="164" y="562" class="lbl">opcional: solo en la demo</text>')

NOTAS = [
    "Los envíos de SMS, WhatsApp y correo son adapters simulados dentro de Notificaciones (sin llamadas de red). "
    "El planificador de rutas es un simulador dentro de Logística.",
    "Keycloak y el Cliente Liviano también persisten en PostgreSQL (bases propias) y Keycloak publica sus correos por AMQP; "
    "se omiten esas líneas para no cruzar la lámina.",
    "Con donatrack.seguridad.habilitada=true (por defecto en Swarm) el gateway y los cuatro servicios validan el JWT "
    "contra el JWKS de Keycloak; solo se dibuja la línea del gateway.",
]
notas_svg = "\n".join(
    f'<text x="60" y="{H - 78 + i * 24}" class="nota">{t}</text>' for i, t in enumerate(NOTAS)
)

svg = f'''<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {W} {H}" width="{W}" height="{H}">
<defs>
  <linearGradient id="infra" x1="0" x2="1" y1="0" y2="0">
    <stop offset="0" stop-color="{NAVEGADOR}"/><stop offset="0.35" stop-color="{MINIO}"/>
    <stop offset="0.7" stop-color="{RABBIT}"/><stop offset="1" stop-color="{POSTGRES}"/>
  </linearGradient>
  <style>
    text {{ font-family: Inter, "Helvetica Neue", Arial, sans-serif; fill: #000; }}
    .titulo {{ font-size: 78px; font-weight: 800; }}
    .comp {{ font-size: 21px; font-weight: 700; }}
    .lbl {{ font-size: 17px; font-weight: 700; }}
    .mini {{ font-size: 11px; font-weight: 700; }}
    .nota {{ font-size: 17px; font-weight: 500; fill: #444; }}
  </style>
</defs>
<rect x="3" y="3" width="{W - 6}" height="{H - 6}" fill="#fff" stroke="#000" stroke-width="5"/>
<text x="26" y="92" class="titulo">Diagrama de Componentes</text>
{notas_svg}
{chr(10).join(out)}
</svg>
'''

aqui = os.path.dirname(os.path.abspath(__file__))
os.makedirs(os.path.join(aqui, "svg"), exist_ok=True)
destino = os.path.join(aqui, "svg", "componentes.svg")
with open(destino, "w", encoding="utf-8") as f:
    f.write(svg)
print("escrito", destino)
