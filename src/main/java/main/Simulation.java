package main;

import java.util.ArrayList;
import java.util.List;

public class Simulation {
    private final WorldMap map;
    private final List<Animal> animals ;
    private final Config config;


    public Simulation(WorldMap map,  Config config) {
        this.map=map;
        this.config = map.getConfig();
        GrassSpawner gSpawner= new GrassSpawner(map, config.startGrassNumber());
        gSpawner.createGrass();
        AnimalSpawner aSpawner= new AnimalSpawner(map, config.startAnimalNumber());
        animals =aSpawner.spawnAnimals();

    }

    public void run(){
        deleteBodies();
        turnAndMoveAnimals();
        eatGrass();
        mating();
        spawnGrass();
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
        for (Vector2d pos : map.getOccupiedSpaces()) {
            Animal animal = map.getStrongestAnimals(pos).getFirst();
            animal.eat(map);
        }
    }

    private void mating() {
        for (Vector2d pos : map.getOccupiedSpaces()) {
            ArrayList<Animal> strongAnimals =  map.getStrongestAnimals(pos);
            int n = strongAnimals.size();
            int i = 0;
            while (i+1 < n && strongAnimals.get(i+1).getEnergy() >= config.matingEnergyLimit()) { // matches animals in pairs and runs mating if they both meet the conditions
                strongAnimals.get(i).mate(strongAnimals.get(i), config.matingEnergyDepletion(), config.genomeLength(), config.minimalMutationNumber(), config.maximalMutationNUmber(),map);
                i += 2;
            }
        }
    }

    private void spawnGrass(){
        GrassSpawner spawner= new GrassSpawner(map, config.dailyGrassGrowth());
        spawner.createGrass();
    }
}
