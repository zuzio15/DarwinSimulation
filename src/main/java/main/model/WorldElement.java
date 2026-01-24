package main.model;


public interface WorldElement {
    Vector2d getPosition();

    void register(WorldMap map);

    void unregister(WorldMap map);

}
