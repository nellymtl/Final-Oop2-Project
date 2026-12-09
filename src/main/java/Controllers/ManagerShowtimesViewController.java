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
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.util.StringConverter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Objects;

/**
 * Controller for manager showtime operations in the Grand View Movie Theatre (GVMT) system.
 * Supports viewing screening rooms and showtimes as well as adding, modifying,
 * and deleting showtimes.
 *
 * @author Aya
 */
public class ManagerShowtimesViewController {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    private TextField showtimeIdField;

    @FXML
    private ComboBox<Movie> showtimeMovieCombo;

    @FXML
    private ComboBox<ScreeningRoom> showtimeRoomCombo;

    @FXML
    private TextField showtimeDateTimeField;

    @FXML
    private DatePicker showDatePicker;

    @FXML
    private TextField showTimeField;

    @FXML
    private Label statusLabel;

    @FXML
    private Label errorLabel;

    @FXML
    private ListView<ScreeningRoom> screeningRoomListView;

    @FXML
    private ListView<Showtime> showtimeListView;

    private final ObservableList<Movie> movies = ManagerMoviesViewController.getSharedMovies();
    private final ObservableList<ScreeningRoom> screeningRooms = FXCollections.observableArrayList();
    private final ObservableList<Showtime> allShowtimes = FXCollections.observableArrayList();
    private final FilteredList<Showtime> upcomingShowtimes = new FilteredList<>(
            allShowtimes,
            showtime -> showtime.getShowDateTime() != null
                    && !showtime.getShowDateTime().isBefore(LocalDateTime.now())
    );

