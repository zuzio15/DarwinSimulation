package main;

import main.util.ConsoleVisualiser;

import java.io.Console;
import java.util.HashMap;
import java.util.HashSet;

public class WorldMap {
    private final int height;
    private final int width;
    private final HashSet<Animal>[][] animals;
    private final HashMap<Vector2d, Grass> grasses = new HashMap<>();
    private final HashMap<Vector2d, Fire> fires =  new HashMap<>();
    private ConsoleVisualiser visualiser = new ConsoleVisualiser(this);

    public WorldMap(int height, int width) {
        this.height = height;
        this.width = width;
        this.animals = new HashSet[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                animals[i][j] = new HashSet<>();
            }
        }
    }
    @Override
    public String toString() {
        return visualiser.draw(new Vector2d(0, 0), new Vector2d(width, height));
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

    public HashSet<Animal> getAnimalsAt(Vector2d position) {
        return animals[position.getY()][position.getX()];
    }

    public Grass getGrassAt(Vector2d position) {
        return grasses.get(position);
    }

    public Fire getFireAt(Vector2d position) {
        return fires.get(position);
    }

    public ConsoleVisualiser getVisualiser() {
        return visualiser;
    }

    public void setVisualiser(ConsoleVisualiser visualiser) {
        this.visualiser = visualiser;
    }
}