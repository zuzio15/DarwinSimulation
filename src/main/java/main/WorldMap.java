package main;

import main.util.ConsoleVisualiser;

import java.util.ArrayList;
import java.util.HashSet;

public class WorldMap {
    private final Square[][] squares;
    private final ConsoleVisualiser visualiser = new ConsoleVisualiser(this);
    private final Boundary boundary;
    private final Boundary jungle;
    private final Config config;
    private final HashSet<Vector2d> occupiedByAnimals = new HashSet<>();
    private final HashSet<Vector2d> occupiedByFire = new HashSet<>();

    public WorldMap(int height, int width, Config config) {
        this.jungle = new Boundary(new Vector2d(0, (int) (height * 0.4)), new Vector2d(0, (int) (height * 0.6)));
        this.config = config;
        this.squares = new Square[height][width];
        for(int i=0;i<height;i++){ //dorzuciłam tu inicjalizacje square bo wywalało nullpointerexeption w generowanie trawy
            for (int j=0;j<width;j++){
                squares[i][j]= new Square();
            }
        }
        boundary = new Boundary(new Vector2d(0, 0),  new Vector2d(width-1, height-1));
    }
    @Override
    public String toString() {
        return visualiser.draw(boundary.lowerLeft(), boundary.upperRight());
    }

    public Config getConfig() {return config;}

    public Boundary getBoundary() {return boundary;}

    public Boundary getJungle() {return jungle;}

    public Square getSquare(Vector2d vector){return squares[vector.getY()][vector.getX()]; }

    public void registerElement(WorldElement element, Vector2d position) {
        squares[position.getY()][position.getX()].register(element);
        if (squares[position.getY()][position.getX()].hasAnimals()) {
            occupiedByAnimals.add(position);
        }
        if (squares[position.getY()][position.getX()].getFire()!=null) {
            occupiedByFire.add(position);
        }
    }

    public void unregisterElement(WorldElement element, Vector2d position) {
        squares[position.getY()][position.getX()].unregister(element);
        if (!squares[position.getY()][position.getX()].hasAnimals()) {
            occupiedByAnimals.remove(position);
        }
        if (squares[position.getY()][position.getX()].getFire()==null) {
            occupiedByFire.remove(position);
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

    public HashSet<Vector2d> getOccupiedSpaces () {
        return occupiedByAnimals;
    }

    public HashSet<Vector2d> getFireSpaces () {
        return occupiedByFire;
    }

}