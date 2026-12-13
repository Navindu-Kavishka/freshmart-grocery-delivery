package com.freshmart.persistence;

import com.freshmart.model.Category;
import com.freshmart.model.Product;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// product storage in sqlite
public class SqliteProductRepository implements Repository<Product, String> {

    private static final String UPSERT = """
        INSERT INTO products (id, name, category, unit_price, quantity) VALUES (?, ?, ?, ?, ?)
        ON CONFLICT(id) DO UPDATE SET name = excluded.name, category = excluded.category,
            unit_price = excluded.unit_price, quantity = excluded.quantity""";

    private final Database db;

    public SqliteProductRepository(Database db) {
        this.db = db;
    }

    // load all products
    @Override
    public List<Product> findAll() {
        String sql = "SELECT * FROM products ORDER BY id";
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Product> products = new ArrayList<>();
            while (rs.next()) {
                products.add(map(rs));
            }
            return products;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load products", e);
        }
    }

    // find product by ID
    @Override
    public Optional<Product> findById(String id) {
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load product " + id, e);
        }
    }

    // insert or update product
    @Override
    public Product save(Product product) {
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement(UPSERT)) {
            ps.setString(1, product.getId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getCategory().name());
            ps.setString(4, product.getUnitPrice().toPlainString());
            ps.setInt(5, product.getQuantity());
            ps.executeUpdate();
            return product;
        } catch (SQLException e) {
            throw new DataAccessException("Could not save product " + product.getId(), e);
        }
    }

    // delete product
    @Override
    public void delete(String id) {
        try (Connection c = db.connection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM products WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete product " + id, e);
        }
    }

    // row to product
    private Product map(ResultSet rs) throws SQLException {
        return new Product(rs.getString("id"), rs.getString("name"),
                Category.valueOf(rs.getString("category")),
                new BigDecimal(rs.getString("unit_price")), rs.getInt("quantity"));
    }
}
