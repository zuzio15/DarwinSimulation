package main.view;

import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import main.Config;
import main.model.*;
import java.util.*;


public class SimulationPresenter {
    @FXML public BorderPane borderPane;

    @FXML public Label infoLabel;
    //statystyki aktualne symulacji
    @FXML public Label day;
    @FXML public Label animalCount;
    @FXML public Label plantCount;
    @FXML public Label emptySpacesCount;
    @FXML public Label popularGenotypes;
    @FXML public Label averageEnergyLevel;
    @FXML public Label averageDaysLived;
    @FXML public Label averageChildrenCount;
    @FXML public Label aStatGenome;
    @FXML public Label aStatActiveGene;
    @FXML public Label aStatEnergy;
    @FXML public Label aStatPlantsEaten;
    @FXML public Label aStatChildrenCount;
    @FXML public Label aStatDescendantsCount;
    @FXML public Label aStatDaysLived;

    @FXML public Button pause;
    @FXML public  Button lightMode;


    @FXML public Canvas mapGrid;
    //na razie nie potrzebne
    @FXML public Tab ogolne;
    @FXML public Tab sledzenie;
    @FXML public Tab opcje;

    //przechowywyujemy to trch globalnie ale jest osobny simulationPresenter do kazdej symulacji wiec ok
    WorldMap map;
    Simulation simulation;
    int CELL_SIZE;
    Animal followedanimal;
    boolean followAnimal=false;

    boolean simulationRunning=true;
    boolean darkMode = false;
    int BORDER_OFFSET=1;

    int simulationDay=0;



    @FXML
    private void clearMap(WorldMap map, GraphicsContext graphics,int CELL_SIZE) {
        Config config = map.getConfig();
        graphics.setFill(Color.web("#b38704"));
        graphics.fillRect(0, 0, mapGrid.getWidth(), mapGrid.getHeight()); //stepy
        graphics.setFill(Color.web("#3eed3b"));

        //jungla jest troche przesunieta probowalam co wymyslilam wroce do tego pozniej
        graphics.fillRect(0,        ((config.mapHeight() -map.getJungle().upperRight().getY()-1)*mapGrid.getHeight()+
                                            ((config.mapHeight() -map.getJungle().upperRight().getY())*graphics.getLineWidth()))/ config.mapHeight(),
                mapGrid.getWidth(),     ((map.getJungle().upperRight().getY()-map.getJungle().lowerLeft().getY()+1)*mapGrid.getHeight()+
                                        (map.getJungle().upperRight().getY()-map.getJungle().lowerLeft().getY()+1) *graphics.getLineWidth())/ config.mapHeight());

        //komorki
        //na razie skaluje sie tak zeby to wszystko sie zmiescilo ale sa dodatkowe komorki
        for (int x = 0; x < mapGrid.getWidth() + 1; x += CELL_SIZE) {
            graphics.strokeLine(x + BORDER_OFFSET, 0, x + BORDER_OFFSET, mapGrid.getHeight());
        }
        for (int y = 0; y < mapGrid.getHeight() + 1; y += CELL_SIZE) {
            graphics.strokeLine(0,y + BORDER_OFFSET  ,mapGrid.getWidth() ,y + BORDER_OFFSET );
        }
    }

    //rysowanie mapy (codziennie)
    private void drawMap(WorldMap map){
        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        Config config = map.getConfig();
        int CELL_WIDTH= (int)mapGrid.getWidth()/config.mapWidth();
        int CELL_HEIGHT= (int)mapGrid.getHeight()/config.mapHeight();
        CELL_SIZE=Math.min(CELL_HEIGHT,CELL_WIDTH);
        graphics.setFill(Color.web("#000000"));
        clearMap(map,graphics,CELL_SIZE);


        //dla kazdej pozycji na mapie obliczamy jaka ma komorke w UI i jak cos mamy respic to respimy
        for(int x=0; x< config.mapWidth();x++){
            for(int y=0; y< config.mapHeight();y++){
                Vector2d position = new Vector2d(x,y);
                int posX = (CELL_SIZE/2) + x*CELL_SIZE;
                int posY = (CELL_SIZE/2) +(config.mapHeight()-1-y)*CELL_SIZE;

                if (!map.getAnimalsAt(position).isEmpty()){
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText(map.getStrongestAnimals(position).getFirst().toString(),posX,posY);
                    if(map.getStrongestAnimals(position).getFirst().getEnergy()>config.startEnergy()){ //takie proste wizualizowanie energii na razie
                        graphics.setFill(Color.web("#47ff33"));
                    }
                    else{
                        graphics.setFill(Color.web("#e81607"));
                    }
                    graphics.fillRect(posX-CELL_SIZE/4,posY,CELL_SIZE/2,CELL_SIZE/10);
                } else if (map.getFireAt(position)!=null) {
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText(map.getFireAt(position).toString(),posX,posY);
                } else if (map.getGrassAt(position)!=null) {
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText(map.getGrassAt(position).toString(),posX,posY);

                }
            }
        }

    }


