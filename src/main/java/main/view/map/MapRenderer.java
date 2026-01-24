package main.view.map;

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

/**
 * Renders the simulation map onto a JavaFX Canvas.
 * Draws background, grid, animals, grass, fire and selection highlights.
 */
public class MapRenderer {

    private final SpriteKit sprites;
    private final ColorManager colorManager;

    /**
     * Creates a renderer using the provided sprite kit and color manager.
     */
    public MapRenderer(SpriteKit sprites, ColorManager colorManager) {
        this.sprites = sprites;
        this.colorManager = colorManager;
    }

    /**
     * Draws the entire map: background, grid, selected animal and all elements.
     */
    public void drawMap(Canvas mapGrid, WorldMap map, Animal followedAnimal, HashSet<Genome> dominantGenomes) {
        if (map == null || dominantGenomes == null) return;

        MapDimensions dims = computeDimensions(mapGrid, map);

        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        graphics.clearRect(0, 0, dims.canvasWidth(), dims.canvasHeight());

        // STEPS
        drawBackground(graphics, dims, map);
        drawGrid(graphics, dims);

        if (followedAnimal != null && !followedAnimal.isDead()) {
            drawSelectedAnimal(graphics, dims, followedAnimal);
        }
        drawElements(graphics, dims, map, dominantGenomes);

    }

    /**
     * Computes pixel dimensions and layout for rendering the map.
     */
    private MapDimensions computeDimensions(Canvas mapGrid, WorldMap map) {
        double canvasWidth = mapGrid.getWidth();
        double canvasHeight = mapGrid.getHeight();

        int mapWidth = map.getConfig().mapWidth();
        int mapHeight = map.getConfig().mapHeight();

        double cellSize = Math.min(canvasWidth / mapWidth, canvasHeight / mapHeight);
        double mapPixelWidth = cellSize * mapWidth;
        double mapPixelHeight = cellSize * mapHeight;

        double startX = (canvasWidth - mapPixelWidth) / 2;
        double startY = (canvasHeight - mapPixelHeight) / 2;

        return new MapDimensions(
                mapWidth, mapHeight,
                canvasWidth, canvasHeight,
                cellSize, mapPixelWidth, mapPixelHeight,
                startX, startY
        );
    }

    /**
     * Draws steppe and jungle background rectangles.
     */
    private void drawBackground(GraphicsContext graphics, MapDimensions dims, WorldMap map) {
        graphics.setFill(Color.web(colorManager.getHex(ColorKey.STEPS_SQUARE)));
        graphics.fillRect(dims.startX(), dims.startY(), dims.mapPixelWidth(), dims.mapPixelHeight());

        graphics.setFill(Color.web(colorManager.getHex(ColorKey.JUNGLE_SQUARE)));
        double jungleY = dims.startY() + (dims.mapHeight() - 1 - map.getJungle().upperRight().getY()) * dims.cellSize();
        double jungleHeight = (map.getJungle().upperRight().getY() - map.getJungle().lowerLeft().getY() + 1) * dims.cellSize();

        graphics.fillRect(dims.startX(), jungleY, dims.mapPixelWidth(), jungleHeight);
    }

    /**
     * Draws grid lines over the map.
     */
    private void drawGrid(GraphicsContext graphics, MapDimensions dims) {
        graphics.setFill(Color.web(colorManager.getHex(ColorKey.GRID_LINES)));

        for (double x = 0; x <= dims.mapPixelWidth() + 1; x += dims.cellSize()) {
            graphics.fillRect(dims.startX() + x, dims.startY(), 1, dims.mapPixelHeight());
        }
        for (double y = 0; y <= dims.mapPixelHeight() + 1; y += dims.cellSize()) {
            graphics.fillRect(dims.startX(), dims.startY() + y, dims.mapPixelWidth(), 1);
        }
    }

    /**
     * Draws all animals, grass and fire tiles.
     */
    private void drawElements(GraphicsContext graphics, MapDimensions dims, WorldMap map, HashSet<Genome> dominantGenomes) {
        for (int x = 0; x < dims.mapWidth(); x++) {
            for (int y = 0; y < dims.mapHeight(); y++) {

                Vector2d pos = new Vector2d(x, y);
                double drawY = dims.startY() + (dims.mapHeight() - 1 - y) * dims.cellSize();

                if (map.getAnimalSpaces().contains(pos)) {
                    drawAnimal(graphics, dims, map, dominantGenomes, x, drawY, pos);
                } else if (map.getGrassAt(pos) != null) {
                    drawGrass(graphics, dims, x, drawY);
                } else if (map.getFireAt(pos) != null) {
                    drawFire(graphics, dims, x, drawY);
                }
            }
        }
    }

