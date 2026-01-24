package main.model;

import main.config.Config;
import main.model.util.ConsoleVisualiser;

import java.util.*;

/**
 * Represents the 2D world in which the simulation takes place.
 * The WorldMap stores:
 *  <p>- the grid of squares containing animals, grass and fire,
 *  <p>- boundaries of the map and the jungle region,
 *  <p>- collections tracking occupied and vacant positions,
 *  <p>- the current simulation day,
 *  <p>- an ancestor observer used for genealogy tracking.
 * <p>The class provides methods for registering and unregistering world elements,
 * querying map contents, and updating internal state as the simulation progresses.
 */
public class WorldMap {
    private final Square[][] squares;
    private final ConsoleVisualiser visualiser = new ConsoleVisualiser(this);
    private final Boundary boundary;
    private final Boundary jungle;
    private final Config config;
    private final HashSet<Vector2d> occupiedByAnimals = new HashSet<>();
    private final HashSet<Vector2d> occupiedByFire = new HashSet<>();
    private final HashSet<Vector2d> noGrassInJungle = new HashSet<>();
    private final HashSet<Vector2d> noGrassInSteps = new HashSet<>();
    private final AncestorObserver ancestorObserver = new AncestorObserver();
    private final ArrayList<Vector2d> grassPlaces = new ArrayList<>();
    private int currentDay = 0;

    /**
     * Creates a world map based on the given configuration.
     * Initializes the grid, jungle region and collections tracking grass availability.
     */
    public WorldMap(Config config) {
        int height = config.mapHeight();
        int width = config.mapWidth();
        this.jungle = new Boundary(new Vector2d(0, (int) (height * 0.4)), new Vector2d(width - 1, (int) (height * 0.6) - 1));
        this.config = config;
        this.squares = new Square[height][width];
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                squares[i][j] = new Square();
                Vector2d position = new Vector2d(j, i);
                if (jungle.isWithinBounds(position)) {
                    noGrassInJungle.add(position);
                } else {
                    noGrassInSteps.add(position);
                }
            }
        }
        boundary = new Boundary(new Vector2d(0, 0), new Vector2d(width - 1, height - 1));
    }

    @Override
    public String toString() {
        return visualiser.draw(boundary.lowerLeft(), boundary.upperRight());
    }

    public void nextDay() {
        currentDay++;
    }

    public int getDay() {
        return currentDay;
    }

    public Config getConfig() {
        return config;
    }

    public Boundary getBoundary() {
        return boundary;
    }

    public Boundary getJungle() {
        return jungle;
    }

    /**
     * Registers an element at the given position and updates occupancy collections.
     */
    public void registerElement(WorldElement element, Vector2d position) {
        if (element instanceof Animal) {
            occupiedByAnimals.add(position);
            ancestorObserver.registerAnimal((Animal) element);
        } else if (element instanceof Fire) {
            occupiedByFire.add(position);
            Grass grass = getGrassAt(position); // fire destroys grass
            if (grass != null) {
                unregisterElement(grass, position);
            }
        } else {
            if (occupiedByFire.contains(position)) { // grass cannot grow on fire
                return;
            }
            if (jungle.isWithinBounds(position)) { // remove from vacancy lists
                noGrassInJungle.remove(position);
            } else {
                noGrassInSteps.remove(position);
            }
            grassPlaces.add(position);
        }
        squares[position.getY()][position.getX()].register(element);
    }

    /**
     * Unregisters an element from the given position and updates occupancy collections.
     */
    public void unregisterElement(WorldElement element, Vector2d position) {
        squares[position.getY()][position.getX()].unregister(element);
        if (element instanceof Animal && !squares[position.getY()][position.getX()].hasAnimals()) {
            occupiedByAnimals.remove(position);
        } else if (element instanceof Fire) {
            occupiedByFire.remove(position);
        } else if (element instanceof Grass) {
            if (jungle.isWithinBounds(position)) { // Mark space as available for grass again
                noGrassInJungle.add(position);
            } else {
                noGrassInSteps.add(position);
            }
            grassPlaces.remove(position);
        }
    }

    public HashSet<Animal> getAnimalsAt(Vector2d position) {
        return squares[position.getY()][position.getX()].getAnimals();
    }

    public ArrayList<Animal> getStrongestAnimals(Vector2d position) {
        return squares[position.getY()][position.getX()].getAnimalsOrderedByPower();
    }


    public Grass getGrassAt(Vector2d position) {
        return squares[position.getY()][position.getX()].getGrass();
    }

    public Fire getFireAt(Vector2d position) {
        return squares[position.getY()][position.getX()].getFire();
    }

    public HashSet<Vector2d> getAnimalSpaces() {
        return occupiedByAnimals;
    }

    public ArrayList<Vector2d> getGrassPlaces() {
        return grassPlaces;
    }

    public HashSet<Vector2d> getFireSpaces() {
        return occupiedByFire;
    }

    public HashSet<Vector2d> getVacantJungleSpaces() {
        return noGrassInJungle;
    }

    public HashSet<Vector2d> getVacantStepSpaces() {
        return noGrassInSteps;
    }

    /**
     * Notifies all ancestors of the child to increment their descendant count.
     * <b>Assumes that the child in question is the last one added</b>
     */
    public void notifyChildAncestors() {
        ArrayList<Animal> allAnimals = ancestorObserver.getAllAnimalsByTime();
        int i = allAnimals.size() - 2; // Start from the second-to-last animal (last is the newborn)
        HashSet<Animal> parents = allAnimals.getLast().getParents(); // Direct parents of the newborn
        while (i >= 0) { // Walk backwards through history
            Animal currAnimal = allAnimals.get(i);
            if (parents.contains(currAnimal)) {
                currAnimal.notifyDescendant();
                parents.addAll(currAnimal.getParents()); // Add grandparents, great-grandparents, etc.
            }
            i--;
        }
    }
}