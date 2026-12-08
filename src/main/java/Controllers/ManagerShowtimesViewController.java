package Controllers;

import Model.Movie;
import Model.ScreeningRoom;
import Model.Showtime;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * Controller for manager showtime operations in the Grand View Movie Theatre (GVMT) system.
 * Supports viewing screening rooms and upcoming showtimes as well as adding, modifying,
 * and deleting showtimes.
 */
public class ManagerShowtimesViewController {

    @FXML
    private TextField showtimeIdField;

    @FXML
    private ComboBox<Movie> movieComboBox;

    @FXML
    private ComboBox<ScreeningRoom> roomComboBox;

    @FXML
    private DatePicker showDatePicker;

    @FXML
    private TextField showTimeField;

    @FXML
    private ListView<ScreeningRoom> screeningRoomListView;

    @FXML
    private ListView<Showtime> upcomingShowtimeListView;

    private final ObservableList<Movie> movies = ManagerMoviesViewController.getSharedMovies();
    private final ObservableList<ScreeningRoom> screeningRooms = FXCollections.observableArrayList();
    private final ObservableList<Showtime> allShowtimes = FXCollections.observableArrayList();
    private final FilteredList<Showtime> upcomingShowtimes = new FilteredList<>(
            allShowtimes,
            showtime -> showtime.getShowDateTime() != null
                    && !showtime.getShowDateTime().isBefore(LocalDateTime.now())
    );

