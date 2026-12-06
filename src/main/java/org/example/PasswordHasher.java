package org.example;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Handles password hashing and verification.
 */
public class PasswordHasher {

    /**
     * Hashes a password using BCrypt.
     *
     * @param password the original password
     * @return the hashed password
     */
    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    /**
     * Checks if the password matches the stored hash.
     *
     * @param password the entered password
     * @param hash the stored password hash
     * @return true if the password matches, false otherwise
     */
    public static boolean verify(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}