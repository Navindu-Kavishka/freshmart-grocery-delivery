package com.freshmart.persistence;

import com.freshmart.model.Admin;
import com.freshmart.model.Category;
import com.freshmart.model.Product;
import com.freshmart.model.User;
import com.freshmart.util.PasswordHasher;

import java.math.BigDecimal;

// first-run data: default admin and sample products
public class DataSeeder {

    public static final String ADMIN_EMAIL = "navindu.developer@gmail.com";
    private static final String ADMIN_PASSWORD = "Admin@123";

    private final Repository<User, String> users;
    private final Repository<Product, String> products;

    public DataSeeder(Repository<User, String> users, Repository<Product, String> products) {
        this.users = users;
        this.products = products;
    }

    // seed empty tables only
    public void seedIfEmpty() {
        if (users.findAll().isEmpty()) {
            seedAdmin();
        }
        if (products.findAll().isEmpty()) {
            seedProducts();
        }
    }

    // default admin account
    private void seedAdmin() {
        String hash = PasswordHasher.hash(ADMIN_PASSWORD.toCharArray());
        users.save(new Admin(null, "FreshMart Admin", ADMIN_EMAIL, hash));
    }

    // sample products for each category
    private void seedProducts() {
        add("VEG001", "Carrot 1kg", Category.VEGETABLES, "450", 60);
        add("VEG002", "Beans 500g", Category.VEGETABLES, "380", 40);
        add("VEG003", "Leeks 500g", Category.VEGETABLES, "320", 8);
        add("VEG004", "Pumpkin 1kg", Category.VEGETABLES, "220", 0);
        add("FRU001", "Banana (Ambul) 1kg", Category.FRUITS, "420", 50);
        add("FRU002", "Papaya 1kg", Category.FRUITS, "300", 35);
        add("FRU003", "Mango (TJC) 1kg", Category.FRUITS, "900", 6);
        add("DAI001", "Fresh Milk 1L", Category.DAIRY, "520", 45);
        add("DAI002", "Yoghurt 80g", Category.DAIRY, "90", 120);
        add("DAI003", "Cheddar Cheese 200g", Category.DAIRY, "1450", 0);
        add("HOU001", "Dishwash Liquid 500ml", Category.HOUSEHOLD_ESSENTIALS, "650", 30);
        add("HOU002", "Laundry Powder 1kg", Category.HOUSEHOLD_ESSENTIALS, "980", 25);
        add("HOU003", "Toilet Paper 4 rolls", Category.HOUSEHOLD_ESSENTIALS, "720", 9);
    }

    // save one sample product
    private void add(String id, String name, Category category, String price, int quantity) {
        products.save(new Product(id, name, category, new BigDecimal(price), quantity));
    }
}
