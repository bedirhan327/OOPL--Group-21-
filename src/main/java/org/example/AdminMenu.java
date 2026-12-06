package org.example;

import java.sql.SQLException;

/**
 * Menu skeleton for the ADMIN role.
 * Each item is implemented in a later step.
 */
public class AdminMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;

    /**
     * Creates the admin menu with its own undo history.
     *
     * @param user  the logged-in admin
     * @param input shared console input helper
     */
    public AdminMenu(User user, InputHelper input) {
        this(user, input, new UndoManager(user, input));
    }

    /**
     * Creates the admin menu using the shared session undo history.
     *
     * @param user        the logged-in admin
     * @param input       shared console input helper
     * @param undoManager shared undo history for the login session
     */
    public AdminMenu(User user, InputHelper input, UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.undoManager = undoManager;
    }

    /** Shows the menu until the user logs out. */
    public void show() {
        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== ADMIN MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            System.out.println("1. Seller applications");
            System.out.println("2. All users");
            System.out.println("3. All products");
            System.out.println("4. Undo last action");
            System.out.println("5. System statistics");
            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            switch (choice) {
                case 1:
                    reviewSellerApplications();
                    break;
                case 2:
                    listUsers();
                    break;
                case 3:
                    listProducts();
                    break;
                case 4:
                    try {
                        undoManager.undoLast();
                    } catch (SQLException e) {
                        System.out.println(ConsoleColors.RED
                                + "Undo failed: " + e.getMessage()
                                + ConsoleColors.RESET);
                    }
                    break;
                case 5:
                    showStatistics();
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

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
