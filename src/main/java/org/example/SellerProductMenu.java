package org.example;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Allows sellers to manage their own products.
 */
public class SellerProductMenu {

    private final ProductDAO dao = new ProductDAO();
    private final ProductMenu productMenu = new ProductMenu();

    /**
     * Displays the product management menu for a seller.
     *
     * @param scanner the scanner used for user input
     * @param sellerId the ID of the logged-in seller
     */
    public void show(Scanner scanner, int sellerId) {

        while (true) {

            System.out.println(ConsoleColors.CYAN +
                    "\n=== SELLER PRODUCTS ===" + ConsoleColors.RESET);

            System.out.println("1. My products");
            System.out.println("2. Add product");
            System.out.println("3. Update product");
            System.out.println("4. Delete product");
            System.out.println("0. Back");

            System.out.print("Your choice: ");

            if (!scanner.hasNextLine()) {
                return;
            }

            String choice = InputHelper.checkExit(scanner.nextLine());

            try {
                switch (choice) {
                    case "1":
                        productMenu.displayProducts(
                                dao.getSellerProducts(sellerId));
                        break;

                    case "2":
                        addProduct(scanner, sellerId);
                        break;

                    case "3":
                        updateProduct(scanner, sellerId);
                        break;

                    case "4":
                        deleteProduct(scanner, sellerId);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());

            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());

            } catch (java.util.NoSuchElementException e) {
                return;
            }
        }
    }

    /**
     * Displays a message and reads user input.
     *
     * @param scanner the scanner used for user input
     * @param message the message to display
     * @return the entered text without surrounding spaces
     * @throws java.util.NoSuchElementException if no input is available
     */
    private String read(Scanner scanner, String message) {
        System.out.print(message);
        return InputHelper.checkExit(scanner.nextLine());
    }

    /**
     * Builds a prompt that shows the current value when there is one.
     *
     * @param label the field name
     * @param current the current value, or null when adding a product
     * @return the prompt text
     */
    private String prompt(String label, Object current) {
        return current == null
                ? label + ": "
                : label + " [current: " + current + "]: ";
    }

    /**
     * Reads a non-empty text. When a current value exists, Enter keeps it.
     *
     * @param scanner the scanner used for user input
     * @param label the field name
     * @param current the current value, or null when adding a product
     * @return the entered or kept text
     */
    private String readText(Scanner scanner, String label, String current) {
        while (true) {
            String value = read(scanner, prompt(label, current));

            if (!value.isEmpty()) {
                return value;
            }

            if (current != null) {
                return current;
            }

            System.out.println("This field cannot be empty.");
        }
    }

    /**
     * Reads a decimal number in a range and asks again until it is valid.
     *
     * @param scanner the scanner used for user input
     * @param label the field name and format hint
     * @param current the current value, or null when adding a product
     * @param min the smallest allowed value
     * @param max the largest allowed value
     * @return the entered or kept value
     */
    private BigDecimal readDecimal(Scanner scanner, String label,
                                   BigDecimal current, BigDecimal min,
                                   BigDecimal max) {
        while (true) {
            String value = read(scanner, prompt(label, current));

            if (value.isEmpty() && current != null) {
                return current;
            }

            try {
                BigDecimal number = new BigDecimal(value.replace(',', '.'));

                if (number.compareTo(min) >= 0 && number.compareTo(max) <= 0
                        && number.scale() <= 2) {
                    return number;
                }
            } catch (NumberFormatException e) {
                // falls through to the error message below
            }

            System.out.println("Please enter a number between " + min
                    + " and " + max + " (at most 2 decimals).");
        }
    }

    /**
     * Reads the price (without VAT).
     *
     * @param scanner the scanner used for user input
     * @param current the current price, or null when adding a product
     * @return a valid price
     */
    private BigDecimal readPrice(Scanner scanner, BigDecimal current) {
        return readDecimal(scanner, "Price in TL, without VAT (e.g. 149.90)",
                current, new BigDecimal("0.01"), new BigDecimal("99999999.99"));
    }

    /**
     * Reads the VAT rate as a percentage.
     *
     * @param scanner the scanner used for user input
     * @param current the current VAT rate, or null when adding a product
     * @return a valid VAT rate
     */
    private BigDecimal readVatRate(Scanner scanner, BigDecimal current) {
        return readDecimal(scanner, "VAT rate in % (0-100, e.g. 20)",
                current, BigDecimal.ZERO, new BigDecimal("100"));
    }

    /**
     * Reads the stock quantity and asks again until it is valid.
     *
     * @param scanner the scanner used for user input
     * @param current the current stock, or null when adding a product
     * @return a stock quantity of zero or more
     */
    private int readStock(Scanner scanner, Integer current) {
        while (true) {
            String value = read(scanner,
                    prompt("Stock quantity (0 or more)", current));

            if (value.isEmpty() && current != null) {
                return current;
            }

            try {
                int stock = Integer.parseInt(value);

                if (stock >= 0) {
                    return stock;
                }
            } catch (NumberFormatException e) {
                // falls through to the error message below
            }

            System.out.println("Stock must be a whole number, 0 or more.");
        }
    }

    /**
     * Reads the product condition and asks again until it is valid.
     *
     * @param scanner the scanner used for user input
     * @param current the current condition, or null when adding a product
     * @return the selected product condition
     */
    private ProductCondition readCondition(Scanner scanner,
                                           ProductCondition current) {
        while (true) {
            System.out.println("1. New");
            System.out.println("2. Second hand");

            String choice = read(scanner, prompt("Condition", current));

            if (choice.isEmpty() && current != null) {
                return current;
            }

            switch (choice) {
                case "1":
                    return ProductCondition.NEW;
                case "2":
                    return ProductCondition.SECOND_HAND;
                default:
                    System.out.println("Please enter 1 or 2.");
            }
        }
    }

    /**
     * Reads product information and adds a new product.
     *
     * @param scanner the scanner used for user input
     * @param sellerId the ID of the seller adding the product
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if product input is invalid
     */
    private void addProduct(Scanner scanner, int sellerId)
            throws SQLException {

        System.out.println("1. Home and Furniture");
        System.out.println("2. Stationery and Office");
        System.out.println("3. Electronics");

        String category = read(scanner, "Category: ");

        if (!List.of("1", "2", "3").contains(category)) {
            System.out.println("Invalid category.");
            return;
        }

        String name = readText(scanner, "Product name", null);
        String description = read(scanner, "Description (optional): ");

        BigDecimal price = readPrice(scanner, null);
        BigDecimal vat = readVatRate(scanner, null);
        ProductCondition condition = readCondition(scanner, null);
        int stock = readStock(scanner, null);

        Product product = switch (category) {
            case "1" -> new HomeFurniture(
                    0, sellerId, name, description,
                    price, vat, condition, stock, 0);

            case "2" -> new StationeryOffice(
                    0, sellerId, name, description,
                    price, vat, condition, stock, 0);

            case "3" -> new Electronics(
                    0, sellerId, name, description,
                    price, vat, condition, stock, 0);

            default -> throw new IllegalArgumentException(
                    "Invalid category.");
        };

        if (dao.addProduct(product, sellerId)) {
            System.out.println("Product added successfully.");
        } else {
            System.out.println("Product could not be added.");
        }
    }

    /**
     * Updates an existing product owned by the seller.
     *
     * @param scanner the scanner used for user input
     * @param sellerId the ID of the seller updating the product
     * @throws SQLException if a database operation fails
     * @throws IllegalArgumentException if product input is invalid
     */
    private void updateProduct(Scanner scanner, int sellerId)
            throws SQLException {

        List<Product> products = dao.getSellerProducts(sellerId);

        productMenu.displayProducts(products);

        if (products.isEmpty()) {
            return;
        }

        int id = Integer.parseInt(
                read(scanner, "Product ID: "));

        for (Product product : products) {

            if (product.getProductId() == id) {

                System.out.println("Press Enter to keep the current value.");

                product.setName(readText(scanner, "Name",
                        product.getName()));

                String oldDescription = product.getDescription() == null
                        ? "" : product.getDescription();
                String description = read(scanner, "Description [current: "
                        + oldDescription + "]: ");
                product.setDescription(description.isEmpty()
                        ? product.getDescription() : description);

                product.setPrice(readPrice(scanner, product.getPrice()));
                product.setVatRate(readVatRate(scanner, product.getVatRate()));
                product.setCondition(readCondition(scanner,
                        product.getCondition()));
                product.setStockQuantity(readStock(scanner,
                        product.getStockQuantity()));

                if (dao.updateProduct(product, sellerId)) {
                    System.out.println("Product updated.");
                } else {
                    System.out.println("Update failed.");
                }

                return;
            }
        }

        System.out.println("Product not found in your products.");
    }

    /**
     * Deactivates a seller's product after confirmation.
     *
     * @param scanner the scanner used for user input
     * @param sellerId the ID of the seller deleting the product
     * @throws SQLException if a database operation fails
     * @throws NumberFormatException if the product ID is invalid
     */
    private void deleteProduct(Scanner scanner, int sellerId)
            throws SQLException {

        List<Product> products = dao.getSellerProducts(sellerId);

        productMenu.displayProducts(products);

        if (products.isEmpty()) {
            return;
        }

        int id = Integer.parseInt(
                read(scanner, "Product ID: "));

        String confirm = read(scanner, "Delete product? (y/n): ");

        if (!confirm.equalsIgnoreCase("y")) {
            System.out.println("Cancelled.");
            return;
        }

        if (dao.deleteProduct(id, sellerId)) {
            System.out.println("Product deleted.");
        } else {
            System.out.println("Product not found or not yours.");
        }
    }
}