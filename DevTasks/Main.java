import java.util.stream.Collectors;
import java.util.stream.IntStream;

public class Main {

    public static boolean isPalindrome(String input) {
        if (input == null) {
            throw new NullPointerException("Null is not a valid input");
        }

        String cleaned = input.chars()
                .filter(Character::isLetterOrDigit)
                .mapToObj(c -> String.valueOf((char) c).toLowerCase())
                .collect(Collectors.joining());

        String reversed = IntStream.rangeClosed(1, cleaned.length())
                .mapToObj(i -> String.valueOf(cleaned.charAt(cleaned.length() - i)))
                .collect(Collectors.joining());

        return cleaned.equals(reversed);
    }

    public static void main(String[] args) {
        System.out.println(isPalindrome("aidemedia"));
        System.out.println(isPalindrome("cauac"));
        System.out.println(isPalindrome("hello"));
    }
}
