package main.view.map;

public record MapDimensions(
        int mapWidth, int mapHeight,
        double canvasWidth, double canvasHeight,
        double cellSize, double mapPixelWidth, double mapPixelHeight,
        double startX, double startY
) {}
