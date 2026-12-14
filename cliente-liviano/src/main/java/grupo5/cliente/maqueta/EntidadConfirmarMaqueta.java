package grupo5.cliente.maqueta;

import grupo5.cliente.puertos.EntidadConfirmarPuerto;
import grupo5.cliente.vistas.EntidadEntregaVista;
import grupo5.cliente.vistas.RecibidasVista.Recibida;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Las dos entregas que esperan en la puerta del Comedor Barrio Ejemplo: las lentejas (hoy) y la
 * ropa (ayer, de quien ocultó su nombre: figura como Donante Sostenedor). {@code foto} es el nombre
 * de la foto de ejemplo, no una dirección: Recepción confirmada muestra en su lugar una escena
 * "Foto de ejemplo". Confirmar no guarda nada: en la maqueta el formulario lo atiende
 * SitioController.
 */
@Component
@ConditionalOnProperty(
    name = "cliente.datos.entidad",
    havingValue = "maqueta",
    matchIfMissing = true)
class EntidadConfirmarMaqueta implements EntidadConfirmarPuerto {

  private static final List<String> MOTIVOS = List.of("incompleta", "danada", "otro");

  private static final List<EntidadEntregaVista> ENTREGAS =
      List.of(
          new EntidadEntregaVista(
              "lentejas",
              "lentejas secas",
              "Lentejas secas, 15 kg",
              "15 kg",
              "Hoy, 14:30",
              "Hoy, 18:20",
              "Llegó hoy a las 18:20.",
              "Llegaron hoy a las 18:20.",
              "0001-00004521",
              "cat-alimentos",
              "Alimentos",
              "Lentejas secas, 40 kg, hasta el 31 de octubre.",
              "Van 10 kg recibidos.",
              "Tu necesidad de lentejas secas: 25 de 40 kg recibidos, hasta el 31 de octubre.",
              "Distribuidora Ejemplo SA",
              null,
              null,
              "lentejas-1",
              "15 de octubre de 2026, 18:45",
              15,
              "kg",
              true,
              "12 de 15 kg",
              "Dos bolsas rotas.",
              "12 de octubre, 10:00",
              "13 de octubre, 11:00",
              "14 de octubre, 9:10",
              null),
          new EntidadEntregaVista(
              "ropa",
              "ropa de abrigo",
              "Ropa de abrigo, 10 unidades",
              "10 unidades",
              "Ayer, 15:50",
              "Ayer, 17:10",
              "Llegó ayer a las 17:10.",
              "Llegó ayer a las 17:10.",
              "0001-00004498",
              "cat-ropa",
              "Ropa",
              "Ropa de abrigo, 30 unidades, hasta el 15 de noviembre.",
              "Van 5 unidades recibidas.",
              "Tu necesidad de ropa de abrigo: 15 de 30 unidades recibidas, hasta el 15 de"
                  + " noviembre.",
              null,
              "Sostenedor",
              null,
              "ropa-1",
              "15 de octubre de 2026, 18:50",
              10,
              "unidades",
              false,
              "8 de 10 unidades",
              "Faltaba una caja.",
              "11 de octubre, 9:30",
              "12 de octubre, 16:00",
              "13 de octubre, 10:15",
              null));

  @Override
  public List<EntidadEntregaVista> entregas(UUID entidad, String pedida) {
    return ENTREGAS;
  }

  /**
   * Recepción confirmada: en el ejemplo se confirman las lentejas primero, y queda la ropa en la
   * puerta; después de la ropa, ninguna. La maqueta no guarda el acta: el problema asentado es el
   * {@code motivo} que trae la respuesta.
   */
  @Override
  public List<EntidadEntregaVista> confirmada(UUID entidad, String pedida, String motivo) {
    // "Ver lo que quedó asentado" desde las recibidas (claves r…): la entrega sale de los datos de
    // la lista; lo que la lista no tiene (remito, fechas de los pasos) va vacío, no se inventa. Las
    // dos de la puerta siguen para ofrecer la próxima.
    Optional<EntidadEntregaVista> recibida =
        RecibidasMaqueta.recibidaPorClave(pedida).map(EntidadConfirmarMaqueta::asentada);
    if (recibida.isPresent()) {
      List<EntidadEntregaVista> conLaRecibida = new ArrayList<>(List.of(recibida.get()));
      conLaRecibida.addAll(ENTREGAS);
      return conLaRecibida;
    }
    List<EntidadEntregaVista> entregas =
        "ropa".equals(pedida) ? List.of(ENTREGAS.getLast()) : ENTREGAS;
    if (motivo == null || !MOTIVOS.contains(motivo)) {
      return entregas;
    }
    List<EntidadEntregaVista> conProblema = new ArrayList<>(entregas);
    conProblema.set(0, conProblema(entregas.getFirst(), motivo));
    return conProblema;
  }

  private static EntidadEntregaVista asentada(Recibida r) {
    return new EntidadEntregaVista(
        r.clave(),
        r.nombre().toLowerCase(Locale.ROOT),
        r.nombre() + ", " + r.cuanto(),
        r.cuanto(),
        null,
        null,
        null,
        null,
        null,
        r.categoria(),
        r.categoriaNombre(),
        r.pedidoNombre(),
        null,
        null,
        r.dono(),
        null,
        null,
        r.foto(),
        r.dia() + " de octubre de 2026",
        null,
        null,
        false,
        null,
        null,
        null,
        null,
        null,
        null);
  }

  private static EntidadEntregaVista conProblema(EntidadEntregaVista e, String motivo) {
    return new EntidadEntregaVista(
        e.clave(),
        e.nombre(),
        e.titulo(),
        e.cantidad(),
        e.salio(),
        e.llego(),
        e.llegoFrase(),
        e.llegaron(),
        e.remito(),
        e.categoria(),
        e.categoriaTexto(),
        e.pedido(),
        e.recibido(),
        e.pedidoDespues(),
        e.dono(),
        e.donoCategoria(),
        e.donoTipo(),
        e.foto(),
        e.confirmo(),
        e.salida(),
        e.unidad(),
        e.decimales(),
        e.llegoMenos(),
        e.detalle(),
        e.registrada(),
        e.asignada(),
        e.preparada(),
        motivo);
  }

  @Override
  public String hoy() {
    return "15 de octubre de 2026";
  }

  @Override
  public void confirmar(UUID entidad, String clave, Acta acta) {
    // En la maqueta no se guarda nada.
  }
}
