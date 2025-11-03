import java.util.stream.IntStream;

public class Main {

    // Method to check if a string is a palindrome
    public static boolean isPalindrome(String input) {
        if (input == null) {
            throw new NullPointerException("Null is not a valid input");
        }

        // Clean the input: remove non-letter characters and convert to lowercase
        String cleaned = input.replaceAll("[^a-zA-Z]", "").toLowerCase();

        // Check palindrome using Streams
        return IntStream.range(0, cleaned.length() / 2)
                .allMatch(i -> cleaned.charAt(i) == cleaned.charAt(cleaned.length() - 1 - i));
    }

    public static void main(String[] args) {
        String[] testStrings = {"aidemedia", "cauac", "hello", "A man, a plan, a canal, Panama"};

        for (String s : testStrings) {
            try {
                System.out.println(s + " -> " + isPalindrome(s));
            } catch (NullPointerException e) {
                System.out.println(e.getMessage());
            }
        }
    }
}
