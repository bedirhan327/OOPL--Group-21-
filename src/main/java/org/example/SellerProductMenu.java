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

            String choice = scanner.nextLine().trim();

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

    private String read(Scanner scanner, String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    private ProductCondition readCondition(Scanner scanner) {

        System.out.println("1. New");
        System.out.println("2. Second hand");

        String choice = read(scanner, "Condition: ");

        return switch (choice) {
            case "1" -> ProductCondition.NEW;
            case "2" -> ProductCondition.SECOND_HAND;
            default -> throw new IllegalArgumentException(
                    "Invalid condition.");
        };
    }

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

        String name = read(scanner, "Product name: ");
        String description = read(scanner, "Description: ");

        BigDecimal price = new BigDecimal(
                read(scanner, "Price: "));

        BigDecimal vat = new BigDecimal(
                read(scanner, "VAT rate: "));

        ProductCondition condition = readCondition(scanner);

        int stock = Integer.parseInt(
                read(scanner, "Stock quantity: "));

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

                product.setName(read(scanner, "New name: "));
                product.setDescription(
                        read(scanner, "New description: "));

                product.setPrice(new BigDecimal(
                        read(scanner, "New price: ")));

                product.setVatRate(new BigDecimal(
                        read(scanner, "New VAT rate: ")));

                product.setCondition(readCondition(scanner));

                product.setStockQuantity(Integer.parseInt(
                        read(scanner, "New stock: ")));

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
