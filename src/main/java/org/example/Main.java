package org.example;

import java.util.Scanner;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        AuthService auth = new AuthService();

        while (true) {

            System.out.println("\n=== E-COMMERCE ===");
            System.out.println("1. Login");
            System.out.println("2. Register");
            System.out.println("0. Exit");
            System.out.print("Your choice: ");

            String choice = scanner.nextLine();

            try {

                switch (choice) {

                    case "1":

                        System.out.print("Username: ");
                        String username = scanner.nextLine();

                        System.out.print("Password: ");
                        String password = scanner.nextLine();

                        User user = auth.login(username, password);

                        if (user != null) {
                            System.out.println("Login successful!");
                            System.out.println("Welcome, " +
                                    user.getName() + " " + user.getSurname());
                            System.out.println("Role: " + user.getRole());
                        } else {
                            System.out.println("Invalid username or password.");
                        }

                        break;

                    case "2":

                        System.out.print("Username: ");
                        String newUsername = scanner.nextLine();

                        System.out.print("Password: ");
                        String newPassword = scanner.nextLine();

                        System.out.print("Name: ");
                        String name = scanner.nextLine();

                        System.out.print("Surname: ");
                        String surname = scanner.nextLine();

                        System.out.print("Email: ");
                        String email = scanner.nextLine();

                        auth.register(newUsername, newPassword,
                                name, surname, email);

                        System.out.println("Registration successful!");

                        break;

                    case "0":
                        System.out.println("Goodbye!");
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }

            } catch (SQLIntegrityConstraintViolationException e) {
                System.out.println("Username or email already exists.");
            } catch (SQLException e) {
                System.out.println("Database error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}