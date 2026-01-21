import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class IBANValidatorTest {

    @Test
    void validGermanIban_noSpaces_returnsTrue() {
        // Well-known valid German IBAN example
        assertTrue(IBANValidator.validateIBAN("DE89370400440532013000"));
    }

    @Test
    void validGermanIban_withSpaces_returnsTrue() {
        assertTrue(IBANValidator.validateIBAN("DE89 3704 0044 0532 0130 00"));
    }

    @Test
    void nullInput_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN(null));
    }

    @Test
    void wrongLength_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN("DE8937040044053201300"));   // 21 chars
        assertFalse(IBANValidator.validateIBAN("DE893704004405320130000")); // 23 chars
    }

    @Test
    void wrongCountryPrefix_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN("FR89370400440532013000"));
        assertFalse(IBANValidator.validateIBAN("de89370400440532013000".replace("de", "FR")));
    }

    @Test
    void nonDigitsAfterDE_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN("DE89AAAA00440532013000"));
        assertFalse(IBANValidator.validateIBAN("DE89 3704 00X4 0532 0130 00"));
    }

    @Test
    void checkDigits00_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN("DE00370400440532013000"));
    }

    @Test
    void checkDigits01_returnsFalse() {
        assertFalse(IBANValidator.validateIBAN("DE01370400440532013000"));
    }

    @Test
    void checksumInvalid_returnsFalse() {
        // Change last digit to break checksum
        assertFalse(IBANValidator.validateIBAN("DE89370400440532013001"));
    }
}
