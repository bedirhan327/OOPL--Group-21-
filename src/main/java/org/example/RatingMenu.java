package org.example;

import java.sql.SQLException;
import java.util.Map;
import java.util.Scanner;

/**
 * Lets the user rate products he/she has purchased.
 */
public class RatingMenu {

    private final RatingDAO ratingDAO = new RatingDAO();

    /**
     * Shows the menu.
     *
     * @param user the logged-in user
     * @param input shared console input helper
     * @param scanner shared scanner
     */
    public void show(User user, InputHelper input, Scanner scanner) {

        System.out.println(ConsoleColors.CYAN +
                "\n=== RATE PURCHASED PRODUCTS ===" + ConsoleColors.RESET);

        try {
            Map<Integer, String> products =
                    ratingDAO.getUnratedPurchases(user.getId());

            if (products.isEmpty()) {
                System.out.println("You have no purchased products to rate.");
                return;
            }

            for (Map.Entry<Integer, String> entry : products.entrySet()) {
                System.out.println("ID " + entry.getKey() + ": " + entry.getValue());
            }

            int productId = input.readInt("Product ID to rate (0 = back): ");

            if (productId == 0) {
                return;
            }

            int score = input.readInt("Score (" + RatingDAO.MIN_SCORE + "-"
                    + RatingDAO.MAX_SCORE + "): ");

            System.out.print("Comment (optional, press Enter to skip): ");
            String comment = InputHelper.checkExit(scanner.nextLine());

            ratingDAO.addRating(user.getId(), productId, score, comment);

            double[] rating = ratingDAO.getProductRating(productId);

            System.out.println(ConsoleColors.GREEN + "Thank you for your rating!"
                    + ConsoleColors.RESET);
            System.out.printf("New average: %.2f (%d ratings)%n",
                    rating[0], (int) rating[1]);

        } catch (SQLException e) {
            System.out.println(ConsoleColors.RED + "Database error: "
                    + e.getMessage() + ConsoleColors.RESET);

        } catch (IllegalArgumentException e) {
            System.out.println(ConsoleColors.RED + e.getMessage()
                    + ConsoleColors.RESET);
        }
    }
}
