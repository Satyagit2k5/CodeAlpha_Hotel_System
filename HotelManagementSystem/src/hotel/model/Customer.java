package hotel.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Represents a hotel customer.
 * Demonstrates OOP: Encapsulation
 */
public class Customer implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Pattern EMAIL_RE = Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[a-zA-Z]{2,}$");
    private static final Pattern PHONE_RE = Pattern.compile("^[6-9]\\d{9}$");

    private final String customerId;
    private String name;
    private String email;
    private String phone;
    private String address;
    private final String idProofType;
    private final String idProofNumber;
    private final List<String> bookingIds;
    private final long registeredAt;

    public Customer(String customerId, String name, String email,
                    String phone, String address,
                    String idProofType, String idProofNumber) {
        validateName(name);
        validateEmail(email);
        validatePhone(phone);

        this.customerId    = customerId;
        this.name          = name;
        this.email         = email;
        this.phone         = phone;
        this.address       = address;
        this.idProofType   = idProofType;
        this.idProofNumber = idProofNumber;
        this.bookingIds    = new ArrayList<>();
        this.registeredAt  = System.currentTimeMillis();
    }

    // ── Validation ────────────────────────────────────────────────────────────
    private void validateName(String name) {
        if (name == null || name.trim().length() < 2)
            throw new IllegalArgumentException("Name must be at least 2 characters.");
    }
    private void validateEmail(String email) {
        if (email == null || !EMAIL_RE.matcher(email).matches())
            throw new IllegalArgumentException("Invalid email address: " + email);
    }
    private void validatePhone(String phone) {
        if (phone == null || !PHONE_RE.matcher(phone).matches())
            throw new IllegalArgumentException("Phone must be a valid 10-digit Indian mobile number.");
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────
    public String getCustomerId()    { return customerId; }
    public String getName()          { return name; }
    public String getEmail()         { return email; }
    public String getPhone()         { return phone; }
    public String getAddress()       { return address; }
    public String getIdProofType()   { return idProofType; }
    public String getIdProofNumber() { return idProofNumber; }
    public List<String> getBookingIds() { return new ArrayList<>(bookingIds); }
    public long getRegisteredAt()    { return registeredAt; }

    public void setName(String name)     { validateName(name); this.name = name; }
    public void setEmail(String email)   { validateEmail(email); this.email = email; }
    public void setPhone(String phone)   { validatePhone(phone); this.phone = phone; }
    public void setAddress(String addr)  { this.address = addr; }

    public void addBookingId(String id)    { bookingIds.add(id); }
    public void removeBookingId(String id) { bookingIds.remove(id); }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s", customerId, name, phone, email);
    }

    public String toDetailedString() {
        return String.format(
            "  ID       : %s%n  Name     : %s%n  Phone    : %s%n  Email    : %s%n" +
            "  Address  : %s%n  ID Proof : %s – %s%n  Bookings : %d",
            customerId, name, phone, email, address,
            idProofType, idProofNumber, bookingIds.size());
    }
}
