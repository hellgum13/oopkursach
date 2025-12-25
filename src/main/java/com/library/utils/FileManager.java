package main.java.com.library.utils;

import java.io.*;
import java.nio.charset.StandardCharsets;  // ДОБАВЬТЕ ЭТОТ ИМПОРТ!
import java.nio.file.*;
import java.util.*;

public class FileManager {

    private static final String APP_DATA_DIR = System.getProperty("user.home") + "/LibrarySystem";
    private static final String REPORTS_DIR = APP_DATA_DIR + "/reports";
    private static final String BACKUP_DIR = APP_DATA_DIR + "/backups";

    static {
        createDirectories();
    }

    private static void createDirectories() {
        try {
            Files.createDirectories(Paths.get(APP_DATA_DIR));
            Files.createDirectories(Paths.get(REPORTS_DIR));
            Files.createDirectories(Paths.get(BACKUP_DIR));
            System.out.println("Директории созданы: " + APP_DATA_DIR);
        } catch (IOException e) {
            System.err.println("Ошибка создания директорий: " + e.getMessage());
        }
    }

    // Сохранить текст в файл
    public static boolean saveToFile(String filename, String content) {
        return saveToFile(filename, content, REPORTS_DIR);
    }

    public static boolean saveToFile(String filename, String content, String directory) {
        Path filePath = Paths.get(directory, filename);

        try {
            Files.writeString(filePath, content, StandardCharsets.UTF_8);
            System.out.println("Файл сохранен: " + filePath);
            return true;
        } catch (IOException e) {
            System.err.println("Ошибка сохранения файла: " + e.getMessage());
            return false;
        }
    }

    // Загрузить текст из файла
    public static String loadFromFile(String filename) {
        return loadFromFile(filename, REPORTS_DIR);
    }

    public static String loadFromFile(String filename, String directory) {
        Path filePath = Paths.get(directory, filename);

        try {
            if (Files.exists(filePath)) {
                return Files.readString(filePath, StandardCharsets.UTF_8);
            } else {
                System.err.println("Файл не найден: " + filePath);
                return null;
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки файла: " + e.getMessage());
            return null;
        }
    }

    // Сохранить список строк
    public static boolean saveLinesToFile(String filename, List<String> lines) {
        return saveLinesToFile(filename, lines, REPORTS_DIR);
    }

    public static boolean saveLinesToFile(String filename, List<String> lines, String directory) {
        Path filePath = Paths.get(directory, filename);

        try {
            Files.write(filePath, lines, StandardCharsets.UTF_8);
            System.out.println("Файл сохранен: " + filePath + " (строк: " + lines.size() + ")");
            return true;
        } catch (IOException e) {
            System.err.println("Ошибка сохранения файла: " + e.getMessage());
            return false;
        }
    }

    // Загрузить список строк
    public static List<String> loadLinesFromFile(String filename) {
        return loadLinesFromFile(filename, REPORTS_DIR);
    }

    public static List<String> loadLinesFromFile(String filename, String directory) {
        Path filePath = Paths.get(directory, filename);
        List<String> lines = new ArrayList<>();

        try {
            if (Files.exists(filePath)) {
                lines = Files.readAllLines(filePath, StandardCharsets.UTF_8);
            }
        } catch (IOException e) {
            System.err.println("Ошибка загрузки файла: " + e.getMessage());
        }

        return lines;
    }

    // Экспорт в CSV
    public static boolean exportToCSV(String filename, String[] headers, List<String[]> data) {
        StringBuilder csvContent = new StringBuilder();

        // Заголовки
        csvContent.append(String.join(",", headers)).append("\n");

        // Данные
        for (String[] row : data) {
            csvContent.append(String.join(",", row)).append("\n");
        }

        return saveToFile(filename, csvContent.toString(), REPORTS_DIR);
    }

    // Получить список файлов
    public static List<String> getFilesInDirectory(String directory) {
        List<String> files = new ArrayList<>();

        try {
            Files.list(Paths.get(directory))
                    .filter(Files::isRegularFile)
                    .forEach(path -> files.add(path.getFileName().toString()));
        } catch (IOException e) {
            System.err.println("Ошибка чтения директории: " + e.getMessage());
        }

        return files;
    }

    // Удалить файл
    public static boolean deleteFile(String filename) {
        return deleteFile(filename, REPORTS_DIR);
    }

    public static boolean deleteFile(String filename, String directory) {
        Path filePath = Paths.get(directory, filename);

        try {
            boolean deleted = Files.deleteIfExists(filePath);
            if (deleted) {
                System.out.println("Файл удален: " + filePath);
            }
            return deleted;
        } catch (IOException e) {
            System.err.println("Ошибка удаления файла: " + e.getMessage());
            return false;
        }
    }

    // Проверить существование файла
    public static boolean fileExists(String filename) {
        return fileExists(filename, REPORTS_DIR);
    }

    public static boolean fileExists(String filename, String directory) {
        return Files.exists(Paths.get(directory, filename));
    }

    // Получить абсолютный путь
    public static String getAbsolutePath(String filename) {
        return Paths.get(REPORTS_DIR, filename).toAbsolutePath().toString();
    }

    // Пример использования для курсовой
    public static boolean saveBooksReport(List<String> bookTitles, List<String> authors, List<Integer> years) {
        if (bookTitles.size() != authors.size() || bookTitles.size() != years.size()) {
            System.err.println("Несоответствие размеров данных");
            return false;
        }

        List<String> lines = new ArrayList<>();
        lines.add("Отчет о книгах в библиотеке");
        lines.add("Дата: " + java.time.LocalDate.now());
        lines.add("=".repeat(50));
        lines.add(String.format("%-40s %-20s %s", "Название", "Автор", "Год"));
        lines.add("-".repeat(80));

        for (int i = 0; i < bookTitles.size(); i++) {
            String line = String.format("%-40s %-20s %d",
                    bookTitles.get(i),
                    authors.get(i),
                    years.get(i));
            lines.add(line);
        }

        lines.add("=".repeat(50));
        lines.add("Всего книг: " + bookTitles.size());

        String filename = "books_report_" + System.currentTimeMillis() + ".txt";
        return saveLinesToFile(filename, lines);
    }
}