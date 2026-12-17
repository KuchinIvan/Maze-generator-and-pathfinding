package piapo.project.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;

public class CompareOverlay extends StackPane {

    private MazeCanvas canvasAStar;
    private MazeCanvas canvasBfs;

    public CompareOverlay() {
        setVisible(false);
        setStyle("-fx-background-color: " + ThemeColors.OVERLAY_DIM + ";");
        setAlignment(Pos.CENTER);
        setPadding(new Insets(24));
    }

    public void show(Maze maze, PathResult aStarRes, PathResult bfsRes) {
        VBox card = new VBox(14);
        card.setMaxWidth(920);
        card.setMaxHeight(570);
        card.setPadding(new Insets(18, 28, 26, 28));
        card.setStyle("-fx-background-color: " + ThemeColors.BG_COLOR + "; -fx-background-radius: 10;");

        Button closeBtn = ResultCard.createCloseButton(this::hide);
        HBox topRow = new HBox(closeBtn);
        topRow.setAlignment(Pos.TOP_RIGHT);

        canvasAStar = new MazeCanvas(350, 350);
        canvasAStar.setMaze(maze);

        canvasBfs = new MazeCanvas(350, 350);
        canvasBfs.setMaze(maze);

        HBox panels = new HBox(28,
                createPanel(canvasAStar, aStarRes),
                createPanel(canvasBfs, bfsRes)
        );
        panels.setAlignment(Pos.CENTER);

        card.getChildren().addAll(topRow, panels);
        getChildren().setAll(card);
        setVisible(true);

        canvasAStar.animateResult(aStarRes.getSteps(), aStarRes.getPath(), Color.web(ThemeColors.MAZE_ASTAR), null);
        canvasBfs.animateResult(bfsRes.getSteps(), bfsRes.getPath(), Color.web(ThemeColors.MAZE_BFS), null);
    }

    public void hide() {
        if (canvasAStar != null) canvasAStar.stopAnimation();
        if (canvasBfs != null) canvasBfs.stopAnimation();
        setVisible(false);
    }

    private VBox createPanel(MazeCanvas canvas, PathResult res) {
        VBox box = new VBox(10);
        box.setPadding(new Insets(14));
        box.setStyle("-fx-background-color: " + ThemeColors.COMPARE_PANEL_BG + "; -fx-background-radius: 10;");

        String labelStyle = "-fx-font-family: 'Segoe UI', 'Arial', sans-serif; -fx-font-size: 16px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";";
        Label l1 = new Label("Алгоритм: " + res.getAlgorithmName());
        Label l2 = new Label("Время поиска пути: " + res.getExecutionTimeMs() + "мс");
        Label l3 = new Label("Пройдено клеток: " + res.getVisitedCount());
        l1.setStyle(labelStyle);
        l2.setStyle(labelStyle);
        l3.setStyle(labelStyle);

        box.getChildren().addAll(canvas, l1, l2, l3);
        return box;
    }
}