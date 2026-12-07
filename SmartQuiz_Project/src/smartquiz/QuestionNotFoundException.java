package smartquiz;

/** Thrown when a question ID does not exist. */
public class QuestionNotFoundException extends Exception {
    public QuestionNotFoundException(String message) {
        super(message);
    }
}
