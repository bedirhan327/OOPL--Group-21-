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

        Scanner scanner = new Scanner(System.in);
        InputHelper input = new InputHelper(scanner);
        AuthService auth = new AuthService();

        Animation.startup();

        while (true) {

            System.out.println(ConsoleColors.CYAN + ConsoleColors.BOLD
                    + "\n=== E-COMMERCE ===" + ConsoleColors.RESET);

            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");

            int choice = input.readInt("Your choice: ");

            try {

                switch (choice) {

                    case 1:

                        System.out.print("Username: ");
                        String username = scanner.nextLine();

                        System.out.print("Password: ");
                        String password = scanner.nextLine();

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

                        System.out.print("Username: ");
                        String newUsername = scanner.nextLine();

                        System.out.print("Password: ");
                        String newPassword = scanner.nextLine();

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