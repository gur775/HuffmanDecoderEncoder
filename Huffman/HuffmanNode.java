/**
 * Класс, представляющий узел дерева Хаффмана.
 * Используется для построения префиксного дерева кодирования.
 */
public class HuffmanNode implements Comparable<HuffmanNode> {
    private final Byte value;
    private final int frequency;
    private final HuffmanNode left;
    private final HuffmanNode right;

    /**
     * Конструктор для создания листового узла (содержащего символ).
     *
     * @param value     значение байта (символа)
     * @param frequency частота появления байта в исходных данных
     */
    public HuffmanNode(Byte value, int frequency) {
        this.value = value;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    /**
     * Конструктор для создания внутреннего (промежуточного) узла дерева.
     *
     * @param frequency суммарная частота левого и правого потомков
     * @param left      левый потомок узла
     * @param right     правый потомок узла
     */
    public HuffmanNode(int frequency, HuffmanNode left, HuffmanNode right) {
        this.value = null;
        this.frequency = frequency;
        this.left = left;
        this.right = right;
    }

    /**
     * Проверяет, является ли данный узел листом дерева.
     *
     * @return true, если узел не имеет потомков и содержит символ; false в противном случае
     */
    public boolean isLeaf() {
        return left == null && right == null;
    }

    public Byte getValue() { return value; }
    public int getFrequency() { return frequency; }
    public HuffmanNode getLeft() { return left; }
    public HuffmanNode getRight() { return right; }

    /**
     * Сравнивает текущий узел с другим узлом по частоте.
     * Необхоидмо для корректной работы PriorityQueue.
     *
     * @param o другой узел для сравнения
     * @return отрицательное число, ноль или положительное число, если частота
     * этого узла меньше, равна или больше частоты сравниваемого узла
     */
    @Override
    public int compareTo(HuffmanNode o) {
        return Integer.compare(this.frequency, o.frequency);
    }
}
