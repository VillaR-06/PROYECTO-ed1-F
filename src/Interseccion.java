/**
 * Representa una intersección dentro de la ciudad.
 */
public class Interseccion {

    // Identificador único
    int id;

    // Nivel de congestión (0–100)
    int congestion;

    // Tiempo promedio de espera
    int tiempo;

    // Nivel de riesgo (accidentes, peligrosidad)
    int riesgo;

    /**
     * Constructor de la intersección.
     */
    public Interseccion(int id, int c, int t, int r) {
        this.id = id;
        this.congestion = c;
        this.tiempo = t;
        this.riesgo = r;
    }

    /**
     * Representación en texto de la intersección.
     */
    @Override
    public String toString() {
        return "(" + id +
                ",c=" + congestion +
                ",t=" + tiempo +
                ",r=" + riesgo + ")";
    }
}