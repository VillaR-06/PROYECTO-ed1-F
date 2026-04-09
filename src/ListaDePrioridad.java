import java.util.Comparator;

public interface ListaDePrioridad<T> {

    Comparator<T> getComparator();
    // Insertar un elemento en la cola
    void insert(T element);

    // Extraer el elemento de mayor prioridad
    T extract();

    // Ver el elemento de mayor prioridad sin eliminarlo
    T revisar();

    // Cambiar la prioridad de un elemento (Por incide en el heap)
    void getPrioridad(int index, T value);

    // Permititr cambiar el criterio de oden dinamicamente
    void getComparador(Comparator<T> comparator);

    // Obtener el numero de elementos
    int size();

    //Verificar si la cola esta vacia
    boolean isEmpty();
}
