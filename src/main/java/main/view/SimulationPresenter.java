package main.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.Label;
import javafx.scene.control.Tab;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import main.Config;
import main.model.*;
import main.view.colors.ColorManager;
import main.view.colors.ColorKey;
import main.view.sprites.SpriteKit;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import static main.view.colors.ColorKey.GRAPH_LINE;


public class SimulationPresenter implements SimulationListener {
    @FXML public BorderPane borderPane;

    @FXML public Label day;
    //statystyki aktualne symulacji
    @FXML public Label animalCount;
    @FXML public Label plantCount;
    @FXML public Label emptySpacesCount;
    @FXML public Label popularGenotypes;
    @FXML public Label averageDaysLived;
    @FXML public Label averageChildrenCount;
    @FXML public Label averageEnergyLevel;

    @FXML public LineChart statFollowingChart;

    @FXML public Button pause;
    @FXML public Button lightMode;


    @FXML public Canvas mapGrid;
    //na razie nie potrzebne
    @FXML public Tab ogolne;
    @FXML public Tab sledzenie;
    @FXML public Tab opcje;
    @FXML public ColorPicker colorPickerGrid;
    @FXML public ColorPicker colorPickerDominatingGenome;
    @FXML public ColorPicker colorPickerFollowedAnimal;
    @FXML public ColorPicker colorPickerGraphColor;
    @FXML public ColorPicker colorPickerStepsColor;
    @FXML public ColorPicker colorPickerJungleColor;
    @FXML public VBox vboxAboveCanvas;
    @FXML public VBox canvasVBox;
    @FXML public Label trackedGenome;
    @FXML public Label trackedCurrGene;
    @FXML public Label trackedEnergy;
    @FXML public Label trackedPlantsEaten;
    @FXML public Label trackedChildren;
    @FXML public Label trackedDescendants;
    @FXML public Label trackedLifetime;
    @FXML public Label trackedDayDied;
    @FXML public Button buttonAbandonTrackedAnimal;
    @FXML public Button followPlants;
    @FXML public Button followAnimals;
    @FXML public Button followVacantSpaces;
    @FXML public Button followAvgEnergy;
    @FXML public Button followAvgLifespan;
    @FXML public Button followAvgChildren;
    public Button buttonGoToData;

    @FXML private void initialize() {
        mapGrid.widthProperty().bind(canvasVBox.widthProperty());
        mapGrid.heightProperty().bind(
                canvasVBox.heightProperty().subtract(vboxAboveCanvas.heightProperty())
        );
        colorManager = new ColorManager();
        colorManager.loadFromFile();
        setColorPickers();
        sprites = new SpriteKit();
        mapRenderer = new MapRenderer(sprites, colorManager);
        mapGrid.widthProperty().addListener((_, _, _) -> {
            if (map == null || simulation == null) return;
            var stats = simulation.getStatsSnapshot();
            if (stats.isEmpty()) return;
            mapRenderer.drawMap(mapGrid, map, followedAnimal, stats.getLast().popularGenes());
        });

        mapGrid.heightProperty().addListener((_, _, _) -> {
            if (map == null || simulation == null) return;
            var stats = simulation.getStatsSnapshot();
            if (stats.isEmpty()) return;
            mapRenderer.drawMap(mapGrid, map, followedAnimal, stats.getLast().popularGenes());
        });
        mapGrid.setOnMouseClicked(this::selectTrackedAnimal);

        Platform.runLater(this::updateGraphicsMode);
    }



    //przechowywyujemy to trch globalnie ale jest osobny simulationPresenter do kazdej symulacji wiec ok


    private WorldMap map;
    private Simulation simulation;
    private Thread simThread;
    private ColorManager colorManager;
    private Animal followedAnimal;
    private boolean followAnimal=false;
    private SpriteKit sprites;
    String graphType;
    private MapRenderer mapRenderer;

    boolean darkMode = false;
    int BORDER_OFFSET=1;

