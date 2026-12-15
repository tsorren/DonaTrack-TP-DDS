package grupo5.cliente.puertos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

import grupo5.cliente.puertos.FotosPublicasPuerto.Foto;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

/** La foto se compara por su contenido, no por la referencia del arreglo. */
class FotosPublicasPuertoTest {

  @Test
  void dosFotosConLosMismosBytesYElMismoTipoSonIguales() {
    Foto una = new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG);
    Foto otra = new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG);

    assertEquals(una, otra);
    assertEquals(una.hashCode(), otra.hashCode());
  }

  @Test
  void conOtrosBytesOConOtroTipoSonDistintas() {
    Foto foto = new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG);

    assertNotEquals(foto, new Foto(new byte[] {1, 2, 4}, MediaType.IMAGE_PNG));
    assertNotEquals(foto, new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_JPEG));
  }

  @Test
  void elTextoDiceElTamanioYElTipoSinVolcarLosBytes() {
    assertEquals(
        "Foto[3 bytes, image/png]", new Foto(new byte[] {1, 2, 3}, MediaType.IMAGE_PNG).toString());
  }
}
