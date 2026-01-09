package main;

import java.util.HashSet;

public class GrassSpawner {
    private final WorldMap map;
    private final int number;
    HashSet<Vector2d> vacantJungleSpaces;
    HashSet<Vector2d> vacantStepSpaces;
    public GrassSpawner(WorldMap map, int number){
        this.map=map;
        this.number=number;
        this.vacantJungleSpaces = map.getVacantJungleSpaces();
        this.vacantStepSpaces = map.getVacantStepSpaces();
    }

    public void createGrass(){
        int jungleNumber=0;
        int stepNumber=0;
        for( int i=0; i < number; i++){ //losujemy ile trawy sie zrespi w jakim biomie
            if(Math.random()>0.8){ //spawn grass in steps
                // rejestruj trawę na losowej pozycji w stepie
            }
            else{ //spawn grass in jungle
                // rejestruj trawę na losowej pozycji w dżungli
            }
        }

//        RandomPositionGenerator stepPositions =new RandomPositionGenerator(map,stepNumber,false);
//        for (Vector2d p :stepPositions.getGrassPositions()){
//            map.registerElement(new Grass(p),p);
//        }


    }
}
