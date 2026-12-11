package com.freshmart;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class FreshMartApp extends Application {

    // open main window
    @Override
    public void start(Stage primaryStage) {
        Label welcome = new Label("FreshMart is running");
        Scene scene = new Scene(new StackPane(welcome), 1100, 700);

        primaryStage.setTitle("FreshMart Grocery Delivery");
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
