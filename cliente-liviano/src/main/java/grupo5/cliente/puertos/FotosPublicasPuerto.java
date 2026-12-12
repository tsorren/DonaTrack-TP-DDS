package grupo5.cliente.puertos;

import java.util.Optional;
import java.util.UUID;
import org.springframework.http.MediaType;

/**
 * Las fotos de recepción que se pueden mostrar sin sesión: las de una entrega confirmada (lo decide
 * Logística, SPEC-12). Lo implementa el adaptador REST; la maqueta usa sus imágenes de ejemplo.
 */
public interface FotosPublicasPuerto {

  /** La foto, o vacío si no existe o no es pública. */
  Optional<Foto> leer(UUID entrega, UUID foto);

  /** El contenido de la imagen y su tipo (JPEG o PNG). */
  record Foto(byte[] contenido, MediaType tipo) {}
}
