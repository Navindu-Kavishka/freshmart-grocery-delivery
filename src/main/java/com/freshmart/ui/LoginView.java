package com.freshmart.ui;

import com.freshmart.model.User;
import com.freshmart.service.AccountService;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.Optional;

// email and password login screen
public class LoginView {

    private final AccountService accounts;
    private final Navigator navigator;
    private final TextField email = Forms.field("you@example.com");
    private final PasswordField password = new PasswordField();
    private final MessageBox message = new MessageBox();

    public LoginView(AccountService accounts, Navigator navigator) {
        this.accounts = accounts;
        this.navigator = navigator;
    }

    // build login card
    public Parent root() {
        password.setPromptText("Password");
        GridPane grid = Forms.grid();
        Forms.row(grid, "Email", email);
        Forms.row(grid, "Password", password);
        Button login = Forms.primary("Log in", event -> login());
        login.setDefaultButton(true);
        login.setMaxWidth(Double.MAX_VALUE);

        HBox register = new HBox(4, Forms.hint("New to FreshMart?"),
                Forms.link("Create an account", event -> navigator.showRegister()));
        register.setAlignment(Pos.CENTER);

        VBox card = Forms.card(420, Forms.title("Welcome to FreshMart"),
                Forms.subtitle("Log in to order fresh groceries for delivery."), message, grid, login, register);
        StackPane page = new StackPane(card);
        StackPane.setAlignment(card, Pos.CENTER);
        return page;
    }

    // validate login
    private void login() {
        if (email.getText().isBlank() || password.getText().isEmpty()) {
            message.showError("Enter your email and password");
            return;
        }
        Optional<User> user = accounts.login(email.getText(), password.getText().toCharArray());
        password.clear();
        if (user.isEmpty()) {
            message.showError("Email or password is incorrect");
            return;
        }
        navigator.showHome(user.get());
    }
}
