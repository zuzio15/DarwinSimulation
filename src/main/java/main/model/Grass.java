package main.model;

public class Grass implements WorldElement {
    private final Vector2d position;

    public Grass(Vector2d position) {
        this.position = position;
    }

    public Vector2d getPosition() {
        return position;
    }

    @Override
    public void register(WorldMap map) {
        map.registerElement(this, position);
    }

    @Override
    public void unregister(WorldMap map) {
        map.unregisterElement(this, position);
    }

    @Override
    public String toString() {
        return "**";
    }
}
