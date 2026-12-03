package piapo.project.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

class MazePattern extends Canvas {

    MazePattern() {
        widthProperty().addListener((obs, oldVal, newVal) -> drawMazePattern());
        heightProperty().addListener((obs, oldVal, newVal) -> drawMazePattern());
    }

    protected void drawMazePattern() {
        double w = getWidth();
        double h = getHeight();
        if (w <= 0 || h <= 0) return;

        GraphicsContext gc = getGraphicsContext2D();
        gc.clearRect(0, 0, w, h);

        // Непрозрачный светлый цвет линий, чтобы на стыках не было "пересветов"
        gc.setStroke(Color.web("#FBF8F5"));
        double u = 38.0;          // размер одного малого квадрата
        double tile = 7.5 * u;    // шаг повторяющегося тайла
        gc.setLineWidth(u * 0.12);

        for (double ty = 0; ty < h + tile; ty += tile) {
            for (double tx = 0; tx < w + tile; tx += tile) {
                // 1. Основные сквозные линии сетки
                gc.strokeLine(tx, ty, tx + tile, ty);
                gc.strokeLine(tx, ty, tx, ty + tile);

                // 2. Квадрат 3x3 на пересечении основных линий
                gc.strokeRect(tx - 1.5 * u, ty - 1.5 * u, 3 * u, 3 * u);

                // 3. Четыре симметричных элемента внутри тайла
                double cx = tx + tile / 2.0;
                double cy = ty + tile / 2.0;
                drawQuadrant(gc, cx, cy, -1, -1, u); // верхний левый
                drawQuadrant(gc, cx, cy,  1, -1, u); // верхний правый
                drawQuadrant(gc, cx, cy, -1,  1, u); // нижний левый
                drawQuadrant(gc, cx, cy,  1,  1, u); // нижний правый
            }
        }
    }

    private void drawQuadrant(GraphicsContext gc, double cx, double cy, int sx, int sy, double u) {
        double d0 = 0.25 * u;
        double d1 = 1.25 * u;
        double d2 = 2.25 * u;
        double d3 = 3.25 * u;

        // Внешний Г-образный контур 3x3 с вырезом в центре
        gc.strokeLine(cx + sx * d3, cy + sy * d3, cx + sx * d0, cy + sy * d3);
        gc.strokeLine(cx + sx * d3, cy + sy * d3, cx + sx * d3, cy + sy * d0);
        gc.strokeLine(cx + sx * d0, cy + sy * d3, cx + sx * d0, cy + sy * d1);
        gc.strokeLine(cx + sx * d3, cy + sy * d0, cx + sx * d1, cy + sy * d0);

        // Два малых квадрата 1x1, соприкасающихся углами
        drawRect(gc, cx + sx * d1, cy + sy * d0, cx + sx * d2, cy + sy * d1);
        drawRect(gc, cx + sx * d0, cy + sy * d1, cx + sx * d1, cy + sy * d2);
    }

    private void drawRect(GraphicsContext gc, double x1, double y1, double x2, double y2) {
        gc.strokeRect(Math.min(x1, x2), Math.min(y1, y2), Math.abs(x2 - x1), Math.abs(y2 - y1));
    }
}
