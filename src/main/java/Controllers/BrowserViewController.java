package Controllers;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ListView;
import Model.Movie;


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