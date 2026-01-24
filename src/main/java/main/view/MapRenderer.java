package main.view;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;
import main.model.Animal;
import main.model.Genome;
import main.model.Vector2d;
import main.model.WorldMap;
import main.view.colors.ColorManager;
import main.view.colors.ColorKey;
import main.view.sprites.SpriteKey;
import main.view.sprites.SpriteKit;

import java.util.HashSet;

public class MapRenderer {

    private final SpriteKit sprites;
    private final ColorManager colorManager;

    public MapRenderer(SpriteKit sprites, ColorManager colorManager) {
        this.sprites = sprites;
        this.colorManager = colorManager;
    }

    public void drawMap(Canvas mapGrid, WorldMap map, Animal followedAnimal, HashSet<Genome> dominantGenomes) {
        if (map == null || dominantGenomes == null) return;

        int mapWidth = map.getConfig().mapWidth();
        int mapHeight = map.getConfig().mapHeight();

        double canvasWidth = mapGrid.getWidth();
        double canvasHeight = mapGrid.getHeight();

        double cellSize = Math.min(canvasWidth / mapWidth, canvasHeight / mapHeight);
        double mapPixelWidth = cellSize * mapWidth;
        double mapPixelHeight = cellSize * mapHeight;

        double startingX = (canvasWidth - mapPixelWidth) / 2;
        double startingY = (canvasHeight - mapPixelHeight) / 2;

        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        graphics.clearRect(0, 0, canvasWidth, canvasHeight);

        // --- STEPY ---
        graphics.setFill(Color.web(colorManager.getHex(ColorKey.STEPS_SQUARE)));
        graphics.fillRect(startingX, startingY, mapPixelWidth, mapPixelHeight);

        graphics.setFill(Color.web(colorManager.getHex(ColorKey.JUNGLE_SQUARE)));
        graphics.fillRect(
                startingX,
                startingY + (mapHeight - 1 - map.getJungle().upperRight().getY()) * cellSize,
                mapPixelWidth,
                (map.getJungle().upperRight().getY() - map.getJungle().lowerLeft().getY() + 1) * cellSize
        );

        graphics.setFill(Color.web(colorManager.getHex(ColorKey.GRID_LINES)));
        for (double x = 0; x <= mapPixelWidth + 1; x += cellSize) {
            graphics.fillRect(startingX + x, startingY, 1, mapPixelHeight);
        }
        for (double y = 0; y <= mapPixelHeight + 1; y += cellSize) {
            graphics.fillRect(startingX, startingY + y, mapPixelWidth, 1);
        }

        if (followedAnimal != null && !followedAnimal.isDead()) {
            drawSelectedAnimal( graphics, sprites, colorManager, startingX, startingY, cellSize, mapHeight, followedAnimal );
//            IO.println(colorConfig.getHex(ColorKey.SELECTION));
//            int x = followedAnimal.getPosition().getX();
//            int y = followedAnimal.getPosition().getY();
//            double drawY = startingY + (mapHeight - 1 - y) * cellSize;
//            graphics.drawImage(
//                    sprites.pick(SpriteKey.SELECTED_OUTLINE),
//                    startingX + cellSize * x,
//                    drawY,
//                    cellSize,
//                    cellSize
//            );
//
//            graphics.setGlobalBlendMode(BlendMode.SRC_ATOP);
//            graphics.setFill(colorConfig.getColor(ColorKey.SELECTION));
//            graphics.fillRect(startingX + cellSize * x, drawY, cellSize, cellSize);
//            graphics.setGlobalBlendMode(BlendMode.SRC_OVER);
        }

        for (int x = 0; x < mapWidth; x++) {
            for (int y = 0; y < mapHeight; y++) {
                double drawY = startingY + (mapHeight - 1 - y) * cellSize;

                Vector2d mapPos = new Vector2d(x, y);

                if (map.getAnimalSpaces().contains(mapPos)) {
                    Animal animal = map.getStrongestAnimals(mapPos).getFirst();
                    graphics.drawImage(
                            sprites.pick(SpriteKey.ANIMAL),
                            startingX + cellSize * x,
                            drawY,
                            cellSize,
                            cellSize
                    );
                    if (dominantGenomes.contains(animal.getGenome())) {
                        graphics.setStroke(colorManager.getColor(ColorKey.DOMINANT_GENOME));
                        graphics.setLineWidth(1); // grubość ramki
                        graphics.strokeRect(
                                startingX + cellSize * x,
                                drawY,
                                cellSize,
                                cellSize
                        );
                    }

                    if (cellSize > 18){
                        graphics.drawImage(
                                sprites.pick(SpriteKey.HEALTH_BAR_EMPTY),
                                startingX + cellSize * 0.1 + cellSize * x,
                                drawY + cellSize * 0.8,
                                cellSize * 0.8,
                                cellSize * 0.9 * 10 / 64
                        );
                        double fill = Math.min(1.0, animal.getEnergy() / (double) (animal.getStartingEnergy() * 2));
                        graphics.drawImage(
                                sprites.pick(SpriteKey.HEALTH_BAR),
                                0, 0,                                 // source X = 0 (lewa strona)
                                Math.max(1, 1280 * fill), 200,        // source width = ile energii
                                startingX + cellSize * (x + 0.1),    // rysuj od lewej strony komórki
                                drawY + cellSize * 0.8,
                                cellSize * 0.8 * fill,                // szerokość paska na mapie
                                cellSize * 0.9 * 200 / 1280           // wysokość paska na mapie
                        );
                    } else {
                        graphics.setFill(animal.getEnergy() > animal.getStartingEnergy() * 0.6 ? Color.LIME : Color.RED);
                        graphics.fillRect(startingX + cellSize * 0.1 + cellSize * x, drawY + cellSize * 0.7, cellSize * 0.8, cellSize * 0.2);
                    }


                } else if (map.getGrassAt(mapPos) != null) {
                    graphics.drawImage(
                            sprites.pick(SpriteKey.GRASS),
                            startingX + cellSize * (x + 0.05),
                            drawY + 0.05,
                            cellSize * 0.9,
                            cellSize * 0.9
                    );
                } else if (map.getFireAt(mapPos) != null) {
                    graphics.drawImage(
                            sprites.pick(SpriteKey.FIRE),
                            startingX + cellSize * (x + 0.05),
                            drawY - cellSize * 0.05,
                            cellSize * 0.9,
                            cellSize * 0.9
                    );
                }
            }
        }
    }

