import java.time.LocalDateTime;

/**
 * Esta clase es la base del Heap, ya que los eventos se ordenan
 * según distintos criterios (prioridad, tiempo, etc.).
 */
public class Evento {

    // Tipo de evento (ACCIDENTE, CONGESTION, etc.)
    private String tipo;

    // Nivel de prioridad del evento (mayor valor = mayor prioridad)
    private int prioridad;

    // Momento en el que ocurre el evento
    private LocalDateTime tiempo;

    // Identificador de la intersección asociada (ej: INT-45)
    private String idInterseccion;

    /**
     * Constructor que inicializa todos los atributos del evento.
     */
    public Evento(String tipo, int prioridad, LocalDateTime tiempo, String idInterseccion) {
        this.tipo = tipo;
        this.prioridad = prioridad;
        this.tiempo = tiempo;
        this.idInterseccion = idInterseccion;
    }

    // Devuelve la prioridad del evento
    public int getPrioridad() {
        return prioridad;
    }

    // Permite modificar la prioridad
    public void setPrioridad(int prioridad) {
        this.prioridad = prioridad;
    }

    // Devuelve el tiempo del evento
    public LocalDateTime getTiempo() {
        return tiempo;
    }

    // Devuelve el ID de la intersección
    public String getIdInterseccion() {
        return idInterseccion;
    }

    /**
     * imprimir heap
     */
    @Override
    public String toString() {
        return tipo + " | prioridad=" + prioridad +
                " | tiempo=" + tiempo +
                " | " + idInterseccion;
    }
}