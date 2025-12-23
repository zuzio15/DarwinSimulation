package main;

import java.util.HashMap;
import java.util.HashSet;

public class WorldMap {
    private final int height;
    private final int width;
    private final HashSet<Animal>[][] animals;
    private HashMap<Vector2d, Grass> grasses;
    private HashMap<Vector2d, Fire> fires;

    public WorldMap(int height, int width) {
        this.height = height;
        this.width = width;
        this.animals = new HashSet[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                animals[i][j] = new HashSet<Animal>();
            }
        }
    }

    public WorldElement getEnvironment(Vector2d position) {
        if (grasses.containsKey(position)) {
            return grasses.get(position);
        } else return fires.getOrDefault(position, null);
    }

    public void registerAnimal(Animal animal, Vector2d position) {
        animals[position.getY()][position.getX()].add(animal);
    }

    public void unregisterAnimal(Animal animal, Vector2d position) {
        animals[position.getY()][position.getX()].remove(animal);
    }

    public void registerGrass(Grass grass, Vector2d position) {
        if (getEnvironment(position) == null) {
            grasses.put(position, grass);
        }
    }
    public void registerFire(Fire fire, Vector2d position) {
        if (!(getEnvironment(position) instanceof Fire)) {
            fires.put(position, fire);
            grasses.remove(position);
        }
    }

    public void unregisterGrass(Vector2d position) {
        grasses.remove(position);
    }
    public void unregisterFire(Vector2d position) {
        fires.remove(position);
    }
}