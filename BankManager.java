package banking.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import banking.exception.AccountNotFoundException;
import banking.exception.BankOperationException;
import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Account;
import banking.model.CurrentAccount;
import banking.model.Customer;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import banking.model.Transaction.TransactionType;
import banking.storage.BankStorage;
import banking.storage.DatabaseConfig;
import banking.storage.FileBankStorage;
import banking.storage.PostgresBankStorage;

/**
 * Central service manager for all banking operations, maintaining accounts and
 * transaction history in ArrayLists and persisting to PostgreSQL (or File storage).
 */
public class BankManager {
    private final ArrayList<Account> accounts;
    private final ArrayList<Transaction> allTransactions;
    private BankStorage storage;

    private int nextCustomerSeq = 101;
    private int nextAccountSeq = 1001;
    private int nextTransactionSeq = 10001;

    public BankManager() {
        this(new PostgresBankStorage(new DatabaseConfig()));
    }

    public BankManager(String dataDirPath) {
        this(new FileBankStorage(dataDirPath));
    }

    public BankManager(BankStorage storage) {
        this.accounts = new ArrayList<Account>();
        this.allTransactions = new ArrayList<Transaction>();
        this.storage = storage;
    }

    public BankStorage getStorage() {
        return storage;
    }

    public void setStorage(BankStorage storage) {
        this.storage = storage;
    }

    public String getStorageLabel() {
        return storage.getStorageLabel();
    }

    /**
     * Initializes storage, loads existing records, or seeds sample educational accounts if empty.
     */
    public void initialize() throws Exception {
        storage.initializeStorage();
        loadFromStorage();
        if (accounts.isEmpty()) {
            seedSampleData();
        }
    }

    public void loadFromFile() throws Exception {
        loadFromStorage();
    }

    public void loadFromStorage() throws Exception {
        accounts.clear();
        allTransactions.clear();
        nextCustomerSeq = 101;
        nextAccountSeq = 1001;
        nextTransactionSeq = 10001;

        storage.loadAll(accounts, allTransactions);
        recomputeSequenceCounters();
    }

    public void saveToFile() throws Exception {
        storage.saveAll(accounts, allTransactions);
    }

    public Account createAccount(
            String fullName,
            String phone,
            String email,
            String address,
            String accountType,
            double initialDeposit)
            throws BankOperationException, InvalidAmountException {
        if (accountType == null || accountType.trim().isEmpty()) {
            throw new BankOperationException("Please select an account type.");
        }

        String customerId = "CUST-" + nextCustomerSeq;
        String accountNumber = "ACC-" + nextAccountSeq;

        Customer customer = new Customer(customerId, fullName, phone, email, address);
        Account account;
        String normalizedType = accountType.trim().toLowerCase();
        if (normalizedType.startsWith("savings")) {
            account = new SavingsAccount(accountNumber, customer, initialDeposit);
        } else if (normalizedType.startsWith("current")) {
            account = new CurrentAccount(accountNumber, customer, initialDeposit);
        } else {
            throw new BankOperationException("Unsupported account type: " + accountType);
        }

        Transaction openingTx = null;
        if (initialDeposit > 0) {
            openingTx = account.recordTransaction(
                    generateTransactionId(),
                    TransactionType.DEPOSIT,
                    initialDeposit,
                    "Opening deposit",
                    "-");
        }

        nextCustomerSeq++;
        nextAccountSeq++;
        accounts.add(account);
        if (openingTx != null) {
            allTransactions.add(openingTx);
        }

        try {
            if (storage.isPostgreSQL()) {
                storage.saveNewAccount(account, openingTx);
            } else {
                storage.saveAll(accounts, allTransactions);
            }
        } catch (Exception e) {
            reloadQuietly();
            throw new BankOperationException("Failed to save account to storage: " + e.getMessage());
        }

        return account;
    }

