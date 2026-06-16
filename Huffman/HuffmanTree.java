import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

/**
 * Класс для управления структурой дерева Хаффмана.
 * Отвечает за генерацию дерева на основе частот и создание таблицы префиксных кодов.
 */
public class HuffmanTree {
    private final HuffmanNode root;
    private final Map<Byte, String> huffmanCodes;

    /**
     * Конструктор, запускающий генерацию дерева и кодов на основе таблицы частот.
     *
     * @param frequencies карта частот, где ключ — байт, значение — количество его повторений
     */
    public HuffmanTree(Map<Byte, Integer> frequencies) {
        this.root = buildTree(frequencies);
        this.huffmanCodes = new HashMap<>();
        generateCodes(this.root, "");
    }

    /**
     * Внутренний метод для построения дерева с использованием очереди с приоритетами.
     *
     * @param frequencies карта частот символов
     * @return корневой узел построенного дерева Хаффмана
     */
    private HuffmanNode buildTree(Map<Byte, Integer> frequencies) {
        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();

        for (Map.Entry<Byte, Integer> entry : frequencies.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey(), entry.getValue()));
        }

        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.add(new HuffmanNode(left.getFrequency() + right.getFrequency(), left, right));
        }

        return pq.poll();
    }

    /**
     * Рекурсивный метод для обхода дерева и генерации битовых строк кодов.
     *
     * @param node        текущий узел дерева при обходе
     * @param currentCode накопленная битовая строка (из 0 и 1) для текущего пути
     */
    private void generateCodes(HuffmanNode node, String currentCode) {
        if (node == null) return;

        if (node.isLeaf()) {
            huffmanCodes.put(node.getValue(), currentCode.isEmpty() ? "0" : currentCode);
            return;
        }

        generateCodes(node.getLeft(), currentCode + "0");
        generateCodes(node.getRight(), currentCode + "1");
    }

    public HuffmanNode getRoot() { return root; }
    public Map<Byte, String> getHuffmanCodes() { return huffmanCodes; }
}
