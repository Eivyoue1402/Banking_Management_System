package banking.model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Transaction.TransactionType;

/**
 * Abstract base class representing a bank account.
 * Demonstrates Encapsulation, Inheritance, and Polymorphism via overridden
 * withdrawal and account-type methods in subclasses.
 */
public abstract class Account {
    private final String accountNumber;
    private final Customer customer;
    private double balance;
    private final LocalDateTime createdAt;
    private final ArrayList<Transaction> transactions;

    protected Account(String accountNumber, Customer customer, double initialDeposit, LocalDateTime createdAt)
            throws InvalidAmountException {
        if (initialDeposit < 0 || Double.isNaN(initialDeposit) || Double.isInfinite(initialDeposit)) {
            throw new InvalidAmountException("Initial deposit cannot be negative or invalid.");
        }
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = initialDeposit;
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
        this.transactions = new ArrayList<Transaction>();
    }

    protected Account(
            String accountNumber,
            Customer customer,
            double restoredBalance,
            LocalDateTime createdAt,
            boolean fromStorage) {
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.balance = restoredBalance;
        this.createdAt = (createdAt != null) ? createdAt : LocalDateTime.now();
        this.transactions = new ArrayList<Transaction>();
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public double getBalance() {
        return balance;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Validates that a monetary amount is strictly positive and finite.
     */
    public static void validateAmount(double amount) throws InvalidAmountException {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new InvalidAmountException("Transaction amount must be greater than zero.");
        }
    }

    /**
     * Deposits a positive amount into this account and records the transaction.
     */
    public Transaction deposit(double amount, String transactionId, String description)
            throws InvalidAmountException {
        validateAmount(amount);
        balance += amount;
        return recordTransaction(transactionId, TransactionType.DEPOSIT, amount, description, "-");
    }

    /**
     * Withdraws an amount from this account according to account-specific rules.
     * Subclasses override this method to enforce minimum balance or overdraft rules.
     */
    public abstract Transaction withdraw(double amount, String transactionId, String description)
            throws InvalidAmountException, InsufficientFundsException;

    /**
     * Adjusts balance during a transfer-out using subclass withdrawal validation.
     */
    public Transaction debitTransfer(double amount, String transactionId, String targetAccountNumber, String note)
            throws InvalidAmountException, InsufficientFundsException {
        validateWithdrawalRule(amount);
        balance -= amount;
        String desc = (note != null && !note.trim().isEmpty())
                ? "Transfer to " + targetAccountNumber + " (" + note.trim() + ")"
                : "Transfer to " + targetAccountNumber;
        return recordTransaction(transactionId, TransactionType.TRANSFER_OUT, amount, desc, targetAccountNumber);
    }

    /**
     * Credits balance during a transfer-in.
     */
    public Transaction creditTransfer(double amount, String transactionId, String sourceAccountNumber, String note)
            throws InvalidAmountException {
        validateAmount(amount);
        balance += amount;
        String desc = (note != null && !note.trim().isEmpty())
                ? "Transfer from " + sourceAccountNumber + " (" + note.trim() + ")"
                : "Transfer from " + sourceAccountNumber;
        return recordTransaction(transactionId, TransactionType.TRANSFER_IN, amount, desc, sourceAccountNumber);
    }

    /**
     * Subclasses enforce their specific balance constraint here.
     */
    protected abstract void validateWithdrawalRule(double amount)
            throws InvalidAmountException, InsufficientFundsException;

    protected void applyDebit(double amount) {
        this.balance -= amount;
    }

    protected void applyCredit(double amount) {
        this.balance += amount;
    }

    public Transaction recordTransaction(
            String transactionId,
            TransactionType type,
            double amount,
            String description,
            String relatedAccountNumber) {
        Transaction tx = new Transaction(
                transactionId,
                accountNumber,
                type,
                amount,
                balance,
                LocalDateTime.now(),
                description,
                relatedAccountNumber);
        transactions.add(tx);
        return tx;
    }

    /**
     * Used when loading persisted transaction records from file storage.
     */
    public void addLoadedTransaction(Transaction tx) {
        transactions.add(tx);
    }

    public abstract String getAccountType();

    public abstract String getAccountPolicySummary();

    @Override
    public String toString() {
        return String.format("%s [%s] - %s (Balance: $%.2f)",
                accountNumber, getAccountType(), customer.getFullName(), balance);
    }
}
