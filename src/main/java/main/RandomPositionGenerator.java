package main;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Random;

public class RandomPositionGenerator {
    private final WorldMap map;
    private int number;
    private final ArrayList<Vector2d> positions =new ArrayList<>();
    private final Random random = new Random();
    //to jest tylko generator pozycji do trawy, zwierzeta poczatkowe latwiej bedzie osobno
    public RandomPositionGenerator(WorldMap map,int number,boolean isJungle){
        this.map=map;
        this.number=number;
        if(isJungle) {
            for (int x = 0; x < map.getBoundary().upperRight().getX(); x++) {
                for (int y = map.getJungle().lowerLeft().getY(); y < map.getJungle().upperRight().getY(); y++) {
                    if (map.getGrassAt(new Vector2d(x, y)) == null) {
                        positions.add(new Vector2d(x, y));
                    }
                }
            }
        }
        else {
            for (int x = 0; x < map.getBoundary().upperRight().getX(); x++) {
                for (int y = 0; y < map.getJungle().lowerLeft().getY(); y++) { //dolne stepy
                    if (map.getGrassAt(new Vector2d(x, y)) == null) {
                        positions.add(new Vector2d(x, y));
                    }
                }
                for (int y = map.getJungle().upperRight().getY(); y < map.getBoundary().upperRight().getY(); y++) { //górne stepy
                    if (map.getGrassAt(new Vector2d(x, y)) == null) {
                        positions.add(new Vector2d(x, y));
                    }
                }

            }
        }
    }

    public ArrayList<Vector2d> getGrassPositions(){
        int grassCount=0;
        if (number> positions.size()){
            number= positions.size(); //jesli jest za duzo trway to zmniejszamy tak żeby zrespic tyklko tyle ile jest miejsca ale nie wiem czy tak  mozna zrobic
        }
        while(grassCount<number){
            int index = grassCount + random.nextInt(positions.size() - grassCount);
            Collections.swap(positions, grassCount, index);;
            grassCount++;

        }
        return new ArrayList<>(positions.subList(0,number));
    }

}
