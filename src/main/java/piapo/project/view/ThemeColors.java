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

    }

    private ThemeColors() {}
}
