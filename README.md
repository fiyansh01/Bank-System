# Banking System (Java + Hibernate 7 / JPA 3.2 + MySQL)

Backend-focused Bank Management System built in Java with **Hibernate ORM 7**, **Jakarta Persistence (JPA 3.2)**, and **MySQL 8**, supporting multi-step account onboarding, OTP verification, savings goals with locked balances, thread-safe operations, and admin controls.

## Features

- **Multi-Step Onboarding & Drafts**: `Signup1` (draft start), `Signup2` (KYC & account type), `Signup3` (card/PIN/OTP generation, SHA-256 PIN hashing, initial deposit + opening `Txn`).
- **OTP Verification & Login**: `VerificationPage` and `LoginPage` with verification guards.
- **Dashboard Operations**: `DashBoardPage` for deposits, fast cash, transfers, balance checks, and mini statements.
- **Savings Goals**: `GoalsPage` for creating goals, locking funds against `locked_for_goals`, and recording `GOAL_LOCK` transactions.
- **Admin Controls**: `AdminPage` for freezing/unfreezing accounts and checking freeze status.
- **Concurrency Safety**: Per-card `ReentrantLock` synchronization (`BankStore.lockFor`) alongside `RESOURCE_LOCAL` JPA transactions.

## Project Structure

```text
src/
└── main/
    ├── java/com/bank/
    │   ├── Main.java
    │   ├── BankStore.java
    │   ├── Account.java
    │   ├── SavingAccount.java
    │   ├── CurrentAccount.java
    │   ├── Txn.java
    │   ├── Goal.java
    │   ├── Signup1.java
    │   ├── Signup2.java
    │   ├── Signup3.java
    │   ├── VerificationPage.java
    │   ├── LoginPage.java
    │   ├── DashBoardPage.java
    │   ├── GoalsPage.java
    │   └── AdminPage.java
    └── resources/META-INF/
        └── persistence.xml
