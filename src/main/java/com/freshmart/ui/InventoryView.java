package com.freshmart.ui;

import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.model.StockStatus;
import com.freshmart.service.AdminService;
import com.freshmart.validation.ValidationException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.List;

// inventory by category and stock updates
public class InventoryView {

    private final AdminService admin;
    private final ComboBox<Category> category = new ComboBox<>();
    private final TableView<Product> table = Tables.table("No products in this category");
    private final Spinner<Integer> quantity = new Spinner<>(0, 100000, 0);
    private final Label summary = new Label();
    private final MessageBox message = new MessageBox();

    public InventoryView(AdminService admin) {
        this.admin = admin;
    }

    // build inventory page
    public Node root() {
        setUpTable();
        VBox page = Forms.styled(new VBox(Forms.title("Inventory & Stock"),
                Forms.subtitle("Stock status updates automatically: 0 is Out of Stock, 10 or less is Low Stock."),
                filterBar(), message, table, stockBar()), "content");
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
        return page;
    }

    // category filter and status counts
    private HBox filterBar() {
        category.getItems().add(null);
        category.getItems().addAll(Category.values());
        category.setButtonCell(new CategoryCell());
        category.setCellFactory(list -> new CategoryCell());
        category.setOnAction(event -> refresh());
        HBox bar = new HBox(12, new Label("Category"), category, summary);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // inventory table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("ID", Product::getId, 80));
        table.getColumns().add(Tables.column("Product", Product::getName, 220));
        table.getColumns().add(Tables.column("Category", Product::getCategory, 160));
        table.getColumns().add(Tables.column("Quantity", Product::getQuantity, 90));
        table.getColumns().add(Tables.stockColumn(Product::getStockStatus));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, product) -> {
            if (product != null) {
                quantity.getValueFactory().setValue(product.getQuantity());
            }
        });
    }

    // new quantity and update button
    private HBox stockBar() {
        quantity.setEditable(true);
        quantity.setPrefWidth(110);
        HBox bar = new HBox(10, new Label("New quantity"), quantity, Forms.primary("Update stock", event -> updateStock()));
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // reload table and counts
    private void refresh() {
        List<Product> products = admin.inventory(category.getValue());
        table.getItems().setAll(products);
        summary.setText(count(products, StockStatus.IN_STOCK) + " in stock, "
                + count(products, StockStatus.LOW_STOCK) + " low, "
                + count(products, StockStatus.OUT_OF_STOCK) + " out of stock");
    }

    // count products with a status
    private long count(List<Product> products, StockStatus status) {
        return products.stream().filter(product -> product.getStockStatus() == status).count();
    }

    // set stock for selected product
    private void updateStock() {
        Product selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            message.showError("Select a product first");
            return;
        }
        try {
            admin.updateStock(selected.getId(), quantity.getValue());
            refresh();
            message.showSuccess(selected.getName() + " stock set to " + selected.getQuantity()
                    + " (" + selected.getStockStatus() + ")");
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }
}
