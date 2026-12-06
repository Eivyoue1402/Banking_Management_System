package banking.model;

import java.time.LocalDateTime;

import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Transaction.TransactionType;

/**
 * Savings Account subclass that enforces a minimum balance requirement
 * and supports periodic interest calculation.
 */
public class SavingsAccount extends Account {
    public static final double DEFAULT_MINIMUM_BALANCE = 50.0;
    public static final double DEFAULT_INTEREST_RATE = 0.025; // 2.5%

    private double minimumBalance;
    private double interestRate;

    public SavingsAccount(String accountNumber, Customer customer, double initialDeposit)
            throws InvalidAmountException {
        this(accountNumber, customer, initialDeposit, DEFAULT_MINIMUM_BALANCE, DEFAULT_INTEREST_RATE, LocalDateTime.now());
    }

    public SavingsAccount(
            String accountNumber,
            Customer customer,
            double initialDeposit,
            double minimumBalance,
            double interestRate,
            LocalDateTime createdAt) throws InvalidAmountException {
        super(accountNumber, customer, initialDeposit, createdAt);
        if (minimumBalance < 0) {
            throw new InvalidAmountException("Minimum balance cannot be negative.");
        }
        if (initialDeposit < minimumBalance) {
            throw new InvalidAmountException(String.format(
                    "Savings Account requires an initial deposit of at least $%.2f.", minimumBalance));
        }
        this.minimumBalance = minimumBalance;
        this.interestRate = interestRate;
    }

    private SavingsAccount(
            String accountNumber,
            Customer customer,
            double restoredBalance,
            double minimumBalance,
            double interestRate,
            LocalDateTime createdAt,
            boolean fromStorage) {
        super(accountNumber, customer, restoredBalance, createdAt, fromStorage);
        this.minimumBalance = minimumBalance;
        this.interestRate = interestRate;
    }

    public static SavingsAccount restore(
            String accountNumber,
            Customer customer,
            double restoredBalance,
            double minimumBalance,
            double interestRate,
            LocalDateTime createdAt) {
        return new SavingsAccount(
                accountNumber, customer, restoredBalance, minimumBalance, interestRate, createdAt, true);
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    public double getInterestRate() {
        return interestRate;
    }

    @Override
    protected void validateWithdrawalRule(double amount)
            throws InvalidAmountException, InsufficientFundsException {
        validateAmount(amount);
        double remaining = getBalance() - amount;
        if (remaining < minimumBalance) {
            throw new InsufficientFundsException(String.format(
                    "Withdrawal denied: Savings Account requires a minimum balance of $%.2f. Available to withdraw: $%.2f.",
                    minimumBalance, Math.max(0.0, getBalance() - minimumBalance)));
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

    /**
     * Credits earned interest based on the current balance and interest rate.
     */
    public Transaction applyInterest(String transactionId) throws InvalidAmountException {
        double interest = Math.round(getBalance() * interestRate * 100.0) / 100.0;
        if (interest <= 0) {
            throw new InvalidAmountException("Interest amount is too small to apply.");
        }
        applyCredit(interest);
        return recordTransaction(
                transactionId,
                TransactionType.INTEREST,
                interest,
                String.format("Annual interest applied (%.2f%%)", interestRate * 100),
                "-");
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public String getAccountPolicySummary() {
        return String.format("Min Balance: $%.2f | Interest: %.2f%%",
                minimumBalance, interestRate * 100);
    }
}
