package main.model;

import java.util.HashSet;
import java.util.Objects;
/**
 * 2D position based on x and y axis
 */
public class Vector2d {
    private final int x;
    private final int y;


    public Vector2d(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return this.x;
    }

    public int getY() {
        return this.y;
    }

    public boolean precedes(Vector2d other) {
        return (this.x <= other.x && this.y <= other.y);
    }

    public boolean follows(Vector2d other) {
        return (this.x >= other.x && this.y >= other.y);
    }

    public Vector2d add(Vector2d other) {
        return new Vector2d(this.x + other.x, this.y + other.y);
    }

    public Vector2d subtract(Vector2d other) {
        return new Vector2d(this.x - other.x, this.y - other.y);
    }

    /**
     * Returns all spaces right next to this Vector, that includes passing though eastern and western borders
     */
    public HashSet<Vector2d> adjacentSpaces(WorldMap map) {
        HashSet<Vector2d> result = new HashSet<>();
        if (map.getBoundary().isWithinVerticalBounds(this.add(new Vector2d(0, 1)))) {
            result.add(this.add(new Vector2d(0, 1)));
        }

        if (map.getBoundary().isWithinVerticalBounds(this.add(new Vector2d(0, -1)))) {
            result.add(this.add(new Vector2d(0, -1)));
        }

        int boundaryX = map.getBoundary().upperRight().getX();   //pass to the other side of the map
        result.add(new Vector2d((this.getX() + 2 + boundaryX) % (boundaryX + 1), this.getY()));
        result.add(new Vector2d((this.getX() + boundaryX) % (boundaryX + 1), this.getY()));

        return result;
    }

    private int max(int a, int b) { // zwraca większą z dwóch liczb
        return Math.max(a, b);
    }

    private int min(int a, int b) { // zwraca mniejszą z dwóch liczb
        return Math.min(a, b);
    }

    public Vector2d upperRight(Vector2d other) {
        return new Vector2d(max(other.x, this.x), max(other.y, this.y));
    }

    public Vector2d lowerLeft(Vector2d other) {
        return new Vector2d(min(other.x, this.x), min(other.y, this.y));
    }

    public String toString() {
        return "(" + x + "," + y + ")";
    }

    public Vector2d opposite() {
        return new Vector2d(-x, -y);
    }

    public Vector2d deflect() {
        return new Vector2d(x, -y);
    }

    @Override
    public int hashCode() {
        return Objects.hash(this.x, this.y);
    }

    public boolean equals(Object other) {
        if (this == other)
            return true;
        if (!(other instanceof Vector2d))
            return false;
        Vector2d that = (Vector2d) other;
        return that.x == this.x && that.y == this.y;
    }

}
