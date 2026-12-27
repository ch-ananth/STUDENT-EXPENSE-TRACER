# 🎓 Student Expense Splitter - Java Mini-Project

A simple, desktop application built in **Core Java** using **Java Swing** for B.Tech / BCA / MCA lab presentations and viva demonstrations.

---

## 📌 Project Overview
**Student Expense Splitter** is a lightweight expense-sharing application designed for roommates, project teams, and student groups. It allows students to log shared expenses (such as food, cab fares, groceries, and room rent), split costs equally among all members, calculate individual net balances, and generate a debt settlement plan showing **who owes whom**.

---

## 🚀 Key Features

1. **Student Management**:
   - Add student names with validation (prevents empty and duplicate names).
   - Real-time list and student counter.

2. **Add & Split Expenses**:
   - Record expense title, amount in Rupees (Rs.), and select the payer from a dropdown.
   - Automatically splits the expense equally across all registered students using precision `BigDecimal` arithmetic.

3. **Real-time Balance Sheet & Settlements**:
   - **Net Balance Formula**: `Net Balance = Total Paid - Total Share`
   - Positive Balance (`+`): Creditor (should receive money).
   - Negative Balance (`-`): Debtor (owes money).
   - **Debt Settlement Algorithm**: Matches debtors to creditors to calculate the minimum number of direct payments needed.

4. **Expense History Table**:
   - Scrollable `JTable` displaying Transaction ID, Title, Total Amount, Payer, Participant Count, Share per Person, and Date/Time.

5. **Local File Storage (Save & Load)**:
   - Save students and expense history to a local text file (`expense_data.txt`).
   - Reload saved data anytime with a single click.

6. **Reset / Clear Data**:
   - Clear all data with safety confirmation dialog (`JOptionPane`).

---

## 🏗️ Project Architecture & OOP Concepts

