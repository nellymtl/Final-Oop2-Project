package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * Controller for the Grand View Movie Theatre manager dashboard menu.
 * Handles switching between manager management views and logging out.
 *
 * @author Aya
 */
public class ManagerMenuViewController {

    private static final String BASE_PATH = "/com/example/grandviewmovietheatre/";

    @FXML
    private Label errorLabel;

    /**
     * Clears any previous error message when the manager menu is initialized.
     */
    @FXML
    public void initialize() {
        clearError();
    }

    /**
     * Opens the movie management view.
     *
     * @param event action event that triggered navigation
     */
    @FXML
    public void handleOpenMovies(ActionEvent event) {
        loadView(event, BASE_PATH + "manager-movies-view.fxml");
    }

    /**
     * Opens the screening room management view.
     *
     * @param event action event that triggered navigation
     */
    @FXML
    public void handleOpenRooms(ActionEvent event) {
        loadView(event, BASE_PATH + "manager-rooms-view.fxml");
    }

    /**
     * Opens the showtime management view.
     *
     * @param event action event that triggered navigation
     */
    @FXML
    public void handleOpenShowtimes(ActionEvent event) {
        loadView(event, BASE_PATH + "manager-showtimes-view.fxml");
    }

    /**
     * Confirms logout with the manager and returns to the login view.
     *
     * @param event action event that triggered logout
     */
    @FXML
    public void handleLogout(ActionEvent event) {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Log out of the manager session and return to login?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirm.setHeaderText("Confirm Logout");
        confirm.showAndWait().ifPresent(choice -> {
            if (choice == ButtonType.YES) {
                loadView(event, BASE_PATH + "login-view.fxml");
            }
        });
    }

    /**
     * Loads an FXML view onto the current stage without a source event.
     *
     * @param fxmlPath resource path to the FXML view
     */
    public void loadView(String fxmlPath) {
        loadView(null, fxmlPath);
    }

    /**
     * Loads an FXML view onto the stage resolved from the event or scene.
     *
     * @param event    optional action event used to resolve the active stage
     * @param fxmlPath resource path to the FXML view
     */
    public void loadView(ActionEvent event, String fxmlPath) {
        if (fxmlPath == null || fxmlPath.isBlank()) {
            showError("FXML path cannot be null or blank.");
            return;
        }

        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                throw new IllegalStateException("FXML resource not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            Stage stage = resolveStage(event);
            if (stage == null) {
                throw new IllegalStateException("Could not find the active window.");
            }

            clearError();
            Scene currentScene = stage.getScene();
            if (currentScene != null) {
                stage.setScene(new Scene(root, currentScene.getWidth(), currentScene.getHeight()));
            } else {
                stage.setScene(new Scene(root));
            }
            stage.show();
        } catch (IOException | IllegalStateException ex) {
            showError("Failed to open view \"" + fxmlPath + "\": " + ex.getMessage());
        }
    }

    private Stage resolveStage(ActionEvent event) {
        if (event != null && event.getSource() instanceof Node node && node.getScene() != null) {
            return (Stage) node.getScene().getWindow();
        }
        if (errorLabel != null && errorLabel.getScene() != null) {
            return (Stage) errorLabel.getScene().getWindow();
        }
        return null;
    }

    private void showError(String message) {
        if (errorLabel != null) {
            errorLabel.setText(Objects.toString(message, "Unable to open view."));
        }
    }

    private void clearError() {
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }
}