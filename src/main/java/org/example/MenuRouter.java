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
        CartMenu cartMenu = new CartMenu();
        PurchaseHistory history = new PurchaseHistory();
        CouponWheel couponWheel = new CouponWheel();
        RatingMenu ratingMenu = new RatingMenu();

        boolean isSeller = user.getRole().equals("SELLER");

        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== " + title + " ===" + ConsoleColors.RESET);

            System.out.println("Welcome, " + user.getName()
                    + " " + user.getSurname());

            // Customer operations (Sellers and Admins have them too)
            System.out.println("1. Browse products");
            System.out.println("2. My cart / checkout");
            System.out.println("3. Purchase history");
            System.out.println("4. Coupons (wheel of fortune)");
            System.out.println("5. Rate purchased products");

            if (isSeller) {
                System.out.println("6. Manage my products");
                System.out.println("7. Sales history");
                System.out.println("8. Sales statistics");
            }

            System.out.println("0. Logout");

            int choice = input.readInt("Your choice: ");

            if (choice == 0) {
                return;
            }

            if (choice == 1) {
                productMenu.show(scanner);

            } else if (choice == 2) {
                cartMenu.show(user, input);

            } else if (choice == 3) {
                history.show(user.getId());

            } else if (choice == 4) {
                couponWheel.show(user, input);

            } else if (choice == 5) {
                ratingMenu.show(user, input, scanner);

            } else if (choice == 6 && isSeller) {
                sellerMenu.show(scanner, user.getId());

            } else if (choice == 7 && isSeller) {
                sales.showSalesHistory(user.getId());

            } else if (choice == 8 && isSeller) {
                sales.showStatistics(user.getId());

            } else {
                System.out.println("Invalid choice.");
            }
        }
    }
}