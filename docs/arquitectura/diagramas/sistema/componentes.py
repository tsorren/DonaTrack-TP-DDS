#!/usr/bin/env python3
"""Genera componentes.svg: diagrama de componentes UML de DonaTrack con la estética de Lucid.

Fuente: rama ENTREGA_7 (a5d3c9e47). Conexiones tomadas de docker-compose.preprod.yml (variables de
conexión y exportación OTLP), docker-compose.demo.yml (proveedor de logística externo) y del código
de cada servicio (adapters simulados de Notificaciones, planificador simulado de Logística).

Los cuatro servicios de negocio van dentro de un componente compuesto. Cada protocolo hacia la
infraestructura sale por un único puerto del compuesto, así que cada interfaz se dibuja una sola vez;
qué servicio usa cada puerto lo dice la nota UML anclada al compuesto.
Uso: python3 componentes.py   (escribe svg/componentes.svg junto a este archivo)
"""
import os

W, H = 2780, 1900
BW, BH = 340, 120  # tamaño de cada componente
PS = 22  # lado de un puerto

INTERNO, EXTERNO, NAVEGADOR = "#FCD5F3", "#B5F3EC", "#FFF4A3"
POSTGRES, MONGO, RABBIT, MINIO, REDIS, OBS = "#DC8BFA", "#F08BE0", "#6DB1FF", "#C3F5C5", "#FFC9A8", "#E3E5E8"
N8N = "#D7DBFF"  # infraestructura propia del stack (automatización)
L_HTTP, L_SQL, L_AMQP, L_S3, L_NEGRO, L_OTLP = "#F58BE0", "#B63BE8", "#6DB1FF", "#5CC466", "#111111", "#8A8F98"

# id: (x, y, color, [líneas de texto])
C = {
    "nav":   (60,   900, NAVEGADOR, ["Navegador Web"]),
    "cli":   (480,  900, INTERNO,   ["Servicio de Vistas", "(Cliente Liviano)"]),
    "auth":  (480,  560, INTERNO,   ["Servicio de Autenticación", "(Keycloak + SPI)"]),
    "gw":    (940,  900, INTERNO,   ["API Gateway"]),
    "redis": (840, 1200, REDIS,     ["Rate limiting", "(Redis)"]),
    "prov":  (1540,  60, EXTERNO,   ["Proveedor de", "Logística Externo"]),
    "dona":  (1540, 380, INTERNO,   ["Servicio de", "Donaciones"]),
    "noti":  (1540, 660, INTERNO,   ["Servicio de", "Notificaciones"]),
    "logi":  (1540, 940, INTERNO,   ["Servicio de", "Logística"]),
    "ince":  (1540, 1220, INTERNO,  ["Servicio de", "Incentivos"]),
    "obs":   (1000, 1600, OBS,      ["Observabilidad", "(Grafana otel-lgtm)"]),
    "n8n":   (1540, 1600, N8N,      ["N8N", "(automatización)"]),
    "red":   (1980, 1600, EXTERNO,  ["Red Social", "(simulada: httpbin.org)"]),
    "pg":    (2370, 380, POSTGRES,  ["Base de Datos", "(PostgreSQL)"]),
    "mq":    (2370, 660, RABBIT,    ["Message Broker", "(RabbitMQ)"]),
    "mongo": (2370, 940, MONGO,     ["Base de Datos", "(MongoDB)"]),
    "minio": (2370, 1220, MINIO,    ["Almacenamiento de", "Archivos (MinIO)"]),
}

# Componente compuesto que agrupa los servicios de negocio: (x, y, ancho, alto)
CX, CY, CW, CH = 1400, 300, 680, 1160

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


def ortogonal(puntos, r=18):
    """Camino ortogonal por los puntos dados, con esquinas redondeadas de radio r."""
    d = f"M{puntos[0][0]},{puntos[0][1]}"
    for i in range(1, len(puntos) - 1):
        (x0, y0), (x1, y1), (x2, y2) = puntos[i - 1], puntos[i], puntos[i + 1]
        ax = x1 - r * ((x1 > x0) - (x1 < x0)); ay = y1 - r * ((y1 > y0) - (y1 < y0))
        bx = x1 + r * ((x2 > x1) - (x2 < x1)); by = y1 + r * ((y2 > y1) - (y2 < y1))
        d += f" L{ax},{ay} Q{x1},{y1} {bx},{by}"
    return d + f" L{puntos[-1][0]},{puntos[-1][1]}"


def curva(p1, p2, color, ancho=3.2, k=0.5, dash=None):
    (x1, y1), (x2, y2) = p1, p2
    dx = (x2 - x1) * k
    trazo(f"M{x1},{y1} C{x1 + dx},{y1} {x2 - dx},{y2} {x2},{y2}", color, ancho, dash)


