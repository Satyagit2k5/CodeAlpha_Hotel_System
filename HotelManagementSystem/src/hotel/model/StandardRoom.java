package hotel.model;

/**
 * Standard room – budget-friendly option.
 * Demonstrates OOP: Inheritance, Polymorphism
 */
public class StandardRoom extends Room {
    private static final long serialVersionUID = 1L;

    public StandardRoom(String roomNumber, int floorNumber) {
        super(roomNumber, RoomCategory.STANDARD, 2500.00, floorNumber, 2);
    }

    @Override
    protected void initializeAmenities() {
        addAmenity("Air Conditioning");
        addAmenity("Free Wi-Fi");
        addAmenity("Flat-Screen TV (32\")");
        addAmenity("Private Bathroom");
        addAmenity("Daily Housekeeping");
        addAmenity("Wardrobe");
    }

    @Override
    public String getDescription() {
        return "Comfortable standard room with all essential amenities for a pleasant stay.";
    }
}
