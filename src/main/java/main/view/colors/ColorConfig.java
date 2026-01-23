package main.view.colors;

import javafx.scene.paint.Color;

import java.util.HashMap;

public class ColorConfig {

    private final HashMap<ColorKey, String> colors = new HashMap<>();

    public ColorConfig() {
        colors.put(ColorKey.DOMINANT_GENOME, "#ff9c9c");
        colors.put(ColorKey.SELECTION,      "#98deff");
        colors.put(ColorKey.GRAPH_LINE,     "#00c5ff");
        colors.put(ColorKey.STEPS_SQUARE,   "#fdfebd");
        colors.put(ColorKey.JUNGLE_SQUARE,  "#c5ffbe");
        colors.put(ColorKey.BACKGROUND,     "#f5f5ff");
        colors.put(ColorKey.GRID_LINES,     "#363636");
    }

    public String getHex(ColorKey key) {
        return colors.get(key);
    }

    public Color getColor(ColorKey key) {
        return Color.web(colors.get(key));
    }

    public void setColor(ColorKey key, Color color) {
        colors.put(key, toHex(color));
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x",
                (int)(c.getRed()   * 255),
                (int)(c.getGreen() * 255),
                (int)(c.getBlue()  * 255)
        );
    }
}

