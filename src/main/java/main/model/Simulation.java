package main.model;

import main.Config;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class Simulation {
    private final WorldMap map;
    private final List<Animal> animals ;
    private final Config config;
    private final HashMap<Integer,SimulationSnapshot> snapshots = new HashMap<>();


    public Simulation(WorldMap map,  Config config) {
        this.map=map;
        this.config = map.getConfig();
        GrassSpawner gSpawner= new GrassSpawner(map, config.startGrassNumber());
        gSpawner.createGrass();
        AnimalSpawner aSpawner= new AnimalSpawner(map, config.startAnimalNumber());
        animals =aSpawner.spawnAnimals();

    }

    public void run(){
        damageAndBodyClean();
        turnAndMoveAnimals();
        eatGrass();
        mating();
        if(config.variantOn()){
            spreadFire();
        }
        spawnGrass();
        map.nextDay();
        createSnapshot();

    }

    private void damageAndBodyClean(){
        animals.removeIf(a->{
            a.depleteEnergy(map.getConfig().dailyEnergyUsage());
            a.fireTick(map.getConfig().burningDamage());
            if(a.getEnergy()<=0){
                a.callDayOfDeath(map.getDay());
                a.unregister(map);
                return true;
            }
            return false;
        });


    }

    private void turnAndMoveAnimals(){
        for(Animal a:animals){
            a.move(map);
        }
    }

    private void eatGrass(){
        for (Vector2d pos : map.getAnimalSpaces()) {
            Animal animal = map.getStrongestAnimals(pos).getFirst();
            animal.eat(map);
        }
    }

    private void mating() {
        for (Vector2d pos : map.getAnimalSpaces()) {
            ArrayList<Animal> strongAnimals =  map.getStrongestAnimals(pos);
            int n = strongAnimals.size();
            int i = 0;
            while (i+1 < n && strongAnimals.get(i+1).getEnergy() >= config.matingEnergyLimit()) { // matches animals in pairs and runs mating if they both meet the conditions
                Animal child =strongAnimals.get(i).mate(strongAnimals.get(i), map);
                i += 2;
                animals.add(child);

            }
        }
    }

    private void spawnGrass(){
        GrassSpawner spawner= new GrassSpawner(map, config.dailyGrassGrowth());
        spawner.createGrass();
    }

    private void spreadFire(){
        HashSet<Vector2d> fireSpacesCopy = new HashSet<>(map.getFireSpaces());  //kopiuje zeby nie bylo concurent modification exception - może tu istnieje optymalniejsze rozwiazanie - problem na pozniej
        for(Vector2d f: fireSpacesCopy){
            for (Vector2d pos :f.adjacentSpaces(map)){ //rozprzestrzenianie sie ognia
                //IO.println("miesce obok: " + pos);
                if( map.getGrassAt(pos)!=null){
                    map.registerElement(new Fire(pos, config.burningTime()),pos);
                    //IO.println("dodaje ogien" + pos );
                    for (Animal a: map.getAnimalsAt(pos)) {
                        a.lightOnFire(map.getConfig().burningTime());
                    }
                }
            }

            map.getFireAt(f).depleteLifetime();  //wypalanie sie ognia
            if(map.getFireAt(f).getLifetime()==0){
                map.unregisterElement(map.getFireAt(f),f);
            } if (map.getFireAt(f) !=null &&map.getFireAt(f).getLifetime()<0) {
                IO.println("[WARNING] Overdue unextingushed fire at %s".formatted(f));
            }


        }
    }

    public List<Animal> getAnimals() {
        return animals;
    }

    public HashMap<Integer, SimulationSnapshot> getSnapshots() {
        return snapshots;
    }

    private void createSnapshot(){
        List<Animal> animalCopies=new ArrayList<>();
        for(Animal a:animals){
            animalCopies.add(a.copy());
        }

        HashMap<Vector2d,Animal> strongestAnimals = new HashMap<>();
        for(Vector2d pos:map.getAnimalSpaces()){
            strongestAnimals.put(pos, map.getStrongestAnimals(pos).getFirst());
        }

        List<Vector2d> fireCopies = new ArrayList<>(List.copyOf(map.getFireSpaces()));

        List <Vector2d> grassesCopy = new ArrayList<>(List.copyOf(map.getGrassPlaces()));

        snapshots.put(map.getDay(),new SimulationSnapshot(map.getDay(), animalCopies,strongestAnimals, grassesCopy , fireCopies));
    }
}
