package com.freshmart.ui;

import com.freshmart.model.Customer;
import com.freshmart.model.Order;
import com.freshmart.service.OrderService;
import com.freshmart.util.Money;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

// customer order history with invoice and cancel
public class OrdersView {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final OrderService orders;
    private final Customer customer;
    private final TableView<Order> table = Tables.table("You have not placed any orders yet");
    private final Button invoiceButton = Forms.button("View invoice", event -> showInvoice());
    private final Button cancelButton = Forms.styled(Forms.button("Cancel order", event -> cancelSelected()), "danger");
    private final MessageBox message = new MessageBox();

    public OrdersView(OrderService orders, Customer customer) {
        this.orders = orders;
        this.customer = customer;
    }

    // build order history page
    public Node root() {
        setUpTable();
        HBox actions = new HBox(10, invoiceButton, cancelButton);
        actions.setAlignment(Pos.CENTER_LEFT);
        VBox page = Forms.styled(new VBox(Forms.title("My Orders"),
                Forms.subtitle("Orders can be cancelled until they are out for delivery."),
                message, table, actions), "content");
        VBox.setVgrow(table, Priority.ALWAYS);
        refresh();
        return page;
    }

    // order table columns
    private void setUpTable() {
        table.getColumns().add(Tables.column("Order #", Order::getId, 80));
        table.getColumns().add(Tables.column("Placed", (Order o) -> o.getCreatedAt().format(STAMP), 140));
        table.getColumns().add(Tables.column("Delivery date", Order::getDeliveryDate, 110));
        table.getColumns().add(Tables.column("Slot", Order::getSlot, 170));
        table.getColumns().add(Tables.column("Items", (Order o) -> o.getLines().size(), 60));
        table.getColumns().add(Tables.column("Final amount", (Order o) -> Money.format(o.getBill().finalAmount()), 130));
        table.getColumns().add(Tables.column("Status", Order::getStatus, 130));
        table.getSelectionModel().selectedItemProperty().addListener((obs, old, order) -> updateButtons(order));
    }

    // reload customer's orders
    private void refresh() {
        table.getItems().setAll(orders.historyFor(customer));
        updateButtons(null);
    }

    // enable buttons for the selected order
    private void updateButtons(Order order) {
        invoiceButton.setDisable(order == null);
        cancelButton.setDisable(order == null || !order.getStatus().isCancellable());
    }

    // open invoice for the selected order
    private void showInvoice() {
        Order order = table.getSelectionModel().getSelectedItem();
        InvoiceDialog.show(table.getScene().getWindow(), order.getId(), orders.buildInvoice(order, customer));
    }

    // cancel the selected order
    private void cancelSelected() {
        Order order = table.getSelectionModel().getSelectedItem();
        try {
            orders.cancel(order);
            message.showSuccess("Order #" + order.getId() + " cancelled. Stock has been returned.");
        } catch (IllegalStateException e) {
            message.showError(e.getMessage());
        }
        refresh();
    }
}
