package main.view;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import main.ConfigLimits;

import java.util.Objects;

public class ConfigPresenter {

    // Pola tekstowe
    @FXML private TextField widthInputInput;
    @FXML private TextField heightInputInput;
    @FXML private TextField burningTimeInput;
    @FXML private TextField fireDamageInput;
    @FXML private TextField startingPlantsInput;
    @FXML private TextField eatingRecoveryInput;
    @FXML private TextField dailyPlantGrowthInput;
    @FXML private TextField startingAnimalsInput;
    @FXML private TextField dailyEnergyDepletionInput;
    @FXML private TextField minMatingEnergyInput;
    @FXML private TextField matingEnergyTransferInput;
    @FXML private TextField minMutationsInput;
    @FXML private TextField maxMutationsInput;
    @FXML private TextField simTickLengthInput;

    @FXML private CheckBox fireVariantSwitch;

    @FXML private Label errorInfo;

    @FXML private Button savePreset;
    @FXML private Button loadPreset;

    @FXML private Button runButton;

    String errorMsg = "";

    private int widthInput;
    private int heightInput;

    public void invalidateTextField(TextField field) {
        field.setStyle("-fx-border-color: #ff0000");
    }

    public void validateTextField(TextField field) {
        field.setStyle("-fx-border-color: #aaaaaa");
    }

    public void onRunButtonClicked() {
        int errors = 0;
        errorMsg = "";

        validateTextField(widthInputInput);
        validateTextField(heightInputInput);

        if (!testWidthRange()) {errors++; invalidateTextField(widthInputInput);}
        if (!testHeightRange()) {errors++; invalidateTextField(heightInputInput);}
        // tu wywołaj pozostałe testy

        if (errors == 0) {
            errorInfo.setStyle("-fx-text-fill: #008d16;");
            errorInfo.setText("Konfiguracja poprawna! Uruchamianie symulacji...");
        } else if (errors == 1) {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText(errorMsg);
        } else {
            errorInfo.setStyle("-fx-text-fill: red;");
            errorInfo.setText(errorMsg + " (+%d innych błędów)".formatted(errors-1));
        }

    }

    public boolean testWidthRange() {
        if (Objects.equals(widthInputInput.getText(), "")) {
            widthInput = ConfigLimits.WIDTH_DEFAULT;
            return true;
        }

        try {
            widthInput = Integer.parseInt(widthInputInput.getText());
            if (ConfigLimits.MAX_WIDTH < widthInput) {
                errorMsg = "Dopuszczalna maksymalna szerokość: %d".formatted(ConfigLimits.MAX_WIDTH);
                return false;
            } if (ConfigLimits.MIN_WIDTH > widthInput) {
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
        if (Objects.equals(heightInputInput.getText(), "")) {
            heightInput = ConfigLimits.HEIGHT_DEFAULT;
            return true;
        }

        try {
            heightInput = Integer.parseInt(heightInputInput.getText());
            if (ConfigLimits.MAX_HEIGHT < heightInput) {
                errorMsg = "Dopuszczalna maksymalna szerokość: %d".formatted(ConfigLimits.MAX_HEIGHT);
                return false;
            } if (ConfigLimits.MIN_HEIGHT > heightInput) {
                errorMsg = "Dopuszczalna minimalna szerokość: %d".formatted(ConfigLimits.MIN_HEIGHT);
                return false;
            }
            return true;
        } catch (NumberFormatException e) {
            errorMsg = "Wysokość musi być liczbą całkowitą!";
            return false;
        }
    }
}
