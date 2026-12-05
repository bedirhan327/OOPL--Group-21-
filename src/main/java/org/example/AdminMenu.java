package org.example;

/**
 * Menu skeleton for the ADMIN role.
 * Each item is implemented in a later step.
 */
public class AdminMenu {

    private final User user;
    private final InputHelper input;

    /**
     * @param user  the logged-in admin
     * @param input shared console input helper
     */
    public AdminMenu(User user, InputHelper input) {
        this.user = user;
        this.input = input;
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
                    System.out.println("Undo: not implemented yet.");
                    break;
                case 0:
                    return;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }
}
