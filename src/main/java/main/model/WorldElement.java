package main.model;

/**
 * Represents any object that can exist on the world map,
 * such as animals, grass or fire. Provides basic lifecycle
 * operations for registering and unregistering the element.
 */
public interface WorldElement {
    /**
     * Returns the current position of the element on the map.
     */
    Vector2d getPosition();

    /**
     * Registers this element on the given map and updates
     * all relevant map structures.
     */
    void register(WorldMap map);

    /**
     * Removes this element from the given map and updates
     * all relevant map structures.
     */
    void unregister(WorldMap map);

}