def punta(p, direccion, color=L_NEGRO):
    """Punta de flecha abierta en p; direccion = hacia dónde apunta (L, R, T, B)."""
    x, y = p
    a, b = 16, 9
    pts = {
        "R": ((x - a, y - b), (x - a, y + b)), "L": ((x + a, y - b), (x + a, y + b)),
        "B": ((x - b, y - a), (x + b, y - a)), "T": ((x - b, y + a), (x + b, y + a)),
    }[direccion]
    out.append(f'<path d="M{pts[0][0]},{pts[0][1]} L{x},{y} L{pts[1][0]},{pts[1][1]}" fill="none" stroke="{color}" '
               f'stroke-width="3.2" stroke-linecap="round" stroke-linejoin="round"/>')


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


def etiqueta(x, y, texto, ancla="middle", clase="lbl"):
    out.append(f'<text x="{x}" y="{y}" class="{clase}" text-anchor="{ancla}">{texto}</text>')


def ensamble(p1, pd, ld, color, sep=46, via=None, ancho=3.2, dash=None):
    """Conector de ensamble: línea desde el que requiere (p1) hasta la interfaz provista en pd.

    ld = lado del proveedor por el que llega la línea; via = puntos intermedios (trazado ortogonal);
    sin via, curva horizontal. Devuelve el punto del lollipop.
    """
    off = {"L": (-sep, 0), "R": (sep, 0), "T": (0, -sep), "B": (0, sep)}[ld]
    lp = (pd[0] + off[0], pd[1] + off[1])
    out.append(f'<line x1="{lp[0]}" y1="{lp[1]}" x2="{pd[0]}" y2="{pd[1]}" stroke="{color}" stroke-width="3.2"/>')
    if via is not None:
        trazo(ortogonal([p1, *via, lp]), color, ancho, dash)
    else:
        curva(p1, lp, color, ancho, dash=dash)
    lollipop(lp, color, ld)
    return lp


def puerto(p):
    """Puerto UML: cuadrado sobre el borde del compuesto, centrado en p."""
    out.append(f'<rect x="{p[0] - PS / 2}" y="{p[1] - PS / 2}" width="{PS}" height="{PS}" fill="#fff" stroke="#111" stroke-width="2.4"/>')


def delegacion(p1, p2, direccion, via=None):
    """Conector de delegación entre un puerto del compuesto y una parte interna (punta en p2)."""
    trazo(ortogonal([p1, *via, p2]) if via else f"M{p1[0]},{p1[1]} L{p2[0]},{p2[1]}", L_NEGRO, 2.4)
    punta(p2, direccion)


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


# ---------------------------------------------------------------- compuesto (se dibuja primero: queda de fondo)
out.append(f'<rect x="{CX}" y="{CY}" width="{CW}" height="{CH}" rx="6" fill="#FFF7FD" stroke="#111" stroke-width="2.4"/>')
ix, iy = CX + CW - 56, CY + 16  # ícono de componente UML del compuesto
out.append(f'<rect x="{ix}" y="{iy}" width="34" height="42" rx="3" fill="#fff" stroke="#111" stroke-width="2"/>')
for ty in (iy + 8, iy + 24):
    out.append(f'<rect x="{ix - 8}" y="{ty}" width="16" height="9" rx="3" fill="#fff" stroke="#111" stroke-width="1.8"/>')
etiqueta(CX + 24, CY + 40, "Servicios de negocio", "start", "comp")

# Puertos del compuesto
P_REST = (CX, 960)
P_JWKS = (CX, 400)
P_PROV = (1710, CY)
P_N8N = (1710, CY + CH)
P_OTLP = (1450, CY + CH)
P_DER = {"pg": (CX + CW, 440), "mq": (CX + CW, 720), "mongo": (CX + CW, 1000), "minio": (CX + CW, 1280)}

# ---------------------------------------------------------------- conexiones
# Navegación y seguridad (negro)
ensamble(lado("nav", "R"), lado("cli", "L"), "L", L_NEGRO)
etiqueta(440, 884, "HTTPS vía túnel")
ensamble(lado("nav", "T", ), lado("auth", "L"), "L", L_NEGRO, via=[(230, 620)])
etiqueta(245, 652, "HTTPS vía túnel", "start")
etiqueta(245, 674, "(login OIDC)", "start")
ensamble(lado("cli", "R"), lado("gw", "L"), "L", L_NEGRO, sep=75)
etiqueta(880, 1004, "HTTP")
ensamble(lado("cli", "T"), lado("auth", "B"), "B", L_NEGRO, via=[])
etiqueta(670, 800, "OIDC", "start")
ensamble(lado("gw", "B", 0.15), lado("redis", "T", 0.444), "T", L_NEGRO, via=[])
etiqueta(1011, 1110, "RESP", "start")

# Validación del JWT contra el JWKS de Keycloak: dependencias «use» del gateway y del compuesto
gx = lado("gw", "T", 0.15)[0]
trazo(ortogonal([lado("gw", "T", 0.15), (gx, 620), (822, 620)]), L_NEGRO, 2.4, "10 8")
punta((822, 620), "L")
etiqueta(840, 606, "«use» JWKS", "start")
puerto(P_JWKS)
trazo(ortogonal([(CX - PS / 2, 400), (700, 400), (700, 558)]), L_NEGRO, 2.4, "10 8")
punta((700, 558), "B")
etiqueta(1100, 386, "«use» JWKS")

