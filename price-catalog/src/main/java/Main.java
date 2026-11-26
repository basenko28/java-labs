
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length > 1) {
            System.err.println("Запуск — java -jar price-catalog-1.0-SNAPSHOT.jar [файл.csv]");
            System.exit(1);
        }
        String fileName = args.length == 0 ? "commands.csv" : args[0];
        ItemCatalog catalog = new ItemCatalog();

        try (BufferedReader reader = openInput(args)) {
            String line;
            int lineNumber = 0;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                if (lineNumber == 1 && line.startsWith("\uFEFF")) {
                    line = line.substring(1);
                }
                if (line.isBlank()) {
                    continue;
                }
                try {
                    execute(catalog, line);
                } catch (IllegalArgumentException error) {
                    System.err.printf("Строка %d — %s%n", lineNumber, error.getMessage());
                }
            }
        } catch (IOException | InvalidPathException error) {
            System.err.println("Не удалось прочитать файл " + fileName + " — " + error.getMessage());
            System.exit(1);
        }
    }

    private static BufferedReader openInput(String[] args) throws IOException {
        if (args.length == 1) {
            return Files.newBufferedReader(Path.of(args[0]), StandardCharsets.UTF_8);
        }
        InputStream input = Main.class.getResourceAsStream("/commands.csv");
        if (input == null) {
            throw new IOException("встроенный пример отсутствует");
        }
        return new BufferedReader(new InputStreamReader(input, StandardCharsets.UTF_8));
    }

    private static void execute(ItemCatalog catalog, String line) {
        String[] parts = line.split(";", -1);
        String command = parts[0].strip();
        switch (command) {
            case "ADD" -> {
                requireFields(parts, 4);
                Item item = new Item(id(parts[1]), price(parts[2]), parts[3].strip());
                Item previous = catalog.put(item);
                String action = previous == null ? "добавлен" : "заменён";
                System.out.printf("ADD — %s %s%n", action, describe(item));
            }
            case "PRICE" -> {
                requireFields(parts, 3);
                int id = id(parts[1]);
                Item updated = catalog.changePrice(id, price(parts[2]));
                if (updated == null) {
                    System.out.printf("PRICE — ID %d не найден%n", id);
                } else {
                    System.out.printf("PRICE — новая цена у %s%n", describe(updated));
                }
            }
            case "DELETE" -> {
                requireFields(parts, 2);
                int id = id(parts[1]);
                Item removed = catalog.remove(id);
                if (removed == null) {
                    System.out.printf("DELETE — ID %d не найден%n", id);
                } else {
                    System.out.printf("DELETE — удалён %s%n", describe(removed));
                }
            }
            case "RANGE" -> {
                requireFields(parts, 3);
                BigDecimal from = price(parts[1]);
                BigDecimal to = price(parts[2]);
                List<Item> items = catalog.range(from, to);
                System.out.printf("RANGE [%s, %s] — найдено %d%n", from, to, items.size());
                for (Item item : items) {
                    System.out.println("  " + describe(item));
                }
            }
            case "CEILING" -> {
                requireFields(parts, 2);
                BigDecimal threshold = price(parts[1]);
                Item item = catalog.cheapestAtLeast(threshold);
                String result = item == null ? "ничего не найдено" : describe(item);
                System.out.printf("CEILING от %s — %s%n", threshold, result);
            }
            case "SIZE" -> {
                requireFields(parts, 1);
                System.out.printf("SIZE — %d%n", catalog.size());
            }
            default -> throw new IllegalArgumentException("неизвестная команда " + command);
        }
    }

    private static void requireFields(String[] parts, int expected) {
        if (parts.length != expected) {
            throw new IllegalArgumentException(
                    "неверное число полей (ожидалось " + expected + ", получено " + parts.length + ")");
        }
    }

    private static int id(String value) {
        try {
            return Integer.parseInt(value.strip());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("некорректный ID " + value);
        }
    }

    private static BigDecimal price(String value) {
        try {
            return new BigDecimal(value.strip());
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException("некорректная цена " + value);
        }
    }

    private static String describe(Item item) {
        return String.format("ID %d, %s, цена %s", item.id(), item.name(), item.price());
    }
}