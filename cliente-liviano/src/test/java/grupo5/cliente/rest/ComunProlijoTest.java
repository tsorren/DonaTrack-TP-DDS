package grupo5.cliente.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Los textos que llegan de las APIs se muestran sin el espacio que Donaciones deja al final de cada
 * bien: ni «Shampoo , 11 unidades» ni «Silla escolar . Motivo».
 */
class ComunProlijoTest {

  @ParameterizedTest
  @CsvSource(
      delimiter = '|',
      ignoreLeadingAndTrailingWhitespace = false,
      value = {
        "Shampoo familiar de 930 ml |Shampoo familiar de 930 ml",
        "donación: Silla escolar de madera . Motivo: nadie en la sede|donación: Silla escolar de madera. Motivo: nadie en la sede",
        "Banana ecuatoriana , 16 kg: no pudo llegar|Banana ecuatoriana, 16 kg: no pudo llegar",
        "Frazadas  de polar ; 3 unidades|Frazadas de polar; 3 unidades",
        "Comprobante de entrega: 18/11/2026 14:47 - camión AD789KM|Comprobante de entrega: 18/11/2026 14:47 - camión AD789KM",
        "Curso de .NET y pesa .5 kg :)|Curso de .NET y pesa .5 kg :)",
        "Llegó todo , gracias .|Llegó todo, gracias.",
        "Seguí el recorrido: http://localhost:8090/donante-seguimiento|Seguí el recorrido: http://localhost:8090/donante-seguimiento",
      })
  void sacaElEspacioAntesDelSignoYLosRepetidos(String llega, String seMuestra) {
    assertEquals(seMuestra, Comun.prolijo(llega));
  }

  @Test
  void elSignoSeguidoDeUnSaltoDeLineaTambienCierra() {
    assertEquals("Llegó todo.\nGracias, vecinos", Comun.prolijo("Llegó todo .\nGracias , vecinos"));
  }

  @Test
  void sinTextoNoInventaNada() {
    assertNull(Comun.prolijo(null));
    assertEquals("", Comun.prolijo("   "));
  }

  @Test
  void laDescripcionDeUnaDonacionYLaDeUnBienLleganLimpias() {
    DonacionesApi.Donacion donacion =
        new DonacionesApi.Donacion(
            null,
            "Pizarrón blanco de 120 x 80 ",
            null,
            null,
            null,
            null,
            3,
            null,
            null,
            null,
            null,
            null);
    DonacionesApi.Bien bien = new DonacionesApi.Bien("Arroz largo fino ", null, null, null);

    assertEquals("Pizarrón blanco de 120 x 80", donacion.descripcion());
    assertEquals("Arroz largo fino", bien.descripcion());
  }

  @Test
  void elMensajeDeUnAvisoLlegaLimpio() {
    NotificacionesApi.Notificacion aviso =
        new NotificacionesApi.Notificacion(
            null,
            "Entrega fallida: Silla escolar de madera . Motivo: nadie",
            null,
            null,
            null,
            null,
            null);

    assertEquals("Entrega fallida: Silla escolar de madera. Motivo: nadie", aviso.mensaje());
  }
}
