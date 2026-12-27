import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents an individual expense record paid by a student and split among all students.
 * Demonstrates OOP concepts: Encapsulation, Precision monetary arithmetic with BigDecimal.
 */
public class Expense {
    private String title;
    private BigDecimal totalAmount;
    private Student payer;
    private int participantCount;
    private BigDecimal individualShare;
    private String timestamp;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd-MMM-yyyy HH:mm");

    /**
     * Constructor to create an expense.
     * Calculates the individual share per student automatically with 2-decimal scale.
     *
     * @param title            Short title/description of expense (e.g., "Dinner")
     * @param totalAmount      Total cost of the expense
     * @param payer            Student who paid the bill upfront
     * @param participantCount Total number of students sharing this expense
     */
    public Expense(String title, BigDecimal totalAmount, Student payer, int participantCount) {
        this(title, totalAmount, payer, participantCount, LocalDateTime.now().format(FORMATTER));
    }

    /**
     * Overloaded constructor allowing explicit timestamp (useful when loading from saved files).
     */
    public Expense(String title, BigDecimal totalAmount, Student payer, int participantCount, String timestamp) {
        this.title = title.trim();
        this.totalAmount = totalAmount.setScale(2, RoundingMode.HALF_UP);
        this.payer = payer;
        this.participantCount = participantCount;
        this.timestamp = timestamp;

        if (participantCount > 0) {
            this.individualShare = this.totalAmount.divide(
                BigDecimal.valueOf(participantCount), 2, RoundingMode.HALF_UP
            );
        } else {
            this.individualShare = BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
    }

    // --- Getters ---

    public String getTitle() {
        return title;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public Student getPayer() {
        return payer;
    }

    public int getParticipantCount() {
        return participantCount;
    }

    public BigDecimal getIndividualShare() {
        return individualShare;
    }

    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Formats the expense for CSV/Text file storage.
     * Format: title|amount|payerName|participantCount|timestamp
     */
    public String toDataString() {
        return title + "|" + totalAmount + "|" + payer.getName() + "|" + participantCount + "|" + timestamp;
    }

    @Override
    public String toString() {
        return title + " - Rs. " + totalAmount + " (Paid by " + payer.getName() + ", Share: Rs. " + individualShare + ")";
    }
}
