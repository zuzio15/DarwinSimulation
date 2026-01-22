package main.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import main.Config;
import main.ConfigLimits;
import main.ConfigValidator;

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

        allInputs = (new ArrayList<>(List.of(widthInput, heightInput, burningTimeInput, burningDamageInput,
                firePercentageInput, startGrassNumberInput, startEnergyInput, consumptionEnergyInput,
                dailyGrassGrowthInput, startAnimalNumberInput, dailyEnergyUsageInput, matingEnergyLimitInput,
                matingEnergyDepletionInput, genomeLengthInput, minimalMutationNumberInput, maximalMutationNumberInput,
                simTickLengthInput))); }

    @FXML private CheckBox fireVariantSwitch;

    @FXML private Label errorInfo;

    @FXML private Button savePreset;
    @FXML private Button loadPreset;

    @FXML private Button runButton;

    private boolean variantOnValue = false;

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

    public void validateTextField(TextField field) {
        field.setStyle("-fx-border-color: #aaaaaa");
    }

    public void onRunButtonClicked() {

        int widthValue, heightValue, firePercentageValue, burningTimeValue, burningDamageValue,
                startGrassNumberValue, dailyGrassGrowthValue, startEnergyValue, dailyEnergyUsageValue,
                consumptionEnergyValue, startAnimalNumberValue, matingEnergyLimitValue,
                matingEnergyDepletionValue, genomeLengthValue, minimalMutationNumberValue,
                maximalMutationNumberValue, simTickLengthValue;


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
        } catch (NumberFormatException e) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Wszystkie pola na dane muszą zawierać liczbę całkowitą!");
            return;
        }

        Config config = new Config(
                widthValue, heightValue, variantOnValue,
                startGrassNumberValue, consumptionEnergyValue, dailyGrassGrowthValue,
                startAnimalNumberValue, startEnergyValue, dailyEnergyUsageValue,
                matingEnergyLimitValue, matingEnergyDepletionValue,
                minimalMutationNumberValue, maximalMutationNumberValue,
                genomeLengthValue, firePercentageValue, burningTimeValue,
                burningDamageValue, simTickLengthValue
        );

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

        if (validator.errorCount() > 0) {
            errorInfo.setStyle("-fx-text-fill: red;");
            if (validator.errorCount() == 1) {
                errorInfo.setText(validator.errorMessage());
                return;
            }
            errorInfo.setText(validator.errorMessage() + " (+%d innych błędów)".formatted(validator.errorCount()-1));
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
            stage.setTitle("Darwin World-Symulacja");
            stage.setScene(new Scene(viewRoot));
            stage.minWidthProperty().bind(viewRoot.minWidthProperty());
            stage.minHeightProperty().bind(viewRoot.minHeightProperty());
            runButton.setDisable(true);
            stage.setOnHidden(_ -> { runButton.setDisable(false); });
            stage.show();
            presenter.controlSimulation(config);
        }
        catch (IOException e){
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText("Błąd uruchamiania symulacji...");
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




}
