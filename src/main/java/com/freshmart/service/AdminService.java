package com.freshmart.service;

import com.freshmart.model.Admin;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.persistence.Repository;
import com.freshmart.validation.PatternValidator;
import com.freshmart.validation.RequiredTextValidator;
import com.freshmart.validation.ValidationException;
import com.freshmart.validation.ValidationResult;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

// product, stock and admin account management
public class AdminService {

    private final ProductCatalog catalog;
    private final Repository<Product, String> products;
    private final AccountService accounts;

    public AdminService(ProductCatalog catalog, Repository<Product, String> products, AccountService accounts) {
        this.catalog = catalog;
        this.products = products;
        this.accounts = accounts;
    }

    // validate and add new product
    public Product addProduct(String id, String name, Category category, BigDecimal price, int quantity) {
        List<String> errors = checkProduct(name, category, price, quantity);
        ValidationResult idCheck = PatternValidator.productId().validate(id);
        if (!idCheck.isValid()) {
            errors.add(idCheck.getMessage());
        } else if (catalog.findById(id).isPresent()) {
            errors.add("Product ID " + id.trim().toUpperCase() + " already exists");
        }
        throwIfAny(errors);
        Product product = new Product(id, name.trim(), category, price, quantity);
        catalog.add(product);
        products.save(product);
        return product;
    }

    // validate and update product details
    public void updateProduct(String id, String name, Category category, BigDecimal price, int quantity) {
        Product product = existing(id);
        throwIfAny(checkProduct(name, category, price, quantity));
        Category oldCategory = product.getCategory();
        product.setName(name.trim());
        product.setCategory(category);
        product.setUnitPrice(price);
        product.setQuantity(quantity);
        catalog.reindex(product, oldCategory);
        products.save(product);
    }

    // remove product
    public void removeProduct(String id) {
        Product product = existing(id);
        catalog.remove(product.getId());
        products.delete(product.getId());
    }

    // update stock quantity; status follows automatically
    public void updateStock(String id, int quantity) {
        if (quantity < 0) {
            throw new ValidationException("Quantity cannot be negative");
        }
        Product product = existing(id);
        product.setQuantity(quantity);
        products.save(product);
    }

    // inventory for one category, or all when null
    public List<Product> inventory(Category category) {
        return category == null ? catalog.all() : catalog.byCategory(category);
    }

    // validate and create another admin
    public Admin createAdmin(String fullName, String email, char[] password) {
        List<String> errors = new ArrayList<>();
        addError(errors, new RequiredTextValidator("Full name").validate(fullName));
        addError(errors, PatternValidator.email().validate(email));
        addError(errors, PatternValidator.password().validate(new String(password)));
        if (accounts.emailTaken(email)) {
            errors.add("An account with this email already exists");
        }
        throwIfAny(errors);
        return (Admin) accounts.saveNew(new Admin(null, fullName.trim(), email.trim(), null), password);
    }

    // shared product field checks
    private List<String> checkProduct(String name, Category category, BigDecimal price, int quantity) {
        List<String> errors = new ArrayList<>();
        addError(errors, new RequiredTextValidator("Product name").validate(name));
        if (category == null) {
            errors.add("Select a category");
        }
        if (price == null || price.signum() <= 0) {
            errors.add("Enter a unit price greater than 0");
        }
        if (quantity < 0) {
            errors.add("Enter a quantity of 0 or more");
        }
        return errors;
    }

    // find product or fail
    private Product existing(String id) {
        return catalog.findById(id)
                .orElseThrow(() -> new ValidationException("No product with ID " + id));
    }

    // collect a failed result
    private void addError(List<String> errors, ValidationResult result) {
        if (!result.isValid()) {
            errors.add(result.getMessage());
        }
    }

    // throw when any errors were found
    private void throwIfAny(List<String> errors) {
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
