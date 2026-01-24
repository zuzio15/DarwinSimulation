package main.model;

public enum MapDirection {
    N, E, S, W, NW, NE, SE, SW;

    public Vector2d getVector() {
        return switch (this) {
            case N -> new Vector2d(0, 1);
            case E -> new Vector2d(1, 0);
            case S -> new Vector2d(0, -1);
            case W -> new Vector2d(-1, 0);
            case NW -> new Vector2d(-1, 1);
            case NE -> new Vector2d(1, 1);
            case SE -> new Vector2d(1, -1);
            case SW -> new Vector2d(-1, -1);
        };
    }

    public static MapDirection fromNumber(int number) {
        return switch (number) {
            case 0 -> N;
            case 1 -> NE;
            case 2 -> E;
            case 3 -> SE;
            case 4 -> S;
            case 5 -> SW;
            case 6 -> W;
            case 7 -> NW;
            default -> throw new IllegalArgumentException("Number must be in range [0, 7]");
        };
    }

    public int toNumber() {
        return switch (this) {
            case N -> 0;
            case NE -> 1;
            case E -> 2;
            case SE -> 3;
            case S -> 4;
            case SW -> 5;
            case W -> 6;
            case NW -> 7;
        };
    }

    public MapDirection deflect() {
        return switch (this) {
            case N -> S;
            case NE -> SE;
            case E -> E;
            case SE -> NE;
            case S -> N;
            case SW -> NW;
            case W -> W;
            case NW -> SW;
        };
    }
}
