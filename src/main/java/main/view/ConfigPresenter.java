package main.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import main.config.Config;
import main.config.ConfigLimits;
import main.config.ConfigValidator;
import main.config.PresetParser;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.util.*;

public class ConfigPresenter {

    // Pola tekstowe
    @FXML private TextField widthInput;
    @FXML private TextField heightInput;
    @FXML private TextField burningTimeInput;
    @FXML private TextField burningDamageInput;
    @FXML private TextField firePercentageInput;
    @FXML private TextField startGrassNumberInput;
    @FXML private TextField startEnergyInput;
    @FXML private TextField consumptionEnergyInput;
    @FXML private TextField dailyGrassGrowthInput;
    @FXML private TextField startAnimalNumberInput;
    @FXML private TextField dailyEnergyUsageInput;
    @FXML private TextField matingEnergyLimitInput;
    @FXML private TextField matingEnergyDepletionInput;
    @FXML private TextField genomeLengthInput;
    @FXML private TextField minimalMutationNumberInput;
    @FXML private TextField maximalMutationNumberInput;
    @FXML private TextField simTickLengthInput;
    @FXML private TextField ringBufferInput;
    @FXML private TextField graphDaysInput;

    private ArrayList<TextField> allInputs;
    @FXML public void initialize() {
        widthInput.setPromptText(String.valueOf(ConfigLimits.WIDTH_DEFAULT));
        heightInput.setPromptText(String.valueOf(ConfigLimits.HEIGHT_DEFAULT));
        burningTimeInput.setPromptText(String.valueOf(ConfigLimits.BURNING_TIME_DEFAULT));
        burningDamageInput.setPromptText(String.valueOf(ConfigLimits.BURNING_DAMAGE_DEFAULT));
        firePercentageInput.setPromptText(String.valueOf(ConfigLimits.FIRE_PERCENTAGE_DEFAULT));
        startGrassNumberInput.setPromptText(String.valueOf(ConfigLimits.START_GRASS_NUMBER_DEFAULT));
        startEnergyInput.setPromptText(String.valueOf(ConfigLimits.START_ENERGY_DEFAULT));
        consumptionEnergyInput.setPromptText(String.valueOf(ConfigLimits.CONSUMPTION_ENERGY_DEFAULT));
        dailyGrassGrowthInput.setPromptText(String.valueOf(ConfigLimits.DAILY_GRASS_GROWTH_DEFAULT));
        startAnimalNumberInput.setPromptText(String.valueOf(ConfigLimits.START_ANIMAL_NUMBER_DEFAULT));
        dailyEnergyUsageInput.setPromptText(String.valueOf(ConfigLimits.DAILY_ENERGY_USAGE_DEFAULT));
        matingEnergyLimitInput.setPromptText(String.valueOf(ConfigLimits.MATING_ENERGY_LIMIT_DEFAULT));
        matingEnergyDepletionInput.setPromptText(String.valueOf(ConfigLimits.MATING_ENERGY_DEPLETION_DEFAULT));
        genomeLengthInput.setPromptText(String.valueOf(ConfigLimits.GENOME_LENGTH_DEFAULT));
        minimalMutationNumberInput.setPromptText(String.valueOf(ConfigLimits.MINIMAL_MUTATION_NUMBER_DEFAULT));
        maximalMutationNumberInput.setPromptText(String.valueOf(ConfigLimits.MAXIMAL_MUTATION_NUMBER_DEFAULT));
        simTickLengthInput.setPromptText(String.valueOf(ConfigLimits.SIM_TICK_LENGTH_DEFAULT));
        ringBufferInput.setPromptText(String.valueOf(ConfigLimits.RING_BUFFER_DEFAULT));
        graphDaysInput.setPromptText(String.valueOf(ConfigLimits.GRAPH_DAYS_DEFAULT));

        allInputs = (new ArrayList<>(List.of(widthInput, heightInput, burningTimeInput, burningDamageInput,
                firePercentageInput, startGrassNumberInput, startEnergyInput, consumptionEnergyInput,
                dailyGrassGrowthInput, startAnimalNumberInput, dailyEnergyUsageInput, matingEnergyLimitInput,
                matingEnergyDepletionInput, genomeLengthInput, minimalMutationNumberInput, maximalMutationNumberInput,
                simTickLengthInput,ringBufferInput,graphDaysInput))); }

