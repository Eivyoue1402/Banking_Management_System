# System Design Diagrams — Group 3 Banking Management System

This file contains the **Use Case Diagram** and **Class Diagram** (plus the **PostgreSQL ER Diagram**) matching the implemented Java OOP codebase.

You can preview the Mermaid blocks directly in VS Code / GitHub / Mermaid Live (`https://mermaid.live`), or paste the PlantUML blocks into `https://www.plantuml.com/plantuml` to export crisp PNG/SVG images for your academic report and PowerPoint slides.

---

## 1. Use Case Diagram (Mermaid)

```mermaid
flowchart LR
    User(["Bank Staff / User"])
    DB[("PostgreSQL (banking_db)")]

    subgraph System["Banking Management System (Java Swing GUI)"]
        UC1(["UC1: Create Account"])
        UC2(["UC2: View Account Details"])
        UC3(["UC3: Check Balance"])
        UC4(["UC4: Deposit Money"])
        UC5(["UC5: Withdraw Money"])
        UC6(["UC6: Transfer Money"])
        UC7(["UC7: Apply Savings Interest"])
        UC8(["UC8: Display Transaction History"])
        UC9(["UC9: Configure & Sync Storage"])
        UC_VAL(["Validate Transaction Amount & Rules"])
    end

    User --> UC1
    User --> UC2
    User --> UC3
    User --> UC4
    User --> UC5
    User --> UC6
    User --> UC8
    User --> UC9

    UC1 -. "<<include>>" .-> UC_VAL
    UC4 -. "<<include>>" .-> UC_VAL
    UC5 -. "<<include>>" .-> UC_VAL
    UC6 -. "<<include>>" .-> UC_VAL
    UC7 -. "<<extend>>" .-> UC2

    UC1 --> DB
    UC4 --> DB
    UC5 --> DB
    UC6 --> DB
    UC7 --> DB
    UC8 --> DB
    UC9 --> DB
```

### Use Case Diagram (Standard UML — PlantUML)

```plantuml
@startuml
left to right direction
skinparam packageStyle rectangle

actor "Bank Staff / User" as User
actor "PostgreSQL (banking_db)" as DB <<Database>>

rectangle "Banking Management System" {
    usecase "Create Account" as UC1
    usecase "View Account Details" as UC2
    usecase "Check Balance" as UC3
    usecase "Deposit Money" as UC4
    usecase "Withdraw Money" as UC5
    usecase "Transfer Money" as UC6
    usecase "Apply Savings Interest" as UC7
    usecase "Display Transaction History" as UC8
    usecase "Configure & Sync Storage" as UC9
    usecase "Validate Amount & Rules" as UC_VAL
}

User --> UC1
User --> UC2
User --> UC3
User --> UC4
User --> UC5
User --> UC6
User --> UC8
User --> UC9

UC1 ..> UC_VAL : <<include>>
UC4 ..> UC_VAL : <<include>>
UC5 ..> UC_VAL : <<include>>
UC6 ..> UC_VAL : <<include>>
UC7 ..> UC2 : <<extend>>

UC1 --> DB
UC4 --> DB
UC5 --> DB
UC6 --> DB
UC7 --> DB
UC8 --> DB
UC9 --> DB
@enduml
```

---

## 2. Class Diagram (Split into 2 Readable Diagrams)

### 2A. Core OOP Domain Models & Custom Exceptions

```mermaid
classDiagram
    direction TB

    class Customer {
        -String customerId
        -String fullName
        -String phoneNumber
        -String email
        -String address
        +getCustomerId() String
        +getFullName() String
        +setFullName(String) void
        +setPhoneNumber(String) void
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -Customer customer
        -double balance
        -LocalDateTime createdAt
        -ArrayList~Transaction~ transactions
        +validateAmount(double)$ void
        +deposit(double, String, String) Transaction
        +withdraw(double, String, String)* Transaction
        +getAccountType()* String
        +getAccountPolicySummary()* String
    }

    class SavingsAccount {
        -double minimumBalance
        -double interestRate
        +withdraw(double, String, String) Transaction
        +applyInterest(String) Transaction
        +getAccountType() String
    }

    class CurrentAccount {
        -double overdraftLimit
        +withdraw(double, String, String) Transaction
        +getAccountType() String
    }

    class Transaction {
        -String transactionId
        -String accountNumber
        -TransactionType type
        -double amount
        -double balanceAfter
        -LocalDateTime timestamp
        -String description
        +getFormattedTimestamp() String
    }

    class InvalidAmountException
    class InsufficientFundsException
    class AccountNotFoundException
    class BankOperationException

    Account "1" --> "1" Customer : owned by
    Account "1" *-- "*" Transaction : records
    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    Account ..> InvalidAmountException : throws
    Account ..> InsufficientFundsException : throws
```

### 2B. Service, Storage & GUI Architecture

```mermaid
classDiagram
    direction TB

    class Main {
        +main(String[] args)$ void
    }

    class BankGUI {
        -BankManager bankManager
        +BankGUI(BankManager)
    }

    class BankManager {
        -ArrayList~Account~ accounts
        -ArrayList~Transaction~ allTransactions
        -BankStorage storage
        +initialize() void
        +createAccount(...) Account
        +deposit(...) Transaction
        +withdraw(...) Transaction
        +transfer(...) List~Transaction~
        +checkBalance(String) double
    }

    class BankStorage {
        <<interface>>
        +initializeStorage() void
        +loadAll(...) void
        +saveNewAccount(...) void
        +recordSingleTransaction(...) void
        +recordTransfer(...) void
        +isPostgreSQL() boolean
    }

    class PostgresBankStorage {
        -DatabaseConfig config
    }

    class FileBankStorage {
        -File dataDirectory
    }

    class DatabaseConfig {
        -String url
        -String username
        -String password
        +load() void
        +save() void
    }

    Main --> BankGUI : launches
    Main --> BankManager : initializes
    BankGUI --> BankManager : calls
    BankManager --> BankStorage : persists via
    BankStorage <|.. PostgresBankStorage
    BankStorage <|.. FileBankStorage
    PostgresBankStorage --> DatabaseConfig : reads
```

---

## 3. Database ER Diagram (PostgreSQL `banking_db`)

```mermaid
erDiagram
    CUSTOMERS ||--o{ ACCOUNTS : owns
    ACCOUNTS ||--o{ TRANSACTIONS : records

    CUSTOMERS {
        varchar customer_id PK
        varchar full_name
        varchar phone_number
        varchar email
        varchar address
        timestamp created_at
    }

    ACCOUNTS {
        varchar account_number PK
        varchar customer_id FK
        varchar account_type
        numeric balance
        numeric minimum_balance
        numeric interest_rate
        numeric overdraft_limit
        timestamp created_at
    }

    TRANSACTIONS {
        varchar transaction_id PK
        varchar account_number FK
        varchar transaction_type
        numeric amount
        numeric balance_after
        timestamp tx_timestamp
        varchar description
        varchar related_account_number
    }
```
