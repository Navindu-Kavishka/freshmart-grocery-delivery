package com.freshmart.ui;

import com.freshmart.model.Customer;
import com.freshmart.service.AccountService;
import com.freshmart.validation.ValidationException;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

// customer profile and password change
public class ProfileView {

    private final AccountService accounts;
    private final Customer customer;
    private final TextField fullName = new TextField();
    private final TextField phone = new TextField();
    private final TextArea address = new TextArea();
    private final PasswordField oldPassword = new PasswordField();
    private final PasswordField newPassword = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final MessageBox profileMessage = new MessageBox();
    private final MessageBox passwordMessage = new MessageBox();

    public ProfileView(AccountService accounts, Customer customer) {
        this.accounts = accounts;
        this.customer = customer;
    }

    // build profile page
    public Node root() {
        return Forms.styled(new VBox(Forms.title("My Profile"), profileCard(), passwordCard()), "content");
    }

    // profile details form
    private VBox profileCard() {
        fullName.setText(customer.getFullName());
        phone.setText(customer.getContactNumber());
        address.setText(customer.getDeliveryAddress());
        address.setPrefRowCount(2);
        address.setWrapText(true);
        GridPane grid = Forms.grid();
        Forms.row(grid, "Email", new Label(customer.getEmail()));
        Forms.row(grid, "NIC", new Label(customer.getNic()));
        Forms.row(grid, "Full name", fullName);
        Forms.row(grid, "Contact number", phone);
        Forms.row(grid, "Delivery address", address);
        return Forms.card(620, Forms.styled(new Label("Profile details"), "field-label"),
                profileMessage, grid, Forms.primary("Save changes", event -> saveProfile()));
    }

    // change password form
    private VBox passwordCard() {
        newPassword.setPromptText("At least 8 characters with a letter and a number");
        GridPane grid = Forms.grid();
        Forms.row(grid, "Current password", oldPassword);
        Forms.row(grid, "New password", newPassword);
        Forms.row(grid, "Confirm password", confirm);
        return Forms.card(620, Forms.styled(new Label("Change password"), "field-label"),
                passwordMessage, grid, Forms.primary("Change password", event -> changePassword()));
    }

    // validate and save profile
    private void saveProfile() {
        try {
            accounts.updateProfile(customer, fullName.getText(), phone.getText(), address.getText());
            profileMessage.showSuccess("Profile updated");
        } catch (ValidationException e) {
            profileMessage.showErrors(e.getErrors());
        }
    }

    // validate and change password
    private void changePassword() {
        if (!newPassword.getText().equals(confirm.getText())) {
            passwordMessage.showError("New passwords do not match");
            return;
        }
        try {
            accounts.changePassword(customer, oldPassword.getText().toCharArray(), newPassword.getText().toCharArray());
            passwordMessage.showSuccess("Password changed");
        } catch (ValidationException e) {
            passwordMessage.showErrors(e.getErrors());
        } finally {
            oldPassword.clear();
            newPassword.clear();
            confirm.clear();
        }
    }
}
