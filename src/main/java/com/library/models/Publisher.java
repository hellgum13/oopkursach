package main.java.com.library.models;

import java.util.UUID;

public class Publisher {
    private UUID publisherId;
    private String name;
    private String address;
    private int foundationYear;
    private String website;
    private String contactEmail;

    public Publisher(UUID publisherId, String name, String address,
                     int foundationYear, String website, String contactEmail) {
        this.publisherId = publisherId;
        this.name = name;
        this.address = address;
        this.foundationYear = foundationYear;
        this.website = website;
        this.contactEmail = contactEmail;
    }

    public int getYearsInBusiness() {
        return java.time.Year.now().getValue() - foundationYear;
    }

    // Геттеры и сеттеры
    public UUID getPublisherId() { return publisherId; }
    public String getName() { return name; }
    public String getAddress() { return address; }
    public int getFoundationYear() { return foundationYear; }
    public String getWebsite() { return website; }
    public String getContactEmail() { return contactEmail; }

    @Override
    public String toString() {
        return String.format("%s (основано в %d)", name, foundationYear);
    }
}