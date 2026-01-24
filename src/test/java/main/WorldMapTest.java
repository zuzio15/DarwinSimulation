package main;

import main.config.Config;
import main.model.*;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class WorldMapTest {

    @Test
    void nextDay() {
        //given
        WorldMap map = new WorldMap(new Config());
        //when
        map.nextDay();
        //then
        assertEquals(1,map.getDay());

    }



    @Test
    void registerElement() {
        //given
        WorldMap map = new WorldMap(new Config());
        Animal animal = new Animal(new Vector2d(2,2),5,5);
        Animal animal2 = new Animal(new Vector2d(2,2),5,5);
        Grass grass=new Grass(new Vector2d(3,3));
        Grass grass2=new Grass(new Vector2d(4,4));
        Fire fire = new Fire(new Vector2d(4,4),2);
        Fire fire2 = new Fire(new Vector2d(5,5),2);

        //when
        map.registerElement(animal,animal.getPosition());
        map.registerElement(animal2,animal2.getPosition());
        map.registerElement(grass,grass.getPosition());
        map.registerElement(grass2,grass2.getPosition());
        map.registerElement(fire,fire.getPosition());
        map.registerElement(fire2,fire2.getPosition());

        //then
        assertEquals(2,map.getAnimalsAt(new Vector2d(2,2)).size());
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal));
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));
        assertNotNull(map.getGrassAt(new Vector2d(3, 3)));
        assertNull(map.getGrassAt(new Vector2d(4, 4)));
        assertNotNull(map.getFireAt(new Vector2d(4, 4)));
        assertNotNull(map.getFireAt(new Vector2d(5, 5)));


    }

    @Test
    void unregisterElement() {
        //given
        WorldMap map = new WorldMap(new Config(20, 20, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        Animal animal = new Animal(new Vector2d(2,2),5,5);
        Animal animal2 = new Animal(new Vector2d(2,2),5,5);
        Grass grass=new Grass(new Vector2d(3,3));
        Grass grass2=new Grass(new Vector2d(4,4));
        Fire fire = new Fire(new Vector2d(4,4),2);


        map.registerElement(animal,animal.getPosition());
        map.registerElement(animal2,animal2.getPosition());
        map.registerElement(grass,grass.getPosition());
        map.registerElement(grass2,grass2.getPosition());
        map.registerElement(fire,fire.getPosition());




        //when
        map.unregisterElement(animal,new Vector2d(2,2));
        map.unregisterElement(animal,new Vector2d(2,2));
        map.unregisterElement(grass,new Vector2d(3,3));
        map.unregisterElement(fire,new Vector2d(4,4));

        //then
        assertEquals(1,map.getAnimalsAt(new Vector2d(2,2)).size());
        assertFalse(map.getAnimalsAt(new Vector2d(2,2)).contains(animal));
        assertTrue(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));
        assertNull(map.getGrassAt(new Vector2d(3, 3)));
        assertNull(map.getFireAt(new Vector2d(4, 4)));

        //when2
        map.unregisterElement(animal2,new Vector2d(2,2));

        //then2
        assertEquals(0,map.getAnimalsAt(new Vector2d(2,2)).size());
        assertFalse(map.getAnimalsAt(new Vector2d(2,2)).contains(animal2));
    }



    @Test
    void getAnimalSpaces() {
        //given
        WorldMap map = new WorldMap(new Config());
        Animal animal = new Animal(new Vector2d(2,2),5,5);
        Animal animal2 = new Animal(new Vector2d(3,3),5,5);
        Animal animal3 = new Animal(new Vector2d(2,2),5,5);
        HashSet<Vector2d> positions = new HashSet<>();
        positions.add(new Vector2d(2,2));
        positions.add(new Vector2d(3,3));
        HashSet<Vector2d> positions2 = new HashSet<>();
        positions2.add(new Vector2d(2,2));
        //when
        map.registerElement(animal,animal.getPosition());
        map.registerElement(animal2,animal2.getPosition());
        map.registerElement(animal3,animal3.getPosition());

        //then
        assertEquals(positions,map.getAnimalSpaces());

        //when2
        map.unregisterElement(animal,new Vector2d(2,2));
        map.unregisterElement(animal2,new Vector2d(3,3));

        //then2
        assertEquals(positions2,map.getAnimalSpaces());

    }

    @Test
    void getFireSpaces() {
        WorldMap map = new WorldMap(new Config());
        Fire fire = new Fire(new Vector2d(4,4),2);
        Fire fire2 = new Fire(new Vector2d(5,5),2);
        HashSet<Vector2d> positions = new HashSet<>();
        positions.add(new Vector2d(4,4));
        positions.add(new Vector2d(5,5));
        HashSet<Vector2d> positions2 = new HashSet<>();
        positions2.add(new Vector2d(4,4));


        //when
        map.registerElement(fire,fire.getPosition());
        map.registerElement(fire2,fire2.getPosition());

        //then
        assertEquals(positions,map.getFireSpaces());

        //when 2
        map.unregisterElement(fire2,fire2.getPosition());

        //then2
        assertEquals(positions2,map.getFireSpaces());


    }

    @Test
    void getVacantJungleSpaces() {
        //given
        WorldMap map = new WorldMap(new Config(5, 5, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        Grass grass = new Grass(new Vector2d(2,2));
        Grass grass2 = new Grass(new Vector2d(4,2));
        HashSet<Vector2d> positions = new HashSet<>();
        positions.add(new Vector2d(0,2));
        positions.add(new Vector2d(1,2));
        positions.add(new Vector2d(3,2));

        //when
        grass.register(map);
        grass2.register(map);

        //then
        assertEquals(positions,map.getVacantJungleSpaces());

    }

    @Test
    void getVacantStepSpaces() {
        WorldMap map = new WorldMap(new Config(5, 5, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        Grass grass = new Grass(new Vector2d(2,3));
        Grass grass2 = new Grass(new Vector2d(4,0));
        HashSet<Vector2d> positions = new HashSet<>();
        positions.add(new Vector2d(0,1));
        positions.add(new Vector2d(1,3));
        positions.add(new Vector2d(3,4));


        //when
        grass.register(map);
        grass2.register(map);

        //then
        assertTrue(map.getVacantStepSpaces().containsAll(positions));
        assertFalse(map.getVacantStepSpaces().contains(new Vector2d(0,2)));
        assertFalse(map.getVacantStepSpaces().contains(new Vector2d(1,2)));
    }
}