# CMPE343 - Terminal E-Commerce Application

A terminal-based e-commerce simulation built with **Java 21 (Maven)** and **MySQL**, developed by **Group 21** for the **CMPE343** course. The project implements role-based access control, Object-Oriented Programming (OOP) principles, the Command pattern for undoable actions, and a relational database backend.

## Table of Contents

* [Team Members & Responsibilities](#team-members--responsibilities)
* [Project Overview](#project-overview)
* [Key Features & Module Breakdown](#key-features--module-breakdown)
  * [Part A: Authentication & Role-Based Access Control (Onat Uzun)](#part-a-authentication--role-based-access-control-onat-uzun)
  * [Part B: Product & Catalog Management (Emir Gürman)](#part-b-product--catalog-management-emir-g%C3%BCrman)
  * [Part C: Cart, Coupons, Checkout & Ratings (Uğur Emre Çelik)](#part-c-cart-coupons-checkout--ratings-u%C4%9Fur-emre-%C3%A7elik)
  * [Part D: Role Menus, Account Settings & Undo System (Bedirhan Kartal)](#part-d-role-menus-account-settings--undo-system-bedirhan-kartal)
* [Architecture & Design Patterns](#architecture--design-patterns)
* [Database Schema](#database-schema)
* [Prerequisites](#prerequisites)
* [Step-by-Step Setup & Execution](#step-by-step-setup--execution)
* [Demo / Test Accounts](#demo--test-accounts)

## Team Members & Responsibilities

**Group Number:** Group 21

| Full Name | Student ID | Assigned Modules & Responsibilities |
| :--- | :--- | :--- |
| **Onat Uzun** | `20231701019` | Database connection (`DatabaseConnection`), database export (`ecommerce_db.sql`), authentication (`AuthService`, `PasswordHasher`), user hierarchy (`User`, `Customer`, `Seller`, `Admin`), `Main`, `InputHelper`, `ConsoleColors`, `Animation` |
| **Emir Gürman** | `20241701039` | Product hierarchy (`Product`, `HomeFurniture`, `StationeryOffice`, `Electronics`, `Category`, `ProductCondition`), `ProductDAO`, `ProductMenu`, `SellerProductMenu`, seller sales history and statistics (`SellerSales`) |
| **Uğur Emre Çelik** | `20231701074` | Cart (`CartItem`, `CartDAO`, `CartMenu`), totals and shipping (`CartSummary`, `ShippingPolicy`), checkout (`CheckoutService`, `CheckoutException`, `PurchaseHistory`), coupons and wheel (`Coupon`, `PercentageCoupon`, `FixedAmountCoupon`, `CouponDAO`, `CouponWheel`), rating (`RatingDAO`, `RatingMenu`), menu integration (`CustomerOperations`, `MenuRouter`) |
| **Bedirhan Kartal** | `20231710003` | Role menus (`CustomerMenu`, `SellerMenu`, `AdminMenu`), account settings (`AccountSettings`, `UserDAO`), undo system (`Command`, `AccountUpdateCommand`, `SellerApplicationReviewCommand`, `UndoManager`), seller applications (`SellerApplicationDAO`), `AdminStatisticsDAO` |

## Project Overview

This application simulates an end-to-end e-commerce platform inside a command-line interface. Users can register, authenticate securely, browse products across three fixed categories, manage their shopping cart, spin a reward wheel to earn discount coupons, place Cash on Delivery (COD) orders, rate purchased items, and undo recent profile or administrative actions.

## Key Features & Module Breakdown

### Part A: Authentication & Role-Based Access Control (Onat Uzun)

* **Secure Password Storage:** Passwords are hashed using **BCrypt** (`org.mindrot:jbcrypt`) via `PasswordHasher` before being persisted in MySQL. Plain-text passwords are never stored.
* **User Registration & Login:** Handled by `AuthService` with input validation, email format verification, and password byte-length checks.
* **Role-Based Capabilities:**
  * **Customer:** Customers can browse, search, and sort products, manage their cart, use percentage or fixed coupons, and place COD orders. They can also spin the reward wheel after checkout, review purchased items, update account settings, and apply to become a seller.
  * **Seller:** Sellers get all customer features, plus they can add, edit, and soft-delete their own listings, and view their sales history and stats (`SellerSales`).
  * **Admin:** Admins get all customer features, plus they can approve or reject pending seller applications, view read-only lists of all users and products, and check system-wide stats (`AdminStatisticsDAO`).

**OOP Concepts Used in Part A:**
* **Abstraction:** `User` serves as the base abstraction representing common user attributes and identity.
* **Inheritance:** `Customer` extends `User`, while `Seller` and `Admin` extend `Customer` to inherit base shopping capabilities.
* **Polymorphism:** Each subclass overrides `getRole()` to dynamically determine role-based routing and permissions.
* **Encapsulation:** User credentials and profile fields are encapsulated with controlled accessors and BCrypt hashing utilities.

### Part B: Product & Catalog Management (Emir Gürman)

* **Product Categories:** Products are divided into three different categories: `Electronics`, `Home and Furniture`, and `Stationery and Office`.
* **Product Listing:** A screen where users can list and view products (`ProductMenu`).
* **Product Search:** A search section where users can search for products by keyword.
* **Product Sorting:** Users can find products in different ways by sorting them by name, price, rating, and stock quantity in ascending or descending order.
* **Product Condition:** Products are divided into two conditions: `NEW` and `SECOND_HAND`.
* **Seller Product Management:** Sellers can manage their products by using the available menu options (`SellerProductMenu`).
* **Ownership Control:** Sellers can only manage, update, or delete their own products.
* **Soft Deletion:** Instead of being completely deleted, products are marked as inactive (`is_active = FALSE`) to preserve past order records.
* **Input Validation:** Incorrect values (such as negative prices, invalid VAT rates, or negative stock) are not accepted, and an invalid input message is displayed.
* **Sales History:** Sellers can view a screen that shows their previous sales (`SellerSales`).
* **Sales Statistics:** Sellers can see their sales statistics, such as the total number of orders, number of products sold, and total sales revenue.

**OOP Concepts Used in Part B:**
* **Abstraction:** `Product` is an abstract class that contains common product properties and methods.
* **Inheritance:** `Electronics`, `HomeFurniture`, and `StationeryOffice` extend the `Product` class.
* **Polymorphism:** Each product subclass overrides the `getCategory()` method.
* **Encapsulation:** Product attributes are private and accessed through getters and setters with validation.
* **DAO Pattern:** `ProductDAO` handles product operations using JDBC and MySQL.

### Part C: Cart, Coupons, Checkout & Ratings (Uğur Emre Çelik)

* **Shopping Cart Management:** Users can add items, update quantities, remove items, and view live stock checks via `CartMenu` and `CartDAO`.
* **Automatic Totals & Shipping Policy:** `CartSummary` and `ShippingPolicy` compute net subtotals, item-specific VAT totals, coupon discounts, and dynamic shipping fees (free shipping over `750.00 TL`, loaded from `app_settings`).
* **Checkout & Order Snapshots:** `CheckoutService` validates stock, processes Cash on Delivery (COD) orders atomically, deducts inventory, records line-item price/VAT snapshots in `orders` and `order_items`, and awards a coupon wheel spin. `PurchaseHistory` displays past orders.
* **Coupons & Reward Wheel:** After completing an order, users can spin the `CouponWheel` to earn single-use `PERCENTAGE` or `FIXED` discount coupons stored in `coupons` and applied during checkout.
* **Verified Buyer Ratings:** Through `RatingMenu` and `RatingDAO`, only customers who have previously purchased a product can submit a 1–5 star rating (with an optional comment), limited to one rating per user per product. Submitting a rating recalculates `products.avg_rating` using SQL `AVG()`.
* **Menu Integration:** `CustomerOperations` and `MenuRouter` unify shared customer workflows across all user roles.

**OOP Concepts Used in Part C:**
* **Abstraction:** `Coupon` is an abstract class defining common coupon properties (`code`, `discountValue`, `minCartTotal`, `expiresAt`) and validation rules.
* **Inheritance:** `PercentageCoupon` and `FixedAmountCoupon` extend `Coupon`.
* **Polymorphism:** Each coupon subclass overrides `calculateDiscount(BigDecimal)`, `describe()`, and `getDiscountType()` to compute discounts dynamically.
* **Encapsulation & Custom Exceptions:** Cart items, summaries, and checkout rules encapsulate financial calculations using `BigDecimal`, raising `CheckoutException` when business constraints fail.
* **DAO Pattern:** `CartDAO`, `CouponDAO`, and `RatingDAO` isolate SQL queries, supporting transactional checkout, wheel, and rating operations.

### Part D: Role Menus, Account Settings & Undo System (Bedirhan Kartal)

* **Role-Specific Menus:** `CustomerMenu`, `SellerMenu`, and `AdminMenu` provide tailored terminal interfaces and navigation flows for each user role.
* **Account Settings:** `AccountSettings` allows users to update their profile fields (`name`, `surname`, `email`, `phone`, `address`, and `password`) with validation and duplicate-check guards.
* **Reversible Actions (Undo System):** Users can undo recent account profile updates, and administrators can undo recent seller application approvals or rejections (`SELLER_APPROVE`, `SELLER_REJECT`) within their active session. Every action and undo state is persisted in the `action_log` table.
* **Seller Application Management:** `SellerApplicationDAO` manages customer applications to become sellers, enabling administrators to inspect pending requests and update user roles upon approval.
* **System-Wide Statistics:** `AdminStatisticsDAO` aggregates total users, total products, total orders, and pending seller applications for the administrator dashboard.

**OOP Concepts Used in Part D:**
* **Command Pattern:** The `Command` interface defines `execute()`, `undo()`, and audit metadata methods, implemented by `AccountUpdateCommand` and `SellerApplicationReviewCommand`.
* **Encapsulation:** `UndoManager` encapsulates the session command stack and coordinates database persistence to `action_log`, while `UserDAO.UserData`, `SellerApplicationDAO.PendingApplication`, and `AdminStatisticsDAO.Statistics` provide immutable data transfer objects.
* **DAO Pattern:** `UserDAO`, `SellerApplicationDAO`, and `AdminStatisticsDAO` separate administrative and profile persistence logic from the menu layer.

## Architecture & Design Patterns

The project uses **Apache Maven** (`org.example:ECommerceProject`) and keeps the presentation, business logic, and data access layers separate:

* **Inheritance & Polymorphism:**
  * `User` -> `Customer` -> `Seller` / `Admin`
  * `Product` -> `HomeFurniture`, `StationeryOffice`, `Electronics`
  * `Coupon` -> `PercentageCoupon`, `FixedAmountCoupon`
* **Command Pattern:** `Command` interface implemented by `AccountUpdateCommand` and `SellerApplicationReviewCommand`, managed by `UndoManager`.
* **Data Access Object (DAO) Pattern:** Encapsulates JDBC operations inside dedicated classes (`UserDAO`, `ProductDAO`, `CartDAO`, `CouponDAO`, `RatingDAO`, `SellerApplicationDAO`, `AdminStatisticsDAO`).
* **Input & Console UX:** `InputHelper` handles safe console input, while `ConsoleColors` and `Animation` make the terminal output easier to read.

## Database Schema

The MySQL database (`cmpe343_ecommerce`) uses `utf8mb4` encoding with `utf8mb4_turkish_ci` collation for full Turkish character support:

| Table | Description |
| :--- | :--- |
| `users` | User credentials (BCrypt), contact details, roles, `seller_status`, and `coupon_spins` |
| `categories` | The 3 predefined product categories |
| `products` | Product catalog, seller ownership, VAT rates, stock, average ratings, and active status |
| `cart_items` | Active shopping cart items per user (`user_id`, `product_id`, `quantity`) |
| `coupons` | User-specific single-use percentage or fixed discount coupons |
| `orders` & `order_items` | Completed COD orders and line-item snapshots (price/VAT at purchase time) |
| `ratings` | 1–5 star ratings and comments restricted to verified buyers |
| `seller_applications` | Pending, approved, or rejected requests from customers to become sellers |
| `action_log` | Audit trail for undoable user profile updates and admin application reviews |
| `app_settings` | System parameters (`SHIPPING_FEE`, `FREE_SHIPPING_THRESHOLD`, rating bounds) |

## Prerequisites

* **Java Development Kit (JDK):** Version **21** (configured in `pom.xml`)
* **Apache Maven:** Version **3.8+**
* **MySQL Server:** Version **8.0.16+** (required for `CHECK` constraints) or **MariaDB 10.4+**

## Step-by-Step Setup & Execution

### Step 1: Configure MySQL User & Initialize Database

1. Log into your MySQL server as `root` and create a `myuser` account (`1234`) with privileges on `cmpe343_ecommerce`:

   ```sql
   CREATE USER IF NOT EXISTS 'myuser'@'localhost' IDENTIFIED BY '1234';
   GRANT ALL PRIVILEGES ON cmpe343_ecommerce.* TO 'myuser'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. Run the `ecommerce_db.sql` script from the project root directory to create the database, tables, and 48 sample products:

   ```bash
   mysql -u myuser -p < ecommerce_db.sql
   ```

   *(Enter `1234` when prompted for the password. If `myuser` does not have global `CREATE DATABASE` privileges on your setup, execute the script once using `mysql -u root -p < ecommerce_db.sql`.)*

### Step 2: Open the Project in Your IDE

1. Launch your IDE:
   * **IntelliJ IDEA:** Select **File > Open**, choose the `pom.xml` file in the project root directory, and select **Open as Project**.
   * **Eclipse:** Select **File > Import > Maven > Existing Maven Projects**, browse to the project folder, and click **Finish**.
2. Wait for Maven to download the required dependencies (`mysql-connector-j:8.4.0` and `jbcrypt:0.4`).
3. Verify that `DatabaseConnection.java` matches your local database configuration (`jdbc:mysql://127.0.0.1:3306/cmpe343_ecommerce`, user: `myuser`, password: `1234`).

### Step 3: Run the Application

You can start the application either through your IDE or via Maven in the terminal:

* **Option A — Run from IDE (Recommended):**
  Open `src/main/java/org/example/Main.java` and run the `org.example.Main` class.

* **Option B — Run via Terminal (Maven):**
  From the project root directory, execute:

  ```bash
  mvn compile exec:java -Dexec.mainClass=org.example.Main
  ```

## Demo / Test Accounts

The `ecommerce_db.sql` seed script pre-populates the following test accounts (all passwords are BCrypt-hashed):

| Username | Password | Role | Description |
| :--- | :--- | :--- | :--- |
| `cust` | `cust` | **Customer** | Standard customer with past orders, 1 available wheel spin, and an active `HOSGELDIN100` coupon |
| `sell` | `sell` | **Seller** | Approved seller (*Çelik Ticaret*) with active product listings |
| `sell2` | `sell2` | **Seller** | Second approved seller (*Ateş Store*) for testing product ownership restrictions |
| `admin` | `admin` | **Admin** | System administrator |
| `aday` | `aday` | **Customer** | Customer with a `PENDING` seller application (*İrem Kırtasiye*) for admin approval testing |