#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Tests del stack de Swarm con dirección pública: scripts/swarm/sembrar.sh y DONATRACK_PUBLICA.

Corren sin Docker: los scripts se ejecutan de verdad con un `docker` falso en el PATH que anota sus argumentos
y las variables que le llegan. Fijan que el seeder entra a la red del stack, que las claves pasan por nombre
de variable y no en los argumentos, que las comillas del .env no llegan al contenedor y que el script corta
antes de correr si falta la dirección pública de las fotos. También que, con dirección pública, el stack
generado no lleva el reenvío local del emisor y que el despliegue corta si el emisor no es https. Que el
seeder cargue los datos y que el ingreso ande por la dirección pública lo prueba la corrida contra el stack.
"""

import os
import shutil
import stat
import subprocess
import tempfile
import unittest

RAIZ = os.path.abspath(os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", ".."))
SEMBRAR = os.path.join(RAIZ, "scripts", "swarm", "sembrar.sh")
DESPLEGAR = os.path.join(RAIZ, "scripts", "swarm", "desplegar.sh")
GENERAR = os.path.join(RAIZ, "scripts", "swarm", "generar-stack.js")
BASH = shutil.which("bash")
CLAVE_DEMO = "clave-demo-sintetica"
CLAVE_ADMIN = "clave-admin-sintetica"

DOCKER_FALSO = """#!/usr/bin/env bash
printf '%s\\n' "$*" >> "$FAKE_LOG"
case "$1" in
  network) [ "${FAKE_SIN_RED:-}" = 1 ] && exit 1 ;;
  run) printf '%s|%s|%s' "$DEMO_PASSWORD" "$AUTH_ADMIN_PASSWORD" "$SEEDER_FOTOS_URL_BASE" > "$FAKE_ENV" ;;
