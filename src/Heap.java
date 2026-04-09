import java.util.ArrayList;
import java.util.Comparator;

/**
 * Implementación de un Heap (cola de prioridad) dinamico.
 */
public class Heap<T> implements ListaDePrioridad<T> {

    private ArrayList<T> heap;
    private Comparator<T> comparator;
    private int swaps = 0;

    public Heap(Comparator<T> comparator) {
        this.heap = new ArrayList<>();
        this.comparator = comparator;
    }

    public Comparator<T> getComparator() {
        return comparator;
    }

    /**
     * Inserta un elemento y lo reordena hacia arriba.
     */
    public void insert(T element) {
        heap.add(element);
        heapifyUp(heap.size() - 1);
    }

    /**
     * Extrae el elemento con mayor prioridad.
     */
    public T extract() {
        if (isEmpty()) return null;

        T root = heap.getFirst();
        T last = heap.removeLast();

        if (!isEmpty()) {
            heap.set(0, last);
            heapifyDown(0);
        }

        return root;
    }

    /**
     * Devuelve el elemento de mayor prioridad sin eliminarlo.
     */
    public T revisar() {
        return isEmpty() ? null : heap.getFirst();
    }

    /**
     * Cambia el valor de un nodo específico.
     */
    public void getPrioridad(int index, T newValue) {
        if (index < 0 || index >= heap.size())
            return;

        T oldValue = heap.get(index);
        heap.set(index, newValue);

        if (comparator.compare(newValue, oldValue) > 0) {
            heapifyUp(index);
        } else {
            heapifyDown(index);
        }
    }

    /**
     * Cambia el criterio de ordenamiento y reconstruye el heap.
     */
    public void getComparador(Comparator<T> comparator) {
        this.comparator = comparator;
        rebuildHeap();
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /**
     * Reordena hacia arriba.
     */
    private void heapifyUp(int index) {
        int parent = (index - 1) / 2;

        while (index > 0 &&
                comparator.compare(heap.get(index), heap.get(parent)) > 0) {

            swap(index, parent);
            index = parent;
            parent = (index - 1) / 2;
        }
    }

    /**
     * Reordena hacia abajo.
     */
    private void heapifyDown(int index) {
        int left, right, largest;

        while (true) {
            left = index * 2 + 1;
            right = index * 2 + 2;
            largest = index;

            if (left < heap.size() &&
                    comparator.compare(heap.get(left), heap.get(largest)) > 0) {
                largest = left;
            }

            if (right < heap.size() &&
                    comparator.compare(heap.get(right), heap.get(largest)) > 0) {
                largest = right;
            }

            if (largest != index) {
                swap(index, largest);
                index = largest;
            } else {
                break;
            }
        }
    }

    /**
     * Intercambia elementos.
     */
    private void swap(int i, int j) {
        swaps++;

        T temp = heap.get(i);
        heap.set(i, heap.get(j));
        heap.set(j, temp);
    }

    /**
     * Reconstruye completamente el heap cuando cambia el comparador.
     */
    private void rebuildHeap() {
        for (int i = heap.size() / 2; i >= 0; i--) {
            heapifyDown(i);
        }
    }
}