package org.example;

import java.io.Console;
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

            if (InputValidator.isValidEmail(email)) {
                return email;
            }

            System.out.println(ConsoleColors.RED + "Invalid email address. "
                    + InputValidator.EMAIL_RULES + ConsoleColors.RESET);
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
     * Reads a password without showing it on the screen.
     * In a real terminal (cmd, PowerShell, Linux terminal) the typed
     * characters are hidden. Some IDE consoles have no real terminal;
     * there the input is read normally.
     *
     * @param message prompt displayed to the user
     * @return the entered password
     * @throws InputCancelledException if the user types the exit command
     */
    public String readPassword(String message) {
        Console console = System.console();

        if (isRealTerminal(console)) {
            char[] chars = console.readPassword("%s", message);

            if (chars == null) {
                throw new InputCancelledException();
            }

            String password = new String(chars);
            java.util.Arrays.fill(chars, ' ');

            if (password.trim().equalsIgnoreCase(EXIT_COMMAND)) {
                throw new InputCancelledException();
            }

            return password;
        }

        System.out.print(message);
        String line = scanner.nextLine();

        if (line.trim().equalsIgnoreCase(EXIT_COMMAND)) {
            throw new InputCancelledException();
        }

        return line;
    }

    /**
     * Checks whether the program runs in a real terminal window.
     * Java 22+ may return a Console object inside an IDE as well,
     * so isTerminal() is used when it exists (called by reflection
     * because the project is compiled for Java 21).
     *
     * @param console the console from System.console(), may be null
     * @return true for a real terminal such as cmd or PowerShell
     */
    public static boolean isRealTerminal(Console console) {
        if (console == null) {
            return false;
        }

        try {
            return (Boolean) Console.class.getMethod("isTerminal")
                    .invoke(console);
        } catch (NoSuchMethodException e) {
            return true;
        } catch (ReflectiveOperationException e) {
            return false;
        }
    }

    /**
     * Reads a new password, shows the rules and asks for it twice.
     * Repeats until a valid password is entered twice the same way.
     *
     * @return the new password
     * @throws InputCancelledException if the user types the exit command
     */
    public String readNewPassword() {
        System.out.println(ConsoleColors.YELLOW + InputValidator.PASSWORD_RULES
                + ConsoleColors.RESET);

        while (true) {
            String password = readPassword("Password: ");
            String error = InputValidator.checkPassword(password);

            if (error != null) {
                System.out.println(ConsoleColors.RED + error
                        + ConsoleColors.RESET);
                continue;
            }

            String again = readPassword("Repeat password: ");

            if (!password.equals(again)) {
                System.out.println(ConsoleColors.RED
                        + "Passwords do not match." + ConsoleColors.RESET);
                continue;
            }

            return password;
        }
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
