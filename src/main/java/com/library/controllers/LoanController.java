package main.java.com.library.controllers;

import main.java.com.library.models.Book;
import main.java.com.library.models.Loan;
import main.java.com.library.models.Member;
import main.java.com.library.services.BookService;
import main.java.com.library.services.LoanService;
import main.java.com.library.services.MemberService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.util.Callback;

import java.time.LocalDate;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleObjectProperty;

public class LoanController {

    @FXML private TableView<Loan> loansTable;
    @FXML private ComboBox<Book> bookComboBox;
    @FXML private ComboBox<Member> memberComboBox;
    @FXML private DatePicker dueDatePicker;
    @FXML private TextField daysField;

    private LoanService loanService = new LoanService();
    private BookService bookService = new BookService();
    private MemberService memberService = new MemberService();

    private ObservableList<Loan> loans = FXCollections.observableArrayList();
    private ObservableList<Book> availableBooks = FXCollections.observableArrayList();
    private ObservableList<Member> activeMembers = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        loansTable.setItems(loans);

        // Настройка колонок таблицы
        setupTableColumns();

        // Настраиваем отображение книг в ComboBox
        bookComboBox.setCellFactory(new Callback<ListView<Book>, ListCell<Book>>() {
            @Override
            public ListCell<Book> call(ListView<Book> param) {
                return new ListCell<Book>() {
                    @Override
                    protected void updateItem(Book book, boolean empty) {
                        super.updateItem(book, empty);
                        if (empty || book == null) {
                            setText(null);
                        } else {
                            setText(book.getTitle() + " - " + book.getAuthor() + " (ID: " + book.getId() + ")");
                        }
                    }
                };
            }
        });

        // Настраиваем отображение в выбранном элементе
        bookComboBox.setButtonCell(new ListCell<Book>() {
            @Override
            protected void updateItem(Book book, boolean empty) {
                super.updateItem(book, empty);
                if (empty || book == null) {
                    setText(null);
                } else {
                    setText(book.getTitle() + " - " + book.getAuthor() + " (ID: " + book.getId() + ")");
                }
            }
        });

        // Настраиваем отображение читателей в ComboBox
        memberComboBox.setCellFactory(new Callback<ListView<Member>, ListCell<Member>>() {
            @Override
            public ListCell<Member> call(ListView<Member> param) {
                return new ListCell<Member>() {
                    @Override
                    protected void updateItem(Member member, boolean empty) {
                        super.updateItem(member, empty);
                        if (empty || member == null) {
                            setText(null);
                        } else {
                            setText(member.getFirstName() + " " + member.getLastName() + " (ID: " + member.getId() + ")");
                        }
                    }
                };
            }
        });

        // Настраиваем отображение в выбранном элементе
        memberComboBox.setButtonCell(new ListCell<Member>() {
            @Override
            protected void updateItem(Member member, boolean empty) {
                super.updateItem(member, empty);
                if (empty || member == null) {
                    setText(null);
                } else {
                    setText(member.getFirstName() + " " + member.getLastName() + " (ID: " + member.getId() + ")");
                }
            }
        });

        bookComboBox.setItems(availableBooks);
        memberComboBox.setItems(activeMembers);

        // Установка даты по умолчанию
        dueDatePicker.setValue(LocalDate.now().plusDays(14));
        daysField.setText("14");

