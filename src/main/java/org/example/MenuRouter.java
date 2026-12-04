package org.example;

/**
 * Routes users to their menus according to their roles.
 */
public class MenuRouter {

    public static void open(User user, InputHelper input) {

        switch (user.getRole()) {

            case "CUSTOMER":
                showPreview(user, input, "CUSTOMER MENU");
                break;

            case "SELLER":
                showPreview(user, input, "SELLER MENU");
                break;

            case "ADMIN":
                showPreview(user, input, "ADMIN MENU");
                break;

            default:
                System.out.println("Unknown user role.");
        }
    }

    private static void showPreview(User user, InputHelper input,
                                    String title) {

        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== " + title + " ===" + ConsoleColors.RESET);

            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            if (choice == 0) {
                return;
            }

            System.out.println("Invalid choice.");
        }
    }
}