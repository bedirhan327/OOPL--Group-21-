package org.example;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Routes users to their menus according to their roles.
 */
public class MenuRouter {

    /**
     * Opens the menu based on the user's role. One undo history is
     * shared by all menus of this login session.
     *
     * @param user    the logged-in user
     * @param input   the input helper
     * @param scanner the shared scanner
     */
    public static void open(User user, InputHelper input, Scanner scanner) {
        UndoManager undoManager = new UndoManager(user, input);

        switch (user.getRole()) {

            case "CUSTOMER":
                new CustomerMenu(user, input, scanner, undoManager).show();
                break;

            case "SELLER":
                try {
                    UserDAO.UserData data = new UserDAO().findById(user.getId());
                    if (data != null
                            && "APPROVED".equals(data.getSellerStatus())) {
                        new SellerMenu(user, input, scanner, undoManager).show();
                    } else {
                        System.out.println(
                                "Seller access is available only after approval.");
                    }
                } catch (SQLException e) {
                    System.out.println("Could not verify seller status: "
                            + e.getMessage());
                }
                break;

            case "ADMIN":
                new AdminMenu(user, input, scanner, undoManager).show();
                break;

            default:
                System.out.println("Unknown user role.");
        }
    }
}