    int simulationDay=1;
    boolean drawingGraph = false;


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
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
            updateInfo(simulation.getStatsSnapshot().getLast());
            if (followedAnimal != null) updateFollowedAnimal();
            if (drawingGraph) drawGraph(graphType);
        });
    }

    @Override
    public void simulationConcluded() {

    }


    @FXML
    public void onStopAndStart(ActionEvent actionEvent) {
        if (simulation.isPaused()) {
            simulation.resume();
            pause.setText("⏸");
        } else {
            simulation.pause();
            pause.setText("▶");
            for (Animal a : simulation.getAnimals()) {
                IO.println(a.getGenome().getGenes());
            }
        }
    }

    @FXML
    private void updateInfo(StatsSnapshot statsSnapshot){



        animalCount.setText("Liczba wszystkich zwierzaków: " + statsSnapshot.animalNumber());
        plantCount.setText("Liczba wszystkich roślin: " + statsSnapshot.plantsNumber());
        emptySpacesCount.setText("Liczba wolnych pól: " + statsSnapshot.emptySpaces());
        popularGenotypes.setText("Najpopularniejsze genotypy: " + statsSnapshot.popularGenes());
        averageEnergyLevel.setText("Średnia energia zwierząt: "+ statsSnapshot.averageEnergy());
        averageDaysLived.setText("Średnia długośc życia: " + statsSnapshot.averageDaysLived());
        averageChildrenCount.setText("Średnia ilość dzieci: " + statsSnapshot.averageChildren());
        day.setText("Dzień: " + map.getDay());


    }

    @FXML
    private void handleGraphChange(ActionEvent event){
        ArrayList<Button> buttons = new ArrayList<>(List.of(followAnimals, followPlants, followAvgChildren, followAvgEnergy, followAvgLifespan, followVacantSpaces));
        for (Button button : buttons) {button.setDisable(false);}
        drawingGraph=true;
        Button button = (Button) event.getSource();
        button.setDisable(true);
        graphType =(String) button.getUserData();
        drawGraph(graphType);


    }
    @FXML
    private void drawGraph(String type){
        statFollowingChart.setAnimated(false);
        NumberAxis yAxis = (NumberAxis) statFollowingChart.getYAxis();
        NumberAxis xAxis = (NumberAxis) statFollowingChart.getXAxis();
        yAxis.setForceZeroInRange(false);
        xAxis.setForceZeroInRange(false);

        int startDay = Math.max(map.getDay() - map.getConfig().graphDays(), 1);
        int endDay = map.getDay();

        GraphManager manager = new GraphManager((Math.max(map.getDay() - map.getConfig().graphDays(), 1)),map.getDay(),simulation,type);
        statFollowingChart.getData().clear();

        xAxis.setAutoRanging(false);
        xAxis.setLowerBound(startDay);
        xAxis.setUpperBound(endDay);
        xAxis.setTickUnit(1);

        String hex = colorManager.getHex(ColorKey.GRAPH_LINE);
        statFollowingChart.setCreateSymbols(false);


        if (hex != null && !hex.isEmpty()) {
            Platform.runLater(() -> {
                for (Node node : statFollowingChart.lookupAll(".chart-series-line")) {
                    node.setStyle("-fx-stroke: " + hex + ";");
                }
            });
        }
        statFollowingChart.getData().add(manager.getSeries());
    }

    @FXML
    private void onChangeColor(){
        colorManager.setColor(ColorKey.DOMINANT_GENOME,colorPickerDominatingGenome.getValue());
        colorManager.setColor(ColorKey.SELECTION, colorPickerFollowedAnimal.getValue());
        colorManager.setColor(GRAPH_LINE, colorPickerGraphColor.getValue());
        colorManager.setColor(ColorKey.STEPS_SQUARE, colorPickerStepsColor.getValue());
        colorManager.setColor(ColorKey.JUNGLE_SQUARE, colorPickerJungleColor.getValue());
        colorManager.setColor(ColorKey.GRID_LINES, colorPickerGrid.getValue());

        colorManager.saveToFile();
        Platform.runLater(() -> {
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
        });
    }

    @FXML
    private  void setColorPickers(){
        colorPickerDominatingGenome.setValue(colorManager.getColor(ColorKey.DOMINANT_GENOME));
        colorPickerFollowedAnimal.setValue(colorManager.getColor(ColorKey.SELECTION));
        colorPickerGraphColor.setValue(colorManager.getColor(GRAPH_LINE));
        colorPickerStepsColor.setValue(colorManager.getColor(ColorKey.STEPS_SQUARE));
        colorPickerJungleColor.setValue(colorManager.getColor(ColorKey.JUNGLE_SQUARE));
        colorPickerGrid.setValue(colorManager.getColor(ColorKey.GRID_LINES));
    }

    private void selectTrackedAnimal(MouseEvent event) {
        if (!simulation.isPaused()) {
            return;
        }
        double clickX = event.getX();
        double clickY = event.getY();
        int mapWidth = map.getConfig().mapWidth();
        int mapHeight = map.getConfig().mapHeight();
        double canvasWidth = mapGrid.getWidth();
        double canvasHeight = mapGrid.getHeight();
        double cellSize = Math.min(canvasWidth / mapWidth, canvasHeight / mapHeight);
        double mapPixelWidth = cellSize * mapWidth;
        double mapPixelHeight = cellSize * mapHeight;
        double startingX = (canvasWidth - mapPixelWidth) / 2;
        double startingY = (canvasHeight - mapPixelHeight) / 2;

        if (
                clickX < startingX ||
                clickX > startingX + mapPixelWidth ||
                clickY < startingY ||
                clickY > startingY + mapPixelHeight
        ) {return;}

        int mapX = (int) ((clickX - startingX) / cellSize);
        int mapY = mapHeight - 1 - (int)((clickY - startingY) / cellSize);

        Vector2d mapPos = new Vector2d(mapX, mapY);
        if (!map.getAnimalSpaces().contains(mapPos)) {
            return;
        } else {
            followedAnimal = map.getStrongestAnimals(mapPos).getFirst();
            followAnimal = true;
            updateFollowedAnimal();
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
        }
    }

    private void updateFollowedAnimal() {
        Label[] animalLabels = {trackedChildren, trackedDescendants, trackedEnergy, trackedGenome, trackedPlantsEaten, trackedDayDied, trackedLifetime, trackedCurrGene};
        if (followedAnimal == null) {
            for (Label label : animalLabels) {
                label.setTextFill(Color.web("#c9c9c9"));
            }
            buttonAbandonTrackedAnimal.setDisable(true);
            return;
        }
        for (Label label : animalLabels) {
            label.setTextFill(colorManager.getDarkMode() ? Color.WHITE : Color.BLACK);
        }
        trackedGenome.setText("Genom: " + followedAnimal.getGenome().getGenes());
        trackedCurrGene.setText("Aktywny gen: " + followedAnimal.getGenome().getCurrGene());
        trackedEnergy.setText("Poziom energii: " + (followedAnimal.isDead() ? 0 : followedAnimal.getEnergy()));
        trackedPlantsEaten.setText("Zjedzonych roślin: " + followedAnimal.getPlantsEaten());
        trackedChildren.setText("Liczba dzieci: " + followedAnimal.getChildren());
        trackedDescendants.setText("Liczba potomków: " + followedAnimal.getDescendants());
        trackedLifetime.setText("Czas życia: " + followedAnimal.getDaysLived());
        trackedDayDied.setText("Dzień śmierci: " + (followedAnimal.isDead() ? followedAnimal.getDayOfDeath() : "---"));
        buttonAbandonTrackedAnimal.setDisable(false);

    }

    public void abandonFollowedAnimal(ActionEvent actionEvent) {
        followedAnimal = null;
        followAnimal = false;
        Platform.runLater(() -> {
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
            updateFollowedAnimal();
        });
    }

    @FXML
    private  void onChangeLightMode(){
        colorManager.setDarkMode(!colorManager.getDarkMode());
        updateGraphicsMode();
        Platform.runLater(() -> {
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
        });
    }

    private void updateGraphicsMode() {
        if(colorManager.getDarkMode()){
            borderPane.getScene().getStylesheets().clear();
            borderPane.getScene().getStylesheets().add("DarkMode.css");
        }
        else {
            borderPane.getScene().getStylesheets().clear();
            borderPane.getScene().getStylesheets().add("LightMode.css");
        }
        colorManager.saveToFile();
        colorManager.loadFromFile();
        setColorPickers();
    }

    public void goToDataFile(ActionEvent actionEvent) {
        try {
            Desktop.getDesktop().open(new File("data"));
        } catch (IOException e) {
            IO.println("[WARNING] Failed to find data directory");
        }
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
    public void _onStopAndStart(){
        simulationRunning=!simulationRunning;
        if(simulationRunning){
            pause.setText("⏸");
            forwardSimulation.setDisable(true);
            forwardByFrame.setDisable(true);
            rewindSimulation.setDisable(true);
            backwardByFrame.setDisable(true);

        }
        else {
            pause.setText("▶");
            forwardSimulation.setDisable(false);
            forwardByFrame.setDisable(false);
            rewindSimulation.setDisable(false);
            backwardByFrame.setDisable(false);
            //sledzenie zwierzaka
            if(simulationDay== map.getDay()){   //sledzenie zwierzaka tylko w teraźniejszości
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
                            followedAnimalInfo();

                        }
                    }

                });
            }


        }
    }

