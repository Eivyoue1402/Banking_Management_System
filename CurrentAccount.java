package banking.model;

import java.time.LocalDateTime;

import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Transaction.TransactionType;

/**
 * Current (Checking) Account subclass that allows withdrawals up to an overdraft limit.
 */
public class CurrentAccount extends Account {
    public static final double DEFAULT_OVERDRAFT_LIMIT = 500.0;

    private double overdraftLimit;

    public CurrentAccount(String accountNumber, Customer customer, double initialDeposit)
            throws InvalidAmountException {
        this(accountNumber, customer, initialDeposit, DEFAULT_OVERDRAFT_LIMIT, LocalDateTime.now());
    }

    public CurrentAccount(
            String accountNumber,
            Customer customer,
            double initialDeposit,
            double overdraftLimit,
            LocalDateTime createdAt) throws InvalidAmountException {
        super(accountNumber, customer, initialDeposit, createdAt);
        if (overdraftLimit < 0) {
            throw new InvalidAmountException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    private CurrentAccount(
            String accountNumber,
            Customer customer,
            double restoredBalance,
            double overdraftLimit,
            LocalDateTime createdAt,
            boolean fromStorage) {
        super(accountNumber, customer, restoredBalance, createdAt, fromStorage);
        this.overdraftLimit = overdraftLimit;
    }

    public static CurrentAccount restore(
            String accountNumber,
            Customer customer,
            double restoredBalance,
            double overdraftLimit,
            LocalDateTime createdAt) {
        return new CurrentAccount(accountNumber, customer, restoredBalance, overdraftLimit, createdAt, true);
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    @Override
    protected void validateWithdrawalRule(double amount)
            throws InvalidAmountException, InsufficientFundsException {
        validateAmount(amount);
        double projectedBalance = getBalance() - amount;
        if (projectedBalance < -overdraftLimit) {
            double maxWithdrawable = getBalance() + overdraftLimit;
            throw new InsufficientFundsException(String.format(
                    "Withdrawal denied: Exceeds overdraft limit of $%.2f. Maximum available: $%.2f.",
                    overdraftLimit, Math.max(0.0, maxWithdrawable)));
        }
    }

    @Override
    public Transaction withdraw(double amount, String transactionId, String description)
            throws InvalidAmountException, InsufficientFundsException {
        validateWithdrawalRule(amount);
        applyDebit(amount);
        String desc = (description == null || description.trim().isEmpty())
                ? "Cash withdrawal" : description.trim();
        return recordTransaction(transactionId, TransactionType.WITHDRAWAL, amount, desc, "-");
    }

    @Override
    public String getAccountType() {
        return "Current";
    }

    @Override
    public String getAccountPolicySummary() {
        return String.format("Overdraft Limit: $%.2f", overdraftLimit);
    }
}
