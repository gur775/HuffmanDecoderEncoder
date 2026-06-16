import java.io.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Класс для работы с файловой системой.
 * Отвечает за побайтовое чтение исходных файлов и сериализацию сжатых данных формата .huff.
 */
public class FileRepository {

    /**
     * Считывает абсолютно все байты из указанного файла.
     *
     * @param file исходный файл для чтения
     * @return массив байт содержимого файла
     * @throws IOException если возникла ошибка ввода-вывода при чтении
     */
    public byte[] readAllBytes(File file) throws IOException {
        try (FileInputStream fis = new FileInputStream(file)) {
            return fis.readAllBytes();
        }
    }

    /**
     * Сохраняет закодированные данные на диск в бинарном формате согласно спецификации.
     *
     * @param file        файл, в который производится запись
     * @param frequencies словарь частот символов исходного файла
     * @param totalBits   точное количество значащих бит в закодированной последовательности
     * @param bitStream   массив упакованных в байты кодов Хаффмана
     * @throws IOException если возникла ошибка при записи на диск
     */
    public void writeHuffmanFile(File file, Map<Byte, Integer> frequencies, long totalBits, byte[] bitStream) throws IOException {
        try (DataOutputStream dos = new DataOutputStream(new FileOutputStream(file))) {
            // 1. Записываем размер словаря (int)
            dos.writeInt(frequencies.size());

            // 2. Записываем элементы словаря (byte + int)
            for (Map.Entry<Byte, Integer> entry : frequencies.entrySet()) {
                dos.writeByte(entry.getKey());
                dos.writeInt(entry.getValue());
            }

            // 3. Записываем трекер значащих бит (long)
            dos.writeLong(totalBits);

            // 4. Записываем бинарный поток данных
            dos.write(bitStream);
        }
    }

    /**
     * Считывает структуру сжатого файла .huff для последующей распаковки.
     * Wrapped-класс (контейнер) для возврата нескольких считанных объектов.
     */
    public static class HuffmanFileData {
        public final Map<Byte, Integer> frequencies;
        public final long totalBits;
        public final byte[] bitStream;

        public HuffmanFileData(Map<Byte, Integer> frequencies, long totalBits, byte[] bitStream) {
            this.frequencies = frequencies;
            this.totalBits = totalBits;
            this.bitStream = bitStream;
        }
    }

    /**
     * Читает сжатый файл .huff и восстанавливает структуру данных заголовка и бит.
     *
     * @param file закодированный .huff файл
     * @return объект {@link HuffmanFileData}, содержащий словарь, счетчик бит и массив данных
     * @throws IOException если файл поврежден или возникла ошибка ввода-вывода
     */
    public HuffmanFileData readHuffmanFile(File file) throws IOException {
        try (DataInputStream dis = new DataInputStream(new FileInputStream(file))) {
            int alphabetSize = dis.readInt();
            Map<Byte, Integer> frequencies = new HashMap<>();

            for (int i = 0; i < alphabetSize; i++) {
                byte b = dis.readByte();
                int freq = dis.readInt();
                frequencies.put(b, freq);
            }

            long totalBits = dis.readLong();
            byte[] bitStream = dis.readAllBytes();

            return new HuffmanFileData(frequencies, totalBits, bitStream);
        }
    }

    /**
     * Записывает восстановленные чистые данные в исходный файл.
     *
     * @param file  целевой файл для восстановления текста/данных
     * @param data  декодированный массив байт
     * @throws IOException если возникла ошибка записи
     */
    public void writeRawBytes(File file, byte[] data) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(data);
        }
    }
}
