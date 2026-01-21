public class IBANValidator {

    public static boolean validateIBAN(String iban) {
        if (iban == null) return false;

        //Remove spaces and anything other than the numbers and characters
        String s = iban.replaceAll("\\s+", "").toUpperCase();

        //Checking for the length which must be exactly 22 after cleaning
        if (s.length() != 22) return false;

        if (!s.startsWith("DE")) return false;

        String afterPrefix = s.substring(2);
        if (afterPrefix.length() != 20) return false;
        if (!afterPrefix.matches("\\d{20}")) return false;

        String checkDigits = s.substring(2, 4);
        if (checkDigits.equals("00") || checkDigits.equals("01")) return false;

        String rearranged = s.substring(4) + s.substring(0, 4);
        int standardMod = mod97(lettersToDigits(rearranged));

        int fullMod = mod97(lettersToDigits(s));

        return (standardMod == 1) || (fullMod == 0);
    }

    private static String lettersToDigits(String input) {
        StringBuilder sb = new StringBuilder(input.length() * 2);
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (c >= '0' && c <= '9') {
                sb.append(c);
            } else if (c >= 'A' && c <= 'Z') {
                sb.append((c - 'A') + 10);
            } else {

                return "";
            }
        }
        return sb.toString();
    }

    private static int mod97(String numericString) {
        if (numericString == null || numericString.isEmpty()) return -1;

        int mod = 0;
        for (int i = 0; i < numericString.length(); i++) {
            char c = numericString.charAt(i);
            if (c < '0' || c > '9') return -1;
            int digit = c - '0';
            mod = (mod * 10 + digit) % 97;
        }
        return mod;
    }
}
