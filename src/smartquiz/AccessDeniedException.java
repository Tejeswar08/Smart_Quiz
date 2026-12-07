package smartquiz;

/** Thrown when a non-admin user tries an admin-only action. */
public class AccessDeniedException extends Exception {
    public AccessDeniedException(String message) {
        super(message);
    }
}