    public Account findAccount(String accountNumber) throws AccountNotFoundException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new AccountNotFoundException("Account number cannot be empty.");
        }
        String target = accountNumber.trim();
        for (Account account : accounts) {
            if (account.getAccountNumber().equalsIgnoreCase(target)) {
                return account;
            }
        }
        throw new AccountNotFoundException("Account not found: " + target);
    }

    public double checkBalance(String accountNumber) throws AccountNotFoundException {
        return findAccount(accountNumber).getBalance();
    }

    public Transaction deposit(String accountNumber, double amount, String description)
            throws AccountNotFoundException, InvalidAmountException, BankOperationException {
        Account account = findAccount(accountNumber);
        String desc = (description == null || description.trim().isEmpty())
                ? "Cash deposit" : description.trim();
        Transaction tx = account.deposit(amount, generateTransactionId(), desc);
        allTransactions.add(tx);

        try {
            if (storage.isPostgreSQL()) {
                storage.recordSingleTransaction(account, tx);
            } else {
                storage.saveAll(accounts, allTransactions);
            }
        } catch (Exception e) {
            reloadQuietly();
            throw new BankOperationException("Failed to save deposit to storage: " + e.getMessage());
        }
        return tx;
    }

    public Transaction withdraw(String accountNumber, double amount, String description)
            throws AccountNotFoundException, InvalidAmountException,
                   InsufficientFundsException, BankOperationException {
        Account account = findAccount(accountNumber);
        // Polymorphic call: invokes SavingsAccount.withdraw or CurrentAccount.withdraw
        Transaction tx = account.withdraw(amount, generateTransactionId(), description);
        allTransactions.add(tx);

        try {
            if (storage.isPostgreSQL()) {
                storage.recordSingleTransaction(account, tx);
            } else {
                storage.saveAll(accounts, allTransactions);
            }
        } catch (Exception e) {
            reloadQuietly();
            throw new BankOperationException("Failed to save withdrawal to storage: " + e.getMessage());
        }
        return tx;
    }

    public List<Transaction> transfer(
            String fromAccountNumber,
            String toAccountNumber,
            double amount,
            String note)
            throws AccountNotFoundException, InvalidAmountException,
                   InsufficientFundsException, BankOperationException {
        Account fromAccount = findAccount(fromAccountNumber);
        Account toAccount = findAccount(toAccountNumber);

        if (fromAccount.getAccountNumber().equalsIgnoreCase(toAccount.getAccountNumber())) {
            throw new BankOperationException("Source and destination accounts cannot be the same.");
        }

        Account.validateAmount(amount);

        Transaction outTx = fromAccount.debitTransfer(
                amount, generateTransactionId(), toAccount.getAccountNumber(), note);
        Transaction inTx = toAccount.creditTransfer(
                amount, generateTransactionId(), fromAccount.getAccountNumber(), note);

        allTransactions.add(outTx);
        allTransactions.add(inTx);

        try {
            if (storage.isPostgreSQL()) {
                storage.recordTransfer(fromAccount, toAccount, outTx, inTx);
            } else {
                storage.saveAll(accounts, allTransactions);
            }
        } catch (Exception e) {
            reloadQuietly();
            throw new BankOperationException("Failed to save transfer to storage: " + e.getMessage());
        }

        List<Transaction> pair = new ArrayList<Transaction>(2);
        pair.add(outTx);
        pair.add(inTx);
        return pair;
    }

    public Transaction applyInterest(String accountNumber)
            throws AccountNotFoundException, BankOperationException, InvalidAmountException {
        Account account = findAccount(accountNumber);
        if (!(account instanceof SavingsAccount)) {
            throw new BankOperationException("Interest calculation applies only to Savings Accounts.");
        }
        SavingsAccount savings = (SavingsAccount) account;
        Transaction tx = savings.applyInterest(generateTransactionId());
        allTransactions.add(tx);

        try {
            if (storage.isPostgreSQL()) {
                storage.recordSingleTransaction(account, tx);
            } else {
                storage.saveAll(accounts, allTransactions);
            }
        } catch (Exception e) {
            reloadQuietly();
            throw new BankOperationException("Failed to save interest transaction to storage: " + e.getMessage());
        }
        return tx;
    }

    public List<Account> getAllAccounts() {
        return Collections.unmodifiableList(accounts);
    }

    public List<Transaction> getAllTransactions() {
        return Collections.unmodifiableList(allTransactions);
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber)
            throws AccountNotFoundException {
        if (accountNumber == null || accountNumber.trim().isEmpty()
                || "ALL".equalsIgnoreCase(accountNumber.trim())) {
            return getAllTransactions();
        }
        Account account = findAccount(accountNumber);
        return account.getTransactions();
    }

    public double getTotalBankBalance() {
        double total = 0.0;
        for (Account account : accounts) {
            total += account.getBalance();
        }
        return total;
    }

    private void seedSampleData() throws BankOperationException, InvalidAmountException,
            AccountNotFoundException, InsufficientFundsException {
        Account a1 = createAccount("Sokha Dara", "012-345-678", "sokha.dara@email.com",
                "Phnom Penh", "Savings", 1250.00);
        Account a2 = createAccount("Bopha Chan", "077-889-900", "bopha.chan@email.com",
                "Siem Reap", "Current", 800.00);
        Account a3 = createAccount("Visal Kem", "096-456-123", "visal.kem@email.com",
                "Battambang", "Savings", 500.00);

        deposit(a1.getAccountNumber(), 250.00, "Monthly salary deposit");
        withdraw(a2.getAccountNumber(), 150.00, "Office supplies purchase");
        transfer(a1.getAccountNumber(), a3.getAccountNumber(), 200.00, "Shared project budget");
    }

    private String generateTransactionId() {
        return "TXN-" + (nextTransactionSeq++);
    }

    private void reloadQuietly() {
        try {
            loadFromStorage();
        } catch (Exception ignored) {
            // Keep existing state if reload fails
        }
    }

    private void recomputeSequenceCounters() {
        for (Account acc : accounts) {
            int accSeq = extractTrailingNumber(acc.getAccountNumber(), "ACC-");
            if (accSeq >= nextAccountSeq) {
                nextAccountSeq = accSeq + 1;
            }
            int custSeq = extractTrailingNumber(acc.getCustomer().getCustomerId(), "CUST-");
            if (custSeq >= nextCustomerSeq) {
                nextCustomerSeq = custSeq + 1;
            }
        }
        for (Transaction tx : allTransactions) {
            int txSeq = extractTrailingNumber(tx.getTransactionId(), "TXN-");
            if (txSeq >= nextTransactionSeq) {
                nextTransactionSeq = txSeq + 1;
            }
        }
    }

    private static int extractTrailingNumber(String id, String prefix) {
        if (id != null && id.startsWith(prefix)) {
            try {
                return Integer.parseInt(id.substring(prefix.length()));
            } catch (NumberFormatException ignored) {
                return 0;
            }
        }
        return 0;
    }
}
