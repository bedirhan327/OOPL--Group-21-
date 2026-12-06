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
     * @param user  the logged-in admin
     * @param input shared console input helper
     */
    public AdminMenu(User user, InputHelper input) {
        this(user, input, new UndoManager(user, input));
    }

    /**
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
            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            switch (choice) {
                case 1:
                    System.out.println("Seller applications: not implemented yet.");
                    break;
                case 2:
                    System.out.println("All users: not implemented yet.");
                    break;
                case 3:
                    System.out.println("All products: not implemented yet.");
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
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
