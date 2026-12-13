package com.freshmart;

import com.freshmart.ui.Navigator;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

import java.nio.file.Path;
import java.time.Clock;

public class FreshMartApp extends Application {

    private static final Path DB_FILE = Path.of("data", "freshmart.db");

    // open main window on the login screen
    @Override
    public void start(Stage primaryStage) {
        AppContext context = new AppContext(DB_FILE, Clock.systemDefaultZone());
        Scene scene = new Scene(new StackPane(), 1100, 700);
        new Navigator(scene, context).showLogin();

        primaryStage.setTitle("FreshMart Grocery Delivery");
        primaryStage.setMinWidth(900);
        primaryStage.setMinHeight(600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }
}