| File Name | Purpose / Role | OOP Concepts Demonstrated |
|---|---|---|
| **[Main.java](file:///c:/Users/DELL/Desktop/javaProj1/Main.java)** | Application entry point; launches GUI on the Swing Event Dispatch Thread (EDT). | Modularity, Thread Safety (`SwingUtilities.invokeLater`) |
| **[Student.java](file:///c:/Users/DELL/Desktop/javaProj1/Student.java)** | Entity class representing a student, tracking `totalPaid` and `totalShare`. | Encapsulation, Data Hiding, Method Overriding (`toString`, `equals`, `hashCode`) |
| **[Expense.java](file:///c:/Users/DELL/Desktop/javaProj1/Expense.java)** | Entity class representing a single expense transaction with split calculations. | Encapsulation, Constructor Overloading, Precision Arithmetic (`BigDecimal`) |
| **[ExpenseSplitterGUI.java](file:///c:/Users/DELL/Desktop/javaProj1/ExpenseSplitterGUI.java)** | Complete Swing GUI interface, event handlers, table renderers, and settlement logic. | Inheritance (`extends JFrame`), Event-Driven Programming (`ActionListener`), File I/O (`BufferedReader`/`PrintWriter`), Collections (`ArrayList`) |

---

## 💻 How to Run the Project in VS Code

### Prerequisites:
- **Java Development Kit (JDK 8 or higher)** installed.
- **VS Code** with the **"Extension Pack for Java"** (optional but recommended).

### Method 1: Using VS Code Terminal (Quickest)
1. Open the project folder in VS Code (`File` -> `Open Folder...` -> Select `javaProj1`).
2. Open the built-in terminal (`Ctrl + \`` or `Terminal` -> `New Terminal`).
3. Compile all Java source files:
   ```bash
   javac *.java
   ```
4. Run the application:
   ```bash
   java Main
   ```

### Method 2: Using the Run Button in VS Code
1. Open [Main.java](file:///c:/Users/DELL/Desktop/javaProj1/Main.java) in the editor.
2. Click the **"Run Java"** button (play icon) at the top-right corner of the editor.

---

## 🧪 Testing & Demonstration Walkthrough

### Test Scenario 1: Basic Split (Dinner Example)
1. **Add Students**:
   - Add `Ananth`
   - Add `Rahul`
   - Add `Sai`
2. **Record Expense**:
   - Title: `Dinner`
   - Amount: `900`
   - Paid By: `Ananth`
   - Click **"+ Record & Split Expense"**
3. **Expected Results in GUI**:
   - **Expense History**: Title: `Dinner`, Amount: `900.00`, Paid By: `Ananth`, Share/Person: `300.00`.
   - **Balance Sheet**:
     - `Ananth`: Paid = `900.00`, Share = `300.00`, Net Balance = `+600.00` *(To Receive)*
     - `Rahul`: Paid = `0.00`, Share = `300.00`, Net Balance = `-300.00` *(Owes Money)*
     - `Sai`: Paid = `0.00`, Share = `300.00`, Net Balance = `-300.00` *(Owes Money)*
   - **Suggested Payments**:
     - `1. Rahul pays Rs. 300.00 to Ananth`
     - `2. Sai pays Rs. 300.00 to Ananth`

---

### Test Scenario 2: Multiple Expenses & Different Payers
1. Continuing from Scenario 1, add a second expense:
   - Title: `Cab Fare`
   - Amount: `300`
   - Paid By: `Rahul`
   - Click **"+ Record & Split Expense"**
2. **Expected Results**:
   - Total Expenses: `Rs. 1200.00`
   - Individual share for Cab = `Rs. 100.00` each. Total share per person = `Rs. 400.00`.
   - **Updated Balances**:
     - `Ananth`: Net = `+500.00` (Paid 900 - Share 400)
     - `Rahul`: Net = `-100.00` (Paid 300 - Share 400)
     - `Sai`: Net = `-400.00` (Paid 0 - Share 400)
   - **Suggested Payments**:
     - `1. Rahul pays Rs. 100.00 to Ananth`
     - `2. Sai pays Rs. 400.00 to Ananth`

---

## 🗣️ Lab Presentation & Viva Voce Q&A

### Q1: What is the main objective of this project?
> **Answer:** To provide a desktop GUI application that automates expense sharing and debt settlement among a group of students, eliminating manual calculation errors.

### Q2: Why did you use `BigDecimal` instead of `double` or `float` for money?
> **Answer:** In Java, floating-point types (`float` and `double`) suffer from binary representation errors (e.g., `0.1 + 0.2 != 0.3`). `BigDecimal` provides exact decimal precision and configurable rounding modes (`RoundingMode.HALF_UP`), which is essential for financial arithmetic.

### Q3: How does the Net Balance calculation work?
> **Answer:** 
> $$\text{Net Balance} = \text{Total Amount Paid by Student} - \text{Total Share Owed by Student}$$
> - If $\text{Net} > 0$, the student paid more than their share and is a **creditor** (to receive money).
> - If $\text{Net} < 0$, the student paid less and is a **debtor** (owes money).

### Q4: How does the Debt Settlement Algorithm work?
> **Answer:** It uses a greedy matching algorithm:
> 1. Separate students into two lists: **Debtors** (those who owe) and **Creditors** (those who receive).
> 2. Match the first debtor with the first creditor and settle the minimum of what is owed vs. what is expected ($\min(\text{debt}, \text{credit})$).
> 3. Deduct that amount from both parties and move to the next until all accounts reach zero.

### Q5: What OOP concepts did you implement?
> **Answer:**
> - **Encapsulation:** `Student` and `Expense` classes hide internal state using `private` variables and provide controlled access via getters and setters.
> - **Inheritance:** `ExpenseSplitterGUI` extends `JFrame` and custom renderers extend `DefaultTableCellRenderer`.
> - **Polymorphism / Method Overriding:** Overrode `toString()`, `equals()`, and `hashCode()` in `Student`.
> - **Abstraction:** Separated business calculation logic from the graphical presentation layer.

### Q6: Why did you use `SwingUtilities.invokeLater()` in `Main.java`?
> **Answer:** Swing is not thread-safe. `SwingUtilities.invokeLater()` places the GUI creation task on the Event Dispatch Thread (EDT), ensuring UI components are created and updated safely without concurrency issues.

### Q7: How is file storage implemented?
> **Answer:** We used standard Java I/O (`PrintWriter` and `BufferedReader`) with try-with-resources to save and load student names and expense records in a structured text file (`expense_data.txt`).

---

## 📦 Deliverables Checklist
- [x] `Main.java` - Application entry point.
- [x] `Student.java` - Student entity class with balance calculations.
- [x] `Expense.java` - Expense entity class with `BigDecimal` split calculation.
- [x] `ExpenseSplitterGUI.java` - Swing GUI with forms, tables, validations, settlement algorithm, and file I/O.
- [x] `README.md` - Complete documentation and viva guide.
