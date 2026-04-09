import java.util.Comparator;

/**
 * Clase que contiene diferentes criterios de comparación
 * para ordenar intersecciones dentro de árboles.
 */
public class Comparadores {

    /**
     * Ordena por ID (criterio básico).
     */
    static Comparator<Interseccion> porId =
            (a, b) -> Integer.compare(a.id, b.id);

    /**
     * Ordena por tiempo, con desempate por ID.
     */
    static Comparator<Interseccion> porTiempo =
            (a, b) -> {
                int cmp = Integer.compare(a.tiempo, b.tiempo);
                if (cmp == 0) {
                    return Integer.compare(a.id, b.id);
                }
                return cmp;
            };

    /**
     * Ordena por congestión, con desempate por ID.
     */
    static Comparator<Interseccion> porCongestion =
            (a, b) -> {
                int cmp = Integer.compare(a.congestion, b.congestion);
                if (cmp == 0) return Integer.compare(a.id, b.id);
                return cmp;
            };

    /**
     * Ordena por riesgo, con desempate por ID.
     */
    static Comparator<Interseccion> porRiesgo =
            (a, b) -> {
                int cmp = Integer.compare(a.riesgo, b.riesgo);
                if (cmp == 0) return Integer.compare(a.id, b.id);
                return cmp;
            };
}