package grupo5.logistica.seguridad;

import grupo5.common.seguridad.Actor;
import grupo5.logistica.services.IEntregasService;
import grupo5.logistica.services.IRutasService;
import grupo5.logistica.services.impl.FotosRecepcionService;
import java.util.UUID;
import org.springframework.stereotype.Component;

/**
 * Dueño de cada recurso, para {@code principal.puedeOperarSobre(@duenioDe.entrega(#id))}. Un
 * recurso inexistente no tiene dueño ({@code null}): quien no es admin recibe 403, igual que con
 * uno ajeno, y no puede averiguar qué ids existen. También dice si una foto de recepción ya no
 * tiene dueño que la restrinja, porque la entrega se confirmó con ella.
 */
@Component("duenioDe")
public class DuenioDe {

  private final IEntregasService entregas;
  private final IRutasService rutas;
  private final FotosRecepcionService fotos;

  public DuenioDe(IEntregasService entregas, IRutasService rutas, FotosRecepcionService fotos) {
    this.entregas = entregas;
    this.rutas = rutas;
    this.fotos = fotos;
  }

  /** La entrega es de su beneficiaria. */
  public UUID entrega(UUID id) {
    return entregas.beneficiariaDe(id).orElse(null);
  }

  /** La foto es pública desde que la entrega se confirmó con ella (ADR-E6-08, HB-13). */
  public boolean fotoPublicada(UUID id, UUID fotoId) {
    return fotos.publicada(id, fotoId);
  }

  /** La entrega de una donación es de su donante (solo se conoce si llegó por mensajería). */
  public UUID donacion(UUID idDonacion) {
    return entregas.donanteDeDonacion(idDonacion).orElse(null);
  }

  /** Una ruta es de quien tenga en ella una entrega, como donante o como beneficiaria. */
  public boolean ruta(UUID id, Actor actor) {
    return rutas.organizacionesDe(id).stream().anyMatch(actor::puedeOperarSobre);
  }
}
