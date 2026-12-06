package org.example;

import java.util.Scanner;

/**
 * Handles and validates user input.
 */
public class InputHelper {

    /** Command that cancels the current operation at any prompt. */
    public static final String EXIT_COMMAND = "/exit";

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
            String input = nextLine();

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
                return Integer.parseInt(nextLine());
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
        String input = nextLine();
        return input.isEmpty() ? null : input;
    }

    /**
     * Shows a message and reads one line as it is (may be empty).
     *
     * @param message prompt displayed to the user
     * @return the trimmed input
     * @throws InputCancelledException if the user types the exit command
     */
    public String readLine(String message) {
        System.out.print(message);
        return nextLine();
    }

    /**
     * Reads the next line and checks it for the exit command.
     *
     * @return the trimmed input
     * @throws InputCancelledException if the user types the exit command
     */
    private String nextLine() {
        return checkExit(scanner.nextLine());
    }

    /**
     * Checks a line that was read directly from a Scanner.
     *
     * @param line the line the user entered
     * @return the trimmed line
     * @throws InputCancelledException if the line is the exit command
     */
    public static String checkExit(String line) {
        String trimmed = line.trim();

        if (trimmed.equalsIgnoreCase(EXIT_COMMAND)) {
            throw new InputCancelledException();
        }

        return trimmed;
    }

    /**
     * Prints the hint that explains the exit command.
     */
    public static void printExitHint() {
        System.out.println(ConsoleColors.YELLOW + "(Type " + EXIT_COMMAND
                + " at any prompt to cancel and return to this menu)"
                + ConsoleColors.RESET);
    }

    /**
     * Prints the message shown after an operation is cancelled.
     */
    public static void printCancelled() {
        System.out.println(ConsoleColors.YELLOW
                + "Operation cancelled. Returning to the menu."
                + ConsoleColors.RESET);
    }
}
