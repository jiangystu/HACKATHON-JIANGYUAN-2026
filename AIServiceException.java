/** Lets the menu recover from missing configuration, bad replies and connection errors. */
public class AIServiceException extends Exception {
    private static final long serialVersionUID = 1L;

    public AIServiceException(String message) {
        super(message);
    }
}
