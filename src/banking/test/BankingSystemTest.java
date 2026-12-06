package banking.test;

import java.io.File;
import java.util.List;

import banking.exception.AccountNotFoundException;
import banking.exception.BankOperationException;
import banking.exception.InsufficientFundsException;
import banking.exception.InvalidAmountException;
import banking.model.Account;
import banking.model.Transaction;
import banking.service.BankManager;

/**
 * Pure Java test suite verifying all 8 core features, OOP polymorphism,
 * exception handling, and file persistence without external dependencies.
 * Run this class directly in Eclipse as a Java Application.
 */
public class BankingSystemTest {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {
        String tempDir = "test_data_tmp";
        cleanupDir(new File(tempDir));

        try {
            BankManager manager = new BankManager(tempDir);

            // TC-01: Create Savings & Current Accounts
            Account savings = manager.createAccount(
                    "Alice Sok", "012-111-222", "alice@test.com", "Phnom Penh", "Savings", 200.00);
            Account current = manager.createAccount(
                    "Bob Meas", "077-333-444", "bob@test.com", "Siem Reap", "Current", 100.00);
            assertTrue("TC-01 Create Accounts",
                    "Savings".equals(savings.getAccountType())
                            && "Current".equals(current.getAccountType())
                            && manager.getAllAccounts().size() == 2);

            // TC-02: Validate Savings Minimum Initial Deposit ($50)
            boolean caughtMinDeposit = false;
            try {
                manager.createAccount("Low Deposit", "011-000-000", "", "", "Savings", 20.00);
            } catch (InvalidAmountException expected) {
                caughtMinDeposit = true;
            }
            assertTrue("TC-02 Savings Initial Deposit Validation", caughtMinDeposit);

            // TC-03: Deposit Money & Check Balance
            manager.deposit(savings.getAccountNumber(), 150.00, "Bonus");
            assertEquals("TC-03 Deposit & Check Balance", 350.00,
                    manager.checkBalance(savings.getAccountNumber()));

            // TC-04: Validate Negative / Zero Transaction Amount
            boolean caughtInvalidAmt = false;
            try {
                manager.deposit(savings.getAccountNumber(), -50.00, "Invalid");
            } catch (InvalidAmountException expected) {
                caughtInvalidAmt = true;
            }
            assertTrue("TC-04 Reject Negative Deposit", caughtInvalidAmt);

            // TC-05: Savings Withdrawal Minimum Balance Enforcement ($50 min)
            boolean caughtMinBal = false;
            try {
                manager.withdraw(savings.getAccountNumber(), 320.00, "Too much");
            } catch (InsufficientFundsException expected) {
                caughtMinBal = true;
            }
            assertTrue("TC-05 Savings Minimum Balance Rule", caughtMinBal);

            // TC-06: Current Account Overdraft Withdrawal (up to -$500)
            manager.withdraw(current.getAccountNumber(), 250.00, "Overdraft test");
            assertEquals("TC-06 Current Account Overdraft Allowed", -150.00,
                    manager.checkBalance(current.getAccountNumber()));

            boolean caughtOverdraftExceeded = false;
            try {
                manager.withdraw(current.getAccountNumber(), 400.00, "Exceed overdraft");
            } catch (InsufficientFundsException expected) {
                caughtOverdraftExceeded = true;
            }
            assertTrue("TC-07 Reject Overdraft Limit Exceeded", caughtOverdraftExceeded);

            // TC-08: Transfer Money Between Accounts
            manager.transfer(savings.getAccountNumber(), current.getAccountNumber(), 200.00, "Repay");
            assertEquals("TC-08a Transfer Source Balance", 150.00,
                    manager.checkBalance(savings.getAccountNumber()));
            assertEquals("TC-08b Transfer Target Balance", 50.00,
                    manager.checkBalance(current.getAccountNumber()));

            // TC-09: Reject Same-Account Transfer
            boolean caughtSameTransfer = false;
            try {
                manager.transfer(savings.getAccountNumber(), savings.getAccountNumber(), 10.00, "Self");
            } catch (BankOperationException expected) {
                caughtSameTransfer = true;
            }
            assertTrue("TC-09 Reject Same-Account Transfer", caughtSameTransfer);

            // TC-10: Reject Unknown Account Lookup
            boolean caughtNotFound = false;
            try {
                manager.checkBalance("ACC-9999");
            } catch (AccountNotFoundException expected) {
                caughtNotFound = true;
            }
            assertTrue("TC-10 AccountNotFoundException", caughtNotFound);

            // TC-11: Transaction History Recorded
            List<Transaction> savingsHistory = manager.getTransactionsForAccount(savings.getAccountNumber());
            assertTrue("TC-11 Transaction History Count", savingsHistory.size() == 3);

            // TC-12: File Storage Save & Reload (including overdraft negative balance)
            manager.withdraw(current.getAccountNumber(), 150.00, "Negative balance persistence test");
            BankManager reloaded = new BankManager(tempDir);
            reloaded.loadFromFile();
            assertEquals("TC-12a Reloaded Accounts Count", 2, reloaded.getAllAccounts().size());
            assertEquals("TC-12b Reloaded Overdraft Balance", -100.00,
                    reloaded.checkBalance(current.getAccountNumber()));
            assertTrue("TC-12c Reloaded Transactions Count",
                    reloaded.getAllTransactions().size() == manager.getAllTransactions().size());

        } catch (Exception e) {
            failed++;
            System.err.println("Unexpected test error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            cleanupDir(new File(tempDir));
        }

        System.out.println("--------------------------------------------------");
        System.out.printf("Test Summary: %d passed, %d failed%n", passed, failed);
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String name, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.println("[FAIL] " + name);
        }
    }

    private static void assertEquals(String name, double expected, double actual) {
        if (Math.abs(expected - actual) < 0.001) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.printf("[FAIL] %s (expected %.2f, got %.2f)%n", name, expected, actual);
        }
    }

    private static void assertEquals(String name, int expected, int actual) {
        if (expected == actual) {
            passed++;
            System.out.println("[PASS] " + name);
        } else {
            failed++;
            System.err.printf("[FAIL] %s (expected %d, got %d)%n", name, expected, actual);
        }
    }

    private static void cleanupDir(File dir) {
        if (!dir.exists()) {
            return;
        }
        File[] children = dir.listFiles();
        if (children != null) {
            for (File child : children) {
                cleanupDir(child);
            }
        }
        dir.delete();
    }
}
