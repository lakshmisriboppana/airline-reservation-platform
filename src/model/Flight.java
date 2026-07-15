package model;

import java.math.BigDecimal;

public class Flight {
    private final int id;
    private String flightNumber;
    private String origin;
    private String destination;
    private String date;          // yyyy-MM-dd
    private String departureTime; // HH:mm
    private String arrivalTime;   // HH:mm
    private BigDecimal price;
    private int totalSeats;
    private int seatsAvailable;

    public Flight(int id, String flightNumber, String origin, String destination,
                  String date, String departureTime, String arrivalTime,
                  BigDecimal price, int totalSeats) {
        this.id = id;
        this.flightNumber = flightNumber;
        this.origin = origin;
        this.destination = destination;
        this.date = date;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.seatsAvailable = totalSeats;
    }

    public int getId() { return id; }
    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String v) { this.flightNumber = v; }
    public String getOrigin() { return origin; }
    public void setOrigin(String v) { this.origin = v; }
    public String getDestination() { return destination; }
    public void setDestination(String v) { this.destination = v; }
    public String getDate() { return date; }
    public void setDate(String v) { this.date = v; }
    public String getDepartureTime() { return departureTime; }
    public void setDepartureTime(String v) { this.departureTime = v; }
    public String getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(String v) { this.arrivalTime = v; }
    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal v) { this.price = v; }
    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int v) { this.totalSeats = v; }
    public int getSeatsAvailable() { return seatsAvailable; }
    public void setSeatsAvailable(int v) { this.seatsAvailable = v; }
}
