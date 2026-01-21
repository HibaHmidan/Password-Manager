package utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class PasswordManagerUtilsTest {

    @Test
    void lettersOnly_containsOnlyLetters_andCorrectLength() {
        String pw = PasswordManagerUtils.generatePassword(32, true, false, false);
        assertEquals(32, pw.length());
        assertTrue(pw.matches("[A-Za-z]+"));
    }

    @Test
    void digitsOnly_containsOnlyDigits_andCorrectLength() {
        String pw = PasswordManagerUtils.generatePassword(40, false, true, false);
        assertEquals(40, pw.length());
        assertTrue(pw.matches("[0-9]+"));
    }

    @Test
    void specialOnly_containsOnlySpecials_andCorrectLength() {
        String pw = PasswordManagerUtils.generatePassword(25, false, false, true);
        assertEquals(25, pw.length());
        for (char c : pw.toCharArray()) {
            assertTrue(PasswordManagerUtils.isSpecialChar(c), "Found non-special char: " + c);
        }
    }

    @Test
    void allEnabled_containsOnlyAllowedCharacters_andCorrectLength() {
        String pw = PasswordManagerUtils.generatePassword(64, true, true, true);
        assertEquals(64, pw.length());
        for (char c : pw.toCharArray()) {
            boolean ok = Character.isLetter(c) || Character.isDigit(c) || PasswordManagerUtils.isSpecialChar(c);
            assertTrue(ok, "Found invalid char: " + c);
        }
    }

    @Test
    void boundaryLength1_works() {
        String pw = PasswordManagerUtils.generatePassword(1, true, false, false);
        assertEquals(1, pw.length());
    }

    @Test
    void boundaryLength256_works() {
        String pw = PasswordManagerUtils.generatePassword(256, true, true, true);
        assertEquals(256, pw.length());
    }

    @Test
    void length0_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordManagerUtils.generatePassword(0, true, false, false));
    }

    @Test
    void length257_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordManagerUtils.generatePassword(257, true, true, true));
    }

    @Test
    void noCategoriesSelected_throws() {
        assertThrows(IllegalArgumentException.class,
                () -> PasswordManagerUtils.generatePassword(10, false, false, false));
    }
}
