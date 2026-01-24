package main.view.colors;

import javafx.scene.paint.Color;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

public class ColorConfig {

    private final HashMap<ColorKey, String> colors = new HashMap<>();
    private boolean darkMode;
    public ColorConfig() {
        colors.put(ColorKey.DOMINANT_GENOME, "#ff9c9c");
        colors.put(ColorKey.SELECTION,      "#98deff");
        colors.put(ColorKey.GRAPH_LINE,     "#00c5ff");
        colors.put(ColorKey.STEPS_SQUARE,   "#fdfebd");
        colors.put(ColorKey.JUNGLE_SQUARE,  "#c5ffbe");
        colors.put(ColorKey.BACKGROUND,     "#f5f5ff");
        colors.put(ColorKey.GRID_LINES,     "#363636");
        darkMode =false;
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

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }

    public boolean getDarkMode(){
        return darkMode;
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x",
                (int)(c.getRed()   * 255),
                (int)(c.getGreen() * 255),
                (int)(c.getBlue()  * 255)
        );
    }

    public void saveToFile() {
        try (FileWriter writer = new FileWriter("colorConfig.txt", false)) {
            writer.write("darkMode="+darkMode+ System.lineSeparator());
            for (var entry : colors.entrySet()) {
                writer.write(
                        entry.getKey() + "=" + entry.getValue() + System.lineSeparator()
                );
            }
        }
        catch (IOException e) {
                e.printStackTrace();
        }
    }

    public void loadFromFile() {
        try {
            var path = java.nio.file.Paths.get("colorConfig.txt");
            if (!Files.exists(path)) return;

            var lines = Files.readAllLines(path);

            for (String line : lines) {
                line = line.trim();
                if (line.startsWith("darkMode=")) {
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        this.darkMode = Boolean.parseBoolean(parts[1].trim());
                    }
                    continue;
                }
                if (line.isEmpty() || !line.contains("=")) continue;



                String[] parts = line.split("=", 2);
                try {
                    ColorKey key = ColorKey.valueOf(parts[0].trim());
                    String hex = parts[1].trim();
                    colors.put(key, hex);
                } catch (IllegalArgumentException e) {
                    System.err.println("Nieznany klucz koloru w pliku " );
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}

