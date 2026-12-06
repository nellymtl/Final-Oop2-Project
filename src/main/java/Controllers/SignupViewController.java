package Controllers;

import Model.Customer;
import java.util.ArrayList;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controls the Sign-Up view.
 * Allows customers to create an account.
 *
 * @author Benjamin
 */
public class SignupViewController {

    /** Stores customer accounts. */
    private static ArrayList<Customer> customers = new ArrayList<>();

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
        for (Customer customer : customers) {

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
        Customer customer = new Customer(
                username,
                email,
                password
        );

        customers.add(customer);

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

        System.out.println("Open Login View");
    }

    /**
     * Returns the customer list.
     *
     * @return customer accounts
     */
    public static ArrayList<Customer> getCustomers() {
        return customers;
    }
}