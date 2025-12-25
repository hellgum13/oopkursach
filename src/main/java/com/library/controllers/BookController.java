package main.java.com.library.controllers;

import main.java.com.library.models.Book;
import main.java.com.library.services.BookService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.geometry.Insets;
import java.util.ArrayList;
import java.util.List;

public class BookController {

    @FXML private TableView<Book> booksTable;
    @FXML private TextField searchField;
    @FXML private TextField titleField;
    @FXML private TextField authorField;
    @FXML private TextField genreField;
    @FXML private TextField yearField;
    @FXML private TextField copiesField;
    @FXML private ComboBox<String> genreFilterComboBox;

    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button editButton;

    private BookService bookService = new BookService();
    private ObservableList<Book> books = FXCollections.observableArrayList();
    private Book selectedBookForEdit = null; // Храним книгу для редактирования

    @FXML
    public void initialize() {
        booksTable.setItems(books);

        // Настройка колонок таблицы
        setupTableColumns();

        // Загрузка жанров в ComboBox
        loadGenres();

        // Обработчик выбора в таблице
        booksTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates()
        );

        loadBooks();
    }

    private void setupTableColumns() {
        booksTable.getColumns().clear();

        // ID
        TableColumn<Book, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());

        // Название
        TableColumn<Book, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getTitle()));

        // Автор
        TableColumn<Book, String> authorCol = new TableColumn<>("Автор");
        authorCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getAuthor()));

        // Жанр
        TableColumn<Book, String> genreCol = new TableColumn<>("Жанр");
        genreCol.setCellValueFactory(cellData -> {
            String genre = cellData.getValue().getGenre();
            return new SimpleStringProperty(genre != null ? genre : "");
        });

        // Год
        TableColumn<Book, Integer> yearCol = new TableColumn<>("Год");
        yearCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getYear()).asObject());

        // Доступно
        TableColumn<Book, Integer> availableCol = new TableColumn<>("Доступно");
        availableCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getAvailableCopies()).asObject());

        // Всего
        TableColumn<Book, Integer> totalCol = new TableColumn<>("Всего");
        totalCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getTotalCopies()).asObject());

        booksTable.getColumns().addAll(idCol, titleCol, authorCol, genreCol, yearCol, availableCol, totalCol);

        // Настройка ширины
        idCol.setPrefWidth(50);
        titleCol.setPrefWidth(200);
        authorCol.setPrefWidth(150);
        genreCol.setPrefWidth(120);
        yearCol.setPrefWidth(70);
        availableCol.setPrefWidth(70);
        totalCol.setPrefWidth(70);
    }

    private void loadGenres() {
        List<String> genres = bookService.getAllGenres();
        genreFilterComboBox.getItems().clear();
        genreFilterComboBox.getItems().add("Все жанры");
        genreFilterComboBox.getItems().addAll(genres);
        genreFilterComboBox.setValue("Все жанры");
    }

    @FXML
    private void filterByGenre() {
        String selectedGenre = genreFilterComboBox.getValue();

        if (selectedGenre == null || "Все жанры".equals(selectedGenre)) {
            loadBooks();
        } else {
            books.clear();
            List<Book> filteredBooks = bookService.searchByGenre(selectedGenre);
            books.addAll(filteredBooks);
        }
    }

    private void updateButtonStates() {
        Book selectedBook = booksTable.getSelectionModel().getSelectedItem();
        editButton.setDisable(selectedBook == null);
    }

    @FXML
    private void loadBooks() {
        books.clear();
        List<Book> allBooks = bookService.getAllBooks();
        books.addAll(allBooks);
        updateButtonStates();
        loadGenres();
    }

    @FXML
    private void searchBooks() {
        String keyword = searchField.getText().trim();
        if (!keyword.isEmpty()) {
            books.clear();
            List<Book> foundBooks = bookService.searchBooks(keyword);
            books.addAll(foundBooks);
        } else {
            loadBooks();
        }
    }

    @FXML
    private void addBook() {
        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String genre = genreField.getText().trim();

            if (title.isEmpty() || author.isEmpty()) {
                showAlert("Ошибка", "Заполните обязательные поля: Название и Автор");
                return;
            }

            int year = 0;
            if (!yearField.getText().trim().isEmpty()) {
                try {
                    year = Integer.parseInt(yearField.getText().trim());
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Год должен быть числом");
                    return;
                }
            }

            int copies = 1;
            if (!copiesField.getText().trim().isEmpty()) {
                try {
                    copies = Integer.parseInt(copiesField.getText().trim());
                    if (copies <= 0) {
                        showAlert("Ошибка", "Количество копий должно быть больше 0");
                        return;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Количество копий должно быть числом");
                    return;
                }
            }

            Book newBook = new Book(title, author, genre, year, copies);
            boolean success = bookService.addBook(newBook);

            if (success) {
                loadBooks();
                clearFields();
                exitEditMode();
                showAlert("Успех", "Книга добавлена");
            } else {
                showAlert("Ошибка", "Не удалось добавить книгу");
            }
        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void updateBook() {
        if (selectedBookForEdit == null) {
            showAlert("Ошибка", "Сначала выберите книгу и нажмите 'Редактировать'");
            return;
        }

        try {
            String title = titleField.getText().trim();
            String author = authorField.getText().trim();
            String genre = genreField.getText().trim();

            if (title.isEmpty() || author.isEmpty()) {
                showAlert("Ошибка", "Заполните обязательные поля: Название и Автор");
                return;
            }

            int year = 0;
            if (!yearField.getText().trim().isEmpty()) {
                try {
                    year = Integer.parseInt(yearField.getText().trim());
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Год должен быть числом");
                    return;
                }
            }

            int copies = 1;
            if (!copiesField.getText().trim().isEmpty()) {
                try {
                    copies = Integer.parseInt(copiesField.getText().trim());
                    if (copies <= 0) {
                        showAlert("Ошибка", "Количество копий должно быть больше 0");
                        return;
                    }
                } catch (NumberFormatException e) {
                    showAlert("Ошибка", "Количество копий должно быть числом");
                    return;
                }
            }

            // Проверяем выданные копии
            int currentlyBorrowed = selectedBookForEdit.getTotalCopies() - selectedBookForEdit.getAvailableCopies();
            if (copies < currentlyBorrowed) {
                showAlert("Ошибка", "Нельзя уменьшить общее количество до " + copies +
                        ", так как сейчас выдано " + currentlyBorrowed + " копий");
                return;
            }

            // Обновляем книгу
            selectedBookForEdit.setTitle(title);
            selectedBookForEdit.setAuthor(author);
            selectedBookForEdit.setGenre(genre);
            selectedBookForEdit.setYear(year);
            selectedBookForEdit.setTotalCopies(copies);
            selectedBookForEdit.setAvailableCopies(copies - currentlyBorrowed);

            boolean success = bookService.updateBook(selectedBookForEdit);

            if (success) {
                loadBooks();
                clearFields();
                exitEditMode();
                showAlert("Успех", "Данные книги обновлены");
            } else {
                showAlert("Ошибка", "Не удалось обновить данные книги");
            }

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
        }
    }
    @FXML
    private void showRegressionAnalysis() {
        // Создаем диалоговое окно
        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle("📈 Линейный регрессионный анализ");
        dialog.setHeaderText("Модель: y = a + b*x");
        dialog.getDialogPane().setPrefSize(700, 500);

        // Вкладки
        TabPane tabPane = new TabPane();

        // Вкладка 1: Результаты анализа
        Tab resultsTab = new Tab("📊 Результаты");
        resultsTab.setContent(createResultsTab());

        // Вкладка 2: Методология
        Tab methodTab = new Tab("📘 Методология");
        methodTab.setContent(createMethodologyTab());

        tabPane.getTabs().addAll(resultsTab, methodTab);

        dialog.getDialogPane().setContent(tabPane);

        ButtonType closeButton = new ButtonType("Закрыть", ButtonBar.ButtonData.CANCEL_CLOSE);
        dialog.getDialogPane().getButtonTypes().add(closeButton);

        dialog.showAndWait();
    }

    private ScrollPane createResultsTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        SimpleRegressionAnalyzer analyzer = new SimpleRegressionAnalyzer();
        SimpleRegressionAnalyzer.RegressionResult result = analyzer.analyzeBookDemand();

        if (!result.hasData) {
            content.getChildren().add(new Label(result.errorMessage));
            return new ScrollPane(content);
        }

        // Заголовок
        Label title = new Label("РЕЗУЛЬТАТЫ ЛИНЕЙНОЙ РЕГРЕССИИ");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #1976D2;");

        // Таблица с результатами
        TableView<SimpleRegressionAnalyzer.BookRegression> table = new TableView<>();
        table.setPrefHeight(350);

        // Колонка книги
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> bookCol = new TableColumn<>("Книга");
        bookCol.setCellValueFactory(cellData -> {
            String titleText = cellData.getValue().title;
            return new SimpleStringProperty(
                    titleText.length() > 35 ? titleText.substring(0, 32) + "..." : titleText
            );
        });
        bookCol.setPrefWidth(250);

        // Колонка текущего спроса
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> currentCol = new TableColumn<>("Текущий");
        currentCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().currentDemand)));
        currentCol.setPrefWidth(70);

        // Колонка прогноза
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> predictCol = new TableColumn<>("Прогноз");
        predictCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.valueOf(cellData.getValue().predictedDemand)));
        predictCol.setPrefWidth(70);

        // Колонка тренда
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> trendCol = new TableColumn<>("Тренд");
        trendCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().trend));
        trendCol.setPrefWidth(150);

        // Колонка коэффициента b
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> slopeCol = new TableColumn<>("Коэфф. b");
        slopeCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%.3f", cellData.getValue().slope)));
        slopeCol.setPrefWidth(80);

        // Колонка R²
        TableColumn<SimpleRegressionAnalyzer.BookRegression, String> r2Col = new TableColumn<>("R²");
        r2Col.setCellValueFactory(cellData ->
                new SimpleStringProperty(String.format("%.2f", cellData.getValue().rSquared)));
        r2Col.setPrefWidth(60);

        table.getColumns().addAll(bookCol, currentCol, predictCol, trendCol, slopeCol, r2Col);

        // Показываем только топ-10 книг
        List<SimpleRegressionAnalyzer.BookRegression> topResults = result.results;
        if (topResults.size() > 10) {
            topResults = topResults.subList(0, 10);
        }
        table.getItems().addAll(topResults);

        // Статистика по трендам
        VBox statsBox = new VBox(5);
        statsBox.setPadding(new Insets(10, 0, 0, 0));

        int growing = 0, falling = 0, stable = 0;
        for (SimpleRegressionAnalyzer.BookRegression br : result.results) {
            if (br.trend.contains("РОСТ")) growing++;
            else if (br.trend.contains("СПАД")) falling++;
            else stable++;
        }

        Label statsTitle = new Label("СТАТИСТИКА ТРЕНДОВ:");
        statsTitle.setStyle("-fx-font-weight: bold;");

        Label statsText = new Label(String.format(
                "📈 Растет: %d книг | 📉 Падает: %d книг | ⚖ Стабильно: %d книг",
                growing, falling, stable
        ));

        statsBox.getChildren().addAll(statsTitle, statsText);

        content.getChildren().addAll(title, table, statsBox);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    private ScrollPane createMethodologyTab() {
        VBox content = new VBox(10);
        content.setPadding(new Insets(10));

        Label title = new Label("МЕТОД ЛИНЕЙНОЙ РЕГРЕССИИ");
        title.setStyle("-fx-font-weight: bold; -fx-font-size: 16; -fx-text-fill: #388E3C;");

        // Описание метода
        TextArea description = new TextArea(
                "МАТЕМАТИЧЕСКАЯ МОДЕЛЬ:\n" +
                        "y = a + b*x\n\n" +

                        "ОБОЗНАЧЕНИЯ:\n" +
                        "• y - зависимая переменная (прогнозируемый спрос)\n" +
                        "• x - независимая переменная (временной период)\n" +
                        "• a - свободный член\n" +
                        "• b - коэффициент регрессии\n\n" +

                        "РАСЧЕТ КОЭФФИЦИЕНТОВ:\n" +
                        "b = [n*Σ(xy) - Σx*Σy] / [n*Σ(x²) - (Σx)²]\n" +
                        "a = (Σy - b*Σx) / n\n\n" +

                        "КОЭФФИЦИЕНТ ДЕТЕРМИНАЦИИ R²:\n" +
                        "• R² = 1 - (SS_res / SS_tot)\n" +
                        "где:\n" +
                        "  SS_res - сумма квадратов остатков (необъясненная изменчивость)\n" +
                        "  SS_tot - общая сумма квадратов (полная изменчивость)\n" +
                        "• Показывает, какая доля дисперсии зависимой\n" +
                        "  переменной объясняется моделью\n" +
                        "• Значения: от 0 (плохо) до 1 (отлично)\n" +
                        "• Пример: R² = 0.85 означает, что 85% изменений спроса\n" +
                        "  объясняются нашей моделью\n\n" +

                        "ИНТЕРПРЕТАЦИЯ КОЭФФИЦИЕНТА b:\n" +
                        "• b > 0: положительный тренд (спрос растет)\n" +
                        "• b < 0: отрицательный тренд (спрос падает)\n" +
                        "• b = 0: отсутствие тренда\n"
        );
        description.setEditable(false);
        description.setWrapText(true);
        description.setPrefHeight(400);
        description.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 12;");

        content.getChildren().addAll(title, description);

        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        return scrollPane;
    }

    @FXML
    private void deleteBook() {
        Book selectedBook = booksTable.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            if (selectedBook.getAvailableCopies() < selectedBook.getTotalCopies()) {
                showAlert("Ошибка", "Нельзя удалить книгу, которая сейчас выдана читателям");
                return;
            }

            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Подтверждение удаления");
            confirmAlert.setHeaderText("Удалить книгу?");
            confirmAlert.setContentText("Вы действительно хотите удалить книгу: \"" +
                    selectedBook.getTitle() + "\"?");

            if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
                boolean success = bookService.deleteBook(selectedBook.getId());
                if (success) {
                    loadBooks();
                    clearFields();
                    exitEditMode();
                    showAlert("Успех", "Книга удалена");
                } else {
                    showAlert("Ошибка", "Не удалось удалить книгу");
                }
            }
        } else {
            showAlert("Ошибка", "Выберите книгу для удаления");
        }
    }

    @FXML
    private void editBook() {
        Book selectedBook = booksTable.getSelectionModel().getSelectedItem();
        if (selectedBook != null) {
            selectedBookForEdit = selectedBook;

            titleField.setText(selectedBook.getTitle());
            authorField.setText(selectedBook.getAuthor());
            genreField.setText(selectedBook.getGenre() != null ? selectedBook.getGenre() : "");
            yearField.setText(selectedBook.getYear() > 0 ? String.valueOf(selectedBook.getYear()) : "");
            copiesField.setText(String.valueOf(selectedBook.getTotalCopies()));

            enterEditMode();

            showAlert("Редактирование",
                    "Редактирование книги: \"" + selectedBook.getTitle() + "\"\n" +
                            "Измените данные в полях и нажмите 'Обновить'");
        } else {
            showAlert("Ошибка", "Выберите книгу для редактирования");
        }
    }

    @FXML
    private void showStatistics() {
        List<Book> allBooks = bookService.getAllBooks();

        int totalBooks = allBooks.size();
        int totalCopies = 0;
        int availableCopies = 0;
        int borrowedCopies = 0;

        java.util.Map<String, Integer> genreCount = new java.util.HashMap<>();

        for (Book book : allBooks) {
            totalCopies += book.getTotalCopies();
            availableCopies += book.getAvailableCopies();
            borrowedCopies += (book.getTotalCopies() - book.getAvailableCopies());

            String genre = book.getGenre();
            if (genre == null || genre.trim().isEmpty()) {
                genre = "Без жанра";
            }
            genreCount.put(genre, genreCount.getOrDefault(genre, 0) + 1);
        }

        StringBuilder genreStats = new StringBuilder();
        for (java.util.Map.Entry<String, Integer> entry : genreCount.entrySet()) {
            genreStats.append("   ").append(entry.getKey()).append(": ").append(entry.getValue()).append("\n");
        }


        showAlert("📊 Статистика по книгам",
                "📚 Общая статистика:\n" +
                        "   Всего книг: " + totalBooks + "\n" +
                        "   Общее количество копий: " + totalCopies + "\n" +
                        "   Доступно копий: " + availableCopies + "\n" +
                        "   Выдано копий: " + borrowedCopies + "\n\n" +
                        "🎭 Распределение по жанрам:\n" + genreStats.toString() +
                        "\n📈 Процент доступности: " +
                        (totalCopies > 0 ? String.format("%.1f", (double) availableCopies / totalCopies * 100) : "0") + "%");
    }

    private void enterEditMode() {
        addButton.setVisible(false);
        updateButton.setVisible(true);
    }

    private void exitEditMode() {
        addButton.setVisible(true);
        updateButton.setVisible(false);
        selectedBookForEdit = null;
    }

    private void clearFields() {
        titleField.clear();
        authorField.clear();
        genreField.clear();
        yearField.clear();
        copiesField.clear();
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}