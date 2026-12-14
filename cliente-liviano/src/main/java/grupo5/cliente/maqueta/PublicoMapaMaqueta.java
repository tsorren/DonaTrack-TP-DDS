package grupo5.cliente.maqueta;

import grupo5.cliente.puertos.PublicoMapaPuerto;
import grupo5.cliente.vistas.PublicoMapaVista;
import grupo5.cliente.vistas.PublicoMapaVista.Entrega;
import grupo5.cliente.vistas.PublicoMapaVista.Estacion;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/**
 * Las diez entregas confirmadas de ejemplo (ficha raices-publico-navegable.md, 6.3), en los cinco
 * puntos del mapa que escribía {@code datos-publicos}: un punto sintético por barrio de la ciudad,
 * nunca una dirección. "Hoy" es el 15 de octubre de 2026. El filtro y los estados ({@code
 * ?escenario=}) los muestra la plantilla. Con {@code ?escenario=muchas} (R11-19) suma nueve
 * entidades sintéticas más, para ver la lista en dos páginas; los datos de siempre no cambian.
 */
@Component
@ConditionalOnProperty(
    name = "cliente.datos.publico",
    havingValue = "maqueta",
    matchIfMissing = true)
class PublicoMapaMaqueta implements PublicoMapaPuerto {

  private static final String COMEDOR = "Comedor Barrio Ejemplo";
  private static final String ESCUELA = "Escuela Ejemplo N.º 12";
  private static final String MERENDERO = "Merendero Ejemplo Sur";
  private static final String HOGAR = "Hogar Casa Ejemplo";
  private static final String BIBLIOTECA = "Biblioteca Popular Ejemplo";
  private static final String ALIMENTOS = "alimentos";
  private static final String ROPA = "ropa";
  private static final String MUEBLES = "muebles";
  private static final String FOTO_COMEDOR = "/img/ejemplo-entrega.svg";
  private static final String FOTO_ROPA = "/img/ejemplo-entrega-ropa.svg";
  private static final String FOTO_SILLAS = "/img/ejemplo-entrega-sillas.svg";
  private static final String ALT_COMEDOR = "Cajas con la donación junto a la puerta del comedor";
  private static final String ALT_ROPA_COMEDOR =
      "Bolsas con ropa de abrigo junto a la puerta del comedor";
  private static final String ROPA_DE_ABRIGO = "Ropa de abrigo, ";
  private static final String LECHE_EN_POLVO = "Leche en polvo";
  private static final String SILLAS = "Sillas";
  private static final String ANIO = "2026";

  private static final PublicoMapaVista MAPA =
      new PublicoMapaVista(
          List.of(
              new Estacion(
                  "comedor",
                  1,
                  -34.6418,
                  -58.4291,
                  COMEDOR,
                  "Barrio Ejemplo",
                  List.of(
                      "Lentejas secas",
                      "Arroz",
                      "Aceite de girasol",
                      LECHE_EN_POLVO,
                      "Ropa de abrigo"),
                  List.of(
                      alimentos("Lentejas secas, 10 kg", "10"),
                      alimentos("Arroz, 5 kg", "09"),
                      entrega(
                          ROPA_DE_ABRIGO + "5 unidades",
                          ROPA,
                          "08",
                          COMEDOR,
                          FOTO_ROPA,
                          ALT_ROPA_COMEDOR),
                      alimentos(LECHE_EN_POLVO + ", 12 unidades", "06"),
                      alimentos("Fideos secos, 8 kg", "05"),
                      alimentos("Arroz, 10 kg", "02"))),
              new Estacion(
                  "escuela",
                  2,
                  -34.6052,
                  -58.3846,
                  ESCUELA,
                  "Centro Ejemplo",
                  List.of(SILLAS, "Útiles escolares"),
                  List.of(
                      entrega(
                          "Sillas, 6 unidades",
                          MUEBLES,
                          "14",
                          ESCUELA,
                          FOTO_SILLAS,
                          "Sillas apiladas en un aula"))),
              new Estacion(
                  "merendero",
                  3,
                  -34.6683,
                  -58.4067,
                  MERENDERO,
                  "Ejemplo Sur",
                  List.of("Galletitas", LECHE_EN_POLVO),
                  List.of(
                      entrega(
                          ROPA_DE_ABRIGO + "12 prendas",
                          ROPA,
                          "09",
                          MERENDERO,
                          FOTO_ROPA,
                          "Bolsas con ropa de abrigo junto a la puerta del merendero"))),
              new Estacion(
                  "hogar",
                  4,
                  -34.6287,
                  -58.4622,
                  HOGAR,
                  "Parque Ejemplo",
                  List.of("Frazadas"),
                  List.of(
                      entrega(
                          "Frazadas, 10 unidades",
                          ROPA,
                          "07",
                          HOGAR,
                          FOTO_ROPA,
                          "Bolsas con frazadas junto a la puerta del hogar"))),
              new Estacion(
                  "biblioteca",
                  5,
                  -34.6561,
                  -58.4935,
                  BIBLIOTECA,
                  "Villa Ejemplo",
                  List.of(SILLAS),
                  List.of(
                      new Entrega(
                          "Sillas, 4 unidades",
                          MUEBLES,
                          "Muebles",
                          "22 de septiembre",
                          ANIO,
                          "2026-09-22",
                          BIBLIOTECA,
                          FOTO_SILLAS,
                          "Sillas apiladas en la sala de lectura")))),
          "del 16 de septiembre al 15 de octubre de 2026",
          "15 de octubre de 2026, 14:30",
          true,
          true,
          null);

