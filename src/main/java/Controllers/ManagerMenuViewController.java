package Controllers;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.Objects;

/**
 * JavaFX controller for the main manager navigation menu in the Grand View Movie Theatre (GVMT)
 * system. Coordinates switching between manager views and handles navigation or resource
 * loading exceptions cleanly.
 */
public class ManagerMenuViewController {

    @FXML
    private Pane contentArea;

    @FXML
    private Label statusLabel;

    /**
     * Initializes the manager menu view and sets the default status message.
     */
    @FXML
    public void initialize() {
        updateStatus("Ready — select a manager section.");
    }

    /**
     * Opens the movie management view (list movies with genres, add, modify, delete).
     */
    @FXML
    public void handleOpenMoviesView() {
        loadView("/View/manager-movies-view.fxml", "Movies & Genres");
    }

    /**
     * Opens the screening room display view.
     */
    @FXML
    public void handleOpenRoomsView() {
        loadView("/View/manager-rooms-view.fxml", "Screening Rooms");
    }

    /**
     * Opens the upcoming showtimes and showtime scheduling view.
     */
    @FXML
    public void handleOpenShowtimesView() {
        loadView("/View/manager-showtimes-view.fxml", "Upcoming Showtimes");
    }

    /**
     * Logs out of the manager session and returns to the login screen after confirmation.
     */
    @FXML
    public void handleLogout() {
        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Log out of the manager session and return to login?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirm.setHeaderText("Confirm Logout");
        confirm.showAndWait().ifPresent(choice -> {
            if (choice == ButtonType.YES) {
                openLoginWindow("/View/login-view.fxml");
            }
        });
    }

    /**
     * Loads an FXML view into {@code contentArea} if present, or opens it in the current stage.
     *
     * @param fxmlPath    classpath path to the FXML resource
     * @param sectionName display label for status updates
     * @throws IllegalArgumentException if {@code fxmlPath} is null or blank
     */
    public void loadView(String fxmlPath, String sectionName) {
        if (fxmlPath == null || fxmlPath.isBlank()) {
            throw new IllegalArgumentException("FXML path cannot be null or blank.");
        }

        try {
            URL resource = getClass().getResource(fxmlPath);
            if (resource == null) {
                throw new IllegalStateException("FXML resource not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent view = loader.load();

            if (contentArea != null) {
                contentArea.getChildren().setAll(view);
            } else if (statusLabel != null && statusLabel.getScene() != null) {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.setScene(new Scene(view));
            }

            updateStatus("Active view: " + Objects.toString(sectionName, fxmlPath));
        } catch (IOException ex) {
            showAlert(Alert.AlertType.ERROR, "View Load Error",
                    "Failed to load view \"" + fxmlPath + "\": " + ex.getMessage());
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Navigation Error", ex.getMessage());
        }
    }

    private void openLoginWindow(String loginFxmlPath) {
        try {
            URL resource = getClass().getResource(loginFxmlPath);
            if (resource == null) {
                throw new IllegalStateException("Login FXML resource not found: " + loginFxmlPath);
            }

            Parent loginRoot = FXMLLoader.load(resource);
            if (statusLabel != null && statusLabel.getScene() != null) {
                Stage stage = (Stage) statusLabel.getScene().getWindow();
                stage.setScene(new Scene(loginRoot));
                stage.setTitle("Grand View Movie Theatre - Login");
            }
        } catch (IOException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Logout Error", ex.getMessage());
        }
    }

    private void updateStatus(String text) {
        if (statusLabel != null) {
            statusLabel.setText(text);
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(message, "An unexpected error occurred."));
        alert.showAndWait();
    }

    @FXML
    public void handleOpenMovies(ActionEvent event) {
        loadView("/com/example/grandviewmovietheatre/manager-movies-view.fxml", "Movies & Genres");
    }

    @FXML
    public void handleOpenRooms(ActionEvent event) {
        loadView("/com/example/grandviewmovietheatre/manager-rooms-view.fxml", "Screening Rooms");
    }

    @FXML
    public void handleOpenShowtimes(ActionEvent event) {
        loadView("/com/example/grandviewmovietheatre/manager-showtimes-view.fxml", "Upcoming Showtimes");
    }
}