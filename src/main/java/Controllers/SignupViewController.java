package Controllers;

import Model.Customer;
import java.io.IOException;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;


/**
 * Controls the Sign-Up view.
 * Allows customers to create an account.
 *
 * @author Benjamin
 */
public class SignupViewController {




    // Connects the customer name field from the FXML file.
    @FXML
    private TextField nameField;

    // Connects the customer email field from the FXML file.
    @FXML
    private TextField emailField;

    // Connects the customer password field from the FXML file.
    @FXML
    private PasswordField passwordField;

    // Connects the login hyperlink from the FXML file
    @FXML
    private Hyperlink loginLink;

    /**
     * Creates a new customer account.
     */
    @FXML
    private void createAccount() {

        // Gets the information entered by the customer.
        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Check for empty fields
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {

            // Displays an error message if information is missing.
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setHeaderText(null);
            alert.setContentText("Please complete filling the information.");
            alert.showAndWait();

            return;
        }

        // Check if email already exists
        for (Customer customer : LoginViewController.getCustomers()) {

            if (customer.getEmail().equalsIgnoreCase(email)) {

                // Displays an error if the email already exists
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Email already exists.");
                alert.showAndWait();

                return;
            }
        }

        // Creates a new customer using the entered information.
        Customer customer = new Customer(username, email, password);

        // Adds the new customer to the shared customer list
        LoginViewController.getCustomers().add(customer);

        // Displays a success message after creating the account.
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Account created successfully.");
        alert.showAndWait();

        // Clears all fields after the account is created.
        nameField.clear();
        emailField.clear();
        passwordField.clear();
    }

    // Handles navigation back to the login page.
    @FXML
    private void goToLogin() throws IOException{

            // Loads the login screen FXML file.
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/grandviewmovietheatre/login-view.fxml"
                    )
            );

            // Loads the login screen.
            Parent root = loader.load();

            // Gets the current application window.
            Stage stage = (Stage) loginLink.getScene().getWindow();

            // Changes the current screen to the login page.
            stage.setScene(new Scene(root));
            stage.show();

        }
    }