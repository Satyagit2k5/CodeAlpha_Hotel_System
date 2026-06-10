package hotel.service;

import hotel.data.DataStore;
import hotel.model.*;
import hotel.model.Room.RoomCategory;
import hotel.model.Room.RoomStatus;
import hotel.model.Reservation.ReservationStatus;
import hotel.model.Payment.PaymentMethod;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Core business-logic service for the Hotel Management System.
 * All room, reservation, customer and payment operations pass through here.
 */
public class HotelService {

    private final DataStore store;
    private final Map<String, Room>        rooms;
    private final Map<String, Customer>    customers;
    private final Map<String, Reservation> reservations;
    private final Map<String, Payment>     payments;
    private final Map<String, User>        users;

    private int roomSeq    = 1;
    private int custSeq    = 1;
    private int bookSeq    = 1;
    private int paySeq     = 1;

    public HotelService() {
        this.store        = new DataStore();
        this.rooms        = store.loadRooms();
        this.customers    = store.loadCustomers();
        this.reservations = store.loadReservations();
        this.payments     = store.loadPayments();
        this.users        = store.loadUsers();

        syncSequences();

        if (rooms.isEmpty())  seedRooms();
        if (users.isEmpty())  seedUsers();
    }

    // ── Sequence sync ─────────────────────────────────────────────────────────
    private void syncSequences() {
        customers.keySet().stream()
            .map(k -> k.replace("CUST", ""))
            .mapToInt(s -> { try { return Integer.parseInt(s); } catch(Exception e){return 0;} })
            .max().ifPresent(m -> custSeq = m + 1);

        reservations.keySet().stream()
            .map(k -> k.replace("BKG", ""))
            .mapToInt(s -> { try { return Integer.parseInt(s); } catch(Exception e){return 0;} })
            .max().ifPresent(m -> bookSeq = m + 1);

        payments.keySet().stream()
            .map(k -> k.replace("PAY", ""))
            .mapToInt(s -> { try { return Integer.parseInt(s); } catch(Exception e){return 0;} })
            .max().ifPresent(m -> paySeq = m + 1);
    }

    // ── Seeding ───────────────────────────────────────────────────────────────
    private void seedRooms() {
        // Floor 1: Standard
        addRoom(new StandardRoom("101", 1)); addRoom(new StandardRoom("102", 1));
        addRoom(new StandardRoom("103", 1)); addRoom(new StandardRoom("104", 1));
        addRoom(new StandardRoom("105", 1)); addRoom(new StandardRoom("106", 1));
        // Floor 2: Deluxe
        addRoom(new DeluxeRoom("201", 2, false)); addRoom(new DeluxeRoom("202", 2, true));
        addRoom(new DeluxeRoom("203", 2, false)); addRoom(new DeluxeRoom("204", 2, true));
        addRoom(new DeluxeRoom("205", 2, false));
        // Floor 3: Suites
        addRoom(new SuiteRoom("301", 3, 1, false));
        addRoom(new SuiteRoom("302", 3, 2, true));
        addRoom(new SuiteRoom("303", 3, 1, true));
        store.saveRooms(rooms);
    }

    private void seedUsers() {
        User admin = new User("admin", "admin123", User.Role.ADMIN);
        users.put("admin", admin);
        store.saveUsers(users);
    }

    private void addRoom(Room room) { rooms.put(room.getRoomNumber(), room); }