    @FXML
    public void initialize() {
        configureMovieComboBox();

        if (movieComboBox != null) {
            movieComboBox.setItems(movies);
        }
        if (roomComboBox != null) {
            roomComboBox.setItems(screeningRooms);
        }
        if (screeningRoomListView != null) {
            screeningRoomListView.setItems(screeningRooms);
        }
        if (upcomingShowtimeListView != null) {
            upcomingShowtimeListView.setItems(upcomingShowtimes);
            upcomingShowtimeListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldShowtime, selectedShowtime) -> populateForm(selectedShowtime)
            );
        }
    }

    private void configureMovieComboBox() {
        if (movieComboBox == null) {
            return;
        }
        StringConverter<Movie> movieConverter = new StringConverter<>() {
            @Override
            public String toString(Movie movie) {
                return (movie == null) ? "" : movie.getTitle();
            }

            @Override
            public Movie fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }
                return movies.stream()
                        .filter(m -> m.getTitle().equalsIgnoreCase(string.trim()))
                        .findFirst()
                        .orElse(null);
            }
        };

        movieComboBox.setConverter(movieConverter);
        movieComboBox.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Movie movie, boolean empty) {
                super.updateItem(movie, empty);
                setText((empty || movie == null) ? null : movie.getTitle());
            }
        });
        movieComboBox.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Movie movie, boolean empty) {
                super.updateItem(movie, empty);
                setText((empty || movie == null) ? null : movie.getTitle());
            }
        });
    }

    public void loadCatalog(List<Movie> availableMovies, List<ScreeningRoom> availableRooms) {
        if (availableMovies == null || availableRooms == null) {
            throw new IllegalArgumentException("Movie and screening room lists cannot be null.");
        }
        movies.setAll(availableMovies);
        screeningRooms.setAll(availableRooms);
        if (screeningRoomListView != null) {
            screeningRoomListView.refresh();
        }
    }

    @FXML
    public void handleRefreshUpcomingShowtimes() {
        upcomingShowtimes.setPredicate(
                showtime -> showtime.getShowDateTime() != null
                        && !showtime.getShowDateTime().isBefore(LocalDateTime.now())
        );
        if (upcomingShowtimeListView != null) {
            upcomingShowtimeListView.refresh();
        }
    }

    @FXML
    public void handleAddShowtime() {
        try {
            int showtimeId = parsePositiveInt(showtimeIdField, "Showtime ID");
            Movie movie = requireMovie();
            ScreeningRoom room = requireRoom();
            LocalDateTime dateTime = parseShowDateTime();

            if (hasDuplicateId(showtimeId, null)) {
                showAlert(Alert.AlertType.ERROR, "Duplicate Showtime ID",
                        "A showtime with ID " + showtimeId + " already exists.");
                return;
            }

            Showtime created = new Showtime(showtimeId, movie, room, dateTime);
            allShowtimes.add(created);
            handleRefreshUpcomingShowtimes();
            clearForm();
            showAlert(Alert.AlertType.INFORMATION, "Showtime Added", created.getSummary());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid ID",
                    "Showtime ID must be a valid whole number.");
        } catch (DateTimeParseException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time Format",
                    "Enter time in HH:mm format (for example, 18:15).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    @FXML
    public void handleUpdateShowtime() {
        Showtime selected = getSelectedShowtime();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Showtime Selected",
                    "Select a showtime from the list before modifying.");
            return;
        }

        try {
            Movie movie = requireMovie();
            ScreeningRoom room = requireRoom();
            LocalDateTime dateTime = parseShowDateTime();

            selected.setMovie(movie);
            selected.setScreeningRoom(room);
            selected.setShowDateTime(dateTime);

            handleRefreshUpcomingShowtimes();
            showAlert(Alert.AlertType.INFORMATION, "Showtime Updated", selected.getSummary());
        } catch (DateTimeParseException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Time Format",
                    "Enter time in HH:mm format (for example, 18:15).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    @FXML
    public void handleDeleteShowtime() {
        Showtime selected = getSelectedShowtime();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Showtime Selected",
                    "Select a showtime from the list before deleting.");
            return;
        }

        Alert confirmation = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Delete showtime #" + selected.getShowtimeId() + "?",
                ButtonType.YES,
                ButtonType.NO
        );
        confirmation.setHeaderText("Confirm Deletion");
        confirmation.showAndWait().ifPresent(choice -> {
            if (choice == ButtonType.YES) {
                allShowtimes.remove(selected);
                clearForm();
            }
        });
    }

    @FXML
    public void handleClearForm() {
        clearForm();
    }

    /**
     * Returns to the manager menu.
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

    private Showtime getSelectedShowtime() {
        return (upcomingShowtimeListView != null)
                ? upcomingShowtimeListView.getSelectionModel().getSelectedItem()
                : null;
    }

    private boolean hasDuplicateId(int showtimeId, Showtime excluded) {
        return allShowtimes.stream().anyMatch(s -> s != excluded && s.getShowtimeId() == showtimeId);
    }

    private Movie requireMovie() {
        Movie movie = (movieComboBox != null) ? movieComboBox.getValue() : null;
        if (movie == null) {
            throw new IllegalArgumentException("Please select a movie.");
        }
        return movie;
    }

    private ScreeningRoom requireRoom() {
        ScreeningRoom room = (roomComboBox != null) ? roomComboBox.getValue() : null;
        if (room == null) {
            throw new IllegalArgumentException("Please select a screening room.");
        }
        return room;
    }

    private LocalDateTime parseShowDateTime() {
        LocalDate date = (showDatePicker != null) ? showDatePicker.getValue() : null;
        if (date == null) {
            throw new IllegalArgumentException("Please select a show date.");
        }

        String rawTime = (showTimeField == null || showTimeField.getText() == null)
                ? ""
                : showTimeField.getText().trim();
        if (rawTime.isEmpty()) {
            throw new IllegalArgumentException("Please enter a show time (HH:mm).");
        }

        LocalTime time = LocalTime.parse(rawTime);
        return LocalDateTime.of(date, time);
    }

    private void populateForm(Showtime showtime) {
        if (showtime == null) {
            return;
        }
        if (showtimeIdField != null) {
            showtimeIdField.setText(String.valueOf(showtime.getShowtimeId()));
        }
        if (movieComboBox != null) {
            movieComboBox.setValue(showtime.getMovie());
        }
        if (roomComboBox != null) {
            roomComboBox.setValue(showtime.getScreeningRoom());
        }
        if (showDatePicker != null && showtime.getShowDateTime() != null) {
            showDatePicker.setValue(showtime.getShowDateTime().toLocalDate());
        }
        if (showTimeField != null && showtime.getShowDateTime() != null) {
            showTimeField.setText(showtime.getShowDateTime().toLocalTime().toString());
        }
    }

    private int parsePositiveInt(TextField field, String fieldName) {
        String raw = (field == null || field.getText() == null) ? "" : field.getText().trim();
        if (raw.isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return Integer.parseInt(raw);
    }

    private void clearForm() {
        if (showtimeIdField != null) showtimeIdField.clear();
        if (movieComboBox != null) movieComboBox.getSelectionModel().clearSelection();
        if (roomComboBox != null) roomComboBox.getSelectionModel().clearSelection();
        if (showDatePicker != null) showDatePicker.setValue(null);
        if (showTimeField != null) showTimeField.clear();
        if (upcomingShowtimeListView != null) {
            upcomingShowtimeListView.getSelectionModel().clearSelection();
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(message, "Unexpected error."));
        alert.showAndWait();
    }
}