//    public void controlSimulation(Config config){
//        map = new WorldMap(config.mapHeight(), config.mapWidth(),config);
//        simulation = new Simulation(map,config);
//        borderPane.getScene().getStylesheets().clear();
//        borderPane.getScene().getStylesheets().add("LightMode.css");
        forwardSimulation.setDisable(true);
        forwardByFrame.setDisable(true);
        rewindSimulation.setDisable(true);
        backwardByFrame.setDisable(true);
//        new Thread(()->{
//            while(true){ //dodac wylaczanie programu po wylaczeniu okienka
//                if(simulationRunning){ //codziennie robimy run potem:
                    if(simulation.getAnimals().size()>0){
                        simulation.run();
                        simulationDay= map.getDay();
//
                    }
                    else {
                        updateInfo(simulation.getStatsSnapshot().get(simulationDay));
                        break;
                    }
//
//                    Platform.runLater(() -> {
                        drawSnapshot(simulation.getSnapshots().get(map.getDay()));
                        //drawMap(map);           //rysujemy mape
                        updateInfo(simulation.getStatsSnapshot().get(simulationDay)); //updatujemy statystyki
//                        if(followAnimal){
                            followedAnimalInfo();  //jak sledzimy zwierzaka to updatujemy jego staty
//                        }
//
//                    });
//
//                }
//                try{
//                    Thread.sleep(config.simTickLength());
//                } catch (InterruptedException e) {
//                    throw new RuntimeException(e);
//                }
//
//            }
//        }).start();
//
//    }



    @FXML
    private  void  followedAnimalInfo(){
        aStatGenome.setText("Genom:" + followedanimal.getGenome());
        aStatActiveGene.setText("Genom aktywny:" + followedanimal.getGenome().getCurrGene());
        aStatEnergy.setText("Energia:" +followedanimal.getEnergy());
        aStatPlantsEaten.setText("Zjedzone rośliny:" + followedanimal.getPlantsEaten());
        aStatChildrenCount.setText("Dzieci:" + followedanimal.getChildren() );
        aStatDescendantsCount.setText("Potomkowie:" + followedanimal.getDescendants());
        aStatDaysLived.setText("Przeżył:" + followedanimal.getDaysLived());

    }



    @FXML
    private  void  onBackwardsOneFrame(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(simulationDay-1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(simulationDay-1);
                drawSnapshot(snapshot);
                simulationDay--;
                updateInfo(simulation.getStatsSnapshot().get(simulationDay));
            }


        }
    }
    @FXML
    private  void  onForwardOneFrame(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(simulationDay+1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(simulationDay+1);
                drawSnapshot(snapshot);
                simulationDay++;
                updateInfo(simulation.getStatsSnapshot().get(simulationDay));
            }



        }
    }

    @FXML
    private void onForwardMaximum(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(map.getDay())){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(map.getDay());
                drawSnapshot(snapshot);
                simulationDay= map.getDay();
                updateInfo(simulation.getStatsSnapshot().get(simulationDay));
            }


        }
    }

    @FXML
    private  void  onBackwardsMaximum(){
        if(!simulationRunning){
            if(simulation.getSnapshots().containsKey(1)){
                SimulationSnapshot snapshot = simulation.getSnapshots().get(1);
                drawSnapshot(snapshot);
                simulationDay=1;
                updateInfo(simulation.getStatsSnapshot().get(simulationDay));
            }


        }
    }


*/
}
