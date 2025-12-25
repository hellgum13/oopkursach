package main.java.com.library;  // ← ОСТАВЬ package как есть!

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) throws Exception {
        // Путь с учетом структуры
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/main/resources/com/library/views/main-view.fxml")
        );

        Parent root = loader.load();
        Scene scene = new Scene(root, 1200, 700);

        // CSS
        try {
            scene.getStylesheets().add(
                    getClass().getResource("/main/resources/style/styles.css").toExternalForm()
            );
        } catch (Exception e) {
            System.out.println("CSS не загружен: " + e.getMessage());
        }

        primaryStage.setTitle("Библиотечная система");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}