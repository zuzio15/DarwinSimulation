package main.model;

import java.util.HashSet;
import java.util.concurrent.ThreadLocalRandom;

public class GrassSpawner {
    private final WorldMap map;
    private final int number;
    public GrassSpawner(WorldMap map, int number){
        this.map=map;
        this.number=number;
    }

    public void createGrass(){
        for( int i=0; i < number; i++) { //losujemy ile trawy sie zrespi w jakim biomie
            if (Math.random() < 0.8 && !map.getVacantJungleSpaces().isEmpty()) { //spawn grass in jungle
                Vector2d position = choice(map.getVacantJungleSpaces());
                map.registerElement(new Grass(position), position);
            } else { //spawn grass in steps
                if (map.getVacantStepSpaces().isEmpty()) {
                    if(map.getVacantJungleSpaces().isEmpty()){
                        break;
                    }
                    else{  //jak stepy pełne to może się jungla nie wylosować wiec:
                        Vector2d position = choice(map.getVacantJungleSpaces());
                        map.registerElement(new Grass(position), position);

                    }

                } else {
                    Vector2d position = choice(map.getVacantStepSpaces());
                    map.registerElement(new Grass(position), position);
                }
            }
        }


    }
    private Vector2d choice(HashSet<Vector2d> set) {
        int index = ThreadLocalRandom.current().nextInt(set.size());
        return set.stream().skip(index).findFirst().orElse(null);
    }
}
