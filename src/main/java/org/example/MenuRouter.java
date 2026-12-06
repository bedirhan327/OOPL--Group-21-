package org.example;

import java.sql.SQLException;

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
                try {
                    UserDAO.UserData data = new UserDAO().findById(user.getId());
                    if (data != null
                            && "APPROVED".equals(data.getSellerStatus())) {
                        new SellerMenu(user, input, undoManager).show();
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
                new AdminMenu(user, input, undoManager).show();
                break;

            default:
                System.out.println("Unknown user role.");
        }
    }
}