    /**
     * Draws a single animal, including dominant outline and health bar.
     */
    private void drawAnimal(GraphicsContext graphics, MapDimensions dims, WorldMap map, HashSet<Genome> dominantGenomes, int x, double drawY, Vector2d pos) {
        Animal animal = map.getStrongestAnimals(pos).getFirst();

        graphics.drawImage(sprites.pick(SpriteKey.ANIMAL),
                dims.startX() + dims.cellSize() * x,
                drawY,
                dims.cellSize(),
                dims.cellSize()
        );

        if (dominantGenomes.contains(animal.getGenome())) {
            drawDominantOutline(graphics, dims, x, drawY);
        }

        if (dims.cellSize() > 18) {
            drawHealthBarSprite(graphics, dims, animal, x, drawY);
        } else {
            drawHealthBarSimple(graphics, dims, animal, x, drawY);
        }
    }

    /**
     * Draws a colored outline around animals with dominant genomes.
     */
    private void drawDominantOutline(GraphicsContext graphics, MapDimensions dims, int x, double drawY) {
        graphics.setStroke(colorManager.getColor(ColorKey.DOMINANT_GENOME));
        double lineWidth = 0.02464 * dims.cellSize() + 0.50144;
        graphics.setLineWidth(lineWidth);

        graphics.strokeRect(
                dims.startX() + dims.cellSize() * x,
                drawY,
                dims.cellSize(),
                dims.cellSize()
        );
    }

    /**
     * Draws a grass tile.
     */
    private void drawGrass(GraphicsContext graphics, MapDimensions dims, int x, double drawY) {
        graphics.drawImage(
                sprites.pick(SpriteKey.GRASS),
                dims.startX() + dims.cellSize() * (x + 0.05),
                drawY + 0.05,
                dims.cellSize() * 0.9,
                dims.cellSize() * 0.9
        );
    }

    /**
     * Draws a fire tile.
     */
    private void drawFire(GraphicsContext graphics, MapDimensions dims, int x, double drawY) {
        graphics.drawImage(
                sprites.pick(SpriteKey.FIRE),
                dims.startX() + dims.cellSize() * (x + 0.05),
                drawY - dims.cellSize() * 0.05,
                dims.cellSize() * 0.9,
                dims.cellSize() * 0.9
        );
    }

    /**
     * Draws a highlight around the followed animal.
     */
    private void drawSelectedAnimal(GraphicsContext g, MapDimensions dims, Animal followedAnimal) {
        int x = followedAnimal.getPosition().getX();
        int y = followedAnimal.getPosition().getY();

        double drawY = dims.startY() + (dims.mapHeight() - 1 - y) * dims.cellSize();

        Image outline = sprites.pick(SpriteKey.SELECTED_OUTLINE);
        Color tint = colorManager.getColor(ColorKey.SELECTION);

        Image tinted = tintSprite(outline, tint);

        g.drawImage(
                tinted,
                dims.startX() + dims.cellSize() * x,
                drawY,
                dims.cellSize(),
                dims.cellSize()
        );
    }

    /**
     * Applies a color tint to a sprite while preserving alpha.
     */
    private Image tintSprite(Image sprite, Color tint) {
        int w = (int) sprite.getWidth();
        int h = (int) sprite.getHeight();

        WritableImage out = new WritableImage(w, h);
        PixelReader pr = sprite.getPixelReader();
        PixelWriter pw = out.getPixelWriter();

        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                Color c = pr.getColor(x, y);

                // keep spirit alpha, but tint it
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
    /**
     * Draws a detailed health bar using sprite graphics.
     */
    private void drawHealthBarSprite(GraphicsContext graphics, MapDimensions dims, Animal animal, int x, double drawY) {
        double cell = dims.cellSize();
        graphics.drawImage(
                sprites.pick(SpriteKey.HEALTH_BAR_EMPTY),
                dims.startX() + cell * 0.1 + cell * x,
                drawY + cell * 0.8,
                cell * 0.8,
                cell * 0.9 * 10 / 64
        );
        double fill = Math.min(1.0, animal.getEnergy() / (double) (animal.getStartingEnergy() * 2));
        graphics.drawImage(
                sprites.pick(SpriteKey.HEALTH_BAR),
                0, 0,
                Math.max(1, 1280 * fill), 200,      // source width = energy level
                dims.startX() + cell * (x + 0.1),
                drawY + cell * 0.8,
                cell * 0.8 * fill,                  // width
                cell * 0.9 * 200 / 1280             // height
        );
    }

    /**
     * Draws a simple colored rectangle as a health bar.
     */
    private void drawHealthBarSimple(GraphicsContext graphics, MapDimensions dims, Animal animal, int x, double drawY) {
        double cell = dims.cellSize();
        graphics.setFill(animal.getEnergy() > animal.getStartingEnergy() * 0.6 ? Color.LIME : Color.RED);
        graphics.fillRect(
                dims.startX() + cell * 0.1 + cell * x,
                drawY + cell * 0.7,
                cell * 0.8,
                cell * 0.2
        );
    }



}
