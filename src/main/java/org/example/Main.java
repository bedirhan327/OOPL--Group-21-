package org.example;

import java.util.Scanner;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Main class of the e-commerce application.
 */
public class Main {

    /**
     * Starts the application and handles the main menu.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        // In a Windows terminal (cmd) the keyboard input uses the console's
        // code page, e.g. CP857 for Turkish. Reading with that charset keeps
        // letters like ğ, ş and İ correct. In an IDE the default is used.
        java.io.Console console = System.console();
        java.nio.charset.Charset inputCharset =
                InputHelper.isRealTerminal(console)
                        ? console.charset()
                        : java.nio.charset.Charset.defaultCharset();

        Scanner scanner = new Scanner(System.in, inputCharset);
        InputHelper input = new InputHelper(scanner);
        AuthService auth = new AuthService();

        Animation.startup();

        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== E-COMMERCE ===" + ConsoleColors.RESET);

            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");
            InputHelper.printExitHint();

            try {

                int choice = input.readInt("Your choice: ");

                switch (choice) {

                    case 1:

                        String username = input.readLine("Username: ");
                        String password = input.readPassword("Password: ");

                        User user = auth.login(username, password);

                        if (user != null) {
                            System.out.println(ConsoleColors.GREEN
                                    + "Login successful!"
                                    + ConsoleColors.RESET);

                            MenuRouter.open(user, input, scanner);

                        } else {
                            System.out.println(ConsoleColors.RED
                                    + "Invalid username or password."
                                    + ConsoleColors.RESET);
                        }

                        break;

                    case 2:

                        String newUsername = input.readString("Username: ");
                        String newPassword = input.readNewPassword();

                        String name = input.readString("Name: ");
                        String surname = input.readString("Surname: ");
                        String email = input.readEmail("Email: ");

                        auth.register(newUsername, newPassword,
                                name, surname, email);

                        System.out.println(ConsoleColors.GREEN
                                + "Registration successful!"
                                + ConsoleColors.RESET);

                        break;

                    case 0:

                        Animation.shutdown();
                        return;

                    default:

                        System.out.println(ConsoleColors.YELLOW
                                + "Invalid choice."
                                + ConsoleColors.RESET);
                }

            } catch (InputCancelledException e) {

                InputHelper.printCancelled();

            } catch (SQLIntegrityConstraintViolationException e) {

                System.out.println(ConsoleColors.RED
                        + "Username or email already exists."
                        + ConsoleColors.RESET);

            } catch (SQLException e) {

                System.out.println(ConsoleColors.RED
                        + "Database error: " + e.getMessage()
                        + ConsoleColors.RESET);

            } catch (IllegalArgumentException e) {

                System.out.println(ConsoleColors.YELLOW
                        + e.getMessage() + ConsoleColors.RESET);
            }
        }
    }
}