import java.util.*;

class MNode<T> {

    private T data;
    private ArrayList<MNode<T>> children;
    private int maxHijos;

    public MNode(T data, int maxHijos) {
        this.data = data;
        this.children = new ArrayList<>();
        this.maxHijos = maxHijos;
    }

    public T getData() {
        return data;
    }

    public ArrayList<MNode<T>> getChildren() {
        return children;
    }

    public void addChild(MNode<T> child) {
        if (children.size() < maxHijos) {
            children.add(child);
        } else {
            System.out.println("No se pueden agregar más hijos");
        }
    }
}

public class MTree<T> {

    private MNode<T> root;
    private int maxHijos;

    public MTree(T rootData, int maxHijos) {
        this.maxHijos = maxHijos;
        this.root = new MNode<>(rootData, maxHijos);
    }

    public MNode<T> getRoot() {
        return root;
    }

    //Agregar hijo a un nodo
    public void addChild(MNode<T> parent, T childData) {
        MNode<T> child = new MNode<>(childData, maxHijos);
        parent.addChild(child);
    }

    //Recorrido por niveles (BFS)
    public void levelOrderTraversal() {
        if (root == null) return;

        Queue<MNode<T>> queue = new LinkedList<>();
        queue.add(root);

        while (!queue.isEmpty()) {
            MNode<T> current = queue.poll();
            System.out.println(current.getData());

            for (MNode<T> child : current.getChildren()) {
                queue.add(child);
            }
        }
    }

    //Profundidad maxima
    public int maxDepth() {
        return maxDepth(root);
    }

    private int maxDepth(MNode<T> node) {
        if (node == null) return 0;

        int max = 0;
        for (MNode<T> child : node.getChildren()) {
            max = Math.max(max, maxDepth(child));
        }

        return max + 1;
    }

    //Contar hojas
    public int countLeaves() {
        return countLeaves(root);
    }

    private int countLeaves(MNode<T> node) {
        if (node == null) return 0;

        if (node.getChildren().isEmpty()) return 1;

        int count = 0;
        for (MNode<T> child : node.getChildren()) {
            count += countLeaves(child);
        }

        return count;
    }

    //Contar nodos internos
    public int countInternalNodes() {
        return countInternalNodes(root);
    }

    private int countInternalNodes(MNode<T> node) {
        if (node == null || node.getChildren().isEmpty()) return 0;

        int count = 1;
        for (MNode<T> child : node.getChildren()) {
            count += countInternalNodes(child);
        }

        return count;
    }

    //Factor de ramificacion promedio
    public double averageBranchingFactor() {
        int totalChildren = countTotalChildren(root);
        int totalNodes = countNodes(root);

        if (totalNodes == 0) return 0;

        return (double) totalChildren / totalNodes;
    }

    private int countTotalChildren(MNode<T> node) {
        if (node == null) return 0;

        int count = node.getChildren().size();
        for (MNode<T> child : node.getChildren()) {
            count += countTotalChildren(child);
        }

        return count;
    }

    private int countNodes(MNode<T> node) {
        if (node == null) return 0;

        int count = 1;
        for (MNode<T> child : node.getChildren()) {
            count += countNodes(child);
        }
        return count;
    }

    // contar nodos desde un nodo específico
    public int countFromNode(MNode<T> node) {
        if (node == null) return 0;

        int count = 1;
        for (MNode<T> child : node.getChildren()) {
            count += countFromNode(child);
        }
        return count;
    }

    // buscar nodo por valor
    public MNode<T> findNode(MNode<T> node, T value) {
        if (node == null) return null;

        if (node.getData().equals(value)) return node;

        for (MNode<T> child : node.getChildren()) {
            MNode<T> res = findNode(child, value);
            if (res != null) return res;
        }

        return null;
    }
}