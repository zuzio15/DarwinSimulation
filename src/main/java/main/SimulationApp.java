package main;

import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import main.view.ConfigPresenter;

public class SimulationApp extends javafx.application.Application {

    private void configureStage(Stage primaryStage, BorderPane viewRoot) {
        // create the scene (a panel that displays the content loaded from FXML)
        var scene = new Scene(viewRoot);

        // attach the scene to the window
        primaryStage.setScene(scene);

        // configure the window
        primaryStage.setTitle("Darwin World Project");
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader loader = new FXMLLoader(); // initialize FXML loading

        // load the resource from the resources directory (universal approach)
        loader.setLocation(getClass().getClassLoader().getResource("config.fxml"));

        // load the FXML and convert it into Java objects
        BorderPane viewRoot = loader.load();
        ConfigPresenter presenter = loader.getController();

        configureStage(primaryStage, viewRoot);
        primaryStage.show();

        // calculate window frame size to enforce minimum window dimensions
        double frameWidth = primaryStage.getWidth() - primaryStage.getScene().getWidth();
        double frameHeight = primaryStage.getHeight() - primaryStage.getScene().getHeight();
        primaryStage.setMinWidth(viewRoot.getMinWidth() + frameWidth);
        primaryStage.setMinHeight(viewRoot.getMinHeight() + frameHeight);
    }
}
