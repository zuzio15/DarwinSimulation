package main.view;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import main.Config;
import main.ConfigLimits;

import java.io.IOException;
import java.util.Objects;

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

    @FXML private CheckBox fireVariantSwitch;

    @FXML private Label errorInfo;

    @FXML private Button savePreset;
    @FXML private Button loadPreset;

    @FXML private Button runButton;

    String errorMsg = "";

    private int widthValue;
    private int heightValue;
    private int burningTimeValue;
    private int startGrassNumberValue;
    private int burningDamageValue;
    private int consumptionEnergyValue;
    private int dailyGrassGrowthValue;
    private int startAnimalNumberValue;
    private int dailyEnergyUsageValue;
    private int matingEnergyLimitValue;
    private int matingEnergyDepletionValue;
    private int minimalMutationNumberValue;
    private int maximalMutationNumberValue;
    private int startEnergyValue;
    private int genomeLengthValue;
    private int firePercentageValue;
    private int simTickLengthValue;
    private boolean variantOnValue = false;



    public void invalidateTextField(TextField field) {
        field.setStyle("-fx-border-color: #ff0000");
    }

    public void validateTextField(TextField field) {
        field.setStyle("-fx-border-color: #aaaaaa");
    }

    public void onRunButtonClicked() {
        int errors = 0;
        errorMsg = "";

        validateTextField(widthInput);
        validateTextField(heightInput);
        validateTextField(burningTimeInput);
        validateTextField(startGrassNumberInput);
        validateTextField(burningDamageInput);
        validateTextField(consumptionEnergyInput);
        validateTextField(dailyGrassGrowthInput);
        validateTextField(startAnimalNumberInput);
        validateTextField(dailyEnergyUsageInput);
        validateTextField(matingEnergyLimitInput);
        validateTextField(matingEnergyDepletionInput);
        validateTextField(minimalMutationNumberInput);
        validateTextField(maximalMutationNumberInput);
        validateTextField(simTickLengthInput);
        validateTextField(genomeLengthInput);
        validateTextField(startEnergyInput);
        validateTextField(firePercentageInput);



        if (!testWidthRange()) {errors++; invalidateTextField(widthInput);}
        if (!testHeightRange()) {errors++; invalidateTextField(heightInput);}
        if (!testBurningTimeRange()) {errors++; invalidateTextField(burningTimeInput);}
        if (!testStartGrassNumberRange()) {errors++; invalidateTextField(startGrassNumberInput);}
        if (!testConsumptionEnergyRange()) {errors++; invalidateTextField(consumptionEnergyInput);}
        if (!testDailyGrassGrowthRange()) {errors++; invalidateTextField(dailyGrassGrowthInput);}
        if (!testStartAnimalNumberRange()) {errors++; invalidateTextField(startAnimalNumberInput);}
        if (!testStartEnergyRange()) {errors++; invalidateTextField(startEnergyInput);}
        if (!testDailyEnergyUsageRange()) {errors++; invalidateTextField(dailyEnergyUsageInput);}
        if (!testMatingEnergyLimitRange()) {errors++; invalidateTextField(matingEnergyLimitInput);}
        if (!testMatingEnergyDepletionRange()) {errors++; invalidateTextField(matingEnergyDepletionInput);}
        if (!testMinimalMutationNumberRange()) {errors++; invalidateTextField(minimalMutationNumberInput);}
        if (!testMaximalMutationNumberRange()) {errors++; invalidateTextField(maximalMutationNumberInput);}
        if (!testGenomeLengthRange()) {errors++; invalidateTextField(genomeLengthInput);}
        if (!testFirePercentageRange()) {errors++; invalidateTextField(firePercentageInput);}
        if (!testBurningDamageRange()) {errors++; invalidateTextField(burningDamageInput);}
        if (!testSimTickLengthRange()) {errors++; invalidateTextField(simTickLengthInput);}
        if (!testMutationsRelation(errors)){errors++; invalidateTextField(minimalMutationNumberInput); invalidateTextField(maximalMutationNumberInput);}
        if (!testMinMutationsAndGenesLengthRelation(errors)){errors++; invalidateTextField(minimalMutationNumberInput); invalidateTextField(genomeLengthInput);}
        if (!testMaxMutationsAndGenesLengthRelation(errors)){errors++; invalidateTextField(genomeLengthInput); invalidateTextField(maximalMutationNumberInput);}
        if (!testMatingEnergyAndDepletionRelation(errors)){errors++; invalidateTextField(matingEnergyDepletionInput); invalidateTextField(matingEnergyLimitInput);}

        // tu wywołaj pozostałe testy

        if (errors == 0) {
            errorInfo.setStyle("-fx-text-fill: #008d16;");
            errorInfo.setText("Konfiguracja poprawna! Uruchamianie symulacji...");

            try{  //bardzo na czuja przejżyj to
                FXMLLoader loader = new FXMLLoader();
                Stage stage = new Stage();
                loader.setLocation(getClass().getClassLoader().getResource("simulation.fxml"));
                BorderPane viewRoot = loader.load();
                SimulationPresenter presenter = loader.getController();
                stage.setTitle("Darwin World-Symulacja");
                stage.setScene(new Scene(viewRoot));
                stage.minWidthProperty().bind(viewRoot.minWidthProperty());
                stage.minHeightProperty().bind(viewRoot.minHeightProperty());
                stage.show();
                presenter.controlSimulation(new Config(heightValue,widthValue,variantOnValue,startGrassNumberValue,consumptionEnergyValue,dailyGrassGrowthValue,startAnimalNumberValue,startEnergyValue,dailyEnergyUsageValue,matingEnergyLimitValue,matingEnergyDepletionValue,minimalMutationNumberValue,maximalMutationNumberValue,genomeLengthValue,firePercentageValue,burningTimeValue,burningDamageValue,simTickLengthValue));
                //odpala symulacje i wrzuca do niej config


            }
            catch (IOException e){
                IO.println("error odpalania okna symulacji ( w Config Presenter) ");
            }



        } else if (errors == 1) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText(errorMsg);
        } else {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText(errorMsg + " (+%d innych błędów)".formatted(errors-1));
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

    public boolean testWidthRange() {
        if (Objects.equals(widthInput.getText(), "")) {
            widthValue = ConfigLimits.WIDTH_DEFAULT;
            return true;
        }

        try {
            widthValue = Integer.parseInt(widthInput.getText());
            if (ConfigLimits.MAX_WIDTH < widthValue) {
                errorMsg = "Dopuszczalna maksymalna szerokość: %d".formatted(ConfigLimits.MAX_WIDTH);
                return false;
            } if (ConfigLimits.MIN_WIDTH > widthValue) {
                errorMsg = "Dopuszczalna minimalna szerokość: %d".formatted(ConfigLimits.MIN_WIDTH);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Szerokość musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testHeightRange() {
        if (Objects.equals(heightInput.getText(), "")) {
            heightValue = ConfigLimits.HEIGHT_DEFAULT;
            return true;
        }

        try {
            heightValue = Integer.parseInt(heightInput.getText());
            if (ConfigLimits.MAX_HEIGHT < heightValue) {
                errorMsg = "Dopuszczalna maksymalna szerokość: %d".formatted(ConfigLimits.MAX_HEIGHT);
                return false;
            } if (ConfigLimits.MIN_HEIGHT > heightValue) {
                errorMsg = "Dopuszczalna minimalna szerokość: %d".formatted(ConfigLimits.MIN_HEIGHT);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Wysokość musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testBurningTimeRange() {
        if (Objects.equals(burningTimeInput.getText(), "")) {
            burningTimeValue = ConfigLimits.BURNING_TIME_DEFAULT;
            return true;
        }

        try {
            burningTimeValue = Integer.parseInt(burningTimeInput.getText());
            if (ConfigLimits.BURNING_TIME_MAX < burningTimeValue) {
                errorMsg = "Dopuszczalny maksymalny czas płonięcia: %d".formatted(ConfigLimits.BURNING_TIME_MAX);
                return false;
            } if (ConfigLimits.BURNING_TIME_MIN > burningTimeValue) {
                errorMsg = "Dopuszczalny minimalny czas płonięcia: %d".formatted(ConfigLimits.BURNING_TIME_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Czas płonięcia musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testStartGrassNumberRange() {
        if (Objects.equals(startGrassNumberInput.getText(), "")) {
            startGrassNumberValue = ConfigLimits.START_GRASS_NUMBER_DEFAULT;
            return true;
        }

        try {
            startGrassNumberValue = Integer.parseInt(startGrassNumberInput.getText());
            if (ConfigLimits.START_GRASS_NUMBER_MAX < startGrassNumberValue) {
                errorMsg = "Dopuszczalna maksymalna początkowa liczba traw: %d".formatted(ConfigLimits.START_GRASS_NUMBER_MAX);
                return false;
            }
            if (ConfigLimits.START_GRASS_NUMBER_MIN > startGrassNumberValue) {
                errorMsg = "Dopuszczalna minimalna początkowa liczba traw: %d".formatted(ConfigLimits.START_GRASS_NUMBER_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Początkowa liczba traw musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testConsumptionEnergyRange() {
        if (Objects.equals(consumptionEnergyInput.getText(), "")) {
            consumptionEnergyValue = ConfigLimits.CONSUMPTION_ENERGY_DEFAULT;
            return true;
        }

        try {
            consumptionEnergyValue = Integer.parseInt(consumptionEnergyInput.getText());
            if (ConfigLimits.CONSUMPTION_ENERGY_MAX < consumptionEnergyValue) {
                errorMsg = "Dopuszczalna maksymalna konsumpcja energii: %d".formatted(ConfigLimits.CONSUMPTION_ENERGY_MAX);
                return false;
            }
            if (ConfigLimits.CONSUMPTION_ENERGY_MIN > consumptionEnergyValue) {
                errorMsg = "Dopuszczalna minimalna konsumpcja energii: %d".formatted(ConfigLimits.CONSUMPTION_ENERGY_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Konsumpcja energii musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testDailyGrassGrowthRange() {
        if (Objects.equals(dailyGrassGrowthInput.getText(), "")) {
            dailyGrassGrowthValue = ConfigLimits.DAILY_GRASS_GROWTH_DEFAULT;
            return true;
        }

        try {
            dailyGrassGrowthValue = Integer.parseInt(dailyGrassGrowthInput.getText());
            if (ConfigLimits.DAILY_GRASS_GROWTH_MAX < dailyGrassGrowthValue) {
                errorMsg = "Dopuszczalny maksymalny dzienny wzrost trawy: %d".formatted(ConfigLimits.DAILY_GRASS_GROWTH_MAX);
                return false;
            }
            if (ConfigLimits.DAILY_GRASS_GROWTH_MIN > dailyGrassGrowthValue) {
                errorMsg = "Dopuszczalny minimalny dzienny wzrost trawy: %d".formatted(ConfigLimits.DAILY_GRASS_GROWTH_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Dzienny wzrost trawy musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testStartAnimalNumberRange() {
        if (Objects.equals(startAnimalNumberInput.getText(), "")) {
            startAnimalNumberValue = ConfigLimits.START_ANIMAL_NUMBER_DEFAULT;
            return true;
        }

        try {
            startAnimalNumberValue = Integer.parseInt(startAnimalNumberInput.getText());
            if (ConfigLimits.START_ANIMAL_NUMBER_MAX < startAnimalNumberValue) {
                errorMsg = "Dopuszczalna maksymalna początkowa liczba zwierząt: %d".formatted(ConfigLimits.START_ANIMAL_NUMBER_MAX);
                return false;
            }
            if (ConfigLimits.START_ANIMAL_NUMBER_MIN > startAnimalNumberValue) {
                errorMsg = "Dopuszczalna minimalna początkowa liczba zwierząt: %d".formatted(ConfigLimits.START_ANIMAL_NUMBER_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Początkowa liczba zwierząt musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testStartEnergyRange() {
        if (Objects.equals(startEnergyInput.getText(), "")) {
            startEnergyValue = ConfigLimits.START_ENERGY_DEFAULT;
            return true;
        }

        try {
            startEnergyValue = Integer.parseInt(startEnergyInput.getText());
            if (ConfigLimits.START_ENERGY_MAX < startEnergyValue) {
                errorMsg = "Dopuszczalna maksymalna początkowa energia: %d".formatted(ConfigLimits.START_ENERGY_MAX);
                return false;
            }
            if (ConfigLimits.START_ENERGY_MIN > startEnergyValue) {
                errorMsg = "Dopuszczalna minimalna początkowa energia: %d".formatted(ConfigLimits.START_ENERGY_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Początkowa energia musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testDailyEnergyUsageRange() {
        if (Objects.equals(dailyEnergyUsageInput.getText(), "")) {
            dailyEnergyUsageValue = ConfigLimits.DAILY_ENERGY_USAGE_DEFAULT;
            return true;
        }

        try {
            dailyEnergyUsageValue = Integer.parseInt(dailyEnergyUsageInput.getText());
            if (ConfigLimits.DAILY_ENERGY_USAGE_MAX < dailyEnergyUsageValue) {
                errorMsg = "Dopuszczalne maksymalne dzienne zużycie energii: %d".formatted(ConfigLimits.DAILY_ENERGY_USAGE_MAX);
                return false;
            }
            if (ConfigLimits.DAILY_ENERGY_USAGE_MIN > dailyEnergyUsageValue) {
                errorMsg = "Dopuszczalne minimalne dzienne zużycie energii: %d".formatted(ConfigLimits.DAILY_ENERGY_USAGE_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Dzienne zużycie energii musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testMatingEnergyLimitRange() {
        if (Objects.equals(matingEnergyLimitInput.getText(), "")) {
            matingEnergyLimitValue = ConfigLimits.MATING_ENERGY_LIMIT_DEFAULT;
            return true;
        }

        try {
            matingEnergyLimitValue = Integer.parseInt(matingEnergyLimitInput.getText());
            if (ConfigLimits.MATING_ENERGY_LIMIT_MAX < matingEnergyLimitValue) {
                errorMsg = "Dopuszczalny maksymalny limit energii do rozrodu: %d".formatted(ConfigLimits.MATING_ENERGY_LIMIT_MAX);
                return false;
            }
            if (ConfigLimits.MATING_ENERGY_LIMIT_MIN > matingEnergyLimitValue) {
                errorMsg = "Dopuszczalny minimalny limit energii do rozrodu: %d".formatted(ConfigLimits.MATING_ENERGY_LIMIT_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Limit energii do rozrodu musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testMatingEnergyDepletionRange() {
        if (Objects.equals(matingEnergyDepletionInput.getText(), "")) {
            matingEnergyDepletionValue = ConfigLimits.MATING_ENERGY_DEPLETION_DEFAULT;
            return true;
        }

        try {
            matingEnergyDepletionValue = Integer.parseInt(matingEnergyDepletionInput.getText());
            if (ConfigLimits.MATING_ENERGY_DEPLETION_MAX < matingEnergyDepletionValue) {
                errorMsg = "Dopuszczalne maksymalne zużycie energii przy rozrodzie: %d".formatted(ConfigLimits.MATING_ENERGY_DEPLETION_MAX);
                return false;
            }
            if (ConfigLimits.MATING_ENERGY_DEPLETION_MIN > matingEnergyDepletionValue) {
                errorMsg = "Dopuszczalne minimalne zużycie energii przy rozrodzie: %d".formatted(ConfigLimits.MATING_ENERGY_DEPLETION_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Zużycie energii przy rozrodzie musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testMinimalMutationNumberRange() {
        if (Objects.equals(minimalMutationNumberInput.getText(), "")) {
            minimalMutationNumberValue = ConfigLimits.MINIMAL_MUTATION_NUMBER_DEFAULT;
            return true;
        }

        try {
            minimalMutationNumberValue = Integer.parseInt(minimalMutationNumberInput.getText()); // teraz się w to nie wgryzę ale nie zgadzają mi isę opisy z logiką
            if (ConfigLimits.MINIMAL_MUTATION_NUMBER_MAX < minimalMutationNumberValue) {
                errorMsg = "Dopuszczalna maksymalna minimalna liczba mutacji: %d".formatted(ConfigLimits.MINIMAL_MUTATION_NUMBER_MAX);
                return false;
            }
            if (ConfigLimits.MINIMAL_MUTATION_NUMBER_MIN > minimalMutationNumberValue) {
                errorMsg = "Dopuszczalna minimalna minimalna liczba mutacji: %d".formatted(ConfigLimits.MINIMAL_MUTATION_NUMBER_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Minimalna liczba mutacji musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testMaximalMutationNumberRange() {
        if (Objects.equals(maximalMutationNumberInput.getText(), "")) {
            maximalMutationNumberValue = ConfigLimits.MAXIMAL_MUTATION_NUMBER_DEFAULT;
            return true;
        }

        try {
            maximalMutationNumberValue = Integer.parseInt(maximalMutationNumberInput.getText()); // treść
            if (ConfigLimits.MAXIMAL_MUTATION_NUMBER_MAX < maximalMutationNumberValue) {
                errorMsg = "Dopuszczalna maksymalna maksymalna liczba mutacji: %d".formatted(ConfigLimits.MAXIMAL_MUTATION_NUMBER_MAX);
                return false;
            }
            if (ConfigLimits.MAXIMAL_MUTATION_NUMBER_MIN > maximalMutationNumberValue) {
                errorMsg = "Dopuszczalna minimalna maksymalna liczba mutacji: %d".formatted(ConfigLimits.MAXIMAL_MUTATION_NUMBER_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Maksymalna liczba mutacji musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testGenomeLengthRange() {
        if (Objects.equals(genomeLengthInput.getText(), "")) {
            genomeLengthValue = ConfigLimits.GENOME_LENGTH_DEFAULT;
            return true;
        }

        try {
            genomeLengthValue = Integer.parseInt(genomeLengthInput.getText());
            if (ConfigLimits.GENOME_LENGTH_MAX < genomeLengthValue) {
                errorMsg = "Dopuszczalna maksymalna długość genomu: %d".formatted(ConfigLimits.GENOME_LENGTH_MAX);
                return false;
            }
            if (ConfigLimits.GENOME_LENGTH_MIN > genomeLengthValue) {
                errorMsg = "Dopuszczalna minimalna długość genomu: %d".formatted(ConfigLimits.GENOME_LENGTH_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Długość genomu musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testFirePercentageRange() {
        if (Objects.equals(firePercentageInput.getText(), "")) {
            firePercentageValue = ConfigLimits.FIRE_PERCENTAGE_DEFAULT;
            return true;
        }

        try {
            firePercentageValue = Integer.parseInt(firePercentageInput.getText());
            if (ConfigLimits.FIRE_PERCENTAGE_MAX < firePercentageValue) {
                errorMsg = "Dopuszczalny maksymalny procent pożaru: %d".formatted(ConfigLimits.FIRE_PERCENTAGE_MAX);
                return false;
            }
            if (ConfigLimits.FIRE_PERCENTAGE_MIN > firePercentageValue) {
                errorMsg = "Dopuszczalny minimalny procent pożaru: %d".formatted(ConfigLimits.FIRE_PERCENTAGE_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Procent pożaru musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testBurningDamageRange() {
        if (Objects.equals(burningDamageInput.getText(), "")) {
            burningDamageValue = ConfigLimits.BURNING_DAMAGE_DEFAULT;
            return true;
        }

        try {
            burningDamageValue = Integer.parseInt(burningDamageInput.getText());
            if (ConfigLimits.BURNING_DAMAGE_MAX < burningDamageValue) {
                errorMsg = "Dopuszczalne maksymalne obrażenia od płonięcia: %d".formatted(ConfigLimits.BURNING_DAMAGE_MAX);
                return false;
            }
            if (ConfigLimits.BURNING_DAMAGE_MIN > burningDamageValue) {
                errorMsg = "Dopuszczalne minimalne obrażenia od płonięcia: %d".formatted(ConfigLimits.BURNING_DAMAGE_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Obrażenia od płonięcia muszą być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testSimTickLengthRange() {
        if (Objects.equals(simTickLengthInput.getText(), "")) {
            simTickLengthValue = ConfigLimits.SIM_TICK_LENGTH_DEFAULT;
            return true;
        }

        try {
            simTickLengthValue = Integer.parseInt(simTickLengthInput.getText());
            if (ConfigLimits.SIM_TICK_LENGTH_MAX < simTickLengthValue) {
                errorMsg = "Dopuszczalna maksymalna długość ticku symulacji: %d".formatted(ConfigLimits.SIM_TICK_LENGTH_MAX);
                return false;
            }
            if (ConfigLimits.SIM_TICK_LENGTH_MIN > simTickLengthValue) {
                errorMsg = "Dopuszczalna minimalna długość ticku symulacji: %d".formatted(ConfigLimits.SIM_TICK_LENGTH_MIN);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Długość ticku symulacji musi być liczbą całkowitą!";
            return false;
        }
    }

    public boolean testMutationsRelation(int errors) {
        if (errors==0 ) {
            if(minimalMutationNumberValue>maximalMutationNumberValue){
                errorMsg = "Minimalna ilość mutacji jest większa od maksymalnej" ;
                return false;
            }
            return true;
        }
        return true; //tutaj faktycznie ma byc true to jest zamierzone

    }

    public boolean testMinMutationsAndGenesLengthRelation(int errors) {
        if (errors==0 ) {
            if(minimalMutationNumberValue>genomeLengthValue){
                errorMsg = "Minimalna ilość mutacji jest większa od długości genomu" ;
                return false;
            }
            return true;
        }
        return true;

    }

    public boolean testMaxMutationsAndGenesLengthRelation(int errors) {
        if (errors==0 ) {
            if(maximalMutationNumberValue>genomeLengthValue){
                errorMsg = "Maksymalna ilość mutacji jest większa od długości genomu" ;
                return false;
            }
            return true;
        }
        return true;

    }

    public boolean testMatingEnergyAndDepletionRelation(int errors) { //żeby nie było sytuacji że zwierze umiera przez rozmnażanie
        if (errors==0 ) {
            if(matingEnergyLimitValue<matingEnergyDepletionValue){
                errorMsg = "Energia zużywana przez rozmnażanie jest większa od energii potrzebnej do rozmnażania" ;
                return false;
            }
            return true;
        }
        return true;
    }




}
