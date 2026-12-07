package smartquiz;

/** Thrown when a field is empty, contains the file separator, or breaks a question rule. */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
