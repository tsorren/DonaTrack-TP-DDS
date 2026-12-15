// El montaje: escena → mp4 (cuadros con su banda), tramo → mp4 (escenas con fundidos, más la cámara y la voz de su persona),
// video → tramos unidos con fundidos de imagen y sonido, con capítulos. Lo aprendido en el motor original, como código:
// - la app (945 px) y la banda (135 px) tienen alturas impares: rgb24 antes de `vstack`, yuv420p después;
// - después de cada `concat` o `xfade` se fija `settb=AVTB,fps` (si no, el `xfade` siguiente falla por base de tiempo).
// Por tramo y no todo junto: un solo filtro para 24 minutos pasa el largo de línea de comandos de Windows, y regrabar un tramo
// solo rehace ese tramo.
"use strict";
const fs = require("fs");
const path = require("path");
const { execFileSync } = require("child_process");
const { ENTRADAS, largoEscena } = require("./reglas.cjs");

const FPS = 25;
const ffmpeg = (args) => execFileSync("ffmpeg", ["-y", "-loglevel", "error", ...args], { maxBuffer: 1 << 26 });
const duracion = (f) => Number(execFileSync("ffprobe", ["-v", "error", "-show_entries", "format=duration", "-of", "csv=p=0", f]).toString());
const barras = (f) => f.replace(/\\/g, "/");

// La cámara de quien habla, en un cuadrado redondeado: chica abajo a la derecha (sobre la banda) y grande en la placa «persona».
const CAM = { chica: { x: 1604, y: 772, lado: 280 }, grande: { x: 236, y: 226, lado: 560 }, radio: 0.09, borde: "0xfbf2d3" };

function lista(entries, k, archivo) {
  const out = [];
  for (const e of entries) out.push(`file '${barras(e[k])}'`, `duration ${e[2].toFixed(4)}`);
  out.push(`file '${barras(entries[entries.length - 1][k])}'`); // concat: la última entrada se repite sin duración
  fs.writeFileSync(archivo, out.join("\n") + "\n");
  return archivo;
}

// Una escena a mp4 (CRF 14, intermedio). Borra sus cuadros.
function codificarEscena(esc, dirEscenas) {
  if (!esc.entries.length) throw new Error(`escena ${esc.id}: sin cuadros`);
  fs.mkdirSync(dirEscenas, { recursive: true });
  const mp4 = path.join(dirEscenas, `${esc.id}.mp4`);
  const comun = ["-c:v", "libx264", "-preset", "medium", "-crf", "14", "-pix_fmt", "yuv420p", "-r", String(FPS), mp4];
  if (esc.tipo === "placa") {
    ffmpeg(["-f", "concat", "-safe", "0", "-i", lista(esc.entries, 0, path.join(esc.dir, "lista0.txt")), "-vf", `scale=1920:1080,fps=${FPS},setsar=1`, ...comun]);
  } else {
    ffmpeg(["-f", "concat", "-safe", "0", "-i", lista(esc.entries, 0, path.join(esc.dir, "lista0.txt")),
      "-f", "concat", "-safe", "0", "-i", lista(esc.entries, 1, path.join(esc.dir, "lista1.txt")),
      "-filter_complex", `[0:v]scale=1920:945:flags=lanczos,format=rgb24,fps=${FPS},setsar=1[a];[1:v]scale=1920:135:flags=lanczos,format=rgb24,fps=${FPS},setsar=1[b];[a][b]vstack,format=yuv420p[v]`,
      "-map", "[v]", ...comun]);
  }
  fs.rmSync(esc.dir, { recursive: true, force: true });
  return mp4;
}

// Máscara de esquinas redondeadas para un cuadrado de `lado` px (un PNG gris: blanco adentro).
function mascara(lado, dir) {
  const f = path.join(dir, `mascara-${lado}.png`);
  if (!fs.existsSync(f)) {
    const r = Math.round(lado * CAM.radio);
    ffmpeg(["-f", "lavfi", "-i", `color=c=black:s=${lado}x${lado}`, "-frames:v", "1", "-vf",
      `format=gray,geq=lum='if(gt(hypot(max(${r}-X,X-(W-1-${r})),max(${r}-Y,Y-(H-1-${r}))),${r})*gt(max(${r}-X,X-(W-1-${r})),0)*gt(max(${r}-Y,Y-(H-1-${r})),0),0,255)'`, f]);
  }
  return f;
}

