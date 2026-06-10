package hotel;

import hotel.auth.AuthService;
import hotel.model.*;
import hotel.model.Payment.PaymentMethod;
import hotel.model.Room.RoomCategory;
import hotel.model.Room.RoomStatus;
import hotel.service.HotelService;
import hotel.util.ConsoleUtils;

import java.time.LocalDate;
import java.util.*;

import static hotel.util.ConsoleUtils.*;

/**
 * Console-based (CLI) entry point for the Hotel Management System.
 * Full menu-driven interface with admin and customer modes.
 */
public class HotelManagementCLI {

    private final HotelService hotelService;
    private final AuthService  authService;
    private final Scanner      sc;

    public HotelManagementCLI() {
        this.hotelService = new HotelService();
        this.authService  = new AuthService(hotelService);
        this.sc           = new Scanner(System.in);
    }

    // ── Entry point ───────────────────────────────────────────────────────────
    public static void main(String[] args) {
        new HotelManagementCLI().run();
    }

    private void run() {
        printBanner();
        while (true) {
            if (!authService.isLoggedIn()) {
                showLoginMenu();
            } else if (authService.isAdmin()) {
                showAdminMenu();
            } else {
                showCustomerMenu();
            }
        }
    }

    private void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════════════════════╗");
        System.out.println("  ║        GRAND HORIZON HOTEL MANAGEMENT           ║");
        System.out.println("  ║              Management System v1.0             ║");
        System.out.println("  ╚══════════════════════════════════════════════════╝");
        System.out.println(RESET);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  LOGIN MENU
    // ═══════════════════════════════════════════════════════════════════════
    private void showLoginMenu() {
        printHeader("Welcome – Please Sign In");
        printMenuOption(1, "Admin Login");
        printMenuOption(2, "Customer Login");
        printMenuOption(3, "Register New Customer");
        printMenuOption(0, "Exit");

        int choice = readInt(sc, "Choose", 0, 3);
        switch (choice) {
            case 1 -> doLogin();
            case 2 -> doLogin();
            case 3 -> registerCustomer(true);
            case 0 -> { System.out.println(GREEN + "\n  Goodbye!\n" + RESET); System.exit(0); }
        }
    }

