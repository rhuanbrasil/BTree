import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

/**
 * Árvore B (convenção do Cormen / CLRS) com grau mínimo t.
 *
 * Regras que a estrutura garante:
 *   1. Cada nó tem no máximo 2t - 1 chaves.
 *   2. Todo nó, exceto a raiz, tem pelo menos t - 1 chaves.
 *   3. Um nó interno com k chaves tem exatamente k + 1 filhos.
 *   4. Todas as folhas estão no mesmo nível.
 *
 * Inserção com "split preventivo": ao descer a árvore, todo nó cheio
 * encontrado é dividido ANTES de entrarmos nele. Assim, quando a chave
 * chega na folha, sempre há espaço, e nunca é preciso voltar subindo.
 *
 * Compilar e executar:
 *   javac BTree.java
 *   java BTree
 */
public class BTree {

    /** Um nó da árvore: um "bloco" com várias chaves ordenadas. */
    private static class Node {
        // Chaves em ordem crescente. Na prática, um nó ocuparia uma página de disco.
        final List<Integer> keys = new ArrayList<>();
        // children.get(i) guarda as chaves entre keys[i-1] e keys[i].
        final List<Node> children = new ArrayList<>();
        boolean leaf;

        Node(boolean leaf) {
            this.leaf = leaf;
        }
    }

    private final int t;   // grau mínimo
    private Node root;

    public BTree(int t) {
        // Com t < 2, um nó poderia ter 0 chaves e a árvore deixaria de fazer sentido.
        if (t < 2) {
            throw new IllegalArgumentException("O grau mínimo t deve ser >= 2");
        }
        this.t = t;
        this.root = new Node(true);
    }

    private int maxKeys() {
        return 2 * t - 1;
    }

    // ------------------------------------------------------------------
    // BUSCA: O(log n) comparações e O(log_t n) acessos a nós (disco).
    // ------------------------------------------------------------------

    public boolean contains(int key) {
        return search(root, key) != null;
    }

    /**
     * Posição da primeira chave >= key dentro do nó.
     * Como as chaves estão ordenadas, usamos busca binária: O(log t) por nó.
     * Somando os O(log_t n) níveis, a busca total fica O(log n).
     */
    private int findIndex(Node node, int key) {
        int pos = Collections.binarySearch(node.keys, key);
        // binarySearch devolve -(ponto de inserção) - 1 quando não encontra.
        return pos >= 0 ? pos : -pos - 1;
    }

    private Node search(Node node, int key) {
        int i = findIndex(node, key);
        if (i < node.keys.size() && key == node.keys.get(i)) {
            return node;                     // achou neste nó
        }
        if (node.leaf) {
            return null;                     // chegou na folha sem achar
        }
        // Desce para o filho que cobre o intervalo onde a chave estaria.
        return search(node.children.get(i), key);
    }

    // ------------------------------------------------------------------
    // INSERÇÃO
    // ------------------------------------------------------------------

    public void insert(int key) {
        if (contains(key)) {
            return;                          // não aceitamos chaves duplicadas
        }
        if (root.keys.size() == maxKeys()) {
            // Raiz cheia: criamos uma nova raiz vazia e dividimos a antiga.
            // É o ÚNICO jeito de a altura aumentar: a árvore B cresce pela raiz,
            // por isso todas as folhas continuam sempre no mesmo nível.
            Node newRoot = new Node(false);
            newRoot.children.add(root);
            splitChild(newRoot, 0);
            root = newRoot;
        }
        insertNonFull(root, key);
    }

