package main.model;

import java.util.ArrayList;
import java.util.HashSet;

public class AncestorObserver {
    private final ArrayList<Animal> animalsByTime = new ArrayList<>();
    private final HashSet<Animal> animals = new HashSet<>();

    public void registerAnimal(Animal animal) {
        if (!animals.contains(animal)) {
            animalsByTime.add(animal);
            animals.add(animal);
        }
    }

    public ArrayList<Animal> getAllAnimalsByTime() {
        return animalsByTime;
    }


}
