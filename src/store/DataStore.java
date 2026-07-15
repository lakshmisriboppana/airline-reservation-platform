package store;

import model.AuditEntry;
import model.Booking;
import model.Flight;
import model.User;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Single in-memory data store replacing the DB/DAO layer.
 * Thread-safe via ConcurrentHashMap + AtomicInteger id generators.
 * All data is lost on restart (intentional: no DB, in-memory only).
 */
public class DataStore {
    private static final DataStore INSTANCE = new DataStore();
    public static DataStore get() { return INSTANCE; }

    private final Map<String, User> usersByUsername = new ConcurrentHashMap<>();
    private final Map<Integer, Flight> flights = new ConcurrentHashMap<>();
    private final Map<Integer, Booking> bookings = new ConcurrentHashMap<>();

    private final List<AuditEntry> auditLog = new CopyOnWriteArrayList<>();

    private final AtomicInteger flightIdSeq = new AtomicInteger(1);
    private final AtomicInteger bookingIdSeq = new AtomicInteger(1);
    private final AtomicInteger auditIdSeq = new AtomicInteger(1);

    private DataStore() {
        seedData();
    }

    private void seedData() {
        // Default admin account
        usersByUsername.put("admin", new User("admin", "admin123", User.Role.ADMIN));

        // A few sample flights
        addFlight("AI101", "Chennai", "Delhi", "2026-08-01", "06:30", "09:00", new BigDecimal("4999.00"), 60);
        addFlight("AI202", "Delhi", "Mumbai", "2026-08-02", "11:15", "13:20", new BigDecimal("3899.00"), 80);
        addFlight("AI303", "Bengaluru", "Hyderabad", "2026-08-03", "18:00", "19:10", new BigDecimal("2599.00"), 50);
    }

    // ---- Users ----
    public boolean registerUser(String username, String password) {
        if (username == null || username.isBlank() || usersByUsername.containsKey(username)) {
            return false;
        }
        usersByUsername.put(username, new User(username, password, User.Role.USER));
        return true;
    }

    public User findUser(String username) {
        return usersByUsername.get(username);
    }

    public User authenticate(String username, String password) {
        User u = usersByUsername.get(username);
        if (u != null && u.getPassword().equals(password)) return u;
        return null;
    }

    // ---- Flights ----
    public Flight addFlight(String flightNumber, String origin, String destination,
                             String date, String depTime, String arrTime,
                             BigDecimal price, int seats) {
        int id = flightIdSeq.getAndIncrement();
        Flight f = new Flight(id, flightNumber, origin, destination, date, depTime, arrTime, price, seats);
        flights.put(id, f);
        return f;
    }

    public Flight getFlight(int id) { return flights.get(id); }

    public boolean deleteFlight(int id) {
        return flights.remove(id) != null;
    }

    public Collection<Flight> allFlights() { return flights.values(); }

    public Collection<Flight> searchFlights(String origin, String destination, String date) {
        return flights.values().stream()
            .filter(f -> origin == null || origin.isBlank() || f.getOrigin().equalsIgnoreCase(origin.trim()))
            .filter(f -> destination == null || destination.isBlank() || f.getDestination().equalsIgnoreCase(destination.trim()))
            .filter(f -> date == null || date.isBlank() || f.getDate().equals(date.trim()))
            .toList();
    }

    // ---- Bookings ----
    // Synchronized to keep seat-decrement + booking-creation atomic (replaces DB transaction).
    public synchronized Booking createBooking(String username, int flightId, int seats) {
        Flight f = flights.get(flightId);
        if (f == null || seats <= 0 || f.getSeatsAvailable() < seats) return null;
        f.setSeatsAvailable(f.getSeatsAvailable() - seats);
        BigDecimal total = f.getPrice().multiply(BigDecimal.valueOf(seats));
        int id = bookingIdSeq.getAndIncrement();
        Booking b = new Booking(id, username, flightId, seats, total);
        bookings.put(id, b);
        return b;
    }

    public synchronized boolean cancelBooking(int bookingId, String username) {
        Booking b = bookings.get(bookingId);
        if (b == null || !b.getUsername().equals(username) || b.getStatus() == Booking.Status.CANCELLED) {
            return false;
        }
        b.setStatus(Booking.Status.CANCELLED);
        Flight f = flights.get(b.getFlightId());
        if (f != null) f.setSeatsAvailable(f.getSeatsAvailable() + b.getSeats());
        return true;
    }

    public Collection<Booking> bookingsForUser(String username) {
        return bookings.values().stream()
            .filter(b -> b.getUsername().equals(username))
            .toList();
    }

    public Collection<Booking> allBookings() { return bookings.values(); }

    // ---- Audit log (what has each admin done so far) ----
    public void logAction(String adminUsername, String action) {
        auditLog.add(new AuditEntry(auditIdSeq.getAndIncrement(), adminUsername, action));
    }

    /** Most recent first. */
    public List<AuditEntry> auditLog() {
        List<AuditEntry> copy = new java.util.ArrayList<>(auditLog);
        copy.sort(Comparator.comparing(AuditEntry::getTimestamp).reversed());
        return copy;
    }

    // ---- Revenue ----
    public BigDecimal totalRevenue() {
        return bookings.values().stream()
            .filter(b -> b.getStatus() == Booking.Status.CONFIRMED)
            .map(Booking::getTotalPrice)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Revenue grouped by flight id, confirmed bookings only. */
    public Map<Integer, BigDecimal> revenueByFlight() {
        Map<Integer, BigDecimal> result = new java.util.LinkedHashMap<>();
        for (Booking b : bookings.values()) {
            if (b.getStatus() != Booking.Status.CONFIRMED) continue;
            result.merge(b.getFlightId(), b.getTotalPrice(), BigDecimal::add);
        }
        return result;
    }
}
