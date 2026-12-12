package com.freshmart.ui;

import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

// invoice window with save to text file
public final class InvoiceDialog {

    private InvoiceDialog() {
    }

    // open invoice window
    public static Stage show(Window owner, String orderId, String invoiceText) {
        Stage stage = new Stage();
        stage.initOwner(owner);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.setTitle("Invoice - Order #" + orderId);

        TextArea text = Forms.styled(new TextArea(invoiceText), "invoice");
        text.setEditable(false);
        MessageBox message = new MessageBox();
        Button save = Forms.primary("Save as .txt", event -> save(stage, orderId, invoiceText, message));
        Button close = Forms.button("Close", event -> stage.close());
        HBox actions = new HBox(10, save, close);
        actions.setAlignment(Pos.CENTER_RIGHT);

        VBox root = Forms.styled(new VBox(Forms.title("Invoice"), message, text, actions), "content");
        VBox.setVgrow(text, Priority.ALWAYS);
        Scene scene = new Scene(root, 640, 600);
        scene.getStylesheets().addAll(owner.getScene().getStylesheets());
        stage.setScene(scene);
        stage.show();
        return stage;
    }

    // choose file and write invoice text
    private static void save(Stage stage, String orderId, String invoiceText, MessageBox message) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save invoice");
        chooser.setInitialFileName("FreshMart_Invoice_" + orderId + ".txt");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Text files", "*.txt"));
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        try {
            Files.writeString(file.toPath(), invoiceText, StandardCharsets.UTF_8);
            message.showSuccess("Invoice saved to " + file.getAbsolutePath());
        } catch (IOException e) {
            message.showError("Could not save invoice: " + e.getMessage());
        }
    }
}
