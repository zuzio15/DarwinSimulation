package main.view;

import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.canvas.Canvas;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.control.*;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import main.Simulation;
import main.config.Config;
import main.model.*;
import main.view.charts.ChartManager;
import main.view.charts.ChartType;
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
    @FXML public Label animalCount;
    @FXML public Label plantCount;
    @FXML public Label emptySpacesCount;
    @FXML public Label popularGenotypes;
    @FXML public Label averageDaysLived;
    @FXML public Label averageChildrenCount;
    @FXML public Label averageEnergyLevel;

    @FXML public LineChart<Number, Number> statFollowingChart;

    @FXML public Button pause;
    @FXML public Button lightMode;


    @FXML public Canvas mapGrid;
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
    @FXML public Tooltip genomeTooltip;
    public Button buttonGoToData;

    @FXML private void initialize() {
        mapGrid.widthProperty().bind(canvasVBox.widthProperty()); // adjustment of canvas to avaible space
        mapGrid.heightProperty().bind(
                canvasVBox.heightProperty().subtract(vboxAboveCanvas.heightProperty())
        );
        colorManager = new ColorManager(); // user's color config loaded from file
        colorManager.loadFromFile();
        setColorPickers();

        SpriteKit sprites = new SpriteKit(); // sprite stamper loading
        mapRenderer = new MapRenderer(sprites, colorManager); // responsible for drawing images
        mapGrid.widthProperty().addListener((_, _, _) -> { // listener responsible for resizing in X axis
            if (map == null || simulation == null) return;
            var stats = simulation.getStatsSnapshot();
            if (stats.isEmpty()) return;
            mapRenderer.drawMap(mapGrid, map, followedAnimal, stats.getLast().popularGenes());
        });

        mapGrid.heightProperty().addListener((_, _, _) -> { // listener responsible for resizing in Y axis
            if (map == null || simulation == null) return;
            var stats = simulation.getStatsSnapshot();
            if (stats.isEmpty()) return;
            mapRenderer.drawMap(mapGrid, map, followedAnimal, stats.getLast().popularGenes());
        });

        //animal tracking starter
        mapGrid.setOnMouseClicked(this::selectTrackedAnimal);

        //ensures that UI is adjusted AFTER loading the settings
        Platform.runLater(this::updateGraphicsMode);
    }




    private WorldMap map;
    private Simulation simulation;
    private Thread simThread;
    private ColorManager colorManager;
    private Animal followedAnimal;
    private ChartType graphType;
    private MapRenderer mapRenderer;


    boolean drawingGraph = false;

    /**
     * Creates the simulation with desired configuration. Initiates the simulation object and then runs its thread.
     * @param config configuration object
     */
    public void beginSimulation(Config config) {
        this.map = new WorldMap(config);
        this.simulation = new Simulation(map);
        this.simulation.registerListener(this);
        simulation.start();

        this.simThread = new Thread(simulation);
        simThread.start();

    }

    /**
     * Ends the simulation. This is called upon closing the Simulation window.
     */
    public void killSimulation() {
        simulation.kill();
        simThread.interrupt();
        try {
            simThread.join();
        } catch (InterruptedException e) {
            //ignored
        }
    }

    /**
     * Updates necessary info upon simulation state shift.
     */
    @Override
    public void notifyListener() {
        Platform.runLater(() -> {
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
            updateInfo(simulation.getStatsSnapshot().getLast());
            if (followedAnimal != null) updateFollowedAnimal();
            if (drawingGraph) drawGraph(graphType);
        });
    }

    /**
     * Update UI upon simulation conclusion
     */
    @Override
    public void simulationConcluded() {
        Platform.runLater(() -> {
            if (!simulation.isPaused()) {
                onStopAndStart();
            }
            pause.setDisable(true);
            day.setText("Dzień: " + map.getDay() + " - koniec!");
        });
    }

    /**
     * Pauses or resumes the simulation.
     */
    @FXML
    public void onStopAndStart() {
        if (simulation.isPaused()) {
            simulation.resume();
            pause.setText("⏸");
        } else {
            simulation.pause();
            pause.setText("▶");

        }
    }

    /**
     * Updates daily general statistics
     * @param statsSnapshot statistics for given day
     */
    @FXML
    private void updateInfo(StatsSnapshot statsSnapshot){
        animalCount.setText("Liczba wszystkich zwierzaków: " + statsSnapshot.animalNumber());
        plantCount.setText("Liczba wszystkich roślin: " + statsSnapshot.plantsNumber());
        emptySpacesCount.setText("Liczba wolnych pól: " + statsSnapshot.emptySpaces());
        popularGenotypes.setText("Najpopularniejsze genotypy: " + (!statsSnapshot.popularGenes().isEmpty() ?statsSnapshot.popularGenes():"brak"));
        genomeTooltip.setText(statsSnapshot.popularGenes().toString());
        averageEnergyLevel.setText("Średnia energia zwierząt: "+ statsSnapshot.averageEnergy());
        averageDaysLived.setText("Średnia długośc życia: " + statsSnapshot.averageDaysLived());
        averageChildrenCount.setText("Średnia ilość dzieci: " + statsSnapshot.averageChildren());
        day.setText("Dzień: " + map.getDay());
    }

    /**
     * Updates which value should be displayed on the chart
     * @param event used to determine button clicked
     */
    @FXML
    private void handleGraphChange(ActionEvent event){
        ArrayList<Button> buttons = new ArrayList<>(List.of(followAnimals, followPlants, followAvgChildren, followAvgEnergy, followAvgLifespan, followVacantSpaces));
        for (Button button : buttons) {button.setDisable(false);}
        drawingGraph=true;
        Button button = (Button) event.getSource();
        button.setDisable(true);
        graphType = ChartType.fromString((String) button.getUserData());
        drawGraph(graphType);
    }

    /**
     * Draws graph based on given type
     * @param type type of chart
     */
    @FXML
    private void drawGraph(ChartType type){
        statFollowingChart.setAnimated(false);
        NumberAxis yAxis = (NumberAxis) statFollowingChart.getYAxis(); // axis download + disabling zero to allow chart sliding
        NumberAxis xAxis = (NumberAxis) statFollowingChart.getXAxis();
        yAxis.setForceZeroInRange(false);
        xAxis.setForceZeroInRange(false);

        int startDay = Math.max(map.getDay() - map.getConfig().chartDays(), 1); // range of days to display on chart
        int endDay = map.getDay();

        // data series generation
        ChartManager manager = new ChartManager((Math.max(map.getDay() - map.getConfig().chartDays(), 1)),map.getDay(),simulation,type);
        statFollowingChart.getData().clear();

        xAxis.setAutoRanging(false); // setting the day range on the chart
        xAxis.setLowerBound(startDay);
        xAxis.setUpperBound(endDay);
        xAxis.setTickUnit(1);

        String hex = colorManager.getHex(ColorKey.GRAPH_LINE); // color setting and disabling nodes
        statFollowingChart.setCreateSymbols(false);

        // applying line colors after loading the chart elements
        if (hex != null && !hex.isEmpty()) {
            Platform.runLater(() -> {
                for (Node node : statFollowingChart.lookupAll(".chart-series-line")) {
                    node.setStyle("-fx-stroke: " + hex + ";");
                }
            });
        }
        statFollowingChart.getData().add(manager.getSeries()); // data insertion
    }

    /**
     * Called upon color picker changing. Settings are saved to file and updated in the UI.
     */
    @FXML
    private void onChangeColor(){
        colorManager.setColor(ColorKey.DOMINANT_GENOME,colorPickerDominatingGenome.getValue());
        colorManager.setColor(ColorKey.SELECTION, colorPickerFollowedAnimal.getValue());
        colorManager.setColor(GRAPH_LINE, colorPickerGraphColor.getValue());
        colorManager.setColor(ColorKey.STEPS_SQUARE, colorPickerStepsColor.getValue());
        colorManager.setColor(ColorKey.JUNGLE_SQUARE, colorPickerJungleColor.getValue());
        colorManager.setColor(ColorKey.GRID_LINES, colorPickerGrid.getValue());

        colorManager.saveToFile();
        Platform.runLater(() -> mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes()));
    }

    /**
     * Adjusts the color pickers if settings are updated in other ways - at the simulation start or when color theme is changed.
     */
    @FXML
    private void setColorPickers(){
        colorPickerDominatingGenome.setValue(colorManager.getColor(ColorKey.DOMINANT_GENOME));
        colorPickerFollowedAnimal.setValue(colorManager.getColor(ColorKey.SELECTION));
        colorPickerGraphColor.setValue(colorManager.getColor(GRAPH_LINE));
        colorPickerStepsColor.setValue(colorManager.getColor(ColorKey.STEPS_SQUARE));
        colorPickerJungleColor.setValue(colorManager.getColor(ColorKey.JUNGLE_SQUARE));
        colorPickerGrid.setValue(colorManager.getColor(ColorKey.GRID_LINES));
    }

    /**
     * Determines which cell was clicked by the user and if it contains an animal, it marks it as tracked.
     * If multiple animals are present at a position, the strongest is selected. Only one animal can be tracked at the time.
     * @param event determines the X and Y of mouse on canvas
     */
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
        double startingY = (canvasHeight - mapPixelHeight) / 2; // variables for evaluation purposes

        if ( // is within bounds
                clickX < startingX ||
                clickX > startingX + mapPixelWidth ||
                clickY < startingY ||
                clickY > startingY + mapPixelHeight
        ) {return;}

        int mapX = (int) ((clickX - startingX) / cellSize); // cell coordinates
        int mapY = mapHeight - 1 - (int)((clickY - startingY) / cellSize);

        Vector2d mapPos = new Vector2d(mapX, mapY);
        if (map.getAnimalSpaces().contains(mapPos)) { // track animal if successful
            followedAnimal = map.getStrongestAnimals(mapPos).getFirst();
            updateFollowedAnimal();
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes()); // update map
        }
    }

    /**
     * Sets labels responsible for tracked animal info if it is updated, or relieved of tracker.
     */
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

    /**
     * Marks the animal as no longer tracked.
     */
    public void abandonFollowedAnimal() {
        followedAnimal = null;
        Platform.runLater(() -> {
            mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes());
            updateFollowedAnimal();
        });
    }

    /**
     * Upon clicking the button, shifts between light/dark mode, then updates UI and canvas.
     */
    @FXML
    private void onChangeLightMode(){
        colorManager.setDarkMode(!colorManager.getDarkMode());
        updateGraphicsMode();
        Platform.runLater(() -> mapRenderer.drawMap(mapGrid, map, followedAnimal, simulation.getStatsSnapshot().getLast().popularGenes()));
    }

    /**
     * Updates graphics mode (light/dark) according to ColorManager settings.
     */
    private void updateGraphicsMode() {
        if(colorManager.getDarkMode()){ // selects proper style sheet
            borderPane.getScene().getStylesheets().clear();
            borderPane.getScene().getStylesheets().add("DarkMode.css");
        }
        else {
            borderPane.getScene().getStylesheets().clear();
            borderPane.getScene().getStylesheets().add("LightMode.css");
        }
        colorManager.saveToFile(); // saves colors from previous mode
        colorManager.loadFromFile(); // loads new colors for current mode
        setColorPickers(); // and updates the pickers
    }

    /**
     * Opens the directory where user can find simulation data in .csv format
     */
    public void goToDataFile() {
        try {
            Desktop.getDesktop().open(new File("data"));
        } catch (IOException e) {
            IO.println("[WARNING] Failed to find data directory");
        }
    }

}
