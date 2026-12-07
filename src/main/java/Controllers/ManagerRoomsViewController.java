package Controllers;

import javafx.event.ActionEvent;
import Model.ScreeningRoom;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;
import java.util.Objects;

/**
 * JavaFX controller for viewing screening rooms in the Grand View Movie Theatre (GVMT)
 * manager interface. Displays available {@link ScreeningRoom} items and selected room details
 * with safe exception and null handling.
 */

public class ManagerRoomsViewController {
    @FXML
    private ListView<ScreeningRoom> roomListView;

    @FXML
    private Label roomDetailsLabel;

    private final ObservableList<ScreeningRoom> screeningRooms = FXCollections.observableArrayList();

    /**
     * Initializes the screening room list view and binds selection changes to the details label.
     */
    @FXML
    public void initialize() {
        if (roomListView != null) {
            roomListView.setItems(screeningRooms);
            roomListView.getSelectionModel().selectedItemProperty().addListener(
                    (obs, oldRoom, selectedRoom) -> updateDetailsLabel(selectedRoom)
            );
        }
        updateDetailsLabel(null);
    }

    /**
     * Populates the observable list of screening rooms from a service or parent controller.
     *
     * @param rooms list of {@link ScreeningRoom} instances to display
     * @throws IllegalArgumentException if {@code rooms} is null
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
     * Returns the observable list of screening rooms currently held by this view controller.
     *
     * @return observable list of screening rooms
     */
    public ObservableList<ScreeningRoom> getScreeningRooms() {
        return screeningRooms;
    }

    /**
     * Refreshes the displayed screening room list and updates the selection summary.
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
     * Displays details for the currently selected screening room in an alert dialog.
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

    private void updateDetailsLabel(ScreeningRoom room) {
        if (roomDetailsLabel == null) {
            return;
        }
        if (room == null) {
            roomDetailsLabel.setText("Total rooms: " + screeningRooms.size()
                    + " | Select a room to view details.");
        } else {
            roomDetailsLabel.setText(room.getSummary());
        }
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(Objects.toString(message, "An unexpected error occurred."));
        alert.showAndWait();
    }

    public void handleAddRoom(ActionEvent event) {

    }

    public void handleUpdateRoom(ActionEvent event) {

    }

    public void handleDeleteRoom(ActionEvent event) {

    }

    public void handleClearForm(ActionEvent event) {
        
    }
}

