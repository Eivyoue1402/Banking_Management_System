package banking.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an immutable financial transaction record with timestamp.
 */
public class Transaction {
    public enum TransactionType {
        DEPOSIT("Deposit"),
        WITHDRAWAL("Withdrawal"),
        TRANSFER_OUT("Transfer Out"),
        TRANSFER_IN("Transfer In"),
        INTEREST("Interest Credit");

        private final String displayName;

        TransactionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public static final DateTimeFormatter TIMESTAMP_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String transactionId;
    private final String accountNumber;
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final LocalDateTime timestamp;
    private final String description;
    private final String relatedAccountNumber;

    public Transaction(
            String transactionId,
            String accountNumber,
            TransactionType type,
            double amount,
            double balanceAfter,
            LocalDateTime timestamp,
            String description,
            String relatedAccountNumber) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.timestamp = (timestamp != null) ? timestamp : LocalDateTime.now();
        this.description = (description != null) ? description : "";
        this.relatedAccountNumber = (relatedAccountNumber != null) ? relatedAccountNumber : "-";
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(TIMESTAMP_FORMAT);
    }

    public String getDescription() {
        return description;
    }

    public String getRelatedAccountNumber() {
        return relatedAccountNumber;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | $%.2f | Balance: $%.2f | %s",
                getFormattedTimestamp(),
                transactionId,
                type.getDisplayName(),
                amount,
                balanceAfter,
                description);
    }
}
