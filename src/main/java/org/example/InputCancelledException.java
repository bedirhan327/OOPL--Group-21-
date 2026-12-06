package org.example;

/**
 * Thrown when the user types the exit command ({@value InputHelper#EXIT_COMMAND})
 * at any prompt. The menus catch it, cancel the current operation and
 * show the menu again, so the user is never stuck inside a form.
 */
public class InputCancelledException extends RuntimeException {

    /**
     * Creates the exception with a default message.
     */
    public InputCancelledException() {
        super("Operation cancelled.");
    }
}
