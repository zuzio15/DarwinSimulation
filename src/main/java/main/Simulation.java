package main;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    private final WorldMap map;
    private final List<Animal> animals ;


    public Simulation(WorldMap map,List<Animal> animals){
        this.map=map;
        this.animals=animals;

    }

    public void run(){
        deleteBodies();
        turnAndMoveAnimals();
        eatGrass();
    }

    private void deleteBodies(){
        for(Animal a:animals){
            if(a.getEnergy()<=0){
                a.unregister(map);
            }
        }
    }

    private void turnAndMoveAnimals(){
        for(Animal a:animals){
            a.move(map);
        }
    }

    private void eatGrass(){

    }
}
