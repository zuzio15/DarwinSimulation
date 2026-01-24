package main.model;


import java.util.LinkedList;
import java.util.List;

public class AnimalSpawner {
    private final WorldMap map;
    private final int animalCount;
    /**
     * @param animalCount = number of animals to spawn on map
     */
    public AnimalSpawner(WorldMap map, int animalCount) {
        this.map = map;
        this.animalCount = animalCount;
    }

    /**
     * Spawns animals on map
     */
    public List<Animal> spawnAnimals() {

        List<Animal> animals = new LinkedList<>();
        for (int i = 0; i < animalCount; i++) {

            Animal tempAnimal = createAnimal();
            map.registerElement(tempAnimal, tempAnimal.getPosition());
            animals.add(tempAnimal);
        }
        return animals;
    }

    private Animal createAnimal() {
        Boundary bound = map.getBoundary();
        Vector2d position = new Vector2d((int) (Math.random() * (bound.upperRight().getX() + 1)), (int) (Math.random() * (bound.upperRight().getY() + 1)));
        return new Animal(position, map.getConfig().genomeLength(), map.getConfig().startEnergy());
    }

}
