package main.model;

import main.Config;

import java.util.ArrayList;
import java.util.HashSet;

public class Animal implements WorldElement, Comparable<Animal> {

    private Vector2d position;
    private MapDirection orientation = (MapDirection.fromNumber ((int) (Math.random()*8)));
    private final Genome genome;
    private int energy;
    private int daysLived = 0;
    private int descendants = 0;
    private int children = 0;
    private int fireTicks = 0;
    private int plantsEaten = 0;
    private int dayOfDeath = 0;
    private Animal parent1;
    private Animal parent2;

    public Animal(Vector2d position, int n, int energy) { // animal created, without any parents
        this.position = position;
        this.genome = new Genome(n); //ewentualnie przerzucic do Genome
        this.energy = energy;
    }

    public Animal(Vector2d position, Genome genome, int energy, int children, int daysLived) { // ONLY FOR TESTING PURPOSES
        this.orientation=  MapDirection.N;
        this.position = position;
        this.genome = genome;
        this.energy = energy;
        this.children = children;
        this.daysLived = daysLived;
    }

    public Animal(Vector2d position, Genome genome, int energy, Animal parent1, Animal parent2) {
        this.position = position;
        this.genome = genome;
        this.energy = energy;
        this.parent1 = parent1;
        this.parent2 = parent2;
    }

    public void callDayOfDeath(int day) {
        this.dayOfDeath = day;
    }

    public Vector2d getPosition() {
        return position;
    }

    public int getChildren() {
        return children;
    }

    public int getDescendants() {
        return descendants;
    }

    public Genome getGenome() {
        return genome;
    }

    public int getDaysLived() {
        return daysLived;
    }

    public void lightOnFire(int burningTime) {
        this.fireTicks = burningTime;
    }

    public void fireTick(int damage) {
        if (this.fireTicks > 0) {
            this.fireTicks--;
            this.energy -= damage;
        }
    }

    public int getEnergy(){return energy;}

    public int getPlantsEaten() {
        return plantsEaten;
    }

    public void depleteEnergy(int energy) {this.energy -= energy;}

    @Override
    public void register(WorldMap map) {
        map.registerElement(this, position);
    }

    @Override
    public void unregister(WorldMap map) {
        map.unregisterElement(this, position);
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
            case N -> "N-";  //robie testy i patrze czemu tu jest ta pauza (usunelam ją
                                // na chwile i printowanie wyglada tak samo chyba, czy to potrzebne)?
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
        //O.println("ide z " + this.position + "w kierunku  "  + this.orientation );

        Vector2d newPosition = this.position.add(this.orientation.getVector());
        //IO.println("przewidywana pozycja: " + newPosition);

        if (!map.getBoundary().isWithinVerticalBounds(newPosition)) { // granice góra/dół
            newPosition = this.position.add(this.orientation.getVector().opposite());
            this.orientation=MapDirection.fromNumber((temp+4)%8);
        }

        int boundaryX = map.getBoundary().upperRight().getX(); // granice lewo/prawo
        newPosition = new Vector2d((newPosition.getX() + boundaryX+1) % (boundaryX+1), newPosition.getY()); //wiem jak to wyglada ale to działa nie zmieniaj bez potrzeby!!!!!

        this.position = newPosition;
        //IO.println("koncowa pozycja" + newPosition);
        this.daysLived+=1;
        register(map);

        if (map.getFireAt(this.position) != null) {
            this.lightOnFire(map.getConfig().burningTime());
        }
        //dodac wychodzenie idealnie w róg
//        if(map.getBoundary().isWithinBounds(this.position.add(this.orientation.getVector()))  ){
//            this.position=this.position.add(this.orientation.getVector());
//        //wychodzenie polnoc/polodnie ->odbijanie
//        } else if (this.position.add(this.orientation.getVector()).precedes(new Vector2d(
//                map.getBoundary().upperRight().getX(),0)) ||
//                this.position.add(this.orientation.getVector()).follows(new Vector2d(
//                        0,map.getBoundary().upperRight().getY())
//        )) {
//            this.orientation= (this.orientation==MapDirection.N) ? MapDirection.S:MapDirection.N;
//        } //wychodzenie wschód/zachód -> przechodznie z 2 strony
//        else{ //wychodze na zachód
//            if(this.position.add(this.orientation.getVector()).getX()<0){
//                this.position= new Vector2d(map.getBoundary().upperRight().getX(),this.position.getY());
//            }
//            else { //wychodze na wschód
//                this.position= new Vector2d(0,this.position.getY());
//
//            }
//        }
    }

    @Override
    public int compareTo(Animal o) {
        if (this.energy != o.energy) {return Integer.compare(this.energy, o.energy);}
        if (this.daysLived != o.daysLived) {return Integer.compare(this.daysLived, o.daysLived);}
        return Integer.compare(this.children, o.children);
    }

    public void eat(WorldMap map){
        if (map.getGrassAt(position) == null) {
            return;
        }
        map.unregisterElement(map.getGrassAt(position), position);
        if(map.getConfig().variantOn()){
            if((int)(Math.random()*100)<map.getConfig().firePercentage()){
                map.registerElement(new Fire(position,map.getConfig().burningTime()),position);
                //IO.println("Zaprószyłem ogień na" + position);
                this.lightOnFire(map.getConfig().burningTime());
                return;
            }
        }
        energy += map.getConfig().consumptionEnergy();
        plantsEaten++;
    }

    public Animal mate(Animal weaker, WorldMap map) {

        Config config = map.getConfig();
        float proportion = (float) weaker.getEnergy() / ((float) this.getEnergy() + (float) weaker.getEnergy());
        this.drainWhileMating(config.matingEnergyDepletion());
        weaker.drainWhileMating(config.matingEnergyDepletion());

        ArrayList<Integer> childGenes = new ArrayList<>(this.genome.getGenes()); // deep copy
        ArrayList<Integer> weakerGenes = weaker.genome.getGenes();
        if (Math.random() > 0.5) {
            for (int i = 0; i < config.genomeLength() * proportion; i++) {
                childGenes.set(i, weakerGenes.get(i));
            }
        } else {
            for (int i = config.genomeLength() - 1; i >= config.genomeLength() * (1-proportion); i--) {
                childGenes.set(i, weakerGenes.get(i));
            }
        }

        Genome childGenome = new Genome(
                config.genomeLength(),
                childGenes,
                config.minimalMutationNumber() + (int) (Math.random() * (config.maximalMutationNumber() - config.minimalMutationNumber())));

        Animal child = new Animal(this.position, childGenome, config.matingEnergyDepletion()*2, this, weaker);

        map.registerElement(child,this.position);
        map.notifyChildAncestors();
        return child;


    }

    public void drainWhileMating(int cost) {
        this.energy -= cost;
        this.children++;
    }

    public void notifyDescendant() {
        this.descendants++;
    }

    public HashSet<Animal> getParents() {
        HashSet<Animal> result = new HashSet<>();
        if (parent1 != null) {result.add(parent1);}
        if (parent2 != null) {result.add(parent2);}
        return result;
    }

}
