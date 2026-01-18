package main;

import main.model.*;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AnimalSpawnerTest {

    @Test
    void spawnAnimals() {
        //given
        WorldMap map = new WorldMap(10,10,new Config());
        AnimalSpawner spawner = new AnimalSpawner(map,5);
        List<Animal> animals;
        HashSet<Vector2d> positions = new HashSet<>();
        //when
        animals=spawner.spawnAnimals();
        for(Animal a:animals){
            positions.add(a.getPosition());
        }
        //then
        assertEquals(positions,map.getAnimalSpaces());

    }
}