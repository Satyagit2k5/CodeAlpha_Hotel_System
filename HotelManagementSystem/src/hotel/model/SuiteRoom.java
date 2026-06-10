package hotel.model;

/**
 * Suite – the flagship luxury accommodation.
 */
public class SuiteRoom extends Room {
    private static final long serialVersionUID = 1L;
    private final int numberOfRooms;
    private final boolean hasJacuzzi;

    public SuiteRoom(String roomNumber, int floorNumber, int numberOfRooms, boolean hasJacuzzi) {
        super(roomNumber, RoomCategory.SUITE, 12000.00, floorNumber, 4);
        this.numberOfRooms = numberOfRooms;
        this.hasJacuzzi    = hasJacuzzi;
    }

    @Override
    protected void initializeAmenities() {
        addAmenity("Central Air Conditioning");
        addAmenity("Ultra-Fast Wi-Fi");
        addAmenity("Smart TV 65\" + Second Screen");
        addAmenity("King-Size Bed");
        addAmenity("Full Living Room");
        addAmenity("Dining Area");
        addAmenity("Fully Stocked Mini-Bar");
        addAmenity("Espresso Machine");
        addAmenity("Premium Toiletries");
        addAmenity("24/7 Butler Service");
        addAmenity("24/7 Room Service");
        addAmenity("Complimentary Airport Transfer");
        if (hasJacuzzi) addAmenity("Private Jacuzzi");
        if (numberOfRooms >= 2) addAmenity("Separate Bedroom(s)");
    }

    @Override
    public String getDescription() {
        return String.format("Luxurious %d-room suite offering the pinnacle of hospitality%s.",
                numberOfRooms, hasJacuzzi ? " with a private Jacuzzi" : "");
    }

    public int getNumberOfRooms() { return numberOfRooms; }
    public boolean hasJacuzzi()   { return hasJacuzzi; }
}
