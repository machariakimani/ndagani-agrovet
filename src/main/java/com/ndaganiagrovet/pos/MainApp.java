package com.ndaganiagrovet.pos;

import com.ndaganiagrovet.pos.util.SceneNavigator;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Main JavaFX entry point for the Ndagani Agrovet POS Client.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        SceneNavigator.setPrimaryStage(primaryStage);
        primaryStage.setMinWidth(520);
        primaryStage.setMinHeight(420);
        SceneNavigator.navigateTo("/fxml/login.fxml", "Ndagani Agrovet POS - Login");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
