import java.io.*;
import java.util.*;
import java.time.LocalDateTime;

public class SistemaDeTrafico {

    // Heap donde se almacenan los eventos
    private Heap<Evento> heap;

    // Simulador auxiliar
    private Simulador simulator;

    // Árbol general (M-Tree) que representa la ciudad por distritos
    private MTree<String> city;

    // Lista de todas las intersecciones
    private List<Interseccion> datos = new ArrayList<>();

    // Lista de IDs únicamente
    private List<Integer> ids = new ArrayList<>();

    // Tipo de estructura elegida (BST o AVL)
    private String tipoEstructura;

    // Árbol índice
    private Arbol<Interseccion> indice;

    // Generador de números aleatorios
    private Random rand = new Random();

    // Obtiene la intersección real asociada a un evento usando el árbol
    private Interseccion obtenerInterseccion(Evento e) {

        // Extrae el ID desde el string "INT-X"
        int id = Integer.parseInt(
                e.getIdInterseccion().replace("INT-", "")
        );

        // Se crea un objeto temporal solo para buscar en el árbol
        Interseccion temp = new Interseccion(id, 0, 0, 0);

        // Se busca dependiendo del tipo de árbol
        if (indice instanceof BST) {
            return ((BST<Interseccion>) indice).buscarObjeto(temp);
        } else {
            return ((AVL<Interseccion>) indice).buscarObjeto(temp);
        }
    }

    // Permite cambiar dinámicamente el criterio del heap y del árbol
    public void cambiarCriterioHeap(int opcion) {

        Comparator<Evento> nuevoHeap;
        Comparator<Interseccion> nuevoArbol;

        // Selección de criterio
        switch (opcion) {

            case 1: // Prioridad
                nuevoHeap = (e1, e2) ->
                        Integer.compare(e1.getPrioridad(), e2.getPrioridad());
                nuevoArbol = Comparadores.porId;
                break;

            case 2: // ID de intersección
                nuevoHeap = (e1, e2) -> {
                    int id1 = Integer.parseInt(e1.getIdInterseccion().replace("INT-", ""));
                    int id2 = Integer.parseInt(e2.getIdInterseccion().replace("INT-", ""));
                    return Integer.compare(id1, id2);
                };
                nuevoArbol = Comparadores.porId;
                break;

            case 3: // Tiempo del evento
                nuevoHeap = (e1, e2) ->
                        e1.getTiempo().compareTo(e2.getTiempo());
                nuevoArbol = Comparadores.porTiempo;
                break;

            case 4: // Congestión de la intersección
                nuevoHeap = (e1, e2) -> {
                    Interseccion i1 = obtenerInterseccion(e1);
                    Interseccion i2 = obtenerInterseccion(e2);
                    if (i1 == null || i2 == null) return 0;
                    return Integer.compare(i1.congestion, i2.congestion);
                };
                nuevoArbol = Comparadores.porCongestion;
                break;

            case 5: // Riesgo de la intersección
                nuevoHeap = (e1, e2) -> {
                    Interseccion i1 = obtenerInterseccion(e1);
                    Interseccion i2 = obtenerInterseccion(e2);
                    if (i1 == null || i2 == null) return 0;
                    return Integer.compare(i1.riesgo, i2.riesgo);
                };
                nuevoArbol = Comparadores.porRiesgo;
                break;

            default:
                System.out.println("Opción inválida");
                return;
        }

        // Cambiar comparador del heap
        heap.getComparador(nuevoHeap);

        // Reconstruir el árbol con el nuevo criterio
        if (tipoEstructura.equalsIgnoreCase("BST")) {
            indice = new BST<>(nuevoArbol);
        } else {
            indice = new AVL<>(nuevoArbol);
        }

        // Reinsertar todos los datos en el nuevo árbol
        for (Interseccion i : datos) {
            indice.insertar(i);
        }

        System.out.println("Criterio actualizado");
    }

    // Muestra todos los eventos del heap sin perderlos
    public void mostrarHeap() {

        System.out.println("\nEVENTOS EN EL HEAP");

        if (heap.isEmpty()) {
            System.out.println("(Heap vacío)");
            return;
        }

        ArrayList<Evento> temp = new ArrayList<>();

        // Extrae todo para imprimir
        while (!heap.isEmpty()) {
            Evento e = heap.extract();
            System.out.println(e);
            temp.add(e);
        }

        // Restaura el heap
        for (Evento e : temp) {
            heap.insert(e);
        }
    }

    // Constructor del sistema
    public SistemaDeTrafico(String tipoEstructura){

        this.tipoEstructura = tipoEstructura;

        // Heap inicial por prioridad
        heap = new Heap<>(
                (e1, e2) -> Integer.compare(e1.getPrioridad(), e2.getPrioridad())
        );

        simulator = new Simulador(heap);

        // Inicializa árbol de ciudad
        city = new MTree<>("Ciudad", 3);

        // Selección de estructura
        if (tipoEstructura.equalsIgnoreCase("BST")) {
            indice = new BST<>(Comparadores.porId);
            System.out.println("Usando BST");
        } else {
            indice = new AVL<>(Comparadores.porId);
            System.out.println("Usando AVL");
        }

        inicializarCiudad();
    }

