package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Booking {
    public enum Status { CONFIRMED, CANCELLED }

    private final int id;
    private final String username;
    private final int flightId;
    private int seats;
    private final BigDecimal totalPrice;
    private final LocalDateTime bookedAt;
    private Status status;

    public Booking(int id, String username, int flightId, int seats, BigDecimal totalPrice) {
        this.id = id;
        this.username = username;
        this.flightId = flightId;
        this.seats = seats;
        this.totalPrice = totalPrice;
        this.bookedAt = LocalDateTime.now();
        this.status = Status.CONFIRMED;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public int getFlightId() { return flightId; }
    public int getSeats() { return seats; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public LocalDateTime getBookedAt() { return bookedAt; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
}
