package piapo.project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import piapo.project.view.WelcomeScreen;

public class MazeApp extends Application {

    @Override
    public void start(Stage stage) {
        WelcomeScreen welcomeView = new WelcomeScreen(() -> {
            // Сюда потом подставишь переход на основной экран стенда:
            // stage.getScene().setRoot(new MazeView(...));
            System.out.println("Переход на основной экран");
        });

        Scene scene = new Scene(welcomeView, 1000, 620);
        stage.setTitle("Генератор лабиринтов и поиск пути");
        stage.setMinWidth(760);
        stage.setMinHeight(480);
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}