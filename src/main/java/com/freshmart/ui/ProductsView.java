package com.freshmart.ui;

import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.service.AdminService;
import com.freshmart.util.Money;
import com.freshmart.validation.ValidationException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;

// admin add, update and remove products
public class ProductsView {

    private final AdminService admin;
    private final TableView<Product> table = Tables.table("No products yet");
    private final TextField id = Forms.field("e.g. VEG010");
    private final TextField name = Forms.field("Product name");
    private final ComboBox<Category> category = new ComboBox<>();
    private final TextField price = Forms.field("e.g. 450.00");
    private final TextField quantity = Forms.field("e.g. 25");
    private final MessageBox message = new MessageBox();

    public ProductsView(AdminService admin) {
        this.admin = admin;
    }

    // build products page
    public Node root() {
        setUpTable();
        table.setMinHeight(300);
        VBox page = Forms.styled(new VBox(Forms.title("Manage Products"),
                Forms.subtitle("Select a product to edit it, or clear the form to add a new one."),
                message, table, form()), "content");
        refresh();
        return page;
    }

    // product table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("ID", Product::getId, 70));
        table.getColumns().add(Tables.column("Product", Product::getName, 180));
        table.getColumns().add(Tables.column("Category", Product::getCategory, 140));
        table.getColumns().add(Tables.column("Unit price", (Product p) -> Money.format(p.getUnitPrice()), 110));
        table.getColumns().add(Tables.column("Qty", Product::getQuantity, 60));
        table.getColumns().add(Tables.stockColumn(Product::getStockStatus));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, product) -> fill(product));
    }

    // product form and buttons
    private VBox form() {
        category.getItems().addAll(Category.values());
        category.setPromptText("Choose category");
        category.setMaxWidth(Double.MAX_VALUE);
        GridPane grid = Forms.grid();
        Forms.row(grid, "Product ID", id);
        Forms.row(grid, "Name", name);
        Forms.row(grid, "Category", category);
        Forms.row(grid, "Unit price (LKR)", price);
        Forms.row(grid, "Quantity", quantity);
        HBox buttons = new HBox(8, Forms.primary("Add", event -> add()),
                Forms.primary("Update", event -> update()),
                Forms.styled(Forms.button("Remove", event -> remove()), "danger"),
                Forms.button("Clear", event -> table.getSelectionModel().clearSelection()));
        buttons.setAlignment(Pos.CENTER_LEFT);
        return Forms.card(560, Forms.styled(new Label("Product details"), "field-label"), grid, buttons);
    }

    // reload table
    private void refresh() {
        table.getItems().setAll(admin.inventory(null));
    }

    // copy selected product into form
    private void fill(Product product) {
        id.setDisable(product != null);
        id.setText(product == null ? "" : product.getId());
        name.setText(product == null ? "" : product.getName());
        category.setValue(product == null ? null : product.getCategory());
        price.setText(product == null ? "" : product.getUnitPrice().toPlainString());
        quantity.setText(product == null ? "" : String.valueOf(product.getQuantity()));
    }

    // add new product
    private void add() {
        if (id.isDisabled()) {
            message.showError("Clear the form first to add a new product");
            return;
        }
        try {
            Product product = admin.addProduct(id.getText(), name.getText(), category.getValue(), parsePrice(), parseQuantity());
            refresh();
            message.showSuccess("Added " + product);
            table.getSelectionModel().clearSelection();
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }

    // update selected product
    private void update() {
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            message.showError("Select a product to update");
            return;
        }
        try {
            admin.updateProduct(selected.getId(), name.getText(), category.getValue(), parsePrice(), parseQuantity());
            refresh();
            message.showSuccess("Updated " + selected);
            table.getSelectionModel().select(selected);
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }

    // remove selected product after confirmation
    private void remove() {
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            message.showError("Select a product to remove");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Remove " + selected + "?", ButtonType.OK, ButtonType.CANCEL);
        confirm.setHeaderText("Remove product");
        confirm.initOwner(table.getScene().getWindow());
        if (confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
            admin.removeProduct(selected.getId());
            refresh();
            message.showSuccess("Removed " + selected);
        }
    }

    // parse price field, null if not a number
    private BigDecimal parsePrice() {
        try {
            return new BigDecimal(price.getText().trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    // parse quantity field, -1 if not a whole number
    private int parseQuantity() {
        try {
            return Integer.parseInt(quantity.getText().trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
}
