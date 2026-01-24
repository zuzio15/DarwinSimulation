package main.view.colors;

import javafx.scene.paint.Color;

import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.util.HashMap;

public class ColorManager {
    private final HashMap<ColorKey, String> lightColors = new HashMap<>();
    private final HashMap<ColorKey, String> darkColors = new HashMap<>();

    private boolean darkMode;
    /**
     * Default color settings, used if file is not present
     */
    public ColorManager() {
        lightColors.put(ColorKey.DOMINANT_GENOME, "#e64d4d");
        lightColors.put(ColorKey.SELECTION, "#334db3");
        lightColors.put(ColorKey.GRAPH_LINE, "#00c5ff");
        lightColors.put(ColorKey.STEPS_SQUARE, "#fdfebd");
        lightColors.put(ColorKey.JUNGLE_SQUARE, "#c5ffbe");
        lightColors.put(ColorKey.GRID_LINES, "#cccccc");

        darkColors.put(ColorKey.DOMINANT_GENOME, "ff0000");
        darkColors.put(ColorKey.SELECTION, "#ffffff");
        darkColors.put(ColorKey.GRAPH_LINE, "#00c5ff");
        darkColors.put(ColorKey.STEPS_SQUARE, "#80801a");
        darkColors.put(ColorKey.JUNGLE_SQUARE, "#336633");
        darkColors.put(ColorKey.GRID_LINES, "#999999");

        darkMode = false;
    }

    public String getHex(ColorKey key) {
        if (darkMode) {
            return darkColors.get(key);
        } else {
            return lightColors.get(key);
        }

    }

    public Color getColor(ColorKey key) {
        if (darkMode) {
            return Color.web(darkColors.get(key));
        } else {
            return Color.web(lightColors.get(key));
        }

    }

    public void setColor(ColorKey key, Color color) {
        if (darkMode) {
            darkColors.put(key, toHex(color));
        } else {
            lightColors.put(key, toHex(color));
        }

    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
    }

    public boolean getDarkMode() {
        return darkMode;
    }

    private String toHex(Color c) {
        return String.format("#%02x%02x%02x",
                (int) (c.getRed() * 255),
                (int) (c.getGreen() * 255),
                (int) (c.getBlue() * 255)
        );
    }
    /**
     * Saves color setting to file: first if dark mode is on then light mode color setting and dark mode color settings
     */
    public void saveToFile() {
        try (FileWriter writer = new FileWriter("colorConfig.txt", false)) {
            writer.write("darkMode=" + darkMode + System.lineSeparator());
            writer.write(System.lineSeparator());
            writer.write("[LIGHT]" + System.lineSeparator());
            for (var entry : lightColors.entrySet()) {
                writer.write(entry.getKey() + "=" + entry.getValue() + System.lineSeparator());
            }
            writer.write(System.lineSeparator());
            writer.write("[DARK]" + System.lineSeparator());
            for (var entry : darkColors.entrySet()) {
                writer.write(entry.getKey() + "=" + entry.getValue() + System.lineSeparator());
            }

        } catch (IOException e) {
            e.printStackTrace();
        }

    }
    /**
     * Loads all color setting from file
     */
    public void loadFromFile() {
        try {
            var path = java.nio.file.Paths.get("colorConfig.txt");
            if (!Files.exists(path)) return;

            var lines = Files.readAllLines(path);
            HashMap<ColorKey, String> currentMap = null;

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) continue;
                if (line.startsWith("darkMode=")) {
                    darkMode = Boolean.parseBoolean(line.split("=", 2)[1]);
                    continue;
                }
                if (line.equals("[LIGHT]")) {
                    currentMap = lightColors;
                    continue;
                }
                if (line.equals("[DARK]")) {
                    currentMap = darkColors;
                    continue;
                }
                if (currentMap != null && line.contains("=")) {
                    String[] parts = line.split("=", 2);
                    try {
                        ColorKey key = ColorKey.valueOf(parts[0].trim());
                        currentMap.put(key, parts[1].trim());
                    } catch (IllegalArgumentException ignored) {
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


}

