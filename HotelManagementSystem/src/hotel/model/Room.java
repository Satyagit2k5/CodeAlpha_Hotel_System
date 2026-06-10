package hotel.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Abstract base class for all room types.
 * Demonstrates OOP: Abstraction, Encapsulation
 */
public abstract class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    public enum RoomCategory { STANDARD, DELUXE, SUITE }
    public enum RoomStatus { AVAILABLE, BOOKED, MAINTENANCE }

    private final String roomNumber;
    private final RoomCategory category;
    private double pricePerNight;
    private RoomStatus status;
    private final int floorNumber;
    private final int maxOccupancy;
    private final List<String> amenities;

    public Room(String roomNumber, RoomCategory category, double pricePerNight,
                int floorNumber, int maxOccupancy) {
        this.roomNumber    = roomNumber;
        this.category      = category;
        this.pricePerNight = pricePerNight;
        this.status        = RoomStatus.AVAILABLE;
        this.floorNumber   = floorNumber;
        this.maxOccupancy  = maxOccupancy;
        this.amenities     = new ArrayList<>();
        initializeAmenities();
    }

    /** Each subclass defines its own amenities */
    protected abstract void initializeAmenities();

    /** Polymorphic description */
    public abstract String getDescription();

    // ── Getters ──────────────────────────────────────────────────────────────
    public String getRoomNumber()      { return roomNumber; }
    public RoomCategory getCategory()  { return category; }
    public double getPricePerNight()   { return pricePerNight; }
    public RoomStatus getStatus()      { return status; }
    public int getFloorNumber()        { return floorNumber; }
    public int getMaxOccupancy()       { return maxOccupancy; }
    public List<String> getAmenities() { return new ArrayList<>(amenities); }
    public boolean isAvailable()       { return status == RoomStatus.AVAILABLE; }

    // ── Setters ──────────────────────────────────────────────────────────────
    public void setPricePerNight(double price) {
        if (price <= 0) throw new IllegalArgumentException("Price must be positive.");
        this.pricePerNight = price;
    }
    public void setStatus(RoomStatus status) { this.status = status; }
    protected void addAmenity(String amenity) { amenities.add(amenity); }

    @Override
    public String toString() {
        return String.format("Room %-4s | %-8s | Floor %d | ₹%8.2f/night | %-12s | Occupancy: %d",
                roomNumber, category, floorNumber, pricePerNight, status, maxOccupancy);
    }

    public String toDetailedString() {
        StringBuilder sb = new StringBuilder();
        sb.append("╔══════════════════════════════════════════════╗\n");
        sb.append(String.format("║  Room %-6s  [%-8s]  Floor %d              ║\n",
                roomNumber, category, floorNumber));
        sb.append("╠══════════════════════════════════════════════╣\n");
        sb.append(String.format("║  Price     : ₹%.2f / night%n", pricePerNight));
        sb.append(String.format("║  Status    : %s%n", status));
        sb.append(String.format("║  Occupancy : Up to %d guests%n", maxOccupancy));
        sb.append("║  Description: " + getDescription() + "\n");
        sb.append("║  Amenities :\n");
        amenities.forEach(a -> sb.append("║    ✔ ").append(a).append("\n"));
        sb.append("╚══════════════════════════════════════════════╝");
        return sb.toString();
    }
}
