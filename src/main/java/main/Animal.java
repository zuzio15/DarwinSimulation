package main;

public class Animal implements WorldElement {

    private Vector2d position;
    private MapDirection orientation;

    public Animal( Vector2d position, MapDirection orientation) {
        this.position = position;
        this.orientation=orientation;

    }

    public Vector2d getPosition() {
        return position;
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
            case N -> "N";
            case E -> "E";
            case W -> "W";
            case S -> "S";
            case NE -> "NE";
            case NW -> "NW";
            case SE -> "SE";
            case SW -> "SW";
        };
    }

    public void move(MapDirection genom){


    }
}
