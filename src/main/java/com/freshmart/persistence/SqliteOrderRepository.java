package com.freshmart.persistence;

import com.freshmart.model.Bill;
import com.freshmart.model.Category;
import com.freshmart.model.DeliverySlot;
import com.freshmart.model.Order;
import com.freshmart.model.OrderLine;
import com.freshmart.model.OrderStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

// order and order line storage in sqlite
public class SqliteOrderRepository implements Repository<Order, String> {

    private static final String INSERT_ORDER = """
        INSERT INTO orders (customer_id, delivery_date, slot, status, created_at,
            product_total, discount, delivery_fee, tax, final_amount)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String INSERT_LINE = """
        INSERT INTO order_lines (order_id, product_id, product_name, category, unit_price, quantity)
        VALUES (?, ?, ?, ?, ?, ?)""";

    private final Database db;

    public SqliteOrderRepository(Database db) {
        this.db = db;
    }

    // load all orders with their lines
    @Override
    public List<Order> findAll() {
        try (Connection c = db.connection()) {
            Map<String, List<OrderLine>> lines = loadLines(c);
            List<Order> orders = new ArrayList<>();
            try (PreparedStatement ps = c.prepareStatement("SELECT * FROM orders ORDER BY id");
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(map(rs, lines.getOrDefault(rs.getString("id"), List.of())));
                }
            }
            return orders;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load orders", e);
        }
    }

    // find order by ID
    @Override
    public Optional<Order> findById(String id) {
        return findAll().stream().filter(order -> order.getId().equals(id)).findFirst();
    }

    // insert new order or update status of existing one
    @Override
    public Order save(Order order) {
        try (Connection c = db.connection()) {
            if (order.getId() == null) {
                insert(c, order);
            } else {
                updateStatus(c, order);
            }
            return order;
        } catch (SQLException e) {
            throw new DataAccessException("Could not save order", e);
        }
    }

    // delete order and its lines
    @Override
    public void delete(String id) {
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement("DELETE FROM orders WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete order " + id, e);
        }
    }

    // insert order and lines in one transaction
    private void insert(Connection c, Order order) throws SQLException {
        c.setAutoCommit(false);
        try {
            String id = insertOrder(c, order);
            insertLines(c, id, order.getLines());
            c.commit();
            order.assignId(id);
        } catch (SQLException e) {
            c.rollback();
            throw e;
        }
    }

    // insert order row and return its ID
    private String insertOrder(Connection c, Order order) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT_ORDER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, order.getCustomerId());
            ps.setString(2, order.getDeliveryDate().toString());
            ps.setString(3, order.getSlot().name());
            ps.setString(4, order.getStatus().name());
            ps.setString(5, order.getCreatedAt().toString());
            bindBill(ps, order.getBill());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return String.valueOf(keys.getLong(1));
            }
        }
    }

    // bill columns 6-10
    private void bindBill(PreparedStatement ps, Bill bill) throws SQLException {
        ps.setString(6, bill == null ? null : bill.productTotal().toPlainString());
        ps.setString(7, bill == null ? null : bill.discount().toPlainString());
        ps.setString(8, bill == null ? null : bill.deliveryFee().toPlainString());
        ps.setString(9, bill == null ? null : bill.tax().toPlainString());
        ps.setString(10, bill == null ? null : bill.finalAmount().toPlainString());
    }

    // insert all order lines
    private void insertLines(Connection c, String orderId, List<OrderLine> lines) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT_LINE)) {
            for (OrderLine line : lines) {
                ps.setString(1, orderId);
                ps.setString(2, line.getProductId());
                ps.setString(3, line.getProductName());
                ps.setString(4, line.getCategory().name());
                ps.setString(5, line.getUnitPrice().toPlainString());
                ps.setInt(6, line.getQuantity());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // update order status
    private void updateStatus(Connection c, Order order) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE orders SET status = ? WHERE id = ?")) {
            ps.setString(1, order.getStatus().name());
            ps.setString(2, order.getId());
            ps.executeUpdate();
        }
    }

    // load all lines grouped by order ID
    private Map<String, List<OrderLine>> loadLines(Connection c) throws SQLException {
        Map<String, List<OrderLine>> lines = new HashMap<>();
        try (PreparedStatement ps = c.prepareStatement("SELECT * FROM order_lines");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                OrderLine line = new OrderLine(rs.getString("product_id"), rs.getString("product_name"),
                        Category.valueOf(rs.getString("category")),
                        new BigDecimal(rs.getString("unit_price")), rs.getInt("quantity"));
                lines.computeIfAbsent(rs.getString("order_id"), key -> new ArrayList<>()).add(line);
            }
        }
        return lines;
    }

    // row to order
    private Order map(ResultSet rs, List<OrderLine> lines) throws SQLException {
        return new Order(rs.getString("id"), rs.getString("customer_id"), lines,
                LocalDate.parse(rs.getString("delivery_date")),
                DeliverySlot.valueOf(rs.getString("slot")),
                OrderStatus.valueOf(rs.getString("status")),
                LocalDateTime.parse(rs.getString("created_at")), mapBill(rs));
    }

    // bill columns to bill
    private Bill mapBill(ResultSet rs) throws SQLException {
        String total = rs.getString("product_total");
        if (total == null) {
            return null;
        }
        return new Bill(new BigDecimal(total), new BigDecimal(rs.getString("discount")),
                new BigDecimal(rs.getString("delivery_fee")), new BigDecimal(rs.getString("tax")),
                new BigDecimal(rs.getString("final_amount")));
    }
}
