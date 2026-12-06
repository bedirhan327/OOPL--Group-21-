package org.example;

/**
 * Routes users to their menus according to their roles.
 */
public class MenuRouter {

    public static void open(User user, InputHelper input) {
        UndoManager undoManager = new UndoManager(user, input);

        switch (user.getRole()) {

            case "CUSTOMER":
                new CustomerMenu(user, input, undoManager).show();
                break;

            case "SELLER":
                new SellerMenu(user, input, undoManager).show();
                break;

            case "ADMIN":
                new AdminMenu(user, input, undoManager).show();
                break;

            default:
                System.out.println("Unknown user role.");
        }
    }
}