// El webm del apuntador que corresponde a un tramo: tramo-<id>-<persona>.webm (o .mp4).
const camaraDe = (dir, id) => (dir && fs.existsSync(dir) ? fs.readdirSync(dir).filter((f) => f.startsWith(`tramo-${id}-`) || f.startsWith(`tramo-${id}.`)).map((f) => path.join(dir, f)).sort().pop() : null);

// Un tramo: sus escenas con sus entradas, la cámara (si hay) recortada en cuadrado y la voz normalizada; sin cámara, mudo.
function montarTramo(guion, ct, { salida, camaras }) {
  const dir = path.join(salida, "tramos");
  fs.mkdirSync(dir, { recursive: true });
  const defs = ct.escenas.map((e) => guion.escenas.find((x) => x.id === e.id));
  const ins = [], f = [];
  let actual = null;
  defs.forEach((d, i) => {
    const mp4 = path.join(salida, "escenas", `${d.id}.mp4`);
    if (!fs.existsSync(mp4)) throw new Error(`falta la escena ${d.id} (grabala antes de montar)`);
    ins.push("-i", mp4);
    f.push(`[${i}:v]settb=AVTB,fps=${FPS},format=yuv420p,setsar=1[s${i}]`);
    const tr = i ? ENTRADAS[d.entrada] : null;
    if (i === 0) actual = `s0`;
    else if (!tr) { f.push(`[${actual}][s${i}]concat=n=2:v=1:a=0,settb=AVTB,fps=${FPS}[c${i}]`); actual = `c${i}`; }
    else { f.push(`[${actual}][s${i}]xfade=transition=${tr.tipo}:duration=${tr.seg}:offset=${(ct.escenas[i].inicio).toFixed(3)},settb=AVTB,fps=${FPS}[c${i}]`); actual = `c${i}`; }
  });
  const webm = camaraDe(camaras, ct.id), n = defs.length, largo = ct.largo.toFixed(3);
  let audio;
  if (webm) {
    ins.push("-i", webm);
    const persona = defs[0].tipo === "placa" && defs[0].placa.tipo === "persona" ? ct.escenas[0] : null;
    const mc = mascara(CAM.chica.lado, dir), mg = mascara(CAM.grande.lado, dir), mb = mascara(CAM.chica.lado + 6, dir);
    ins.push("-loop", "1", "-i", mc, "-loop", "1", "-i", mg, "-loop", "1", "-i", mb);
    f.push(`[${n}:v]crop='min(iw,ih)':'min(iw,ih)',fps=${FPS},setsar=1,split[k1][k2]`);
    f.push(`[k1]scale=${CAM.chica.lado}:${CAM.chica.lado}[kc0];[${n + 1}:v]format=gray[mc];[kc0][mc]alphamerge[kc]`);
    f.push(`[k2]scale=${CAM.grande.lado}:${CAM.grande.lado}[kg0];[${n + 2}:v]format=gray[mg];[kg0][mg]alphamerge[kg]`);
    const fin = persona ? (persona.inicio + persona.largo).toFixed(3) : "0";
    // El borde: un cuadrado crema 3 px más grande por lado, detrás de la cámara chica.
    f.push(`color=c=${CAM.borde}:s=${CAM.chica.lado + 6}x${CAM.chica.lado + 6}:r=${FPS}[b0];[${n + 3}:v]format=gray[mb];[b0][mb]alphamerge[borde]`);
    f.push(`[${actual}][kg]overlay=${CAM.grande.x}:${CAM.grande.y}:shortest=0:enable='lt(t,${fin})'[o0]`);
    f.push(`[o0][borde]overlay=${CAM.chica.x - 3}:${CAM.chica.y - 3}:shortest=1:enable='gte(t,${fin})'[o1]`);
    f.push(`[o1][kc]overlay=${CAM.chica.x}:${CAM.chica.y}:shortest=0:enable='gte(t,${fin})',trim=0:${largo},format=yuv420p[v]`);
    f.push(`[${n}:a]aformat=channel_layouts=mono,loudnorm=I=-16:TP=-1.5:LRA=11,aresample=48000,apad,atrim=0:${largo}[a]`);
    audio = "[a]";
  } else {
    f.push(`[${actual}]trim=0:${largo},format=yuv420p[v]`);
    f.push(`anullsrc=r=48000:cl=mono,atrim=0:${largo}[a]`);
    audio = "[a]";
  }
  const out = path.join(dir, `${ct.id}.mp4`);
  ffmpeg([...ins, "-filter_complex", f.join(";"), "-map", "[v]", "-map", audio, "-c:v", "libx264", "-preset", "medium", "-crf", "16",
    "-pix_fmt", "yuv420p", "-r", String(FPS), "-c:a", "aac", "-b:a", "160k", "-ar", "48000", "-ac", "1", out]);
  console.log(`TRAMO ${ct.id} ${webm ? "con cámara " + path.basename(webm) : "sin cámara (mudo)"} ${duracion(out).toFixed(2)} s (guion ${largo} s)`);
  return out;
}

