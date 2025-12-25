package main.java.com.library.models;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Loan {
    private int id;
    private int bookId;
    private int memberId;
    private LocalDate loanDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private String status;
    private String bookTitle;
    private String memberName;

    public Loan(int bookId, int memberId, LocalDate loanDate, LocalDate dueDate) {
        this.bookId = bookId;
        this.memberId = memberId;
        this.loanDate = loanDate;
        this.dueDate = dueDate;
        this.status = "ACTIVE";
    }

    // Геттеры
    // Геттеры и сеттеры для новых полей
    public String getBookTitle() {
        return bookTitle;
    }
    public void setBookTitle(String bookTitle) {this.bookTitle = bookTitle;}
    public String getMemberName() {return memberName;}
    public void setMemberName(String memberName) {this.memberName = memberName;}
    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public int getMemberId() { return memberId; }
    public LocalDate getLoanDate() { return loanDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public String getStatus() { return status; }

    // Сеттеры
    public void setId(int id) { this.id = id; }
    public void setBookId(int bookId) { this.bookId = bookId; }
    public void setMemberId(int memberId) { this.memberId = memberId; }
    public void setLoanDate(LocalDate loanDate) { this.loanDate = loanDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }
    public void setStatus(String status) { this.status = status; }

    // Вспомогательные методы
    public boolean isActive() {
        return "ACTIVE".equals(status);
    }

    public long getDaysRemaining() {
        if (!isActive()) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDate.now(), dueDate);
    }

    // JavaFX Property методы
    public IntegerProperty idProperty() { return new SimpleIntegerProperty(id); }
    public IntegerProperty bookIdProperty() { return new SimpleIntegerProperty(bookId); }
    public IntegerProperty memberIdProperty() { return new SimpleIntegerProperty(memberId); }
    public ObjectProperty<LocalDate> loanDateProperty() { return new SimpleObjectProperty<>(loanDate); }
    public ObjectProperty<LocalDate> dueDateProperty() { return new SimpleObjectProperty<>(dueDate); }
    public ObjectProperty<LocalDate> returnDateProperty() { return new SimpleObjectProperty<>(returnDate); }
    public StringProperty statusProperty() { return new SimpleStringProperty(status); }

    // Для отображения в TableView (заглушки - нужно будет реализовать)
    public StringProperty bookTitleProperty() { return new SimpleStringProperty("Книга #" + bookId); }
    public StringProperty memberNameProperty() { return new SimpleStringProperty("Читатель #" + memberId); }
    public IntegerProperty daysRemainingProperty() {
        return new SimpleIntegerProperty((int) getDaysRemaining());
    }
}