    private void doLogin() {
        printSectionHeader("Login");
        String user = readNonEmpty(sc, "Username");
        System.out.print("  Password: ");
        String pass = sc.nextLine().trim();
        if (authService.login(user, pass)) {
            printSuccess("Welcome, " + authService.getCurrentUser().getUsername()
                    + " (" + authService.getCurrentUser().getRole() + ")");
        } else {
            printError("Invalid credentials.");
        }
        pause(sc);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  ADMIN MENU
    // ═══════════════════════════════════════════════════════════════════════
    private void showAdminMenu() {
        printHeader("Admin Panel  [" + authService.getCurrentUser().getUsername() + "]");
        printMenuOption(1,  "View All Rooms");
        printMenuOption(2,  "Search Rooms by Category");
        printMenuOption(3,  "Book a Room");
        printMenuOption(4,  "Cancel Reservation");
        printMenuOption(5,  "View All Reservations");
        printMenuOption(6,  "Search Reservations by Customer Name");
        printMenuOption(7,  "Register New Customer");
        printMenuOption(8,  "View All Customers");
        printMenuOption(9,  "View Payments & Revenue");
        printMenuOption(10, "Revenue by Category");
        printMenuOption(11, "Export Reservation Report");
        printMenuOption(12, "Update Room Status");
        printMenuOption(0,  "Logout");

        int choice = readInt(sc, "Choose", 0, 12);
        switch (choice) {
            case 1  -> viewAllRooms();
            case 2  -> searchRoomsByCategory();
            case 3  -> bookRoom();
            case 4  -> cancelReservation();
            case 5  -> viewAllReservations();
            case 6  -> searchReservationsByName();
            case 7  -> registerCustomer(false);
            case 8  -> viewAllCustomers();
            case 9  -> viewPayments();
            case 10 -> viewRevenueByCategory();
            case 11 -> exportReport();
            case 12 -> updateRoomStatus();
            case 0  -> { authService.logout(); printInfo("Logged out."); }
        }
        if (choice != 0) pause(sc);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  CUSTOMER MENU
    // ═══════════════════════════════════════════════════════════════════════
    private void showCustomerMenu() {
        printHeader("Customer Portal  [" + authService.getCurrentUser().getUsername() + "]");
        printMenuOption(1, "View Available Rooms");
        printMenuOption(2, "Search Rooms by Category");
        printMenuOption(3, "Book a Room");
        printMenuOption(4, "Cancel My Reservation");
        printMenuOption(5, "My Reservations");
        printMenuOption(0, "Logout");

        int choice = readInt(sc, "Choose", 0, 5);
        switch (choice) {
            case 1 -> viewAvailableRooms();
            case 2 -> searchRoomsByCategory();
            case 3 -> bookRoom();
            case 4 -> cancelReservation();
            case 5 -> viewMyReservations();
            case 0 -> { authService.logout(); printInfo("Logged out."); }
        }
        if (choice != 0) pause(sc);
    }

    // ═══════════════════════════════════════════════════════════════════════
    //  OPERATIONS
    // ═══════════════════════════════════════════════════════════════════════
    private void viewAllRooms() {
        printSectionHeader("All Rooms");
        hotelService.getAllRooms().forEach(r -> System.out.println("  " + r));
    }

    private void viewAvailableRooms() {
        printSectionHeader("Available Rooms");
        List<Room> rooms = hotelService.getAvailableRooms();
        if (rooms.isEmpty()) { printInfo("No rooms currently available."); return; }
        rooms.forEach(r -> System.out.println("  " + r));
    }

    private void searchRoomsByCategory() {
        printSectionHeader("Search Rooms");
        System.out.println("  Categories: 1=STANDARD  2=DELUXE  3=SUITE  4=All");
        int choice = readInt(sc, "Category", 1, 4);
        RoomCategory cat = choice == 4 ? null : RoomCategory.values()[choice - 1];
        boolean onlyAvail = confirm(sc, "Available rooms only?");

        List<Room> result = hotelService.searchRooms(cat, onlyAvail);
        if (result.isEmpty()) { printInfo("No rooms found."); return; }
        result.forEach(r -> System.out.println("  " + r));
        System.out.printf("%n  Found %d room(s).%n", result.size());
    }

    private void bookRoom() {
        printSectionHeader("Book a Room");

        // Customer
        String custId = readNonEmpty(sc, "Customer ID (e.g. CUST0001)");
        if (hotelService.getCustomerById(custId).isEmpty()) {
            printError("Customer not found. Please register first.");
            return;
        }

        // Available rooms
        List<Room> avail = hotelService.getAvailableRooms();
        if (avail.isEmpty()) { printInfo("No rooms available."); return; }
        System.out.println("\n  Available Rooms:");
        avail.forEach(r -> System.out.println("  " + r));

        String roomNo = readNonEmpty(sc, "Room number");
        LocalDate checkIn  = readDate(sc, "Check-in date");
        LocalDate checkOut = readDate(sc, "Check-out date");
        int guests         = readInt(sc, "Number of guests", 1, 4);

        // Payment method
        System.out.println("\n  Payment Methods:");
        PaymentMethod[] methods = PaymentMethod.values();
        for (int i = 0; i < methods.length; i++)
            printMenuOption(i + 1, methods[i].name());
        int pm = readInt(sc, "Choose payment method", 1, methods.length);
        PaymentMethod payMethod = methods[pm - 1];

        try {
            Reservation res = hotelService.bookRoom(custId, roomNo, checkIn, checkOut, guests, payMethod);
            System.out.println("\n" + GREEN + BOLD);
            System.out.println(res.toReceiptString());
            hotelService.getPaymentByBookingId(res.getBookingId())
                        .ifPresent(p -> System.out.println(p.toReceiptString()));
            System.out.println(RESET);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void cancelReservation() {
        printSectionHeader("Cancel Reservation");
        String bookingId = readNonEmpty(sc, "Booking ID");
        String reason    = readNonEmpty(sc, "Reason for cancellation");

        try {
            hotelService.cancelReservation(bookingId, reason);
            printSuccess("Reservation " + bookingId + " cancelled. Refund has been initiated.");
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }

    private void viewAllReservations() {
        printSectionHeader("All Reservations");
        List<Reservation> list = hotelService.getAllReservations();
        if (list.isEmpty()) { printInfo("No reservations found."); return; }
        System.out.printf("  %-12s %-10s %-6s %-12s %-12s %10s %s%n",
                "BookingID","CustomerID","Room","Check-In","Check-Out","Amount","Status");
        divider();
        list.forEach(r -> System.out.println("  " + r));
        System.out.printf("%n  Total: %d reservation(s)%n", list.size());
    }

    private void viewMyReservations() {
        String custId = authService.getLinkedCustomerId();
        if (custId == null) { printError("No customer account linked."); return; }
        printSectionHeader("My Reservations");
        List<Reservation> list = hotelService.getReservationsByCustomer(custId);
        if (list.isEmpty()) { printInfo("No reservations found."); return; }
        list.forEach(r -> System.out.println("  " + r));
    }

    private void searchReservationsByName() {
        printSectionHeader("Search Reservations by Customer Name");
        String name = readNonEmpty(sc, "Customer name");
        List<Reservation> found = hotelService.searchReservationsByCustomerName(name);
        if (found.isEmpty()) { printInfo("No reservations found for: " + name); return; }
        found.forEach(r -> System.out.println("  " + r));
    }

    private void registerCustomer(boolean withLogin) {
        printSectionHeader("Register New Customer");
        try {
            String name  = readNonEmpty(sc, "Full Name");
            String email = readNonEmpty(sc, "Email");
            String phone = readNonEmpty(sc, "Phone (10-digit)");
            String addr  = readNonEmpty(sc, "Address");
            System.out.println("  ID Proof Types: Aadhaar Card / PAN Card / Passport / Voter ID");
            String idType = readNonEmpty(sc, "ID Proof Type");
            String idNum  = readNonEmpty(sc, "ID Number");

            Customer c = hotelService.registerCustomer(name, email, phone, addr, idType, idNum);
            printSuccess("Customer registered: " + c.getCustomerId() + " – " + c.getName());

            if (withLogin) {
                System.out.println("\n  Create login account (optional):");
                String uname = readOptional(sc, "Username");
                if (!uname.isEmpty()) {
                    System.out.print("  Password (min 6 chars): ");
                    String upass = sc.nextLine().trim();
                    if (hotelService.registerUser(uname, upass, c.getCustomerId())) {
                        printSuccess("Login account created. Username: " + uname);
                    } else {
                        printWarning("Username already taken.");
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            printError(e.getMessage());
        }
    }

    private void viewAllCustomers() {
        printSectionHeader("All Customers");
        List<Customer> list = hotelService.getAllCustomers();
        if (list.isEmpty()) { printInfo("No customers registered."); return; }
        list.forEach(c -> System.out.println("  " + c));
    }

    private void viewPayments() {
        printSectionHeader("Payments & Revenue");
        List<Payment> list = hotelService.getAllPayments();
        list.forEach(p -> System.out.println("  " + p));
        System.out.printf("%n  Total Revenue : ₹%.2f%n", hotelService.getTotalRevenue());
    }

    private void viewRevenueByCategory() {
        printSectionHeader("Revenue by Category");
        Map<RoomCategory, Double> rev = hotelService.getRevenueByCategory();
        Map<RoomCategory, Long>   cnt = hotelService.getBookingCountByCategory();
        for (RoomCategory cat : RoomCategory.values()) {
            System.out.printf("  %-10s : ₹%12.2f  (%d bookings)%n",
                    cat, rev.getOrDefault(cat, 0.0), cnt.getOrDefault(cat, 0L));
        }
        System.out.printf("%n  Grand Total : ₹%.2f%n", hotelService.getTotalRevenue());
    }

    private void exportReport() {
        hotelService.exportReservationReport();
    }

    private void updateRoomStatus() {
        printSectionHeader("Update Room Status");
        String rn = readNonEmpty(sc, "Room number");
        System.out.println("  Statuses: 1=AVAILABLE  2=BOOKED  3=MAINTENANCE");
        int choice = readInt(sc, "New status", 1, 3);
        RoomStatus[] statuses = {RoomStatus.AVAILABLE, RoomStatus.BOOKED, RoomStatus.MAINTENANCE};
        try {
            hotelService.updateRoomStatus(rn, statuses[choice - 1]);
            printSuccess("Room " + rn + " updated to " + statuses[choice - 1]);
        } catch (Exception e) {
            printError(e.getMessage());
        }
    }
}
