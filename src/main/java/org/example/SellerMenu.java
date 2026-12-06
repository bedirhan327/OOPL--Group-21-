package org.example;

/**
 * Menu skeleton for the SELLER role.
 * Product management is added by another module.
 */
public class SellerMenu {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;

    /**
     * Creates the seller menu with its own undo history.
     *
     * @param user  the logged-in seller
     * @param input shared console input helper
     */
    public SellerMenu(User user, InputHelper input) {
        this(user, input, new UndoManager(user, input));
    }

    /**
     * Creates the seller menu using the shared session undo history.
     *
     * @param user        the logged-in seller
     * @param input       shared console input helper
     * @param undoManager shared undo history for the login session
     */
    public SellerMenu(User user, InputHelper input, UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.undoManager = undoManager;
    }

    /** Shows the menu until the user logs out. */
    public void show() {
        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== SELLER MENU ===" + ConsoleColors.RESET);
            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            System.out.println("1. Account settings");
            System.out.println("2. My products (coming soon)");
            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            switch (choice) {
                case 1:
                    new AccountSettings(user, input, undoManager).show();
                    break;
                case 2:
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
