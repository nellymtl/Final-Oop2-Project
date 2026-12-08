package Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import javafx.stage.Stage;
import Model.Movie;

import java.io.IOException;

public class BrowserViewController {

    @FXML private ListView<String> movieListView;
    @FXML private Button selectButton;

    private final ObservableList<String> movieTitles = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        Movie();
        movieListView.setItems(movieTitles);

        // Select button is only enabled when a title is chosen
        selectButton.disableProperty().bind(
                movieListView.getSelectionModel().selectedItemProperty().isNull());

        // Double-click a title to select it
        movieListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                handleSelect();
            }
        });
    }

    /** Replace this with titles from your database / file / movie manager class. */
    private void Movie() {

        // Get the movies added by the manager.
        ObservableList<Movie> managerMovies =
                ManagerMoviesViewController.getSharedMovies();

        movieTitles.clear();

        for (Movie movie : managerMovies) {
            movieTitles.add(movie.getTitle());
        }
    }

    @FXML
    private void handleSelect() {
        String selectedTitle = movieListView.getSelectionModel().getSelectedItem();
        if (selectedTitle == null) {
            showAlert("No Selection", "Please select a movie first.");
            return;
        }

        try {
            // Change "MovieDetails.fxml" to whatever screen comes next (showtimes, seats, etc.)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("MovieDetails.fxml"));
            Parent root = loader.load();

            // Pass the title along if the next controller has a setMovieTitle(String) method:
            // MovieDetailsController controller = loader.getController();
            // controller.setMovieTitle(selectedTitle);

            Stage stage = (Stage) selectButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException | NullPointerException e) {
            e.printStackTrace();
            showAlert("Error", "Movie is no longer available: " + e.getMessage());
        }
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
