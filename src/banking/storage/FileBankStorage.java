package banking.storage;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;

import banking.model.Account;
import banking.model.CurrentAccount;
import banking.model.Customer;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import banking.model.Transaction.TransactionType;

/**
 * Plain-text file persistence implementation (used for offline fallback and unit tests).
 */
public class FileBankStorage implements BankStorage {
    private static final String DELIMITER = "|";
    private static final String DELIMITER_REGEX = "\\|";

    private final File dataDirectory;
    private final File accountsFile;
    private final File transactionsFile;

    public FileBankStorage(String dataDirPath) {
        this.dataDirectory = new File(dataDirPath);
        this.accountsFile = new File(dataDirectory, "accounts.txt");
        this.transactionsFile = new File(dataDirectory, "transactions.txt");
    }

    @Override
    public void initializeStorage() throws Exception {
        if (!dataDirectory.exists() && !dataDirectory.mkdirs()) {
            throw new IOException("Unable to create data directory: " + dataDirectory.getAbsolutePath());
        }
    }

    @Override
    public void loadAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception {
        accounts.clear();
        allTransactions.clear();

        if (!accountsFile.exists()) {
            return;
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(accountsFile), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                String[] parts = line.split(DELIMITER_REGEX, -1);
                if (parts.length < 11) {
                    continue;
                }
                String accNumber = parts[0];
                String accType = parts[1];
                double balance = Double.parseDouble(parts[2]);
                LocalDateTime createdAt = LocalDateTime.parse(parts[3]);
                String custId = parts[4];
                String fullName = parts[5];
                String phone = parts[6];
                String email = parts[7];
                String address = parts[8];
                double extra1 = Double.parseDouble(parts[9]);
                double extra2 = Double.parseDouble(parts[10]);

                Customer customer = new Customer(custId, fullName, phone, email, address);
                Account account;
                if ("Savings".equalsIgnoreCase(accType)) {
                    account = SavingsAccount.restore(accNumber, customer, balance, extra1, extra2, createdAt);
                } else {
                    account = CurrentAccount.restore(accNumber, customer, balance, extra1, createdAt);
                }
                accounts.add(account);
            }
        }

        if (transactionsFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                    new FileInputStream(transactionsFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    if (line.trim().isEmpty()) {
                        continue;
                    }
                    String[] parts = line.split(DELIMITER_REGEX, -1);
                    if (parts.length < 8) {
                        continue;
                    }
                    Transaction tx = new Transaction(
                            parts[0],
                            parts[1],
                            TransactionType.valueOf(parts[2]),
                            Double.parseDouble(parts[3]),
                            Double.parseDouble(parts[4]),
                            LocalDateTime.parse(parts[5]),
                            parts[6],
                            parts[7]);
                    allTransactions.add(tx);

                    for (Account account : accounts) {
                        if (account.getAccountNumber().equalsIgnoreCase(tx.getAccountNumber())) {
                            account.addLoadedTransaction(tx);
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void saveNewAccount(Account account, Transaction openingTransaction) throws Exception {
        // File storage rewrites full snapshot in BankManager via saveAll when needed;
        // individual hooks are no-ops unless saveAll is invoked.
    }

    @Override
    public void recordSingleTransaction(Account updatedAccount, Transaction transaction) throws Exception {
        // Handled by saveAll
    }

    @Override
    public void recordTransfer(Account fromAccount, Account toAccount, Transaction outTx, Transaction inTx)
            throws Exception {
        // Handled by saveAll
    }

    @Override
    public void saveAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception {
        initializeStorage();

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(accountsFile), StandardCharsets.UTF_8))) {
            for (Account account : accounts) {
                Customer c = account.getCustomer();
                String extra1 = "0";
                String extra2 = "0";
                if (account instanceof SavingsAccount) {
                    SavingsAccount sa = (SavingsAccount) account;
                    extra1 = String.valueOf(sa.getMinimumBalance());
                    extra2 = String.valueOf(sa.getInterestRate());
                } else if (account instanceof CurrentAccount) {
                    CurrentAccount ca = (CurrentAccount) account;
                    extra1 = String.valueOf(ca.getOverdraftLimit());
                }

                String line = String.join(DELIMITER,
                        sanitize(account.getAccountNumber()),
                        sanitize(account.getAccountType()),
                        String.valueOf(account.getBalance()),
                        account.getCreatedAt().toString(),
                        sanitize(c.getCustomerId()),
                        sanitize(c.getFullName()),
                        sanitize(c.getPhoneNumber()),
                        sanitize(c.getEmail()),
                        sanitize(c.getAddress()),
                        extra1,
                        extra2);
                writer.write(line);
                writer.newLine();
            }
        }

        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(transactionsFile), StandardCharsets.UTF_8))) {
            for (Transaction tx : allTransactions) {
                String line = String.join(DELIMITER,
                        sanitize(tx.getTransactionId()),
                        sanitize(tx.getAccountNumber()),
                        tx.getType().name(),
                        String.valueOf(tx.getAmount()),
                        String.valueOf(tx.getBalanceAfter()),
                        tx.getTimestamp().toString(),
                        sanitize(tx.getDescription()),
                        sanitize(tx.getRelatedAccountNumber()));
                writer.write(line);
                writer.newLine();
            }
        }
    }

    private static String sanitize(String value) {
        if (value == null) {
            return "";
        }
        return value.replace(DELIMITER, "/").replace("\r", " ").replace("\n", " ").trim();
    }

    @Override
    public String getStorageLabel() {
        return "Local File (" + dataDirectory.getName() + "/)";
    }

    @Override
    public boolean isPostgreSQL() {
        return false;
    }
}
