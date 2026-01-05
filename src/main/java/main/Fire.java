package main;

public class Fire implements WorldElement{
    private final Vector2d position;
    private int lifetime;

    public Fire(Vector2d position,  int lifetime) {
        this.position = position;
        this.lifetime = lifetime;
    }

    @Override
    public Vector2d getPosition() {
        return position;
    }

    @Override
    public void register(WorldMap map) {
        map.registerFire(this, position);
    }

    @Override
    public void unregister(WorldMap map) {
        map.unregisterFire(position);
    }

    @Override
    public String toString(){
        return "&&";
    }
}
