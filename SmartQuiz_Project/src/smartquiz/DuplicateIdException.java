package smartquiz;

/** Thrown when a user ID or question ID already exists. */
public class DuplicateIdException extends Exception {
    public DuplicateIdException(String message) {
        super(message);
    }
}
