package com.freshmart.service;

import com.freshmart.billing.BillCalculator;
import com.freshmart.model.Bill;
import com.freshmart.model.Customer;
import com.freshmart.model.DeliverySlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.model.OrderStatus;
import com.freshmart.model.Product;
import com.freshmart.persistence.Repository;
import com.freshmart.rules.OrderRule;
import com.freshmart.util.Money;
import com.freshmart.validation.ValidationException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

// place, cancel and track delivery orders
public class OrderService {

    private static final DateTimeFormatter STAMP = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final List<OrderRule> rules;
    private final BillCalculator calculator;
    private final Repository<Order, String> orders;
    private final ProductCatalog catalog;
    private final Repository<Product, String> products;
    private final List<Order> allOrders;

    // load saved orders
    public OrderService(List<OrderRule> rules, BillCalculator calculator, Repository<Order, String> orders,
                        ProductCatalog catalog, Repository<Product, String> products) {
        this.rules = List.copyOf(rules);
        this.calculator = calculator;
        this.orders = orders;
        this.catalog = catalog;
        this.products = products;
        this.allOrders = new ArrayList<>(orders.findAll());
    }

    // check rules, bill, reduce stock and save the order
    public Order placeOrder(Customer customer, List<OrderLine> lines, LocalDate date, DeliverySlot slot) {
        Order order = new Order(customer.getId(), lines, date, slot);
        List<String> errors = checkRules(order);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        order.attachBill(calculator.calculate(order.getLines()));
        for (OrderLine line : order.getLines()) {
            changeStock(line, -line.getQuantity());
        }
        orders.save(order);
        allOrders.add(order);
        return order;
    }

    // run every order rule and collect errors
    public List<String> checkRules(Order order) {
        List<String> errors = new ArrayList<>();
        for (OrderRule rule : rules) {
            errors.addAll(rule.check(order));
        }
        return errors;
    }

    // cancel order and return its stock
    public void cancel(Order order) {
        order.cancel();
        for (OrderLine line : order.getLines()) {
            changeStock(line, line.getQuantity());
        }
        orders.save(order);
    }

    // customer's orders, newest first
    public List<Order> historyFor(Customer customer) {
        List<Order> history = new ArrayList<>();
        for (Order order : allOrders) {
            if (order.getCustomerId().equals(customer.getId())) {
                history.add(order);
            }
        }
        history.sort(Comparator.comparing(Order::getCreatedAt).reversed());
        return history;
    }

    // all orders, newest first
    public List<Order> allOrders() {
        List<Order> copy = new ArrayList<>(allOrders);
        copy.sort(Comparator.comparing(Order::getCreatedAt).reversed());
        return copy;
    }

    // admin status change
    public void advance(Order order, OrderStatus next) {
        if (next == OrderStatus.CANCELLED) {
            cancel(order);
            return;
        }
        order.moveTo(next);
        orders.save(order);
    }

    // reduce or restore stock for one line
    private void changeStock(OrderLine line, int change) {
        catalog.findById(line.getProductId()).ifPresent(product -> {
            if (change < 0) {
                product.reduceStock(-change);
            } else {
                product.restoreStock(change);
            }
            products.save(product);
        });
    }

    // invoice text with customer, products and bill
    public String buildInvoice(Order order, Customer customer) {
        StringBuilder text = new StringBuilder();
        invoiceHeader(text, order, customer);
        invoiceLines(text, order);
        invoiceTotals(text, order.getBill());
        return text.toString();
    }

    // invoice header and customer details
    private void invoiceHeader(StringBuilder text, Order order, Customer customer) {
        text.append("FreshMart Grocery Delivery - Invoice\n");
        text.append("=".repeat(72)).append('\n');
        text.append("Order #").append(order.getId())
            .append("    Placed: ").append(order.getCreatedAt().format(STAMP))
            .append("    Status: ").append(order.getStatus()).append('\n');
        text.append("Delivery: ").append(order.getDeliveryDate()).append(", ").append(order.getSlot()).append("\n\n");
        text.append("Customer: ").append(customer.getFullName()).append('\n');
        text.append("NIC: ").append(customer.getNic()).append("    Phone: ").append(customer.getContactNumber()).append('\n');
        text.append("Email: ").append(customer.getEmail()).append('\n');
        text.append("Address: ").append(customer.getDeliveryAddress()).append("\n\n");
    }

    // invoice product table
    private void invoiceLines(StringBuilder text, Order order) {
        String row = "%-8s %-24s %-20s %12s %4s%n";
        text.append(String.format(row, "ID", "Product", "Category", "Unit Price", "Qty"));
        text.append("-".repeat(72)).append('\n');
        for (OrderLine line : order.getLines()) {
            text.append(String.format(row, line.getProductId(), line.getProductName(), line.getCategory(),
                    Money.format(line.getUnitPrice()), line.getQuantity()));
        }
        text.append("-".repeat(72)).append('\n');
    }

    // invoice bill totals
    private void invoiceTotals(StringBuilder text, Bill bill) {
        String row = "%-30s %20s%n";
        text.append(String.format(row, "Product total", Money.format(bill.productTotal())));
        text.append(String.format(row, "Discount", "- " + Money.format(bill.discount())));
        text.append(String.format(row, "Delivery fee", Money.format(bill.deliveryFee())));
        text.append(String.format(row, "Tax", Money.format(bill.tax())));
        text.append(String.format(row, "Final payable amount", Money.format(bill.finalAmount())));
    }
}
