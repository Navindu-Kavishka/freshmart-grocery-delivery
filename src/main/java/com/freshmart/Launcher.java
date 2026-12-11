package com.freshmart;

import javafx.application.Application;

public final class Launcher {

    // no instances
    private Launcher() {
    }

    // start the app
    public static void main(String[] args) {
        Application.launch(FreshMartApp.class, args);
    }
}
