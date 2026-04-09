import java.util.Comparator;

class NodoAVL<T> {
    T dato;
    NodoAVL<T> izq, der;
    int altura;

    NodoAVL(T d) {
        dato = d;
        altura = 1;
    }
}

public class AVL<T> implements Arbol<T> {

    NodoAVL<T> raiz;
    Comparator<T> comp;
    int comparaciones = 0;
    int rotaciones = 0;

    // Constructor con criterio de orden
    public AVL(Comparator<T> comp) {
        this.comp = comp;
    }

    // Obtiene altura de un nodo
    private int altura(NodoAVL<T> n) {
        return n == null ? 0 : n.altura;
    }

    // Igual que en BST: recorrido in-order con límite de elementos
    public String inOrderLimit(int limite) {
        StringBuilder sb = new StringBuilder();
        int[] contador = {0}; // se usa arreglo para modificar en recursión
        inOrderRec(raiz, sb, limite, contador);
        return sb.toString();
    }

    // Recorrido recursivo in-order
    private void inOrderRec(NodoAVL<T> n, StringBuilder sb, int limite, int[] contador) {

        // Caso base: nodo nulo o límite alcanzado
        if (n == null || contador[0] >= limite)
            return;

        // Izquierda
        inOrderRec(n.izq, sb, limite, contador);

        // Nodo actual
        if (contador[0] < limite) {
            sb.append(n.dato).append(" ");
            contador[0]++;
        }

        // Derecha
        inOrderRec(n.der, sb, limite, contador);
    }

    // Calcula factor de balance
    private int balance(NodoAVL<T> n) {
        return (n == null) ? 0 : altura(n.izq) - altura(n.der);
    }

    // Rotación derecha (corrige desbalance izquierda-izquierda)
    private NodoAVL<T> rotDer(NodoAVL<T> y) {

        rotaciones++;

        NodoAVL<T> x = y.izq;
        NodoAVL<T> T2 = x.der;

        x.der = y;
        y.izq = T2;

        y.altura = 1 + Math.max(altura(y.izq), altura(y.der));
        x.altura = 1 + Math.max(altura(x.izq), altura(x.der));

        return x;
    }

    // Rotación izquierda (corrige desbalance derecha-derecha)
    private NodoAVL<T> rotIzq(NodoAVL<T> x) {

        rotaciones++;

        NodoAVL<T> y = x.der;
        NodoAVL<T> T2 = y.izq;

        y.izq = x;
        x.der = T2;

        x.altura = 1 + Math.max(altura(x.izq), altura(x.der));
        y.altura = 1 + Math.max(altura(y.izq), altura(y.der));

        return y;
    }

    // Inserta un elemento
    @Override
    public void insertar(T dato) {
        raiz = insertar(raiz, dato);
    }

    // Inserción con rebalanceo automático
    private NodoAVL<T> insertar(NodoAVL<T> n, T dato) {

        if (n == null)
            return new NodoAVL<>(dato);

        comparaciones++;

        int cmp = comp.compare(dato, n.dato);

        if (cmp < 0)
            n.izq = insertar(n.izq, dato);

        else if (cmp > 0)
            n.der = insertar(n.der, dato);

        else
            return n;

        // Actualiza altura
        n.altura = 1 + Math.max(altura(n.izq), altura(n.der));

        // Balancea el árbol
        return balancear(n, dato);
    }

    // Decide qué rotación aplicar
    private NodoAVL<T> balancear(NodoAVL<T> n, T dato) {

        int balance = balance(n);

        // Caso izquierda-izquierda
        if (balance > 1 && comp.compare(dato, n.izq.dato) < 0)
            return rotDer(n);

        // Caso derecha-derecha
        if (balance < -1 && comp.compare(dato, n.der.dato) > 0)
            return rotIzq(n);

        // Caso izquierda-derecha
        if (balance > 1 && comp.compare(dato, n.izq.dato) > 0) {
            n.izq = rotIzq(n.izq);
            return rotDer(n);
        }

        // Caso derecha-izquierda
        if (balance < -1 && comp.compare(dato, n.der.dato) < 0) {
            n.der = rotDer(n.der);
            return rotIzq(n);
        }

        return n;
    }

    // Busca si existe
    @Override
    public boolean buscar(T dato) {
        return buscar(raiz, dato);
    }

    private boolean buscar(NodoAVL<T> nodo, T dato) {

        if (nodo == null)
            return false;

        comparaciones++;

        int c = comp.compare(dato, nodo.dato);

        if (c == 0)
            return true;

        if (c < 0)
            return buscar(nodo.izq, dato);

        return buscar(nodo.der, dato);
    }

    // Devuelve el objeto encontrado
    public T buscarObjeto(T dato) {
        return buscarObjeto(raiz, dato);
    }

    private T buscarObjeto(NodoAVL<T> nodo, T dato) {

        if (nodo == null)
            return null;

        int c = comp.compare(dato, nodo.dato);

        if (c == 0)
            return nodo.dato;

        if (c < 0)
            return buscarObjeto(nodo.izq, dato);

        return buscarObjeto(nodo.der, dato);
    }

    // Devuelve altura del árbol
    @Override
    public int altura() {
        return altura(raiz);
    }

    // Número de comparaciones
    @Override
    public int getComparaciones() {
        return comparaciones;
    }

    // Número de rotaciones realizadas
    public int getRotaciones() {
        return rotaciones;
    }

    // Reinicia métricas
    @Override
    public void resetMetricas() {
        comparaciones = 0;
        rotaciones = 0;
    }
}