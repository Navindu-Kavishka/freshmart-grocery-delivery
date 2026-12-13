package com.freshmart.service;

import com.freshmart.model.Category;
import com.freshmart.model.Product;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

// in-memory product list with ID and category indexes
public class ProductCatalog {

    private final List<Product> products = new ArrayList<>();
    private final Map<String, Product> byId = new HashMap<>();
    private final EnumMap<Category, List<Product>> byCategory = new EnumMap<>(Category.class);

    // set up empty category lists
    public ProductCatalog() {
        for (Category category : Category.values()) {
            byCategory.put(category, new ArrayList<>());
        }
    }

    // add product to list and indexes
    public void add(Product product) {
        if (byId.containsKey(product.getId())) {
            throw new IllegalArgumentException("Product ID already exists: " + product.getId());
        }
        products.add(product);
        byId.put(product.getId(), product);
        byCategory.get(product.getCategory()).add(product);
    }

    // remove product from list and indexes
    public void remove(String id) {
        Product product = byId.remove(id);
        if (product != null) {
            products.remove(product);
            byCategory.get(product.getCategory()).remove(product);
        }
    }

    // move product to its new category index
    public void reindex(Product product, Category oldCategory) {
        if (oldCategory != product.getCategory()) {
            byCategory.get(oldCategory).remove(product);
            byCategory.get(product.getCategory()).add(product);
        }
    }

    // search by product ID
    public Optional<Product> findById(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(byId.get(id.trim().toUpperCase(Locale.ROOT)));
    }

    // search by name, case-insensitive partial match
    public List<Product> searchByName(String text) {
        String needle = text == null ? "" : text.trim().toLowerCase(Locale.ROOT);
        List<Product> matches = new ArrayList<>();
        for (Product product : products) {
            if (product.getName().toLowerCase(Locale.ROOT).contains(needle)) {
                matches.add(product);
            }
        }
        return matches;
    }

    // search by ID first, then by name
    public List<Product> search(String text) {
        Optional<Product> exact = findById(text);
        return exact.map(List::of).orElseGet(() -> searchByName(text));
    }

    // products in one category
    public List<Product> byCategory(Category category) {
        return List.copyOf(byCategory.get(category));
    }

    // all products
    public List<Product> all() {
        return List.copyOf(products);
    }

    // products sorted by the given order
    public List<Product> sorted(Comparator<Product> order) {
        List<Product> copy = new ArrayList<>(products);
        copy.sort(order);
        return copy;
    }
}
