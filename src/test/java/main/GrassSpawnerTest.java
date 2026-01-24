package main;

import main.config.Config;
import main.model.GrassSpawner;
import main.model.WorldMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrassSpawnerTest {

    @Test
    void createGrass() {
        //given
        WorldMap map = new WorldMap(new Config(10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        WorldMap map2 = new WorldMap(new Config(10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        WorldMap map3 = new WorldMap(new Config(10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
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