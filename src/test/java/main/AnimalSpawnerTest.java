package main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnimalSpawnerTest {

    @Test
    void spawnAnimals() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        AnimalSpawner spawner = new AnimalSpawner(map,5);
        //when
        spawner.spawnAnimals();
        //then
        assertEquals(5,map.getAnimalSpaces().size());

    }
}