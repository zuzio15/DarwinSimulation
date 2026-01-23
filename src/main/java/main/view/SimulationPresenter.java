package main.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import main.Config;
import main.model.*;
import main.view.colors.ColorConfig;
import main.view.colors.ColorKey;


public class SimulationPresenter implements SimulationListener {
    @FXML public BorderPane borderPane;

    @FXML public Label infoLabel;
    //statystyki aktualne symulacji
    @FXML public Label statLivingAnimals;
    @FXML public Label statPlants;
    @FXML public Label statVacantSpaces;
    @FXML public Label statTopGenome;
    @FXML public Label statAvgLifespan;
    @FXML public Label statAvgChildren;

    @FXML public Button pause;
    @FXML public Button lightMode;


    @FXML public Canvas mapGrid;
    @FXML public Tab ogolne;
    @FXML public Tab sledzenie;
    @FXML public Tab opcje;
    @FXML public ColorPicker colorPickerGrid;
    @FXML public VBox vboxAboveCanvas;
    @FXML public VBox canvasVBox;

    @FXML private void initialize() {
        colorConfig = new ColorConfig();
        mapGrid.widthProperty().bind(canvasVBox.widthProperty());
        mapGrid.heightProperty().bind(
                canvasVBox.heightProperty().subtract(vboxAboveCanvas.heightProperty())
        );

        mapGrid.widthProperty().addListener((_, _, _) -> drawMap(map));
        mapGrid.heightProperty().addListener((o, ov, nv) -> drawMap(map));
    }

    //przechowywyujemy to trch globalnie ale jest osobny simulationPresenter do kazdej symulacji wiec ok

    private WorldMap map;
    private Simulation simulation;
    private Thread simThread;
    private ColorConfig colorConfig;
    private Animal followedanimal;
    private boolean followAnimal=false;

    boolean darkMode = false;
    int BORDER_OFFSET=1;

    public void beginSimulation(Config config) {
        this.map = new WorldMap(config);
        this.simulation = new Simulation(map);
        this.simulation.registerListener(this);
        simulation.start();

        this.simThread = new Thread(simulation);
        simThread.start();

    }

    public void killSimulation() {
        simulation.kill();
        simThread.interrupt();
        try {
            simThread.join();
        } catch (InterruptedException e) {
            //ignored
        }
    }

    @Override
    public void notifyListener() {
        Platform.runLater(() -> {
            drawMap(this.map);
            updateInfo();
        });
    }

    @Override
    public void simulationConcluded() {

    }

    public void onChangeLightMode(ActionEvent actionEvent) {
    }

    public void onStopAndStart(ActionEvent actionEvent) {
    }

    @FXML
    private void drawMap(WorldMap map) {
        if (map == null) {return;}

        int mapW = map.getConfig().mapWidth();
        int mapH = map.getConfig().mapHeight();

        double canvasWidth = mapGrid.getWidth();
        double canvasHeight = mapGrid.getHeight();

        double cellSize = Math.min(canvasWidth / mapW, canvasHeight / mapH);
        double mapPixelWidth = cellSize * mapW;
        double mapPixelHeight = cellSize * mapH;

        double startingX = (canvasWidth - mapPixelWidth) / 2;
        double startingY = (canvasHeight - mapPixelHeight) / 2;

        GraphicsContext graphics = mapGrid.getGraphicsContext2D();
        graphics.clearRect(0, 0, mapGrid.getWidth(), mapGrid.getHeight());

        graphics.setFill(Color.web(colorConfig.getHex(ColorKey.STEPS_SQUARE)));
        graphics.fillRect(startingX, startingY, mapPixelWidth, mapPixelHeight);

        graphics.setFill(Color.web(colorConfig.getHex(ColorKey.JUNGLE_SQUARE)));
        graphics.fillRect(
                startingX,
                startingY + map.getJungle().lowerLeft().getY() * cellSize,
                mapPixelWidth,
                (map.getJungle().upperRight().getY() - map.getJungle().lowerLeft().getY() + 1) * cellSize
        );

        graphics.setFill(Color.web(colorConfig.getHex(ColorKey.GRID_LINES)));
        for (double x = 0; x <= mapPixelWidth + 1; x += cellSize) {
            graphics.fillRect(startingX + x, startingY, 1, mapPixelHeight);
        }
        for (double y = 0; y <= mapPixelHeight + 1; y += cellSize) {
            graphics.fillRect(startingX, startingY + y, mapPixelWidth, 1);
        }
    }

    private void updateInfo() {

    }


    /*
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
                    simulation.run();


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
        int energy=0; for(Animal a : simulation.getAnimals()){energy+=a.getEnergy();} energy=energy/simulation.getAnimals().size();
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

        Genome top1 =Collections.max(popularGenotype.entrySet(), Map.Entry.comparingByValue()).getKey();


        int avgchildren=0; for(Animal a : simulation.getAnimals()){avgchildren+=a.getChildren();} avgchildren=avgchildren/simulation.getAnimals().size(); //jakos malo wychodzi




        animalCount.setText("Liczba wszystkich zwierzaków" + simulation.getAnimals().size());
        plantCount.setText("Liczba wszystkich roślin" + (config.mapWidth()*config.mapHeight()-(map.getVacantStepSpaces().size()+map.getVacantJungleSpaces().size())) );
        emptySpacesCount.setText("Liczba wolnych pól" + emptyspaces);
        popularGenotypes.setText("Najpopularniejsze genotypy" + top1); //na razie jest tylko 1 najpopularniejszy
        averageEnergyLevel.setText("Średnia energia zwierząt"+ energy);
        averageDaysLived.setText("Średnia długośc życia");
        averageChildrenCount.setText("Średnia ilość dzieci" + avgchildren);


    }

    @FXML
    private  void  followedAnimalInfo(Simulation simulation, WorldMap map){ //jeszcze trzeba poprawic ale basic dziala gen powyzej 7?????????
        aStatGenome.setText("Genom" + followedanimal.getGenome());
        aStatActiveGene.setText("Genom aktywny:" + followedanimal.getGenome().getCurrGene());
        aStatEnergy.setText("Energia" +followedanimal.getEnergy());
        aStatPlantsEaten.setText("Zjedzone rośliny" + followedanimal.getPlantsEaten());
        aStatChildrenCount.setText("Dzieci" + followedanimal.getChildren() );
        aStatDescendantsCount.setText("Potomkowie" + followedanimal.getDescendants());
        aStatDaysLived.setText("Przeżył:" + followedanimal.getDaysLived());

    }

    @FXML
    private  void onChangeLightMode(){
            darkMode=!darkMode;
            if(darkMode){
                lightMode.setText("☼");
                borderPane.getScene().getStylesheets().clear();
                borderPane.getScene().getStylesheets().add("DarkMode.css");
            }
            else {
                lightMode.setText("☀");
                borderPane.getScene().getStylesheets().clear();
                borderPane.getScene().getStylesheets().add("LightMode.css");
            }
    }
*/


}
