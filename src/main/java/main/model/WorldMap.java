package main.model;

import main.Config;
import main.model.util.ConsoleVisualiser;

import java.util.*;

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
    private final DataObserver dataLog = new DataObserver();
    private final ArrayList<Vector2d> grassPlaces = new ArrayList<>(); //zeby bylo latwiej w snapshotach
    private int currentDay = 0;

    public WorldMap(Config config) {
        int height = config.mapHeight();
        int width = config.mapWidth();
        this.jungle = new Boundary(new Vector2d(0, (int) (height * 0.4)), new Vector2d(width-1, (int) (height * 0.6)-1)); //dodalam tu -1 bo przy testach sie okazalo ze jak mamy mape 5x5 to az 2 rzedy sa jungli (40%)
        this.config = config;
        this.squares = new Square[height][width];
        for(int i=0;i<height;i++){ //dorzuciłam tu inicjalizacje square bo wywalało nullpointerexeption w generowanie trawy
            for (int j=0;j<width;j++){
                squares[i][j]= new Square();
                Vector2d position = new Vector2d(j, i);
                if (jungle.isWithinBounds(position)) { noGrassInJungle.add(position); }
                else { noGrassInSteps.add(position); }
            }
        }
        boundary = new Boundary(new Vector2d(0, 0),  new Vector2d(width-1, height-1));
    }
    @Override
    public String toString() {
        return visualiser.draw(boundary.lowerLeft(), boundary.upperRight());
    }

    public void nextDay() {
        currentDay++;
    }

    public int getDay() {return currentDay;}

    public Config getConfig() {return config;}

    public Boundary getBoundary() {return boundary;}

    public Boundary getJungle() {return jungle;}

    //sugestia na kiedys: mozna by zrobic element.getPosition na poczatku i nie przekazywac position bo to trch nie potrzebne
    public void registerElement(WorldElement element, Vector2d position) {
        if (element instanceof Animal) {
            occupiedByAnimals.add(position);
            dataLog.registerAnimal((Animal) element);
        }
        else if (element instanceof Fire) {
            occupiedByFire.add(position);
            Grass grass = getGrassAt(position);
            if (grass != null) {unregisterElement(grass, position);}
        }
        else  {
            if (occupiedByFire.contains(position)) {
                return;
            }
            if (jungle.isWithinBounds(position)) { noGrassInJungle.remove(position); }
            else {noGrassInSteps.remove(position); }
            grassPlaces.add(position);
        }
        squares[position.getY()][position.getX()].register(element);
    }

    public void unregisterElement(WorldElement element, Vector2d position) {
        squares[position.getY()][position.getX()].unregister(element);
        if (element instanceof Animal && !squares[position.getY()][position.getX()].hasAnimals()) {
            occupiedByAnimals.remove(position);
        }
        else if (element instanceof Fire) {
            occupiedByFire.remove(position);
        } else if (element instanceof Grass) {
            if (jungle.isWithinBounds(position)) { noGrassInJungle.add(position); }
            else {noGrassInSteps.add(position); }
            grassPlaces.remove(position);
        }
    }

    public HashSet<Animal> getAnimalsAt(Vector2d position) {
        return squares[position.getY()][position.getX()].getAnimals();
    }

    public ArrayList<Animal> getStrongestAnimals(Vector2d position) {
        return squares[position.getY()][position.getX()].getAnimalsOrderedByPower();
    }

    public Square[] getSquares1D() {return Arrays.stream(squares)
                                            .flatMap(Arrays::stream)
                                            .toArray(Square[]::new);}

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

    public HashSet<Vector2d> getFireSpaces () {
        return occupiedByFire;
    }

    public HashSet<Vector2d> getVacantJungleSpaces () {
        return noGrassInJungle;
    }
    public HashSet<Vector2d> getVacantStepSpaces () {
        return noGrassInSteps;
    }

    public DataObserver getDataLog() {
        return dataLog;
    }

    /**
     * Notifies all ancestors of the child to increment their descendant count.
     * <b>Assumes that the child in question is the last one added</b>
     */
    public void notifyChildAncestors() {
        ArrayList<Animal> allAnimals = dataLog.getAllAnimalsByTime();
        int i = allAnimals.size() - 2;
        HashSet<Animal> parents = allAnimals.getLast().getParents();
        while (i >= 0) {
            Animal currAnimal = allAnimals.get(i);
            if (parents.contains(currAnimal)) {
                currAnimal.notifyDescendant();
                parents.addAll(currAnimal.getParents());
            }
            i--;
        }
    }
}