package main;

import main.model.*;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SquareTest {

    @Test
    void registerAnimal() {
        //given
        Square square = new Square();
        Animal animal1 = new Animal(new Vector2d(0, 0), 1, 1);
        Animal animal2 = new Animal(new Vector2d(0, 0), 1, 1);

        //when
        square.register(animal1);
        square.register(animal2);
        square.register(animal2);

        //then
        assertTrue(square.getAnimals().contains(animal1));
        assertTrue(square.getAnimals().contains(animal2));
        assertEquals(2, square.getAnimals().size());

    }

    @Test
    void hasAnimals() {
        //given
        Square square = new Square();
        Animal animal = new Animal(new Vector2d(0, 0), 1, 1);

        //then 1
        assertFalse(square.hasAnimals());

        //when
        square.register(animal);

        //then 2
        assertTrue(square.hasAnimals());
    }

    @Test
    void unregisterElement() {
        //given
        Square square = new Square();
        Animal animal1 = new Animal(new Vector2d(0, 0), 1, 1);
        Animal animal2 = new Animal(new Vector2d(0, 0), 1, 1);
        Grass grass = new Grass(new Vector2d(0, 0));
        Fire fire = new Fire(new Vector2d(0, 0), 5);

        //when
        square.register(animal1);
        square.register(animal2);
        square.register(grass);
        square.register(fire);
        square.unregister(fire);
        square.unregister(animal2);

        //then
        assertTrue(square.getAnimals().contains(animal1));
        assertFalse(square.getAnimals().contains(animal2));
        assertEquals(1, square.getAnimals().size());
        assertNull(square.getFire());
        assertNull(square.getGrass());
    }

    @Test
    void registerGrass() {
        //given
        Square square = new Square();
        Grass grass1 = new Grass(new Vector2d(0, 0));
        Grass grass2 = new Grass(new Vector2d(0, 0));

        //when
        square.register(grass1);
        square.register(grass2);

        //then
        assertEquals(grass2, square.getGrass());
    }

    @Test
    void registerFire() {
        //given
        Square square = new Square();
        Fire fire1 = new Fire(new Vector2d(0, 0), 5);
        Fire fire2 = new Fire(new Vector2d(0, 0), 5);

        //when
        square.register(fire1);
        square.register(fire2);

        //then
        assertEquals(fire2, square.getFire());
    }

    @Test
    void fireOverridesGrass() {
        //given
        Square square = new Square();
        Fire fire = new Fire(new Vector2d(0, 0), 5);
        Grass grass = new Grass(new Vector2d(0, 0));

        //when
        square.register(grass);
        square.register(fire);

        //then
        assertEquals(fire, square.getFire());
        assertNull(square.getGrass());
    }

    @Test
    void orderedAnimals() {
        //given
        Square square = new Square();
        Animal animal1 = new Animal(new Vector2d(0, 0), new Genome(5), 1, 1, 1);
        Animal animal2 = new Animal(new Vector2d(0, 0), new Genome(5), 3, 1, 1);
        Animal animal3 = new Animal(new Vector2d(0, 0), new Genome(5), 2, 2, 2);
        Animal animal4 = new Animal(new Vector2d(0, 0), new Genome(5), 2, 2, 1);
        Animal animal5 = new Animal(new Vector2d(0, 0), new Genome(5), 2, 1, 1);

        //when
        square.register(animal1);
        square.register(animal2);
        square.register(animal3);
        square.register(animal4);
        square.register(animal5);

        //then
        ArrayList<Animal> expected = new ArrayList<>(List.of(animal2, animal3, animal4, animal5, animal1));
        assertEquals(expected, square.getAnimalsOrderedByPower());

    }

}