// Todo el video: los tramos unidos (fundido de imagen y de sonido con la entrada de su primera escena), con capítulos por parte.
function montar(guion, crono, { salida, camaras }) {
  const tramos = crono.tramos.map((ct) => ({ ct, mp4: montarTramo(guion, ct, { salida, camaras }) }));
  const ins = [], f = [];
  let v = null, a = null, largo = 0;
  tramos.forEach(({ ct, mp4 }, i) => {
    ins.push("-i", mp4);
    // Cada tramo con la misma base de tiempo: xfade no une uno ya fundido (1/25) con uno crudo (1/12800).
    f.push(`[${i}:v]settb=AVTB,fps=${FPS}[n${i}]`);
    const primera = guion.escenas.find((e) => e.id === ct.escenas[0].id);
    const tr = i ? ENTRADAS[primera.entrada] : null;
    if (i === 0) { v = "n0"; a = "0:a"; largo = ct.largo; return; }
    const seg = tr ? tr.seg : 0.04;
    f.push(`[${v}][n${i}]xfade=transition=${tr ? tr.tipo : "fade"}:duration=${seg}:offset=${(largo - seg).toFixed(3)},settb=AVTB,fps=${FPS}[v${i}]`);
    f.push(`[${a}][${i}:a]acrossfade=d=${seg}[a${i}]`);
    v = `v${i}`; a = `a${i}`; largo += ct.largo - seg;
  });
  // Capítulos: el comienzo de cada parte (los tramos de una misma parte se juntan).
  const caps = [];
  for (const t of crono.tramos) if (!caps.length || caps[caps.length - 1].titulo !== t.parte) caps.push({ titulo: t.parte, inicio: t.inicio_video });
  caps.forEach((c, k) => { c.fin = k + 1 < caps.length ? caps[k + 1].inicio : largo; });
  const meta = [";FFMETADATA1", `title=${guion.titulo}`];
  for (const c of caps) meta.push("[CHAPTER]", "TIMEBASE=1/1000", `START=${Math.round(c.inicio * 1000)}`, `END=${Math.round(c.fin * 1000)}`, `title=${c.titulo}`);
  const fMeta = path.join(salida, "capitulos.txt");
  fs.writeFileSync(fMeta, meta.join("\n") + "\n");
  const master = path.join(salida, `${guion.archivo}.mp4`);
  const mapas = f.length ? ["-filter_complex", f.join(";"), "-map", `[${v}]`, "-map", `[${a}]`] : ["-map", "0:v", "-map", "0:a"];
  ffmpeg([...ins, "-i", fMeta, ...mapas, "-map_metadata", String(tramos.length), "-map_chapters", String(tramos.length),
    "-c:v", "libx264", "-preset", "slow", "-crf", "21", "-g", "100", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k", "-ac", "1", "-movflags", "+faststart", master]);
  ffmpeg(["-i", master, "-vf", "scale=1280:720:flags=lanczos", "-c:v", "libx264", "-preset", "slow", "-crf", "23", "-c:a", "copy", "-movflags", "+faststart", path.join(salida, `${guion.archivo}-720p.mp4`)]);
  ffmpeg(["-i", master, "-vf", "fps=1/6,scale=480:-1,tile=6x10:padding=4", "-frames:v", "1", path.join(salida, "hoja-de-contacto.png")]);
  // Los capítulos para la descripción de YouTube.
  const mmss = (s) => `${Math.floor(s / 60)}:${String(Math.floor(s % 60)).padStart(2, "0")}`;
  fs.writeFileSync(path.join(salida, "capitulos-youtube.txt"), crono.tramos.map((t) => `${mmss(t.inicio_video)} ${t.parte} · ${t.persona}: ${t.tema}`).join("\n") + "\n");
  return { master, largo: duracion(master) };
}

module.exports = { codificarEscena, montarTramo, montar, duracion, ffmpeg, CAM };
