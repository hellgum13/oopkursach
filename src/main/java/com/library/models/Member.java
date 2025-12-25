package main.java.com.library.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Member {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String membershipType;
    private boolean active;
    private LocalDate registrationDate;

    public Member(String firstName, String lastName, String email, String membershipType) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.membershipType = membershipType;
        this.active = true;
        this.registrationDate = LocalDate.now();
    }

    // Геттеры
    public int getId() { return id; }
    public String getFirstName() { return firstName; }
    public String getLastName() { return lastName; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getMembershipType() { return membershipType; }
    public boolean isActive() { return active; }
    public LocalDate getRegistrationDate() { return registrationDate; }

    public String getFullName() {
        return firstName + " " + lastName;
    }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setMembershipType(String membershipType) { this.membershipType = membershipType; }
    public void setActive(boolean active) { this.active = active; }

    // JavaFX Property методы
    public IntegerProperty idProperty() { return new SimpleIntegerProperty(id); }
    public StringProperty firstNameProperty() { return new SimpleStringProperty(firstName); }
    public StringProperty lastNameProperty() { return new SimpleStringProperty(lastName); }
    public StringProperty fullNameProperty() { return new SimpleStringProperty(getFullName()); }
    public StringProperty emailProperty() { return new SimpleStringProperty(email); }
    public StringProperty phoneProperty() { return new SimpleStringProperty(phone); }
    public StringProperty membershipTypeProperty() { return new SimpleStringProperty(membershipType); }
    public BooleanProperty activeProperty() { return new SimpleBooleanProperty(active); }
    public ObjectProperty<LocalDate> registrationDateProperty() {
        return new SimpleObjectProperty<>(registrationDate);
    }
}