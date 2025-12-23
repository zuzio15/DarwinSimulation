package main;

public class Animal implements WorldElement {

    private Vector2d position;
    private MapDirection orientation;

    public Animal( Vector2d position) {
        this.position = position;

    }

    public Vector2d getPosition() {
        return position;
    }

    public MapDirection getOrientation() {
        return orientation;
    }
}
