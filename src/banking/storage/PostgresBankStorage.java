package banking.storage;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

import banking.model.Account;
import banking.model.CurrentAccount;
import banking.model.Customer;
import banking.model.SavingsAccount;
import banking.model.Transaction;
import banking.model.Transaction.TransactionType;

/**
 * PostgreSQL JDBC persistence implementation using ACID database transactions.
 */
public class PostgresBankStorage implements BankStorage {
    private static final String DRIVER_CLASS = "org.postgresql.Driver";

    private final DatabaseConfig config;

    public PostgresBankStorage(DatabaseConfig config) {
        this.config = config;
    }

    public DatabaseConfig getConfig() {
        return config;
    }

    private Connection openConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                    "PostgreSQL JDBC driver not found. Add postgresql-*.jar to the lib/ folder and classpath.", e);
        }
        return DriverManager.getConnection(config.getUrl(), config.getUsername(), config.getPassword());
    }

    @Override
    public void initializeStorage() throws Exception {
        try (Connection conn = openConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS customers ("
                    + "customer_id VARCHAR(32) PRIMARY KEY, "
                    + "full_name VARCHAR(120) NOT NULL, "
                    + "phone_number VARCHAR(40) NOT NULL, "
                    + "email VARCHAR(120) DEFAULT '', "
                    + "address VARCHAR(255) DEFAULT '', "
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS accounts ("
                    + "account_number VARCHAR(32) PRIMARY KEY, "
                    + "customer_id VARCHAR(32) NOT NULL REFERENCES customers(customer_id) ON DELETE CASCADE, "
                    + "account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('Savings', 'Current')), "
                    + "balance NUMERIC(15, 2) NOT NULL DEFAULT 0.00, "
                    + "minimum_balance NUMERIC(15, 2) NOT NULL DEFAULT 0.00, "
                    + "interest_rate NUMERIC(6, 4) NOT NULL DEFAULT 0.0000, "
                    + "overdraft_limit NUMERIC(15, 2) NOT NULL DEFAULT 0.00, "
                    + "created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP)");

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS transactions ("
                    + "transaction_id VARCHAR(32) PRIMARY KEY, "
                    + "account_number VARCHAR(32) NOT NULL REFERENCES accounts(account_number) ON DELETE CASCADE, "
                    + "transaction_type VARCHAR(24) NOT NULL, "
                    + "amount NUMERIC(15, 2) NOT NULL CHECK (amount > 0), "
                    + "balance_after NUMERIC(15, 2) NOT NULL, "
                    + "tx_timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "description VARCHAR(255) DEFAULT '', "
                    + "related_account_number VARCHAR(32) DEFAULT '-')");
        }
    }

    @Override
    public void loadAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception {
        accounts.clear();
        allTransactions.clear();

        String accountSql = "SELECT a.account_number, a.account_type, a.balance, a.minimum_balance, "
                + "a.interest_rate, a.overdraft_limit, a.created_at, "
                + "c.customer_id, c.full_name, c.phone_number, c.email, c.address "
                + "FROM accounts a "
                + "JOIN customers c ON a.customer_id = c.customer_id "
                + "ORDER BY a.account_number ASC";

        String txSql = "SELECT transaction_id, account_number, transaction_type, amount, "
                + "balance_after, tx_timestamp, description, related_account_number "
                + "FROM transactions "
                + "ORDER BY tx_timestamp ASC, transaction_id ASC";

        try (Connection conn = openConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(accountSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Customer customer = new Customer(
                            rs.getString("customer_id"),
                            rs.getString("full_name"),
                            rs.getString("phone_number"),
                            rs.getString("email"),
                            rs.getString("address"));

                    String accNum = rs.getString("account_number");
                    String accType = rs.getString("account_type");
                    double balance = rs.getDouble("balance");
                    Timestamp ts = rs.getTimestamp("created_at");
                    LocalDateTime createdAt = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

                    Account account;
                    if ("Savings".equalsIgnoreCase(accType)) {
                        account = SavingsAccount.restore(
                                accNum,
                                customer,
                                balance,
                                rs.getDouble("minimum_balance"),
                                rs.getDouble("interest_rate"),
                                createdAt);
                    } else {
                        account = CurrentAccount.restore(
                                accNum,
                                customer,
                                balance,
                                rs.getDouble("overdraft_limit"),
                                createdAt);
                    }
                    accounts.add(account);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(txSql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("tx_timestamp");
                    LocalDateTime txTime = (ts != null) ? ts.toLocalDateTime() : LocalDateTime.now();

                    Transaction tx = new Transaction(
                            rs.getString("transaction_id"),
                            rs.getString("account_number"),
                            TransactionType.valueOf(rs.getString("transaction_type")),
                            rs.getDouble("amount"),
                            rs.getDouble("balance_after"),
                            txTime,
                            rs.getString("description"),
                            rs.getString("related_account_number"));
                    allTransactions.add(tx);

                    for (Account acc : accounts) {
                        if (acc.getAccountNumber().equalsIgnoreCase(tx.getAccountNumber())) {
                            acc.addLoadedTransaction(tx);
                            break;
                        }
                    }
                }
            }
        }
    }

    @Override
    public void saveNewAccount(Account account, Transaction openingTransaction) throws Exception {
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                upsertCustomerAndAccount(conn, account);
                if (openingTransaction != null) {
                    insertTransaction(conn, openingTransaction);
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void recordSingleTransaction(Account updatedAccount, Transaction transaction) throws Exception {
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                updateAccountBalance(conn, updatedAccount);
                insertTransaction(conn, transaction);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void recordTransfer(
            Account fromAccount,
            Account toAccount,
            Transaction outTx,
            Transaction inTx) throws Exception {
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                updateAccountBalance(conn, fromAccount);
                updateAccountBalance(conn, toAccount);
                insertTransaction(conn, outTx);
                insertTransaction(conn, inTx);
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    @Override
    public void saveAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception {
        try (Connection conn = openConnection()) {
            conn.setAutoCommit(false);
            try {
                for (Account acc : accounts) {
                    upsertCustomerAndAccount(conn, acc);
                }
                for (Transaction tx : allTransactions) {
                    insertTransaction(conn, tx);
                }
                conn.commit();
            } catch (Exception e) {
                conn.rollback();
                throw e;
            }
        }
    }

    private void upsertCustomerAndAccount(Connection conn, Account account) throws SQLException {
        Customer c = account.getCustomer();
        String customerSql = "INSERT INTO customers (customer_id, full_name, phone_number, email, address, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (customer_id) DO UPDATE SET "
                + "full_name = EXCLUDED.full_name, phone_number = EXCLUDED.phone_number, "
                + "email = EXCLUDED.email, address = EXCLUDED.address";

        try (PreparedStatement ps = conn.prepareStatement(customerSql)) {
            ps.setString(1, c.getCustomerId());
            ps.setString(2, c.getFullName());
            ps.setString(3, c.getPhoneNumber());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getAddress());
            ps.setTimestamp(6, Timestamp.valueOf(account.getCreatedAt()));
            ps.executeUpdate();
        }

        double minBalance = 0.0;
        double interestRate = 0.0;
        double overdraftLimit = 0.0;
        if (account instanceof SavingsAccount) {
            SavingsAccount sa = (SavingsAccount) account;
            minBalance = sa.getMinimumBalance();
            interestRate = sa.getInterestRate();
        } else if (account instanceof CurrentAccount) {
            CurrentAccount ca = (CurrentAccount) account;
            overdraftLimit = ca.getOverdraftLimit();
        }

        String accountSql = "INSERT INTO accounts "
                + "(account_number, customer_id, account_type, balance, minimum_balance, interest_rate, overdraft_limit, created_at) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (account_number) DO UPDATE SET "
                + "balance = EXCLUDED.balance";

        try (PreparedStatement ps = conn.prepareStatement(accountSql)) {
            ps.setString(1, account.getAccountNumber());
            ps.setString(2, c.getCustomerId());
            ps.setString(3, account.getAccountType());
            ps.setDouble(4, account.getBalance());
            ps.setDouble(5, minBalance);
            ps.setDouble(6, interestRate);
            ps.setDouble(7, overdraftLimit);
            ps.setTimestamp(8, Timestamp.valueOf(account.getCreatedAt()));
            ps.executeUpdate();
        }
    }

    private void updateAccountBalance(Connection conn, Account account) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, account.getBalance());
            ps.setString(2, account.getAccountNumber());
            ps.executeUpdate();
        }
    }

    private void insertTransaction(Connection conn, Transaction tx) throws SQLException {
        String sql = "INSERT INTO transactions "
                + "(transaction_id, account_number, transaction_type, amount, balance_after, tx_timestamp, description, related_account_number) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?) "
                + "ON CONFLICT (transaction_id) DO NOTHING";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tx.getTransactionId());
            ps.setString(2, tx.getAccountNumber());
            ps.setString(3, tx.getType().name());
            ps.setDouble(4, tx.getAmount());
            ps.setDouble(5, tx.getBalanceAfter());
            ps.setTimestamp(6, Timestamp.valueOf(tx.getTimestamp()));
            ps.setString(7, tx.getDescription());
            ps.setString(8, tx.getRelatedAccountNumber());
            ps.executeUpdate();
        }
    }

    @Override
    public String getStorageLabel() {
        String url = config.getUrl();
        int slash = url.lastIndexOf('/');
        String dbName = (slash >= 0 && slash < url.length() - 1) ? url.substring(slash + 1) : url;
        return "PostgreSQL (" + dbName + ")";
    }

    @Override
    public boolean isPostgreSQL() {
        return true;
    }
}
