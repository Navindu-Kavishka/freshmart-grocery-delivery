package com.freshmart.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// sqlite connection and schema setup
public class Database {

    // table definitions
    private static final String[] SCHEMA = {
        """
        CREATE TABLE IF NOT EXISTS users (
            id               INTEGER PRIMARY KEY AUTOINCREMENT,
            role             TEXT NOT NULL,
            full_name        TEXT NOT NULL,
            email            TEXT NOT NULL UNIQUE,
            password_hash    TEXT NOT NULL,
            nic              TEXT UNIQUE,
            contact_number   TEXT,
            delivery_address TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS products (
            id         TEXT PRIMARY KEY,
            name       TEXT NOT NULL,
            category   TEXT NOT NULL,
            unit_price TEXT NOT NULL,
            quantity   INTEGER NOT NULL
        )""",
        """
        CREATE TABLE IF NOT EXISTS orders (
            id            INTEGER PRIMARY KEY AUTOINCREMENT,
            customer_id   TEXT NOT NULL,
            delivery_date TEXT NOT NULL,
            slot          TEXT NOT NULL,
            status        TEXT NOT NULL,
            created_at    TEXT NOT NULL,
            product_total TEXT,
            discount      TEXT,
            delivery_fee  TEXT,
            tax           TEXT,
            final_amount  TEXT
        )""",
        """
        CREATE TABLE IF NOT EXISTS order_lines (
            order_id     INTEGER NOT NULL REFERENCES orders(id) ON DELETE CASCADE,
            product_id   TEXT NOT NULL,
            product_name TEXT NOT NULL,
            category     TEXT NOT NULL,
            unit_price   TEXT NOT NULL,
            quantity     INTEGER NOT NULL
        )"""
    };

    private final String url;

    // database in the given file
    public Database(Path file) {
        createFolder(file);
        this.url = "jdbc:sqlite:" + file.toAbsolutePath();
    }

    // open a new connection
    public Connection connection() throws SQLException {
        Connection connection = DriverManager.getConnection(url);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    // create tables if missing
    public void init() {
        try (Connection connection = connection(); Statement statement = connection.createStatement()) {
            for (String table : SCHEMA) {
                statement.execute(table);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Could not create database tables", e);
        }
    }

    // create parent folder for the db file
    private static void createFolder(Path file) {
        Path folder = file.toAbsolutePath().getParent();
        try {
            Files.createDirectories(folder);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not create folder " + folder, e);
        }
    }
}
