package com.freshmart.ui;

import com.freshmart.AppContext;
import com.freshmart.model.Customer;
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
        if (user instanceof Customer customer) {
            addCustomerPages(shell, customer);
        } else {
            addAdminPages(shell);
        }
        shell.open(0);
        show(shell.root());
    }

    // shop, checkout, orders and profile pages
    private void addCustomerPages(ShellView shell, Customer customer) {
        ShoppingCart cart = new ShoppingCart();
        shell.addPage("Shop", () -> new ShopView(context.catalog(), cart).root());
        shell.addPage("Cart & Checkout", () -> new CheckoutView(context.catalog(), cart,
                context.calculator(), context.orders(), customer, context.clock()).root());
        shell.addPage("My Orders", () -> new OrdersView(context.orders(), customer).root());
        shell.addPage("My Profile", () -> new ProfileView(context.accounts(), customer).root());
    }

    // products, inventory, orders and admin account pages
    private void addAdminPages(ShellView shell) {
        shell.addPage("Products", () -> new ProductsView(context.admin()).root());
        shell.addPage("Inventory & Stock", () -> new InventoryView(context.admin()).root());
        shell.addPage("Customer Orders", () -> new AdminOrdersView(context.orders(), context.accounts()).root());
        shell.addPage("Admin Accounts", () -> new AdminsView(context.admin(), context.accounts()).root());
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
