package Controllers;

import Model.ScreeningRoom;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;

import java.util.List;
import java.util.Objects;

/**
 * JavaFX controller for viewing screening rooms in the Grand View Movie Theatre (GVMT)
 * manager interface. Displays available {@link ScreeningRoom} items and selected room details
 * with safe exception and null handling.
 *
 * @author Aya
 */
public class ManagerRoomsViewController {
    @FXML
    private ListView<ScreeningRoom> roomListView;

    @FXML
    private TextField roomNameField;

    @FXML
    private TextField roomCapacityField;

    @FXML
    private Label roomDetailsLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Label errorLabel;

    private final ObservableList<ScreeningRoom> screeningRooms = FXCollections.observableArrayList();

    /**
     * Initializes default screening rooms, configures list rendering, and attaches selection listeners.
     */
    @FXML
    public void initialize() {
        ensureDefaultRooms();
        if (roomListView != null) {
            roomListView.setItems(screeningRooms);
            roomListView.setCellFactory(listView -> new ListCell<>() {
                @Override
                protected void updateItem(ScreeningRoom room, boolean empty) {
                    super.updateItem(room, empty);
                    if (empty || room == null) {
                        setText(null);
                    } else {
                        setText(room.getRoomName());
                    }
                }
            });
            roomListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldRoom, selectedRoom) -> updateDetailsLabel(selectedRoom)
            );
        }
        updateDetailsLabel(null);
    }

    /**
     * Populates default screening rooms when the list is empty.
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
     * Replaces the displayed screening rooms with the provided list.
     *
     * @param rooms list of screening rooms to display
     * @throws IllegalArgumentException if {@code rooms} is {@code null}
     */
    public void setScreeningRooms(List<ScreeningRoom> rooms) {
        if (rooms == null) {
            throw new IllegalArgumentException("Screening rooms list cannot be null.");
        }
        try {
            screeningRooms.setAll(rooms);
            if (roomListView != null) {
                roomListView.refresh();
            }
            updateDetailsLabel(null);
        } catch (IllegalArgumentException ex) {
            showAlert(Alert.AlertType.ERROR, "Room Load Error", ex.getMessage());
        }
    }

    /**
     * Returns the observable list of screening rooms.
     *
     * @return observable list of {@link ScreeningRoom} objects
     */
    public ObservableList<ScreeningRoom> getScreeningRooms() {
        return screeningRooms;
    }

    /**
     * Refreshes the screening room list view and detail display.
     */
    @FXML
    public void handleRefreshRooms() {
        try {
            if (roomListView != null) {
                roomListView.refresh();
                updateDetailsLabel(roomListView.getSelectionModel().getSelectedItem());
            }
        } catch (IllegalStateException ex) {
            showAlert(Alert.AlertType.ERROR, "Refresh Error",
                    "Unable to refresh screening rooms: " + ex.getMessage());
        }
    }

    /**
     * Displays summary information for the currently selected screening room in a dialog.
     */
    @FXML
    public void handleInspectSelectedRoom() {
        if (roomListView == null) {
            showAlert(Alert.AlertType.WARNING, "View Unavailable",
                    "Screening room list is not initialized.");
            return;
        }

        ScreeningRoom selected = roomListView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert(Alert.AlertType.WARNING, "No Selection",
                    "Please select a screening room from the list first.");
            return;
        }

        showAlert(Alert.AlertType.INFORMATION, "Screening Room Details", selected.getSummary());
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

    /**
     * Updates the room detail fields and summary label for the selected room.
     *
     * @param room selected screening room, or {@code null} to clear details
     */
    private void updateDetailsLabel(ScreeningRoom room) {
        if (room == null) {
            if (roomNameField != null) {
                roomNameField.clear();
            }
            if (roomCapacityField != null) {
                roomCapacityField.clear();
            }
            if (roomDetailsLabel != null) {
                roomDetailsLabel.setText("Total rooms: " + screeningRooms.size()
                        + " | Select a room to view details.");
            }
        } else {
            if (roomNameField != null) {
                roomNameField.setText(room.getRoomName());
            }
            if (roomCapacityField != null) {
                roomCapacityField.setText(String.valueOf(room.getCapacity()));
            }
            if (roomDetailsLabel != null) {
                roomDetailsLabel.setText(room.getSummary());
            }
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(message, "An unexpected error occurred."));
        alert.showAndWait();
    }
}