package com.freshmart.persistence;

import com.freshmart.model.Admin;
import com.freshmart.model.Customer;
import com.freshmart.model.Role;
import com.freshmart.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

// customer and admin storage in sqlite
public class SqliteUserRepository implements Repository<User, String> {

    private static final String INSERT = """
        INSERT INTO users (role, full_name, email, password_hash, nic, contact_number, delivery_address)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE = """
        UPDATE users SET role = ?, full_name = ?, email = ?, password_hash = ?, nic = ?,
            contact_number = ?, delivery_address = ? WHERE id = ?""";

    private final Database db;

    public SqliteUserRepository(Database db) {
        this.db = db;
    }

    // load all users
    @Override
    public List<User> findAll() {
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM users");
             ResultSet rs = ps.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (rs.next()) {
                users.add(map(rs));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Could not load users", e);
        }
    }

    // find user by ID
    @Override
    public Optional<User> findById(String id) {
        try (Connection c = db.connection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM users WHERE id = ?")) {
            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not load user " + id, e);
        }
    }

    // insert new user or update existing one
    @Override
    public User save(User user) {
        try (Connection c = db.connection()) {
            if (user.getId() == null) {
                insert(c, user);
            } else {
                update(c, user);
            }
            return user;
        } catch (SQLException e) {
            throw new DataAccessException("Could not save user " + user.getEmail(), e);
        }
    }

    // delete user
    @Override
    public void delete(String id) {
        try (Connection c = db.connection(); PreparedStatement ps = c.prepareStatement("DELETE FROM users WHERE id = ?")) {
            ps.setString(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Could not delete user " + id, e);
        }
    }

    // insert and take the generated ID
    private void insert(Connection c, User user) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT, Statement.RETURN_GENERATED_KEYS)) {
            bind(ps, user);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                user.assignId(String.valueOf(keys.getLong(1)));
            }
        }
    }

    // update existing row
    private void update(Connection c, User user) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(UPDATE)) {
            bind(ps, user);
            ps.setString(8, user.getId());
            ps.executeUpdate();
        }
    }

    // fill user columns
    private void bind(PreparedStatement ps, User user) throws SQLException {
        ps.setString(1, user.getRole().name());
        ps.setString(2, user.getFullName());
        ps.setString(3, user.getEmail());
        ps.setString(4, user.getPasswordHash());
        Customer customer = user instanceof Customer cust ? cust : null;
        ps.setString(5, customer == null ? null : customer.getNic());
        ps.setString(6, customer == null ? null : customer.getContactNumber());
        ps.setString(7, customer == null ? null : customer.getDeliveryAddress());
    }

    // row to customer or admin
    private User map(ResultSet rs) throws SQLException {
        String id = rs.getString("id");
        String name = rs.getString("full_name");
        String email = rs.getString("email");
        String hash = rs.getString("password_hash");
        if (Role.valueOf(rs.getString("role")) == Role.ADMIN) {
            return new Admin(id, name, email, hash);
        }
        return new Customer(id, name, email, hash, rs.getString("nic"),
                rs.getString("contact_number"), rs.getString("delivery_address"));
    }
}
