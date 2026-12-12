package com.freshmart.ui;

import com.freshmart.model.Admin;
import com.freshmart.service.AccountService;
import com.freshmart.service.AdminService;
import com.freshmart.validation.ValidationException;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;

// admin account list and create admin
public class AdminsView {

    private final AdminService admin;
    private final AccountService accounts;
    private final TableView<Admin> table = Tables.table("No admins");
    private final TextField fullName = Forms.field("Full name");
    private final TextField email = Forms.field("admin@freshmart.lk");
    private final PasswordField password = new PasswordField();
    private final PasswordField confirm = new PasswordField();
    private final MessageBox message = new MessageBox();

    public AdminsView(AdminService admin, AccountService accounts) {
        this.admin = admin;
        this.accounts = accounts;
    }

    // build admin accounts page
    public Node root() {
        table.getColumns().add(Tables.column("Name", Admin::getFullName, 220));
        table.getColumns().add(Tables.column("Email", Admin::getEmail, 280));
        table.setMinHeight(160);
        table.setPrefHeight(160);
        table.getItems().setAll(accounts.admins());
        return Forms.styled(new VBox(Forms.title("Admin Accounts"),
                Forms.subtitle("Only admins can create other admin accounts."), table, createCard()), "content");
    }

    // new admin form
    private VBox createCard() {
        password.setPromptText("At least 8 characters with a letter and a number");
        GridPane grid = Forms.grid();
        Forms.row(grid, "Full name", fullName);
        Forms.row(grid, "Email", email);
        Forms.row(grid, "Password", password);
        Forms.row(grid, "Confirm password", confirm);
        return Forms.card(560, Forms.styled(new Label("Create admin"), "field-label"),
                message, grid, Forms.primary("Create admin", event -> create()));
    }

    // validate and create admin
    private void create() {
        if (!password.getText().equals(confirm.getText())) {
            message.showError("Passwords do not match");
            return;
        }
        try {
            Admin created = admin.createAdmin(fullName.getText(), email.getText(), password.getText().toCharArray());
            table.getItems().setAll(accounts.admins());
            message.showSuccess("Admin account created for " + created.getEmail());
            fullName.clear();
            email.clear();
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        } finally {
            password.clear();
            confirm.clear();
        }
    }
}
