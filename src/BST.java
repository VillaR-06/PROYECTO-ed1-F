import java.util.Comparator;
import java.util.*;

class Nodo<T> {
    T dato;
    Nodo<T> izq, der;

    Nodo(T d) {
        dato = d;
    }
}

public class BST<T> implements Arbol<T> {

    Nodo<T> raiz;
    Comparator<T> comp;
    int comparaciones = 0;

    // Constructor: recibe el criterio de orden
    public BST(Comparator<T> comp) {
        this.comp = comp;
    }

    // Inserta un dato en el árbol
    @Override
    public void insertar(T dato) {
        raiz = insertarRec(raiz, dato);
    }

    // Inserción recursiva siguiendo la propiedad del BST
    private Nodo<T> insertarRec(Nodo<T> nodo, T dato) {

        // Si no hay nodo, lo crea
        if (nodo == null)
            return new Nodo<>(dato);

        comparaciones++;

        // Decide si va a la izquierda o derecha
        if (comp.compare(dato, nodo.dato) < 0)
            nodo.izq = insertarRec(nodo.izq, dato);
        else
            nodo.der = insertarRec(nodo.der, dato);

        return nodo;
    }

    // Realiza un recorrido in-order (izquierda, raíz, derecha)
// pero solo hasta un número limitado de elementos
    public String inOrderLimit(int limite) {
        StringBuilder sb = new StringBuilder();
        int[] contador = {0}; // contador mutable para controlar cuántos llevamos
        inOrder(raiz, sb, limite, contador);
        return sb.toString();
    }

    // Método recursivo que construye el recorrido
    private void inOrder(Nodo<T> n, StringBuilder sb, int limite, int[] contador) {

        // Caso base: nodo nulo o ya alcanzamos el límite
        if (n == null || contador[0] >= limite)
            return;

        // Recorrer subárbol izquierdo
        inOrder(n.izq, sb, limite, contador);

        // Procesar nodo actual si aún no se alcanza el límite
        if (contador[0] < limite) {
            sb.append(n.dato).append(" ");
            contador[0]++;
        }

        // Recorrer subárbol derecho
        inOrder(n.der, sb, limite, contador);
    }

    // Busca y devuelve el objeto completo
    public T buscarObjeto(T dato) {
        return buscarObjetoRec(raiz, dato);
    }

    // Búsqueda recursiva
    private T buscarObjetoRec(Nodo<T> nodo, T dato) {

        if (nodo == null)
            return null;

        int c = comp.compare(dato, nodo.dato);

        if (c == 0)
            return nodo.dato;

        if (c < 0)
            return buscarObjetoRec(nodo.izq, dato);

        return buscarObjetoRec(nodo.der, dato);
    }

    // Solo verifica si existe
    @Override
    public boolean buscar(T dato) {
        return buscarRec(raiz, dato);
    }

    private boolean buscarRec(Nodo<T> nodo, T dato) {

        if (nodo == null)
            return false;

        comparaciones++;

        int c = comp.compare(dato, nodo.dato);

        if (c == 0)
            return true;

        if (c < 0)
            return buscarRec(nodo.izq, dato);

        return buscarRec(nodo.der, dato);
    }

    // Calcula la altura usando BFS
    @Override
    public int altura() {

        if (raiz == null)
            return -1;

        Queue<Nodo<T>> queue = new LinkedList<>();
        queue.add(raiz);

        int altura = -1;

        while (!queue.isEmpty()) {

            int size = queue.size();
            altura++;

            for (int i = 0; i < size; i++) {

                Nodo<T> actual = queue.poll();

                if (actual.izq != null) queue.add(actual.izq);
                if (actual.der != null) queue.add(actual.der);
            }
        }

        return altura;
    }

    // Devuelve número de comparaciones realizadas
    @Override
    public int getComparaciones() {
        return comparaciones;
    }

    // Reinicia métricas
    @Override
    public void resetMetricas() {
        comparaciones = 0;
    }
}