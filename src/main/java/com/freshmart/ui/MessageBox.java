package com.freshmart.ui;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;

import java.util.List;

// error or success message shown above a form
public class MessageBox extends Label {

    // hidden until a message is shown
    public MessageBox() {
        setWrapText(true);
        setMaxWidth(Double.MAX_VALUE);
        setMinHeight(Region.USE_PREF_SIZE);
        clear();
    }

    // show error messages as a list
    public void showErrors(List<String> errors) {
        show("error-box", "• " + String.join("\n• ", errors));
    }

    // show one error message
    public void showError(String error) {
        showErrors(List.of(error));
    }

    // show success message
    public void showSuccess(String message) {
        show("success-box", message);
    }

    // hide message
    public void clear() {
        setText("");
        setVisible(false);
        setManaged(false);
    }

    // set style and text, then show
    private void show(String style, String text) {
        getStyleClass().removeAll("error-box", "success-box");
        getStyleClass().add(style);
        setText(text);
        setVisible(true);
        setManaged(true);
    }
}
