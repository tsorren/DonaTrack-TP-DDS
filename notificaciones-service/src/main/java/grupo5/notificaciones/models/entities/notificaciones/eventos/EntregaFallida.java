package grupo5.notificaciones.models.entities.notificaciones.eventos;

import grupo5.notificaciones.models.entities.notificaciones.Notificacion;
import grupo5.notificaciones.models.entities.notificaciones.TipoEvento;
import grupo5.notificaciones.models.entities.personas.Persona;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;

@Getter
public class EntregaFallida extends EventoDeDonacion {
  private static final String SEPARADOR_MOTIVO = ". Motivo: ";
  private final Persona administracion;
  private final String motivo;
  private final boolean replanificable;

  public EntregaFallida(
      Persona persona,
      Persona entidadBeneficiaria,
      Persona administracion,
      String detalleDonacion,
      String motivo,
      boolean replanificable,
      LocalDateTime fecha) {
    super(persona, entidadBeneficiaria, detalleDonacion, fecha);
    this.administracion = administracion;
    this.motivo = motivo;
    this.replanificable = replanificable;
  }

  @Override
  protected List<Notificacion> crearNotificaciones() {
    Notificacion aDonante =
        new Notificacion(this.getPersona().getId(), this.armarMensajeDonante(), this.getFecha());
    Notificacion aBeneficiario =
        new Notificacion(
            this.getEntidadBeneficiaria().getId(),
            this.armarMensajeBeneficiario(),
            this.getFecha());
    Notificacion aAdmin =
        new Notificacion(this.administracion.getId(), this.armarMensajeAdmin(), this.getFecha());
    return List.of(aDonante, aBeneficiario, aAdmin);
  }

  @Override
  protected String armarMensajeDonante() {
    return "No pudimos entregar tu donación de "
        + getDetalleDonacion()
        + SEPARADOR_MOTIVO
        + motivo
        + "."
        + (replanificable ? " Vamos a reprogramar la entrega." : "");
  }

  @Override
  protected String armarMensajeBeneficiario() {
    return "No pudimos entregarte la donación de "
        + getDetalleDonacion()
        + SEPARADOR_MOTIVO
        + motivo
        + "."
        + (replanificable ? " La entrega será reprogramada." : "");
  }

  private String armarMensajeAdmin() {
    return "Entrega fallida — donante: "
        + getPersona().getDenominacion()
        + ", entidad: "
        + getEntidadBeneficiaria().getDenominacion()
        + ", donación: "
        + getDetalleDonacion()
        + SEPARADOR_MOTIVO
        + motivo
        + ". Replanificada: "
        + (replanificable ? "sí" : "no");
  }

  @Override
  public TipoEvento tipoEvento() {
    return TipoEvento.ENTREGA_FALLIDA;
  }
}
