package main;

import java.util.ArrayList;
import java.util.List;

public class AnimalSpawner {
    public List<Animal> spawnAnimals(int animalcount,WorldMap map){

        List<Animal> animals = new ArrayList<>();
        for (int i=0; i<animalcount;i++){
            animals.add(createAnimal(map));
        }
        return animals;
    }

    private Animal createAnimal(WorldMap map){
        Boundary bound =map.getBoundary();
        Vector2d position= new Vector2d((int)(Math.random()*bound.upperRight().getX()+1),(int)(Math.random()*bound.upperRight().getY()+1));
        MapDirection direction = MapDirection.fromNumber((int)(Math.random()*8));
        int energy=15; //trzeba to przerobić na config!!!!!!!!

        return new Animal(position,direction,12);
    }

}
