package banking.exception;

/**
 * Thrown when a requested bank account number cannot be found.
 */
public class AccountNotFoundException extends Exception {
    private static final long serialVersionUID = 1L;

    public AccountNotFoundException(String message) {
        super(message);
    }
}
