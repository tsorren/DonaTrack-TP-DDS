package grupo5.notificaciones.models.entities.notificaciones.eventos;

import grupo5.notificaciones.models.entities.notificaciones.TipoEvento;
import grupo5.notificaciones.models.entities.personas.Persona;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import lombok.Getter;

@Getter
public class DonacionRecibida extends EventoDeDonacion {

  private static final DateTimeFormatter FORMATO_COMPROBANTE =
      DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  /** La hora del comprobante se escribe como la lee quien recibe el aviso. */
  private static final ZoneId ZONA_DEL_COMPROBANTE = ZoneId.of("America/Argentina/Buenos_Aires");

  private final String patenteCamion;

  public DonacionRecibida(
      Persona persona,
      Persona entidadBeneficiaria,
      String detalleDonacion,
      String patenteCamion,
      LocalDateTime fecha) {
    super(persona, entidadBeneficiaria, detalleDonacion, fecha);
    this.patenteCamion = patenteCamion;
  }

  @Override
  protected String armarMensajeDonante() {
    return "¡Gracias! "
        + getEntidadBeneficiaria().getDenominacion()
        + " recibió tu donación de "
        + getDetalleDonacion()
        + ". "
        + armarComprobante();
  }

  @Override
  protected String armarMensajeBeneficiario() {
    return "Ya llegó a tu sede la donación de " + getDetalleDonacion() + ". " + armarComprobante();
  }

  /**
   * La fecha del evento viaja sin zona y en la hora del servicio que la emite, que en los
   * contenedores es UTC: el comprobante la pasa a la hora de Buenos Aires.
   */
  private String armarComprobante() {
    return "Comprobante de entrega: "
        + getFecha()
            .atOffset(ZoneOffset.UTC)
            .atZoneSameInstant(ZONA_DEL_COMPROBANTE)
            .format(FORMATO_COMPROBANTE)
        + " - camión "
        + patenteCamion;
  }

  @Override
  public TipoEvento tipoEvento() {
    return TipoEvento.DONACION_RECIBIDA;
  }
}
