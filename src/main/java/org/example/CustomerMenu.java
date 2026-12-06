package org.example;

/**
 * Menu skeleton for the CUSTOMER role.
 * Account settings and the seller application are wired in later steps.
 */
public class CustomerMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;

    /**
     * @param user  the logged-in customer
     * @param input shared console input helper
     */
    public CustomerMenu(User user, InputHelper input) {
        this(user, input, new UndoManager(user, input));
    }

    /**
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
                    System.out.println("Account settings: not implemented yet.");
                    break;
                case 2:
                    System.out.println("Seller application: not implemented yet.");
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
}
