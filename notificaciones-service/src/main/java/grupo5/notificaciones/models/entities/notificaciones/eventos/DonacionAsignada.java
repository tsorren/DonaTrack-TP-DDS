package grupo5.notificaciones.models.entities.notificaciones.eventos;

import grupo5.notificaciones.models.entities.notificaciones.TipoEvento;
import grupo5.notificaciones.models.entities.personas.Persona;
import java.time.LocalDateTime;

public class DonacionAsignada extends EventoDeDonacion {
  public DonacionAsignada(
      Persona persona, Persona entidadBeneficiaria, String detalleDonacion, LocalDateTime fecha) {
    super(persona, entidadBeneficiaria, detalleDonacion, fecha);
  }

  @Override
  protected String armarMensajeDonante() {
    return "Tu donación de "
        + getDetalleDonacion()
        + " fue asignada a "
        + getEntidadBeneficiaria().getDenominacion()
        + ".";
  }

  @Override
  protected String armarMensajeBeneficiario() {
    return "Te asignamos una donación de "
        + getPersona().getDenominacion()
        + ": "
        + getDetalleDonacion()
        + ".";
  }

  @Override
  public TipoEvento tipoEvento() {
    return TipoEvento.DONACION_ASIGNADA;
  }
}
