<<<<<<< HEAD
# Banking_Management_System
Using JAVA, PostgreSQL, Swing GUI Interface
=======
# Group 3 — Banking Management System (Java Swing GUI + PostgreSQL)

Educational Simulation for managing bank accounts and basic financial transactions, structured as an Eclipse Java Project with a **Java Swing GUI** and **PostgreSQL JDBC** database backend.

## Project Structure

- `.project`, `.classpath`, `.settings/` — Eclipse JDT project metadata (Java 8+ compatible)
- `db/schema.sql` — PostgreSQL DDL script (`customers`, `accounts`, `transactions` tables)
- `db.properties` — PostgreSQL connection URL, username, and password
- `lib/` — Place your PostgreSQL JDBC driver JAR here (e.g., `postgresql-42.7.4.jar`)
- `src/banking/Main.java` — Launches the Java Swing GUI (`BankGUI`) connected to PostgreSQL
- `src/banking/ui/BankGUI.java` — 5-tab Swing GUI (`Accounts & Details`, `Create Account`, `Deposit & Withdraw`, `Transfer Money`, `Transaction History`) + live DB Status badge & `DB Settings` dialog
- `src/banking/service/BankManager.java` — Core banking logic, `ArrayList` management, and persistence coordination
- `src/banking/storage/`
  - `BankStorage.java` — Storage abstraction interface
  - `PostgresBankStorage.java` — PostgreSQL JDBC implementation with ACID SQL transactions
  - `FileBankStorage.java` — Plain-text file persistence (for offline fallback & unit tests)
  - `DatabaseConfig.java` — Loads/saves `db.properties`
- `src/banking/model/` — `Account`, `SavingsAccount`, `CurrentAccount`, `Customer`, `Transaction`
- `src/banking/exception/` — `InvalidAmountException`, `InsufficientFundsException`, `AccountNotFoundException`, `BankOperationException`
- `src/banking/test/BankingSystemTest.java` — 12 automated test cases (`TC-01` to `TC-12`)

---

## PostgreSQL Setup

1. Install and start **PostgreSQL** (e.g., Postgres.app or PostgreSQL installer).
2. Create the database:
   ```sql
   CREATE DATABASE banking_db;
   ```
3. (Optional — the app also auto-creates tables on startup) Run `db/schema.sql`:
   ```zsh
   psql -U postgres -d banking_db -f db/schema.sql
   ```
4. Download the **PostgreSQL JDBC Driver** (`postgresql-42.x.x.jar`) from https://jdbc.postgresql.org/download/ and place it in the `lib/` folder.
5. Update `db.properties` with your PostgreSQL username and password (or configure them directly in the GUI via **DB Settings**).

---

## How to Run in Eclipse

1. Open Eclipse → **File → Import... → General → Existing Projects into Workspace** and select `Banking Management`.
2. Copy `postgresql-42.x.x.jar` into `lib/`, refresh (`F5`), then right-click the JAR → **Build Path → Add to Build Path**.
3. Run `src/banking/Main.java` as a **Java Application** to launch the GUI with PostgreSQL.
4. Run `src/banking/test/BankingSystemTest.java` as a **Java Application** to run the 12 test cases.

---

## How to Run from Terminal (macOS / Linux)

```zsh
cd "/Users/eivyoue/AU/Year3/Java OOP/Banking Management"
mkdir -p bin
javac -d bin $(find src -name "*.java")
java -cp "bin:lib/*" banking.Main
```

Run the test suite:

```zsh
java -cp bin banking.test.BankingSystemTest
```

---

## Class Diagram (Mermaid)

```mermaid
classDiagram
    class Customer {
        -String customerId
        -String fullName
        -String phoneNumber
        -String email
        -String address
    }
    class Account {
        <<abstract>>
        -String accountNumber
        -Customer customer
        -double balance
        -LocalDateTime createdAt
        -ArrayList~Transaction~ transactions
        +deposit(amount, txId, desc) Transaction
        +withdraw(amount, txId, desc)* Transaction
        +debitTransfer(...) Transaction
        +creditTransfer(...) Transaction
        +getAccountType()* String
    }
    class SavingsAccount {
        -double minimumBalance
        -double interestRate
        +withdraw(amount, txId, desc) Transaction
        +applyInterest(txId) Transaction
    }
    class CurrentAccount {
        -double overdraftLimit
        +withdraw(amount, txId, desc) Transaction
    }
    class Transaction {
        -String transactionId
        -String accountNumber
        -TransactionType type
        -double amount
        -double balanceAfter
        -LocalDateTime timestamp
        -String description
        -String relatedAccountNumber
    }
    class BankStorage {
        <<interface>>
        +initializeStorage() void
        +loadAll(accounts, transactions) void
        +saveNewAccount(account, tx) void
        +recordSingleTransaction(account, tx) void
        +recordTransfer(from, to, outTx, inTx) void
    }
    class PostgresBankStorage {
        -DatabaseConfig config
    }
    class FileBankStorage {
        -File dataDirectory
    }
    class BankManager {
        -ArrayList~Account~ accounts
        -ArrayList~Transaction~ allTransactions
        -BankStorage storage
    }
    class BankGUI {
        -BankManager bankManager
    }

    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Account "1" --> "1" Customer
    Account "1" --> "*" Transaction
    BankStorage <|.. PostgresBankStorage
    BankStorage <|.. FileBankStorage
    BankManager --> BankStorage
    BankManager "1" --> "*" Account
    BankManager "1" --> "*" Transaction
    BankGUI --> BankManager
```
>>>>>>> 53e7493 (Initial commit - Banking Management System)
