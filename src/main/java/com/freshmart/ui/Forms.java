package com.freshmart.ui;

import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

// small builders for consistent forms
public final class Forms {

    private Forms() {
    }

    // page title
    public static Label title(String text) {
        return styled(new Label(text), "title");
    }

    // grey text under a title
    public static Label subtitle(String text) {
        Label label = styled(new Label(text), "subtitle");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    // small help text under a field
    public static Label hint(String text) {
        Label label = styled(new Label(text), "hint");
        label.setWrapText(true);
        label.setMinHeight(Region.USE_PREF_SIZE);
        return label;
    }

    // green main action button
    public static Button primary(String text, EventHandler<ActionEvent> action) {
        Button button = styled(new Button(text), "primary");
        button.setOnAction(action);
        return button;
    }

    // plain button
    public static Button button(String text, EventHandler<ActionEvent> action) {
        Button button = new Button(text);
        button.setOnAction(action);
        return button;
    }

    // underlined text button
    public static Button link(String text, EventHandler<ActionEvent> action) {
        Button button = styled(new Button(text), "link");
        button.setOnAction(action);
        return button;
    }

    // text field with prompt
    public static TextField field(String prompt) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        return field;
    }

    // two-column label and input grid
    public static GridPane grid() {
        GridPane grid = new GridPane();
        grid.setHgap(12);
        grid.setVgap(10);
        ColumnConstraints labels = new ColumnConstraints();
        labels.setMinWidth(130);
        ColumnConstraints inputs = new ColumnConstraints();
        inputs.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(labels, inputs);
        return grid;
    }

    // add one labelled row to a grid
    public static void row(GridPane grid, String label, Node input) {
        int row = grid.getRowCount();
        grid.add(styled(new Label(label), "field-label"), 0, row);
        grid.add(input, 1, row);
    }

    // white card container
    public static VBox card(double width, Node... children) {
        VBox card = styled(new VBox(14, children), "card");
        card.setMaxSize(width, Region.USE_PREF_SIZE);
        card.setPadding(new Insets(28));
        return card;
    }

    // add a style class and return the node
    public static <T extends Node> T styled(T node, String styleClass) {
        node.getStyleClass().add(styleClass);
        return node;
    }
}
