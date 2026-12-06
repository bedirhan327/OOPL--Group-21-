package org.example;

/**
 * Displays the startup and shutdown animations.
 */
public class Animation {

    /**
     * Plays the opening animation.
     */
    public static void startup() {

        System.out.println();

        String[] logo = {
                "==================================================",
                "",
                "     SSSSS  H   H   OOO   PPPP",
                "     S      H   H  O   O  P   P",
                "     SSSSS  HHHHH  O   O  PPPP",
                "         S  H   H  O   O  P",
                "     SSSSS  H   H   OOO   P",
                "",
                "             E-COMMERCE SYSTEM",
                "              CMPE343 - GROUP 21",
                "",
                "=================================================="
        };

        printLogo(logo, ConsoleColors.CYAN);

        System.out.println();

        typeText("Welcome to our store!", ConsoleColors.YELLOW);

        System.out.println();

        moveCart(ConsoleColors.CYAN);

        System.out.println();

        progressBar("Opening store", ConsoleColors.GREEN);

        System.out.println();

        typeText("Ready to shop!", ConsoleColors.GREEN);

        pause(400);

        System.out.println();
    }

    /**
     * Plays the closing animation.
     */
    public static void shutdown() {

        System.out.println();

        typeText("Thank you for shopping with us!",
                ConsoleColors.YELLOW);

        System.out.println();

        progressBar("Closing store", ConsoleColors.YELLOW);

        System.out.println();

        moveCart(ConsoleColors.CYAN);

        System.out.println();

        String[] goodbye = {
                "==================================================",
                "",
                "        GGG    OOO    OOO   DDDD",
                "       G      O   O  O   O  D   D",
                "       G  GG  O   O  O   O  D   D",
                "        GGG    OOO    OOO   DDDD",
                "",
                "        BBBB   Y   Y  EEEEE",
                "        B   B   Y Y   E",
                "        BBBB     Y    EEEE",
                "        B   B    Y    E",
                "        BBBB     Y    EEEEE",
                "",
                "              See you next time!",
                "              CMPE343 - GROUP 21",
                "",
                "=================================================="
        };

        printLogo(goodbye, ConsoleColors.CYAN);

        System.out.println();
    }

    /**
     * Displays an ASCII logo line by line.
     *
     * @param logo the lines of the logo
     * @param color the logo color
     */
    private static void printLogo(String[] logo, String color) {

        System.out.print(color + ConsoleColors.BOLD);

        for (String line : logo) {

            System.out.println(line);
            System.out.flush();

            pause(100);
        }

        System.out.print(ConsoleColors.RESET);
    }

    /**
     * Moves a shopping cart across the console.
     *
     * @param color the cart color
     */
    private static void moveCart(String color) {

        // Plain ASCII, so it is shown correctly in every terminal
        // (an emoji becomes "?" in the Windows cmd window).
        String cart = "[_]o";

        int distance = 35;

        for (int i = 0; i <= distance; i++) {

            System.out.print("\r" + color
                    + "|"
                    + " ".repeat(i)
                    + cart
                    + " ".repeat(distance - i)
                    + "|"
                    + ConsoleColors.RESET);

            System.out.flush();

            pause(65);
        }

        System.out.println();
    }

    /**
     * Displays an animated progress bar.
     *
     * @param message the progress message
     * @param color the progress bar color
     */
    private static void progressBar(String message, String color) {

        String[] spinner = {"|", "/", "-", "\\"};

        int width = 25;

        for (int i = 0; i <= width; i++) {

            int percentage = i * 100 / width;

            String bar = "#".repeat(i)
                    + "-".repeat(width - i);

            System.out.print("\r" + color
                    + message + " "
                    + spinner[i % 4]
                    + " [" + bar + "] "
                    + String.format("%3d%%", percentage)
                    + ConsoleColors.RESET);

            System.out.flush();

            pause(70);
        }

        System.out.println();
    }

    /**
     * Displays text one character at a time.
     *
     * @param message the text to display
     * @param color the text color
     */
    private static void typeText(String message, String color) {

        System.out.print(color + ConsoleColors.BOLD);

        for (int i = 0; i < message.length(); i++) {

            System.out.print(message.charAt(i));
            System.out.flush();

            pause(35);
        }

        System.out.println(ConsoleColors.RESET);
    }

    /**
     * Pauses the animation.
     *
     * @param milliseconds the pause duration
     */
    private static void pause(int milliseconds) {

        try {

            Thread.sleep(milliseconds);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
        }
    }
}