    /**
     * Initializes default data, configures combo boxes and list views, and binds selection listeners.
     */
    @FXML
    public void initialize() {
        ManagerMoviesViewController.ensureDefaultMovies();
        ensureDefaultRooms();
        ensureDefaultShowtimes();

        configureMovieComboBox();
        configureRoomComboBox();
        configureShowtimeListView();

        if (showtimeMovieCombo != null) {
            showtimeMovieCombo.setItems(movies);
        }
        if (showtimeRoomCombo != null) {
            showtimeRoomCombo.setItems(screeningRooms);
        }
        if (screeningRoomListView != null) {
            screeningRoomListView.setItems(screeningRooms);
        }
        if (showtimeListView != null) {
            showtimeListView.setItems(allShowtimes);
            showtimeListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldShowtime, selectedShowtime) -> populateForm(selectedShowtime)
            );
        }
    }

    /**
     * Populates default screening rooms when the room list is empty.
     */
    private void ensureDefaultRooms() {
        if (screeningRooms.isEmpty()) {
            screeningRooms.addAll(
                    new ScreeningRoom(1, "Room 1 - Main Hall", 120),
                    new ScreeningRoom(2, "Room 2 - IMAX", 180),
                    new ScreeningRoom(3, "Room 3 - VIP Lounge", 60)
            );
        }
    }

    /**
     * Populates sample past and upcoming showtimes when the showtime list is empty.
     */
    private void ensureDefaultShowtimes() {
        if (allShowtimes.isEmpty() && !movies.isEmpty() && !screeningRooms.isEmpty()) {
            Movie firstMovie = movies.get(0);
            Movie secondMovie = movies.size() > 1 ? movies.get(1) : firstMovie;
            Movie thirdMovie = movies.size() > 2 ? movies.get(2) : firstMovie;

            ScreeningRoom firstRoom = screeningRooms.get(0);
            ScreeningRoom secondRoom = screeningRooms.size() > 1 ? screeningRooms.get(1) : firstRoom;

            allShowtimes.addAll(
                    new Showtime(1, firstMovie, firstRoom, LocalDateTime.now().minusDays(2).withHour(14).withMinute(30)),
                    new Showtime(2, secondMovie, secondRoom, LocalDateTime.now().minusDays(1).withHour(19).withMinute(0)),
                    new Showtime(3, thirdMovie, firstRoom, LocalDateTime.now().plusDays(1).withHour(18).withMinute(15))
            );
        }
    }

    /**
     * Configures string conversion and cell rendering for the movie combo box.
     */
    private void configureMovieComboBox() {
        if (showtimeMovieCombo == null) {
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

        showtimeMovieCombo.setConverter(movieConverter);
        showtimeMovieCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Movie movie, boolean empty) {
                super.updateItem(movie, empty);
                setText((empty || movie == null) ? null : movie.getTitle());
            }
        });
        showtimeMovieCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Movie movie, boolean empty) {
                super.updateItem(movie, empty);
                setText((empty || movie == null) ? null : movie.getTitle());
            }
        });
    }

    /**
     * Configures string conversion and cell rendering for the screening room combo box.
     */
    private void configureRoomComboBox() {
        if (showtimeRoomCombo == null) {
            return;
        }

        StringConverter<ScreeningRoom> roomConverter = new StringConverter<>() {
            @Override
            public String toString(ScreeningRoom room) {
                return (room == null) ? "" : room.getRoomName();
            }

            @Override
            public ScreeningRoom fromString(String string) {
                if (string == null || string.isBlank()) {
                    return null;
                }
                return screeningRooms.stream()
                        .filter(r -> r.getRoomName().equalsIgnoreCase(string.trim()))
                        .findFirst()
                        .orElse(null);
            }
        };

        showtimeRoomCombo.setConverter(roomConverter);
        showtimeRoomCombo.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(ScreeningRoom room, boolean empty) {
                super.updateItem(room, empty);
                setText((empty || room == null) ? null : room.getRoomName());
            }
        });
        showtimeRoomCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(ScreeningRoom room, boolean empty) {
                super.updateItem(room, empty);
                setText((empty || room == null) ? null : room.getRoomName());
            }
        });
    }

    /**
     * Configures how {@link Showtime} items are formatted inside {@code showtimeListView}.
     */
    private void configureShowtimeListView() {
        if (showtimeListView == null) {
            return;
        }
        showtimeListView.setCellFactory(listView -> new ListCell<>() {
            @Override
            protected void updateItem(Showtime showtime, boolean empty) {
                super.updateItem(showtime, empty);
                if (empty || showtime == null) {
                    setText(null);
                } else {
                    String title = (showtime.getMovie() != null)
                            ? showtime.getMovie().getTitle()
                            : "Unknown Movie";
                    String when = (showtime.getShowDateTime() != null)
                            ? showtime.getShowDateTime().format(DATE_TIME_FORMATTER)
                            : "";
                    setText(title + (when.isEmpty() ? "" : " — " + when));
                }
            }
        });
    }

    /**
     * Loads external movie and screening room lists into this controller.
     *
     * @param availableMovies list of available movies
     * @param availableRooms  list of available screening rooms
     * @throws IllegalArgumentException if either list is {@code null}
     */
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

    /**
     * Refreshes the upcoming showtimes filter predicate and updates the list view.
     */
    @FXML
    public void handleRefreshUpcomingShowtimes() {
        upcomingShowtimes.setPredicate(
                showtime -> showtime.getShowDateTime() != null
                        && !showtime.getShowDateTime().isBefore(LocalDateTime.now())
        );
        if (showtimeListView != null) {
            showtimeListView.refresh();
        }
    }

    /**
     * Validates input fields and adds a new {@link Showtime} to the list.
     */
    @FXML
    public void handleAddShowtime() {
        try {
            int showtimeId = nextShowtimeId();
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
            if (showtimeListView != null) {
                showtimeListView.refresh();
            }
            clearForm();
            setStatus("Added showtime for \"" + movie.getTitle() + "\".");
            showAlert(Alert.AlertType.INFORMATION, "Showtime Added", created.getSummary());
        } catch (NumberFormatException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid ID",
                    "Showtime ID must be a valid whole number.");
        } catch (DateTimeParseException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Date/Time Format",
                    "Enter date and time as YYYY-MM-DD HH:mm (for example, 2026-12-15 18:15).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    /**
     * Updates the currently selected {@link Showtime} using values from the form.
     */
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

            if (showtimeListView != null) {
                showtimeListView.refresh();
            }
            setStatus("Updated showtime #" + selected.getShowtimeId() + ".");
            showAlert(Alert.AlertType.INFORMATION, "Showtime Updated", selected.getSummary());
        } catch (DateTimeParseException ex) {
            showAlert(Alert.AlertType.ERROR, "Invalid Date/Time Format",
                    "Enter date and time as YYYY-MM-DD HH:mm (for example, 2026-12-15 18:15).");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Validation Error", ex.getMessage());
        }
    }

    /**
     * Prompts for confirmation and deletes the currently selected {@link Showtime}.
     */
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
                setStatus("Deleted showtime #" + selected.getShowtimeId() + ".");
            }
        });
    }

    /**
     * Clears the showtime form fields and selection.
     */
    @FXML
    public void handleClearForm() {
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

    private int nextShowtimeId() {
        if (showtimeIdField != null) {
            String raw = readTrimmed(showtimeIdField);
            if (!raw.isEmpty()) {
                return Integer.parseInt(raw);
            }
        }
        return allShowtimes.stream()
                .mapToInt(Showtime::getShowtimeId)
                .max()
                .orElse(0) + 1;
    }

    private Showtime getSelectedShowtime() {
        return (showtimeListView != null)
                ? showtimeListView.getSelectionModel().getSelectedItem()
                : null;
    }

    private boolean hasDuplicateId(int showtimeId, Showtime excluded) {
        return allShowtimes.stream().anyMatch(s -> s != excluded && s.getShowtimeId() == showtimeId);
    }

    private Movie requireMovie() {
        Movie movie = (showtimeMovieCombo != null) ? showtimeMovieCombo.getValue() : null;
        if (movie == null) {
            throw new IllegalArgumentException("Please select a movie.");
        }
        return movie;
    }

    private ScreeningRoom requireRoom() {
        ScreeningRoom room = (showtimeRoomCombo != null) ? showtimeRoomCombo.getValue() : null;
        if (room == null) {
            throw new IllegalArgumentException("Please select a screening room.");
        }
        return room;
    }

    private LocalDateTime parseShowDateTime() {
        if (showtimeDateTimeField != null) {
            String rawDateTime = readTrimmed(showtimeDateTimeField);
            if (rawDateTime.isEmpty()) {
                throw new IllegalArgumentException("Please enter a date and time (YYYY-MM-DD HH:mm).");
            }
            return LocalDateTime.parse(rawDateTime, DATE_TIME_FORMATTER);
        }

        LocalDate date = (showDatePicker != null) ? showDatePicker.getValue() : null;
        if (date == null) {
            throw new IllegalArgumentException("Please select a show date.");
        }

        String rawTime = readTrimmed(showTimeField);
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
        if (showtimeMovieCombo != null) {
            showtimeMovieCombo.setValue(showtime.getMovie());
        }
        if (showtimeRoomCombo != null) {
            showtimeRoomCombo.setValue(showtime.getScreeningRoom());
        }
        if (showtimeDateTimeField != null && showtime.getShowDateTime() != null) {
            showtimeDateTimeField.setText(showtime.getShowDateTime().format(DATE_TIME_FORMATTER));
        }
        if (showDatePicker != null && showtime.getShowDateTime() != null) {
            showDatePicker.setValue(showtime.getShowDateTime().toLocalDate());
        }
        if (showTimeField != null && showtime.getShowDateTime() != null) {
            showTimeField.setText(showtime.getShowDateTime().toLocalTime().toString());
        }
    }

    private String readTrimmed(TextField field) {
        return (field == null || field.getText() == null) ? "" : field.getText().trim();
    }

    private void clearForm() {
        if (showtimeIdField != null) showtimeIdField.clear();
        if (showtimeMovieCombo != null) showtimeMovieCombo.getSelectionModel().clearSelection();
        if (showtimeRoomCombo != null) showtimeRoomCombo.getSelectionModel().clearSelection();
        if (showtimeDateTimeField != null) showtimeDateTimeField.clear();
        if (showDatePicker != null) showDatePicker.setValue(null);
        if (showTimeField != null) showTimeField.clear();
        if (showtimeListView != null) {
            showtimeListView.getSelectionModel().clearSelection();
        }
        if (errorLabel != null) {
            errorLabel.setText("");
        }
    }

    private void setStatus(String message) {
        if (statusLabel != null) {
            statusLabel.setText(Objects.toString(message, ""));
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