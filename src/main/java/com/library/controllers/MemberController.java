package main.java.com.library.controllers;

import main.java.com.library.models.Member;
import main.java.com.library.services.MemberService;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;

public class MemberController {

    @FXML private TableView<Member> membersTable;
    @FXML private TextField searchField;
    @FXML private TextField nameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private ChoiceBox<String> typeChoiceBox;

    // Добавляем ссылки на кнопки
    @FXML private Button addButton;
    @FXML private Button updateButton;
    @FXML private Button editButton;
    @FXML private Button deactivateButton;
    @FXML private Button activateButton;

    private MemberService memberService = new MemberService();
    private ObservableList<Member> members = FXCollections.observableArrayList();
    private Member selectedMemberForEdit = null; // Для отслеживания редактируемого читателя

    @FXML
    public void initialize() {
        // Настройка ChoiceBox
        typeChoiceBox.setItems(FXCollections.observableArrayList(
                "СТУДЕНТ", "ПРЕПОДАВАТЕЛЬ", "ВНЕШНИЙ"
        ));
        typeChoiceBox.setValue("СТУДЕНТ");

        membersTable.setItems(members);

        // Настройка колонок таблицы
        setupTableColumns();

        // Обработчик выбора в таблице
        membersTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> updateButtonStates()
        );

