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

    public ObservableList<ScreeningRoom> getScreeningRooms() {
        return screeningRooms;
    }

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

    @FXML
    public void handleAddRoom(ActionEvent event) {
    }

    @FXML
    public void handleUpdateRoom(ActionEvent event) {
    }

    @FXML
    public void handleDeleteRoom(ActionEvent event) {
    }

    @FXML
    public void handleClearForm(ActionEvent event) {
    }
}