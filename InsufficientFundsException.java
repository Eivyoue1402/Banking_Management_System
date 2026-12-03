package banking.exception;

/**
 * Thrown when an account lacks sufficient balance (or exceeds its minimum
 * balance / overdraft limit) to complete a withdrawal or transfer.
 */
public class InsufficientFundsException extends Exception {
    private static final long serialVersionUID = 1L;

    public InsufficientFundsException(String message) {
        super(message);
    }
}
