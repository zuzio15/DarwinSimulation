package main;

import static org.junit.jupiter.api.Assertions.*;

import main.model.MapDirection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

class MapDirectionTest {

    @Test
    void directionToStringConversion() {
        //given
        MapDirection[] directions = {
                MapDirection.N,
                MapDirection.NE,
                MapDirection.E,
                MapDirection.SE,
                MapDirection.S,
                MapDirection.SW,
                MapDirection.W,
                MapDirection.NW};

        //when
        var results = new String[directions.length];
        for (int i = 0; i < directions.length; i++) {
            results[i] = directions[i].toString();
        }

        //then
        assertEquals("N", results[0]);
        assertEquals("NE", results[1]);
        assertEquals("E", results[2]);
        assertEquals("SE", results[3]);
        assertEquals("S", results[4]);
        assertEquals("SW", results[5]);
        assertEquals("W", results[6]);
        assertEquals("NW", results[7]);

    }

    @Test
    void directionToNumber() {
        //given
        MapDirection[] directions = {
                MapDirection.N,
                MapDirection.NE,
                MapDirection.E,
                MapDirection.SE,
                MapDirection.S,
                MapDirection.SW,
                MapDirection.W,
                MapDirection.NW};

        //when
        var results = new int[directions.length];
        for (int i = 0; i < directions.length; i++) {
            results[i] = directions[i].toNumber();
        }

        //then
        for (int i = 0; i < results.length; i++) {
            assertEquals(i, results[i]);
        }

    }

    @Test
    void numberToDirection() {
        //given
        ArrayList<MapDirection> result = new ArrayList<>();

        //when
        for (int i = 0; i < 8; i++) {
            result.add(MapDirection.fromNumber(i));
        }

        assertEquals(MapDirection.N, result.get(0));
        assertEquals(MapDirection.NE, result.get(1));
        assertEquals(MapDirection.E, result.get(2));
        assertEquals(MapDirection.SE, result.get(3));
        assertEquals(MapDirection.S, result.get(4));
        assertEquals(MapDirection.SW, result.get(5));
        assertEquals(MapDirection.W, result.get(6));
        assertEquals(MapDirection.NW, result.get(7));

    }

    // jest jakiś powód, dla którego nie mieliśmy pisać dalej metody sprwadzającej konwersję na wektor? Czy jest ona po prostu zbędna?

}