package main.java.com.library.models;

import java.util.UUID;

public class Genre {
    private UUID genreId;
    private String name;
    private String description;
    private String category; // Художественная, научная и т.д.

    public Genre(UUID genreId, String name, String description, String category) {
        this.genreId = genreId;
        this.name = name;
        this.description = description;
        this.category = category;
    }

    // Геттеры и сеттеры
    public UUID getGenreId() { return genreId; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getCategory() { return category; }

    @Override
    public String toString() {
        return name;
    }
}