package main.model;

public record Boundary(Vector2d lowerLeft, Vector2d upperRight) {
    boolean isWithinBounds(Vector2d position) {
        return position.follows(lowerLeft) && position.precedes(upperRight);
    }

    boolean isWithinVerticalBounds(Vector2d position) {
        return lowerLeft.getY() <= position.getY() && position.getY() <= upperRight().getY();
    }

}