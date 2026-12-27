import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/**
 * Main GUI Window for the Student Expense Splitter Application.
 * Built with Java Swing using standard components and a clean light theme.
 * 
 * Demonstrates:
 * - GUI Layout Management (BorderLayout, GridBagLayout, BoxLayout)
 * - Event Handling (ActionListeners)
 * - Data Structures (ArrayList)
 * - Precision Arithmetic (BigDecimal)
 * - Basic File I/O (BufferedReader, PrintWriter)
 */
public class ExpenseSplitterGUI extends JFrame {

    // --- In-Memory Data Storage ---
    private final ArrayList<Student> students = new ArrayList<>();
    private final ArrayList<Expense> expenses = new ArrayList<>();

    // --- UI Components: Form Inputs ---
    private JTextField tfStudentName;
    private JTextField tfExpenseTitle;
    private JTextField tfExpenseAmount;
    private JComboBox<Student> cbPayer;

    // --- UI Components: Lists & Tables ---
    private DefaultListModel<String> studentListModel;
    private JList<String> listStudents;
    private DefaultTableModel expenseTableModel;
    private JTable tableExpenses;
    private DefaultTableModel balanceTableModel;
    private JTable tableBalances;
    private JTextArea taSettlements;

    // --- UI Components: Status Labels ---
    private JLabel lblTotalExpenseSummary;
    private JLabel lblStudentCountSummary;

    // --- Color Palette (Modern Light Theme with Blue Accents) ---
    private static final Color PRIMARY_BLUE = new Color(25, 118, 210);      // #1976D2
    private static final Color PRIMARY_DARK = new Color(13, 71, 161);       // #0D47A1
    private static final Color BG_COLOR = new Color(244, 247, 252);         // Light cool gray
    private static final Color CARD_BG = Color.WHITE;
    private static final Color BORDER_COLOR = new Color(220, 228, 236);
    private static final Color TEXT_MAIN = new Color(33, 37, 41);
    private static final Color SUCCESS_GREEN = new Color(46, 125, 50);      // #2E7D32
    private static final Color DANGER_RED = new Color(198, 40, 40);         // #C62828

    // --- Fonts ---
    private static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    private static final Font FONT_HEADER = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FONT_REGULAR = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    // --- File Storage Location ---
    private static final String DATA_FILE = "expense_data.txt";

    /**
     * Constructor: Initializes and displays the GUI.
     */
    public ExpenseSplitterGUI() {
        super("Student Expense Splitter - Lab Project");
        initializeLookAndFeel();
        initializeUI();
        recalculateAll();
    }

