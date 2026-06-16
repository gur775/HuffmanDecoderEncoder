import java.io.File;
import java.io.IOException;
import java.util.Map;

/**
 * Главный класс приложения. Управляет аргументами командной строки
 * и координирует работу внутренних компонентов системы сжатия.
 */
public class Main {

    /**
     * Точка входа в программу.
     *
     * @param args аргументы командной строки:
     * args[0] - режим (-c для сжатия, -d для распаковки),
     * args[1] - путь к исходному файлу,
     * args[2] - путь к выходному файлу.
     */
    public static void main(String[] args) {
        if (args.length < 3) {
            return;
        }

        String mode = args[0];
        File source = new File(args[1]);
        File destination = new File(args[2]);

        FileRepository repository = new FileRepository();
        HuffmanService service = new HuffmanService();

        try {
            if ("-c".equalsIgnoreCase(mode)) {
                compressPipeline(source, destination, repository, service);
            } else if ("-d".equalsIgnoreCase(mode)) {
                decompressPipeline(source, destination, repository, service);
            } else {
                System.out.println("Ошибка: Неизвестный режим работы '" + mode + "'");
            }
        } catch (IOException e) {
            System.err.println("Произошла ошибка при обработке файлов: " + e.getMessage());
        }
    }

    private static void compressPipeline(File src, File dest, FileRepository rep, HuffmanService svc) throws IOException {
        byte[] rawData = rep.readAllBytes(src);
        if (rawData.length == 0) {
            System.out.println("Файл пуст. Сжатие отменено.");
            return;
        }

        Map<Byte, Integer> frequencies = svc.calculateFrequencies(rawData);
        HuffmanTree tree = new HuffmanTree(frequencies);
        Map<Byte, String> codes = tree.getHuffmanCodes();

        StringBuilder sb = new StringBuilder();
        for (byte b : rawData) {
            sb.append(codes.get(b));
        }

        String bitString = sb.toString();
        byte[] packed = svc.packBits(bitString);

        rep.writeHuffmanFile(dest, frequencies, bitString.length(), packed);
        System.out.println("Сжатие успешно завершено. Файл сохранен: " + dest.getName());
    }

    private static void decompressPipeline(File src, File dest, FileRepository rep, HuffmanService svc) throws IOException {
        FileRepository.HuffmanFileData fileData = rep.readHuffmanFile(src);
        HuffmanTree tree = new HuffmanTree(fileData.frequencies);

        byte[] decodedData = svc.decode(fileData.bitStream, fileData.totalBits, tree.getRoot());
        rep.writeRawBytes(dest, decodedData);
        System.out.println("Распаковка успешно завершена. Файл восстановлен: " + dest.getName());
    }
}
