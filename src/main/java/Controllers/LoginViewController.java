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

    // Change these paths to match where your FXML files actually live
    private static final String BROWSE_MOVIES_FXML = "/com/example/grandviewmovietheatre/browser-view.fxml";
    private static final String MANAGER_FXML = "/com/example/grandviewmovietheatre/manager-menu-view.fxml";
    private static final String REGISTER_FXML = "/com/example/grandviewmovietheatre/signup-view.fxml";

    @FXML private TextField usernameField;
    @FXML private PasswordField passwordField;

    // Static so every screen (login, signup, and the manager's Logout, which creates a
    // brand-new LoginViewController) shares the same customer list
    private static ArrayList<Customer> customers = new ArrayList<>();

    private final Manager manager = new Manager(
            "manager",
            "manager@grandview.com",
            "admin123"
    );

    // FXMLLoader needs a no-argument constructor
    public LoginViewController() {
    }

    // Call this after loading the FXML so the login screen shares your real customer list
    public static void setCustomers(ArrayList<Customer> customerList) {
        customers = customerList;
    }

    // Signup should add new customers to this list: LoginViewController.getCustomers().add(c)
    public static ArrayList<Customer> getCustomers() {
        return customers;
    }

    @FXML
    private void handleLogin() {

        System.out.println("LOGIN BUTTON CLICKED!");
        String loginInput = usernameField.getText().trim();
        String password = passwordField.getText();

        if (loginInput.isEmpty() || password.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Missing Information",
                    "Please enter your email/username and password.");
            return;
        }

        User user = login(loginInput, password);

        if (user == null) {
            showAlert(Alert.AlertType.ERROR, "Login Failed",
                    "Incorrect email/username or password.");
            passwordField.clear();
            return;
        }

        if (user instanceof Manager) {
            switchScene(MANAGER_FXML);
        } else {
            switchScene(BROWSE_MOVIES_FXML);
        }
    }

    @FXML
    private void handleRegister() {
        switchScene(REGISTER_FXML);
    }

    public User login(String loginInput, String password) {

        if ((manager.getUsername().equalsIgnoreCase(loginInput)
                || manager.getEmail().equalsIgnoreCase(loginInput))
                && manager.getPassword().equals(password)) {

            return manager;
        }

        for (Customer customer : customers) {

            if ((customer.getUsername().equalsIgnoreCase(loginInput)
                    || customer.getEmail().equalsIgnoreCase(loginInput))
                    && customer.getPassword().equals(password)) {

                return customer;
            }
        }

        return null;
    }

    private void switchScene(String fxmlPath) {
        try {
            var resource = getClass().getResource(fxmlPath);

            if (resource == null) {
                throw new IOException("FXML file not found: " + fxmlPath);
            }

            FXMLLoader loader = new FXMLLoader(resource);
            Parent root = loader.load();

            Stage stage = (Stage) usernameField.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();

            showAlert(Alert.AlertType.ERROR,
                    "Navigation Error",
                    "Could not open screen: " + fxmlPath
                            + "\n" + e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}