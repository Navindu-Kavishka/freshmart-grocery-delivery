package com.freshmart.ui;

import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.service.ProductCatalog;
import com.freshmart.util.Money;
import com.freshmart.validation.ValidationException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// product browsing, search and add to cart
public class ShopView {

    private static final Map<String, Comparator<Product>> SORTS = new LinkedHashMap<>();

    // sort options
    static {
        SORTS.put("Name (A-Z)", Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER));
        SORTS.put("Price (low to high)", Comparator.comparing(Product::getUnitPrice));
        SORTS.put("Price (high to low)", Comparator.comparing(Product::getUnitPrice).reversed());
        SORTS.put("Category", Comparator.comparing(Product::getCategory).thenComparing(Product::getName));
    }

    private final ProductCatalog catalog;
    private final ShoppingCart cart;
    private final TextField search = Forms.field("Search by product name or ID");
    private final ComboBox<Category> category = new ComboBox<>();
    private final ComboBox<String> sort = new ComboBox<>();
    private final TableView<Product> table = Tables.table("No products match your search");
    private final Spinner<Integer> quantity = new Spinner<>(1, 99, 1);
    private final Button addButton = Forms.primary("Add to cart", event -> addSelected());
    private final Label cartSummary = new Label();
    private final MessageBox message = new MessageBox();

    public ShopView(ProductCatalog catalog, ShoppingCart cart) {
        this.catalog = catalog;
        this.cart = cart;
    }

    // build shop page
    public Node root() {
        setUpTable();
        VBox page = Forms.styled(new VBox(Forms.title("Shop"),
                Forms.subtitle("Only In Stock items can be ordered. Low Stock and Out of Stock items are shown for information."),
                filters(), message, table, addBar()), "content");
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
        updateCartSummary();
        return page;
    }

    // search, category and sort controls
    private HBox filters() {
        category.getItems().add(null);
        category.getItems().addAll(Category.values());
        category.setPromptText("All categories");
        category.setButtonCell(new CategoryCell());
        category.setCellFactory(list -> new CategoryCell());
        sort.getItems().addAll(SORTS.keySet());
        sort.getSelectionModel().selectFirst();

        search.textProperty().addListener((obs, old, text) -> refresh());
        category.setOnAction(event -> refresh());
        sort.setOnAction(event -> refresh());
        HBox.setHgrow(search, Priority.ALWAYS);
        HBox bar = new HBox(10, search, category, sort);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // product table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("ID", Product::getId, 80));
        table.getColumns().add(Tables.column("Product", Product::getName, 220));
        table.getColumns().add(Tables.column("Category", Product::getCategory, 160));
        table.getColumns().add(Tables.column("Unit price", (Product p) -> Money.format(p.getUnitPrice()), 120));
        table.getColumns().add(Tables.column("Available", Product::getQuantity, 90));
        table.getColumns().add(Tables.stockColumn(Product::getStockStatus));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, product) -> updateAddButton(product));
        updateAddButton(null);
    }

    // quantity picker, add button and cart count
    private HBox addBar() {
        quantity.setEditable(true);
        quantity.setPrefWidth(90);
        HBox bar = new HBox(10, new Label("Quantity"), quantity, addButton, cartSummary);
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // apply search, category filter and sort
    private void refresh() {
        List<Product> products = search.getText().isBlank() ? catalog.all() : catalog.search(search.getText());
        Category selected = category.getValue();
        products = products.stream()
                .filter(product -> selected == null || product.getCategory() == selected)
                .sorted(SORTS.get(sort.getValue()))
                .toList();
        table.getItems().setAll(products);
    }

    // add selected product to cart
    private void addSelected() {
        Product product = table.getSelectionModel().getSelectedItem();
        if (product == null) {
            message.showError("Select a product first");
            return;
        }
        try {
            cart.add(product, quantity.getValue());
            message.showSuccess("Added " + quantity.getValue() + " x " + product.getName() + " to your cart");
            updateCartSummary();
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }

    // enable add only for In Stock products
    private void updateAddButton(Product product) {
        addButton.setDisable(product == null || !product.isOrderable());
    }

    // cart item count label
    private void updateCartSummary() {
        cartSummary.setText("Cart: " + cart.itemCount() + " item(s)");
    }

    // category list cell showing "All categories" for null
    private static class CategoryCell extends ListCell<Category> {
        @Override
        protected void updateItem(Category item, boolean empty) {
            super.updateItem(item, empty);
            setText(empty ? null : item == null ? "All categories" : item.toString());
        }
    }
}
