package main.java.com.library.models;

import java.time.LocalDate;
import java.util.UUID;

public class Author {
    private UUID authorId;
    private String firstName;
    private String lastName;
    private LocalDate birthDate;
    private String country;
    private String biography;

    public Author(UUID authorId, String firstName, String lastName,
                  LocalDate birthDate, String country, String biography) {
        this.authorId = authorId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.birthDate = birthDate;
        this.country = country;
        this.biography = biography;
    }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    public int getAge() {
        if (birthDate == null) return 0;
        return LocalDate.now().getYear() - birthDate.getYear();
    }

    // Геттеры и сеттеры
    public UUID getAuthorId() { return authorId; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public LocalDate getBirthDate() { return birthDate; }
    public String getCountry() { return country; }
    public String getBiography() { return biography; }

    @Override
    public String toString() {
        return String.format("%s %s (%s)", firstName, lastName, country);
    }
}