    private void drawSelectedAnimal(
            GraphicsContext graphics,
            SpriteKit sprites,
            ColorManager colorManager,
            double startingX,
            double startingY,
            double cellSize,
            int mapHeight,
            Animal followedAnimal
    ) {
        int x = followedAnimal.getPosition().getX();
        int y = followedAnimal.getPosition().getY();

        double drawY = startingY + (mapHeight - 1 - y) * cellSize;

        Image outline = sprites.pick(SpriteKey.SELECTED_OUTLINE);
        Color tint = colorManager.getColor(ColorKey.SELECTION);

        Image tinted = tintSprite(outline, tint);

        graphics.drawImage(
                tinted,
                startingX + cellSize * x,
                drawY,
                cellSize,
                cellSize
        );
    }

    private Image tintSprite(Image sprite, Color tint) {
        int w = (int) sprite.getWidth();
        int h = (int) sprite.getHeight();

        WritableImage out = new WritableImage(w, h);
        PixelReader pr = sprite.getPixelReader();
        PixelWriter pw = out.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = pr.getColor(x, y);

                // zachowujemy alfę sprite’a, ale kolorujemy go tintem
                Color tinted = Color.color(
                        tint.getRed(),
                        tint.getGreen(),
                        tint.getBlue(),
                        c.getOpacity()
                );

                pw.setColor(x, y, tinted);
            }
        }

        return out;
    }




}
