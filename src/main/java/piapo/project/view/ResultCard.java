package piapo.project.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import piapo.project.model.PathResult;

public class ResultCard extends VBox {

    public ResultCard() {
        super(18);
        setVisible(false);
        setMaxWidth(450);
        setMaxHeight(260);
        setPadding(new Insets(18, 26, 24, 26));
        setStyle(
                "-fx-background-color: " + ThemeColors.BG_COLOR + ";" +
                        "-fx-background-radius: 10;" +
                        "-fx-border-color: " + ThemeColors.CARD_BORDER + ";" +
                        "-fx-border-radius: 10;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.22), 16, 0, 0, 4);"
        );
    }

    public void show(PathResult res) {
        HBox topRow = new HBox(createCloseButton(() -> setVisible(false)));
        topRow.setAlignment(Pos.TOP_RIGHT);

        getChildren().setAll(
                topRow,
                createStatRow("Алгоритм", res.getAlgorithmName()),
                createStatRow("Время поиска", res.getExecutionTimeMs() + "мс"),
                createStatRow("Количество\nпосещенных клеток", String.valueOf(res.getVisitedCount()))
        );
        setVisible(true);
    }

    public void hide() {
        setVisible(false);
    }

    private HBox createStatRow(String labelText, String valueText) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-font-size: 18px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label value = new Label(valueText);
        value.setStyle("-fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-font-size: 18px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";");
        return new HBox(label, spacer, value);
    }

    static Button createCloseButton(Runnable onClose) {
        Button close = new Button("✕");
        close.setPrefSize(30, 30);
        close.setStyle(
                "-fx-background-color: " + ThemeColors.CLOSE_BTN + ";" +
                        "-fx-background-radius: 15;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-cursor: hand;" +
                        "-fx-padding: 0;"
        );
        close.setOnAction(e -> onClose.run());
        return close;
    }
}