package main.model;

import main.Config;
import main.view.SimulationListener;

import java.io.IOException;
import java.util.*;

public class Simulation implements Runnable {
    private final WorldMap map;
    private final List<Animal> animals ;
    private final Config config;
    private final HashMap<Integer,SimulationSnapshot> snapshots = new HashMap<>();
    private final ArrayList<StatsSnapshot> statsSnapshot = new ArrayList<>();
    private DataLog dataLog;

    private int deadAnimals=0;
    private int deadDaysLived=0;

    volatile boolean ongoingSim = false;
    volatile boolean paused = false;

    HashSet<SimulationListener> listeners = new HashSet<>();


    public Simulation(WorldMap map) {
        this.map=map;
        this.config = map.getConfig();
        GrassSpawner gSpawner= new GrassSpawner(map, config.startGrassNumber());
        gSpawner.createGrass();
        AnimalSpawner aSpawner= new AnimalSpawner(map, config.startAnimalNumber());
        animals =aSpawner.spawnAnimals();

        try {
            dataLog = new DataLog();
        } catch (IOException e) {
            IO.println("[WARNING] Failed to setup data logger for simulation!");
        }
    }


    public boolean isPaused() {
        return paused;
    }

    public void resume() {
        this.paused = false;
    }

    public void pause() {
        this.paused = true;
    }

    public void kill() {this.ongoingSim = false;}

    public void start() {this.ongoingSim = true;}

    public void registerListener(SimulationListener l) {
        listeners.add(l);
    }

    public void notifyListeners() {
        for (SimulationListener l : listeners) {
            l.notifyListener();
        }
    }

    @Override
    public void run(){
        while (ongoingSim) {
            if (!paused) {
                damageAndBodyClean();
                turnAndMoveAnimals();
                eatGrass();
                mating();
                if (config.variantOn()) {
                    spreadFire();
                }
                spawnGrass();
                map.nextDay();

                createStatsSnapshot();
                notifyListeners();

                if (dataLog != null) {
                    StatsSnapshot last = statsSnapshot.getLast();
                    dataLog.update(map.getDay(), last.animalNumber(), last.plantsNumber(), last.emptySpaces(), last.averageEnergy(), last.averageChildren(), last.averageDaysLived());
                }

                try {
                    Thread.sleep(config.simTickLength());
                } catch (InterruptedException e) {
                    ongoingSim = false;
                }
            }
        }
        notifyOnConclusion();
        if (dataLog != null) {dataLog.close();}
    }

    private void notifyOnConclusion() {
        for (SimulationListener l : listeners) {
            l.simulationConcluded();
        }
    }

    private void damageAndBodyClean(){
        animals.removeIf(a->{
            a.depleteEnergy(map.getConfig().dailyEnergyUsage());
            a.fireTick(map.getConfig().burningDamage());
            if(a.getEnergy()<=0){
                a.callDayOfDeath(map.getDay());
                deadAnimals++;
                deadDaysLived+=a.getDaysLived();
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
                Animal child =strongAnimals.get(i).mate(strongAnimals.get(i+1), map);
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

    //public HashMap<Integer, SimulationSnapshot> getSnapshots() {
    //    return snapshots;
    //}

    public ArrayList<StatsSnapshot> getStatsSnapshot() {
        return statsSnapshot;
    }



    private void createStatsSnapshot(){
        int energy = 0; for (Animal a :animals) {energy += a.getEnergy();}
        energy= (animals.size() > 0 ? energy / animals.size() : 0);
        int emptyspaces=0;
        for(int i=0;i< config.mapHeight();i++){
            for(int j=0;j<config.mapWidth();j++){
                Vector2d position = new Vector2d(j,i);
                if(!(map.getFireSpaces().contains(position) || map.getGrassPlaces().contains(position) || !map.getAnimalsAt(position).isEmpty())){
                    emptyspaces++;
                }
            }
        }
        HashMap<Genome,Integer> popularGenotype = new HashMap<>();
        for(Animal a : animals){
            if(popularGenotype.containsKey(a.getGenome())){
                int value= popularGenotype.get(a.getGenome())+1;
                popularGenotype.put(a.getGenome(),value);
            }
            else{
                popularGenotype.put(a.getGenome(),1);
            }
        }
        int valueTop1;
        List<Genome> top1 = new ArrayList<>();
        if(!popularGenotype.isEmpty()){
            valueTop1 = Collections.max(popularGenotype.entrySet(), Map.Entry.comparingByValue()).getValue();
            for (Map.Entry<Genome, Integer> entry : popularGenotype.entrySet()) {
                if (entry.getValue() == valueTop1) {
                    top1.add(entry.getKey());
                }
            }
        }
        else {
            top1=List.of(new Genome(1,new ArrayList<>(0),0));
        }
        double avgchildren=0; for(Animal a : animals){avgchildren+=a.getChildren();} avgchildren=(animals.size()>0 ? avgchildren/animals.size() : 0 );
        avgchildren= (double) Math.round(avgchildren * 100) / 100;


        statsSnapshot.add(new StatsSnapshot(map.getDay(),animals.size() ,map.getGrassPlaces().size(),emptyspaces,top1,energy,(int)(deadAnimals>0?deadDaysLived/deadAnimals:0) ,avgchildren));
    }
//    private void createSimulationSnapshot(){
//        List<Animal> animalCopies=new ArrayList<>();
//        for(Animal a:animals){
//            animalCopies.add(a.copy());
//        }
//
//        HashMap<Vector2d,Animal> strongestAnimals = new HashMap<>();
//        for(Vector2d pos:map.getAnimalSpaces()){
//            strongestAnimals.put(pos, map.getStrongestAnimals(pos).getFirst());
//        }
//
//        List<Vector2d> fireCopies = new ArrayList<>(List.copyOf(map.getFireSpaces()));
//
//        List <Vector2d> grassesCopy = new ArrayList<>(List.copyOf(map.getGrassPlaces()));
//
//        snapshots.put(map.getDay(),new SimulationSnapshot(map.getDay(), animalCopies,strongestAnimals, grassesCopy , fireCopies));
//    }
}
