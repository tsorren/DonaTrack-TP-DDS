package grupo5.cliente.puertos;

import grupo5.cliente.vistas.PublicoCifra;
import grupo5.cliente.vistas.PublicoEntregas;
import java.util.List;

/**
 * Lo que leen las páginas públicas, sin sesión. Lo implementan la maqueta y el adaptador REST;
 * {@code cliente.datos.publico} elige cuál.
 */
public interface PublicoPuerto {

  /** Las tres cifras de la portada. */
  List<PublicoCifra> cifrasDePortada();

  /** Las tres cifras de Nosotros. */
  List<PublicoCifra> cifrasDeNosotros();

  /** El período "Último año" de Entregas ({@code ?periodo=anio}). */
  String ANIO = "anio";

  /** Las entregas confirmadas con su foto del último mes (Entregas confirmadas). */
  PublicoEntregas entregasConfirmadas();

  /**
   * Las entregas confirmadas del período: {@link #ANIO}, las del último año; cualquier otro valor,
   * las del último mes (la semana sale de ellas). La lista llega hasta 50; {@code rangoMes} es el
   * rango del período traído. Sin un período propio, las del mes.
   */
  default PublicoEntregas entregasConfirmadas(String periodo) {
    return entregasConfirmadas();
  }
}
