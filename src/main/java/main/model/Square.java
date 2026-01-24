package main.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.stream.Collectors;

/**
 * Contains all elements that are registered in one square of the map
 */
public class Square {
    HashSet<Animal> animals;
    Grass grass;
    Fire fire;
    int grassCount = 0;

    public Square() {
        this.animals = new HashSet<>();
        this.grass = null;
        this.fire = null;
    }

    public void register(WorldElement element) {
        switch (element) {
            case Animal animal -> {
                if (animals.contains(element))
                    IO.println("[WARNING]: Animal already registered at %s - nothing changed.".formatted(element.getPosition()));
                this.animals.add(animal);
            }
            case Grass grass1 -> {
                if (fire == null) this.grass = grass1;
                this.grassCount += 1;
            }
            case Fire fire1 -> {
                this.fire = fire1;
                this.grass = null;
            }
            case null, default ->
                    throw new IllegalStateException("Attempted to register an illegal type in map square");
        }
    }

    public void unregister(WorldElement element) {
        switch (element) {
            case Animal animal -> {
                if (!animals.contains(element))
                    IO.println("[WARNING]: Unregistered animal who was not present at %s - nothing changed.".formatted(element.getPosition()));
                this.animals.remove(element);
            }
            case Grass grass1 -> {
                if (grass == null)
                    IO.println("[WARNING]: Tried to remove grass where it did not exist at %s - nothing changed.".formatted(element.getPosition()));
                this.grass = null;
            }
            case Fire fire1 -> {
                if (fire == null)
                    IO.println("[WARNING]: Tried to remove fire where it did not exist at %s - nothing changed.".formatted(element.getPosition()));
                fire = null;
            }
            case null, default ->
                    throw new IllegalStateException("Attempted to unregister an illegal type from map square");
        }
    }

    public HashSet<Animal> getAnimals() {
        return animals;
    }

    public Grass getGrass() {
        return grass;
    }

    public Fire getFire() {
        return fire;
    }
    /**
     * Sorts animals in the square according to their power
     */
    public ArrayList<Animal> getAnimalsOrderedByPower() {
        ArrayList<Animal> result = animals.stream()
                .sorted()
                .collect(Collectors.toCollection(ArrayList::new));
        Collections.reverse(result);
        return result;
    }

    public boolean hasAnimals() {
        return !animals.isEmpty();
    }
}
