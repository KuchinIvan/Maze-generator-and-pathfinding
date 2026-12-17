package piapo.project.view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.util.Duration;
import piapo.project.model.AlgorithmStep;
import piapo.project.model.CellType;
import piapo.project.model.Maze;
import piapo.project.model.Position;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MazeCanvas extends Canvas{

    private Maze maze;
    private final Set<Position> visitedCells = new HashSet<>();
    private final Set<Position> pathCells = new HashSet<>();
    private Color fillColor = Color.web(ThemeColors.MAZE_ASTAR);
    private Timeline timeline;

    public MazeCanvas(double width, double height) {
        super(width, height);
    }

    public void setMaze(Maze maze) {
        stopAnimation();
        this.maze = maze;
        this.visitedCells.clear();
        this.pathCells.clear();
        draw();
    }

    public void animateResult(List<AlgorithmStep> steps, List<Position> path, Color color, Runnable onFinished) {
        stopAnimation();
        this.fillColor = color;
        this.visitedCells.clear();
        this.pathCells.clear();
        draw();

        if (steps == null || steps.isEmpty()) {
            if (path != null) pathCells.addAll(path);
            draw();
            if (onFinished != null) onFinished.run();
            return;
        }

        final int[] index = {0};
        int batchSize = Math.max(1, steps.size() / 180);

        timeline = new Timeline(new KeyFrame(Duration.millis(16), e -> {
            for (int i = 0; i < batchSize && index[0] < steps.size(); i++) {
                visitedCells.add(steps.get(index[0]++).position());
            }
            if (index[0] >= steps.size()) {
                timeline.stop();
                if (path != null) pathCells.addAll(path);
                draw();
                if (onFinished != null) onFinished.run();
            } else {
                draw();
            }
        }));
        timeline.setCycleCount(Timeline.INDEFINITE);
        timeline.play();
    }

    public void stopAnimation() {
        if (timeline != null) {
            timeline.stop();
        }
    }

    public void draw() {
        GraphicsContext gc = getGraphicsContext2D();
        double w = getWidth();
        double h = getHeight();

        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, w, h);

        if (maze == null) return;

        int cols = maze.getWidth();
        int rows = maze.getHeight();
        double cellSize = Math.min(w / cols, h / rows);
        double offsetX = (w - cellSize * cols) / 2.0;
        double offsetY = (h - cellSize * rows) / 2.0;

        Color wallColor = Color.web(ThemeColors.MAZE_WALL);

        for (int y = 0; y < rows; y++) {
            for (int x = 0; x < cols; x++) {
                Position p = new Position(x, y);
                CellType type = maze.getCellType(x, y);

                if (type == CellType.WALL) {
                    gc.setFill(wallColor);
                } else if (pathCells.contains(p)) {
                    gc.setFill(fillColor);
                } else if (visitedCells.contains(p)) {
                    gc.setFill(fillColor.deriveColor(0, 0.7, 1.08, 0.45));
                } else {
                    gc.setFill(Color.WHITE);
                }

                gc.fillRect(offsetX + x * cellSize, offsetY + y * cellSize, cellSize + 0.3, cellSize + 0.3);
            }
        }
    }

}
