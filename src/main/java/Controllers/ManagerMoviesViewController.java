package Controllers;

import Model.Movie;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.Objects;

/**
 * Controller for manager movie operations in the Grand View Movie Theatre (GVMT) system.
 * Supports viewing movies and their genres as well as adding, updating, and deleting movies.
 * @author Aya
 */

public class ManagerMoviesViewController {

    @FXML
    private TextField movieIdField;

    @FXML
    private TextField titleField;

    @FXML
    private TextField genreField;

    @FXML
    private TextField durationField;

    @FXML
    private TextField ratingField;

    @FXML
    private ListView<Movie> movieListView;

    private final ObservableList<Movie> movies = FXCollections.observableArrayList();

    /**
     * Initializes the movie list view and binds selection changes to the form fields.
     */
    @FXML
    public void initialize() {
        if (movieListView != null) {
            movieListView.setItems(movies);
            movieListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldMovie, selectedMovie) -> populateForm(selectedMovie)
            );
        }
    }

    /**
     * Returns the backing observable list of movies so other manager views can read it.
     *
     * @return observable list of movies
     */
    public ObservableList<Movie> getMovies() {
        return movies;
    }

    /**
     * Refreshes the displayed list of movies and their genres.
     */
    @FXML
    public void handleRefreshMovies() {
        if (movieListView != null) {
            movieListView.refresh();
        }
    }

    /**
     * Validates inputs and adds a new {@link Movie}.
     */
    @FXML
    public void handleAddMovie() {
        try {
            int movieId = parsePositiveInt(movieIdField, "Movie ID");
            int durationMinutes = parsePositiveInt(durationField, "Duration (minutes)");
            String title = readTrimmed(titleField);
            String genre = readTrimmed(genreField);
            String rating = readTrimmed(ratingField);

            if (hasDuplicateId(movieId, null)) {
                showAlert(Alert.AlertType.ERROR, "Duplicate Movie ID",
                        "A movie with ID " + movieId + " already exists.");
                return;
            }

            Movie created = new Movie(movieId, title, genre, durationMinutes, rating);
            movies.add(created);
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Movie Added", created.getSummary());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Number",
                    "Movie ID and duration must be valid whole numbers.");
        } catch (IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    /**
     * Updates the selected {@link Movie} with validated form values.
     */
    @FXML
    public void handleModifyMovie() {
        Movie selected = getSelectedMovie();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Movie Selected",
                    "Select a movie from the list before modifying.");
            return;
        }

        try {
            int durationMinutes = parsePositiveInt(durationField, "Duration (minutes)");
            String title = readTrimmed(titleField);
            String genre = readTrimmed(genreField);
            String rating = readTrimmed(ratingField);

            selected.setTitle(title);
            selected.setGenre(genre);
            selected.setDurationMinutes(durationMinutes);
            selected.setRating(rating);

            if (movieListView != null) {
                movieListView.refresh();
            }
            showAlert(Alert.AlertType.INFORMATION, "Movie Updated", selected.getSummary());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Number",
                    "Duration must be a valid whole number.");
        } catch (IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    /**
     * Deletes the selected {@link Movie} after confirmation.
     */
    @FXML
    public void handleDeleteMovie() {
        Movie selected = getSelectedMovie();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Movie Selected",
                    "Select a movie from the list before deleting.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete movie \"" + selected.getTitle() + "\"?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirmation.setHeaderText("Confirm Deletion");
        confirmation.showAndWait().ifPresent(choice -> {
            if (choice == ButtonType.YES) {
                movies.remove(selected);
                clearForm();
            }
        });
    }

    /**
     * Clears all input fields and resets the list selection.
     */
    @FXML
    public void handleClearMovieForm() {
        clearForm();
    }

    private Movie getSelectedMovie() {
        return (movieListView != null)
                ? movieListView.getSelectionModel().getSelectedItem()
                : null;
    }

    private boolean hasDuplicateId(int movieId, Movie excluded) {
        return movies.stream().anyMatch(m -> m != excluded && m.getMovieId() == movieId);
    }

    private void populateForm(Movie movie) {
        if (movie == null) {
            return;
        }
        if (movieIdField != null) movieIdField.setText(String.valueOf(movie.getMovieId()));
        if (titleField != null) titleField.setText(movie.getTitle());
        if (genreField != null) genreField.setText(movie.getGenre());
        if (durationField != null) durationField.setText(String.valueOf(movie.getDurationMinutes()));
        if (ratingField != null) ratingField.setText(movie.getRating());
    }

    private int parsePositiveInt(TextField field, String fieldName) {
        String raw = readTrimmed(field);
        if (raw.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return Integer.parseInt(raw);
    }

    private String readTrimmed(TextField field) {
        return (field == null || field.getText() == null) ? "" : field.getText().trim();
    }

    private void clearForm() {
        if (movieIdField != null) movieIdField.clear();
        if (titleField != null) titleField.clear();
        if (genreField != null) genreField.clear();
        if (durationField != null) durationField.clear();
        if (ratingField != null) ratingField.clear();
        if (movieListView != null) movieListView.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(message, "Unexpected error."));
        alert.showAndWait();
    }
}