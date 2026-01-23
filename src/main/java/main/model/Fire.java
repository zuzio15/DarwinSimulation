package main.model;

public class Fire implements WorldElement{
    private final Vector2d position;
    private int lifetime;

    public Fire(Vector2d position,  int lifetime) {
        this.position = position;
        this.lifetime = lifetime;
        if (lifetime <= 0) {
            throw new IllegalArgumentException("Fire lifetime must be positive upon creation");
        }
    }

    @Override
    public Vector2d getPosition() {
        return position;
    }

    public int getLifetime(){return lifetime;}

    public void depleteLifetime(){
        this.lifetime-=1;
    }

    public Fire copy(){
        return new Fire(this.position, this.lifetime);
    }

    @Override
    public void register(WorldMap map) {
        map.registerElement(this, position);
    }

    @Override
    public void unregister(WorldMap map) {
        map.unregisterElement(this, position);
    }

    @Override
    public String toString(){
        return "&&";
    }
}
