package grupo5.cliente.vistas;

import static org.assertj.core.api.Assertions.assertThat;

import grupo5.cliente.vistas.EntidadNecesidadesVista.Necesidad;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** El grupo de cada necesidad según cuándo vence (prueba ABC de Necesidades, 2.2 B). */
class EntidadNecesidadesVistaTest {

  private static final LocalDate HOY = LocalDate.of(2026, 10, 15);

  @Test
  void laQueSeRepiteVaConLasQueSeRepiten() {
    assertThat(Necesidad.cuando(HOY, HOY.plusDays(2), true)).isEqualTo("repite");
  }

  @Test
  void laQueVenceEnUnaSemanaOMenosVaEnEstaSemana() {
    assertThat(Necesidad.cuando(HOY, HOY, false)).isEqualTo("semana");
    assertThat(Necesidad.cuando(HOY, HOY.plusDays(7), false)).isEqualTo("semana");
  }

  @Test
  void laQueVenceDespuesDeLaSemanaPeroEsteMesVaEnEsteMes() {
    assertThat(Necesidad.cuando(HOY, HOY.plusDays(8), false)).isEqualTo("mes");
    assertThat(Necesidad.cuando(HOY, LocalDate.of(2026, 10, 31), false)).isEqualTo("mes");
  }

  @Test
  void laQueVenceOtroMesOSinFechaVaMasAdelante() {
    assertThat(Necesidad.cuando(HOY, LocalDate.of(2026, 11, 15), false)).isEqualTo("despues");
    assertThat(Necesidad.cuando(HOY, LocalDate.of(2027, 10, 20), false)).isEqualTo("despues");
    assertThat(Necesidad.cuando(HOY, null, false)).isEqualTo("despues");
  }
}
