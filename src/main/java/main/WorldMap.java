package main;

import java.util.HashSet;

public class WorldMap {
    private final int height;
    private final int width;
    private final HashSet<Object>[][] entities;

    public WorldMap(int height, int width) {
        this.height = height;
        this.width = width;
        this.entities = new HashSet[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                entities[i][j] = new HashSet<Object>(); // Object zostanie zamienione na WorldElement!!
            }
        }
    }

    public void register(Object entity, int x, int y) {
        entities[y][x].add(entity);
    }
    public void unregister(Object entity, int x, int y) {
        entities[y][x].remove(entity);
    }


}
