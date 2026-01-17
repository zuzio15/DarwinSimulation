package main;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    @Test
    void addDescendants() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        Animal animal=new Animal(new Vector2d(2,2),5,10);
        Animal animal2=new Animal(new Vector2d(2,2),4,7);
        Animal animal3 = new Animal(new Vector2d(2,2),new Genome(4),5,animal,animal2);
        Animal animal4= new Animal(new Vector2d(2,2),new Genome(4),5,animal,animal3);
        //when
        animal.addDescendants();
        animal3.addDescendants();
        animal4.addDescendants();

        //then
        assertEquals(7,animal.getDescendants());
        assertEquals(4,animal2.getDescendants());
        assertEquals(3,animal3.getDescendants());
        assertEquals(1,animal4.getDescendants());

    }


    @Test
    void fireTick() {
        //given
        Animal animal=new Animal(new Vector2d(2,2),5,10);
        animal.lightOnFire(2);
        //when
        animal.fireTick(4);
        //then
        assertEquals(6,animal.getEnergy());

        //when2

        animal.fireTick(4);
        animal.fireTick(4);
        animal.fireTick(4);
        animal.fireTick(4);

        //then

        assertEquals(2,animal.getEnergy());

    }

    @Test
    void depleteEnergy() {
        //given

        Animal animal=new Animal(new Vector2d(2,2),5,10);

        //when
        animal.depleteEnergy(5);

        //then
        assertEquals(5, animal.getEnergy());
    }

    @Test
    void register() {
        //given

        WorldMap map = new WorldMap(10,10,new Config());
        Animal animal=new Animal(new Vector2d(2,2),5,10);
        Animal animal2=new Animal(new Vector2d(2,2),4,7);

        //when
        animal.register(map);
        //then
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal));

        //when2
        animal2.register(map);

        //then2
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal));
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));

    }

    @Test
    void unregister() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        Animal animal=new Animal(new Vector2d(2,2),5,10);
        Animal animal2=new Animal(new Vector2d(2,2),4,7);
        animal.register(map);
        animal2.register(map);

        //when
        animal.unregister(map);

        //then

        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));
        assertFalse(map.getAnimalsAt(new Vector2d(2,2)).contains(animal));

        //when2
        animal2.unregister(map);
        //then2
        assertFalse(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).isEmpty());

        //czy tutaj dodac unregister w pustym miejscu?? jakiś wyjątek??
    }


    @Test
    void isAt() {
        //given
        Animal animal=new Animal(new Vector2d(2,2),5,10);


        //then
        assertTrue(animal.isAt(new Vector2d(2,2)));
        assertFalse(animal.isAt(new Vector2d(3,2)));

    }

    @Test
    void move() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        ArrayList<Integer> genes = new ArrayList<>(List.of(0, 0, 6, 0));
        Genome genome = new Genome(5,genes,0,0);
        Animal animal= new Animal(new Vector2d(8,8), genome,10,2,5);

        //when
        animal.move(map);
        //then
        assertEquals(new Vector2d(8,9),animal.getPosition());
        //when2
        animal.move(map);
        //then2
        assertEquals(new Vector2d(8,8),animal.getPosition());
        //when3
        animal.move(map);
        //then3
        assertEquals(new Vector2d(9,8),animal.getPosition());
        //when4
        animal.move(map);
        //then5
        assertEquals(new Vector2d(0,8),animal.getPosition());

    }

    @Test
    void compareTo() {
        //given
        Animal animal = new Animal(new Vector2d(2,2),new Genome(4),10,5,10);
        Animal animal2 = new Animal(new Vector2d(2,2),new Genome(4),9,5,10);
        Animal animal3 = new Animal(new Vector2d(2,2),new Genome(4),10,5,4);
        Animal animal4 = new Animal(new Vector2d(2,2),new Genome(4),10,3,10);

        //then
        assertEquals(1,animal.compareTo(animal2));
        assertEquals(0,animal.compareTo(animal));
        assertEquals(1,animal.compareTo(animal3));
        assertEquals(1,animal.compareTo(animal4));
    }

    @Test
    void eat() {
        //given
        Animal animal = new Animal(new Vector2d(2,2),new Genome(4),10,5,10);
        WorldMap map = new WorldMap(10,10,new Config());
        map.registerElement(new Grass(new Vector2d(2,2)),new Vector2d(2,2));
        Config config=new Config();
        int e = config.consumptionEnergy();

        //when
        animal.eat(map);

        //then

        assertNull(map.getGrassAt(new Vector2d(2, 2)));
        assertEquals(4+e,animal.getEnergy());

    }

    @Test
    void mate() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        Config config = map.getConfig();
        int n = config.genomeLength();
        Animal animal = new Animal(new Vector2d(2,2),new Genome(n),10,5,10);
        Animal animal2 = new Animal(new Vector2d(2,2),new Genome(n),9,5,10);

        int e=config.matingEnergyDepletion();
        animal.register(map);
        animal2.register(map);

        //when
        Animal child =animal.mate(animal2,map);

        //then
        assertEquals(10-e,animal.getEnergy());
        assertEquals(9-e,animal2.getEnergy());
        assertEquals(6,animal.getChildren());
        assertEquals(6,animal2.getChildren());
        assertEquals(3,map.getAnimalsAt(new Vector2d(2,2)).size());
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(child));



    }

}