    /**
     * Divide o filho cheio parent.children[i] (2t - 1 chaves) em dois nós
     * com t - 1 chaves cada. A chave mediana sobe para o pai.
     *
     * Ex.: t = 2, filho [10|20|30]  ->  20 sobe, filhos viram [10] e [30].
     */
    private void splitChild(Node parent, int i) {
        Node full = parent.children.get(i);
        Node right = new Node(full.leaf);

        int median = full.keys.get(t - 1);

        // Metade direita das chaves (depois da mediana) vai para o novo nó.
        right.keys.addAll(full.keys.subList(t, full.keys.size()));
        // Se não for folha, os t filhos da direita também mudam de dono.
        if (!full.leaf) {
            right.children.addAll(full.children.subList(t, full.children.size()));
            full.children.subList(t, full.children.size()).clear();
        }
        // O nó original fica só com a metade esquerda (remove mediana + direita).
        full.keys.subList(t - 1, full.keys.size()).clear();

        // A mediana sobe para o pai, e o novo nó vira o filho logo à direita dela.
        parent.keys.add(i, median);
        parent.children.add(i + 1, right);
    }

    /** Insere em um nó que, garantidamente, NÃO está cheio. */
    private void insertNonFull(Node node, int key) {
        // Posição onde a chave deve ficar (insert() já descartou duplicatas).
        int i = findIndex(node, key);

        if (node.leaf) {
            // Toda chave nova entra numa folha, na posição ordenada.
            node.keys.add(i, key);
            return;
        }

        // Split preventivo: se o filho por onde vamos descer está cheio,
        // dividimos agora, enquanto o pai (este nó) ainda tem espaço.
        if (node.children.get(i).keys.size() == maxKeys()) {
            splitChild(node, i);
            // A mediana subiu para a posição i; decide para qual metade descer.
            if (key > node.keys.get(i)) {
                i++;
            }
        }
        insertNonFull(node.children.get(i), key);
    }

    // ------------------------------------------------------------------
    // UTILITÁRIOS PARA A DEMONSTRAÇÃO
    // ------------------------------------------------------------------

    /** Altura = número de níveis abaixo da raiz (árvore só com raiz = 0). */
    public int height() {
        int h = 0;
        Node node = root;
        while (!node.leaf) {               // todas as folhas têm a mesma profundidade,
            node = node.children.get(0);   // então basta descer pelo filho mais à esquerda
            h++;
        }
        return h;
    }

    /** Imprime a árvore nível por nível (busca em largura). */
    public void print() {
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        int level = 0;
        while (!queue.isEmpty()) {
            int count = queue.size();
            StringBuilder line = new StringBuilder("  Nível " + level + ": ");
            for (int n = 0; n < count; n++) {
                Node node = queue.poll();
                line.append(formatNode(node)).append(' ');
                if (!node.leaf) {
                    queue.addAll(node.children);
                }
            }
            System.out.println(line.toString().trim());
            level++;
        }
    }

    private String formatNode(Node node) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < node.keys.size(); i++) {
            if (i > 0) {
                sb.append('|');
            }
            sb.append(node.keys.get(i));
        }
        return sb.append(']').toString();
    }

    // ------------------------------------------------------------------
    // DEMONSTRAÇÃO (mesma sequência usada no vídeo)
    // ------------------------------------------------------------------

    public static void main(String[] args) {
        System.out.println("=== Demo 1: árvore B com t = 2 (de 1 a 3 chaves por nó) ===");
        BTree tree = new BTree(2);
        int[] values = {10, 20, 30, 40, 50, 60};
        for (int v : values) {
            tree.insert(v);
            System.out.println("\nInseriu " + v + " (altura " + tree.height() + "):");
            tree.print();
        }

        System.out.println("\nBusca 30 -> " + (tree.contains(30) ? "encontrado" : "não encontrado"));
        System.out.println("Busca 35 -> " + (tree.contains(35) ? "encontrado" : "não encontrado"));

        System.out.println("\n=== Demo 2: 1.000.000 de chaves com t = 500 ===");
        BTree big = new BTree(500);
        int n = 1_000_000;
        for (int v = 1; v <= n; v++) {
            big.insert(v);
        }
        // Uma árvore binária balanceada com 1 milhão de nós teria altura ~20.
        System.out.println("Altura da árvore B: " + big.height()
                + " (níveis: " + (big.height() + 1) + ")");
        System.out.println("Busca 777777 -> " + (big.contains(777_777) ? "encontrado" : "não encontrado"));
    }
}