    @FXML private CheckBox fireVariantSwitch;

    @FXML private Label errorInfo;

    private int intOrDefault(TextField field, int defaultValue) {
        String text = field.getText();
        if (text == null || text.isBlank()) {
            return defaultValue;
        }
        return Integer.parseInt(text);
    }

    public void invalidateTextField(TextField field) {
        field.setStyle("-fx-border-color: #ff0000");
    }


    @FXML private Button savePreset;
    @FXML private Button loadPreset;

    @FXML private Button runButton;

    private boolean variantOnValue = false;
    public void validateTextField(TextField field) {
        field.setStyle("-fx-border-color: #aaaaaa");
    }

    public Config prepareConfig() {
        int widthValue, heightValue, firePercentageValue, burningTimeValue, burningDamageValue,
                startGrassNumberValue, dailyGrassGrowthValue, startEnergyValue, dailyEnergyUsageValue,
                consumptionEnergyValue, startAnimalNumberValue, matingEnergyLimitValue,
                matingEnergyDepletionValue, genomeLengthValue, minimalMutationNumberValue,
                maximalMutationNumberValue, simTickLengthValue,ringBufferValue,graphDaysValue;

        try {
            widthValue = intOrDefault(widthInput, ConfigLimits.WIDTH_DEFAULT);
            heightValue = intOrDefault(heightInput, ConfigLimits.HEIGHT_DEFAULT);
            firePercentageValue = intOrDefault(firePercentageInput, ConfigLimits.FIRE_PERCENTAGE_DEFAULT);
            burningTimeValue = intOrDefault(burningTimeInput, ConfigLimits.BURNING_TIME_DEFAULT);
            burningDamageValue = intOrDefault(burningDamageInput, ConfigLimits.BURNING_DAMAGE_DEFAULT);
            startGrassNumberValue = intOrDefault(startGrassNumberInput, ConfigLimits.START_GRASS_NUMBER_DEFAULT);
            dailyGrassGrowthValue = intOrDefault(dailyGrassGrowthInput, ConfigLimits.DAILY_GRASS_GROWTH_DEFAULT);
            startEnergyValue = intOrDefault(startEnergyInput, ConfigLimits.START_ENERGY_DEFAULT);
            dailyEnergyUsageValue = intOrDefault(dailyEnergyUsageInput, ConfigLimits.DAILY_ENERGY_USAGE_DEFAULT);
            consumptionEnergyValue = intOrDefault(consumptionEnergyInput, ConfigLimits.CONSUMPTION_ENERGY_DEFAULT);
            startAnimalNumberValue = intOrDefault(startAnimalNumberInput, ConfigLimits.START_ANIMAL_NUMBER_DEFAULT);
            matingEnergyLimitValue = intOrDefault(matingEnergyLimitInput, ConfigLimits.MATING_ENERGY_LIMIT_DEFAULT);
            matingEnergyDepletionValue = intOrDefault(matingEnergyDepletionInput, ConfigLimits.MATING_ENERGY_DEPLETION_DEFAULT);
            genomeLengthValue = intOrDefault(genomeLengthInput, ConfigLimits.GENOME_LENGTH_DEFAULT);
            minimalMutationNumberValue = intOrDefault(minimalMutationNumberInput, ConfigLimits.MINIMAL_MUTATION_NUMBER_DEFAULT);
            maximalMutationNumberValue = intOrDefault(maximalMutationNumberInput, ConfigLimits.MAXIMAL_MUTATION_NUMBER_DEFAULT);
            simTickLengthValue = intOrDefault(simTickLengthInput, ConfigLimits.SIM_TICK_LENGTH_DEFAULT);
            ringBufferValue = intOrDefault(ringBufferInput, ConfigLimits.RING_BUFFER_DEFAULT);
            graphDaysValue = intOrDefault(graphDaysInput, ConfigLimits.GRAPH_DAYS_DEFAULT);

            return new Config(
                    widthValue, heightValue, variantOnValue,
                    startGrassNumberValue, consumptionEnergyValue, dailyGrassGrowthValue,
                    startAnimalNumberValue, startEnergyValue, dailyEnergyUsageValue,
                    matingEnergyLimitValue, matingEnergyDepletionValue,
                    minimalMutationNumberValue, maximalMutationNumberValue,
                    genomeLengthValue, firePercentageValue, burningTimeValue,
                    burningDamageValue, simTickLengthValue,ringBufferValue,graphDaysValue
            );
        } catch (NumberFormatException e) {
            return null;
        }
    }

