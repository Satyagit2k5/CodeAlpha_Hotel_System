package hotel.model;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Represents a payment transaction.
 * Demonstrates OOP: Encapsulation
 */
public class Payment implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final DateTimeFormatter DT_FMT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    public enum PaymentMethod { CASH, CREDIT_CARD, DEBIT_CARD, UPI, NET_BANKING }
    public enum PaymentStatus { PENDING, SUCCESS, FAILED, REFUNDED }

    private final String paymentId;
    private final String bookingId;
    private final double amount;
    private final PaymentMethod method;
    private PaymentStatus status;
    private final LocalDateTime transactionTime;
    private String transactionReference;
    private double refundAmount;

    public Payment(String paymentId, String bookingId,
                   double amount, PaymentMethod method) {
        this.paymentId       = paymentId;
        this.bookingId       = bookingId;
        this.amount          = amount;
        this.method          = method;
        this.status          = PaymentStatus.PENDING;
        this.transactionTime = LocalDateTime.now();
    }

    // ── Simulation ────────────────────────────────────────────────────────────
    public boolean processPayment() {
        // Simulate a 95 % success rate
        boolean success = Math.random() > 0.05;
        if (success) {
            this.status = PaymentStatus.SUCCESS;
            this.transactionReference = "TXN" + System.currentTimeMillis();
        } else {
            this.status = PaymentStatus.FAILED;
        }
        return success;
    }

    public void refund(double refundAmt) {
        if (status != PaymentStatus.SUCCESS)
            throw new IllegalStateException("Only successful payments can be refunded.");
        this.refundAmount = refundAmt;
        this.status = PaymentStatus.REFUNDED;
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getPaymentId()            { return paymentId; }
    public String getBookingId()            { return bookingId; }
    public double getAmount()               { return amount; }
    public PaymentMethod getMethod()        { return method; }
    public PaymentStatus getStatus()        { return status; }
    public LocalDateTime getTransactionTime(){ return transactionTime; }
    public String getTransactionReference() { return transactionReference; }
    public double getRefundAmount()         { return refundAmount; }

    @Override
    public String toString() {
        return String.format("%-12s | Booking %-12s | ₹%9.2f | %-12s | %-8s | %s",
                paymentId, bookingId, amount, method, status,
                transactionTime.format(DT_FMT));
    }

    public String toReceiptString() {
        String border = "─".repeat(50);
        return String.format(
            "%n%s%n  PAYMENT RECEIPT%n%s%n" +
            "  Payment ID  : %s%n  Booking ID  : %s%n" +
            "  Amount      : ₹%.2f%n  Method      : %s%n" +
            "  Status      : %s%n  Txn Ref     : %s%n" +
            "  Time        : %s%n%s",
            border, border,
            paymentId, bookingId, amount, method, status,
            transactionReference != null ? transactionReference : "N/A",
            transactionTime.format(DT_FMT), border);
    }
}
