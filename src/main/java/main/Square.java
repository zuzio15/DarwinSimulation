package main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.stream.Collectors;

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
        if (element instanceof Animal) {
            if (animals.contains(element)) IO.println("[WARNING]: Animal already registered at %s - nothing changed.".formatted(element.getPosition()));
            this.animals.add((Animal) element);
        } else if (element instanceof Grass) {
            if (fire == null) this.grass = (Grass) element;
            this.grassCount += 1;
        } else if (element instanceof Fire) {
            this.fire = (Fire) element;
            this.grass = null;
        } else {
            throw new IllegalStateException("Attempted to register an illegal type in map square");
        }
    }

    public void unregister(WorldElement element) {
        if (element instanceof Animal) {
            if (!animals.contains(element)) IO.println("[WARNING]: Unregistered animal who was not present at %s - nothing changed.".formatted(element.getPosition()));
            this.animals.remove(element);
        }  else if (element instanceof Grass) {
            if (grass == null) IO.println("[WARNING]: Tried to remove grass where it did not exist at %s - nothing changed.".formatted(element.getPosition()));
            this.grass = null;
        } else if  (element instanceof Fire) {
            if (fire == null) IO.println("[WARNING]: Tried to remove fire where it did not exist at %s - nothing changed.".formatted(element.getPosition()));
            fire = null;
        }
    }

    public HashSet<Animal> getAnimals() {return animals;}
    public Grass getGrass() {return grass;}
    public Fire getFire() {return fire;}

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