    boolean run_validation(Config config) {
        ConfigValidator validator = new ConfigValidator(config);
        validator.validate();

        for (TextField input: allInputs) {
            validateTextField(input);
        }

        if (validator.getInvalidFields().contains("width")) invalidateTextField(widthInput);
        if (validator.getInvalidFields().contains("height")) invalidateTextField(heightInput);
        if (validator.getInvalidFields().contains("burningTime")) invalidateTextField(burningTimeInput);
        if (validator.getInvalidFields().contains("startGrassNumber")) invalidateTextField(startGrassNumberInput);
        if (validator.getInvalidFields().contains("consumptionEnergy")) invalidateTextField(consumptionEnergyInput);
        if (validator.getInvalidFields().contains("dailyGrassGrowth")) invalidateTextField(dailyGrassGrowthInput);
        if (validator.getInvalidFields().contains("startAnimalNumber")) invalidateTextField(startAnimalNumberInput);
        if (validator.getInvalidFields().contains("startEnergy")) invalidateTextField(startEnergyInput);
        if (validator.getInvalidFields().contains("dailyEnergyUsage")) invalidateTextField(dailyEnergyUsageInput);
        if (validator.getInvalidFields().contains("matingEnergyLimit")) invalidateTextField(matingEnergyLimitInput);
        if (validator.getInvalidFields().contains("matingEnergyDepletion")) invalidateTextField(matingEnergyDepletionInput);
        if (validator.getInvalidFields().contains("minimalMutationNumber")) invalidateTextField(minimalMutationNumberInput);
        if (validator.getInvalidFields().contains("maximalMutationNumber")) invalidateTextField(maximalMutationNumberInput);
        if (validator.getInvalidFields().contains("genomeLength")) invalidateTextField(genomeLengthInput);
        if (validator.getInvalidFields().contains("firePercentage")) invalidateTextField(firePercentageInput);
        if (validator.getInvalidFields().contains("burningDamage")) invalidateTextField(burningDamageInput);
        if (validator.getInvalidFields().contains("simTickLength")) invalidateTextField(simTickLengthInput);
        if (validator.getInvalidFields().contains("ringBuffer")) invalidateTextField(ringBufferInput);
        if (validator.getInvalidFields().contains("chartDays")) invalidateTextField(graphDaysInput);

        if (validator.errorCount() > 0) {
            errorInfo.setStyle("-fx-text-fill: red;");
            if (validator.errorCount() == 1) {
                errorInfo.setText(validator.errorMessage());
                return false;
            }
            errorInfo.setText(validator.errorMessage() + " (+%d innych błędów)".formatted(validator.errorCount()-1));
            return false;
        }
        return true;
    }

    public void onRunButtonClicked() {
        Config config = prepareConfig();
        if (config == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Niepoprawna konfiguracja - wartości nie są poprawnymi liczbami");
            return;
        }

        boolean result = run_validation(config);
        if (!result) {
            return;
        }

        errorInfo.setStyle("-fx-text-fill: #008d16;");
        errorInfo.setText("Konfiguracja poprawna! Uruchamianie symulacji...");

        try{
            FXMLLoader loader = new FXMLLoader();
                        Stage stage = new Stage();
            loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
            BorderPane viewRoot = loader.load();
            SimulationPresenter presenter = loader.getController();
            stage.setTitle("Darwin World - symulacja");
            Scene scene = (new Scene(viewRoot));
            stage.setScene(scene);
//            stage.minWidthProperty().bind(viewRoot.minWidthProperty());
//            stage.minHeightProperty().bind(viewRoot.minHeightProperty());
            lockConfig();
            stage.setOnHidden(_ -> { runButton.setDisable(false); unlockConfig();});
            stage.show();
            double frameWidth = stage.getWidth() - scene.getWidth();
            double frameHeight = stage.getHeight() - scene.getHeight();
            stage.setMinWidth(viewRoot.getMinWidth() + frameWidth);
            stage.setMinHeight(viewRoot.getMinHeight() + frameHeight);
            presenter.beginSimulation(config);
            stage.setOnCloseRequest(_ -> presenter.killSimulation());
        }
        catch (IOException e){
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Błąd: " + e);
            runButton.setDisable(false);
        }
    }

