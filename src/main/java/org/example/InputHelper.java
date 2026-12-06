package org.example;

import java.util.Scanner;

/**
 * Handles and validates user input.
 */
public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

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

    public String readEmail(String message) {
        while (true) {
            String email = readString(message);

            if (email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
                return email;
            }

            System.out.println("Invalid email address.");
        }
    }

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