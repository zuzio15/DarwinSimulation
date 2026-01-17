package main;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrassSpawnerTest {

    @Test
    void createGrass() {
        //given
        WorldMap map = new WorldMap(10,10, new Config());
        GrassSpawner spawner = new GrassSpawner(map,20);

        //when
        spawner.createGrass();

        //then
        assertEquals(20,100-map.getVacantJungleSpaces().size()-map.getVacantStepSpaces().size());

    }
}