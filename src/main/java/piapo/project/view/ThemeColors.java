package piapo.project.view;

import javafx.scene.paint.Color;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ThemeColors {
    public static final String BG_COLOR;
    public static final String TEXT_COLOR;
    public static final String BTN_COLOR;
    public static final String BTN_HOVER_COLOR;

    public static final String CARD_BG;
    public static final String CARD_BORDER;
    public static final String CONTROL_BG;
    public static final String SIZE_BOX_BG;
    public static final String SIZE_FIELD_BG;
    public static final String COMPARE_PANEL_BG;
    public static final String OVERLAY_DIM;

    public static final String MAZE_WALL;
    public static final String MAZE_ASTAR;
    public static final String MAZE_BFS;
    public static final String CLOSE_BTN;

    static {
        Properties props = new Properties();

        try (InputStream is = ThemeColors.class.getResourceAsStream("/theme.properties")) {
            props.load(is);
        } catch (IOException e) {
            throw new RuntimeException("Ошибка чтения /theme.properties", e);
        }

        BG_COLOR = props.getProperty("bg.color");
        TEXT_COLOR = props.getProperty("text.color");
        BTN_COLOR = props.getProperty("btn.color");
        BTN_HOVER_COLOR = props.getProperty("btn.hover.color");
        CARD_BG = props.getProperty("card.bg");
        CARD_BORDER = props.getProperty("card.border");
        CONTROL_BG = props.getProperty("control.bg");
        SIZE_BOX_BG = props.getProperty("size.box.bg");
        SIZE_FIELD_BG = props.getProperty("size.field.bg");
        COMPARE_PANEL_BG = props.getProperty("compare.panel.bg");
        OVERLAY_DIM = props.getProperty("overlay.dim");

        MAZE_WALL = props.getProperty("maze.wall");
        MAZE_ASTAR = props.getProperty("maze.astar");
        MAZE_BFS = props.getProperty("maze.bfs");
        CLOSE_BTN = props.getProperty("close.btn");

    }

    private ThemeColors() {}
}
