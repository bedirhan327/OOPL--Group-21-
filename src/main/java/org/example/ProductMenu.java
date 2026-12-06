package org.example;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Allows users to browse, search and sort products.
 */
public class ProductMenu {

    private final ProductDAO dao = new ProductDAO();

    /**
     * Displays the product browsing menu.
     *
     * @param scanner the scanner used for user input
     */
    public void show(Scanner scanner) {

        while (true) {

            System.out.println(ConsoleColors.CYAN +
                    "\n=== PRODUCTS ===" + ConsoleColors.RESET);

            System.out.println("1. List all products");
            System.out.println("2. Search products");
            System.out.println("3. Sort products");
            System.out.println("0. Back");

            System.out.print("Your choice: ");
            String choice = InputHelper.checkExit(scanner.nextLine());

            try {
                switch (choice) {
                    case "1":
                        displayProducts(dao.getAllProducts());
                        break;

                    case "2":
                        System.out.print("Product name: ");
                        String keyword = InputHelper.checkExit(scanner.nextLine());
                        displayProducts(
                                dao.searchProducts(keyword, "name", true));
                        break;

                    case "3":
                        sortProducts(scanner);
                        break;

                    case "0":
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            }
        }
    }

    /**
     * Reads the sorting options and displays the sorted products.
     *
     * @param scanner the scanner used for user input
     * @throws SQLException if the products cannot be retrieved
     */
    private void sortProducts(Scanner scanner) throws SQLException {

        System.out.println("1. Name");
        System.out.println("2. Price");
        System.out.println("3. Rating");
        System.out.println("4. Stock");

        System.out.print("Sort by: ");
        String choice = InputHelper.checkExit(scanner.nextLine());

        String sortBy = switch (choice) {
            case "1" -> "name";
            case "2" -> "price";
            case "3" -> "rating";
            case "4" -> "stock";
            default -> "";
        };

        if (sortBy.isEmpty()) {
            System.out.println("Invalid choice.");
            return;
        }

        System.out.println("1. Ascending");
        System.out.println("2. Descending");

        System.out.print("Your choice: ");
        String direction = InputHelper.checkExit(scanner.nextLine());

        if (!direction.equals("1") && !direction.equals("2")) {
            System.out.println("Invalid choice.");
            return;
        }

        boolean ascending = direction.equals("1");

        displayProducts(dao.searchProducts("", sortBy, ascending));
    }

    /**
     * Displays product details and the total number of products.
     *
     * @param products the list of products to display
     */
    public void displayProducts(List<Product> products) {

        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        for (Product product : products) {

            System.out.println("------------------------------");
            System.out.println("ID: " + product.getProductId());
            System.out.println("Name: " + product.getName());
            System.out.println("Category: " + product.getCategory());
            System.out.println("Price: " + product.getPrice() + " TL");
            System.out.println("VAT: " + product.getVatRate() + "%");
            System.out.println("Condition: " + product.getCondition());
            System.out.println("Rating: " + product.getRating());
            System.out.println("Stock: " + product.getStockQuantity());
        }

        System.out.println("------------------------------");
        System.out.println("Total products: " + products.size());
    }
}