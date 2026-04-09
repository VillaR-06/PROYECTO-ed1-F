import java.util.*;

public class Main {

    public static void benchmarkBSTvsAVLOrdenadoVsAleatorio(int n) {

        System.out.println("\nBENCHMARK ORDENADO vs ALEATORIO");

        Comparator<Interseccion> comp = Comparadores.porId;

        Arbol<Interseccion> bstOrdenado = new BST<>(comp);
        Arbol<Interseccion> avlOrdenado = new AVL<>(comp);

        ArrayList<Interseccion> ordenados = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            ordenados.add(new Interseccion(i, 0, 0, 0));
        }

        for (Interseccion d : ordenados) bstOrdenado.insertar(d);
        for (Interseccion d : ordenados) avlOrdenado.insertar(d);

        System.out.println("\nORDENADO");
        System.out.println("BST altura: " + bstOrdenado.altura());
        System.out.println("AVL altura: " + avlOrdenado.altura());

        Arbol<Interseccion> bstRandom = new BST<>(comp);
        Arbol<Interseccion> avlRandom = new AVL<>(comp);

        Random rand = new Random();
        ArrayList<Interseccion> randoms = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            randoms.add(new Interseccion(rand.nextInt(100000), 0, 0, 0));
        }

        for (Interseccion d : randoms) bstRandom.insertar(d);
        for (Interseccion d : randoms) avlRandom.insertar(d);

        System.out.println("\nALEATORIO");
        System.out.println("BST altura: " + bstRandom.altura());
        System.out.println("AVL altura: " + avlRandom.altura());
    }

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);
        SistemaDeTrafico sistema = null;
        Benchmark benchmark = new Benchmark();

        while (true) {

            System.out.println("\nSISTEMA DE TRÁFICO");
            System.out.println("1. Elegir estructura (BST / AVL)");
            System.out.println("2. Ejecutar simulación");
            System.out.println("3. Benchmark BST vs AVL");
            System.out.println("4. Benchmark Heap");
            System.out.println("5. Cambiar criterio");
            System.out.println("6. Cargar intersecciones desde archivo");
            System.out.println("7. Exportar CSV");
            System.out.println("8. Consultar intersecciones en un distrito"); // 🔥 NUEVO
            System.out.println("0. Salir");
            System.out.print("Seleccione opción: ");

            int opcion;

            try {
                opcion = Integer.parseInt(sc.nextLine());
            } catch (Exception e) {
                System.out.println("Entrada inválida");
                continue;
            }

            switch (opcion) {

                case 1:
                    System.out.print("Ingrese tipo (BST / AVL): ");
                    String tipo = sc.nextLine();
                    sistema = new SistemaDeTrafico(tipo);
                    break;

                case 2:
                    if (sistema == null) {
                        System.out.println("Primero elija estructura");
                        break;
                    }

                    System.out.print("Cantidad de eventos: ");
                    int cantidad = Integer.parseInt(sc.nextLine());
                    sistema.ejecutar(cantidad);
                    break;

                case 3:
                    System.out.print("Cantidad de datos: ");
                    int n = Integer.parseInt(sc.nextLine());
                    benchmarkBSTvsAVLOrdenadoVsAleatorio(n);
                    break;

                case 4:
                    System.out.println("\nBENCHMARK HEAP");

                    int[] pruebas = {1000, 10000, 50000, 100000};

                    for (int p : pruebas) {
                        benchmark.ejecutarPrueba(p);
                    }
                    break;

                case 5:
                    if (sistema == null) {
                        System.out.println("Elija su estructura");
                        break;
                    }

                    System.out.println("\nCAMBIO DE CRITERIO");
                    System.out.println("1. Prioridad");
                    System.out.println("2. ID");
                    System.out.println("3. Tiempo");
                    System.out.println("4. Congestión");
                    System.out.println("5. Riesgo");

                    int op = Integer.parseInt(sc.nextLine());
                    sistema.cambiarCriterioHeap(op);
                    break;

                case 6:
                    if (sistema == null) {
                        System.out.println("Primero elija estructura...");
                        break;
                    }

                    System.out.print("Ingrese ruta del archivo: ");
                    String ruta = sc.nextLine();
                    sistema.cargarInterseccionesDesdeArchivo(ruta);
                    break;

                case 7:
                    benchmark.exportarCSV();
                    break;

                case 8: // 🔥 NUEVA FUNCIONALIDAD
                    if (sistema == null) {
                        System.out.println("Primero inicialice el sistema");
                        break;
                    }

                    System.out.print("Ingrese nombre del distrito (ej: Distrito 1): ");
                    String nombre = sc.nextLine();

                    sistema.consultarInterseccionesEnDistrito(nombre);
                    break;

                case 0:
                    System.out.println("Saliendo...");
                    return;

                default:
                    System.out.println("Opción inválida");
            }
        }
    }
}