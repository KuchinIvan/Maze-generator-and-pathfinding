package piapo.project.controller;

import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.paint.Color;
import piapo.project.view.ThemeColors;

public class MazeController {
    public static Button createThemedButton(String text) {
        Button btn = new Button(text);
        String baseStyle =
                "-fx-background-color: " + ThemeColors.BTN_COLOR + ";" +
                        "-fx-background-radius: 37px;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";" +
                        "-fx-cursor: hand;";
        String hoverStyle =
                "-fx-background-color: " + ThemeColors.BTN_HOVER_COLOR + ";" +
                        "-fx-background-radius: 37px;" +
                        "-fx-font-family: 'Segoe UI', 'Arial', sans-serif;" +
                        "-fx-font-size: 16px;" +
                        "-fx-text-fill: " + ThemeColors.TEXT_COLOR + ";" +
                        "-fx-cursor: hand;";

        btn.setStyle(baseStyle);
        btn.setOnMouseEntered(e -> btn.setStyle(hoverStyle));
        btn.setOnMouseExited(e -> btn.setStyle(baseStyle));

        DropShadow shadow = new DropShadow();
        shadow.setRadius(10);
        shadow.setOffsetY(4);
        shadow.setColor(Color.rgb(0, 0, 0, 0.16));
        btn.setEffect(shadow);

        return btn;
    }

    public static void styleSizeField(TextField field) {
        field.setPrefWidth(54);
        field.setAlignment(Pos.CENTER);
        field.setStyle("-fx-background-color: " + ThemeColors.SIZE_FIELD_BG + "; -fx-background-radius: 12; -fx-font-size: 13px;");
    }

    public static void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
