package grupo5.cliente.puertos;

import java.util.Arrays;
import java.util.Objects;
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

  /**
   * El contenido de la imagen y su tipo (JPEG o PNG). Dos fotos son iguales si tienen los mismos
   * bytes y el mismo tipo: sin redefinirlo, un record compara el arreglo por referencia.
   */
  record Foto(byte[] contenido, MediaType tipo) {

    @Override
    public boolean equals(Object otro) {
      return otro instanceof Foto foto
          && Arrays.equals(contenido, foto.contenido)
          && Objects.equals(tipo, foto.tipo);
    }

    @Override
    public int hashCode() {
      return 31 * Arrays.hashCode(contenido) + Objects.hashCode(tipo);
    }

    @Override
    public String toString() {
      return "Foto[" + (contenido == null ? 0 : contenido.length) + " bytes, " + tipo + "]";
    }
  }
}
