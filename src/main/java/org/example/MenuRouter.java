package org.example;

import java.util.Scanner;

/**
 * Routes users to their menus according to their roles.
 */
public class MenuRouter {

    public static void open(User user, InputHelper input,
                            Scanner scanner) {

        switch (user.getRole()) {

            case "CUSTOMER":
                showMenu(user, input, scanner, "CUSTOMER MENU");
                break;

            case "SELLER":
                showMenu(user, input, scanner, "SELLER MENU");
                break;

            case "ADMIN":
                showMenu(user, input, scanner, "ADMIN MENU");
                break;

            default:
                System.out.println("Unknown user role.");
        }
    }

    private static void showMenu(User user, InputHelper input,
                                 Scanner scanner, String title) {

        ProductMenu productMenu = new ProductMenu();
        SellerProductMenu sellerMenu = new SellerProductMenu();
        SellerSales sales = new SellerSales();

        boolean isSeller = user.getRole().equals("SELLER");
        boolean isCustomer = user.getRole().equals("CUSTOMER");

        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== " + title + " ===" + ConsoleColors.RESET);

            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            if (isCustomer || isSeller) {
                System.out.println("1. Browse products");
            }

            if (isSeller) {
                System.out.println("2. Manage my products");
                System.out.println("3. Sales history");
                System.out.println("4. Sales statistics");
            }

            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            if (choice == 0) {
                return;
            }

            if (choice == 1 && (isCustomer || isSeller)) {
                productMenu.show(scanner);

            } else if (choice == 2 && isSeller) {
                sellerMenu.show(scanner, user.getId());

            } else if (choice == 3 && isSeller) {
                sales.showSalesHistory(user.getId());

            } else if (choice == 4 && isSeller) {
                sales.showStatistics(user.getId());

            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}