package smartquiz;

/** Thrown when the ID or password is wrong or missing. */
public class InvalidLoginException extends Exception {
    public InvalidLoginException(String message) {
        super(message);
    }
}
