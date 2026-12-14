package grupo5.cliente.vistas;

import java.time.LocalDate;
import java.util.List;

/**
 * Necesidades de la entidad (RF-10). {@code al}, el día de la lectura ("15 de octubre de 2026");
 * {@code hoy} y {@code hoyTexto}, el mismo para la fecha mínima de Publicar ("2026-10-15", "15 de
 * octubre"); {@code todas}, las vigentes; {@code rubros}, los canteros por categoría; {@code
 * terminadas}, las cumplidas, terminadas y dadas de baja; {@code catalogo}, lo que se puede pedir;
 * {@code aConfirmar}, la clave de la primera entrega que espera en la puerta, y {@code
 * conProblema}, la de la primera necesidad con una entrega con problema (o null).
 */
public record EntidadNecesidadesVista(
    String al,
    String hoy,
    String hoyTexto,
    List<Necesidad> todas,
    List<Rubro> rubros,
    List<Terminada> terminadas,
    List<Grupo> catalogo,
    String aConfirmar,
    String conProblema) {

  /** Los grupos de la lista, en orden (los de {@link Necesidad#GRUPOS}), para la plantilla. */
  public List<String> grupos() {
    return Necesidad.GRUPOS;
  }

  /**
   * Una necesidad vigente. {@code clave} la nombra en la dirección y en los ids; {@code id} y
   * {@code version}, los de Donaciones para cambiarla o darla de baja (null en la maqueta). {@code
   * valor}, lo recibido (del período en curso, si se repite), o null si no se sabe; {@code max}, lo
   * que pide; {@code enCamino}, cuánto viene en camino o por salir, en la misma unidad (la segunda
   * barra, más tenue, de la prueba ABC de Necesidades, 2.3 A). {@code cambio} y {@code cambiada},
   * el cartel y la marca del último cambio, o null. {@code puerta}, {@code camino} y {@code
   * problema}, cuántas entregas hay de cada una. {@code cuando}, el grupo en el que va en la lista
   * (prueba ABC de Necesidades, 2.2 B, 2026-12-13): {@code semana} (vence en 7 días o menos),
   * {@code mes} (vence este mes), {@code despues} (vence más adelante o no tiene fecha) o {@code
   * repite}.
   *
   * <p>Desde R11-43 {@code entregas} y {@code donaron} son como mucho las {@value #MUESTRA} más
   * urgentes y las {@value #MUESTRA} más recientes: las cifras ({@code puerta}, {@code camino},
   * {@code problema}, {@code salieron}, {@code noSalieron}, {@code noLlegaron} y {@code recibidas})
   * las cuenta Donaciones, no el largo de esas listas.
   */
  public record Necesidad(
      String clave,
      String id,
      Long version,
      String nombre,
      String categoria,
      String rubro,
      String unidad,
      String plazo,
      String faltan,
      String repite,
      String cuando,
      Integer valor,
      int max,
      int enCamino,
      String cambio,
      String cambiada,
      String motivo,
      int puerta,
      int camino,
      int problema,
      List<Entrega> entregas,
      List<Donacion> donaron,
      String desde,
      List<Periodo> periodos,
      int salieron,
      int noSalieron,
      int noLlegaron,
      int recibidas) {

    /** Cuántas entregas y cuántos donantes se muestran de cada necesidad (R11-43). */
    public static final int MUESTRA = 3;

    /** Con las listas completas (la maqueta): las cifras salen de ellas. */
    @SuppressWarnings("java:S107") // Es la forma corta del record: los mismos campos que ya tenía.
    public Necesidad(
        String clave,
        String id,
        Long version,
        String nombre,
        String categoria,
        String rubro,
        String unidad,
        String plazo,
        String faltan,
        String repite,
        String cuando,
        Integer valor,
        int max,
        int enCamino,
        String cambio,
        String cambiada,
        String motivo,
        int puerta,
        int camino,
        int problema,
        List<Entrega> entregas,
        List<Donacion> donaron,
        String desde,
        List<Periodo> periodos) {
      this(
          clave,
          id,
          version,
          nombre,
          categoria,
          rubro,
          unidad,
          plazo,
          faltan,
          repite,
          cuando,
          valor,
          max,
          enCamino,
          cambio,
          cambiada,
          motivo,
          puerta,
          camino,
          problema,
          entregas,
          donaron,
          desde,
          periodos,
          contar(entregas, "en-camino"),
          contar(entregas, "pendiente"),
          contar(entregas, "con-problema"),
          donaron.size());
    }

    /** Los grupos de {@code cuando}, en el orden de la lista. */
    public static final List<String> GRUPOS = List.of("semana", "mes", "repite", "despues");

    /**
     * El grupo de una necesidad según cuándo vence: {@code repite} si se repite; si no, {@code
     * semana} (en 7 días o menos), {@code mes} (en el mes de hoy) o {@code despues}.
     */
    public static String cuando(LocalDate hoy, LocalDate hasta, boolean repite) {
      if (repite) {
        return "repite";
      }
      if (hasta == null) {
        return "despues";
      }
      if (!hasta.isAfter(hoy.plusDays(7))) {
        return "semana";
      }
      return hasta.getMonth() == hoy.getMonth() && hasta.getYear() == hoy.getYear()
          ? "mes"
          : "despues";
    }

    /** Si hay más entregas en curso que las que se muestran. */
    public boolean hayMasEntregas() {
      return puerta + camino + problema > entregas.size();
    }

    /** Si hay más recibidas que los donantes que se muestran. */
    public boolean hayMasRecibidas() {
      return recibidas > donaron.size();
    }

    private static int contar(List<Entrega> entregas, String tono) {
      return (int) entregas.stream().filter(e -> tono.equals(e.tono())).count();
    }
  }

  /**
   * Una entrega para la necesidad: {@code tono}, el del sello ({@code puerta}, {@code en-camino},
   * {@code pendiente} o {@code con-problema}); {@code confirmar}, la clave para confirmarla, o
   * null.
   */
  public record Entrega(String cuanto, String tono, String texto, String confirmar) {}

  /**
   * Quién donó: {@code quien}, null si ocultó su nombre, con {@code categoriaDonante} (la del
   * ranking) o null y {@code tipo} ({@code empresa} o null).
   */
  public record Donacion(
      String quien, String categoriaDonante, String tipo, String cuanto, String cuando) {}

  /**
   * Un período: {@code tono} es {@code curso}, {@code todo}, {@code parte} o {@code nada}; {@code
   * fechas}, solo en el que está en curso; {@code max}, su objetivo, o null si es el de la
   * necesidad.
   */
  public record Periodo(
      String nombre,
      String fechas,
      String recibido,
      String tono,
      String estado,
      Integer valor,
      Integer max) {}

  /** Un cantero: {@code clave} para su id; {@code icono}, el del sprite, o null. */
  public record Rubro(String clave, String nombre, String icono) {}

  /** Una cumplida o terminada: {@code titulo} en negrita ("Útiles escolares · 30 unidades"). */
  public record Terminada(String titulo, String texto) {}

  /** Un grupo de lo que se puede pedir, con sus opciones. */
  public record Grupo(String nombre, List<Opcion> opciones) {}

  /**
   * Una opción de Qué hace falta: {@code id}, la subcategoría (null en la maqueta); {@code
   * elegida}, la que vuelve elegida con el error de datos.
   */
  public record Opcion(String id, String texto, boolean elegida) {}
}
