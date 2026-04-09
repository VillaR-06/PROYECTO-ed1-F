import java.time.LocalDateTime;
import java.util.Random;

public class Simulador {
    private Heap<Evento> heap;
    private Random random;

    public Simulador(Heap<Evento> heap) {
        this.heap = heap;
        this.random = new Random();
    }

    //Generar evento aleatorio
    public Evento generarEvento() {
        String[] tipos = {"Accidente", "Congestion", "Emergencia", "Clima"};

        String tipo = tipos[random.nextInt(tipos.length)];
        int prioridad = random.nextInt(100); //0-99
        String interseccion = "INT-" + random.nextInt(1000);

        return new Evento(tipo, prioridad, LocalDateTime.now(), interseccion);
    }

    //Generar muchos eventos
    public void generarEventos(int cantidad) {
        for (int i = 0; i < cantidad; i++) {
            heap.insert(generarEvento());
        }
    }

    //Procesar eventos
    public void procesarEventos(int cantidad) {
        for (int i = 0; i < cantidad && !heap.isEmpty(); i++) {
            Evento e = heap.extract();
            //Simula prcesamiento
            //System.out.println(e);
        }
    }


}
