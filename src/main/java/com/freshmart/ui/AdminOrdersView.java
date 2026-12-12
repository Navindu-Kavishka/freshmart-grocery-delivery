package com.freshmart.ui;

import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.model.OrderStatus;
import com.freshmart.service.AccountService;
import com.freshmart.service.OrderService;
import com.freshmart.util.Money;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

// all customer orders with status updates
public class AdminOrdersView {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final OrderService orders;
    private final AccountService accounts;
    private final TableView<Order> table = Tables.table("No orders yet");
    private final ComboBox<OrderStatus> nextStatus = new ComboBox<>();
    private final Button updateButton = Forms.primary("Update status", event -> updateStatus());
    private final Button invoiceButton = Forms.button("View invoice", event -> showInvoice());
    private final MessageBox message = new MessageBox();

    public AdminOrdersView(OrderService orders, AccountService accounts) {
        this.orders = orders;
        this.accounts = accounts;
    }

    // build orders page
    public Node root() {
        setUpTable();
        nextStatus.setPromptText("Next status");
        HBox actions = new HBox(10, new Label("Move to"), nextStatus, updateButton, invoiceButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox page = Forms.styled(new VBox(Forms.title("Customer Orders"),
                Forms.subtitle("Placed → Confirmed → Out for Delivery → Delivered. Cancelling returns stock."),
                message, table, actions), "content");
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
        return page;
    }

    // order table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("Order #", Order::getId, 70));
        table.getColumns().add(Tables.column("Customer", this::customerName, 160));
        table.getColumns().add(Tables.column("Placed", (Order o) -> o.getCreatedAt().format(STAMP), 130));
        table.getColumns().add(Tables.column("Delivery", (Order o) -> o.getDeliveryDate() + ", " + o.getSlot(), 230));
        table.getColumns().add(Tables.column("Final amount", (Order o) -> Money.format(o.getBill().finalAmount()), 120));
        table.getColumns().add(Tables.column("Status", Order::getStatus, 120));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, order) -> updateActions(order));
    }

    // customer name for an order
    private String customerName(Order order) {
        return accounts.customerById(order.getCustomerId()).map(Customer::getFullName).orElse("Unknown");
    }

    // reload orders
    private void refresh() {
        table.getItems().setAll(orders.allOrders());
        updateActions(null);
    }

    // allowed next statuses for the selected order
    private void updateActions(Order order) {
        nextStatus.getItems().clear();
        if (order != null) {
            for (OrderStatus status : OrderStatus.values()) {
                if (order.getStatus().canMoveTo(status)) {
                    nextStatus.getItems().add(status);
                }
            }
            nextStatus.getSelectionModel().selectFirst();
        }
        updateButton.setDisable(nextStatus.getItems().isEmpty());
        nextStatus.setDisable(nextStatus.getItems().isEmpty());
        invoiceButton.setDisable(order == null);
    }

    // apply chosen status
    private void updateStatus() {
        Order order = table.getSelectionModel().getSelectedItem();
        OrderStatus next = nextStatus.getValue();
        try {
            orders.advance(order, next);
            message.showSuccess("Order #" + order.getId() + " is now " + order.getStatus());
        } catch (IllegalStateException e) {
            message.showError(e.getMessage());
        }
        table.refresh();
        updateActions(order);
    }

    // open invoice for the selected order
    private void showInvoice() {
        Order order = table.getSelectionModel().getSelectedItem();
        accounts.customerById(order.getCustomerId()).ifPresentOrElse(
                customer -> InvoiceDialog.show(table.getScene().getWindow(), order.getId(), orders.buildInvoice(order, customer)),
                () -> message.showError("Customer for order #" + order.getId() + " was not found"));
    }
}
