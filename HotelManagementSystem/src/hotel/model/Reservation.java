package hotel.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Represents a hotel reservation.
 */
public class Reservation implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    public enum ReservationStatus { CONFIRMED, CANCELLED, CHECKED_IN, CHECKED_OUT }

    private final String bookingId;
    private final String customerId;
    private final String roomNumber;
    private final LocalDate checkInDate;
    private final LocalDate checkOutDate;
    private final double totalAmount;
    private ReservationStatus status;
    private final long createdAt;
    private String cancellationReason;
    private final int numberOfGuests;

    public Reservation(String bookingId, String customerId, String roomNumber,
                       LocalDate checkInDate, LocalDate checkOutDate,
                       double pricePerNight, int numberOfGuests) {
        if (!checkOutDate.isAfter(checkInDate))
            throw new IllegalArgumentException("Check-out must be after check-in.");
        if (checkInDate.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Check-in date cannot be in the past.");

        this.bookingId      = bookingId;
        this.customerId     = customerId;
        this.roomNumber     = roomNumber;
        this.checkInDate    = checkInDate;
        this.checkOutDate   = checkOutDate;
        this.numberOfGuests = numberOfGuests;
        long nights         = ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        this.totalAmount    = nights * pricePerNight;
        this.status         = ReservationStatus.CONFIRMED;
        this.createdAt      = System.currentTimeMillis();
    }

    // ── Getters ───────────────────────────────────────────────────────────────
    public String getBookingId()         { return bookingId; }
    public String getCustomerId()        { return customerId; }
    public String getRoomNumber()        { return roomNumber; }
    public LocalDate getCheckInDate()    { return checkInDate; }
    public LocalDate getCheckOutDate()   { return checkOutDate; }
    public double getTotalAmount()       { return totalAmount; }
    public ReservationStatus getStatus() { return status; }
    public long getCreatedAt()           { return createdAt; }
    public int getNumberOfGuests()       { return numberOfGuests; }
    public String getCancellationReason(){ return cancellationReason; }

    public long getNumberOfNights() {
        return ChronoUnit.DAYS.between(checkInDate, checkOutDate);
    }

    // ── Status transitions ────────────────────────────────────────────────────
    public void confirm()    { this.status = ReservationStatus.CONFIRMED; }
    public void checkIn()    { this.status = ReservationStatus.CHECKED_IN; }
    public void checkOut()   { this.status = ReservationStatus.CHECKED_OUT; }
    public void cancel(String reason) {
        this.status = ReservationStatus.CANCELLED;
        this.cancellationReason = reason;
    }

    @Override
    public String toString() {
        return String.format("%-12s | Room %-4s | %s → %s | ₹%9.2f | %s",
                bookingId, roomNumber,
                checkInDate.format(DATE_FMT), checkOutDate.format(DATE_FMT),
                totalAmount, status);
    }

    public String toReceiptString() {
        String border = "═".repeat(52);
        return String.format(
            "╔%s╗%n" +
            "║%s║%n" +
            "║         BOOKING CONFIRMATION RECEIPT          ║%n" +
            "║%s║%n" +
            "║  Booking ID  : %-34s║%n" +
            "║  Room No.    : %-34s║%n" +
            "║  Customer ID : %-34s║%n" +
            "║  Guests      : %-34s║%n" +
            "║  Check-In    : %-34s║%n" +
            "║  Check-Out   : %-34s║%n" +
            "║  Nights      : %-34s║%n" +
            "║  Total Amt   : ₹%-33.2f║%n" +
            "║  Status      : %-34s║%n" +
            "╚%s╝",
            border,
            "                  GRAND HORIZON HOTEL                ",
            border,
            bookingId, roomNumber, customerId, numberOfGuests,
            checkInDate.format(DATE_FMT), checkOutDate.format(DATE_FMT),
            getNumberOfNights() + " night(s)", totalAmount, status,
            border);
    }
}