    @FXML
    private void drawSnapshot(SimulationSnapshot snapshot){
        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        Config config = map.getConfig();
        int CELL_WIDTH= (int)mapGrid.getWidth()/config.mapWidth();
        int CELL_HEIGHT= (int)mapGrid.getHeight()/config.mapHeight();
        CELL_SIZE=Math.min(CELL_HEIGHT,CELL_WIDTH);
        graphics.setFill(Color.web("#000000"));
        clearMap(map,graphics,CELL_SIZE);


        for(int x=0; x< config.mapWidth();x++){
            for(int y=0; y< config.mapHeight();y++){
                Vector2d position = new Vector2d(x,y);
                int posX = (CELL_SIZE/2) + x*CELL_SIZE;
                int posY = (CELL_SIZE/2) +(config.mapHeight()-1-y)*CELL_SIZE;


                if (snapshot.strongestAnimals().containsKey(position)){
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText(snapshot.strongestAnimals().get(position).toString(),posX,posY);
                    if(snapshot.strongestAnimals().get(position).getEnergy()>config.startEnergy()){
                        graphics.setFill(Color.web("#47ff33"));
                    }
                    else{
                        graphics.setFill(Color.web("#e81607"));
                    }
                    graphics.fillRect(posX-CELL_SIZE/4,posY,CELL_SIZE/2,CELL_SIZE/10);



                } else if (snapshot.fires().contains(position)) {
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText("&&",posX,posY);         //tymczasowo

                } else if (snapshot.grasses().contains(position)) {
                    graphics.setFill(Color.web("#000000"));
                    graphics.fillText("**",posX,posY);           //tymczasowo


                }
            }
        }


    }
    //po kliknienciu pauzy
    public void onStopAndStart(){
        simulationRunning=!simulationRunning;
        if(simulationRunning){
            pause.setText("⏸");
        }
        else {
            pause.setText("▶");
            //sledzenie zwierzaka (dane sie pokaza po odpaleniu pomownie symulacji)
            mapGrid.setOnMouseClicked(new EventHandler<MouseEvent>() {
                        @Override
                        public void handle(MouseEvent t) {
                            int posX = (int)(t.getX()/CELL_SIZE);  //wyliczanie w jaka komorke kliknelismy
                            int posY = (int)((mapGrid.getHeight()-t.getY())/CELL_SIZE);
                            //IO.println("klikniente" + new Vector2d(posX,posY));


                            if(!map.getAnimalsAt(new Vector2d(posX,posY)).isEmpty()){ //sledzimy tylko najsilniejsze na tym polu
                                followedanimal= map.getStrongestAnimals(new Vector2d(posX,posY)).getFirst();
                                //IO.println("sledzone zwierze na" + followedanimal.getPosition());
                                followAnimal=true;
                                followedAnimalInfo(simulation,map);

                            }
                        }

                    });

        }
    }

    public void controlSimulation(Config config){
        map = new WorldMap(config.mapHeight(), config.mapWidth(),config);
        simulation = new Simulation(map,config);
        borderPane.getScene().getStylesheets().clear();
        borderPane.getScene().getStylesheets().add("LightMode.css");
        new Thread(()->{
            while(true){ //dodac wylaczanie programu po wylaczeniu okienka
                if(simulationRunning){ //codziennie robimy run potem:
                    if(simulation.getAnimals().size()>0){
                        simulation.run();
                        simulationDay= map.getDay();
                    }
                    else {
                        updateInfo(simulation,map,config);
                        break;
                    }



                    Platform.runLater(() -> {
                        drawMap(map);              //rysujemy mape
                        updateInfo(simulation,map,config); //updatujemy statystyki
                        if(followAnimal){
                            followedAnimalInfo(simulation,map);  //jak sledzimy zwierzaka to updatujemy jego staty
                        }

                    });

                }
                try{
                    Thread.sleep(config.simTickLength());
                } catch (InterruptedException e) {
                    throw new RuntimeException(e);
                }

            }
        }).start();

    }

