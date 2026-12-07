import java.io.Serializable;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental implements Serializable {
    private static final long serialVersionUID = 5146017362553529713L;

    private int id;
    private Member member;
    private BoardGame game;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private double lateFee;
    private boolean returned;
    private double paymentAmount;
    private String paymentMethod;
    private String paymentStatus;

    public Rental(int id, Member member, BoardGame game) {
        this.id = id;
        this.member = member;
        this.game = game;
        this.borrowDate = LocalDate.now();
        this.dueDate = borrowDate.plusDays(7);
        this.returned = false;
        this.lateFee = 0;
        this.paymentAmount = 0;
        this.paymentMethod = "N/A";
        this.paymentStatus = "NOT REQUIRED";
    }

    public Rental(int id, Member member, BoardGame game, LocalDate borrowDate,
                  LocalDate dueDate, LocalDate returnDate, double lateFee,
                  boolean returned, double paymentAmount, String paymentMethod,
                  String paymentStatus) {
        this.id = id;
        this.member = member;
        this.game = game;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.lateFee = lateFee;
        this.returned = returned;
        this.paymentAmount = paymentAmount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
    }

    public int getId() { return id; }
    public Member getMember() { return member; }
    public BoardGame getGame() { return game; }
    public LocalDate getBorrowDate() { return borrowDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getLateFee() { return lateFee; }
    public boolean isReturned() { return returned; }
    public double getPaymentAmount() { return paymentAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public String getPaymentStatus() { return paymentStatus; }

    public double estimateLateFee() {
        if (returned) return lateFee;
        long daysLate = ChronoUnit.DAYS.between(dueDate, LocalDate.now());
        return Math.max(0, daysLate) * member.getLateFeePerDay();
    }

    public double returnGame() {
        if (returned) return lateFee;
        returnDate = LocalDate.now();
        lateFee = estimateLateFee();
        returned = true;
        game.setAvailable(true);
        return lateFee;
    }

    public void recordPayment(String method) {
        if (!returned) throw new IllegalStateException("Return the game before recording payment.");
        if (lateFee <= 0) {
            paymentAmount = 0;
            paymentMethod = "N/A";
            paymentStatus = "NOT REQUIRED";
        } else {
            paymentAmount = lateFee;
            paymentMethod = method;
            paymentStatus = "PAID";
        }
    }

    /** Supplies sensible defaults when loading records saved before payment tracking existed. */
    private void readObject(ObjectInputStream input) throws IOException, ClassNotFoundException {
        input.defaultReadObject();
        if (paymentMethod == null) paymentMethod = lateFee > 0 ? "Not recorded (legacy)" : "N/A";
        if (paymentStatus == null) paymentStatus = lateFee > 0 ? "NOT RECORDED" : "NOT REQUIRED";
    }

    public void displayInfo() {
        System.out.println("Rental ID: " + id
                + " | Member: " + member.getName() + " (" + member.getMemberType() + ")"
                + " | Game: " + game.getName()
                + " | Borrowed: " + borrowDate
                + " | Due: " + dueDate
                + " | Status: " + (returned ? "Returned" : "Borrowed"));
        if (returned) {
            System.out.println("   Returned: " + returnDate + " | Late fee: Tk " + String.format("%.2f", lateFee)
                    + " | Payment: " + paymentStatus + " | Method: " + paymentMethod
                    + " | Amount: Tk " + String.format("%.2f", paymentAmount));
        }
    }
}
