package hotel.model;

/**
 * Deluxe room – enhanced comfort with premium amenities.
 */
public class DeluxeRoom extends Room {
    private static final long serialVersionUID = 1L;
    private boolean hasBalcony;

    public DeluxeRoom(String roomNumber, int floorNumber, boolean hasBalcony) {
        super(roomNumber, RoomCategory.DELUXE, 5500.00, floorNumber, 3);
        this.hasBalcony = hasBalcony;
    }

    @Override
    protected void initializeAmenities() {
        addAmenity("Air Conditioning");
        addAmenity("High-Speed Wi-Fi");
        addAmenity("Flat-Screen TV (50\")");
        addAmenity("King-Size Bed");
        addAmenity("Mini-Bar");
        addAmenity("Coffee Maker");
        addAmenity("Bathtub & Shower");
        addAmenity("Daily Housekeeping");
        addAmenity("Room Service (6 AM – 11 PM)");
        if (hasBalcony) addAmenity("Private Balcony");
    }

    @Override
    public String getDescription() {
        return "Spacious deluxe room with upscale furnishings and city/garden views"
                + (hasBalcony ? " including a private balcony." : ".");
    }

    public boolean hasBalcony() { return hasBalcony; }
}
