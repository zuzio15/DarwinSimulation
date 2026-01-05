package main;

public record Boundary(Vector2d lowerLeft, Vector2d upperRight) {
    boolean isWithinBounds(Vector2d position) {
        return position.follows(lowerLeft) && position.precedes(upperRight);
    }
}