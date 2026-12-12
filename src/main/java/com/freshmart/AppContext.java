package com.freshmart;

import com.freshmart.billing.BillCalculator;
import com.freshmart.persistence.DataSeeder;
import com.freshmart.persistence.Database;
import com.freshmart.persistence.SqliteOrderRepository;
import com.freshmart.persistence.SqliteProductRepository;
import com.freshmart.persistence.SqliteUserRepository;
import com.freshmart.rules.AllInStockRule;
import com.freshmart.rules.DeliveryDateRule;
import com.freshmart.rules.MinimumOrderRule;
import com.freshmart.rules.NotEmptyRule;
import com.freshmart.service.AccountService;
import com.freshmart.service.AdminService;
import com.freshmart.service.OrderService;
import com.freshmart.service.ProductCatalog;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;

// builds and holds the shared services
public class AppContext {

    private final Clock clock;
    private final ProductCatalog catalog = new ProductCatalog();
    private final BillCalculator calculator = new BillCalculator();
    private final AccountService accounts;
    private final OrderService orders;
    private final AdminService admin;

    // set up database, seed data and services
    public AppContext(Path dbFile, Clock clock) {
        this.clock = clock;
        Database db = new Database(dbFile);
        db.init();
        SqliteUserRepository userRepo = new SqliteUserRepository(db);
        SqliteProductRepository productRepo = new SqliteProductRepository(db);
        new DataSeeder(userRepo, productRepo).seedIfEmpty();
        productRepo.findAll().forEach(catalog::add);

        accounts = new AccountService(userRepo);
        orders = new OrderService(List.of(new NotEmptyRule(), new AllInStockRule(catalog),
                new MinimumOrderRule(), new DeliveryDateRule(clock)),
                calculator, new SqliteOrderRepository(db), catalog, productRepo);
        admin = new AdminService(catalog, productRepo, accounts);
    }

    // service getters
    public Clock clock() {
        return clock;
    }

    public ProductCatalog catalog() {
        return catalog;
    }

    public BillCalculator calculator() {
        return calculator;
    }

    public AccountService accounts() {
        return accounts;
    }

    public OrderService orders() {
        return orders;
    }

    public AdminService admin() {
        return admin;
    }
}
