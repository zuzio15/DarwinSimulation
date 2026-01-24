package main;

import main.config.Config;
import main.model.Fire;
import main.model.Vector2d;
import main.model.WorldMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FireTest {


    @Test
    void register() {
        //given
        Fire fire = new Fire(new Vector2d(2,2),5);
        WorldMap map = new WorldMap(new Config());

        //when
        fire.register(map);

        //then
        assertNotNull(map.getFireAt(new Vector2d(2, 2)));

    }

    @Test
    void unregister() {
        Fire fire = new Fire(new Vector2d(2,2),5);
        WorldMap map = new WorldMap(new Config());
        fire.register(map);

        //when
        fire.unregister(map);
        fire.unregister(map);

        //then
        assertNull(map.getFireAt(new Vector2d(2, 2)));
    }

    @Test
    void testToString() {
        //given
        Fire fire = new Fire(new Vector2d(2,2),5);

        //then
        assertEquals("&&",fire.toString());
    }
}