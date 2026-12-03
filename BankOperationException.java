package banking.exception;

/**
 * Thrown when a banking operation violates business rules (such as transferring
 * to the same account or providing missing customer details).
 */
public class BankOperationException extends Exception {
    private static final long serialVersionUID = 1L;

    public BankOperationException(String message) {
        super(message);
    }
}
