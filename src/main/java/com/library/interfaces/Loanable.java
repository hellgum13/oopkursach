package main.java.com.library.interfaces;

import java.time.LocalDate;

public interface Loanable {
    int getLoanPeriod();
    boolean canBeBorrowed();
    LocalDate calculateDueDate();
}