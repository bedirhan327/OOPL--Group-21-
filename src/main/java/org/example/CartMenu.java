package org.example;

import java.sql.SQLException;
import java.util.List;

/**
 * Lets the user view and manage the shopping cart.
 */
public class CartMenu {

    private final CartDAO cartDAO = new CartDAO();

    public void show(User user, InputHelper input) {

        while (true) {

            System.out.println(ConsoleColors.CYAN +
                    "\n=== MY CART ===" + ConsoleColors.RESET);

            System.out.println("1. View cart");
            System.out.println("2. Add product to cart");
            System.out.println("3. Change quantity");
            System.out.println("4. Remove product from cart");
            System.out.println("5. Clear cart");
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

    private void addProduct(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");
        int quantity = input.readInt("Quantity: ");

        cartDAO.addToCart(userId, productId, quantity);
        printSuccess("Product added to cart.");
    }

    private void changeQuantity(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");
        int quantity = input.readInt("New quantity: ");

        if (cartDAO.updateQuantity(userId, productId, quantity)) {
            printSuccess("Quantity updated.");
        } else {
            printError("This product is not in your cart.");
        }
    }

    private void removeProduct(int userId, InputHelper input)
            throws SQLException {

        int productId = input.readInt("Product ID: ");

        if (cartDAO.removeFromCart(userId, productId)) {
            printSuccess("Product removed from cart.");
        } else {
            printError("This product is not in your cart.");
        }
    }

    private void printSuccess(String message) {
        System.out.println(ConsoleColors.GREEN + message + ConsoleColors.RESET);
    }

    private void printError(String message) {
        System.out.println(ConsoleColors.RED + message + ConsoleColors.RESET);
    }
}
