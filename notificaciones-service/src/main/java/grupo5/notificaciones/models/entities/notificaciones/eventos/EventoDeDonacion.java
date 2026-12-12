package grupo5.notificaciones.models.entities.notificaciones.eventos;

import grupo5.common.exceptions.ErrorCatalog;
import grupo5.common.exceptions.ValidationException;
import grupo5.notificaciones.models.entities.notificaciones.Notificacion;
import grupo5.notificaciones.models.entities.personas.Persona;
import java.time.LocalDateTime;
import java.util.List;
import lombok.Getter;

@Getter
public abstract class EventoDeDonacion extends EventoNotificable {
  private final Persona entidadBeneficiaria;
  private final String detalleDonacion;

  protected EventoDeDonacion(
      Persona persona, Persona entidadBeneficiaria, String detalleDonacion, LocalDateTime fecha) {
    super(persona, fecha);
    if (entidadBeneficiaria == null) {
      throw new ValidationException(ErrorCatalog.ARGUMENTO_NULO);
    }
    if (detalleDonacion == null) {
      throw new ValidationException(ErrorCatalog.ARGUMENTO_NULO);
    }
    this.entidadBeneficiaria = entidadBeneficiaria;
    // Donaciones manda la descripción con un espacio al final: sin él, el aviso no queda «leche .»
    this.detalleDonacion = detalleDonacion.strip();
  }

  @Override
  protected List<Notificacion> crearNotificaciones() {
    Notificacion notificacionDonante =
        new Notificacion(this.getPersona().getId(), this.armarMensajeDonante(), this.getFecha());

    Notificacion notificacionBeneficiario =
        new Notificacion(
            this.entidadBeneficiaria.getId(), this.armarMensajeBeneficiario(), this.getFecha());

    return List.of(notificacionDonante, notificacionBeneficiario);
  }

  protected abstract String armarMensajeDonante();

  protected abstract String armarMensajeBeneficiario();
}
