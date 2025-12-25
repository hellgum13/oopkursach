package main.java.com.library.services;

import main.java.com.library.models.Book;

import java.util.*;
import java.util.stream.Collectors;

public class LibraryService {
    private BookService bookService = new BookService();
    private MemberService memberService = new MemberService();
    private LoanService loanService = new LoanService();

    // 1. Stream API методы из лабы 5.2
    public Map<String, Long> getBooksCountByAuthor() {
        List<Book> books = bookService.getAllBooks();
        return books.stream()
                .collect(Collectors.groupingBy(
                        Book::getAuthor,
                        Collectors.counting()
                ));
    }

    // 2. Книги без доступных экземпляров
    public List<Book> getBooksWithNoAvailableCopies() {
        return bookService.getAllBooks().stream()
                .filter(book -> book.getAvailableCopies() == 0)
                .collect(Collectors.toList());
    }

    // 3. Статистика
    public Map<String, Integer> getStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("Всего книг", bookService.getAllBooks().size());
        stats.put("Всего читателей", memberService.getAllMembers().size());
        stats.put("Активные выдачи", loanService.getActiveLoans().size());
        stats.put("Просроченные выдачи", loanService.getOverdueLoans().size());
        return stats;
    }

    // Геттеры для сервисов
    public BookService getBookService() { return bookService; }
    public MemberService getMemberService() { return memberService; }
    public LoanService getLoanService() { return loanService; }
}