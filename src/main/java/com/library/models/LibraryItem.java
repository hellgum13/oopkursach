package main.java.com.library.models;

import java.time.LocalDate;

public class LibraryItem {
    private int id;
    private String title;
    private String author;
    private String genre;
    private int year;
    private ItemType type;
    private String additionalInfo; // JSON или специальный формат
    private int totalCopies;
    private int availableCopies;
    private LocalDate addedDate;
    private String publisher;
    private String isbn;
    private String issn;

    // Конструктор для книги
    public static LibraryItem createBook(String title, String author, String genre, int year,
                                         int copies, String isbn) {
        LibraryItem item = new LibraryItem();
        item.setTitle(title);
        item.setAuthor(author);
        item.setGenre(genre);
        item.setYear(year);
        item.setType(ItemType.BOOK);
        item.setTotalCopies(copies);
        item.setAvailableCopies(copies);
        item.setIsbn(isbn);
        item.setAddedDate(LocalDate.now());
        return item;
    }

    // Конструктор для журнала
    public static LibraryItem createMagazine(String title, String publisher, int issueNumber,
                                             int year, String issn, int copies) {
        LibraryItem item = new LibraryItem();
        item.setTitle(title + " №" + issueNumber);
        item.setAuthor(publisher);
        item.setPublisher(publisher);
        item.setYear(year);
        item.setType(ItemType.MAGAZINE);
        item.setTotalCopies(copies);
        item.setAvailableCopies(copies);
        item.setIssn(issn);
        item.setAddedDate(LocalDate.now());
        // Сохраняем номер выпуска в additionalInfo
        item.setAdditionalInfo("{\"issue_number\": " + issueNumber + "}");
        return item;
    }

    // Конструктор для цифрового ресурса
    public static LibraryItem createDigitalResource(String title, String author, String format,
                                                    String accessLink, long fileSize, String license) {
        LibraryItem item = new LibraryItem();
        item.setTitle(title);
        item.setAuthor(author);
        item.setType(ItemType.DIGITAL_RESOURCE);
        item.setTotalCopies(1); // Цифровые ресурсы обычно в 1 экземпляре
        item.setAvailableCopies(1);
        item.setAddedDate(LocalDate.now());
        // Сохраняем информацию о цифровом ресурсе
        String info = String.format("{\"format\": \"%s\", \"access_link\": \"%s\", " +
                        "\"file_size\": %d, \"license\": \"%s\"}",
                format, accessLink, fileSize, license);
        item.setAdditionalInfo(info);
        return item;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getGenre() { return genre; }
    public void setGenre(String genre) { this.genre = genre; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }

    public ItemType getType() { return type; }
    public void setType(ItemType type) { this.type = type; }

    public String getAdditionalInfo() { return additionalInfo; }
    public void setAdditionalInfo(String additionalInfo) { this.additionalInfo = additionalInfo; }

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    public LocalDate getAddedDate() { return addedDate; }
    public void setAddedDate(LocalDate addedDate) { this.addedDate = addedDate; }

    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher = publisher; }

    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn = isbn; }

    public String getIssn() { return issn; }
    public void setIssn(String issn) { this.issn = issn; }

    // Вспомогательные методы
    public boolean isDigital() {
        return type == ItemType.DIGITAL_RESOURCE ||
                type == ItemType.AUDIOBOOK ||
                type == ItemType.VIDEO;
    }

    public String getDisplayType() {
        return type.getDisplayName();
    }

    public int getIssueNumber() {
        if (type == ItemType.MAGAZINE && additionalInfo != null) {
            // Парсим JSON или просто ищем номер
            try {
                if (additionalInfo.contains("\"issue_number\":")) {
                    String[] parts = additionalInfo.split(":");
                    if (parts.length > 1) {
                        return Integer.parseInt(parts[1].replaceAll("[^0-9]", ""));
                    }
                }
            } catch (Exception e) {
                return 0;
            }
        }
        return 0;
    }
}