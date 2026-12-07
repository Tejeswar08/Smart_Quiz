package smartquiz;

/** Thrown when a topic has no questions. */
public class EmptyQuizException extends Exception {
    public EmptyQuizException(String message) {
        super(message);
    }
}
