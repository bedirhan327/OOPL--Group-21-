package org.example;

import java.util.Scanner;

/**
 * Main menu of the SELLER role: all customer operations plus
 * product management, sales history and statistics.
 */
public class SellerMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;
    private final Scanner scanner;
    private final CustomerOperations operations;
    private final SellerProductMenu productMenu = new SellerProductMenu();
    private final SellerSales sales = new SellerSales();

    /**
     * Creates the seller menu using the shared session undo history.
     *
     * @param user        the logged-in seller
     * @param input       shared console input helper
     * @param scanner     shared scanner
     * @param undoManager shared undo history for the login session
     */
    public SellerMenu(User user, InputHelper input, Scanner scanner,
            UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.scanner = scanner;
        this.undoManager = undoManager;
        this.operations = new CustomerOperations(user, input, scanner, undoManager);
    }

    /** Shows the menu until the user logs out. */
    public void show() {
        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== SELLER MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());
            InputHelper.printExitHint();

            operations.printOptions();
            System.out.println("8. Manage my products");
            System.out.println("9. Sales history");
            System.out.println("10. Sales statistics");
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
                    case 8 -> productMenu.show(scanner, user.getId());
                    case 9 -> sales.showSalesHistory(user.getId());
                    case 10 -> sales.showStatistics(user.getId());
                    default -> System.out.println("Invalid choice.");
                }
            } catch (InputCancelledException e) {
                InputHelper.printCancelled();
            }
        }
    }
}
