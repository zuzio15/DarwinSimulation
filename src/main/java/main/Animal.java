package main;

public class Animal implements WorldElement, Comparable<Animal> {

    private Vector2d position;
    private MapDirection orientation;
    private final Genome genome;
    private int energy = 100;

    public Animal( Vector2d position, MapDirection orientation, int n) { // animal created, without any parents
        this.position = position;
        this.orientation=orientation;
        this.genome = new Genome(n, (int)(Math.random()*(n+1))); //ewentualnie przerzucic do Genome
    }

    public Vector2d getPosition() {
        return position;
    }

    public int getEnergy(){return energy;}

    @Override
    public void register(WorldMap map) {
        map.registerAnimal(this, position);
    }

    @Override
    public void unregister(WorldMap map) {
        map.unregisterAnimal(this, position);
    }

    public MapDirection getOrientation() {
        return orientation;
    }

    public boolean isAt(Vector2d position){
        return this.position.equals(position);
    }

    @Override
    public String toString(){
        return  switch (this.getOrientation()){
            case N -> "N-";
            case E -> "E-";
            case W -> "W-";
            case S -> "S-";
            case NE -> "NE";
            case NW -> "NW";
            case SE -> "SE";
            case SW -> "SW";
        };
    }

    public void move( WorldMap map){
        unregister(map);
        int temp = genome.getGene() + this.orientation.toNumber();
        temp = temp % 8;
        this.orientation = MapDirection.fromNumber(temp);
        this.position=this.position.add(this.orientation.getVector());
        register(map);
    }

    @Override
    public int compareTo(Animal o) {
        return Integer.compare(this.energy, o.energy);
    }
}
