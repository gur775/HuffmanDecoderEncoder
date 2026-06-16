import java.util.HashMap;
import java.util.Map;

/**
 * Сервисный класс, реализующий алгоритмическую часть сжатия и распаковки Хаффмана.
 * Работает исключительно с сырыми структурами данных и массивами байт.
 */
public class HuffmanService {

    /**
     * Подсчитывает частоту появления каждого байта в переданном массиве.
     *
     * @param data массив исходных байт
     * @return карту частот символов
     */
    public Map<Byte, Integer> calculateFrequencies(byte[] data) {
        Map<Byte, Integer> frequencies = new HashMap<>();
        for (byte b : data) {
            frequencies.put(b, frequencies.getOrDefault(b, 0) + 1);
        }
        return frequencies;
    }

    /**
     * Упаковывает строковое представление бит (например, "010011") в компактный массив байт.
     *
     * @param bitString строка, состоящая исключительно из символов '0' и '1'
     * @return массив байт, где каждые 8 символов строки упакованы в 1 байт
     */
    public byte[] packBits(String bitString) {
        int byteLength = (int) Math.ceil(bitString.length() / 8.0);
        byte[] result = new byte[byteLength];

        for (int i = 0; i < bitString.length(); i++) {
            if (bitString.charAt(i) == '1') {
                int byteIndex = i / 8;
                int bitIndex = 7 - (i % 8);
                result[byteIndex] |= (1 << bitIndex);
            }
        }
        return result;
    }

    /**
     * Декодирует упакованный бинарный поток обратно в исходный массив байт, используя дерево частот.
     *
     * @param bitStream упакованные байты кодов
     * @param totalBits точное количество значащих бит в потоке
     * @param root      корень дерева Хаффмана, сгенерированного по словарю файла
     * @return массив восстановленных оригинальных байт
     */
    public byte[] decode(byte[] bitStream, long totalBits, HuffmanNode root) {
        // Примерная оценка размера: в худшем случае размер равен общему числу бит
        byte[] tempOutput = new byte[(int) totalBits];
        int outIdx = 0;

        HuffmanNode current = root;
        long bitsRead = 0;

        for (byte b : bitStream) {
            for (int i = 7; i >= 0; i--) {
                if (bitsRead >= totalBits) break;

                int bit = (b >> i) & 1;
                current = (bit == 0) ? current.getLeft() : current.getRight();
                bitsRead++;

                if (current.isLeaf()) {
                    tempOutput[outIdx++] = current.getValue();
                    current = root;
                }
            }
        }

        byte[] output = new byte[outIdx];
        System.arraycopy(tempOutput, 0, output, 0, outIdx);
        return output;
    }
}
