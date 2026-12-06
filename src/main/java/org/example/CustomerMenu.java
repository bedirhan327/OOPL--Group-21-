package org.example;

import java.sql.SQLException;

/**
 * Menu skeleton for the CUSTOMER role.
 * Account settings and the seller application are wired in later steps.
 */
public class CustomerMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;

    /**
     * Creates the customer menu with its own undo history.
     *
     * @param user  the logged-in customer
     * @param input shared console input helper
     */
    public CustomerMenu(User user, InputHelper input) {
        this(user, input, new UndoManager(user, input));
    }

    /**
     * Creates the customer menu using the shared session undo history.
     *
     * @param user        the logged-in customer
     * @param input       shared console input helper
     * @param undoManager shared undo history for the login session
     */
    public CustomerMenu(User user, InputHelper input, UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.undoManager = undoManager;
    }

    /** Shows the menu until the user logs out. */
    public void show() {
        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== CUSTOMER MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            System.out.println("1. Account settings");
            System.out.println("2. Apply to become a seller");
            System.out.println("3. Browse products (coming soon)");
            System.out.println("4. Cart and orders (coming soon)");
            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            switch (choice) {
                case 1:
                    new AccountSettings(user, input, undoManager).show();
                    break;
                case 2:
                    applyForSeller();
                    break;
                case 3:
                case 4:
                    System.out.println("Coming soon.");
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private void applyForSeller() {
        String storeName = input.readString("Store name: ");
        String reason = input.readOptionalString("Reason: ");

        try {
            boolean submitted = new SellerApplicationDAO().submit(
                    user.getId(), storeName, reason);

            if (submitted) {
                System.out.println("Seller application submitted.");
            }
        } catch (SQLException | IllegalArgumentException e) {
            System.out.println(ConsoleColors.RED
                    + "Application failed: " + e.getMessage()
                    + ConsoleColors.RESET);
        }
    }
}
