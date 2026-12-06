package org.example;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Main menu of the ADMIN role: all customer operations plus seller
 * applications, read-only user and product lists and system statistics.
 * Option 7 (undo) also undoes the admin's approve/reject decisions.
 */
public class AdminMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;
    private final CustomerOperations operations;

    /**
     * Creates the admin menu using the shared session undo history.
     *
     * @param user        the logged-in admin
     * @param input       shared console input helper
     * @param scanner     shared scanner
     * @param undoManager shared undo history for the login session
     */
    public AdminMenu(User user, InputHelper input, Scanner scanner,
            UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.undoManager = undoManager;
        this.operations = new CustomerOperations(user, input, scanner, undoManager);
    }

    /** Shows the menu until the user logs out. */
    public void show() {
        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== ADMIN MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());
            InputHelper.printExitHint();

            operations.printOptions();
            System.out.println("8. Seller applications");
            System.out.println("9. All users");
            System.out.println("10. All products");
            System.out.println("11. System statistics");
            System.out.println("0. Logout");

            try {
                int choice = input.readInt("Your choice: ");

                if (choice == 0) {
                    return;
                }

                if (operations.handle(choice)) {
                    continue;
                }

                switch (choice) {
                    case 8 -> reviewSellerApplications();
                    case 9 -> listUsers();
                    case 10 -> listProducts();
                    case 11 -> showStatistics();
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InputCancelledException e) {
                InputHelper.printCancelled();
            }
        }
    }

    /** Lists pending seller applications and approves or rejects one. */
    private void reviewSellerApplications() {
        try {
            SellerApplicationDAO dao = new SellerApplicationDAO();
            java.util.List<SellerApplicationDAO.PendingApplication>
                    applications = dao.findPending();

            if (applications.isEmpty()) {
                System.out.println("There are no pending seller applications.");
                return;
            }

            for (SellerApplicationDAO.PendingApplication application
                    : applications) {
                System.out.println(application.getApplicationId()
                        + ". " + application.getStoreName()
                        + " (User " + application.getUserId() + ")");
                System.out.println("Reason: "
                        + (application.getReason() == null
                        ? "-" : application.getReason()));
            }

            int applicationId = input.readInt("Application id (0 back): ");
            if (applicationId == 0) {
                return;
            }

            SellerApplicationDAO.PendingApplication selected = null;
            for (SellerApplicationDAO.PendingApplication application
                    : applications) {
                if (application.getApplicationId() == applicationId) {
                    selected = application;
                    break;
                }
            }

            if (selected == null) {
                System.out.println("Invalid pending application.");
                return;
            }

            System.out.println("1. Approve");
            System.out.println("2. Reject");
            int decision = input.readInt("Decision: ");

            if (decision == 1) {
                undoManager.execute(
                        new SellerApplicationReviewCommand(
                                applicationId, selected.getUserId(),
                                user.getId(), true));
                System.out.println("Seller application approved.");
            } else if (decision == 2) {
                undoManager.execute(
                        new SellerApplicationReviewCommand(
                                applicationId, selected.getUserId(),
                                user.getId(), false));
                System.out.println("Seller application rejected.");
            } else {
                System.out.println("Invalid decision.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println(ConsoleColors.RED
                    + "Application review failed: " + e.getMessage()
                    + ConsoleColors.RESET);
        }
    }

    /** Prints all users (read only). */
    private void listUsers() {
        try {
            java.util.List<UserDAO.UserData> users =
                    new UserDAO().findAll();

            if (users.isEmpty()) {
                System.out.println("There are no users.");
                return;
            }

            System.out.println("\n=== ALL USERS ===");
            for (UserDAO.UserData data : users) {
                System.out.println(data.getId() + ". "
                        + data.getUsername() + " | "
                        + data.getName() + " " + data.getSurname()
                        + " | " + data.getRole()
                        + " | " + data.getSellerStatus());
            }
        } catch (SQLException e) {
            System.out.println("Could not load users: " + e.getMessage());
        }
    }

    /** Prints all products, active and inactive (read only). */
    private void listProducts() {
        try {
            java.util.List<ProductDAO.ProductData> products =
                    new ProductDAO().findAll();

            if (products.isEmpty()) {
                System.out.println("There are no products.");
                return;
            }

            System.out.println("\n=== ALL PRODUCTS ===");
            for (ProductDAO.ProductData product : products) {
                System.out.println(product.getId() + ". "
                        + product.getName()
                        + " | " + product.getCategoryName()
                        + " | " + product.getPrice() + " TL"
                        + " | Stock: " + product.getStockQuantity()
                        + " | " + (product.isActive() ? "Active" : "Inactive")
                        + " | Seller " + product.getSellerId());
            }
        } catch (SQLException e) {
            System.out.println("Could not load products: " + e.getMessage());
        }
    }

    /** Prints system-wide statistics. */
    private void showStatistics() {
        try {
            AdminStatisticsDAO.Statistics statistics =
                    new AdminStatisticsDAO().load();
            System.out.println("\n=== SYSTEM STATISTICS ===");
            System.out.println("Users: " + statistics.getUserCount());
            System.out.println("Products: " + statistics.getProductCount());
            System.out.println("Orders: " + statistics.getOrderCount());
            System.out.println("Pending seller applications: "
                    + statistics.getPendingApplicationCount());
        } catch (SQLException e) {
            System.out.println("Could not load system statistics: "
                    + e.getMessage());
        }
    }
}
