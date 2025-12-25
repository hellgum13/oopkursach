package main.java.com.library.controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;

import java.io.IOException;

public class MainController {

    @FXML private StackPane contentPane;
    @FXML private Label statusLabel;

    @FXML
    public void initialize() {
        statusLabel.setText("✅ Система загружена и готова к работе");

        // Загружаем главную страницу при старте
        showHomeTab();
    }

    // Методы для навигации
    @FXML
    private void showHomeTab() {
        loadContent("/main/resources/com/library/views/home-view.fxml");
        statusLabel.setText("🏠 Главная страница");
    }

    @FXML
    public void showBookManagement() {
        loadContent("/main/resources/com/library/views/book-management.fxml");
        statusLabel.setText("📚 Управление книгами");
    }

    @FXML
    public void showMemberManagement() {
        loadContent("/main/resources/com/library/views/member-management.fxml");
        statusLabel.setText("👥 Управление читателями");
    }

    @FXML
    public void showLoanManagement() {
        loadContent("/main/resources/com/library/views/loan-management.fxml");
        statusLabel.setText("📖 Управление выдачами");
    }

    // Метод для загрузки контента
    private void loadContent(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxmlPath));
            Parent content = loader.load();
            contentPane.getChildren().setAll(content);

            // Если загружаем главную страницу, передаем ссылку на себя
            if (fxmlPath.contains("home-view")) {
                HomeController homeController = loader.getController();
                if (homeController != null) {
                    homeController.setMainController(this);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
            showAlert("Ошибка", "Не удалось загрузить: " + e.getMessage());
        }
    }

    // Сделаем методы public чтобы HomeController мог их вызывать
    public void setStatus(String status) {
        statusLabel.setText(status);
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}