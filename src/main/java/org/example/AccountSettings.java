package org.example;

import java.sql.SQLException;

/**
 * Allows a user to change account fields with undo support.
 */
public class AccountSettings {

    private final User user;
    private final InputHelper input;
    private final UndoManager undoManager;
    private final UserDAO userDAO = new UserDAO();

    /**
     * Creates account settings for one logged-in user.
     *
     * @param user        account owner
     * @param input       shared console input helper
     * @param undoManager shared undo history
     */
    public AccountSettings(User user, InputHelper input,
                           UndoManager undoManager) {
        this.user = user;
        this.input = input;
        this.undoManager = undoManager;
    }

    /** Shows account fields until the user returns. */
    public void show() {
        while (true) {
            UserDAO.UserData current;
            try {
                current = loadCurrent();
            } catch (IllegalStateException e) {
                System.out.println(ConsoleColors.RED + e.getMessage()
                        + ConsoleColors.RESET);
                return;
            }

            System.out.println("\n=== ACCOUNT SETTINGS ===");
            System.out.println("1. Name     [" + show(current.getName()) + "]");
            System.out.println("2. Surname  [" + show(current.getSurname()) + "]");
            System.out.println("3. Email    [" + show(current.getEmail()) + "]");
            System.out.println("4. Phone    [" + show(current.getPhone()) + "]");
            System.out.println("5. Address  [" + show(current.getAddress()) + "]");
            System.out.println("6. Password [********]");
            System.out.println("0. Back");

            int choice = input.readInt("Your choice: ");

            if (choice == 0) {
                return;
            }

            try {
                switch (choice) {
                    case 1:
                        update("name", input.readString("New name (current: " + show(current.getName()) + "): "));
                        break;
                    case 2:
                        update("surname", input.readString("New surname (current: " + show(current.getSurname()) + "): "));
                        break;
                    case 3:
                        update("email", input.readEmail("New email (current: " + show(current.getEmail()) + "): "));
                        break;
                    case 4:
                        updateOptional("phone", "New phone (current: " + show(current.getPhone()) + ", empty to clear): ");
                        break;
                    case 5:
                        updateOptional("address", "New address (current: " + show(current.getAddress()) + ", empty to clear): ");
                        break;
                    case 6:
                        updatePassword();
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            } catch (SQLException | IllegalArgumentException e) {
                System.out.println(ConsoleColors.RED
                        + "Update failed: " + e.getMessage()
                        + ConsoleColors.RESET);
            }
        }
    }

    /**
     * Reads the current account data from the database.
     *
     * @return the current user data
     * @throws IllegalStateException if the data cannot be read
     */
    private UserDAO.UserData loadCurrent() {
        try {
            UserDAO.UserData data = userDAO.findById(user.getId());
            if (data != null) {
                return data;
            }
        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Could not load account: " + e.getMessage(), e);
        }
        throw new IllegalStateException("User not found.");
    }

    /**
     * Formats a value for display; empty values are shown as "-".
     *
     * @param value the value to show
     * @return the value, or "-" when it is null or blank
     */
    private static String show(String value) {
        return value == null || value.isBlank() ? "-" : value;
    }

    private void update(String field, String newValue) throws SQLException {
        UserDAO.UserData data = userDAO.findById(user.getId());
        if (data == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String oldValue = switch (field) {
            case "name" -> data.getName();
            case "surname" -> data.getSurname();
            case "email" -> data.getEmail();
            default -> throw new IllegalArgumentException("Unknown field.");
        };

        if (oldValue != null && oldValue.equals(newValue)) {
            System.out.println("No change was made.");
            return;
        }

        undoManager.execute(
                new AccountUpdateCommand(user, field, oldValue, newValue));
        System.out.println("Account field updated.");
    }

    private void updateOptional(String field, String message)
            throws SQLException {
        UserDAO.UserData data = userDAO.findById(user.getId());
        if (data == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String oldValue = field.equals("phone")
                ? data.getPhone()
                : data.getAddress();
        String newValue = input.readOptionalString(message);

        if (oldValue == null
                ? newValue == null
                : oldValue.equals(newValue)) {
            System.out.println("No change was made.");
            return;
        }

        undoManager.execute(
                new AccountUpdateCommand(user, field, oldValue, newValue));
        System.out.println("Account field updated.");
    }

    private void updatePassword() throws SQLException {
        UserDAO.UserData data = userDAO.findById(user.getId());
        if (data == null) {
            throw new IllegalArgumentException("User not found.");
        }

        String current = input.readPassword("Current password: ");
        if (!PasswordHasher.verify(current, data.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is wrong.");
        }

        String password = input.readNewPassword();

        String oldHash = data.getPasswordHash();
        String newHash = PasswordHasher.hash(password);

        undoManager.execute(
                new AccountUpdateCommand(
                        user, "password_hash", oldHash, newHash));
        System.out.println("Password updated.");
    }
}
