package utils;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordManagerUtils {

    // Character sets (stable and testable)
    private static final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
    private static final String DIGITS = "0123456789";

    // Align special characters with your validation regex group:
    // [!@#$%^&*(),.?":{}|<>]
    // Note: " must be escaped in Java strings as \"
    private static final String SPECIALS = "!@#$%^&*(),.?\":{}|<>";

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * Validates a password based on the following criteria:
     * - At least 8 characters
     * - At least one lowercase letter
     * - At least one uppercase letter
     * - At least one number
     * - At least one special character
     *
     * @param password the password to be validated
     * @throws InvalidPasswordException if the password does not meet the criteria
     */
    public static void isValidPassword(final String password) throws InvalidPasswordException {
        if (password == null) {
            throw new InvalidPasswordException("Password must not be null.");
        }

        // Check if the password has at least 8 characters
        if (password.length() < 8) {
            throw new InvalidPasswordException("Password must be at least 8 characters long.");
        }

        // Check if the password contains at least one lowercase letter
        if (!password.matches(".*[a-z].*")) {
            throw new InvalidPasswordException("Password must contain at least one lowercase letter.");
        }

        // Check if the password contains at least one uppercase letter
        if (!password.matches(".*[A-Z].*")) {
            throw new InvalidPasswordException("Password must contain at least one uppercase letter.");
        }

        // Check if the password contains at least one digit
        if (!password.matches(".*\\d.*")) {
            throw new InvalidPasswordException("Password must contain at least one number.");
        }

        // Check if the password contains at least one special character
        if (!password.matches(".*[!@#$%^&*(),.?\":{}|<>].*")) {
            throw new InvalidPasswordException("Password must contain at least one special character.");
        }
    }

    /**
     * Generates a password with configurable length and character categories.
     *
     * Requirements:
     * - Length must be between 1 and 256 (inclusive)
     * - Must be possible to include letters, digits, special characters
     * - Must be possible to choose flexible length 1..256
     * - If no categories selected -> error
     * - Uses SecureRandom
     *
     * Design choice (stronger / easier to justify):
     * - Guarantees at least one character from each selected category, then fills the rest and shuffles.
     */
    public static String generatePassword(int length,
                                          boolean includeLetters,
                                          boolean includeDigits,
                                          boolean includeSpecial) {

        if (length < 1 || length > 256) {
            throw new IllegalArgumentException("Password length must be between 1 and 256.");
        }
        if (!includeLetters && !includeDigits && !includeSpecial) {
            throw new IllegalArgumentException("At least one character category must be selected.");
        }

        StringBuilder pool = new StringBuilder();
        List<Character> result = new ArrayList<>(length);

        // Ensure at least one from each selected category
        if (includeLetters) {
            pool.append(LETTERS);
            result.add(randomCharFrom(LETTERS));
        }
        if (includeDigits) {
            pool.append(DIGITS);
            result.add(randomCharFrom(DIGITS));
        }
        if (includeSpecial) {
            pool.append(SPECIALS);
            result.add(randomCharFrom(SPECIALS));
        }

        // Fill the remaining length from the combined pool
        while (result.size() < length) {
            result.add(randomCharFrom(pool.toString()));
        }

        // Shuffle so guaranteed chars are not always at front
        Collections.shuffle(result, SECURE_RANDOM);

        StringBuilder password = new StringBuilder(length);
        for (char c : result) {
            password.append(c);
        }
        return password.toString();
    }

    private static char randomCharFrom(String chars) {
        int idx = SECURE_RANDOM.nextInt(chars.length());
        return chars.charAt(idx);
    }

    // Useful for tests (optional, but helps keep tests stable)
    static boolean isSpecialChar(char c) {
        return SPECIALS.indexOf(c) >= 0;
    }

    public static class InvalidPasswordException extends Exception {
        public InvalidPasswordException(String message) {
            super(message);
        }
    }
}