    // Carga intersecciones desde archivo CSV
    public void cargarInterseccionesDesdeArchivo(String ruta) {

        datos.clear();
        ids.clear();

        // Reinicia el árbol
        if (tipoEstructura.equalsIgnoreCase("BST")) {
            indice = new BST<>(Comparadores.porId);
        } else {
            indice = new AVL<>(Comparadores.porId);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(ruta))) {

            String linea;

            while ((linea = br.readLine()) != null) {

                // Validar formato correcto
                if (!linea.matches("\\d+,\\d+,\\d+,\\d+")) continue;

                String[] partes = linea.split(",");

                int id = Integer.parseInt(partes[0]);
                int congestion = Integer.parseInt(partes[1]);
                int tiempo = Integer.parseInt(partes[2]);
                int riesgo = Integer.parseInt(partes[3]);

                Interseccion inter = new Interseccion(id, congestion, tiempo, riesgo);

                datos.add(inter);
                ids.add(id);
                indice.insertar(inter);
            }

            System.out.println("Intersecciones cargadas desde archivo");

        } catch (IOException e) {
            System.out.println("Error al leer archivo");
        }
    }

    // Consulta cuántas intersecciones hay en un distrito
    public void consultarInterseccionesEnDistrito(String nombreDistrito) {

        MNode<String> nodo = city.findNode(city.getRoot(), nombreDistrito);

        if (nodo == null) {
            System.out.println("Distrito no encontrado");
            return;
        }

        int total = city.countFromNode(nodo);

        System.out.println("Total de nodos: " + total);
    }

    // Inicializa estructura básica de la ciudad
    public void inicializarCiudad() {
        var root = city.getRoot();
        city.addChild(root, "Distrito 1");
        city.addChild(root, "Distrito 2");
    }

    // Genera eventos
    public void generarEventos(int cantidad) {

        // Reinicia heap manteniendo el comparador
        heap = new Heap<>(heap.getComparator());

        String[] tipos = {"ACCIDENTE", "CONGESTION", "EMERGENCIA", "CLIMA"};

        // Si no hay datos, genera intersecciones automáticamente
        if (ids.isEmpty()) {

            System.out.println("Generando intersecciones automáticas...");

            for (int i = 0; i < 1000; i++) {

                Interseccion inter = new Interseccion(
                        i,
                        rand.nextInt(100),
                        rand.nextInt(100),
                        rand.nextInt(100)
                );

                datos.add(inter);
                ids.add(i);
                indice.insertar(inter);
            }
        }

        // Generación de eventos
        for (int i = 0; i < cantidad; i++) {

            int id = ids.get(rand.nextInt(ids.size()));
            String tipo = tipos[rand.nextInt(tipos.length)];

            int prioridad;

            // Prioridad basada en tipo
            switch (tipo) {
                case "EMERGENCIA":
                    prioridad = 90 + rand.nextInt(10);
                    break;
                case "ACCIDENTE":
                    prioridad = 60 + rand.nextInt(30);
                    break;
                case "CONGESTION":
                    prioridad = 30 + rand.nextInt(30);
                    break;
                default:
                    prioridad = rand.nextInt(50);
            }

            Evento e = new Evento(
                    tipo,
                    prioridad,
                    LocalDateTime.now(),
                    "INT-" + id
            );

            heap.insert(e);
        }

        System.out.println("Eventos generados: " + cantidad);
    }

    // Procesa eventos del heap
    public void procesarEventos(int cantidad) {

        int procesados = 0;

        while (procesados < cantidad && !heap.isEmpty()) {
            Evento e = heap.extract();
            Interseccion inter = obtenerInterseccion(e);
            procesados++;
        }

        System.out.println("Total procesados: " + procesados);
    }

    // Muestra estructura de ciudad
    public void mostrarCiudad() {
        System.out.println("\nEstructura de la ciudad:");
        city.levelOrderTraversal();
    }

    // Muestra métricas del árbol
    public void mostrarInfoEstructura() {

        System.out.println("\nINFO ESTRUCTURA");
        System.out.println("Altura: " + indice.altura());
        System.out.println("Comparaciones: " + indice.getComparaciones());

        if (indice instanceof AVL) {
            AVL<Interseccion> avl = (AVL<Interseccion>) indice;
            System.out.println("Rotaciones: " + avl.getRotaciones());
        }
    }

    // Estadísticas del árbol M-Tree
    public void mostrarEstadisticasCiudad() {

        System.out.println("\nESTADÍSTICAS DE LA CIUDAD");

        System.out.println("Profundidad máxima: " + city.maxDepth());
        System.out.println("Hojas: " + city.countLeaves());
        System.out.println("Nodos internos: " + city.countInternalNodes());
        System.out.println("Factor de ramificación promedio: "
                + city.averageBranchingFactor());
    }

    // Flujo completo del sistema
    public void ejecutar(int cantidad) {

        System.out.println("\nINICIANDO SISTEMA");

        mostrarCiudad();

        System.out.println("\nGenerando eventos...");
        generarEventos(cantidad);

        System.out.println("\nEventos generados:");
        mostrarHeap();

        procesarEventos(cantidad);

        mostrarInfoEstructura();
        mostrarEstadisticasCiudad();

        System.out.println("\nFIN DEL SISTEMA");
    }
}