# Gateway -> puerto REST del compuesto, delegado en los cuatro servicios (rosa)
puerto(P_REST)
ensamble(lado("gw", "R"), (CX - PS / 2, 960), "L", L_HTTP, sep=46)
etiqueta(1300, 940, "HTTP/REST", "start")
for destino in ("dona", "noti", "logi", "ince"):
    p2 = lado(destino, "L")
    trazo(f"M{CX + PS / 2},{P_REST[1]} C{1480},{P_REST[1]} {1470},{p2[1]} {p2[0]},{p2[1]}", L_NEGRO, 2.4)
    punta(p2, "R")

# Proveedor de logística externo: el broker de Donaciones sale por un puerto; proveedor solo en la demo (punteado)
puerto(P_PROV)
delegacion(lado("dona", "T", 0.5), (1710, CY + PS / 2), "T")
ensamble((1710, CY - PS / 2), lado("prov", "B"), "B", L_NEGRO, via=[], dash="9 7")
etiqueta(1740, 252, "HTTP · POST /api/entregas · opcional (solo demo)", "start")

# Planificador simulado dentro de Logística: responde con un callback HTTP al propio servicio
lx, ly = C["logi"][0], C["logi"][1] + BH
trazo(f"M{lx + 60},{ly} C{lx + 60},{ly + 70} {lx + 170},{ly + 70} {lx + 170},{ly}", L_NEGRO)
punta((lx + 170, ly), "T")
etiqueta(lx + 190, ly + 44, "HTTP · callback a sí misma", "start")
etiqueta(lx + 190, ly + 66, "POST /api/logistica/callback/rutas", "start")

# Automatización: Incentivos sale por un puerto hacia N8N
puerto(P_N8N)
delegacion(lado("ince", "B", 0.5), (1710, CY + CH - PS / 2), "B")
ensamble((1710, CY + CH + PS / 2), lado("n8n", "T"), "T", L_NEGRO, via=[])
etiqueta(1730, 1520, "HTTP (webhooks)", "start")
ensamble(lado("n8n", "R"), lado("red", "L"), "L", L_NEGRO, sep=50)
etiqueta(1930, 1584, "HTTPS (httpbin.org)", "middle")

# Infraestructura: un puerto del compuesto por protocolo; Mongo, delegado desde Logística
for cid, color, texto in (("pg", L_SQL, "TCP/IP (JDBC)"), ("mq", L_AMQP, "AMQP"),
                          ("mongo", L_SQL, "TCP/IP"), ("minio", L_S3, "HTTP (S3)")):
    p = P_DER[cid]
    puerto(p)
    ensamble((p[0] + PS / 2, p[1]), lado(cid, "L", (p[1] - C[cid][1]) / BH), "L", color, sep=60, via=[])
    etiqueta(2195, p[1] - 14, texto)
delegacion(lado("logi", "R", 0.5), (CX + CW - PS / 2, 1000), "R")

# Observabilidad (gris): el compuesto, el gateway y el cliente liviano exportan por OTLP/HTTP a otel-lgtm
puerto(P_OTLP)
ensamble((1450, CY + CH + PS / 2), lado("obs", "R"), "R", L_OTLP, via=[(1450, 1660)], ancho=2)
ensamble(lado("gw", "B", 0.85), lado("obs", "T", 0.674), "T", L_OTLP, via=[], ancho=2)
ensamble(lado("cli", "B"), lado("obs", "L"), "L", L_OTLP, via=[(650, 1660)], ancho=2)
etiqueta(1250, 1500, "OTLP/HTTP :4318", "start")
etiqueta(1250, 1522, "(métricas, trazas, logs;", "start")
etiqueta(1250, 1544, "cliente liviano: solo métricas)", "start")

# Nota UML anclada al compuesto: qué servicio usa cada puerto
NX, NY, NW, NH = 2360, 1390, 390, 228
out.append(f'<path d="M{NX},{NY} H{NX + NW - 24} L{NX + NW},{NY + 24} V{NY + NH} H{NX} Z" fill="#FFFDE7" stroke="#111" stroke-width="2"/>')
out.append(f'<path d="M{NX + NW - 24},{NY} V{NY + 24} H{NX + NW}" fill="none" stroke="#111" stroke-width="2"/>')
trazo(f"M{NX},{NY + 40} L{CX + CW},{CY + CH - 40}", L_NEGRO, 1.8, "6 6")
for i, t in enumerate(["Puertos de Servicios de negocio:", "REST: los cuatro; GraphQL: Donaciones", "JDBC: Notificaciones, Donaciones", "e Incentivos (una base cada uno)",
                       "Mongo: solo Logística", "AMQP y OTLP: los cuatro", "S3: todos salvo Notificaciones"]):
    etiqueta(NX + 18, NY + 32 + i * 27, t, "start", "lbl" if i == 0 else "nota2")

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
]
notas_svg = "\n".join(
    f'<text x="60" y="{H - 54 + i * 24}" class="nota">{t}</text>' for i, t in enumerate(NOTAS)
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
    .nota2 {{ font-size: 17px; font-weight: 500; fill: #222; }}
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
