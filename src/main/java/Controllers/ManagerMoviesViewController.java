package Controllers;

import Model.Movie;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.Objects;

/**
 * Controller for manager movie operations in the Grand View Movie Theatre (GVMT) system.
 * Supports viewing movies and their genres as well as adding, updating, and deleting movies.
 *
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

    private static final ObservableList<Movie> movies = FXCollections.observableArrayList();

    /**
     * Initializes default movies, configures movie title rendering in the list view,
     * and binds selection changes to the form fields.
     */
    @FXML
    public void initialize() {
        ensureDefaultMovies();
        if (movieListView != null) {
            movieListView.setItems(movies);
            movieListView.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(Movie movie, boolean empty) {
                    super.updateItem(movie, empty);
                    if (empty || movie == null) {
                        setText(null);
                    } else {
                        setText(movie.getTitle());
                    }
                }
            });
            movieListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldMovie, selectedMovie) -> populateForm(selectedMovie)
            );
        }
    }

    /**
     * Populates default sample movies when the shared movie list is empty.
     */
    public static void ensureDefaultMovies() {
        if (movies.isEmpty()) {
            movies.addAll(
                    new Movie(1, "Dune: Part Two", "Sci-Fi", 166, "PG-13"),
                    new Movie(2, "Past Lives", "Drama", 106, "PG"),
                    new Movie(3, "Scared to Commit", "Thriller", 118, "PG-13"),
                    new Movie(4, "The unfixed error in java", "Horror", 104, "PG-13"),
                    new Movie(5, "The last Program", "Sci-Fi", 132, "PG-13"),
                    new Movie(6, "Last night submissions", "Drama", 98, "PG"),
                    new Movie(7, "Why CST?", "Documentary", 95, "G")
            );
        }
    }

    /**
     * Returns the movie list after ensuring default entries are loaded.
     *
     * @return observable list of {@link Movie} objects
     */
    public ObservableList<Movie> getMovies() {
        ensureDefaultMovies();
        return movies;
    }

    /**
     * Returns the shared movie catalog across manager controllers.
     *
     * @return shared observable list of {@link Movie} objects
     */
    public static ObservableList<Movie> getSharedMovies() {
        ensureDefaultMovies();
        return movies;
    }

    /**
     * Refreshes the movie list view display.
     */
    @FXML
    public void handleRefreshMovies() {
        if (movieListView != null) {
            movieListView.refresh();
        }
    }

    /**
     * Validates form inputs and adds a new {@link Movie} to the catalog.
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
     * Updates the currently selected {@link Movie} using values from the form fields.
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
     * Prompts for confirmation and removes the currently selected {@link Movie}.
     */
    @FXML
    public void handleDeleteMovie() {
        Movie selected = getSelectedMovie();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Movie Selected",
                    "Select a movie from the list  before deleting.");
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
     * Clears the movie form fields and list selection.
     */
    @FXML
    public void handleClearMovieForm() {
        clearForm();
    }

    /**
     * Returns to the manager menu.
     *
     * @param event action event triggered by the back control
     */
    @FXML
    private void handleBack(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(
                    getClass().getResource("/com/example/grandviewmovietheatre/manager-menu-view.fxml"));
            ((Node) event.getSource()).getScene().setRoot(root);
        } catch (Exception ex) {
            ex.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Navigation Error",
                    "Could not return to menu: " + ex.getMessage());
        }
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