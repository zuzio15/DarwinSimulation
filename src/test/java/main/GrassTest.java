package main;

import main.model.Config;
import main.model.Grass;
import main.model.Vector2d;
import main.model.WorldMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GrassTest {

    @Test
    void getPosition() {
        //given
        Grass grass=new Grass(new Vector2d(2,2));
        Vector2d v=new Vector2d(2,3);
        //then

        assertEquals(new Vector2d(2,2),grass.getPosition());
        assertNotSame(v, grass.getPosition());
    }

    @Test
    void register() {
        //given
        Grass grass=new Grass(new Vector2d(2,2));
        WorldMap map = new WorldMap(10,10,new Config());

        //when
        grass.register(map);

        //then
        assertNotNull(map.getGrassAt(new Vector2d(2, 2)));


    }

    @Test
    void unregister() {
        Grass grass=new Grass(new Vector2d(2,2));
        WorldMap map = new WorldMap(10,10,new Config());
        grass.register(map);
        //when
        grass.unregister(map);

        //then
        assertNull(map.getGrassAt(new Vector2d(2,2)));
    }

    @Test
    void testToString() {
        //given
        Grass grass=new Grass(new Vector2d(2,2));

        //then
        assertEquals("**",grass.toString());
    }
}