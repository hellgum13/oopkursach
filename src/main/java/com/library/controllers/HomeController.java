package main.java.com.library.controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;

public class HomeController {

    // Ссылка на главный контроллер
    private MainController mainController;

    // Метод для установки связи с главным контроллером
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }

    // Методы для кнопок, которые будут вызывать методы главного контроллера
    @FXML
    private void showBookManagement() {
        if (mainController != null) {
            mainController.showBookManagement();
        } else {
            showAlert("Ошибка", "Контроллер не инициализирован");
        }
    }

    @FXML
    private void showMemberManagement() {
        if (mainController != null) {
            mainController.showMemberManagement();
        } else {
            showAlert("Ошибка", "Контроллер не инициализирован");
        }
    }

    @FXML
    private void showLoanManagement() {
        if (mainController != null) {
            mainController.showLoanManagement();
        } else {
            showAlert("Ошибка", "Контроллер не инициализирован");
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}