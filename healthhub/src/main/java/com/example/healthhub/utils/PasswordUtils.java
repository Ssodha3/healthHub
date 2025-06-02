package com.example.healthhub.utils;

import android.util.Base64;

import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Utility class for password hashing and verification.
 * Uses PBKDF2 with HMAC-SHA1 for secure password storage.
 */
public class PasswordUtils {
    private static final int ITERATIONS = 10000;
    private static final int KEY_LENGTH = 256;
    private static final int SALT_BYTES = 32;
    private static final String DELIMITER = ":";

    /**
     * Hash a password for storage.
     *
     * @param password The plain text password to hash
     * @return A string containing the salt and hashed password
     */
    public static String hashPassword(String password) throws NoSuchAlgorithmException, InvalidKeySpecException {
        // Generate a random salt
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);

        // Hash the password
        byte[] hash = generateHash(password, salt);

        // Format as "salt:hash" for storage
        return Base64.encodeToString(salt, Base64.NO_WRAP) + DELIMITER +
                Base64.encodeToString(hash, Base64.NO_WRAP);
    }

    /**
     * Verify a password against a stored hash.
     *
     * @param password The plain text password to verify
     * @param storedHash The stored password hash to compare against
     * @return true if the password matches, false otherwise
     */
    public static boolean verifyPassword(String password, String storedHash)
            throws NoSuchAlgorithmException, InvalidKeySpecException {

        // Split the stored hash into salt and hash components
        String[] parts = storedHash.split(DELIMITER);
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid stored hash format");
        }

        byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);
        byte[] hash = Base64.decode(parts[1], Base64.NO_WRAP);

        // Hash the input password with the stored salt
        byte[] testHash = generateHash(password, salt);

        // Compare the hashes (constant time comparison to prevent timing attacks)
        int diff = hash.length ^ testHash.length;
        for (int i = 0; i < hash.length && i < testHash.length; i++) {
            diff |= hash[i] ^ testHash[i];
        }

        return diff == 0;
    }

    /**
     * Generate a hash of a password with the given salt.
     *
     * @param password The password to hash
     * @param salt The salt to use
     * @return The hashed password
     */
    private static byte[] generateHash(String password, byte[] salt)
            throws NoSuchAlgorithmException, InvalidKeySpecException {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(),
                salt,
                ITERATIONS,
                KEY_LENGTH);

        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1");
        return factory.generateSecret(spec).getEncoded();
    }
}