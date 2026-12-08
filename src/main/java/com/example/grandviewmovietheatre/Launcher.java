package com.example.grandviewmovietheatre;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Entry point for the Grand View Movie Theatre (GVMT) JavaFX application.
 * Loads the initial login view on startup and handles initialization or FXML
 * loading errors without crashing the application.
 */
public class Launcher extends Application {

    private static final String LOGIN_VIEW_PATH = "/com/example/grandviewmovietheatre/login-view.fxml";
    private static final String WINDOW_TITLE = "Grand View Movie Theatre - Login";
    private static final double DEFAULT_WIDTH = 800.0;
    private static final double DEFAULT_HEIGHT = 600.0;

    /**
     * Starts the primary JavaFX stage and displays the login view.
     *
     * @param primaryStage primary application window provided by the JavaFX runtime
     */
    @Override
    public void start(Stage primaryStage) {
        if (primaryStage == null) {
            showStartupError("Primary window is not available.");
            return;
        }

        try {
            URL fxmlLocation = getClass().getResource(LOGIN_VIEW_PATH);
            if (fxmlLocation == null) {
                throw new IllegalStateException("Login FXML file not found at: " + LOGIN_VIEW_PATH);
            }

            FXMLLoader loader = new FXMLLoader(fxmlLocation);
            Parent root = loader.load();

            Scene scene = new Scene(root, DEFAULT_WIDTH, DEFAULT_HEIGHT);
            primaryStage.setTitle(WINDOW_TITLE);
            primaryStage.setScene(scene);
            primaryStage.show();
        } catch (IOException ex) {
            showStartupError("Failed to load the login screen: " + ex.getMessage());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            showStartupError("Application startup configuration error: " + ex.getMessage());
        }
    }

    /**
     * Launches the JavaFX application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        launch(args);
    }

    private void showStartupError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Startup Error");
        alert.setHeaderText("Unable to start Grand View Movie Theatre");
        alert.setContentText(Objects.toString(message, "An unexpected error occurred during startup."));
        alert.showAndWait();
    }
}