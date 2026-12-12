package com.freshmart.ui;

import com.freshmart.billing.BillCalculator;
import com.freshmart.model.Bill;
import com.freshmart.model.Customer;
import com.freshmart.model.DeliverySlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.rules.DeliveryDateRule;
import com.freshmart.service.OrderService;
import com.freshmart.service.ProductCatalog;
import com.freshmart.util.Money;
import com.freshmart.validation.ValidationException;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TableView;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

// cart review, delivery choice, bill preview and place order
public class CheckoutView {

    private final ProductCatalog catalog;
    private final ShoppingCart cart;
    private final BillCalculator calculator;
    private final OrderService orders;
    private final Customer customer;
    private final Clock clock;
    private final TableView<OrderLine> table = Tables.table("Your cart is empty. Add products from the Shop page.");
    private final Spinner<Integer> quantity = new Spinner<>(1, 99, 1);
    private final DatePicker date = new DatePicker();
    private final ComboBox<DeliverySlot> slot = new ComboBox<>();
    private final GridPane billGrid = Forms.grid();
    private final Label minimumHint = Forms.hint("");
    private final MessageBox message = new MessageBox();

    public CheckoutView(ProductCatalog catalog, ShoppingCart cart, BillCalculator calculator,
                        OrderService orders, Customer customer, Clock clock) {
        this.catalog = catalog;
        this.cart = cart;
        this.calculator = calculator;
        this.orders = orders;
        this.customer = customer;
        this.clock = clock;
    }

    // build checkout page
    public Node root() {
        setUpTable();
        VBox left = new VBox(10, table, cartActions());
        VBox.setVgrow(table, Priority.ALWAYS);
        HBox.setHgrow(left, Priority.ALWAYS);
        HBox body = new HBox(16, left, sidePanel());
        VBox.setVgrow(body, Priority.ALWAYS);
        VBox page = Forms.styled(new VBox(Forms.title("Cart & Checkout"),
                Forms.subtitle("Review your items, choose a delivery date and slot, then place your order."),
                message, body), "content");
        refresh();
        return page;
    }

    // cart table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("Product", OrderLine::getProductName, 200));
        table.getColumns().add(Tables.column("Category", OrderLine::getCategory, 150));
        table.getColumns().add(Tables.column("Unit price", (OrderLine l) -> Money.format(l.getUnitPrice()), 110));
        table.getColumns().add(Tables.column("Qty", OrderLine::getQuantity, 60));
        table.getColumns().add(Tables.column("Line total", (OrderLine l) -> Money.format(l.lineTotal()), 120));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, line) -> {
            if (line != null) {
                quantity.getValueFactory().setValue(line.getQuantity());
            }
        });
    }

    // update quantity and remove buttons
    private HBox cartActions() {
        quantity.setEditable(true);
        quantity.setPrefWidth(90);
        HBox bar = new HBox(10, new Label("Quantity"), quantity,
                Forms.button("Update quantity", event -> updateQuantity()),
                Forms.button("Remove item", event -> removeSelected()));
        bar.setAlignment(Pos.CENTER_LEFT);
        return bar;
    }

    // delivery choice, bill and place order button
    private VBox sidePanel() {
        LocalDate today = LocalDate.now(clock);
        date.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate day, boolean empty) {
                super.updateItem(day, empty);
                setDisable(empty || !day.isAfter(today) || day.isAfter(today.plusDays(DeliveryDateRule.MAX_DAYS_AHEAD)));
            }
        });
        date.setPromptText("Choose a date");
        slot.getItems().addAll(DeliverySlot.values());
        slot.setPromptText("Choose a time slot");
        slot.setMaxWidth(Double.MAX_VALUE);
        date.setMaxWidth(Double.MAX_VALUE);
        GridPane delivery = Forms.grid();
        Forms.row(delivery, "Delivery date", date);
        Forms.row(delivery, "Time slot", slot);

        Button place = Forms.primary("Place order", event -> placeOrder());
        place.setMaxWidth(Double.MAX_VALUE);
        VBox panel = Forms.card(420, Forms.styled(new Label("Delivery"), "field-label"), delivery,
                Forms.hint("Next-day delivery or later, up to " + DeliveryDateRule.MAX_DAYS_AHEAD + " days ahead."),
                Forms.styled(new Label("Bill summary"), "field-label"), billGrid, minimumHint, place);
        panel.setMinWidth(400);
        return panel;
    }

    // reload cart lines and bill
    private void refresh() {
        List<OrderLine> lines = cart.lines(catalog);
        table.getItems().setAll(lines);
        billGrid.getChildren().clear();
        if (lines.isEmpty()) {
            minimumHint.setText("");
            Forms.row(billGrid, "Final payable", new Label(Money.format(BigDecimal.ZERO)));
            return;
        }
        showBill(calculator.calculate(lines));
        showMinimum(lines);
    }

    // bill rows
    private void showBill(Bill bill) {
        Forms.row(billGrid, "Product total", new Label(Money.format(bill.productTotal())));
        Forms.row(billGrid, "Discount", new Label("- " + Money.format(bill.discount())));
        Forms.row(billGrid, "Delivery fee", new Label(Money.format(bill.deliveryFee())));
        Forms.row(billGrid, "Tax", new Label(Money.format(bill.tax())));
        Forms.row(billGrid, "Final payable", Forms.styled(new Label(Money.format(bill.finalAmount())), "field-label"));
    }

    // minimum order hint for the cart
    private void showMinimum(List<OrderLine> lines) {
        BigDecimal minimum = BigDecimal.ZERO;
        for (OrderLine line : lines) {
            minimum = minimum.max(line.getCategory().getMinimumOrder());
        }
        minimumHint.setText("Minimum order for these categories: " + Money.format(minimum)
                + ". Discounts apply above LKR 10,000.00.");
    }

    // change quantity of the selected line
    private void updateQuantity() {
        OrderLine line = table.getSelectionModel().getSelectedItem();
        if (line == null) {
            message.showError("Select an item in the cart first");
            return;
        }
        try {
            catalog.findById(line.getProductId()).ifPresent(p -> cart.setQuantity(p, quantity.getValue()));
            message.clear();
            refresh();
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }

    // remove selected line
    private void removeSelected() {
        OrderLine line = table.getSelectionModel().getSelectedItem();
        if (line == null) {
            message.showError("Select an item in the cart first");
            return;
        }
        cart.remove(line.getProductId());
        message.clear();
        refresh();
    }

    // place order and show invoice
    private void placeOrder() {
        try {
            Order order = orders.placeOrder(customer, cart.lines(catalog), date.getValue(), slot.getValue());
            cart.clear();
            refresh();
            message.showSuccess("Order #" + order.getId() + " placed. Final amount "
                    + Money.format(order.getBill().finalAmount()) + ".");
            InvoiceDialog.show(table.getScene().getWindow(), order.getId(), orders.buildInvoice(order, customer));
        } catch (ValidationException e) {
            message.showErrors(e.getErrors());
        }
    }
}
