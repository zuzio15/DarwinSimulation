package main;

import main.config.Config;
import main.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalTest {

    @Test
    void descendants() {
        //given
        WorldMap map = new WorldMap(new Config( 10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5));
        Animal animal1 = new Animal(new Vector2d(2,2),10,1000);
        Animal animal2 = new Animal(new Vector2d(2,2),10,1000);
        map.registerElement(animal1, animal1.getPosition());
        map.registerElement(animal2, animal2.getPosition());
        Animal animal3 = animal1.mate(animal2, map);
        Animal animal4 = animal3.mate(animal1, map);
        //when

        //then
        assertEquals(2,animal1.getDescendants());
        assertEquals(2,animal2.getDescendants());
        assertEquals(1,animal3.getDescendants());
        assertEquals(0,animal4.getDescendants());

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

        WorldMap map = new WorldMap(new Config());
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
        WorldMap map = new WorldMap(new Config());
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
        WorldMap map = new WorldMap(new Config(10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5));
        ArrayList<Integer> genes = new ArrayList<>(List.of(1, 0, 5, 2, 1));
        Genome genome = new Genome(5,genes,0,0);
        Animal animal= new Animal(new Vector2d(7,8), genome,10,2,5);
        map.registerElement(animal, new Vector2d(7, 8));

        //when
        animal.move(map);
        //then
        assertEquals(new Vector2d(8,9),animal.getPosition());

        //when2
        animal.move(map);
        //then2
        assertEquals(new Vector2d(9,8),animal.getPosition());

        //when3
        animal.move(map);
        //then3
        assertEquals(new Vector2d(9,9),animal.getPosition());

        //when4
        animal.move(map);
        //then4
        assertEquals(new Vector2d(0,9),animal.getPosition());

        //when5
        animal.move(map);
        //then5
        assertEquals(new Vector2d(1,8),animal.getPosition());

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
        WorldMap map = new WorldMap(new Config(10, 10, false, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5));
        map.registerElement(new Grass(new Vector2d(2,2)),new Vector2d(2,2));

        //when
        animal.eat(map);

        //then

        assertNull(map.getGrassAt(new Vector2d(2, 2)));
        assertEquals(map.getConfig().consumptionEnergy() + 10,animal.getEnergy());

    }

    @Test
    void mate() {
        //given
        WorldMap map = new WorldMap(new Config( 10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5));
        int n = map.getConfig().genomeLength();
        Animal animal = new Animal(new Vector2d(2,2),new Genome(n),10,5,10);
        Animal animal2 = new Animal(new Vector2d(2,2),new Genome(n),9,5,10);

        int e= map.getConfig().matingEnergyDepletion();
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