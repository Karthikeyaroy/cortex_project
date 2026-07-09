# Cortex Ledger - Enterprise Online Banking & ATM Network System

Cortex Ledger is a premium, enterprise-grade online banking application and digital ledger system designed to simulate modern retail banking operations, automated teller machine (ATM) network systems, and advanced administrative security auditing desks. Engineered using the cutting-edge **Java 25** target platform and the modern **Spring Boot 4.0.0** framework, the project represents a reference implementation of a secured, multi-role transaction ledger.

The application features a responsive, high-fidelity **Glassmorphic Single Page Application (SPA)** front-end that leverages CSS custom variables, SVG visualization models, and RESTful transaction processing interfaces.

---

## 📖 Table of Contents
1. [End-to-End System Architecture](#1-end-to-end-system-architecture)
2. [Technology Stack & Specifications](#2-technology-stack--specifications)
3. [Database Architecture & Data Dictionary](#3-database-architecture--data-dictionary)
4. [Comprehensive Feature Deep-Dive](#4-comprehensive-feature-deep-dive)
5. [Installation & Operational Guide](#5-installation--operational-guide)

---

## 1. End-to-End System Architecture

Cortex Ledger is structured as a decoupled layered application following clean architecture and Domain-Driven Design (DDD) principles:

```text
cortex-ledger/
├── pom.xml                     # Maven configuration (Java 25 target, Spring Boot 4.0.0)
├── src/
│   ├── main/
│   │   ├── java/com/cortex/ledger/
│   │   │   ├── CortexLedgerApplication.java  # Bootstrap Entry Point
│   │   │   ├── config/                       # System Configurations & Boot Seeders
│   │   │   │   ├── SecurityConfig.java       # Spring Security 7 Filters & Auth Rules
│   │   │   │   └── DatabaseSeeder.java       # DB Seeding Engine
│   │   │   ├── controller/                   # REST Request Controllers
│   │   │   │   ├── AdminController.java      # Admin Teller, ATM, & Card Review endpoints
│   │   │   │   ├── AuthController.java       # User authentication sessions
│   │   │   │   ├── CardManagementController.java # Customer debit card controls
│   │   │   │   ├── FixedDepositController.java # Fixed Deposit simulations & claims
│   │   │   │   └── ProfileController.java    # Profile updates & password resets
│   │   │   ├── dao/                          # JPA Repositories (EntityManagers)
│   │   │   │   ├── AccountDAO / AccountDAOImpl
│   │   │   │   ├── AtmCardDAO / AtmCardDAOImpl
│   │   │   │   ├── CardRequestDAO / CardRequestDAOImpl
│   │   │   │   └── UserDAO / UserDAOImpl
│   │   │   ├── model/                        # Hibernate Entities (Data models)
│   │   │   │   ├── User.java                 # Customer & Admin Profiles
│   │   │   │   ├── Account.java              # Bank Accounts
│   │   │   │   ├── AtmCard.java              # ATM / Debit Cards
│   │   │   │   ├── CardRequest.java          # Card Request applications
│   │   │   │   ├── FixedDeposit.java         # FD investments
│   │   │   │   ├── Loan.java                 # Loan request applications
│   │   │   │   ├── Transaction.java          # Ledger history entries
│   │   │   │   └── AtmMachine.java           # Regional ATM network nodes
│   │   │   └── service/                      # Transaction Boundaries & Business Logic
│   │   │       ├── LoanService / LoanServiceImpl
│   │   │       ├── TransactionService / TransactionServiceImpl
│   │   │       └── UserServiceImpl           # Custom Spring Security User Details Mapper
│   │   └── resources/
│   │       ├── application.properties        # Datasources, connection pools & JPA settings
│   │       └── static/                       # UI Static Assets (HTML5, CSS, JS)
│   │           ├── index.html                # Main single-page-application frame
│   │           ├── css/style.css             # Glassmorphism UI components design systems
│   │           └── js/app.js                 # Front-end API clients & dashboards loader
```

---

## 2. Technology Stack & Specifications

* **Target JVM Platform:** **Java 25** (utilizing pattern matching, enhanced switch statements, and modern JVM performance enhancements).
* **Core Framework:** **Spring Boot 4.0.0** (including Spring MVC, Spring Data JPA, and core autowiring engines).
* **Security Layer:** **Spring Security 7.x** (configured using a builder-pattern security filter chain, constructor-injected DAO authentication providers, and BCrypt password encoders).
* **ORM & Database Engine:** **Hibernate 7.x / JPA 3.x** mapped to **MySQL 8.x** database structures. Database connections are managed via a high-performance **HikariCP** pool.
* **Frontend Web Stack:** Vanilla HTML5, CSS3 Custom Properties (CSS variables, dynamic glassmorphic visual palettes, custom grid dashboards), SVG vectors mapping, and Vanilla ES6+ Javascript for SPA routing, transaction tables rendering, and interactive alert dashboards.

---

## 3. Database Architecture & Data Dictionary

### Entity-Relationship Diagram (ERD)
The database structure features strong relational integrity, foreign key cascades, and database constraints:

```mermaid
erDiagram
    users ||--o{ accounts : owns
    users ||--o{ card_requests : submits
    users ||--o{ notifications : receives
    accounts ||--o{ atm_cards : links
    accounts ||--o{ fixed_deposits : funds
    accounts ||--o{ transactions : logs
    accounts ||--o{ loans : applies
    accounts ||--o{ card_requests : targets
    
    users {
        bigint id PK
        varchar email UK
        varchar password
        varchar role "CUSTOMER | ADMIN"
        bit is_active "Online profile lock"
        timestamp created_at
    }
    accounts {
        bigint id PK
        bigint user_id FK
        varchar account_number UK
        varchar account_type "SAVINGS | CURRENT"
        decimal balance
        varchar account_holder_name
        timestamp created_at
    }
    atm_cards {
        bigint id PK
        bigint account_id FK
        varchar card_number UK
        varchar cvv
        varchar pin_hash
        date expiry_date
        bit is_blocked "Block state flag"
        varchar freeze_comments "Alert logs comment"
    }
    card_requests {
        bigint id PK
        bigint user_id FK
        bigint account_id FK
        varchar status "PENDING | APPROVED | REJECTED"
        varchar comments "Application remarks"
        timestamp created_at
    }
    fixed_deposits {
        bigint id PK
        bigint account_id FK
        decimal principal_amount
        decimal interest_rate
        int tenure_months
        varchar status "ACTIVE | MATURED"
        decimal maturity_amount
        date maturity_date
        timestamp created_at
    }
    loans {
        bigint id PK
        bigint user_id FK
        bigint account_id FK
        decimal amount
        int tenure_months
        decimal monthly_emi
        varchar purpose
        varchar status "PENDING | APPROVED | REJECTED"
        timestamp created_at
    }
    transactions {
        bigint id PK
        bigint source_account_id FK
        bigint target_account_id FK
        decimal amount
        varchar transaction_type "DEPOSIT | WITHDRAWAL | TRANSFER"
        varchar description
        timestamp timestamp
    }
    notifications {
        bigint id PK
        bigint user_id FK
        varchar message
        bit is_read
        timestamp created_at
    }
```

### Data Dictionary

#### 1. `users` Table
Stores login credentials, system roles, and online profile accessibility states.
* `id` (BIGINT, PK, Auto-Increment): Unique user identifier.
* `email` (VARCHAR(100), Unique, Not Null): Login email address.
* `password` (VARCHAR(255), Not Null): BCrypt hashed login password.
* `role` (VARCHAR(20), Not Null): Application access level (`CUSTOMER`, `ADMIN`).
* `is_active` (BIT(1), Not Null, Default `1`): Status flag where `0` (false) locks the user profile, preventing login.
* `created_at` (TIMESTAMP): Date and time of user registration.

#### 2. `accounts` Table
Tracks customer bank accounts, types, and current ledger balances.
* `id` (BIGINT, PK, Auto-Increment): Unique account identifier.
* `user_id` (BIGINT, FK referencing `users(id)`, Not Null): Owner of the account.
* `account_number` (VARCHAR(20), Unique, Not Null): Unique 12-digit account number.
* `account_type` (VARCHAR(20), Not Null): Type of account (`SAVINGS`, `CURRENT`).
* `balance` (DECIMAL(15,2), Not Null): Current ledger balance.
* `account_holder_name` (VARCHAR(100), Not Null): Full name of the primary account holder.
* `created_at` (TIMESTAMP): Account opening date.

#### 3. `atm_cards` Table
Tracks generated ATM/Debit cards, links them to accounts, and logs security alerts.
* `id` (BIGINT, PK, Auto-Increment): Unique card identifier.
* `account_id` (BIGINT, FK referencing `accounts(id)`, Not Null): Linked bank account.
* `card_number` (VARCHAR(16), Unique, Not Null): Unique 16-digit card number.
* `cvv` (VARCHAR(3), Not Null): Card security CVV verification code.
* `pin_hash` (VARCHAR(255), Not Null): Hashed 4-digit card PIN.
* `expiry_date` (DATE, Not Null): Expiration date (typically 5 years from issuance).
* `is_blocked` (BIT(1), Not Null): Security status flag (`1` = Frozen, `0` = Active).
* `freeze_comments` (VARCHAR(500)): Explanatory text provided by the customer when freezing the card.

#### 4. `card_requests` Table
Tracks pending debit card request applications submitted by customers for administrative review.
* `id` (BIGINT, PK, Auto-Increment): Unique card request identifier.
* `user_id` (BIGINT, FK referencing `users(id)`, Not Null): Applicant user profile.
* `account_id` (BIGINT, FK referencing `accounts(id)`, Not Null): Target linked bank account.
* `status` (VARCHAR(20), Not Null): Lifecycle state (`PENDING`, `APPROVED`, `REJECTED`).
* `comments` (VARCHAR(500)): Remarks from the applicant explaining the request concern.
* `created_at` (TIMESTAMP): Date and time of request submission.

---

## 4. Comprehensive Feature Deep-Dive

Below is an end-to-end review of every feature implemented in the Cortex Ledger system, including details on business logic, REST mapping points, database effects, and relevant codebase components.

---

### 🔑 Feature 1: Secure Authentication & User Session Management
* **Description:** Provides secure user logins, registration desks, and role mapping (`CUSTOMER` vs. `ADMIN`).
* **Business Logic:**
  * Uses Spring Security filter chains to intercept endpoints. Public assets are open; `/api/admin/**` requires `ROLE_ADMIN`; `/api/customer/**` requires `ROLE_CUSTOMER` or `ROLE_ADMIN`.
  * BCrypt hashes credentials on registration. On login, the system matches user passwords, evaluates the custom `is_active` active status flag, and returns session cookies.
  * If a user's `is_active` status is false (locked profile), Spring Security triggers a `DisabledException` check, returning an authentication fail code (`401 Unauthorized`).
* **Database Impact:** Read queries on `users` table during login. Insert query on registration.
* **REST Mappings:**
  * `POST /api/auth/login` (Processes login sessions, maps roles).
  * `POST /api/auth/register` (Registers new customer profiles).
  * `POST /api/auth/logout` (Invalidates servlet HTTP sessions).
* **Source Files:**
  * **[SecurityConfig.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/config/SecurityConfig.java)** (Authentication rules config)
  * **[UserServiceImpl.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/service/UserServiceImpl.java)** (Maps DB user details to Spring Security)
  * **[AuthController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/AuthController.java)** (Endpoint mappings)

---

### 💳 Feature 2: Multi-Account Management
* **Description:** Supports opening and managing multiple accounts per customer, with real-time net-worth calculations.
* **Business Logic:**
  * Customers view all linked bank accounts (Savings or Current).
  * Calculates customer net worth in real-time by aggregating current balances from all accounts linked to the user's ID.
* **Database Impact:** Read queries on the `accounts` table.
* **REST Mappings:**
  * `GET /api/customer/accounts` (Fetches all accounts for authenticated customer).
  * `GET /api/customer/accounts/summary` (Aggregates net balances).
* **Source Files:**
  * **[AccountDAOImpl.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/dao/AccountDAOImpl.java)** (JPA access operations)
  * **[Account.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/model/Account.java)** (Database entity mappings)

---

### 📈 Feature 3: Fixed Deposit (FD) Simulator & Claims
* **Description:** High-yield investment platform allowing customers to simulate compounding returns and open/liquidate Fixed Deposits.
* **Business Logic:**
  * **Simulation:** Front-end simulates returns dynamically based on tenure inputs:
    * 6 Months: 5.5% Interest Rate
    * 12 Months: 6.5% Interest Rate
    * 24 Months: 7.1% Interest Rate
    * 36 Months: 7.5% Interest Rate
    * Compounding formula: $A = P \times (1 + r/4)^{4t}$ (Quarterly compounding).
  * **Creation:** Deducts principal amount from bank account balance and creates an `ACTIVE` fixed deposit.
  * **Claiming (Early Liquidation):** Instantly terminates the FD, changes status to `MATURED`, deposits the calculated maturity yield back into the funding account, creates a deposit ledger entry, and sends a notification alert.
* **Database Impact:** Decreases/increases `accounts.balance`; inserts/updates `fixed_deposits` table; inserts new `transactions` ledger record.
* **REST Mappings:**
  * `GET /api/customer/fd` (Fetches customer FD portfolio).
  * `POST /api/customer/fd/create` (Creates a new FD investment).
  * `POST /api/customer/fd/{id}/claim` (Liquidates active FD and pays out yields).
* **Source Files:**
  * **[FixedDepositController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/FixedDepositController.java)** (Endpoint mappings)
  * **[FixedDeposit.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/model/FixedDeposit.java)** (Database entity mappings)

---

### 💵 Feature 4: Loan Application Lifecycle & Auto-Disbursement
* **Description:** Online credit request queue for customers, with administrative review and auto-disbursement mechanisms.
* **Business Logic:**
  * Customers apply for a loan by providing amount, tenure (months), interest rate (computed dynamically), monthly EMI, and purpose.
  * Upon submission, the loan is queued in a `PENDING` state.
  * Admins review loans:
    * **Approve:** Updates status to `APPROVED`, adds the principal amount directly to the customer's linked account balance, logs a `LOAN_DISBURSEMENT` transaction, and sends an alert.
    * **Reject:** Updates status to `REJECTED` and notifies the customer.
* **Database Impact:** Inserts/updates `loans` table; updates `accounts.balance` on approval; inserts `transactions` record.
* **REST Mappings:**
  * `POST /api/customer/loans/apply` (Customer submits loan application).
  * `GET /api/admin/loans/pending` (Admin lists pending loans).
  * `POST /api/admin/loans/{id}/approve` (Admin approves loan).
  * `POST /api/admin/loans/{id}/reject` (Admin rejects loan).
* **Source Files:**
  * **[LoanServiceImpl.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/service/LoanServiceImpl.java)** (Loan approvals transactional logics)
  * **[AdminController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/AdminController.java)** (Admin action mappings)

---

### 💸 Feature 5: Peer-to-Peer Transfer & Payee Registry
* **Description:** Seamless funds transfer desk to send money to other registered bank accounts, with a beneficiary bookmark registry.
* **Business Logic:**
  * Customers save frequent recipients (12-digit account number and alias name) inside the Payee Registry.
  * When sending money, the system validates that the source account has sufficient funds, verifies that the target account exists, deducts the amount from the source, increases the target's balance, writes a transaction log, and sends notification alerts to both users.
* **Database Impact:** Deducts source `accounts.balance`; increments target `accounts.balance`; inserts transaction entry; inserts notifications.
* **REST Mappings:**
  * `GET /api/customer/payees` (Lists saved beneficiaries).
  * `POST /api/customer/payees` (Saves a new beneficiary).
  * `POST /api/customer/transactions/transfer` (Executes peer-to-peer transfer).
* **Source Files:**
  * **[TransactionServiceImpl.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/service/TransactionServiceImpl.java)** (Transactional ledger debit/credit workflow)

---

### 📊 Feature 6: Spent Analytics trend charts
* **Description:** Dynamic, client-side financial analytics dashboard calculating cash flow metrics.
* **Business Logic:**
  * Calculates income (deposits, received transfers) and expenses (withdrawals, sent transfers) from transaction histories.
  * Plots a dual-bar graph comparing **Total Income** vs **Total Expenses** with a calculated **Net Cash Flow** value.
* **Database Impact:** Local memory calculation based on transaction history reads.
* **REST Mappings:**
  * Dependent on transaction queries via `GET /api/customer/transactions`.
* **Source Files:**
  * **[app.js](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/resources/static/js/app.js)** (SVG layout and chart drawing code)

---

### 🔍 Feature 7: Client-Side Keyword Search Filter
* **Description:** Instant filter desk on transaction tables for rapid audit lookups.
* **Business Logic:**
  * Text inputs filter transaction logs instantly. Queries match transaction descriptions, type keywords, or exact decimal amounts.
* **Source Files:**
  * **[app.js](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/resources/static/js/app.js)** (Table rows dynamic filter logic)

---

### 🏪 Feature 8: Teller Operations Desk
* **Description:** Administrative desk that enables bank employees/tellers to execute cash deposits and cash withdrawals on behalf of any customer.
* **Business Logic:**
  * Admin searches for a customer account number.
  * Performs manual deposits (crediting account) or manual withdrawals (debiting account, checking overdraft limits) representing cashier ledger updates.
* **Database Impact:** Updates target `accounts.balance` and records corresponding transactions.
* **REST Mappings:**
  * `GET /api/admin/accounts/{accountNumber}` (Lookup account status and balance details).
  * `POST /api/admin/transactions/deposit` (Executes admin-assisted cash deposit).
  * `POST /api/admin/transactions/withdraw` (Executes admin-assisted cash withdrawal).
* **Source Files:**
  * **[AdminController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/AdminController.java)** (Admin REST mappings)

---

### 🏪 Feature 9: ATM Network Monitoring & Cash Replenishment
* **Description:** Admin monitoring dashboard to check cash reserves across regional ATMs and reload cash trays.
* **Business Logic:**
  * Tracks each physical ATM node: ATM Code, Location, and Current Cash Drawer Balance.
  * Admins can reload any selected ATM node with cash (`replenishAtm`), increasing the cash reserves available for physical ATM simulations.
* **Database Impact:** Read/write operations on the `atm_machines` database table.
* **REST Mappings:**
  * `GET /api/admin/atms` (Admin lists regional ATM nodes).
  * `POST /api/admin/atms/{id}/replenish` (Reloads ATM cash drawer).
* **Source Files:**
  * **[AtmService.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/service/AtmService.java)** (Core replenishment business logic)

---

### 🔒 Feature 10: Customer Profile Locking Controls
* **Description:** Security control panel to lock or freeze a customer's online access.
* **Business Logic:**
  * Admins view user profiles in the **Customer Profiles & Status Control Registry**.
  * Toggling a profile lock changes the user's `isActive` flag.
  * If set to false, future login attempts are blocked by Spring Security's constructor-injected authentication configuration. If a customer is currently logged in, their session token checks are rejected on subsequent requests.
* **Database Impact:** Updates `users.is_active` bit field; writes log updates.
* **REST Mappings:**
  * `GET /api/admin/users` (Lists all user profiles).
  * `POST /api/admin/users/{id}/toggle-status` (Toggles the `is_active` profile status).
* **Source Files:**
  * **[AdminController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/AdminController.java)** (Admin endpoint handler)
  * **[UserService.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/service/UserService.java)** (Service declaration)

---

### 🎫 Feature 11: Debit/ATM Card Request Approval Workflow
* **Description:** Security workflow requiring card applications to go through administrative review and approval.
* **Business Logic:**
  * Instead of immediate card issuance, customers submit a card request for a linked account, including an explanation in the comments field (e.g. Lost card).
  * The request is queued as `PENDING`.
  * Admins review requests in the **Pending ATM / Debit Card Requests** registry:
    * **Approve:** Updates request status to `APPROVED`, generates a unique 16-digit card number, a random 3-digit CVV, a 5-year expiration date, sets a default PIN (`1234`), saves the `AtmCard` record to the database, and sends a notification.
    * **Reject:** Updates request status to `REJECTED` and notifies the applicant.
* **Database Impact:** Inserts/updates `card_requests` table; inserts `atm_cards` record on approval.
* **REST Mappings:**
  * `POST /api/customer/cards/request` (Customer submits card application).
  * `GET /api/customer/cards/requests` (Customer fetches requests history).
  * `GET /api/admin/cards/requests/pending` (Admin lists pending requests).
  * `POST /api/admin/cards/requests/{id}/approve` (Admin approves request, generating card details).
  * `POST /api/admin/cards/requests/{id}/reject` (Admin rejects request).
* **Source Files:**
  * **[CardRequestDAOImpl.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/dao/CardRequestDAOImpl.java)** (Persistence operations)
  * **[CardManagementController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/CardManagementController.java)** (Customer endpoints)
  * **[AdminController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/AdminController.java)** (Admin approval mappings)

---

### 🎫 Feature 12: Card Freezing Alerts Monitor with Reasons
* **Description:** Interactive security dashboard tracking frozen debit cards and customer-submitted reasons.
* **Business Logic:**
  * If a cardholder freezes their card, they are prompted to input a reason comment (e.g. Card misplaced in supermarket).
  * The system sets `isBlocked` to true and logs the reason comment to `freezeComments` on the card entity.
  * Admins monitor frozen cards in the **Frozen Debit Cards & Stolen Alerts Monitor** dashboard to review active cardholder concerns.
  * Unfreezing the card clears the block status and resets `freezeComments` to null.
* **Database Impact:** Updates `atm_cards.is_blocked` and updates `atm_cards.freeze_comments` strings.
* **REST Mappings:**
  * `POST /api/customer/cards/toggle-freeze` (Toggles block status, accepting reason parameters).
  * `GET /api/admin/cards/frozen` (Admin lists all blocked cards).
* **Source Files:**
  * **[CardManagementController.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/controller/CardManagementController.java)** (Endpoint mapping)
  * **[AtmCard.java](file:///Users/muneendrakalavagadda/Documents/cortex_project/src/main/java/com/cortex/ledger/model/AtmCard.java)** (Model mappings)

---

## 5. Installation & Operational Guide

### Prerequisites
* **Java SDK 25** (Oracle JDK or OpenJDK)
* **Apache Maven 3.9+** (pre-packaged in `maven_bin/`)
* **MySQL Server 8.0+**

### 1. Database Configuration
Create a database schema named `cortex_ledger` in MySQL. Update database credentials in `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/cortex_ledger?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true&createDatabaseIfNotExist=true
spring.datasource.username=YOUR_MYSQL_USERNAME
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 2. Compile and Build
Clean compile the project classes to generate updated target packages:
```bash
./maven_bin/apache-maven-3.9.6/bin/mvn clean compile
```

### 3. Run the Server
Launch the Tomcat container locally:
```bash
./maven_bin/apache-maven-3.9.6/bin/mvn spring-boot:run
```
The application will boot up at **[http://localhost:8080](http://localhost:8080)**. Database schema mappings will automatically synchronize on startup (`spring.jpa.hibernate.ddl-auto=update`).

---

## 👥 Seed Profiles for Demo

The application contains an automated database seeder (`DatabaseSeeder.java`) to inject mock profiles upon initial startup:

| Role | Email | Password | Purpose |
|---|---|---|---|
| **Administrator** | `admin@cortex.com` | `admin` | Admin dashboard, loan approvals, teller operations |
| **Customer** | `john.doe@cortex.com` | `password` | Personal banking dashboard, FD claims, card request |
| **Customer** | `jane.smith@cortex.com` | `password` | Secondary customer profile |
