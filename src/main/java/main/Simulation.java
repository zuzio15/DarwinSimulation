package main;

import main.config.Config;
import main.model.*;
import main.view.SimulationListener;

import java.io.IOException;
import java.util.*;

/**
 * Core simulation engine responsible for executing daily steps of the Darwin World model.
 * The Simulation class:
 *  <p>- manages the world map and all animals living on it,
 *  <p>- performs daily actions such as movement, eating, mating, fire spreading and grass growth,
 *  <p>- collects statistical snapshots for each simulated day,
 *  <p>- notifies registered listeners (typically UI controllers) after each tick,
 *  <p>- logs simulation data to an external file (if logging is enabled),
 *  <p>- runs continuously on a separate thread until paused or terminated.
 * <p>The class implements Runnable and is intended to be executed in its own simulation thread.
 */
public class Simulation implements Runnable {

    private final WorldMap map;
    private final List<Animal> animals;
    private final Config config;
    private final ArrayList<StatsSnapshot> statsSnapshot = new ArrayList<>();
    private DataLog dataLog;

    private int deadAnimals = 0;
    private int deadDaysLived = 0;

    volatile boolean ongoingSim = false;
    volatile boolean paused = false;

    HashSet<SimulationListener> listeners = new HashSet<>();

    /**
     * Creates a new simulation instance for the given world map.
     * The constructor:
     *  <p>- initializes grass and animals using dedicated spawners,
     *  <p>- loads configuration from the map,
     *  <p>- prepares the data logger (if available),
     *  <p>- sets initial simulation state.
     * @param map the world map on which the simulation will run
     */
    public Simulation(WorldMap map) {
        this.map = map;
        this.config = map.getConfig();
        GrassSpawner gSpawner = new GrassSpawner(map, config.startGrassNumber()); // spawn initial grass
        gSpawner.createGrass();
        AnimalSpawner aSpawner = new AnimalSpawner(map, config.startAnimalNumber()); // spawn initial animals
        animals = aSpawner.spawnAnimals();

        try { // attempt to create a data collector to generate .csv file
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

    public void kill() {
        this.ongoingSim = false;
    }

    public void start() {
        this.ongoingSim = true;
    }

    public void registerListener(SimulationListener l) {
        listeners.add(l);
    }

    public void notifyListeners() {
        for (SimulationListener l : listeners) {
            l.notifyListener();
        }
    }

    /**
     * Runs the daily routine of simulation until terminated or all animals are dead
     */
    @Override
    public void run() {
        while (ongoingSim) { // as long as simulation is on
            if (!paused) { // run day routine if not paused
                damageAndBodyClean();
                if (animals.isEmpty()) { // terminate simulation if no animals remain
                    kill();
                }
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

                if (dataLog != null) { // make snapshot and add a line to data log
                    StatsSnapshot last = statsSnapshot.getLast();
                    dataLog.update(map.getDay(), last.animalNumber(), last.plantsNumber(), last.emptySpaces(), last.averageEnergy(), last.averageChildren(), last.averageDaysLived());
                }

                try {
                    Thread.sleep(config.simTickLength()); // time between days on simulation
                } catch (InterruptedException e) {
                    ongoingSim = false;
                }
            }
        }
        notifyOnConclusion();
        if (dataLog != null) {
            dataLog.close();
        }
    }

    private void notifyOnConclusion() {
        for (SimulationListener l : listeners) {
            l.simulationConcluded();
        }
    }

    /**
     * Kill an animal and remove it from the map if after subtracting energy and
     * taking fire damage it runs out of energy.
     */
    private void damageAndBodyClean() {
        animals.removeIf(a -> {
            a.depleteEnergy(map.getConfig().dailyEnergyUsage()); // daily depletion
            a.fireTick(map.getConfig().burningDamage()); // fire damage if is on fire
            if (a.getEnergy() <= 0) {
                a.callDayOfDeath(map.getDay()); // set day of death
                deadAnimals++;
                deadDaysLived += a.getDaysLived(); // for statistics purposes
                a.unregister(map);
                return true;
            }
            return false;
        });


    }

    private void turnAndMoveAnimals() {
        for (Animal a : animals) {
            a.move(map);
        }
    }

    private void eatGrass() {
        for (Vector2d pos : map.getAnimalSpaces()) {
            Animal animal = map.getStrongestAnimals(pos).getFirst();
            animal.eat(map);
        }
    }

    /**
     * For each field where animals are present, take animals ordered by power.
     * Until the animal list is exhausted or animals are no longer able to mate, takes
     * animals in pairs and they mate, producing offspring.
     * Animals mate ordered by power: 1st with 2nd, 3rd with 4th, etc.
     */
    private void mating() {
        for (Vector2d pos : map.getAnimalSpaces()) {
            ArrayList<Animal> strongAnimals = map.getStrongestAnimals(pos);
            int n = strongAnimals.size();
            int i = 0;
            while (i + 1 < n && strongAnimals.get(i + 1).getEnergy() >= config.matingEnergyLimit()) { // matches animals in pairs and runs mating if they both meet the conditions
                Animal child = strongAnimals.get(i).mate(strongAnimals.get(i + 1), map);
                i += 2;
                animals.add(child);

            }
        }
    }

    private void spawnGrass() {
        GrassSpawner spawner = new GrassSpawner(map, config.dailyGrassGrowth());
        spawner.createGrass();
    }

    /**
     * Makes a copy of current fires on the map. For every fire it checks whether there are
     * adjacent spaces with grass and if so, the fire is spread to these tiles.
     * <p>After that all the fires' lifetimes are depleted.
     */
    private void spreadFire() {
        HashSet<Vector2d> fireSpacesCopy = new HashSet<>(map.getFireSpaces());
        for (Vector2d f : fireSpacesCopy) {
            for (Vector2d pos : f.adjacentSpaces(map)) { // fire spread
                if (map.getGrassAt(pos) != null) {
                    map.registerElement(new Fire(pos, config.burningTime()), pos);
                    for (Animal a : map.getAnimalsAt(pos)) {
                        a.lightOnFire(map.getConfig().burningTime());
                    }
                }
            }

            map.getFireAt(f).depleteLifetime();  // fire lifetime decrease
            if (map.getFireAt(f).getLifetime() == 0) {
                map.unregisterElement(map.getFireAt(f), f);
            }
            if (map.getFireAt(f) != null && map.getFireAt(f).getLifetime() < 0) { // safety check for fire that should have gone out
                IO.println("[WARNING] Overdue unextingushed fire at %s".formatted(f));
            }


        }
    }

    public ArrayList<StatsSnapshot> getStatsSnapshot() {
        return statsSnapshot;
    }

    /**
     * Computes and stores a statistical snapshot for the current simulation day.
     */
    private void createStatsSnapshot() {

        statsSnapshot.add(new StatsSnapshot(map.getDay(), animals.size(), map.getGrassPlaces().size(), calculateEmptySpaces(), calculateTopGenome(), calculateAvgEnergy(), calculateAvgLifetime(), calculateAvgChildren()));
    }

    private double calculateAvgEnergy(){
        double energy = 0; // average energy
        for (Animal a : animals) {
            energy += a.getEnergy();
        }
        energy = (!animals.isEmpty() ? energy / animals.size() : 0);
        energy = (double) Math.round(energy * 100) / 100;
        return energy;
    }
    private double calculateAvgLifetime(){
        double avgLifetime = deadAnimals > 0 ? (double) deadDaysLived / deadAnimals : 0;
        avgLifetime = (double) Math.round(avgLifetime * 100) / 100;
        return avgLifetime;
    }
    private double calculateAvgChildren(){
        double avgChildren = 0; // average children
        for (Animal a : animals) {
            avgChildren += a.getChildren();
        }
        avgChildren = (!animals.isEmpty() ? avgChildren / animals.size() : 0);
        avgChildren = (double) Math.round(avgChildren * 100) / 100;
        return avgChildren;
    }
    private int calculateEmptySpaces(){
        int emptyspaces = 0; // counts empty spaces
        for (int i = 0; i < config.mapHeight(); i++) {
            for (int j = 0; j < config.mapWidth(); j++) {
                Vector2d position = new Vector2d(j, i);
                if (!(map.getFireSpaces().contains(position) || map.getGrassPlaces().contains(position) || !map.getAnimalsAt(position).isEmpty())) {
                    emptyspaces++;
                }
            }
        }
        return emptyspaces;
    }
    private HashSet<Genome> calculateTopGenome(){
        HashMap<Genome, Integer> popularGenotype = new HashMap<>(); // genotype occurrences
        for (Animal a : animals) { // counting
            if (popularGenotype.containsKey(a.getGenome())) {
                int value = popularGenotype.get(a.getGenome()) + 1;
                popularGenotype.put(a.getGenome(), value);
            } else {
                popularGenotype.put(a.getGenome(), 1);
            }
        }
        int valueTop1;
        HashSet<Genome> top1 = new HashSet<>();
        if (!popularGenotype.isEmpty()) { // selecting all whose counts are equal to max
            valueTop1 = Collections.max(popularGenotype.entrySet(), Map.Entry.comparingByValue()).getValue();
            for (Map.Entry<Genome, Integer> entry : popularGenotype.entrySet()) {
                if (entry.getValue() == valueTop1) {
                    top1.add(entry.getKey());
                }
            }
        }
        return top1;
    }



}
