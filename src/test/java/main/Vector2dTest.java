package main;

import main.config.Config;
import main.model.Vector2d;
import main.model.WorldMap;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class Vector2dTest {
    @Test
    void vectorEqualToOther() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(2, 1);
        Vector2d vect3 = new Vector2d(0, 0);

        //then
        assertNotEquals(vect1, vect2);
        assertEquals(vect1, vect3);
        assertEquals(vect1, vect1);
        assertNotEquals("(0, 0)", vect1);
    }

    @Test
    void vectorToStringConversion() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(21, 36);

        //then
        assertEquals("(0,0)", vect1.toString());
        assertEquals("(21,36)", vect2.toString());
    }

    @Test
    void followingVector() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(0, 1);
        Vector2d vect3 = new Vector2d(1, 0);
        Vector2d vect4 = new Vector2d(1, 1);

        //then
        assertTrue(vect1.follows(vect1));

        assertFalse(vect1.follows(vect2));
        assertFalse(vect1.follows(vect3));
        assertFalse(vect1.follows(vect4));

        assertTrue(vect2.follows(vect1));
        assertFalse(vect2.follows(vect3));
        assertFalse(vect2.follows(vect4));

        assertTrue(vect3.follows(vect1));
        assertFalse(vect3.follows(vect2));
        assertFalse(vect3.follows(vect4));

        assertTrue(vect4.follows(vect1));
        assertTrue(vect4.follows(vect2));
        assertTrue(vect4.follows(vect3));
    }

    @Test
    void precedingVector() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(0, 1);
        Vector2d vect3 = new Vector2d(1, 0);
        Vector2d vect4 = new Vector2d(1, 1);

        //then
        assertTrue(vect1.precedes(vect1));

        assertTrue(vect1.precedes(vect2));
        assertTrue(vect1.precedes(vect3));
        assertTrue(vect1.precedes(vect4));

        assertFalse(vect2.precedes(vect1));
        assertFalse(vect2.precedes(vect3));
        assertTrue(vect2.precedes(vect4));

        assertFalse(vect3.precedes(vect1));
        assertFalse(vect3.precedes(vect2));
        assertTrue(vect3.precedes(vect4));

        assertFalse(vect4.precedes(vect1));
        assertFalse(vect4.precedes(vect2));
        assertFalse(vect4.precedes(vect3));
    }

    @Test
    void upperRights() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(0, 1);
        Vector2d vect3 = new Vector2d(1, 0);
        Vector2d vect4 = new Vector2d(1, 1);

        //then
        assertEquals(new Vector2d(0, 0), vect1.upperRight(vect1));


        assertEquals(new Vector2d(0, 1), vect1.upperRight(vect2));
        assertEquals(new Vector2d(1, 0), vect1.upperRight(vect3));
        assertEquals(new Vector2d(1, 1), vect1.upperRight(vect4));

        assertEquals(new Vector2d(0, 1), vect2.upperRight(vect1));
        assertEquals(new Vector2d(1, 1), vect2.upperRight(vect3));
        assertEquals(new Vector2d(1, 1), vect2.upperRight(vect4));

        assertEquals(new Vector2d(1, 0), vect3.upperRight(vect1));
        assertEquals(new Vector2d(1, 1), vect3.upperRight(vect2));
        assertEquals(new Vector2d(1, 1), vect3.upperRight(vect4));

        assertEquals(new Vector2d(1, 1), vect4.upperRight(vect1));
        assertEquals(new Vector2d(1, 1), vect4.upperRight(vect2));
        assertEquals(new Vector2d(1, 1), vect4.upperRight(vect3));

    }

    @Test
    void lowerLeft() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(0, 1);
        Vector2d vect3 = new Vector2d(1, 0);
        Vector2d vect4 = new Vector2d(1, 1);

        //then
        assertEquals(new Vector2d(0, 0), vect1.lowerLeft(vect1));

        assertEquals(new Vector2d(0, 0), vect1.lowerLeft(vect2));
        assertEquals(new Vector2d(0, 0), vect1.lowerLeft(vect3));
        assertEquals(new Vector2d(0, 0), vect1.lowerLeft(vect4));

        assertEquals(new Vector2d(0, 0), vect2.lowerLeft(vect1));
        assertEquals(new Vector2d(0, 0), vect2.lowerLeft(vect3));
        assertEquals(new Vector2d(0, 1), vect2.lowerLeft(vect4));

        assertEquals(new Vector2d(0, 0), vect3.lowerLeft(vect1));
        assertEquals(new Vector2d(0, 0), vect3.lowerLeft(vect2));
        assertEquals(new Vector2d(1, 0), vect3.lowerLeft(vect4));

        assertEquals(new Vector2d(0, 0), vect4.lowerLeft(vect1));
        assertEquals(new Vector2d(0, 1), vect4.lowerLeft(vect2));
        assertEquals(new Vector2d(1, 0), vect4.lowerLeft(vect3));
    }

    @Test
    void vectorSum() {
        //when
        Vector2d vect1 = new Vector2d(1, 2);
        Vector2d vect2 = new Vector2d(3, 4);

        //then
        assertEquals(new Vector2d(4, 6), vect1.add(vect2));
        assertEquals(new Vector2d(4, 6), vect2.add(vect1));

        assertEquals(new Vector2d(2, 4), vect1.add(vect1));
    }

    @Test
    void vectorDifference() {
        //when
        Vector2d vect1 = new Vector2d(1, 2);
        Vector2d vect2 = new Vector2d(3, 4);

        //then
        assertEquals(new Vector2d(-2, -2), vect1.subtract(vect2));
        assertEquals(new Vector2d(2, 2), vect2.subtract(vect1));

        assertEquals(new Vector2d(0, 0), vect1.subtract(vect1));
    }

    @Test
    void vectorNegation() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(1, 2);
        Vector2d vect3 = new Vector2d(-1, -2);
        Vector2d vect4 = new Vector2d(1, -2);
        Vector2d vect5 = new Vector2d(-1, 2);
        Vector2d vect6 = new Vector2d(0, -2);
        Vector2d vect7 = new Vector2d(1, 0);

        //then
        assertEquals(new Vector2d(0, 0), vect1.opposite());
        assertEquals(new Vector2d(-1, -2), vect2.opposite());
        assertEquals(new Vector2d(1, 2), vect3.opposite());
        assertEquals(new Vector2d(-1, 2), vect4.opposite());
        assertEquals(new Vector2d(1, -2), vect5.opposite());
        assertEquals(new Vector2d(0, 2), vect6.opposite());
        assertEquals(new Vector2d(-1, 0), vect7.opposite());
    }

    @Test
    void vectorDeflection() {
        //when
        Vector2d vect1 = new Vector2d(0, 0);
        Vector2d vect2 = new Vector2d(1, 2);
        Vector2d vect3 = new Vector2d(-1, -2);
        Vector2d vect4 = new Vector2d(1, -2);
        Vector2d vect5 = new Vector2d(-1, 2);
        Vector2d vect6 = new Vector2d(0, -2);
        Vector2d vect7 = new Vector2d(1, 0);

        //then
        assertEquals(new Vector2d(0, 0), vect1.deflect());
        assertEquals(new Vector2d(1, -2), vect2.deflect());
        assertEquals(new Vector2d(-1, 2), vect3.deflect());
        assertEquals(new Vector2d(1, 2), vect4.deflect());
        assertEquals(new Vector2d(-1, -2), vect5.deflect());
        assertEquals(new Vector2d(0, 2), vect6.deflect());
        assertEquals(new Vector2d(1, 0), vect7.deflect());
    }

    @Test
    void adjacentSpaces() {
        //given
        Vector2d vect = new Vector2d(2, 2);
        Vector2d vect2 = new Vector2d(0,0);
        Vector2d vect3 = new Vector2d(9,9);
        WorldMap map = new WorldMap(new Config(10, 10, true, 20, 4, 5, 7, 5, 1, 3, 2,2, 7, 10,30,4, 2, 10, 5, 5));
        //when
        HashSet<Vector2d> spaces = vect.adjacentSpaces(map);

        //then
        assertTrue(spaces.contains(new Vector2d(3, 2)));
        assertTrue(spaces.contains(new Vector2d(1, 2)));
        assertTrue(spaces.contains(new Vector2d(2, 3)));
        assertTrue(spaces.contains(new Vector2d(2, 1)));
        assertEquals(4, spaces.size());


        //when2 wychodzenie za mape
        HashSet<Vector2d> spaces2 = vect2.adjacentSpaces(map);
        HashSet<Vector2d> spaces3 = vect3.adjacentSpaces(map);

        //then2
        assertTrue(spaces2.contains(new Vector2d(1, 0)));
        assertTrue(spaces2.contains(new Vector2d(0, 1)));
        assertTrue(spaces2.contains(new Vector2d(9, 0)));
        assertTrue(spaces3.contains(new Vector2d(9, 8)));
        assertTrue(spaces3.contains(new Vector2d(8, 9)));
        assertTrue(spaces3.contains(new Vector2d(0, 9)));



    }
}