    // ── Room Operations ───────────────────────────────────────────────────────
    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public List<Room> getAvailableRooms() {
        return rooms.values().stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public List<Room> searchRooms(RoomCategory category, boolean availableOnly) {
        return rooms.values().stream()
                .filter(r -> (category == null || r.getCategory() == category))
                .filter(r -> !availableOnly || r.isAvailable())
                .collect(Collectors.toList());
    }

    public Optional<Room> getRoomByNumber(String roomNumber) {
        return Optional.ofNullable(rooms.get(roomNumber));
    }

    public void updateRoomStatus(String roomNumber, RoomStatus status) {
        Room room = rooms.get(roomNumber);
        if (room == null) throw new NoSuchElementException("Room not found: " + roomNumber);
        room.setStatus(status);
        store.saveRooms(rooms);
    }

    // ── Customer Operations ───────────────────────────────────────────────────
    public Customer registerCustomer(String name, String email, String phone,
                                     String address, String idType, String idNumber) {
        String id = String.format("CUST%04d", custSeq++);
        Customer c = new Customer(id, name, email, phone, address, idType, idNumber);
        customers.put(id, c);
        store.saveCustomers(customers);
        return c;
    }

    public Optional<Customer> getCustomerById(String id) {
        return Optional.ofNullable(customers.get(id));
    }

    public List<Customer> searchCustomersByName(String name) {
        String lower = name.toLowerCase();
        return customers.values().stream()
                .filter(c -> c.getName().toLowerCase().contains(lower))
                .collect(Collectors.toList());
    }

    public List<Customer> getAllCustomers() { return new ArrayList<>(customers.values()); }

    // ── Reservation Operations ────────────────────────────────────────────────
    public Reservation bookRoom(String customerId, String roomNumber,
                                LocalDate checkIn, LocalDate checkOut,
                                int guests, PaymentMethod paymentMethod)
            throws IllegalArgumentException, IllegalStateException {

        Customer customer = customers.get(customerId);
        if (customer == null) throw new NoSuchElementException("Customer not found.");

        Room room = rooms.get(roomNumber);
        if (room == null)        throw new NoSuchElementException("Room not found.");
        if (!room.isAvailable()) throw new IllegalStateException("Room " + roomNumber + " is not available.");
        if (guests > room.getMaxOccupancy())
            throw new IllegalArgumentException("Exceeds max occupancy (" + room.getMaxOccupancy() + ").");

        String bookingId = String.format("BKG%06d", bookSeq++);
        Reservation res  = new Reservation(bookingId, customerId, roomNumber,
                                           checkIn, checkOut, room.getPricePerNight(), guests);

        // Process payment
        String payId  = String.format("PAY%06d", paySeq++);
        Payment pay   = new Payment(payId, bookingId, res.getTotalAmount(), paymentMethod);
        boolean ok    = pay.processPayment();

        if (!ok) {
            throw new IllegalStateException("Payment failed. Please try a different payment method.");
        }

        // Commit
        room.setStatus(RoomStatus.BOOKED);
        customer.addBookingId(bookingId);

        reservations.put(bookingId, res);
        payments.put(payId, pay);

        store.saveRooms(rooms);
        store.saveReservations(reservations);
        store.saveCustomers(customers);
        store.savePayments(payments);

        return res;
    }

    public Reservation cancelReservation(String bookingId, String reason) {
        Reservation res = reservations.get(bookingId);
        if (res == null) throw new NoSuchElementException("Booking not found: " + bookingId);
        if (res.getStatus() == ReservationStatus.CANCELLED)
            throw new IllegalStateException("Reservation is already cancelled.");

        res.cancel(reason);
        rooms.get(res.getRoomNumber()).setStatus(RoomStatus.AVAILABLE);

        // Issue refund
        payments.values().stream()
                .filter(p -> p.getBookingId().equals(bookingId)
                          && p.getStatus() == Payment.PaymentStatus.SUCCESS)
                .findFirst()
                .ifPresent(p -> p.refund(res.getTotalAmount()));

        Customer c = customers.get(res.getCustomerId());
        if (c != null) c.removeBookingId(bookingId);

        store.saveRooms(rooms);
        store.saveReservations(reservations);
        store.saveCustomers(customers);
        store.savePayments(payments);

        return res;
    }

    public Optional<Reservation> getReservationById(String id) {
        return Optional.ofNullable(reservations.get(id));
    }

    public List<Reservation> getAllReservations() {
        return new ArrayList<>(reservations.values());
    }

    public List<Reservation> getReservationsByCustomer(String customerId) {
        return reservations.values().stream()
                .filter(r -> r.getCustomerId().equals(customerId))
                .collect(Collectors.toList());
    }

    public List<Reservation> searchReservationsByCustomerName(String name) {
        List<Customer> matched = searchCustomersByName(name);
        Set<String> ids = matched.stream().map(Customer::getCustomerId).collect(Collectors.toSet());
        return reservations.values().stream()
                .filter(r -> ids.contains(r.getCustomerId()))
                .collect(Collectors.toList());
    }

    // ── Payment Operations ────────────────────────────────────────────────────
    public Optional<Payment> getPaymentByBookingId(String bookingId) {
        return payments.values().stream()
                .filter(p -> p.getBookingId().equals(bookingId))
                .findFirst();
    }

    public List<Payment> getAllPayments() { return new ArrayList<>(payments.values()); }

    // ── Revenue Tracking ──────────────────────────────────────────────────────
    public double getTotalRevenue() {
        return payments.values().stream()
                .filter(p -> p.getStatus() == Payment.PaymentStatus.SUCCESS)
                .mapToDouble(Payment::getAmount).sum();
    }

    public Map<RoomCategory, Double> getRevenueByCategory() {
        Map<RoomCategory, Double> rev = new EnumMap<>(RoomCategory.class);
        for (RoomCategory cat : RoomCategory.values()) rev.put(cat, 0.0);

        for (Reservation r : reservations.values()) {
            if (r.getStatus() == ReservationStatus.CANCELLED) continue;
            Room room = rooms.get(r.getRoomNumber());
            if (room != null) {
                rev.merge(room.getCategory(), r.getTotalAmount(), Double::sum);
            }
        }
        return rev;
    }

    public Map<RoomCategory, Long> getBookingCountByCategory() {
        return reservations.values().stream()
                .filter(r -> r.getStatus() != ReservationStatus.CANCELLED)
                .collect(Collectors.groupingBy(
                        r -> rooms.getOrDefault(r.getRoomNumber(),
                             new StandardRoom("?",0)).getCategory(),
                        Collectors.counting()));
    }

    // ── User / Auth ───────────────────────────────────────────────────────────
    public Optional<User> authenticate(String username, String password) {
        User u = users.get(username);
        if (u != null && u.authenticate(password)) return Optional.of(u);
        return Optional.empty();
    }

    public boolean registerUser(String username, String password, String customerId) {
        if (users.containsKey(username)) return false;
        User u = new User(username, password, User.Role.CUSTOMER);
        u.setLinkedCustomerId(customerId);
        users.put(username, u);
        store.saveUsers(users);
        return true;
    }

    // ── Report Export ─────────────────────────────────────────────────────────
    public String generateReservationReport() {
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");
        StringBuilder sb = new StringBuilder();
        sb.append("GRAND HORIZON HOTEL – RESERVATION REPORT\n");
        sb.append("Generated: ").append(java.time.LocalDateTime.now().format(dtf)).append("\n");
        sb.append("=".repeat(90)).append("\n");
        sb.append(String.format("%-12s %-10s %-6s %-12s %-12s %10s %s%n",
                "BookingID","CustomerID","Room","Check-In","Check-Out","Amount","Status"));
        sb.append("-".repeat(90)).append("\n");
        reservations.values().forEach(r ->
            sb.append(String.format("%-12s %-10s %-6s %-12s %-12s %10.2f %s%n",
                r.getBookingId(), r.getCustomerId(), r.getRoomNumber(),
                r.getCheckInDate().format(Reservation.DATE_FMT),
                r.getCheckOutDate().format(Reservation.DATE_FMT),
                r.getTotalAmount(), r.getStatus()))
        );
        sb.append("=".repeat(90)).append("\n");
        sb.append(String.format("Total Revenue: ₹%.2f%n", getTotalRevenue()));
        return sb.toString();
    }

    public void exportReservationReport() {
        String ts = java.time.LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss"));
        store.exportReport("reservations_" + ts + ".txt", generateReservationReport());
    }

    public DataStore getStore() { return store; }
}
