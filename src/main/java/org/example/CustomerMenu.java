package org.example;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Main menu of the CUSTOMER role: shopping operations, account
 * settings with undo and the seller application.
 */
public class CustomerMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;
    private final CustomerOperations operations;

    /**
     * Creates the customer menu using the shared session undo history.
     *
     * @param user        the logged-in customer
     * @param input       shared console input helper
     * @param scanner     shared scanner
     * @param undoManager shared undo history for the login session
     */
    public CustomerMenu(User user, InputHelper input, Scanner scanner,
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
                    + "\n=== CUSTOMER MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());
            InputHelper.printExitHint();

            operations.printOptions();
            System.out.println("8. Apply to become a seller");
            System.out.println("0. Logout");

            try {
                int choice = input.readInt("Your choice: ");

                if (choice == 0) {
                    return;
                }

                if (operations.handle(choice)) {
                    continue;
                }

                if (choice == 8) {
                    applyForSeller();
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (InputCancelledException e) {
                InputHelper.printCancelled();
            }
        }
    }

    /** Asks for a store name and reason and sends a seller application. */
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