    /**
     * Sets native system look and feel for crisp rendering.
     */
    private void initializeLookAndFeel() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Fallback to default Swing Look & Feel
        }
    }

    /**
     * Constructs the main UI layout and subpanels.
     */
    private void initializeUI() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 750);
        setMinimumSize(new Dimension(950, 650));
        setLocationRelativeTo(null); // Center on screen

        JPanel mainContainer = new JPanel(new BorderLayout(12, 12));
        mainContainer.setBackground(BG_COLOR);
        mainContainer.setBorder(new EmptyBorder(14, 14, 14, 14));

        // 1. Top Header Banner
        mainContainer.add(createHeaderPanel(), BorderLayout.NORTH);

        // 2. Main Content (Left: Input Forms | Right: History & Balances)
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        splitPane.setDividerLocation(360);
        splitPane.setContinuousLayout(true);
        splitPane.setBorder(null);
        splitPane.setBackground(BG_COLOR);

        splitPane.setLeftComponent(createLeftPanel());
        splitPane.setRightComponent(createRightPanel());

        mainContainer.add(splitPane, BorderLayout.CENTER);

        setContentPane(mainContainer);
    }

    /**
     * Creates the top header banner with application title and summary badges.
     */
    private JPanel createHeaderPanel() {
        JPanel header = new JPanel(new BorderLayout(10, 10));
        header.setBackground(PRIMARY_BLUE);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        // Title and Subtitle
        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 3));
        titlePanel.setOpaque(false);

        JLabel lblTitle = new JLabel("🎓 Student Expense Splitter");
        lblTitle.setFont(FONT_TITLE);
        lblTitle.setForeground(Color.WHITE);

        JLabel lblSubtitle = new JLabel("Easily split room, project & trip expenses equally among students");
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSubtitle.setForeground(new Color(227, 242, 253));

        titlePanel.add(lblTitle);
        titlePanel.add(lblSubtitle);

        // Stats Summary Badges on Right
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        statsPanel.setOpaque(false);

        lblStudentCountSummary = new JLabel("👥 Students: 0");
        lblStudentCountSummary.setFont(FONT_BOLD);
        lblStudentCountSummary.setForeground(Color.WHITE);

        lblTotalExpenseSummary = new JLabel("💰 Total: Rs. 0.00");
        lblTotalExpenseSummary.setFont(FONT_BOLD);
        lblTotalExpenseSummary.setForeground(new Color(255, 235, 59));

        statsPanel.add(lblStudentCountSummary);
        statsPanel.add(lblTotalExpenseSummary);

        header.add(titlePanel, BorderLayout.WEST);
        header.add(statsPanel, BorderLayout.EAST);

        return header;
    }

    /**
     * Creates the left control panel containing Student Entry, Expense Form, and Actions.
     */
    private JPanel createLeftPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(BG_COLOR);

        // Card 1: Student Management
        panel.add(createStudentManagementCard());
        panel.add(Box.createVerticalStrut(10));

        // Card 2: Expense Form
        panel.add(createExpenseEntryCard());
        panel.add(Box.createVerticalStrut(10));

        // Card 3: Action Buttons (Calculate, Save, Load, Clear)
        panel.add(createActionButtonsCard());

        return panel;
    }

    /**
     * Card 1: Section for adding student names and viewing active students.
     */
    private JPanel createStudentManagementCard() {
        JPanel card = createCardPanel("1. Student Management");
        card.setLayout(new BorderLayout(8, 8));

        // Input row
        JPanel inputRow = new JPanel(new BorderLayout(6, 6));
        inputRow.setOpaque(false);

        tfStudentName = new JTextField();
        tfStudentName.setFont(FONT_REGULAR);
        tfStudentName.setToolTipText("Enter student full name");

        JButton btnAddStudent = createStyledButton("Add Student", PRIMARY_BLUE);
        btnAddStudent.addActionListener(e -> handleAddStudent());

        // Press Enter in text field to submit
        tfStudentName.addActionListener(e -> handleAddStudent());

        inputRow.add(new JLabel("Name:"), BorderLayout.WEST);
        inputRow.add(tfStudentName, BorderLayout.CENTER);
        inputRow.add(btnAddStudent, BorderLayout.EAST);

        // Students list display
        studentListModel = new DefaultListModel<>();
        listStudents = new JList<>(studentListModel);
        listStudents.setFont(FONT_REGULAR);
        listStudents.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollList = new JScrollPane(listStudents);
        scrollList.setPreferredSize(new Dimension(100, 75));

        card.add(inputRow, BorderLayout.NORTH);
        card.add(scrollList, BorderLayout.CENTER);

        return card;
    }

    /**
     * Card 2: Section for entering a new expense.
     */
    private JPanel createExpenseEntryCard() {
        JPanel card = createCardPanel("2. Add New Expense");
        card.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        card.add(new JLabel("Expense Title:"), gbc);

        gbc.gridy = 1;
        tfExpenseTitle = new JTextField();
        tfExpenseTitle.setFont(FONT_REGULAR);
        card.add(tfExpenseTitle, gbc);

        // Amount
        gbc.gridy = 2;
        card.add(new JLabel("Total Amount (Rs.):"), gbc);

        gbc.gridy = 3;
        tfExpenseAmount = new JTextField();
        tfExpenseAmount.setFont(FONT_REGULAR);
        card.add(tfExpenseAmount, gbc);

        // Payer Dropdown
        gbc.gridy = 4;
        card.add(new JLabel("Paid By:"), gbc);

        gbc.gridy = 5;
        cbPayer = new JComboBox<>();
        cbPayer.setFont(FONT_REGULAR);
        card.add(cbPayer, gbc);

        // Add Expense Button
        gbc.gridy = 6;
        gbc.insets = new Insets(10, 4, 4, 4);
        JButton btnAddExpense = createStyledButton("+ Record & Split Expense", SUCCESS_GREEN);
        btnAddExpense.addActionListener(e -> handleAddExpense());
        card.add(btnAddExpense, gbc);

        return card;
    }

    /**
     * Card 3: Action buttons (Calculate, Save, Load, Clear).
     */
    private JPanel createActionButtonsCard() {
        JPanel card = createCardPanel("3. Operations & Storage");
        card.setLayout(new GridLayout(2, 2, 8, 8));

        JButton btnCalculate = createStyledButton("⚡ Recalculate", PRIMARY_BLUE);
        btnCalculate.addActionListener(e -> {
            recalculateAll();
            JOptionPane.showMessageDialog(this, "Balances updated successfully!", "Calculation", JOptionPane.INFORMATION_MESSAGE);
        });

        JButton btnSave = createStyledButton("💾 Save Data", new Color(69, 90, 100));
        btnSave.addActionListener(e -> handleSaveData());

        JButton btnLoad = createStyledButton("📂 Load Data", new Color(69, 90, 100));
        btnLoad.addActionListener(e -> handleLoadData());

        JButton btnClear = createStyledButton("🗑️ Clear All", DANGER_RED);
        btnClear.addActionListener(e -> handleClearData());

        card.add(btnCalculate);
        card.add(btnClear);
        card.add(btnSave);
        card.add(btnLoad);

        return card;
    }

    /**
     * Creates the right display panel with Expense History and Balance & Settlement Summary.
     */
    private JPanel createRightPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 12));
        panel.setBackground(BG_COLOR);

        // Section 1: Expense History Table
        panel.add(createExpenseHistoryCard());

        // Section 2: Balances & Settlement Plan
        panel.add(createBalanceSummaryCard());

        return panel;
    }

    /**
     * Creates Card displaying the JTable of all recorded expenses.
     */
    private JPanel createExpenseHistoryCard() {
        JPanel card = createCardPanel("Expense History (Recorded Transactions)");
        card.setLayout(new BorderLayout(6, 6));

        String[] columnNames = {"#", "Title", "Amount (Rs.)", "Paid By", "Split Count", "Share / Person (Rs.)", "Date & Time"};
        expenseTableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Table cells are read-only
            }
        };

        tableExpenses = new JTable(expenseTableModel);
        styleTable(tableExpenses);

        // Adjust column widths
        tableExpenses.getColumnModel().getColumn(0).setPreferredWidth(35);
        tableExpenses.getColumnModel().getColumn(1).setPreferredWidth(140);
        tableExpenses.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableExpenses.getColumnModel().getColumn(3).setPreferredWidth(100);
        tableExpenses.getColumnModel().getColumn(4).setPreferredWidth(75);
        tableExpenses.getColumnModel().getColumn(5).setPreferredWidth(120);
        tableExpenses.getColumnModel().getColumn(6).setPreferredWidth(130);

        JScrollPane scrollPane = new JScrollPane(tableExpenses);
        scrollPane.getViewport().setBackground(Color.WHITE);
        card.add(scrollPane, BorderLayout.CENTER);

        return card;
    }

    /**
     * Creates Card displaying individual net balances and recommended settlement transactions.
     */
    private JPanel createBalanceSummaryCard() {
        JPanel card = createCardPanel("Balance Calculations & Settlement Plan");
        card.setLayout(new GridLayout(1, 2, 10, 0));

        // Left Sub-Panel: Balances Table
        JPanel tableSubPanel = new JPanel(new BorderLayout(4, 4));
        tableSubPanel.setOpaque(false);
        tableSubPanel.add(new JLabel("Individual Balance Sheet:"), BorderLayout.NORTH);

        String[] balanceColumns = {"Student", "Paid (Rs.)", "Share (Rs.)", "Net Balance (Rs.)", "Status"};
        balanceTableModel = new DefaultTableModel(balanceColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tableBalances = new JTable(balanceTableModel);
        styleTable(tableBalances);

        // Custom renderer for Net Balance column to highlight positive/negative
        tableBalances.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (value != null) {
                    String str = value.toString();
                    if (str.startsWith("+")) {
                        c.setForeground(SUCCESS_GREEN);
                        setFont(FONT_BOLD);
                    } else if (str.startsWith("-")) {
                        c.setForeground(DANGER_RED);
                        setFont(FONT_BOLD);
                    } else {
                        c.setForeground(TEXT_MAIN);
                        setFont(FONT_REGULAR);
                    }
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                return c;
            }
        });

        JScrollPane scrollBalances = new JScrollPane(tableBalances);
        scrollBalances.getViewport().setBackground(Color.WHITE);
        tableSubPanel.add(scrollBalances, BorderLayout.CENTER);

        // Right Sub-Panel: Settlement Instructions
        JPanel settlementSubPanel = new JPanel(new BorderLayout(4, 4));
        settlementSubPanel.setOpaque(false);
        settlementSubPanel.add(new JLabel("Suggested Payments (Who pays Whom):"), BorderLayout.NORTH);

        taSettlements = new JTextArea();
        taSettlements.setEditable(false);
        taSettlements.setFont(new Font("Consolas", Font.PLAIN, 12));
        taSettlements.setMargin(new Insets(8, 8, 8, 8));
        taSettlements.setBackground(new Color(250, 252, 255));
        taSettlements.setBorder(new LineBorder(BORDER_COLOR));

        JScrollPane scrollSettlements = new JScrollPane(taSettlements);
        settlementSubPanel.add(scrollSettlements, BorderLayout.CENTER);

        card.add(tableSubPanel);
        card.add(settlementSubPanel);

        return card;
    }

    // =========================================================================
    // --- BUSINESS LOGIC & EVENT HANDLERS ---
    // =========================================================================

    /**
     * Handles adding a new student to the system.
     * Validates against empty input and duplicates.
     */
    private void handleAddStudent() {
        String name = tfStudentName.getText().trim();

        // 1. Validation: Empty Check
        if (name.isEmpty()) {
            showError("Please enter a student name.");
            tfStudentName.requestFocus();
            return;
        }

        // 2. Validation: Duplicate Check (Case-insensitive)
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                showError("A student named '" + name + "' already exists!");
                tfStudentName.requestFocus();
                return;
            }
        }

        // Add to data model
        Student newStudent = new Student(name);
        students.add(newStudent);
        studentListModel.addElement(newStudent.getName());
        cbPayer.addItem(newStudent);

        tfStudentName.setText("");
        tfStudentName.requestFocus();

        recalculateAll();
    }

    /**
     * Handles recording a new expense.
     * Validates title, amount, payer selection, and student count.
     */
    private void handleAddExpense() {
        // 1. Validation: At least one student must exist
        if (students.isEmpty()) {
            showError("Please add at least one student before recording an expense!");
            return;
        }

        String title = tfExpenseTitle.getText().trim();
        String amountText = tfExpenseAmount.getText().trim();
        Student payer = (Student) cbPayer.getSelectedItem();

        // 2. Validation: Title
        if (title.isEmpty()) {
            showError("Please enter an expense title (e.g., Dinner, Groceries).");
            tfExpenseTitle.requestFocus();
            return;
        }

        // 3. Validation: Amount (Must be valid positive number)
        BigDecimal amount;
        try {
            amount = new BigDecimal(amountText);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                showError("Expense amount must be greater than zero (Rs. > 0.00).");
                tfExpenseAmount.requestFocus();
                return;
            }
        } catch (NumberFormatException ex) {
            showError("Invalid amount format! Please enter a valid numerical value (e.g., 900 or 900.50).");
            tfExpenseAmount.requestFocus();
            return;
        }

        // 4. Validation: Payer
        if (payer == null) {
            showError("Please select the student who paid the expense.");
            return;
        }

        // Create Expense and record it
        Expense expense = new Expense(title, amount, payer, students.size());
        expenses.add(expense);

        // Reset input fields
        tfExpenseTitle.setText("");
        tfExpenseAmount.setText("");
        tfExpenseTitle.requestFocus();

        // Refresh calculations and UI tables
        recalculateAll();
        JOptionPane.showMessageDialog(this, "Expense recorded successfully!\nEach student's share: Rs. " + expense.getIndividualShare(),
                "Expense Added", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Core Algorithm:
     * 1. Recalculates total paid, total share, and net balance for each student.
     * 2. Refreshes Tables.
     * 3. Calculates minimum debt settlements (Greedy Debt Matching).
     */
    private void recalculateAll() {
        // Step 1: Reset all student balances
        for (Student s : students) {
            s.resetBalances();
        }

        BigDecimal grandTotal = BigDecimal.ZERO;

        // Step 2: Accumulate paid amounts and shares across all recorded expenses
        for (Expense exp : expenses) {
            grandTotal = grandTotal.add(exp.getTotalAmount());
            exp.getPayer().addPaid(exp.getTotalAmount());

            BigDecimal share = exp.getIndividualShare();
            for (Student s : students) {
                s.addShare(share);
            }
        }

        // Update Header Badges
        lblStudentCountSummary.setText("👥 Students: " + students.size());
        lblTotalExpenseSummary.setText(String.format("💰 Total: Rs. %.2f", grandTotal));

        // Refresh Expense History Table
        refreshExpenseTable();

        // Refresh Balance Table
        refreshBalanceTable();

        // Compute and display simplified settlement instructions
        computeAndDisplaySettlements();
    }

    /**
     * Refreshes the Expense History JTable.
     */
    private void refreshExpenseTable() {
        expenseTableModel.setRowCount(0);
        int index = 1;
        for (Expense e : expenses) {
            expenseTableModel.addRow(new Object[]{
                    index++,
                    e.getTitle(),
                    String.format("%.2f", e.getTotalAmount()),
                    e.getPayer().getName(),
                    e.getParticipantCount(),
                    String.format("%.2f", e.getIndividualShare()),
                    e.getTimestamp()
            });
        }
    }

    /**
     * Refreshes the Individual Balance JTable.
     */
    private void refreshBalanceTable() {
        balanceTableModel.setRowCount(0);
        for (Student s : students) {
            BigDecimal net = s.getNetBalance();
            String netStr;
            String status;

            if (net.compareTo(BigDecimal.ZERO) > 0) {
                netStr = String.format("+%.2f", net);
                status = "To Receive (Creditor)";
            } else if (net.compareTo(BigDecimal.ZERO) < 0) {
                netStr = String.format("%.2f", net);
                status = "Owes Money (Debtor)";
            } else {
                netStr = "0.00";
                status = "Settled";
            }

            balanceTableModel.addRow(new Object[]{
                    s.getName(),
                    String.format("%.2f", s.getTotalPaid()),
                    String.format("%.2f", s.getTotalShare()),
                    netStr,
                    status
            });
        }
    }

    /**
     * Greedy Debt Settlement Algorithm.
     * Matches debtors (net < 0) with creditors (net > 0) to produce clear settlement instructions.
     */
    private void computeAndDisplaySettlements() {
        if (students.isEmpty()) {
            taSettlements.setText("No students added yet.\nAdd students to start tracking expenses.");
            return;
        }

        if (expenses.isEmpty()) {
            taSettlements.setText("No expenses recorded yet.\nEnter expenses to see the settlement plan.");
            return;
        }

        // Temporary tracking classes for settlement matching
        class Debtor {
            String name;
            BigDecimal amountOwed;
            Debtor(String name, BigDecimal amount) { this.name = name; this.amountOwed = amount; }
        }

        class Creditor {
            String name;
            BigDecimal amountToReceive;
            Creditor(String name, BigDecimal amount) { this.name = name; this.amountToReceive = amount; }
        }

        List<Debtor> debtors = new ArrayList<>();
        List<Creditor> creditors = new ArrayList<>();

        for (Student s : students) {
            BigDecimal net = s.getNetBalance().setScale(2, RoundingMode.HALF_UP);
            if (net.compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new Creditor(s.getName(), net));
            } else if (net.compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new Debtor(s.getName(), net.abs()));
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("========================================\n");
        sb.append("         SETTLEMENT SUMMARY             \n");
        sb.append("========================================\n\n");

        int step = 1;
        int dIdx = 0, cIdx = 0;

        while (dIdx < debtors.size() && cIdx < creditors.size()) {
            Debtor d = debtors.get(dIdx);
            Creditor c = creditors.get(cIdx);

            BigDecimal payment = d.amountOwed.min(c.amountToReceive);

            sb.append(String.format("%d. %s pays Rs. %.2f to %s\n", step++, d.name, payment, c.name));

            d.amountOwed = d.amountOwed.subtract(payment);
            c.amountToReceive = c.amountToReceive.subtract(payment);

            if (d.amountOwed.compareTo(BigDecimal.ZERO) == 0) dIdx++;
            if (c.amountToReceive.compareTo(BigDecimal.ZERO) == 0) cIdx++;
        }

        if (step == 1) {
            sb.append("✅ All accounts are fully settled!\nNo pending balances among students.\n");
        } else {
            sb.append("\n----------------------------------------\n");
            sb.append("Total settlement transactions: ").append(step - 1).append("\n");
        }

        taSettlements.setText(sb.toString());
        taSettlements.setCaretPosition(0);
    }

    /**
     * Clears all in-memory data after user confirmation.
     */
    private void handleClearData() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to reset all students and expense data?\nThis action cannot be undone.",
                "Confirm Clear All",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            students.clear();
            expenses.clear();
            studentListModel.clear();
            cbPayer.removeAllItems();
            tfStudentName.setText("");
            tfExpenseTitle.setText("");
            tfExpenseAmount.setText("");

            recalculateAll();
            JOptionPane.showMessageDialog(this, "All data has been cleared.", "Reset Complete", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    /**
     * Saves current students and expenses to a local text file using simple File I/O.
     */
    private void handleSaveData() {
        if (students.isEmpty() && expenses.isEmpty()) {
            showError("No data available to save.");
            return;
        }

        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {
            // Write Students section
            writer.println("[STUDENTS]");
            for (Student s : students) {
                writer.println(s.getName());
            }

            // Write Expenses section
            writer.println("[EXPENSES]");
            for (Expense e : expenses) {
                writer.println(e.toDataString());
            }

            JOptionPane.showMessageDialog(this, "Data saved successfully to " + DATA_FILE, "Save Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException ex) {
            showError("Failed to save data: " + ex.getMessage());
        }
    }

    /**
     * Loads students and expenses from the local text file.
     */
    private void handleLoadData() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            showError("No saved data file (" + DATA_FILE + ") found!");
            return;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            students.clear();
            expenses.clear();
            studentListModel.clear();
            cbPayer.removeAllItems();

            String line;
            String section = "";

            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (line.equals("[STUDENTS]") || line.equals("[EXPENSES]")) {
                    section = line;
                    continue;
                }

                if (section.equals("[STUDENTS]")) {
                    Student s = new Student(line);
                    students.add(s);
                    studentListModel.addElement(s.getName());
                    cbPayer.addItem(s);
                } else if (section.equals("[EXPENSES]")) {
                    // Format: title|amount|payerName|participantCount|timestamp
                    String[] parts = line.split("\\|");
                    if (parts.length >= 5) {
                        String title = parts[0];
                        BigDecimal amount = new BigDecimal(parts[1]);
                        String payerName = parts[2];
                        int count = Integer.parseInt(parts[3]);
                        String timestamp = parts[4];

                        Student payer = findStudentByName(payerName);
                        if (payer != null) {
                            Expense e = new Expense(title, amount, payer, count, timestamp);
                            expenses.add(e);
                        }
                    }
                }
            }

            recalculateAll();
            JOptionPane.showMessageDialog(this, "Data loaded successfully from " + DATA_FILE, "Load Successful", JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            showError("Error loading data file: " + ex.getMessage());
        }
    }

    private Student findStudentByName(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }

    // =========================================================================
    // --- UI STYLING & HELPER METHODS ---
    // =========================================================================

    /**
     * Helper to create styled card containers with rounded borders.
     */
    private JPanel createCardPanel(String title) {
        JPanel card = new JPanel();
        card.setBackground(CARD_BG);
        TitledBorder border = BorderFactory.createTitledBorder(
                new LineBorder(BORDER_COLOR, 1, true),
                " " + title + " ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                FONT_HEADER,
                PRIMARY_DARK
        );
        card.setBorder(BorderFactory.createCompoundBorder(border, new EmptyBorder(8, 8, 8, 8)));
        return card;
    }

    /**
     * Helper to create attractive styled buttons.
     */
    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Applies standard styling to JTables for clean presentation.
     */
    private void styleTable(JTable table) {
        table.setFont(FONT_REGULAR);
        table.setRowHeight(26);
        table.setGridColor(BORDER_COLOR);
        table.setShowGrid(true);
        table.setSelectionBackground(new Color(227, 242, 253));
        table.setSelectionForeground(TEXT_MAIN);

        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(238, 242, 246));
        header.setForeground(TEXT_MAIN);
        header.setReorderingAllowed(false);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }
}
