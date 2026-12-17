package piapo.project;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import piapo.project.view.MainScreen;
import piapo.project.view.WelcomeScreen;

public class MazeApp extends Application {

    @Override
    public void start(Stage stage) {
        WelcomeScreen welcomeView = new WelcomeScreen(() -> {
            stage.setScene(new Scene(new MainScreen(), 1000, 620));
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