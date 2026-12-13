package com.freshmart.ui;

import com.freshmart.model.Customer;
import com.freshmart.service.AccountService;
import com.freshmart.validation.ValidationException;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

// customer registration screen
public class RegisterView {

    private final AccountService accounts;
    private final Navigator navigator;
    private final TextField fullName = Forms.field("Full name");
    private final TextField nic = Forms.field("200012345678 or 991234567V");
    private final TextField email = Forms.field("you@example.com");
    private final TextField phone = Forms.field("0771234567");
    private final TextArea address = new TextArea();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final MessageBox message = new MessageBox();

    public RegisterView(AccountService accounts, Navigator navigator) {
        this.accounts = accounts;
        this.navigator = navigator;
    }

    // build registration card
    public Parent root() {
        address.setPromptText("House no, street, city");
        address.setPrefRowCount(2);
        address.setWrapText(true);
        password.setPromptText("At least 8 characters with a letter and a number");
        confirm.setPromptText("Type the password again");

        Button create = Forms.primary("Create account", event -> register());
        create.setDefaultButton(true);
        HBox actions = new HBox(12, create, Forms.link("Back to login", event -> navigator.showLogin()));

        VBox card = Forms.card(560, Forms.title("Create your FreshMart account"),
                Forms.subtitle("All fields are required. We deliver to the address you enter here."),
                message, form(), actions);
        return new StackPane(card);
    }

    // registration form fields
    private GridPane form() {
        GridPane grid = Forms.grid();
        Forms.row(grid, "Full name", fullName);
        Forms.row(grid, "NIC", nic);
        Forms.row(grid, "Email", email);
        Forms.row(grid, "Contact number", phone);
        Forms.row(grid, "Delivery address", address);
        Forms.row(grid, "Password", password);
        Forms.row(grid, "Confirm password", confirm);
        return grid;
    }

    // validate, register and log in
    private void register() {
        if (!password.getText().equals(confirm.getText())) {
            message.showError("Passwords do not match");
            return;
        }
        Customer details = new Customer(null, fullName.getText().trim(), email.getText().trim(), null,
                nic.getText().trim().toUpperCase(), phone.getText().trim(), address.getText().trim());
        try {
            accounts.register(details, password.getText().toCharArray());
            accounts.login(details.getEmail(), password.getText().toCharArray())
                    .ifPresent(navigator::showHome);
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        } finally {
            password.clear();
            confirm.clear();
        }
    }
}
