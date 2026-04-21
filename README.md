# 🏦 Bank Management System

A **Java Swing-based desktop application** for managing basic banking operations — login, deposit, withdraw, and transaction history — backed by a **MySQL database**.

> Built with **Java (Swing/AWT)** + **MySQL** + **JDBC (MySQL Connector/J 9.6.0)**

---

## 📸 Features

| Feature | Description |
|---|---|
| 🔐 Secure Login | Username & password authentication against a MySQL `users` table |
| 💰 Deposit | Add funds to user account with animated progress bar |
| 🏧 Withdraw | Deduct funds with insufficient-balance protection |
| 📊 Check Balance | View current balance, account type, and branch |
| 📋 Transaction History | Auto-refreshing table showing last 20 transactions |
| 🏢 Branch Selection | Choose from 5 branches (Main, North, South, East, West) |
| 🪪 Account Types | Toggle between **Savings** and **Current** accounts |
| 🗂️ Menu Bar | File → Exit, Account → Refresh History |

---

## 🗂️ Project Structure

```
BankSystem/
│
├── src/
│   ├── DBConnection.java      # JDBC connection + auto-creates txn_history table
│   ├── Login.java             # Login screen (entry point via main())
│   ├── Dashboard.java         # Main dashboard with Deposit/Withdraw/Balance/History
│   └── Transaction.java       # Dialog for deposit & withdraw with progress animation
│
├── lib/
│   └── mysql-connector-j-9.6.0.jar   # MySQL JDBC driver
│
└── README.md
```

---

## ⚙️ Prerequisites

Make sure you have the following installed before running the project:

| Tool | Version | Download |
|---|---|---|
| Java JDK | 8 or higher | [oracle.com/java](https://www.oracle.com/java/technologies/downloads/) |
| MySQL Server | 8.x recommended | [mysql.com](https://dev.mysql.com/downloads/mysql/) |
| MySQL Workbench *(optional)* | Any | [mysql.com/workbench](https://dev.mysql.com/downloads/workbench/) |

---

## 🗄️ Database Setup

### Step 1 — Start MySQL and open a client (Workbench or terminal)

```sql
-- Step 2: Create the database
CREATE DATABASE IF NOT EXISTS bankdb;
USE bankdb;

-- Step 3: Create the users table
CREATE TABLE IF NOT EXISTS users (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50)  NOT NULL UNIQUE,
    password VARCHAR(50)  NOT NULL,
    balance  DOUBLE       NOT NULL DEFAULT 0.0
);

-- Step 4: Insert a test user (change credentials as needed)
INSERT INTO users (username, password, balance)
VALUES ('admin', 'admin123', 10000.00);
```

> ⚠️ The `txn_history` table is **created automatically** by the application on first run.

---

## 🔧 Configuration

Open `src/DBConnection.java` and update the connection string to match **your** MySQL credentials:

```java
// Line 10 in DBConnection.java
con = DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/bankdb",
    "root",     // ← change to your MySQL username
    "1231"      // ← change to your MySQL password
);
```

---

## ▶️ How to Run

### Option A — Command Line (Recommended)

Open a terminal **inside the `BankSystem/` folder** and run:

**Step 1 — Compile all source files:**
```bash
javac -cp "lib/mysql-connector-j-9.6.0.jar" -d src src/*.java
```

**Step 2 — Run the application:**
```bash
java -cp "src;lib/mysql-connector-j-9.6.0.jar" Login
```

> **On macOS/Linux**, replace the semicolon `;` with a colon `:` in the classpath:
> ```bash
> java -cp "src:lib/mysql-connector-j-9.6.0.jar" Login
> ```

---

### Option B — Using an IDE (IntelliJ IDEA / Eclipse / VS Code)

1. **Open** the `BankSystem/` folder as a project.
2. **Add the JAR** `lib/mysql-connector-j-9.6.0.jar` to the project's classpath / build path.
3. **Set `Login.java`** as the run configuration entry point (it contains `main()`).
4. **Run** the project.

#### IntelliJ IDEA (quick steps):
- `File` → `Project Structure` → `Modules` → `Dependencies` tab → `+` → `JARs or Directories` → select `lib/mysql-connector-j-9.6.0.jar`
- Right-click `Login.java` → `Run 'Login.main()'`

#### Eclipse (quick steps):
- Right-click project → `Build Path` → `Configure Build Path` → `Libraries` → `Add External JARs` → select `lib/mysql-connector-j-9.6.0.jar`
- Right-click `Login.java` → `Run As` → `Java Application`

---

## 🖥️ How to Use the App

1. **Launch** the app → the **Login screen** opens.
2. Enter your **username** and **password** (e.g., `admin` / `admin123`).
3. Click **LOGIN** → the **Dashboard** opens.
4. On the dashboard:
   - Select **Account Type** (Savings / Current) using the radio buttons.
   - Select a **Branch** from the dropdown.
   - Click **DEPOSIT** or **WITHDRAW** → enter an amount → confirm.
   - Click **CHECK BALANCE** to view your balance in the info panel below.
   - Transaction history loads automatically in the table (last 20 entries).
5. Use **Account → Refresh History** from the menu to manually reload the table.
6. Use **File → Exit** to close the app.

---

## 🧱 Tech Stack

| Layer | Technology |
|---|---|
| Language | Java (JDK 8+) |
| GUI | Java Swing & AWT |
| Database | MySQL 8.x |
| DB Driver | MySQL Connector/J 9.6.0 |
| Build | Manual `javac` / IDE |

---

## 📦 Dependencies

| File | Purpose |
|---|---|
| `lib/mysql-connector-j-9.6.0.jar` | Official MySQL JDBC driver to connect Java ↔ MySQL |

No external build tools (Maven/Gradle) required.

---

## 🐛 Troubleshooting

| Problem | Solution |
|---|---|
| `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | JAR not in classpath. Double-check the `-cp` argument includes the JAR path. |
| `Access denied for user 'root'@'localhost'` | Wrong MySQL username/password in `DBConnection.java`. |
| `Unknown database 'bankdb'` | Run the SQL setup script to create the database first. |
| Login says "Database Error!" | MySQL service is not running. Start it via Services or `net start mysql`. |
| Login says "Incorrect Username or Password" | User doesn't exist in the `users` table. Run the INSERT script. |
| Blank transaction history table | No transactions yet — try a deposit first. |

---

## 📄 License

This project is open-source and free to use for educational purposes.

---

## 👤 Author

**Thakur** — Java Developer  
Feel free to fork, star ⭐, and contribute!
