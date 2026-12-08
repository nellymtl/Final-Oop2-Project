package Controllers;

import java.io.IOException;
import java.util.ArrayList;

import Model.Customer;
import Model.Manager;
import Model.User;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class LoginViewController {

    // Stores the locations of the FXML files for each screen.
    private static final String BROWSE_MOVIES_FXML = "/com/example/grandviewmovietheatre/browser-view.fxml";
    private static final String MANAGER_FXML = "/com/example/grandviewmovietheatre/manager-menu-view.fxml";
    private static final String REGISTER_FXML = "/com/example/grandviewmovietheatre/signup-view.fxml";

    // Connects the username and password fields from the FXML file.
    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    // Stores all registered customers in a shared list.
    private static ArrayList<Customer> customers = new ArrayList<>();

    // Creates the manager account with its username, email, and password.
    private final Manager manager = new Manager(
            "manager",
            "manager@grandview.com",
            "admin123"
    );

    // Creates an empty constructor for the FXMLLoader.
    public LoginViewController() {
    }

    // Updates the shared customer list with the registered customers.
    public static void setCustomers(ArrayList<Customer> customerList) {
        customers = customerList;
    }

    // Returns the list of registered customers.
    public static ArrayList<Customer> getCustomers() {
        return customers;
    }

    // Handles the login button when the user clicks it.
    @FXML
    private void handleLogin() {

        // Gets the username/email and password entered by the user.
        String loginInput = usernameField.getText().trim();
        String password = passwordField.getText();

        // Checks if either field is empty
        if (loginInput.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Information",
                    "Please enter your email/username and password.");
            return;
        }

        // Checks whether the entered login information is correct.
        User user = login(loginInput, password);

        // Displays an error if the login information is incorrect.
        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Login Failed",
                    "Incorrect email/username or password.");
            passwordField.clear();
            return;
        }

        // Opens the manager screen if the logged-in user is a manager.
        if (user instanceof Manager) {
            switchScene(MANAGER_FXML);
        } else {
            // Opens the movie browser if the logged-in user is a customer.
            switchScene(BROWSE_MOVIES_FXML);
        }
    }

    // Opens the registration screen when the user clicks Register.
    @FXML
    private void handleRegister() {
        switchScene(REGISTER_FXML);
    }

    // Checks the username/email and password against the stored accounts.
    public User login(String loginInput, String password) {

        // Checks whether the login information matches the manager account.
        if ((manager.getUsername().equalsIgnoreCase(loginInput)
                || manager.getEmail().equalsIgnoreCase(loginInput))
                && manager.getPassword().equals(password)) {

            return manager;
        }

        // Goes through the customer list to find a matching account.
        for (Customer customer : customers) {

            // Checks the customer's username/email and password.
            if ((customer.getUsername().equalsIgnoreCase(loginInput)
                    || customer.getEmail().equalsIgnoreCase(loginInput))
                    && customer.getPassword().equals(password)) {

                return customer;
            }
        }
        // Returns null if no matching account is found.
        return null;
    }

    // Changes the current screen to the FXML file provided
    private void switchScene(String fxmlPath) {
        try {
            // Finds the requested FXML file
            var resource = getClass().getResource(fxmlPath);

            // Checks whether the FXML file exists.
            if (resource == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            // Loads the FXML file and creates the new screen.
            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            // Gets the current application window.
            Stage stage = (Stage) usernameField.getScene().getWindow();

            // Displays the new screen in the application window.
            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {

            // Prints the error details in the console.
            e.printStackTrace();

            // Displays an error message if the screen cannot be opened.
            showAlert(Alert.AlertType.ERROR,
                    "Navigation Error",
                    "Could not open screen: " + fxmlPath
                            + "\n" + e.getMessage());
        }
    }

    // Creates and displays an alert message to the user.
    private void showAlert(Alert.AlertType type, String title, String message) {

        // Creates an alert with the specified type.
        Alert alert = new Alert(type);

        // Sets the alert title, header, and message.
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        // Displays the alert and waits for the user to close it.
        alert.showAndWait();
    }
}