    //statystyki symulacji
    @FXML
    private void updateInfo(Simulation simulation, WorldMap map, Config config){
        int energy=0; for(Animal a : simulation.getAnimals()){energy+=a.getEnergy();} energy=energy/(simulation.getAnimals().size()>0 ? simulation.getAnimals().size() : 99999999 ); //tymczasowo zeby nie bylo dzielenia przez 0
        int emptyspaces=0;
        for(int i=0;i< config.mapHeight();i++){
            for(int j=0;j<config.mapWidth();j++){
                Vector2d position = new Vector2d(j,i);
                if(map.getFireAt(position) ==null && map.getGrassAt(position)==null && map.getAnimalsAt(position).isEmpty()){
                    emptyspaces++;
                }
            }
        }

        HashMap<Genome,Integer> popularGenotype = new HashMap<>();
        for(Animal a : simulation.getAnimals()){
            if(popularGenotype.containsKey(a.getGenome())){
                int value= popularGenotype.get(a.getGenome())+1;
                popularGenotype.put(a.getGenome(),value);
            }
            else{
                popularGenotype.put(a.getGenome(),1);
            }
        }
        Genome top1;
        if(!popularGenotype.isEmpty()){
             top1 =Collections.max(popularGenotype.entrySet(), Map.Entry.comparingByValue()).getKey();

        }
        else {
            top1 = new Genome(1,new ArrayList<>(List.of(0)),0); //zrobione zeby nie bylo errorow,poprawic
        }


        int avgchildren=0; for(Animal a : simulation.getAnimals()){avgchildren+=a.getChildren();} avgchildren=avgchildren/(simulation.getAnimals().size()>0 ? simulation.getAnimals().size() : 99999999 ); //jakos malo wychodzi




        animalCount.setText("Liczba wszystkich zwierzaków" + simulation.getAnimals().size());
        plantCount.setText("Liczba wszystkich roślin" + (config.mapWidth()*config.mapHeight()-(map.getVacantStepSpaces().size()+map.getVacantJungleSpaces().size())) );
        emptySpacesCount.setText("Liczba wolnych pól" + emptyspaces);
        popularGenotypes.setText("Najpopularniejsze genotypy" + top1); //na razie jest tylko 1 najpopularniejszy
        averageEnergyLevel.setText("Średnia energia zwierząt"+ energy);
        averageDaysLived.setText("Średnia długośc życia");
        averageChildrenCount.setText("Średnia ilość dzieci" + avgchildren);
        day.setText("Dzień: " + simulationDay);


    }

    @FXML
    private  void  followedAnimalInfo(Simulation simulation, WorldMap map){ //jeszcze trzeba poprawic ale basic dziala gen powyzej 7?????????
        aStatGenome.setText("Genom:" + followedanimal.getGenome());
        aStatActiveGene.setText("Genom aktywny:" + followedanimal.getGenome().getCurrGene());
        aStatEnergy.setText("Energia:" +followedanimal.getEnergy());
        aStatPlantsEaten.setText("Zjedzone rośliny:" + followedanimal.getPlantsEaten());
        aStatChildrenCount.setText("Dzieci:" + followedanimal.getChildren() );
        aStatDescendantsCount.setText("Potomkowie:" + followedanimal.getDescendants());
        aStatDaysLived.setText("Przeżył:" + followedanimal.getDaysLived());

    }

    @FXML
    private  void onChangeLightMode(){
            darkMode=!darkMode;
            if(darkMode){
                lightMode.setText("☀");  //znalezc ladniejsze slonce
                borderPane.getScene().getStylesheets().clear();
                borderPane.getScene().getStylesheets().add("DarkMode.css");
            }
            else {
                lightMode.setText("☀");
                borderPane.getScene().getStylesheets().clear();
                borderPane.getScene().getStylesheets().add("LightMode.css");
            }
    }

    @FXML
    private  void  onBackwardsOneFrame(){    //dziala przy 2 kliknienciu? poprawic
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(simulationDay-1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(simulationDay-1);
                drawSnapshot(snapshot);
                IO.println("narysowalem do tylu");
                simulationDay--;
            }


        }
    }
    @FXML
    private  void  onForwardOneFrame(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(simulationDay+1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(simulationDay+1);
                drawSnapshot(snapshot);
                IO.println("narysowalem do przodu");
                simulationDay++;
            }


        }
    }

    @FXML
    private void onForwardMaximum(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(map.getDay()-1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(map.getDay()-1);
                drawSnapshot(snapshot);
                IO.println("narysowalem maks do przodu");
                simulationDay=0;
            }

        }
    }

    @FXML
    private  void  onBackwardsMaximum(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(0)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(0);
                drawSnapshot(snapshot);
                IO.println("narysowalem maks do tylu");
                simulationDay=0;
            }


        }
    }



}