    public void onCheckBoxClicked() {
        variantOnValue = fireVariantSwitch.isSelected();
        burningDamageInput.setDisable(!variantOnValue);
        burningTimeInput.setDisable(!variantOnValue);
        firePercentageInput.setDisable(!variantOnValue);
        if(!variantOnValue){
            burningDamageInput.clear();
            burningTimeInput.clear();
            firePercentageInput.clear();
        }
    }

    public void lockConfig() {
        runButton.setDisable(true);
        savePreset.setDisable(true);
        loadPreset.setDisable(true);
        fireVariantSwitch.setDisable(true);

        for (TextField input: allInputs) {
            input.setDisable(true);
        }
    }

    public void unlockConfig() {
        runButton.setDisable(false);
        savePreset.setDisable(false);
        loadPreset.setDisable(false);
        fireVariantSwitch.setDisable(false);

        for (TextField input: allInputs) {
            input.setDisable(false);
        }

        if(!variantOnValue){
            burningDamageInput.clear();
            burningTimeInput.clear();
            firePercentageInput.clear();
        }
    }

    public void onLoadButtonClicked() {
        Config config = prepareConfig();
        if (config == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Niepoprawna konfiguracja - wartości nie są poprawnymi liczbami");
            return;
        }

        boolean result = run_validation(config);
        if (!result) {
            return;
        }

        lockConfig();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Wczytywanie ustawień konfiguracji");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Pliki tekstowe", "*.txt"));

        File presetDirectory = new File("presets");
        if (!presetDirectory.exists()) {
            boolean _ = presetDirectory.mkdir();
        }

        fileChooser.setInitialDirectory(presetDirectory);
        File preset = fileChooser.showOpenDialog(loadPreset.getScene().getWindow());
        if (preset == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Wczytywanie konfiguracji zostało anulowane");
            unlockConfig();
            return;
        }

        PresetParser presetParser = new PresetParser();
        result = insertPresetIntoFields(presetParser.parse(preset));
        if (!result) {
            unlockConfig();
            return;
        }

        unlockConfig();
        errorInfo.setStyle("-fx-text-fill: #008d16;");
        errorInfo.setText("Konfiguracja została wczytana!");

    }

    public void onSaveButtonClicked() {
        Config config = prepareConfig();
        if (config == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Nie można zapisać konfiguracji - wartości nie są poprawnymi liczbami");
            return;
        }

        lockConfig();
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Zapisanie ustawień konfiguracji");
        fileChooser.setInitialFileName("DarwinWorldConfig.txt");
        fileChooser.getExtensionFilters().addAll(new FileChooser.ExtensionFilter("Pliki tekstowe", "*.txt"));

        File presetDirectory = new File("presets");
        if (!presetDirectory.exists()) {
            boolean _ = presetDirectory.mkdir();
        }
        fileChooser.setInitialDirectory(presetDirectory);

        File preset = fileChooser.showSaveDialog(savePreset.getScene().getWindow());
        if (preset == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Zapisywanie konfiguracji zostało anulowane");
            unlockConfig();
            return;
        }
        try (FileWriter writer = new FileWriter(preset, false)) { // false = nadpisz, true = dopisz
            writer.write("width=" + config.mapWidth() + System.lineSeparator());
            writer.write("height=" + config.mapHeight() + System.lineSeparator());
            writer.write("variantOn=" + config.variantOn() + System.lineSeparator());
            writer.write("startGrass=" + config.startGrassNumber() + System.lineSeparator());
            writer.write("consumptionEnergy=" + config.consumptionEnergy() + System.lineSeparator());
            writer.write("dailyGrassGrowth=" + config.dailyGrassGrowth() + System.lineSeparator());
            writer.write("startAnimals=" + config.startAnimalNumber() + System.lineSeparator());
            writer.write("startEnergy=" + config.startEnergy() + System.lineSeparator());
            writer.write("dailyEnergyUsage=" + config.dailyEnergyUsage() + System.lineSeparator());
            writer.write("matingEnergyLimit=" + config.matingEnergyLimit() + System.lineSeparator());
            writer.write("matingEnergyDepletion=" + config.matingEnergyDepletion() + System.lineSeparator());
            writer.write("minimalMutation=" + config.minimalMutationNumber() + System.lineSeparator());
            writer.write("maximalMutation=" + config.maximalMutationNumber() + System.lineSeparator());
            writer.write("genomeLength=" + config.genomeLength() + System.lineSeparator());
            writer.write("firePercentage=" + config.firePercentage() + System.lineSeparator());
            writer.write("burningTime=" + config.burningTime() + System.lineSeparator());
            writer.write("burningDamage=" + config.burningDamage() + System.lineSeparator());
            writer.write("simTickLength=" + config.simTickLength() + System.lineSeparator());
            writer.write("ringBuffer=" + config.ringBuffer() + System.lineSeparator());
            writer.write("chartDays=" + config.chartDays() + System.lineSeparator());
        }
        catch (IOException e) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Błąd zapisu pliku: " + e.getMessage());
            unlockConfig();
            return;
        }

        unlockConfig();
        errorInfo.setStyle("-fx-text-fill: #008d16;");
        errorInfo.setText("Konfiguracja została zapisana!");


    }

    boolean insertPresetIntoFields(HashMap<String, String> data) {
        if (data == null) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Wczytane dane są null");
            return false;
        }

        try {
            widthInput.setText(data.get("width"));
            heightInput.setText(data.get("height"));
            startGrassNumberInput.setText(data.get("startGrass"));
            consumptionEnergyInput.setText(data.get("consumptionEnergy"));
            dailyGrassGrowthInput.setText(data.get("dailyGrassGrowth"));
            dailyEnergyUsageInput.setText(data.get("dailyEnergyUsage"));
            consumptionEnergyInput.setText(data.get("consumptionEnergy"));
            startAnimalNumberInput.setText(data.get("startAnimals"));
            startEnergyInput.setText(data.get("startEnergy"));
            matingEnergyLimitInput.setText(data.get("matingEnergyLimit"));
            matingEnergyDepletionInput.setText(data.get("matingEnergyDepletion"));
            minimalMutationNumberInput.setText(data.get("minimalMutation"));
            maximalMutationNumberInput.setText(data.get("maximalMutation"));
            genomeLengthInput.setText(data.get("genomeLength"));
            simTickLengthInput.setText(data.get("simTickLength"));
            ringBufferInput.setText(data.get("ringBuffer"));
            graphDaysInput.setText(data.get("chartDays"));


            fireVariantSwitch.setSelected(Objects.equals(data.get("variantOn"), "true"));
            variantOnValue = fireVariantSwitch.isSelected();
            if (variantOnValue) {
                firePercentageInput.setText(data.get("firePercentage"));
                burningTimeInput.setText(data.get("burningTime"));
                burningDamageInput.setText(data.get("burningDamage"));
                firePercentageInput.setDisable(false);
                burningTimeInput.setDisable(false);
                burningDamageInput.setDisable(false);
            } else {
                firePercentageInput.clear();
                burningTimeInput.clear();
                burningDamageInput.clear();
                firePercentageInput.setDisable(true);
                burningTimeInput.setDisable(true);
                burningDamageInput.setDisable(true);
            }
        } catch (Exception e) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Błędne lub niekompletne dane - plik może być uszkodzony");
            return false;
        }
        return true;
    }


}
