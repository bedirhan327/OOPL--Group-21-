package org.example;

/**
 * Displays startup and shutdown animations.
 */
public class Animation {

    /**
     * Displays the startup animation.
     */
    public static void startup() {

        System.out.println(ConsoleColors.CYAN);
        System.out.println("==========================");
        System.out.println("     E-COMMERCE SYSTEM");
        System.out.println("==========================");
        System.out.print("Loading");

        animate();

        System.out.println("\nWelcome!");
        System.out.println(ConsoleColors.RESET);
    }

    /**
     * Displays the shutdown animation.
     */
    public static void shutdown() {

        System.out.print(ConsoleColors.CYAN + "Closing application");

        animate();

        System.out.println("\nThank you for visiting!");
        System.out.println(ConsoleColors.RESET);
    }

    /**
     * Prints three dots with a short delay.
     */
    private static void animate() {

        for (int i = 0; i < 3; i++) {
            System.out.print(".");
            System.out.flush();

            try {
                Thread.sleep(400);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
