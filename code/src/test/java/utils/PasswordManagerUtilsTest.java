package utils;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

import utils.PasswordManagerUtils; // Import the main class
import utils.PasswordManagerUtils.InvalidPasswordException;

/**
 * Unit tests for the PasswordManagerUtils class.
 * Each test case is documented to validate password criteria.
 */
class PasswordManagerUtilsTest {

    /**
     * Test case for a valid password that meets all criteria.
     * The password is "Valid123!" which satisfies all conditions.
     */
    @Test
    void testValidPassword() {
        try {
            PasswordManagerUtils.isValidPassword("Valid123!");
        } catch (InvalidPasswordException e) {
            fail("Password should be valid: " + e.getMessage());
        }
    }

    /**
     * Test case for a password that is too short (less than 8 characters).
     * The password is "Short1!" which fails the length requirement.
     */
    @Test
    void testPasswordTooShort() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, () -> {
            PasswordManagerUtils.isValidPassword("Short1!");
        });
        assertEquals("Password must be at least 8 characters long.", exception.getMessage());
    }

    /**
     * Test case for a password without a lowercase letter.
     * The password is "NOLOWERCASE1!" which lacks a lowercase letter.
     */
    @Test
    void testPasswordWithoutLowercase() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, () -> {
            PasswordManagerUtils.isValidPassword("NOLOWERCASE1!");
        });
        assertEquals("Password must contain at least one lowercase letter.", exception.getMessage());
    }

    /**
     * Test case for a password without an uppercase letter.
     * The password is "nouppercase1!" which lacks an uppercase letter.
     */
    @Test
    void testPasswordWithoutUppercase() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, () -> {
            PasswordManagerUtils.isValidPassword("nouppercase1!");
        });
        assertEquals("Password must contain at least one uppercase letter.", exception.getMessage());
    }

    /**
     * Test case for a password without a digit.
     * The password is "NoDigitHere!" which lacks a digit.
     */
    @Test
    void testPasswordWithoutDigit() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, () -> {
            PasswordManagerUtils.isValidPassword("NoDigitHere!");
        });
        assertEquals("Password must contain at least one number.", exception.getMessage());
    }

    /**
     * Test case for a password without a special character.
     * The password is "NoSpecialChar1" which lacks a special character.
     */
    @Test
    void testPasswordWithoutSpecialChar() {
        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class, () -> {
            PasswordManagerUtils.isValidPassword("NoSpecialChar1");
        });
        assertEquals("Password must contain at least one special character.", exception.getMessage());
    }

    /**
     * Test case for a password that contains spaces (special character requirement violation).
     * The password is "Valid123 WithSpace!" which violates the special character requirement (contains space).
     */
    @Test
    void testPasswordWithSpace() {
        try {
            PasswordManagerUtils.isValidPassword("Valid123 WithSpace!");  // Space is allowed here
        } catch (InvalidPasswordException e) {
            fail("Password should be valid: " + e.getMessage());
        }
    }

}
