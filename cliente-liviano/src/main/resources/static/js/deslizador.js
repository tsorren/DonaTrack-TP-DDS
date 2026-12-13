// deslizador (pulido del 2026-12-12, opción A de "Somos nosotros"): el recorrido que se mira de a un
// paso (templates/componentes/deslizador.html). Estado que no sale del navegador: qué paso se ve. Los
// datos de cada paso (nombre, detalle, dibujo y su texto alternativo) los trae el servidor en los
// data-* de cada número; acá solo se copian a la escena. Sin JavaScript se ve el paso 1 y la lista de
// los pasos; con él aparece el selector (input range), que anda con las flechas, Inicio y Fin.
// Se carga antes que Alpine (templates/interaccion.html) y registra el componente con alpine:init.
// Sin movimiento propio: el cambio de paso es inmediato, así que no depende de "reducir movimiento".
document.addEventListener("alpine:init", () => {
  Alpine.data("deslizador", () => {
    // En un manejador, this.$el es el elemento con la directiva: la raíz se guarda al iniciar.
    let raiz = null;
    const numeros = () => Array.from(raiz.querySelectorAll("[data-paso]"));

    return {
      init() {
        raiz = this.$el;
        this.$refs.rango.hidden = false;
        this.$refs.rotulo.hidden = false;
      },
      mostrar(n) {
        const lista = numeros();
        const elegido = lista[n - 1];
        if (!elegido) return;
        const total = lista.length;
        const nombre = elegido.dataset.nombre;
        this.$refs.dibujo.src = elegido.dataset.dibujo;
        this.$refs.dibujo.alt = elegido.dataset.alt;
        this.$refs.paso.textContent = `Paso ${n} de ${total}`;
        this.$refs.nombre.textContent = nombre;
        this.$refs.detalle.textContent = elegido.dataset.detalle;
        this.$refs.rango.value = String(n);
        this.$refs.rango.setAttribute("aria-valuetext", `Paso ${n} de ${total}: ${nombre}`);
        lista.forEach((numero) => {
          if (numero === elegido) numero.setAttribute("aria-current", "step");
          else numero.removeAttribute("aria-current");
        });
      },
      // El selector se movió (mouse, toque o teclado).
      mover() {
        this.mostrar(Number(this.$refs.rango.value));
      },
      // Se tocó un número.
      ir(evento) {
        this.mostrar(Number(evento.currentTarget.dataset.paso));
      },
    };
  });
});