esac
exit 0
"""


class ConDockerFalso(unittest.TestCase):
    def setUp(self):
        self.tmp = tempfile.mkdtemp()
        self.bin = os.path.join(self.tmp, "bin")
        os.mkdir(self.bin)
        docker = os.path.join(self.bin, "docker")
        with open(docker, "w", encoding="utf-8", newline="\n") as f:
            f.write(DOCKER_FALSO)
        os.chmod(docker, os.stat(docker).st_mode | stat.S_IEXEC)
        self.log = os.path.join(self.tmp, "docker.log")
        self.llego = os.path.join(self.tmp, "env.txt")
        self.env_file = os.path.join(self.tmp, ".env")
        self.escribir_env("PUBLICA_URL_GATEWAY=https://demo.example.test:8444\n")

    def tearDown(self):
        shutil.rmtree(self.tmp, ignore_errors=True)

    def escribir_env(self, extra):
        with open(self.env_file, "w", encoding="utf-8", newline="\n") as f:
            f.write('DEMO_PASSWORD="%s"\nAUTH_ADMIN_PASSWORD=%s\n%s' % (CLAVE_DEMO, CLAVE_ADMIN, extra))

    def correr(self, *args, script=SEMBRAR, **extra):
        env = dict(os.environ)
        for v in ("SEEDER_FOTOS_URL_BASE", "PUBLICA_URL_GATEWAY", "DEMO_PASSWORD", "STACK", "RED",
                  "DONATRACK_PUBLICA", "KC_HOSTNAME"):
            env.pop(v, None)
        env.update({"PATH": self.bin + os.pathsep + env["PATH"], "FAKE_LOG": self.log,
                    "FAKE_ENV": self.llego, "ENV_FILE": self.env_file})
        env.update(extra)
        return subprocess.run([BASH, script, *args], capture_output=True, text=True, timeout=60, env=env)

    def leer(self, ruta):
        if not os.path.exists(ruta):
            return ""
        with open(ruta, encoding="utf-8") as f:
            return f.read()


@unittest.skipUnless(BASH, "necesita bash")
class SembrarTests(ConDockerFalso):
    def test_entra_a_la_red_del_stack_y_carga_todo_por_defecto(self):
        r = self.correr()
        self.assertEqual(r.returncode, 0, r.stderr)
        corrida = [l for l in self.leer(self.log).splitlines() if l.startswith("run ")]
        self.assertEqual(len(corrida), 1)
        self.assertIn("--network donatrack_preprod-network", corrida[0])
        self.assertTrue(corrida[0].endswith("donatrack/demo-seeder:local todo"), corrida[0])

    def test_vivo_y_otro_stack(self):
        r = self.correr("vivo", STACK="otro")
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("--network otro_preprod-network", self.leer(self.log))
        self.assertTrue(self.leer(self.log).rstrip().endswith(" vivo"))

    def test_las_claves_pasan_por_nombre_y_sin_las_comillas_del_env(self):
        r = self.correr()
        self.assertEqual(r.returncode, 0, r.stderr)
        for texto in (self.leer(self.log), r.stdout, r.stderr):
            self.assertNotIn(CLAVE_DEMO, texto)
            self.assertNotIn(CLAVE_ADMIN, texto)
        self.assertIn("-e DEMO_PASSWORD ", self.leer(self.log))
        self.assertEqual(self.leer(self.llego),
                         "%s|%s|https://demo.example.test:8444" % (CLAVE_DEMO, CLAVE_ADMIN))

    def test_sin_la_direccion_publica_de_las_fotos_no_corre(self):
        self.escribir_env("")
        r = self.correr()
        self.assertEqual(r.returncode, 1)
        self.assertIn("SEEDER_FOTOS_URL_BASE", r.stderr)
        self.assertNotIn("run ", self.leer(self.log))

    def test_sin_el_stack_desplegado_no_corre(self):
        r = self.correr(FAKE_SIN_RED="1")
        self.assertEqual(r.returncode, 1)
        self.assertIn("desplegar.sh", r.stderr)
        self.assertNotIn("run ", self.leer(self.log))

    def test_un_modo_desconocido_no_corre(self):
        r = self.correr("borrar")
        self.assertEqual(r.returncode, 1)
        self.assertEqual(self.leer(self.log), "")


@unittest.skipUnless(BASH, "necesita bash")
class DesplegarConDireccionPublicaTests(ConDockerFalso):
    def test_con_el_emisor_en_http_corta_antes_de_generar(self):
        self.escribir_env("KC_HOSTNAME=http://localhost:8180\n")
        r = self.correr("--solo-generar", script=DESPLEGAR, DONATRACK_PUBLICA="true")
        self.assertEqual(r.returncode, 1)
        self.assertIn("https://", r.stderr)
        self.assertEqual(self.leer(self.log), "")


@unittest.skipUnless(shutil.which("node"), "necesita node")
class GenerarStackConDireccionPublicaTests(unittest.TestCase):
    def entorno_del_cliente(self, publica):
        programa = (
            "const {generarStack} = require(process.argv[1]);"
            "const c = {services: {'cliente-liviano': {environment:"
            " {KEYCLOAK_LOCAL_FORWARD_TO: 'keycloak:8080', PORT: '8090'}}}};"
            "const s = generarStack(c, {publica: process.argv[2] === 'si'}).stack;"
            "process.stdout.write(JSON.stringify(s.services['cliente-liviano'].environment));")
        r = subprocess.run(["node", "-e", programa, GENERAR, "si" if publica else "no"],
                           capture_output=True, text=True, timeout=30)
        self.assertEqual(r.returncode, 0, r.stderr)
        return r.stdout

    def test_con_direccion_publica_el_cliente_no_reenvia_el_emisor(self):
        self.assertEqual(self.entorno_del_cliente(True), '{"PORT":"8090"}')

    def test_sin_ella_el_stack_queda_como_antes(self):
        self.assertIn("keycloak:8080", self.entorno_del_cliente(False))


if __name__ == "__main__":
    unittest.main()
