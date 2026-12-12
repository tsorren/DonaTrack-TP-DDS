package grupo5.cliente.web;

import grupo5.cliente.puertos.FotosPublicasPuerto;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

/**
 * La foto de una entrega confirmada, para las páginas públicas ({@code /fotos/{entrega}/{foto}}).
 * El navegador se la pide al cliente liviano, que la trae de Logística: qué fotos son públicas lo
 * decide Logística. Sin el adaptador (la maqueta) o sin foto, 404.
 */
@Controller
public class FotosController {

  private static final Duration EN_CACHE = Duration.ofHours(1);

  private final ObjectProvider<FotosPublicasPuerto> fotos;

  FotosController(ObjectProvider<FotosPublicasPuerto> fotos) {
    this.fotos = fotos;
  }

  @GetMapping("/fotos/{entrega}/{foto}")
  ResponseEntity<byte[]> foto(@PathVariable UUID entrega, @PathVariable UUID foto) {
    FotosPublicasPuerto puerto = fotos.getIfAvailable();
    return (puerto == null
            ? Optional.<FotosPublicasPuerto.Foto>empty()
            : puerto.leer(entrega, foto))
        .map(
            f ->
                ResponseEntity.ok()
                    .contentType(f.tipo())
                    .cacheControl(CacheControl.maxAge(EN_CACHE).cachePublic())
                    .header("X-Content-Type-Options", "nosniff")
                    .body(f.contenido()))
        .orElseGet(() -> ResponseEntity.notFound().build());
  }
}
