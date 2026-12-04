package org.example;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Handles password hashing and verification.
 */
public class PasswordHasher {

    public static String hash(String password) {
        return BCrypt.hashpw(password, BCrypt.gensalt());
    }

    public static boolean verify(String password, String hash) {
        return BCrypt.checkpw(password, hash);
    }
}