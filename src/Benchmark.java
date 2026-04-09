import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class Benchmark {

    // Ejecuta una prueba simple sobre el heap:
    // mide tiempo de inserción y procesamiento de eventos
    private double[] ejecutar(int cantidad) {

        // Heap que prioriza por prioridad del evento
        Heap<Evento> heap = new Heap<>(
                (e1, e2) -> Integer.compare(e1.getPrioridad(), e2.getPrioridad())
        );

        // Simulador que genera y procesa eventos usando el heap
        Simulador simulator = new Simulador(heap);

        // Medir tiempo de inserción de eventos
        long startInsert = System.nanoTime();
        simulator.generarEventos(cantidad);
        long endInsert = System.nanoTime();

        // Medir tiempo de procesamiento (extracción del heap)
        long startProcess = System.nanoTime();
        simulator.procesarEventos(cantidad);
        long endProcess = System.nanoTime();

        // Convertir a milisegundos
        double insercionMs = (endInsert - startInsert) / 1_000_000.0;
        double procesamientoMs = (endProcess - startProcess) / 1_000_000.0;

        // Retorna ambos tiempos
        return new double[]{insercionMs, procesamientoMs};
    }

    // Clasifica el rendimiento según el tiempo (solo descriptivo)
    private String clasificarCaso(double tiempo, int n) {

        if (tiempo < 1) return "Muy rápido";
        if (tiempo < 10) return "Rápido";
        if (tiempo < 100) return "Moderado";
        return "Lento";
    }

    // Ejecuta una prueba individual y muestra resultados en consola
    public void ejecutarPrueba(int cantidad) {

        double[] resultados = ejecutar(cantidad);

        System.out.println("\n--- PRUEBA CON " + cantidad + " EVENTOS ---");
        System.out.println("Inserción (ms): " + resultados[0]);
        System.out.println("Procesamiento (ms): " + resultados[1]);
    }

    // Exporta resultados comparativos a un archivo CSV
    public void exportarCSV() {

        // Tamaños de prueba
        int[] pruebas = {1000, 10000, 50000};

        try (FileWriter writer = new FileWriter("resultados.csv")) {

            // Cabecera del CSV
            writer.write("N," +
                    "AlturaBST,AlturaAVL," +
                    "ComparacionesBST,ComparacionesAVL," +
                    "RotacionesAVL," +
                    "InsercionBST(ms),InsercionAVL(ms)," +
                    "BusquedaBST(ms),BusquedaAVL(ms)," +
                    "ProcesamientoHeap(ms)," +
                    "InOrderBST,InOrderAVL\n");

            // Ejecutar pruebas para cada tamaño
            for (int n : pruebas) {

                Comparator<Interseccion> comp = Comparadores.porId;

                // Crear estructuras
                BST<Interseccion> bst = new BST<>(comp);
                AVL<Interseccion> avl = new AVL<>(comp);

                // Resetear métricas
                bst.resetMetricas();
                avl.resetMetricas();

                // Generar datos aleatorios
                ArrayList<Interseccion> datos = new ArrayList<>();
                Random rand = new Random();

                for (int i = 0; i < n; i++) {
                    datos.add(new Interseccion(rand.nextInt(100000), 0, 0, 0));
                }

                // Medir inserción en BST
                long t1 = System.nanoTime();
                for (Interseccion d : datos) bst.insertar(d);
                long t2 = System.nanoTime();

                // Medir inserción en AVL
                long t3 = System.nanoTime();
                for (Interseccion d : datos) avl.insertar(d);
                long t4 = System.nanoTime();

                double insercionBST = (t2 - t1) / 1_000_000.0;
                double insercionAVL = (t4 - t3) / 1_000_000.0;

                // Medir búsqueda en BST
                long t5 = System.nanoTime();
                for (Interseccion d : datos) bst.buscar(d);
                long t6 = System.nanoTime();

                // Medir búsqueda en AVL
                long t7 = System.nanoTime();
                for (Interseccion d : datos) avl.buscar(d);
                long t8 = System.nanoTime();

                double busquedaBST = (t6 - t5) / 1_000_000.0;
                double busquedaAVL = (t8 - t7) / 1_000_000.0;

                // Medir rendimiento del heap
                Heap<Evento> heap = new Heap<>(
                        (e1, e2) -> Integer.compare(e1.getPrioridad(), e2.getPrioridad())
                );

                Simulador sim = new Simulador(heap);

                long t9 = System.nanoTime();
                sim.generarEventos(10000);
                sim.procesarEventos(10000);
                long t10 = System.nanoTime();

                double tiempoHeap = (t10 - t9) / 1_000_000.0;

                // Obtener estadísticas estructurales
                int alturaBST = bst.altura();
                int alturaAVL = avl.altura();

                int compBST = bst.getComparaciones();
                int compAVL = avl.getComparaciones();

                int rotaciones = avl.getRotaciones();

                // Obtener muestra del recorrido ordenado
                String inOrderBST = bst.inOrderLimit(50);
                String inOrderAVL = avl.inOrderLimit(50);

                // Escribir fila en CSV
                writer.write(n + "," +
                        alturaBST + "," + alturaAVL + "," +
                        compBST + "," + compAVL + "," +
                        rotaciones + "," +
                        insercionBST + "," + insercionAVL + "," +
                        busquedaBST + "," + busquedaAVL + "," +
                        tiempoHeap + "," +
                        "\"" + inOrderBST + "\"," +
                        "\"" + inOrderAVL + "\"\n");
            }

            System.out.println("CSV generado correctamente");

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}