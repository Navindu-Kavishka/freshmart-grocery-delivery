package com.freshmart.ui;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

// main window frame: top bar, side menu and page area
public class ShellView {

    private final BorderPane root = new BorderPane();
    private final VBox menu = Forms.styled(new VBox(), "side-menu");
    private final List<Button> menuItems = new ArrayList<>();
    private final List<Supplier<Node>> pages = new ArrayList<>();

    // build top bar and side menu
    public ShellView(String userName, String role, Runnable onLogout) {
        root.setTop(topBar(userName, role, onLogout));
        root.setLeft(menu);
    }

    // top bar with brand, user and logout
    private HBox topBar(String userName, String role, Runnable onLogout) {
        Label brand = Forms.styled(new Label("FreshMart"), "brand");
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        Label user = new Label(userName + "  (" + role + ")");
        Button logout = Forms.button("Log out", event -> onLogout.run());
        HBox bar = Forms.styled(new HBox(16, brand, gap, user, logout), "top-bar");
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // add menu item and its page builder
    public void addPage(String title, Supplier<Node> page) {
        int index = pages.size();
        Button item = Forms.styled(new Button(title), "menu-item");
        item.setOnAction(event -> open(index));
        menuItems.add(item);
        pages.add(page);
        menu.getChildren().add(item);
    }

    // show page and highlight its menu item
    public void open(int index) {
        for (int i = 0; i < menuItems.size(); i++) {
            menuItems.get(i).getStyleClass().remove("selected");
        }
        menuItems.get(index).getStyleClass().add("selected");
        ScrollPane scroll = new ScrollPane(pages.get(index).get());
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        root.setCenter(scroll);
    }

    // root node for the scene
    public Parent root() {
        return root;
    }
}
