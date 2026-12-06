package banking.storage;

import java.util.List;

import banking.model.Account;
import banking.model.Transaction;

/**
 * Persistence abstraction supporting PostgreSQL JDBC and local file storage.
 */
public interface BankStorage {
    void initializeStorage() throws Exception;

    void loadAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception;

    void saveNewAccount(Account account, Transaction openingTransaction) throws Exception;

    void recordSingleTransaction(Account updatedAccount, Transaction transaction) throws Exception;

    void recordTransfer(Account fromAccount, Account toAccount, Transaction outTx, Transaction inTx)
            throws Exception;

    void saveAll(List<Account> accounts, List<Transaction> allTransactions) throws Exception;

    String getStorageLabel();

    boolean isPostgreSQL();
}
