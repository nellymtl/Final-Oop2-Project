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
 * Loads {@code login-view.fxml} on startup and handles resource or initialization
 * exceptions cleanly.
 */
public class Launcher extends Application {

    private static final String LOGIN_FXML_PATH = "/com/example/grandviewmovietheatre/login-view.fxml";
    private static final String WINDOW_TITLE = "Grand View Movie Theatre - Login";
    private static final double SCENE_WIDTH = 800.0;
    private static final double SCENE_HEIGHT = 600.0;

    /**
     * Starts the primary stage and displays the login view.
     *
     * @param primaryStage primary application window
     */
    @Override
    public void start(Stage primaryStage) {
        if (primaryStage == null) {
            showStartupError("Primary stage is not available.");
            return;
        }

        try {
            URL fxmlUrl = getClass().getResource(LOGIN_FXML_PATH);
            if (fxmlUrl == null) {
                throw new IllegalStateException("Login FXML not found at: " + LOGIN_FXML_PATH);
            }

            FXMLLoader loader = new FXMLLoader(fxmlUrl);
            Parent root = loader.load();

            primaryStage.setTitle(WINDOW_TITLE);
            primaryStage.setScene(new Scene(root, SCENE_WIDTH, SCENE_HEIGHT));
            primaryStage.show();
        } catch (IOException ex) {
            showStartupError("Failed to load login view: " + ex.getMessage());
        } catch (IllegalStateException | IllegalArgumentException ex) {
            showStartupError("Startup configuration error: " + ex.getMessage());
        }
    }

    /**
     * Launches the GVMT JavaFX application.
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
        alert.setContentText(Objects.toString(message, "An unexpected error occurred."));
        alert.showAndWait();
    }
}