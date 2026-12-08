package Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import Model.Movie;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;
import java.io.IOException;


public class BrowserViewController {

    // Connects the movie list and select button from the FXML file.
    @FXML
    private ListView<String> movieListView;
    @FXML
    private Button selectButton;


    // Stores the movie titles displayed in the browser.
    private final ObservableList<String> movieTitles = FXCollections.observableArrayList();


    // Initializes the browser screen when it opens.
    @FXML
    public void initialize() {


        // Loads the movies added by the manager.
        Movie();

        // Displays the movie titles in the ListView.
        movieListView.setItems(movieTitles);


    }
    // Handles logging out and returning to the login page.
    @FXML
    private void handleLogout() {
        try {
            // Loads the login screen.
            Parent root = FXMLLoader.load(
                    getClass().getResource("/com/example/grandviewmovietheatre/login-view.fxml")
            );

            // Gets the current application window.
            Stage stage = (Stage) movieListView.getScene().getWindow();

            // Changes the current screen to the login screen.
            stage.setScene(new Scene(root));

            // Displays the login screen.
            stage.show();

        } catch (IOException e) {

            // Prints the error if the login screen cannot be loaded.
            e.printStackTrace();

            // Displays an error message if logout fails.
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText("Logout Failed");
            alert.setContentText("Could not return to the login page.");
            alert.showAndWait();
        }
    }


    // Gets the movies added by the manager and displays their titles.
    private void Movie() {

        // Get the movies added by the manager.
        ObservableList<Movie> managerMovies =
                ManagerMoviesViewController.getSharedMovies();

        // Clear the current movie titles.
        movieTitles.clear();

        // Go through each movie in the manager's list.
        for (Movie movie : managerMovies) {

            // Add each movie title to the browser list.
            movieTitles.add(movie.getTitle());
        }
    }
}