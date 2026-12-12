package com.freshmart.ui;

import com.freshmart.AppContext;
import com.freshmart.model.Role;
import com.freshmart.model.User;
import javafx.scene.Parent;
import javafx.scene.Scene;

// switches the screens shown in the main window
public class Navigator {

    private static final String STYLESHEET = "/com/freshmart/ui/styles.css";

    private final Scene scene;
    private final AppContext context;

    // attach stylesheet to the scene
    public Navigator(Scene scene, AppContext context) {
        this.scene = scene;
        this.context = context;
        scene.getStylesheets().add(Navigator.class.getResource(STYLESHEET).toExternalForm());
    }

    // login screen
    public void showLogin() {
        show(new LoginView(context.accounts(), this).root());
    }

    // customer registration screen
    public void showRegister() {
        show(new RegisterView(context.accounts(), this).root());
    }

    // home screen for the logged-in user
    public void showHome(User user) {
        String role = user.getRole() == Role.ADMIN ? "Admin" : "Customer";
        ShellView shell = new ShellView(user.getFullName(), role, this::logout);
        show(shell.root());
    }

    // log out and go back to login
    public void logout() {
        context.accounts().logout();
        showLogin();
    }

    // replace the window content
    private void show(Parent root) {
        scene.setRoot(root);
    }
}
