#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""Tests del stack de Swarm con dirección pública: scripts/swarm/sembrar.sh y DONATRACK_PUBLICA.

Corren sin Docker: los scripts se ejecutan de verdad con un `docker` falso en el PATH que anota sus argumentos
y las variables que le llegan. Fijan que el seeder entra a la red del stack, que las claves pasan por nombre
de variable y no en los argumentos, que las comillas del .env no llegan al contenedor y que el script corta
antes de correr si falta la dirección pública de las fotos. También que, con dirección pública, el stack
desplegado suma docker-stack.publica.yml y que el despliegue corta si el emisor no es https (la regla del
generador está en scripts/swarm/generar-stack.test.js). Que el seeder cargue los datos y que el ingreso ande por la dirección pública lo prueba la corrida contra el stack.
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
BASH = shutil.which("bash")
CLAVE_DEMO = "clave-demo-sintetica"
CLAVE_ADMIN = "clave-admin-sintetica"
# Las obligatorias de demo/seeder/seeder/config.py, más la dirección de las fotos.
VARIABLES_DEL_SEEDER = (
    "DEMO_PASSWORD", "SEEDER_FOTOS_URL_BASE", "AUTH_ADMIN_EMAIL", "AUTH_ADMIN_PASSWORD",
    "KC_BOOTSTRAP_ADMIN_USERNAME", "KC_BOOTSTRAP_ADMIN_PASSWORD", "POSTGRES_PASSWORD",
    "LOGISTICA_MONGO_USER", "LOGISTICA_MONGO_PASSWORD", "LOGISTICA_MINIO_PASSWORD")

DOCKER_FALSO = """#!/usr/bin/env bash
printf '%s\\n' "$*" >> "$FAKE_LOG"
case "$1" in
  network) [ "${FAKE_SIN_RED:-}" = 1 ] && exit 1 ;;
  compose) echo '{"name": "donatrack", "services": {}}' ;;
  run) printf '%s|%s|%s' "$DEMO_PASSWORD" "$AUTH_ADMIN_PASSWORD" "$SEEDER_FOTOS_URL_BASE" > "$FAKE_ENV"
       printf '%s' "${SEEDER_SEGUIMIENTO_URL_BASE-sin definir}" > "$FAKE_SEGUIMIENTO" ;;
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
        self.seguimiento = os.path.join(self.tmp, "seguimiento.txt")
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
                  "DONATRACK_PUBLICA", "KC_HOSTNAME", "CLIENTE_LIVIANO_BASE_URL", "SEEDER_SEGUIMIENTO_URL_BASE"):
            env.pop(v, None)
        env.update({"PATH": self.bin + os.pathsep + env["PATH"], "FAKE_LOG": self.log,
                    "FAKE_ENV": self.llego, "FAKE_SEGUIMIENTO": self.seguimiento, "ENV_FILE": self.env_file})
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
        for variable in VARIABLES_DEL_SEEDER:
            self.assertIn("-e %s " % variable, self.leer(self.log))
        self.assertEqual(self.leer(self.llego),
                         "%s|%s|https://demo.example.test:8444" % (CLAVE_DEMO, CLAVE_ADMIN))

    def test_el_enlace_de_seguimiento_de_los_avisos_sale_de_la_direccion_del_sitio(self):
        # Sin esto, los avisos sembrados en el servidor público enlazaban a localhost:8090.
        self.escribir_env("PUBLICA_URL_GATEWAY=https://demo.example.test:8444\n"
                          "CLIENTE_LIVIANO_BASE_URL=https://demo.example.test/\n")
        r = self.correr()
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("-e SEEDER_SEGUIMIENTO_URL_BASE ", self.leer(self.log))
        self.assertEqual(self.leer(self.seguimiento), "https://demo.example.test/seguimiento")

    def test_el_enlace_de_seguimiento_explicito_gana(self):
        self.escribir_env("PUBLICA_URL_GATEWAY=https://demo.example.test:8444\n"
                          "CLIENTE_LIVIANO_BASE_URL=https://demo.example.test\n"
                          "SEEDER_SEGUIMIENTO_URL_BASE=https://otro.example.test/seguimiento\n")
        r = self.correr()
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertIn("-e SEEDER_SEGUIMIENTO_URL_BASE ", self.leer(self.log))
        self.assertEqual(self.leer(self.seguimiento), "https://otro.example.test/seguimiento")

    def test_sin_la_direccion_del_sitio_el_seeder_usa_su_valor_por_defecto(self):
        r = self.correr()
        self.assertEqual(r.returncode, 0, r.stderr)
        self.assertEqual(self.leer(self.seguimiento), "sin definir")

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

    def desplegar_en_una_copia(self, **extra):
        # desplegar.sh escribe target/swarm/stack.json en su raíz: corre desde una copia.
        copia = os.path.join(self.tmp, "repo", "scripts", "swarm")
        os.makedirs(copia)
        for nombre in ("desplegar.sh", "generar-stack.js"):
            shutil.copy(os.path.join(RAIZ, "scripts", "swarm", nombre), copia)
        self.escribir_env("KC_HOSTNAME=https://demo.example.test:8443\n")
        r = self.correr(script=os.path.join(copia, "desplegar.sh"), **extra)
        self.assertEqual(r.returncode, 0, r.stderr)
        return [l for l in self.leer(self.log).splitlines() if l.startswith("stack deploy")]

    @unittest.skipUnless(shutil.which("node"), "necesita node")
    def test_con_direccion_publica_el_despliegue_suma_el_tercer_archivo(self):
        despliegue = self.desplegar_en_una_copia(DONATRACK_PUBLICA="true")
        self.assertEqual(len(despliegue), 1)
        self.assertIn("-c docker-stack.override.yml -c docker-stack.publica.yml donatrack", despliegue[0])

    @unittest.skipUnless(shutil.which("node"), "necesita node")
    def test_sin_ella_el_despliegue_queda_como_antes(self):
        despliegue = self.desplegar_en_una_copia()
        self.assertEqual(len(despliegue), 1)
        self.assertNotIn("publica", despliegue[0])
        self.assertTrue(despliegue[0].endswith("-c docker-stack.override.yml donatrack"), despliegue[0])


if __name__ == "__main__":
    unittest.main()
