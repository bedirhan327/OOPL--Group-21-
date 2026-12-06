package org.example;

import java.sql.SQLException;
import java.util.Scanner;

/**
 * Operations every role has: browse products, cart and checkout,
 * purchase history, coupons, rating, account settings and undo.
 * Customer, Seller and Admin menus all use this class, so the
 * options are written only once.
 */
public class CustomerOperations {

    /** Number of the first option shown by {@link #printOptions()}. */
    public static final int FIRST = 1;

    /** Number of the last option shown by {@link #printOptions()}. */
    public static final int LAST = 7;

    private final User user;
    private final InputHelper input;
    private final Scanner scanner;
    private final UndoManager undoManager;

    private final ProductMenu productMenu = new ProductMenu();
    private final CartMenu cartMenu = new CartMenu();
    private final PurchaseHistory history = new PurchaseHistory();
    private final CouponWheel couponWheel = new CouponWheel();
    private final RatingMenu ratingMenu = new RatingMenu();

    /**
     * @param user        the logged-in user
     * @param input       shared console input helper
     * @param scanner     shared scanner
     * @param undoManager shared undo history for the login session
     */
    public CustomerOperations(User user, InputHelper input, Scanner scanner,
                              UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.scanner = scanner;
        this.undoManager = undoManager;
    }

    /** Prints options 1-7. */
    public void printOptions() {
        System.out.println("1. Browse products");
        System.out.println("2. My cart / checkout");
        System.out.println("3. Purchase history");
        System.out.println("4. Coupons (wheel of fortune)");
        System.out.println("5. Rate purchased products");
        System.out.println("6. Account settings");
        System.out.println("7. Undo my last change");
    }

    /**
     * Runs one of the options 1-7.
     *
     * @param choice the number the user entered
     * @return true if the choice was one of these options
     */
    public boolean handle(int choice) {
        switch (choice) {
            case 1 -> productMenu.show(scanner);
            case 2 -> cartMenu.show(user, input);
            case 3 -> history.show(user.getId());
            case 4 -> couponWheel.show(user, input);
            case 5 -> ratingMenu.show(user, input, scanner);
            case 6 -> new AccountSettings(user, input, undoManager).show();
            case 7 -> undo();
            default -> {
                return false;
            }
        }
        return true;
    }

    /**
     * Undoes the last change of this session after the user confirms.
     */
    private void undo() {
        try {
            undoManager.undoLast();
        } catch (SQLException e) {
            System.out.println(ConsoleColors.RED + "Undo failed: "
                    + e.getMessage() + ConsoleColors.RESET);
        }
    }
}
