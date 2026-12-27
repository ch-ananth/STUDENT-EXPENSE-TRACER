import java.math.BigDecimal;

/**
 * Represents a student participating in group expenses.
 * Demonstrates OOP concepts: Encapsulation, Data Hiding, and clean methods.
 */
public class Student {
    private String name;
    private BigDecimal totalPaid;
    private BigDecimal totalShare;

    /**
     * Constructor to initialize a student with a given name.
     * Initial balances are set to zero.
     *
     * @param name The student's name
     */
    public Student(String name) {
        this.name = name.trim();
        this.totalPaid = BigDecimal.ZERO;
        this.totalShare = BigDecimal.ZERO;
    }

    // --- Getters and Setters ---

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name.trim();
    }

    public BigDecimal getTotalPaid() {
        return totalPaid;
    }

    public void setTotalPaid(BigDecimal totalPaid) {
        this.totalPaid = totalPaid;
    }

    public BigDecimal getTotalShare() {
        return totalShare;
    }

    public void setTotalShare(BigDecimal totalShare) {
        this.totalShare = totalShare;
    }

    // --- Helper Business Methods ---

    /**
     * Adds an amount to the total money this student has paid.
     *
     * @param amount Amount paid for an expense
     */
    public void addPaid(BigDecimal amount) {
        if (amount != null) {
            this.totalPaid = this.totalPaid.add(amount);
        }
    }

    /**
     * Adds an amount to this student's share of expenses.
     *
     * @param amount Individual share for an expense
     */
    public void addShare(BigDecimal amount) {
        if (amount != null) {
            this.totalShare = this.totalShare.add(amount);
        }
    }

    /**
     * Resets paid and share balances to zero (useful when recalculating).
     */
    public void resetBalances() {
        this.totalPaid = BigDecimal.ZERO;
        this.totalShare = BigDecimal.ZERO;
    }

    /**
     * Calculates the net balance of the student.
     * Formula: Net Balance = Total Paid - Total Share
     * 
     * Positive value (> 0): Student is owed money (Creditor / To Receive)
     * Negative value (< 0): Student owes money (Debtor / To Pay)
     * Zero (== 0): Student is fully settled
     *
     * @return Net balance as BigDecimal
     */
    public BigDecimal getNetBalance() {
        return this.totalPaid.subtract(this.totalShare);
    }

    @Override
    public String toString() {
        return name; // Useful for JComboBox and JList display
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Student student = (Student) obj;
        return name.equalsIgnoreCase(student.name);
    }

    @Override
    public int hashCode() {
        return name.toLowerCase().hashCode();
    }
}
