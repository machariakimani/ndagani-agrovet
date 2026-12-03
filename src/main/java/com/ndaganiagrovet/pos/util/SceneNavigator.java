package com.ndaganiagrovet.pos.util;

import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Helper utility for switching JavaFX scenes on the primary application stage.
 */
public final class SceneNavigator {

    private static final String STYLESHEET = "/css/styles.css";
    private static Stage primaryStage;

    private SceneNavigator() {
    }

    public static void setPrimaryStage(Stage stage) {
        primaryStage = stage;
    }

    /**
     * Loads the given FXML resource and displays it on the primary stage.
     *
     * @param fxmlPath classpath-relative path to the FXML file
     * @param title    window title to display
     */
    public static void navigateTo(String fxmlPath, String title) {
        if (primaryStage == null) {
            throw new IllegalStateException("Primary stage has not been initialized.");
        }
        try {
            FXMLLoader loader = new FXMLLoader(SceneNavigator.class.getResource(fxmlPath));
            Parent root = loader.load();
            Scene scene = new Scene(root);
            var cssUrl = SceneNavigator.class.getResource(STYLESHEET);
            if (cssUrl != null) {
                scene.getStylesheets().add(cssUrl.toExternalForm());
            }
            primaryStage.setTitle(title);
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load view: " + fxmlPath, e);
        }
    }
}
