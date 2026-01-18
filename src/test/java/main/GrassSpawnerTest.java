package main;

import main.model.Config;
import main.model.GrassSpawner;
import main.model.WorldMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrassSpawnerTest {

    @Test
    void createGrass() {
        //given
        WorldMap map = new WorldMap(10,10, new Config());
        WorldMap map2 = new WorldMap(10,10, new Config());
        WorldMap map3 = new WorldMap(10,10, new Config());
        GrassSpawner spawner = new GrassSpawner(map,20);
        GrassSpawner spawner2 = new GrassSpawner(map2,100);
        GrassSpawner spawner3 = new GrassSpawner(map3,101);

        //when
        spawner.createGrass();
        spawner2.createGrass();
        spawner3.createGrass();

        //then
        assertEquals(20,100-map.getVacantJungleSpaces().size()-map.getVacantStepSpaces().size());
        assertEquals(100,100-map2.getVacantJungleSpaces().size()-map2.getVacantStepSpaces().size());
        assertEquals(100,100-map3.getVacantJungleSpaces().size()-map3.getVacantStepSpaces().size());

    }
}