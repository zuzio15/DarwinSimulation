package main.model.util;

import main.model.*;

import java.util.HashSet;

public class ConsoleVisualiser {
    private static final String EMPTY_CELL = "  ";
    private static final String FRAME_SEGMENT = "--";
    private static final String CELL_SEGMENT = "|";
    private final WorldMap map;

    /**
     * Initializes the MapVisualizer with an instance of map to visualize.
     *
     * @param map what is it?
     */
    public ConsoleVisualiser(WorldMap map) {
        this.map = map;
    }

    /**
     * Convert selected region of the map into a string. It is assumed that the
     * indices of the map will have no more than two characters (including the
     * sign).
     *
     * @param lowerLeft  The lower left corner of the region that is drawn.
     * @param upperRight The upper right corner of the region that is drawn.
     * @return String representation of the selected region of the map.
     */
    public String draw(Vector2d lowerLeft, Vector2d upperRight) {
        StringBuilder builder = new StringBuilder();
        for (int i = upperRight.getY() + 1; i >= lowerLeft.getY() - 1; i--) {
            if (i == upperRight.getY() + 1) {
                builder.append(drawHeader(lowerLeft, upperRight));
            }
            builder.append(String.format("%3d: ", i));
            for (int j = lowerLeft.getX(); j <= upperRight.getX() + 1; j++) {
                if (i < lowerLeft.getY() || i > upperRight.getY()) {
                    builder.append(drawFrame(j <= upperRight.getX()));
                } else {
                    builder.append(CELL_SEGMENT);
                    if (j <= upperRight.getX()) {
                        builder.append(drawObject(new Vector2d(j, i)));
                    }
                }
            }
            if (i > lowerLeft.getY() - 1) builder.append(System.lineSeparator());
        }
        return builder.toString();
    }

    private String drawFrame(boolean innerSegment) {
        if (innerSegment) {
            return FRAME_SEGMENT + FRAME_SEGMENT;
        } else {
            return FRAME_SEGMENT;
        }
    }

    private String drawHeader(Vector2d lowerLeft, Vector2d upperRight) {
        StringBuilder builder = new StringBuilder();
        builder.append(" y\\x ");
        for (int j = lowerLeft.getX(); j < upperRight.getX() + 1; j++) {
            builder.append(String.format("%2d", j));
        }
        builder.append(System.lineSeparator());
        return builder.toString();
    }

    private String drawObject(Vector2d currentPosition) {
        HashSet<Animal> animals = map.getAnimalsAt(currentPosition);
        if (animals.isEmpty()) {
            Grass grass = map.getGrassAt(currentPosition);
            if (grass == null) {
                Fire fire = map.getFireAt(currentPosition);
                if (fire == null) {
                    return EMPTY_CELL;
                }
                return fire.toString();
            }
            return grass.toString();
        }
        return "%d%c".formatted((animals.size() % 10), animals.stream()
                .max(Animal::compareTo)
                .get()
                .toString()
                .charAt(0));

        //        if (this.map.isOccupied(currentPosition)) {
//            Optional<WorldElement> object = this.map.objectAt(currentPosition);
//            if (object.isPresent()) {
//                return object.get().toString();
//            }
//        }

    }
}