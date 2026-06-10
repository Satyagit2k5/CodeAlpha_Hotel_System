package hotel.data;

import hotel.model.*;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Handles all file-based persistence using Java Serialization.
 * Data is stored in the ./hotel_data/ directory.
 */
public class DataStore {

    private static final String DATA_DIR      = "hotel_data";
    private static final String ROOMS_FILE    = DATA_DIR + "/rooms.dat";
    private static final String CUSTOMERS_FILE= DATA_DIR + "/customers.dat";
    private static final String RESERVATIONS_FILE = DATA_DIR + "/reservations.dat";
    private static final String PAYMENTS_FILE = DATA_DIR + "/payments.dat";
    private static final String USERS_FILE    = DATA_DIR + "/users.dat";

    public DataStore() {
        try { Files.createDirectories(Paths.get(DATA_DIR)); }
        catch (IOException e) { throw new RuntimeException("Cannot create data directory.", e); }
    }

    // ── Generic helpers ───────────────────────────────────────────────────────
    @SuppressWarnings("unchecked")
    private <T> Map<String, T> load(String path) {
        File f = new File(path);
        if (!f.exists()) return new LinkedHashMap<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            return (Map<String, T>) ois.readObject();
        } catch (Exception e) {
            System.err.println("[DataStore] Failed to load " + path + ": " + e.getMessage());
            return new LinkedHashMap<>();
        }
    }

    private <T> void save(String path, Map<String, T> data) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(path))) {
            oos.writeObject(data);
        } catch (IOException e) {
            System.err.println("[DataStore] Failed to save " + path + ": " + e.getMessage());
        }
    }

    // ── Rooms ─────────────────────────────────────────────────────────────────
    public Map<String, Room> loadRooms()              { return load(ROOMS_FILE); }
    public void saveRooms(Map<String, Room> rooms)    { save(ROOMS_FILE, rooms); }

    // ── Customers ─────────────────────────────────────────────────────────────
    public Map<String, Customer> loadCustomers()             { return load(CUSTOMERS_FILE); }
    public void saveCustomers(Map<String, Customer> customers){ save(CUSTOMERS_FILE, customers); }

    // ── Reservations ──────────────────────────────────────────────────────────
    public Map<String, Reservation> loadReservations()                  { return load(RESERVATIONS_FILE); }
    public void saveReservations(Map<String, Reservation> reservations) { save(RESERVATIONS_FILE, reservations); }

    // ── Payments ──────────────────────────────────────────────────────────────
    public Map<String, Payment> loadPayments()             { return load(PAYMENTS_FILE); }
    public void savePayments(Map<String, Payment> payments){ save(PAYMENTS_FILE, payments); }

    // ── Users ─────────────────────────────────────────────────────────────────
    public Map<String, User> loadUsers()           { return load(USERS_FILE); }
    public void saveUsers(Map<String, User> users) { save(USERS_FILE, users); }

    // ── Report export ─────────────────────────────────────────────────────────
    public void exportReport(String filename, String content) {
        try {
            Files.createDirectories(Paths.get("reports"));
            Files.writeString(Paths.get("reports/" + filename), content);
            System.out.println("  ✔ Report saved to reports/" + filename);
        } catch (IOException e) {
            System.err.println("[DataStore] Export failed: " + e.getMessage());
        }
    }
}
