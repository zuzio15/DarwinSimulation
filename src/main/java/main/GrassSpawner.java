package main;

public class GrassSpawner {
    private final WorldMap map;
    private final int number;
    public GrassSpawner(WorldMap map, int number){
        this.map=map;
        this.number=number;
    }

    public void createGrass(){
        int jungleNumber=0;
        int stepNumber=0;
        for( int i=0;i<number;i++){ //losujemy ile trawy sie zrespi w jakim biomie
            if(Math.random()>0.8){ //spawn grass in steps
                jungleNumber++;
            }
            else{ //spawn grass in jungle
                stepNumber++;
            }
        }
        RandomPositionGenerator junglePositions =new RandomPositionGenerator(map,jungleNumber,true);
        for (Vector2d p :junglePositions.getGrassPositions()){
            map.registerElement(new Grass(p),p);
        }
        RandomPositionGenerator stepPositions =new RandomPositionGenerator(map,stepNumber,false);
        for (Vector2d p :stepPositions.getGrassPositions()){
            map.registerElement(new Grass(p),p);
        }


    }
}