        loadData();
    }
    private void setupTableColumns() {
        // Очищаем существующие колонки
        loansTable.getColumns().clear();

        // ID колонка
        TableColumn<Loan, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());

        // Колонка книги
        TableColumn<Loan, String> bookCol = new TableColumn<>("Книга");
        bookCol.setCellValueFactory(cellData -> {
            Loan loan = cellData.getValue();
            String bookTitle = loan.getBookTitle();
            if (bookTitle == null || bookTitle.isEmpty()) {
                return new SimpleStringProperty("Книга #" + loan.getBookId());
            }
            return new SimpleStringProperty(bookTitle);
        });

        // Колонка читателя
        TableColumn<Loan, String> memberCol = new TableColumn<>("Читатель");
        memberCol.setCellValueFactory(cellData -> {
            Loan loan = cellData.getValue();
            String memberName = loan.getMemberName();
            if (memberName == null || memberName.isEmpty()) {
                return new SimpleStringProperty("Читатель #" + loan.getMemberId());
            }
            return new SimpleStringProperty(memberName);
        });

        // Колонка даты выдачи
        TableColumn<Loan, LocalDate> loanDateCol = new TableColumn<>("Дата выдачи");
        loanDateCol.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getLoanDate()));

        // Колонка срока возврата
        TableColumn<Loan, LocalDate> dueDateCol = new TableColumn<>("Вернуть до");
        dueDateCol.setCellValueFactory(cellData ->
                new SimpleObjectProperty<>(cellData.getValue().getDueDate()));

        // Колонка статуса
        TableColumn<Loan, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getStatus()));

        // Добавляем колонки в таблицу
        loansTable.getColumns().addAll(idCol, bookCol, memberCol, loanDateCol, dueDateCol, statusCol);

        // Настройка ширины колонок
        idCol.setPrefWidth(50);
        bookCol.setPrefWidth(250);
        memberCol.setPrefWidth(150);
        loanDateCol.setPrefWidth(100);
        dueDateCol.setPrefWidth(100);
        statusCol.setPrefWidth(80);
    }

    @FXML
    private void loadData() {
        // Загрузка активных выдач
        loans.clear();
        List<Loan> activeLoans = loanService.getActiveLoans();
        loans.addAll(activeLoans);

        // Загрузка доступных книг
        availableBooks.clear();
        List<Book> books = bookService.getAllBooks();
        availableBooks.addAll(books);

        // Загрузка АКТИВНЫХ читателей (только активных!)
        activeMembers.clear();
        List<Member> members = memberService.getActiveMembers(); // Используем новый метод
        activeMembers.addAll(members);
    }


    @FXML
    private void borrowBook() {
        Book selectedBook = bookComboBox.getSelectionModel().getSelectedItem();
        Member selectedMember = memberComboBox.getSelectionModel().getSelectedItem();
        LocalDate dueDate = dueDatePicker.getValue();

        if (selectedBook == null || selectedMember == null || dueDate == null) {
            showAlert("Ошибка", "Выберите книгу, читателя и дату возврата");
            return;
        }

        if (dueDate.isBefore(LocalDate.now())) {
            showAlert("Ошибка", "Дата возврата не может быть в прошлом");
            return;
        }

        // Дополнительная проверка активности читателя (хотя в ComboBox только активные)
        if (!selectedMember.isActive()) {
            showAlert("Ошибка", "Нельзя выдать книгу неактивному читателю: " +
                    selectedMember.getFirstName() + " " + selectedMember.getLastName());
            return;
        }

        try {
            boolean success = loanService.borrowBook(
                    selectedBook.getId(),
                    selectedMember.getId(),
                    dueDate
            );

            if (success) {
                loadData();
                showAlert("Успех", "Книга выдана");
            } else {
                showAlert("Ошибка", "Не удалось выдать книгу. Возможно, книга недоступна.");
            }

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка: " + e.getMessage());
        }
    }

    @FXML
    private void returnBook() {
        Loan selectedLoan = loansTable.getSelectionModel().getSelectedItem();
        if (selectedLoan != null) {
            boolean success = loanService.returnBook(selectedLoan.getId());
            if (success) {
                loadData();
                showAlert("Успех", "Книга возвращена");
            } else {
                showAlert("Ошибка", "Не удалось вернуть книгу");
            }
        } else {
            showAlert("Ошибка", "Выберите выдачу для возврата");
        }
    }

    @FXML
    private void renewLoan() {
        Loan selectedLoan = loansTable.getSelectionModel().getSelectedItem();
        if (selectedLoan != null) {
            // Проверяем, что выдача активна
            if (!"ACTIVE".equals(selectedLoan.getStatus())) {
                showAlert("Ошибка", "Нельзя продлить возвращенную книгу");
                return;
            }

            // Увеличиваем срок на 7 дней
            LocalDate newDueDate = selectedLoan.getDueDate().plusDays(7);

            // Обновляем дату в базе данных
            boolean success = loanService.renewLoan(selectedLoan.getId(), newDueDate);

            if (success) {
                // Обновляем объект в памяти
                selectedLoan.setDueDate(newDueDate);

                // Обновляем отображение в таблице
                loansTable.refresh();

                showAlert("Успех", "Срок продлен до " + newDueDate);
            } else {
                showAlert("Ошибка", "Не удалось продлить срок");
            }
        } else {
            showAlert("Ошибка", "Выберите выдачу для продления");
        }
    }

    @FXML
    private void updateDueDate() {
        try {
            int days = Integer.parseInt(daysField.getText());
            if (days > 0) {
                dueDatePicker.setValue(LocalDate.now().plusDays(days));
            }
        } catch (NumberFormatException e) {
            // Игнорируем некорректный ввод
        }
    }

    @FXML
    private void showOverdueLoans() {
        loans.clear();
        List<Loan> overdueLoans = loanService.getOverdueLoans();
        loans.addAll(overdueLoans);

        if (overdueLoans.isEmpty()) {
            showAlert("Информация", "Просроченных выдач нет");
        } else {
            showAlert("Внимание", "Найдено просроченных выдач: " + overdueLoans.size());
        }
    }

    @FXML
    private void showAllLoans() {
        loans.clear();
        List<Loan> allLoans = loanService.getAllLoans(); // Нужно создать этот метод
        loans.addAll(allLoans);
    }

    @FXML
    private void generateReport() {
        // Простой отчет
        List<Loan> allLoans = loanService.getActiveLoans();
        showAlert("Отчет по выдачам",
                "Активных выдач: " + allLoans.size() + "\n" +
                        "Просроченных: " + loanService.getOverdueLoans().size());
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}