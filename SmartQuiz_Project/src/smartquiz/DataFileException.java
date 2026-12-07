package smartquiz;

/** Thrown when a data text file cannot be read or written. */
public class DataFileException extends Exception {
    public DataFileException(String message) {
        super(message);
    }
}
