package org.example;

import java.nio.charset.StandardCharsets;

/**
 * Validation rules for e-mail addresses and passwords.
 * All checks are kept in one place so registration, account settings
 * and the database layer use exactly the same rules.
 */
public final class InputValidator {

    /** Minimum password length. */
    public static final int MIN_PASSWORD_LENGTH = 8;

    /** BCrypt only uses the first 72 bytes of a password. */
    public static final int MAX_PASSWORD_BYTES = 72;

    /** Maximum e-mail length (users.email is VARCHAR(100)). */
    public static final int MAX_EMAIL_LENGTH = 100;

    /** Rules shown to the user before a new password is entered. */
    public static final String PASSWORD_RULES =
            "Password rules: at least " + MIN_PASSWORD_LENGTH
            + " characters, at least one letter and one digit,"
            + " no spaces, and not the same character repeated"
            + " (e.g. 11111111).";

    /** Format shown to the user before an e-mail is entered. */
    public static final String EMAIL_RULES =
            "E-mail format: name@domain.com (letters, digits and . _ % + -"
            + " before @, a real domain after @).";

    /**
     * Local part: letters, digits and . _ % + - ; no dot at the start or end
     * and no two dots in a row. It must contain at least one letter or digit,
     * so addresses made only of special characters are rejected.
     */
    private static final String LOCAL =
            "(?=[^@]*[A-Za-z0-9])[A-Za-z0-9_%+-]+(\\.[A-Za-z0-9_%+-]+)*";

    /**
     * Domain: labels of letters, digits and hyphens (a label cannot start or
     * end with a hyphen), followed by a top-level domain of 2+ letters.
     */
    private static final String DOMAIN =
            "([A-Za-z0-9]([A-Za-z0-9-]*[A-Za-z0-9])?\\.)+[A-Za-z]{2,}";

    private static final String EMAIL_PATTERN = "^" + LOCAL + "@" + DOMAIN + "$";

    private InputValidator() {
    }

    /**
     * Checks whether an e-mail address has a valid format.
     *
     * @param email the address to check
     * @return true if the address is valid
     */
    public static boolean isValidEmail(String email) {
        return email != null
                && email.length() <= MAX_EMAIL_LENGTH
                && email.matches(EMAIL_PATTERN);
    }

    /**
     * Checks a new password and returns the first broken rule.
     *
     * @param password the password to check
     * @return an error message, or null when the password is acceptable
     */
    public static String checkPassword(String password) {
        if (password == null || password.length() < MIN_PASSWORD_LENGTH) {
            return "Password must be at least " + MIN_PASSWORD_LENGTH
                    + " characters.";
        }

        if (password.getBytes(StandardCharsets.UTF_8).length
                > MAX_PASSWORD_BYTES) {
            return "Password is too long (max " + MAX_PASSWORD_BYTES
                    + " bytes).";
        }

        if (password.chars().anyMatch(Character::isWhitespace)) {
            return "Password cannot contain spaces.";
        }

        if (password.chars().distinct().count() == 1) {
            return "Password cannot be the same character repeated.";
        }

        if (password.chars().noneMatch(Character::isLetter)
                || password.chars().noneMatch(Character::isDigit)) {
            return "Password must contain at least one letter and one digit.";
        }

        return null;
    }

    /**
     * Throws an exception when the password breaks a rule.
     *
     * @param password the password to check
     * @throws IllegalArgumentException if the password is not acceptable
     */
    public static void requireValidPassword(String password) {
        String error = checkPassword(password);

        if (error != null) {
            throw new IllegalArgumentException(error);
        }
    }
}
