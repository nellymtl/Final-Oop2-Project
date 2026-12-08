package Controllers;

import Model.Customer;
import java.util.ArrayList;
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
import Controllers.LoginViewController;

/**
 * Controls the Sign-Up view.
 * Allows customers to create an account.
 *
 * @author Benjamin
 */
public class SignupViewController {




    /** Customer name field. */
    @FXML
    private TextField nameField;

    /** Customer email field. */
    @FXML
    private TextField emailField;

    /** Customer password field. */
    @FXML
    private PasswordField passwordField;

    /** Login link. */
    @FXML
    private Hyperlink loginLink;

    /**
     * Creates a new customer account.
     */
    @FXML
    private void createAccount() {

        String username = nameField.getText().trim();
        String email = emailField.getText().trim();
        String password = passwordField.getText();

        // Check for empty fields
        if (username.isEmpty() || email.isEmpty() || password.isEmpty()) {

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

                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Error");
                alert.setHeaderText(null);
                alert.setContentText("Email already exists.");
                alert.showAndWait();

                return;
            }
        }

        // Create customer
        Customer customer = new Customer(username, email, password);
        LoginViewController.getCustomers().add(customer);


        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText("Account created successfully.");
        alert.showAndWait();

        // Clear fields
        nameField.clear();
        emailField.clear();
        passwordField.clear();
    }

    /**
     * Returns to the login page.
     */
    @FXML
    private void goToLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource(
                            "/com/example/grandviewmovietheatre/login-view.fxml"
                    )
            );

            Parent root = loader.load();

            Stage stage = (Stage) loginLink.getScene().getWindow();

            stage.setScene(new Scene(root));
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();

            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Navigation Error");
            alert.setHeaderText(null);
            alert.setContentText("Could not open the login page.");
            alert.showAndWait();
        }
    }
}