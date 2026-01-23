package main;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import main.view.ConfigPresenter;

public class SimulationApp extends javafx.application.Application {

    private void configureStage(Stage primaryStage, BorderPane viewRoot) {
        // stworzenie sceny (panelu do wyświetlania wraz zawartością z FXML)
        var scene = new Scene(viewRoot);

        // ustawienie sceny w oknie
        primaryStage.setScene(scene);

        // konfiguracja okna
        primaryStage.setTitle("Darwin World Project");
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(); // zainicjowanie wczytywania FXML

        // wczytanie zasobu z katalogu resources (uniwersalny sposób)
        loader.setLocation(getClass().getClassLoader().getResource("config.fxml"));

        // Wczytanie FXML, konwersja FXML -> obiekty w Javie
        BorderPane viewRoot = loader.load();
        ConfigPresenter presenter = loader.getController();

        configureStage(primaryStage, viewRoot);
        primaryStage.show();
        double frameWidth = primaryStage.getWidth() - primaryStage.getScene().getWidth();
        double frameHeight = primaryStage.getHeight() - primaryStage.getScene().getHeight();
        primaryStage.setMinWidth(viewRoot.getMinWidth() + frameWidth);
        primaryStage.setMinHeight(viewRoot.getMinHeight() + frameHeight);
    }
}
