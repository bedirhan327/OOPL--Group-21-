package org.example;

import java.sql.SQLException;
import java.util.List;

/**
 * Lets the user view and manage the shopping cart.
 */
public class CartMenu {

    private final CartDAO cartDAO = new CartDAO();
    private final CouponDAO couponDAO = new CouponDAO();
    private final CheckoutService checkoutService = new CheckoutService();

    /**
     * Shows the menu.
     *
     * @param user the logged-in user
     * @param input shared console input helper
     */
    public void show(User user, InputHelper input) {

        while (true) {

            System.out.println(ConsoleColors.CYAN +
                    "\n=== MY CART ===" + ConsoleColors.RESET);

            System.out.println("1. View cart");
            System.out.println("2. Add product to cart");
            System.out.println("3. Change quantity");
            System.out.println("4. Remove product from cart");
            System.out.println("5. Clear cart");
            System.out.println("6. Checkout");
            System.out.println("0. Back");

            int choice = input.readInt("Your choice: ");

            try {
                switch (choice) {
                    case 1:
                        viewCart(user.getId());
                        break;

                    case 2:
                        addProduct(user.getId(), input);
                        break;

                    case 3:
                        changeQuantity(user.getId(), input);
                        break;

                    case 4:
                        removeProduct(user.getId(), input);
                        break;

                    case 5:
                        if (input.readYesNo("Remove all products from the cart?")) {
                            cartDAO.clearCart(user.getId());
                            printSuccess("Cart cleared.");
                        }
                        break;

                    case 6:
                        checkout(user.getId(), input);
                        break;

                    case 0:
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (SQLException e) {
                printError("Database error: " + e.getMessage());

            } catch (IllegalArgumentException e) {
                printError(e.getMessage());
            }
        }
    }

    /**
     * Prints the cart and returns its items.
     *
     * @param userId id of the user (users.user_id)
     * @return the items in the cart
     * @throws SQLException when a database operation fails
     */
    public List<CartItem> viewCart(int userId) throws SQLException {

        List<CartItem> items = cartDAO.getCartItems(userId);

        if (items.isEmpty()) {
            System.out.println("Your cart is empty.");
            return items;
        }

        for (CartItem item : items) {

            System.out.println("------------------------------");
            System.out.println("Product ID: " + item.getProductId());
            System.out.println("Name: " + item.getProductName());
            System.out.println("Unit price: " + item.getUnitPrice()
                    + " TL + %" + item.getVatRate() + " VAT");
            System.out.println("Quantity: " + item.getQuantity());
            System.out.println("Line total (with VAT): "
                    + item.getLineTotal() + " TL");

            if (!item.hasEnoughStock()) {
                System.out.println(ConsoleColors.RED
                        + "Only " + item.getStockQuantity()
                        + " left in stock!" + ConsoleColors.RESET);
            }
        }

        ShippingPolicy shipping = ShippingPolicy.load();
        new CartSummary(items, null, shipping).print();

        System.out.println("(Free shipping for orders of "
                + shipping.getFreeShippingThreshold() + " TL and above)");

        return items;
    }

    /**
     * Shows the cart, optionally applies a coupon and completes the order.
     *
     * @param userId id of the user (users.user_id)
     * @param input shared console input helper
     * @throws SQLException when a database operation fails
     */
    private void checkout(int userId, InputHelper input) throws SQLException {

        List<CartItem> items = viewCart(userId);

        if (items.isEmpty()) {
            return;
        }

        Coupon coupon = null;
        List<Coupon> coupons = couponDAO.getAvailableCoupons(userId);

        if (!coupons.isEmpty()) {

            System.out.println("\nYour coupons:");
            for (Coupon c : coupons) {
                System.out.println("- " + c);
            }

            if (input.readYesNo("Do you want to use a coupon?")) {
                String code = input.readString("Coupon code: ").toUpperCase();
                coupon = couponDAO.findUsableCoupon(userId, code);

                if (coupon == null) {
                    printError("Invalid coupon code. Continuing without a coupon.");
                }
            }
        }

        CartSummary summary;
        try {
            summary = new CartSummary(items, coupon, ShippingPolicy.load());
        } catch (IllegalArgumentException e) {
            printError(e.getMessage() + " Continuing without a coupon.");
            coupon = null;
            summary = new CartSummary(items, null, ShippingPolicy.load());
        }

        System.out.println(ConsoleColors.CYAN + "\n=== ORDER SUMMARY ==="
                + ConsoleColors.RESET);
        summary.print();
        System.out.println("Payment method: Cash on Delivery (COD)");

        if (!input.readYesNo("Confirm the order?")) {
            System.out.println("Checkout cancelled.");
            return;
        }

        try {
            int orderId = checkoutService.checkout(userId, coupon);

            printSuccess("Order #" + orderId + " completed and delivered!");
            System.out.println(ConsoleColors.YELLOW
                    + "You earned 1 spin on the coupon wheel!"
                    + ConsoleColors.RESET);

        } catch (CheckoutException e) {
            printError("Order could not be completed: " + e.getMessage());
        }
    }

    /**
     * Asks for a product id and quantity and adds it to the cart.
     *
     * @param userId id of the user (users.user_id)
     * @param input shared console input helper
     * @throws SQLException when a database operation fails
     */
    private void addProduct(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");
        int quantity = input.readInt("Quantity: ");

        cartDAO.addToCart(userId, productId, quantity);
        printSuccess("Product added to cart.");
    }

    /**
     * Asks for a product id and a new quantity.
     *
     * @param userId id of the user (users.user_id)
     * @param input shared console input helper
     * @throws SQLException when a database operation fails
     */
    private void changeQuantity(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");

        CartItem current = null;
        for (CartItem item : cartDAO.getCartItems(userId)) {
            if (item.getProductId() == productId) {
                current = item;
            }
        }

        if (current == null) {
            printError("This product is not in your cart.");
            return;
        }

        System.out.println("Current quantity of " + current.getProductName()
                + ": " + current.getQuantity()
                + " (in stock: " + current.getStockQuantity() + ")");
        int quantity = input.readInt("New quantity: ");

        if (cartDAO.updateQuantity(userId, productId, quantity)) {
            printSuccess("Quantity updated.");
        } else {
            printError("This product is not in your cart.");
        }
    }

    /**
     * Asks for a product id and removes it from the cart.
     *
     * @param userId id of the user (users.user_id)
     * @param input shared console input helper
     * @throws SQLException when a database operation fails
     */
    private void removeProduct(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");

        if (cartDAO.removeFromCart(userId, productId)) {
            printSuccess("Product removed from cart.");
        } else {
            printError("This product is not in your cart.");
        }
    }

    /**
     * Prints a message in green.
     *
     * @param message text to print
     */
    private void printSuccess(String message) {
        System.out.println(ConsoleColors.GREEN + message + ConsoleColors.RESET);
    }

    /**
     * Prints a message in red.
     *
     * @param message text to print
     */
    private void printError(String message) {
        System.out.println(ConsoleColors.RED + message + ConsoleColors.RESET);
    }
}