  /** Una entidad sintética del escenario {@code muchas}. */
  private record Otra(String nombre, String barrio) {}

  /** Los barrios sintéticos del escenario {@code muchas}. */
  private static final List<Otra> OTRAS =
      List.of(
          new Otra("Comedor Ejemplo Norte", "Norte Ejemplo"),
          new Otra("Merendero Ejemplo Oeste", "Oeste Ejemplo"),
          new Otra("Club Ejemplo del Barrio", "Barrio Ejemplo Dos"),
          new Otra("Hogar Ejemplo Esperanza", "Parque Ejemplo Dos"),
          new Otra("Escuela Ejemplo N.º 30", "Centro Ejemplo Dos"),
          new Otra("Comedor Ejemplo Ribera", "Ribera Ejemplo"),
          new Otra("Centro Comunitario Ejemplo", "Villa Ejemplo Dos"),
          new Otra("Biblioteca Ejemplo Sur", "Sur Ejemplo Dos"),
          new Otra("Parroquia Ejemplo", "Alto Ejemplo"));

  /**
   * Los lugares del escenario van en una grilla de 4 por 4, con la distancia justa para que cada
   * marcador de 48 px quede suelto también en el celular.
   */
  private static final int COLUMNAS = 4;

  private static final double PASO = 0.035;
  private static final double NORTE = -34.58;
  private static final double OESTE = -58.48;

  private static final PublicoMapaVista MUCHAS = conOtras();

  private static PublicoMapaVista conOtras() {
    List<Estacion> estaciones = new ArrayList<>();
    for (Estacion estacion : MAPA.estaciones()) {
      int lugar = estaciones.size();
      estaciones.add(
          new Estacion(
              estacion.clave(),
              estacion.numero(),
              latitud(lugar),
              longitud(lugar),
              estacion.nombre(),
              estacion.barrio(),
              estacion.pide(),
              estacion.entregas()));
    }
    for (Otra otra : OTRAS) {
      int lugar = estaciones.size();
      int numero = lugar + 1;
      String nombre = otra.nombre();
      estaciones.add(
          new Estacion(
              "ejemplo-" + numero,
              numero,
              latitud(lugar),
              longitud(lugar),
              nombre,
              otra.barrio(),
              List.of("Arroz"),
              List.of(entrega("Arroz, 4 kg", ALIMENTOS, "03", nombre, FOTO_COMEDOR, ALT_COMEDOR))));
    }
    return new PublicoMapaVista(
        estaciones,
        MAPA.rango(),
        MAPA.actualizado(),
        MAPA.conEntidades(),
        MAPA.conCategorias(),
        MAPA.nota());
  }

  private static double latitud(int lugar) {
    return NORTE - Math.floorDiv(lugar, COLUMNAS) * PASO;
  }

  private static double longitud(int lugar) {
    return OESTE + Math.floorMod(lugar, COLUMNAS) * PASO;
  }

  /** Una entrega de octubre; {@code dia}, con dos cifras. */
  private static Entrega entrega(
      String que, String cat, String dia, String entidad, String foto, String alt) {
    return new Entrega(
        que,
        cat,
        Character.toUpperCase(cat.charAt(0)) + cat.substring(1),
        Integer.parseInt(dia) + " de octubre",
        ANIO,
        "2026-10-" + dia,
        entidad,
        foto,
        alt);
  }

  private static Entrega alimentos(String que, String dia) {
    return entrega(que, ALIMENTOS, dia, COMEDOR, FOTO_COMEDOR, ALT_COMEDOR);
  }

  /**
   * Las entregas de cada entidad del mapa, por su clave: las mismas que muestran las tarjetas de
   * Organizaciones públicas (prueba 6 de las ABC, 2026-12-13), para que las dos pantallas digan lo
   * mismo.
   */
  static Map<String, List<Entrega>> entregasPorEntidad() {
    return MAPA.estaciones().stream()
        .collect(Collectors.toMap(Estacion::clave, Estacion::entregas));
  }

  @Override
  public PublicoMapaVista mapa(String escenario) {
    return "muchas".equals(escenario) ? MUCHAS : MAPA;
  }
}
