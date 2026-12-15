// Canario de reglas.cjs: node scripts/video/motor/prueba.cjs (sin navegador). Sale con 1 si algo se rompe.
"use strict";
const assert = require("assert");
const r = require("./reglas.cjs");

// Voz: 23 palabras a 2,3 por segundo más 0,8 de respiro = 10,8 s.
assert.strictEqual(+r.voz(Array(23).fill("palabra").join(" ")).toFixed(2), 10.8);

// Cronograma: dos tramos; dentro del tramo, el fundido pisa 0,32 s; entre tramos, la entrada «capitulo» pisa 0,4 s.
const g = {
  titulo: "t", capitulos: [{ id: "c", titulo: "Diseño" }],
  tramos: [{ id: "a", persona: "A", tema: "x" }, { id: "b", persona: "B", tema: "y" }],
  escenas: [
    { id: "e1", tramo: "a", capitulo: "c", entrada: "inicio", beats: [{ id: "1", dur: 5, dice: "hola" }, { id: "2", dur: 3 }] },
    { id: "e2", tramo: "a", capitulo: "c", entrada: "fundido", beats: [{ id: "1", dur: 4, dice: "chau", texto: "idea" }] },
    { id: "e3", tramo: "b", capitulo: "c", entrada: "capitulo", beats: [{ id: "1", dur: 6, dice: "sí" }] },
  ],
};
const c = r.cronograma(g);
assert.deepStrictEqual(c.tramos[0].escenas.map((e) => e.inicio), [0, 7.68]);
assert.strictEqual(c.tramos[0].largo, 11.68);
assert.deepStrictEqual(c.tramos[0].frases.map((f) => f.inicio), [0, 7.68]); // el beat 2 de e1 no tiene «dice»: hueco
assert.strictEqual(c.tramos[0].frases[1].pantalla, "idea");
assert.strictEqual(c.tramos[1].inicio_video, 11.28);
assert.strictEqual(c.largo, 17.28);

// Validar: un «dice» que no entra en su beat falla; los códigos internos también.
const largo = { ...g, archivo: "x", roles: {}, escenas: [{ ...g.escenas[0], tipo: "placa", placa: { tipo: "parte" }, beats: [{ id: "1", dur: 2, dice: Array(10).fill("p").join(" ") }] }] };
assert.ok(r.validar(largo, {}).some((m) => /lleva 5\.1 s y el beat dura 2 s/.test(m)));
assert.ok(r.CODIGOS.test("como dice el ADR-12"));

// Encuadre: un objetivo en la esquina de la cámara no se encuadra ahí.
assert.ok(r.bajoCamara([{ x: 1200, y: 600, w: 50, h: 20 }]));
assert.ok(!r.bajoCamara([{ x: 100, y: 600, w: 50, h: 20 }]));
// Completar: 10 palabras = 5,15 s → 5,5 s, más 2 de acción.
assert.strictEqual(r.completar({ escenas: [{ beats: [{ dice: Array(10).fill("p").join(" "), extra: 2 }] }] }).escenas[0].beats[0].dur, 7.5);
console.log("PRUEBA reglas en verde");
