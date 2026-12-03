package piapo.project.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

public class WelcomeScreen extends StackPane {

    public WelcomeScreen(Runnable onStart) {
        setStyle("-fx-background-color: " + ThemeColors.BG_COLOR + ";");

        MazePattern backgroundCanvas = new MazePattern();
        backgroundCanvas.widthProperty().bind(widthProperty());
        backgroundCanvas.heightProperty().bind(heightProperty());

        Label title = new Label("Генератор лабиринтов и поиск пути");
        title.setStyle(
                "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 38px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";"
        );

        Label subtitle = new Label(
                "Программный стенд для генерации двумерных идеальных лабиринтов\n" +
                        "и наглядного сравнения алгоритмов определения кратчайшего пути"
        );
        subtitle.setWrapText(true);
        subtitle.setStyle(
                "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 20px;" +
                        "-fx-line-spacing: 6px;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";"
        );

        Button startButton = new Button("Начать");
        startButton.setPrefSize(270, 64);
        String baseBtnStyle =
                "-fx-background-color: " + ThemeColors.BTN_COLOR + ";" +
                        "-fx-background-radius: 37px;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 20px;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";" +
                        "-fx-cursor: hand;";
        String hoverBtnStyle =
                "-fx-background-color: " + ThemeColors.BTN_HOVER_COLOR + ";" +
                        "-fx-background-radius: 37px;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 20px;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";" +
                        "-fx-cursor: hand;";

        startButton.setStyle(baseBtnStyle);
        startButton.setOnMouseEntered(e -> startButton.setStyle(hoverBtnStyle));
        startButton.setOnMouseExited(e -> startButton.setStyle(baseBtnStyle));

        DropShadow shadow = new DropShadow();
        shadow.setRadius(14);
        shadow.setOffsetY(6);
        shadow.setColor(Color.rgb(0, 0, 0, 0.16));
        startButton.setEffect(shadow);

        startButton.setOnAction(e -> {
            if (onStart != null) {
                onStart.run();
            }
        });

        VBox content = new VBox(34, title, subtitle, startButton);
        content.setAlignment(Pos.CENTER_LEFT);
        content.setPadding(new Insets(0, 80, 40, 100));
        VBox.setMargin(startButton, new Insets(16, 0, 0, 0));

        getChildren().addAll(backgroundCanvas, content);
    }

}