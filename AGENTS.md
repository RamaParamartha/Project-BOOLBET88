# AGENTS.md

## 1. Project Overview
- **BOOLBET88** is a Java Swing + MySQL (JDBC) desktop back-office database management application built for an Object-Oriented Programming (PBO) coursework project.
- Focuses strictly on back-office CRUD operations: admin authentication, player management, game catalog management, and deposit/withdraw transaction auditing with automatic balance synchronization (no gameplay or betting simulation logic).

## 2. Build, Run & Database Setup
- **Compile (Windows & Linux/macOS):**
  ```bash
  javac -encoding UTF-8 -cp "lib/*" -d bin src/boolbet88/util/*.java src/boolbet88/model/*.java src/boolbet88/view/*.java
  ```
- **Run:**
  - Windows: `run.bat` or `java -cp "bin;lib/*" boolbet88.view.LoginForm`
  - Linux/macOS: `./run.sh` or `java -cp "bin:lib/*" boolbet88.view.LoginForm`
- **Database Setup:**
  - Import `database/boolbet88_db.sql` into MySQL (`localhost:3306`, database `boolbet88_db`, user `root`, password `""`).
  - JDBC configuration lives in `src/boolbet88/util/Koneksi.java` and uses `lib/mysql-connector-j.jar`.
- **Default Admin Login:** `admin` / `admin123`.

## 3. Architecture & File Interactions
The codebase consists of **15 `.java` files** across 3 packages under `src/boolbet88/`:

- **`util/`**
  - `Koneksi.java`: JDBC connection factory (`com.mysql.cj.jdbc.Driver` -> `boolbet88_db`), throws `DataException`.
  - `DataException.java`: Custom checked exception for input validation, business rules, and SQL errors.
- **`model/`**
  - `Crud.java`: Non-generic CRUD interface (`tambah()`, `ubah()`, `hapus()`, `tampil(DefaultTableModel)`).
  - `Person.java` (abstract) -> `Admin.java` (`login()` against `admin` table) and `Player.java` (`Crud` on `player` table; checks `transaction` before delete).
  - `Game.java` (abstract, implements `Crud`: `hapus()` checks `transaction`, `tampil()` polymorphically instantiates `SlotGame`/`TableGame` to call `getAturan()`) -> `SlotGame.java` & `TableGame.java` (`tambah()`/`ubah()` on `game` table).
  - `Transaction.java`: Implements `Crud` on `transaction` table; performs ACID balance synchronization with `player` and JOINs `player` & `game` in `tampil()`.
- **`view/`**
  - `LoginForm.java`: Entry point (`main()`), authenticates via `Admin.login()`, opens `MainMenu`.
  - `MainMenu.java`: Holds the logged-in `Admin` instance and navigates to `PlayerForm`, `GameForm`, `TransactionForm`, or back to `LoginForm`.
  - `PlayerForm.java`: CRUD UI backed by `Player`.
  - `GameForm.java`: CRUD UI backed by `Game`, `SlotGame`, and `TableGame`.
  - `TransactionForm.java`: CRUD UI backed by `Transaction`; also calls `Koneksi.getConnection()` directly in `loadComboData()` to populate player and game dropdowns.

## 4. Coursework Constraints (Do Not Violate Unless Asked)
- Maintain the 15-file structure; do not introduce a separate DAO/Repository layer or external build tools/frameworks.
- Keep `Crud` free of Java Generics.
- Keep pure hand-coded Swing UI (no NetBeans `.form` XML files).
- Preserve OOP principles: encapsulation (`private`/`protected` fields with getters/setters), inheritance (`Person`, `Game`), and polymorphism (`getRole()`, `getAturan()`).

## 5. Key Invariants & Pitfalls
- **Language:** UI labels, dialogs, validation messages, and Javadoc/comments are in Indonesian — keep new user-facing text consistent.
- **SQL Safety:** Always use `PreparedStatement` and wrap SQL/validation errors in `DataException`.
- **ACID Balance Sync:** `Transaction.tambah()`, `ubah()`, and `hapus()` manage manual JDBC transactions (`setAutoCommit(false)`, `SELECT ... FOR UPDATE`, `commit()`, `rollback()`). Preserve `Suspend` account rejection, insufficient-balance checks on `Withdraw`, and balance reversal on update/delete.
- **Referential Integrity:** `transaction` defines `ON DELETE RESTRICT` foreign keys to `player` and `game`; `Player.hapus()` and `Game.hapus()` pre-check `transaction` to throw clear `DataException` messages.
- **UI String-Parsing Couplings:**
  - `GameForm.pilihBarisTabel()` parses `"<n> Reel"` and `"Meja <type>"` from column 4 produced by `Game.tampil()`.
  - `TransactionForm.extractIdFromCombo()` and `selectComboById()` depend on the `"<id> - "` prefix formatted in `TransactionForm.loadComboData()`.
- **Verification:** There is no automated test suite. Verify code changes by compiling with the `javac` command above and ensuring exit code `0` with no errors.
