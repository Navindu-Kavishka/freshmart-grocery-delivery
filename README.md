# FreshMart Grocery Delivery System

CI6115 Programming III – Patterns and Algorithms, Coursework 2 (Kingston University / ESU).

A JavaFX desktop application in which customers register, browse and search groceries,
place delivery orders and receive invoices, and administrators manage products, stock and orders.

## Requirements
- JDK 21
- Maven 3.9+ (bundled with IntelliJ IDEA)

Maven downloads JavaFX 21, sqlite-jdbc and JUnit 5 on the first build.

## Run
```
mvn clean javafx:run
```
In IntelliJ IDEA, open the folder as a Maven project and run `com.freshmart.Launcher`.

## Test
```
mvn test
```

## First start
The program creates `data/freshmart.db`, seeds the product catalogue and one administrator:

| Role | Email | Password |
|---|---|---|
| Administrator | navindu.developer@gmail.com | Admin@123 |

Customers create their own accounts from **Create an account** on the login screen.
Further administrators are added by an administrator from **Admin Accounts**.
Delete `data/freshmart.db` to start again from the seeded data.

## Features
- **Customer:** register, log in, search by name or product ID, filter by category, sort, cart and
  checkout with a delivery date and slot, invoice saved as a text file, order history, cancel
  before dispatch, profile and password changes.
- **Administrator:** add and update products, inventory by category with stock status counts,
  move orders through Placed → Confirmed → Out for Delivery → Delivered, view any invoice,
  create administrator accounts.

## Business rules
| Category | Delivery fee (LKR) | Minimum order (LKR) | Discount | Tax |
|---|---|---|---|---|
| Vegetables | 300 | 2,000 | 5% | 5% |
| Fruits | 350 | 2,500 | 5% | 5% |
| Dairy | 400 | 3,000 | 8% | 8% |
| Household Essentials | 500 | 4,000 | 10% | 10% |

- The bill is the product total, less the category discount when the total is above LKR 10,000,
  plus one delivery fee (the highest among the order's categories), plus tax on the discounted value.
- The order must reach the highest minimum among its categories.
- Delivery is from the next day up to 14 days ahead, in a Morning, Afternoon or Evening slot.
- Passwords are stored as salted PBKDF2 hashes.

## Project layout
```
src/main/java/com/freshmart
├── Launcher, FreshMartApp, AppContext   start-up and object wiring
├── model         users, products, orders, bills, enumerations
├── rules         order rules behind the OrderRule interface
├── billing       five-step bill calculation
├── validation    field validators
├── service       accounts, catalogue, cart, orders, admin tasks
├── persistence   SQLite repositories and seed data
├── util          money formatting, password hashing
└── ui            JavaFX views and dialogs
src/test/java     JUnit 5 tests
```
