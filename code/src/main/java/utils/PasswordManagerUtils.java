package utils;

public class PasswordManagerUtils {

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

    public static class InvalidPasswordException extends Exception {


        public InvalidPasswordException(String message) {
            super(message);
        }
    }
}
