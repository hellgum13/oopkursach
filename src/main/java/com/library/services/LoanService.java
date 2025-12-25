package main.java.com.library.services;

import main.java.com.library.models.Loan;
import main.java.com.library.utils.DatabaseManager;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class LoanService {

    public boolean borrowBook(int bookId, int memberId, LocalDate dueDate) {
        String checkBookSql = "SELECT available_copies FROM books WHERE book_id = ?";
        String checkMemberSql = "SELECT is_active FROM members WHERE member_id = ?";
        String borrowSql = "INSERT INTO loans (book_id, member_id, due_date) VALUES (?, ?, ?)";
        String updateBookSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id = ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            // 1. Проверяем доступность книги
            try (PreparedStatement pstmt = conn.prepareStatement(checkBookSql)) {
                pstmt.setInt(1, bookId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next() && rs.getInt("available_copies") > 0) {

                        // 2. Проверяем активность читателя
                        try (PreparedStatement memberStmt = conn.prepareStatement(checkMemberSql)) {
                            memberStmt.setInt(1, memberId);
                            try (ResultSet memberRs = memberStmt.executeQuery()) {
                                if (memberRs.next() && memberRs.getBoolean("is_active")) {

                                    // 3. Создаем запись о выдаче
                                    try (PreparedStatement borrowStmt = conn.prepareStatement(borrowSql)) {
                                        borrowStmt.setInt(1, bookId);
                                        borrowStmt.setInt(2, memberId);
                                        borrowStmt.setDate(3, Date.valueOf(dueDate));

                                        if (borrowStmt.executeUpdate() > 0) {
                                            // 4. Обновляем количество доступных книг
                                            try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql)) {
                                                updateStmt.setInt(1, bookId);
                                                updateStmt.executeUpdate();
                                            }

                                            conn.commit();
                                            return true;
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }


    public List<Loan> getActiveLoans() {
        List<Loan> loans = new ArrayList<>();

        String sql = """
        SELECT 
            l.loan_id, 
            l.book_id, 
            l.member_id,
            l.loan_date,
            l.due_date,
            l.return_date,
            l.status,
            b.title,
            b.author,
            m.first_name,
            m.last_name
        FROM loans l
        LEFT JOIN books b ON l.book_id = b.book_id
        LEFT JOIN members m ON l.member_id = m.member_id
        WHERE l.status = 'ACTIVE' OR l.status IS NULL
        ORDER BY l.due_date
        """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("=== ЗАГРУЗКА ИЗ БД ===");

            while (rs.next()) {
                // Создаем объект Loan
                Loan loan = new Loan(
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDate("loan_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate()
                );

                loan.setId(rs.getInt("loan_id"));

                // Статус
                String status = rs.getString("status");
                loan.setStatus(status != null ? status : "ACTIVE");

                // ВАЖНО: Устанавливаем названия напрямую из ResultSet
                String bookTitle = rs.getString("title");
                String bookAuthor = rs.getString("author");
                String memberFirstName = rs.getString("first_name");
                String memberLastName = rs.getString("last_name");

                System.out.println("Загружено из БД:");
                System.out.println("  bookTitle: " + bookTitle);
                System.out.println("  bookAuthor: " + bookAuthor);
                System.out.println("  memberFirstName: " + memberFirstName);
                System.out.println("  memberLastName: " + memberLastName);

                // Устанавливаем в Loan объект
                if (bookTitle != null && bookAuthor != null) {
                    loan.setBookTitle(bookTitle + " - " + bookAuthor);
                }

                if (memberFirstName != null && memberLastName != null) {
                    loan.setMemberName(memberFirstName + " " + memberLastName);
                }

                loans.add(loan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loans;
    }

    public boolean returnBook(int loanId) {
        String getBookSql = "SELECT book_id FROM loans WHERE loan_id = ?";
        String returnSql = "UPDATE loans SET return_date = CURRENT_DATE, status = 'RETURNED' WHERE loan_id = ?";
        String updateBookSql = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id = ?";

        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);

            int bookId = -1;

            // 1. Получаем ID книги
            try (PreparedStatement pstmt = conn.prepareStatement(getBookSql)) {
                pstmt.setInt(1, loanId);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        bookId = rs.getInt("book_id");
                    }
                }
            }

            if (bookId != -1) {
                // 2. Обновляем запись о выдаче
                try (PreparedStatement returnStmt = conn.prepareStatement(returnSql)) {
                    returnStmt.setInt(1, loanId);

                    if (returnStmt.executeUpdate() > 0) {
                        // 3. Увеличиваем количество доступных книг
                        try (PreparedStatement updateStmt = conn.prepareStatement(updateBookSql)) {
                            updateStmt.setInt(1, bookId);
                            updateStmt.executeUpdate();
                        }

                        conn.commit();
                        return true;
                    }
                }
            }

            conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<Loan> getOverdueLoans() {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT l.*, b.title as book_title, " +
                "m.first_name || ' ' || m.last_name as member_name " +
                "FROM loans l " +
                "JOIN books b ON l.book_id = b.book_id " +
                "JOIN members m ON l.member_id = m.member_id " +
                "WHERE (l.status = 'ACTIVE' OR l.status IS NULL) " +
                "AND l.due_date < CURRENT_DATE " +
                "ORDER BY l.due_date";

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Loan loan = new Loan(
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDate("loan_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate()
                );
                loan.setId(rs.getInt("loan_id"));
                loan.setStatus("OVERDUE");
                loan.setBookTitle(rs.getString("book_title"));
                loan.setMemberName(rs.getString("member_name"));
                loans.add(loan);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return loans;
    }
    public boolean renewLoan(int loanId, LocalDate newDueDate) {
        String sql = "UPDATE loans SET due_date = ? WHERE loan_id = ? AND status = 'ACTIVE'";

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(newDueDate));
            pstmt.setInt(2, loanId);

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public List<Loan> getAllLoans() {
        List<Loan> loans = new ArrayList<>();

        String sql = """
        SELECT 
            l.loan_id, 
            l.book_id, 
            l.member_id,
            l.loan_date,
            l.due_date,
            l.return_date,
            l.status,
            b.title,
            b.author,
            m.first_name,
            m.last_name
        FROM loans l
        LEFT JOIN books b ON l.book_id = b.book_id
        LEFT JOIN members m ON l.member_id = m.member_id
        ORDER BY l.due_date
        """;

        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // Создаем объект Loan
                Loan loan = new Loan(
                        rs.getInt("book_id"),
                        rs.getInt("member_id"),
                        rs.getDate("loan_date").toLocalDate(),
                        rs.getDate("due_date").toLocalDate()
                );

                loan.setId(rs.getInt("loan_id"));

                // Статус
                String status = rs.getString("status");
                loan.setStatus(status != null ? status : "ACTIVE");

                // Дата возврата
                Date returnDate = rs.getDate("return_date");
                if (returnDate != null) {
                    loan.setReturnDate(returnDate.toLocalDate());
                }

                // Устанавливаем названия
                String bookTitle = rs.getString("title");
                String bookAuthor = rs.getString("author");
                String memberFirstName = rs.getString("first_name");
                String memberLastName = rs.getString("last_name");

                if (bookTitle != null && bookAuthor != null) {
                    loan.setBookTitle(bookTitle + " - " + bookAuthor);
                }

                if (memberFirstName != null && memberLastName != null) {
                    loan.setMemberName(memberFirstName + " " + memberLastName);
                }

                loans.add(loan);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return loans;
    }
}