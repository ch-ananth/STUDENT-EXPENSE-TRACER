import javax.swing.SwingUtilities;

/**
 * Entry point for the Student Expense Splitter Application.
 * 
 * BTech Java Lab Mini-Project
 * 
 * Technologies Used:
 * - Core Java (JDK 8+)
 * - Java Swing & AWT for Graphical User Interface (GUI)
 * - Object-Oriented Programming (OOP) Principles
 * - Collections Framework (ArrayList)
 * - Precision Arithmetic (BigDecimal)
 * - Standard File I/O (BufferedReader, PrintWriter)
 */
public class Main {
    public static void main(String[] args) {
        // Launch Swing GUI on the Event Dispatch Thread (EDT) for thread safety
        SwingUtilities.invokeLater(() -> {
            ExpenseSplitterGUI gui = new ExpenseSplitterGUI();
            gui.setVisible(true);
        });
    }
}
