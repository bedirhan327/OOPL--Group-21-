package org.example;

import java.util.Scanner;

/**
 * Handles and validates user input.
 */
public class InputHelper {

    private final Scanner scanner;

    /**
     * Creates an input helper.
     *
     * @param scanner the scanner used to read input
     */
    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    /**
     * Reads a non-empty string.
     *
     * @param message the message shown to the user
     * @return the entered string
     */
    public String readString(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    /**
     * Reads a valid integer.
     *
     * @param message the message shown to the user
     * @return the entered integer
     */
    public int readInt(String message) {
        while (true) {
            System.out.print(message);

            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads and validates an email address.
     *
     * @param message the message shown to the user
     * @return a valid email address
     */
    public String readEmail(String message) {
        while (true) {
            String email = readString(message);

            if (email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return email;
            }

            System.out.println("Invalid email address.");
        }
    }

    /**
     * Reads a yes or no answer.
     *
     * @param message the question shown to the user
     * @return true for yes, false for no
     */
    public boolean readYesNo(String message) {
        while (true) {
            String input = readString(message + " (y/n): ");

            if (input.equalsIgnoreCase("y")) {
                return true;
            }

            if (input.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Please enter y or n.");
        }
    }

    /**
     * Reads a string that may be left blank.
     *
     * @param message prompt displayed to the user
     * @return trimmed input, or null when blank
     */
    public String readOptionalString(String message) {
        System.out.print(message);
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? null : input;
    }
}