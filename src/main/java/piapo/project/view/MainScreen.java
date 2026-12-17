package piapo.project.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import piapo.project.generator.DfsMazeGenerator;
import piapo.project.generator.KruskalMazeGenerator;
import piapo.project.generator.MazeGenerator;
import piapo.project.model.Maze;
import piapo.project.model.PathResult;
import piapo.project.model.Position;
import piapo.project.solver.AStarPathFinder;
import piapo.project.solver.BfsPathFinder;
import piapo.project.solver.PathFinder;

public class MainScreen extends StackPane {

    private final MazeCanvas mainCanvas = new MazeCanvas(390, 390);
    private final ComboBox<String> generatorBox = new ComboBox<>();
    private final ComboBox<String> solverBox = new ComboBox<>();
    private final TextField widthField = new TextField("21");
    private final TextField heightField = new TextField("21");

    private final VBox pathControlsSection = new VBox(18);
    private final ResultCard resultCard = new ResultCard();
    private final CompareOverlay compareOverlay = new CompareOverlay();

    private Maze currentMaze;

    public MainScreen() {
        setStyle("-fx-background-color: " + ThemeColors.BG_COLOR + ";");

        MazePattern backgroundCanvas = new MazePattern();
        backgroundCanvas.widthProperty().bind(widthProperty());
        backgroundCanvas.heightProperty().bind(heightProperty());

        HBox content = new HBox(36);
        content.setAlignment(Pos.CENTER);
        content.setPadding(new Insets(36));

        StackPane mazeCard = new StackPane(mainCanvas);
        mazeCard.setPadding(new Insets(18));
        mazeCard.setStyle(
                "-fx-background-color: " + ThemeColors.CARD_BG + ";" +
                        "-fx-background-radius: 14;" +
                        "-fx-border-color: " + ThemeColors.CARD_BORDER + ";" +
                        "-fx-border-radius: 14;" +
                        "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.12), 14, 0, 0, 4);"
        );

        VBox controls = buildControls();
        StackPane rightPanelStack = new StackPane(controls, resultCard);
        rightPanelStack.setAlignment(Pos.CENTER);

        content.getChildren().addAll(mazeCard, rightPanelStack);
        getChildren().addAll(backgroundCanvas, content, compareOverlay);
    }

    private VBox buildControls() {
        VBox panel = new VBox(18);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setPrefWidth(460);

        VBox genCol = new VBox(8);
        Label genLabel = new Label("Алгоритм генерации\nлабиринта");
        genLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";");
        generatorBox.getItems().addAll("DFS", "Kruskal");
        generatorBox.setPromptText("Выбрать");
        generatorBox.setPrefSize(185, 48);
        generatorBox.setStyle("-fx-background-color: " + ThemeColors.CONTROL_BG + "; -fx-background-radius: 10; -fx-font-size: 14px;");
        genCol.getChildren().addAll(genLabel, generatorBox);

