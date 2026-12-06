package banking.exception;

/**
 * Thrown when a transaction or initial deposit amount is invalid
 * (for example, zero, negative, or non-finite).
 */
public class InvalidAmountException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidAmountException(String message) {
        super(message);
    }
}
