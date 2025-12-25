package main.java.com.library.models;

import javafx.beans.property.*;

public class Book {
    private int id;
    private String title;
    private String author;
    private String genre;  // Жанр
    private int year;
    private int totalCopies;
    private int availableCopies;

    // Конструктор с жанром
    public Book(String title, String author, String genre, int year, int copies) {
        this.title = title;
        this.author = author;
        this.genre = genre;
        this.year = year;
        this.totalCopies = copies;
        this.availableCopies = copies;
    }

    // Конструктор без копий (по умолчанию 1)
    public Book(String title, String author, String genre, int year) {
        this(title, author, genre, year, 1);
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

    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies = totalCopies; }

    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies = availableCopies; }

    // JavaFX Property методы
    public IntegerProperty idProperty() { return new SimpleIntegerProperty(id); }
    public StringProperty titleProperty() { return new SimpleStringProperty(title); }
    public StringProperty authorProperty() { return new SimpleStringProperty(author); }
    public StringProperty genreProperty() { return new SimpleStringProperty(genre); }
    public IntegerProperty yearProperty() { return new SimpleIntegerProperty(year); }
    public IntegerProperty totalCopiesProperty() { return new SimpleIntegerProperty(totalCopies); }
    public IntegerProperty availableCopiesProperty() { return new SimpleIntegerProperty(availableCopies); }
}