        loadMembers();
    }

    private void setupTableColumns() {
        // Очищаем существующие колонки
        membersTable.getColumns().clear();

        // ID колонка
        TableColumn<Member, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(cellData ->
                new SimpleIntegerProperty(cellData.getValue().getId()).asObject());

        // Имя колонка
        TableColumn<Member, String> firstNameCol = new TableColumn<>("Имя");
        firstNameCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getFirstName()));

        // Фамилия колонка
        TableColumn<Member, String> lastNameCol = new TableColumn<>("Фамилия");
        lastNameCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getLastName()));

        // Email колонка
        TableColumn<Member, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getEmail()));

        // Тип колонка
        TableColumn<Member, String> typeCol = new TableColumn<>("Тип");
        typeCol.setCellValueFactory(cellData ->
                new SimpleStringProperty(cellData.getValue().getMembershipType()));

        // Телефон колонка
        TableColumn<Member, String> phoneCol = new TableColumn<>("Телефон");
        phoneCol.setCellValueFactory(cellData -> {
            Member member = cellData.getValue();
            String phone = member.getPhone();
            return new SimpleStringProperty(phone != null ? phone : "");
        });

        // Статус колонка
        TableColumn<Member, String> statusCol = new TableColumn<>("Статус");
        statusCol.setCellValueFactory(cellData -> {
            Member member = cellData.getValue();
            String status = member.isActive() ? "Активен" : "Неактивен";
            return new SimpleStringProperty(status);
        });

        // Добавляем колонки в таблицу
        membersTable.getColumns().addAll(
                idCol, firstNameCol, lastNameCol, emailCol,
                typeCol, phoneCol, statusCol
        );

        // Настройка ширины колонок
        idCol.setPrefWidth(50);
        firstNameCol.setPrefWidth(100);
        lastNameCol.setPrefWidth(120);
        emailCol.setPrefWidth(180);
        typeCol.setPrefWidth(100);
        phoneCol.setPrefWidth(120);
        statusCol.setPrefWidth(80);
    }

    // Обновление состояния кнопок в зависимости от выбранного читателя
    private void updateButtonStates() {
        Member selectedMember = membersTable.getSelectionModel().getSelectedItem();

        if (selectedMember != null) {
            // Показываем/скрываем кнопки активации/деактивации
            if (selectedMember.isActive()) {
                deactivateButton.setVisible(true);
                activateButton.setVisible(false);
            } else {
                deactivateButton.setVisible(false);
                activateButton.setVisible(true);
            }

            // Активируем кнопки действий
            editButton.setDisable(false);
            deactivateButton.setDisable(false);
            activateButton.setDisable(false);
        } else {
            // Если ничего не выбрано, деактивируем кнопки действий
            editButton.setDisable(true);
            deactivateButton.setDisable(true);
            activateButton.setDisable(true);
        }
    }

    @FXML
    private void loadMembers() {
        members.clear();
        List<Member> allMembers = memberService.getAllMembers(); // Этот метод должен быть в MemberService
        members.addAll(allMembers);
        updateButtonStates();
    }

    @FXML
    private void searchMembers() {
        String keyword = searchField.getText().trim();
        if (!keyword.isEmpty()) {
            members.clear();
            List<Member> foundMembers = memberService.searchMembers(keyword);
            members.addAll(foundMembers);
        } else {
            loadMembers();
        }
    }

    @FXML
    private void addMember() {
        try {
            String firstName = nameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String type = typeChoiceBox.getValue();

            // Проверка обязательных полей
            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                showAlert("Ошибка", "Заполните обязательные поля: Имя, Фамилия и Email");
                return;
            }

            Member newMember = new Member(firstName, lastName, email, type);
            newMember.setPhone(phone.isEmpty() ? null : phone);

            boolean success = memberService.addMember(newMember);

            if (success) {
                loadMembers();
                clearFields();
                exitEditMode();
                showAlert("Успех", "Читатель добавлен");
            } else {
                showAlert("Ошибка", "Не удалось добавить читателя");
            }

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при добавлении: " + e.getMessage());
        }
    }

    @FXML
    private void updateMember() {
        if (selectedMemberForEdit == null) {
            showAlert("Ошибка", "Сначала выберите читателя и нажмите 'Редактировать'");
            return;
        }

        try {
            String firstName = nameField.getText().trim();
            String lastName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String type = typeChoiceBox.getValue();

            // Проверка обязательных полей
            if (firstName.isEmpty() || lastName.isEmpty() || email.isEmpty()) {
                showAlert("Ошибка", "Заполните обязательные поля: Имя, Фамилия и Email");
                return;
            }

            // Обновляем данные выбранного читателя
            selectedMemberForEdit.setFirstName(firstName);
            selectedMemberForEdit.setLastName(lastName);
            selectedMemberForEdit.setEmail(email);
            selectedMemberForEdit.setPhone(phone.isEmpty() ? null : phone);
            selectedMemberForEdit.setMembershipType(type);

            // Сохраняем в базу данных
            boolean success = memberService.updateMember(selectedMemberForEdit);

            if (success) {
                loadMembers(); // Перезагружаем таблицу
                clearFields();
                exitEditMode();
                showAlert("Успех", "Данные читателя обновлены");
            } else {
                showAlert("Ошибка", "Не удалось обновить данные читателя");
            }

        } catch (Exception e) {
            showAlert("Ошибка", "Ошибка при обновлении: " + e.getMessage());
        }
    }

    @FXML
    private void deleteMember() {
        Member selectedMember = membersTable.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Подтверждение удаления");
            confirmAlert.setHeaderText("Удалить читателя?");
            confirmAlert.setContentText("Вы действительно хотите удалить читателя: " +
                    selectedMember.getFullName() + "?");

            if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
                boolean success = memberService.deleteMember(selectedMember.getId());
                if (success) {
                    loadMembers();
                    clearFields();
                    exitEditMode();
                    showAlert("Успех", "Читатель удален");
                } else {
                    showAlert("Ошибка", "Не удалось удалить читателя");
                }
            }
        } else {
            showAlert("Ошибка", "Выберите читателя для удаления");
        }
    }

    @FXML
    private void deactivateMember() {
        Member selectedMember = membersTable.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Деактивация читателя");
            confirmAlert.setHeaderText("Деактивировать читателя?");
            confirmAlert.setContentText("Читатель " + selectedMember.getFullName() +
                    " будет отмечен как неактивный и не сможет брать книги.");

            if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
                boolean success = memberService.deactivateMember(selectedMember.getId());
                if (success) {
                    loadMembers();
                    showAlert("Успех", "Читатель деактивирован");
                } else {
                    showAlert("Ошибка", "Не удалось деактивировать читателя");
                }
            }
        } else {
            showAlert("Ошибка", "Выберите читателя");
        }
    }

    @FXML
    private void activateMember() {
        Member selectedMember = membersTable.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            Alert confirmAlert = new Alert(Alert.AlertType.CONFIRMATION);
            confirmAlert.setTitle("Активация читателя");
            confirmAlert.setHeaderText("Активировать читателя?");
            confirmAlert.setContentText("Читатель " + selectedMember.getFullName() +
                    " снова сможет брать книги.");

            if (confirmAlert.showAndWait().orElse(null) == ButtonType.OK) {
                boolean success = memberService.activateMember(selectedMember.getId());
                if (success) {
                    loadMembers();
                    showAlert("Успех", "Читатель активирован");
                } else {
                    showAlert("Ошибка", "Не удалось активировать читателя");
                }
            }
        } else {
            showAlert("Ошибка", "Выберите читателя");
        }
    }

    @FXML
    private void editMember() {
        Member selectedMember = membersTable.getSelectionModel().getSelectedItem();
        if (selectedMember != null) {
            // Запоминаем, кого редактируем
            selectedMemberForEdit = selectedMember;

            // Заполняем поля данными выбранного читателя
            nameField.setText(selectedMember.getFirstName());
            lastNameField.setText(selectedMember.getLastName());
            emailField.setText(selectedMember.getEmail());
            phoneField.setText(selectedMember.getPhone() != null ? selectedMember.getPhone() : "");
            typeChoiceBox.setValue(selectedMember.getMembershipType());

            // Переключаем режим: скрываем "Добавить", показываем "Обновить"
            enterEditMode();

            showAlert("Редактирование",
                    "Редактирование читателя: " + selectedMember.getFullName() + "\n" +
                            "Измените данные в полях и нажмите 'Обновить'");
        } else {
            showAlert("Ошибка", "Выберите читателя для редактирования");
        }
    }

    // Вход в режим редактирования
    private void enterEditMode() {
        addButton.setVisible(false);
        updateButton.setVisible(true);
    }

    // Выход из режима редактирования
    private void exitEditMode() {
        addButton.setVisible(true);
        updateButton.setVisible(false);
        selectedMemberForEdit = null;
    }

    @FXML
    private void showStatistics() {
        List<Member> allMembers = memberService.getAllMembers();

        int total = allMembers.size();
        int active = 0;
        int students = 0;
        int teachers = 0;
        int external = 0;

        // Считаем
        for (Member member : allMembers) {
            if (member.isActive()) active++;

            String type = member.getMembershipType();
            switch (type) {
                case "СТУДЕНТ": students++; break;
                case "ПРЕПОДАВАТЕЛЬ": teachers++; break;
                case "ВНЕШНИЙ": external++; break;
            }
        }

        // Проценты
        double activePercent = total > 0 ? (100.0 * active / total) : 0;
        double studentPercent = total > 0 ? (100.0 * students / total) : 0;
        double teacherPercent = total > 0 ? (100.0 * teachers / total) : 0;
        double externalPercent = total > 0 ? (100.0 * external / total) : 0;

        // Самый популярный тип
        String mostPopular = "";
        int maxCount = Math.max(students, Math.max(teachers, external));
        if (maxCount == students) mostPopular = "СТУДЕНТ";
        else if (maxCount == teachers) mostPopular = "ПРЕПОДАВАТЕЛЬ";
        else mostPopular = "ВНЕШНИЙ";

        // Формируем сообщение
        String message =
                "📊 СТАТИСТИКА ЧИТАТЕЛЕЙ\n" +
                        "══════════════════════════════\n\n" +

                        "👥 ОБЩЕЕ:\n" +
                        String.format("Всего: %d читателей\n", total) +
                        String.format("Активных: %d (%.1f%%)\n", active, activePercent) +
                        String.format("Неактивных: %d\n\n", total - active) +

                        "🎓 РАСПРЕДЕЛЕНИЕ:\n" +
                        String.format("• Студентов: %d (%.1f%%)\n", students, studentPercent) +
                        String.format("• Преподавателей: %d (%.1f%%)\n", teachers, teacherPercent) +
                        String.format("• Внешних: %d (%.1f%%)\n\n", external, externalPercent) +

                        "💡 ВЫВОДЫ:\n" +
                        String.format("Самая большая группа: %s\n", mostPopular);

        // Добавляем оценку
        if (activePercent > 80) {
            message += "⭐ Отличная активность читателей!\n";
        } else if (activePercent > 60) {
            message += "👍 Хорошие показатели\n";
        } else {
            message += "⚠️ Нужно активизировать читателей\n";
        }

        showAlert("📊 Статистика читателей", message);
    }

    private void clearFields() {
        nameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
        typeChoiceBox.setValue("СТУДЕНТ");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}