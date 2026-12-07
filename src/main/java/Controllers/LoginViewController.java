package Controllers;

import java.util.ArrayList;

import Model.Customer;
import Model.Manager;
import Model.User;

public class LoginViewController {

    private ArrayList<Customer> customers;

    private final Manager manager = new Manager(
                    "manager",
                    "manager@grandview.com",
                    "admin123"
            );

    public LoginViewController(ArrayList<Customer> customers) {
        this.customers = customers;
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
}