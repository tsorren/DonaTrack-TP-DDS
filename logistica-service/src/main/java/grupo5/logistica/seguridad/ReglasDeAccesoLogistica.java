package grupo5.logistica.seguridad;

import grupo5.common.seguridad.ReglasDeAcceso;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Rutas de Logística que no piden token: el mapa de entregas de la portada (RF-02) y la lectura de
 * una foto de recepción, que el navegador pide sin token. Si la foto se entrega o no lo decide la
 * regla del endpoint: {@link Acceso#VER_LA_FOTO_PUBLICADA_O_DE_SU_ENTREGA}.
 */
@Component
public class ReglasDeAccesoLogistica implements ReglasDeAcceso {

  @Override
  public List<String> rutasPublicas() {
    return List.of("/api/entregas/mapa", "/api/entregas/*/fotos/*");
  }
}