        VBox sizeCol = new VBox(8);
        Label sizeLabel = new Label("Размер лабиринта");
        sizeLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";");
        HBox sizeBox = new HBox(8);
        sizeBox.setAlignment(Pos.CENTER);
        sizeBox.setPadding(new Insets(0, 12, 0, 12));
        sizeBox.setPrefHeight(48);
        sizeBox.setStyle("-fx-background-color: " + ThemeColors.SIZE_BOX_BG + "; -fx-background-radius: 10;");

        styleSizeField(heightField);
        styleSizeField(widthField);
        sizeBox.getChildren().addAll(new Label("длина"), heightField, new Label("ширина"), widthField);
        sizeCol.getChildren().addAll(sizeLabel, sizeBox);

        HBox row1 = new HBox(18, genCol, sizeCol);
        row1.setAlignment(Pos.BOTTOM_LEFT);

        Button generateBtn = createThemedButton("Сгенерировать лабиринт");
        generateBtn.setMaxWidth(Double.MAX_VALUE);
        generateBtn.setPrefHeight(54);
        generateBtn.setOnAction(e -> handleGenerate());

        VBox solveCol = new VBox(8);
        Label solveLabel = new Label("Алгоритм поиска пути");
        solveLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: " + ThemeColors.TEXT_COLOR + ";");
        solverBox.getItems().addAll("A*", "BFS");
        solverBox.setPromptText("Выбрать");
        solverBox.setPrefSize(185, 50);
        solverBox.setStyle("-fx-background-color: " + ThemeColors.CONTROL_BG + "; -fx-background-radius: 10; -fx-font-size: 14px;");
        solveCol.getChildren().addAll(solveLabel, solverBox);

        Button findPathBtn = createThemedButton("Поиск пути");
        findPathBtn.setPrefSize(255, 52);
        findPathBtn.setOnAction(e -> handleFindPath());

        HBox row3 = new HBox(18, solveCol, findPathBtn);
        row3.setAlignment(Pos.BOTTOM_LEFT);

        Button compareBtn = createThemedButton("Сравнительная таблица");
        compareBtn.setMaxWidth(Double.MAX_VALUE);
        compareBtn.setPrefHeight(54);
        compareBtn.setOnAction(e -> handleCompare());

        pathControlsSection.getChildren().addAll(row3, compareBtn);
        pathControlsSection.setVisible(false);
        pathControlsSection.setManaged(false);

        panel.getChildren().addAll(row1, generateBtn, pathControlsSection);
        return panel;
    }

    private void handleGenerate() {
        String alg = generatorBox.getValue();
        if (alg == null) {
            showAlert("Выберите алгоритм генерации лабиринта (DFS или Kruskal).");
            return;
        }

        int w, h;
        try {
            w = Integer.parseInt(widthField.getText().trim());
            h = Integer.parseInt(heightField.getText().trim());
            if (w < 5 || h < 5) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            showAlert("Введите корректные размеры (целые числа не меньше 5).");
            return;
        }

        resultCard.hide();
        MazeGenerator generator = alg.equals("DFS") ? new DfsMazeGenerator() : new KruskalMazeGenerator();
        currentMaze = generator.generateMaze(w, h);
        Position start = currentMaze.getStart();
        Position finish = currentMaze.getFinish();

        mainCanvas.setMaze(currentMaze);

        pathControlsSection.setVisible(true);
        pathControlsSection.setManaged(true);
    }

    private void handleFindPath() {
        if (currentMaze == null) {
            showAlert("Сначала сгенерируйте лабиринт.");
            return;
        }
        String alg = solverBox.getValue();
        if (alg == null) {
            showAlert("Выберите алгоритм поиска пути (A* или BFS).");
            return;
        }

        resultCard.hide();
        PathFinder finder = alg.equals("A*") ? new AStarPathFinder() : new BfsPathFinder();
        Color color = Color.web(alg.equals("A*") ? ThemeColors.MAZE_ASTAR : ThemeColors.MAZE_BFS);
        PathResult result = finder.findPath(currentMaze);

        mainCanvas.animateResult(result.getSteps(), result.getPath(), color, () -> resultCard.show(result));
    }

    private void handleCompare() {
        if (currentMaze == null) {
            showAlert("Сначала сгенерируйте лабиринт.");
            return;
        }

        resultCard.hide();
        PathResult aStarRes = new AStarPathFinder().findPath(currentMaze);
        PathResult bfsRes = new BfsPathFinder().findPath(currentMaze);
        compareOverlay.show(currentMaze, aStarRes, bfsRes);
    }

    private Button createThemedButton(String text) {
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

    private void styleSizeField(TextField field) {
        field.setPrefWidth(54);
        field.setAlignment(Pos.CENTER);
        field.setStyle("-fx-background-color: " + ThemeColors.SIZE_FIELD_BG + "; -fx-background-radius: 12; -fx-font-size: 13px;");
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}