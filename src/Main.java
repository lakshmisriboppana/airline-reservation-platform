import com.sun.net.httpserver.HttpServer;
import http.*;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Airline Reservation System - plain Java version.
 * No servlet container, no JDBC/MySQL: uses com.sun.net.httpserver.HttpServer
 * and an in-memory DataStore. Run with: java -cp out Main [port]
 */
public class Main {
    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.setExecutor(Executors.newFixedThreadPool(16));

        server.createContext("/", new HomeHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/register", new RegisterHandler());
        server.createContext("/logout", new LogoutHandler());
        server.createContext("/search", new SearchHandler());
        server.createContext("/book", new BookHandler());
        server.createContext("/my-bookings", new MyBookingsHandler());
        server.createContext("/cancel-booking", new CancelBookingHandler());
        server.createContext("/admin", new AdminDashboardHandler());
        server.createContext("/admin/flights", new AdminFlightsHandler());
        server.createContext("/admin/passengers", new AdminPassengersHandler());
        server.createContext("/admin/revenue", new AdminRevenueHandler());
        server.createContext("/admin/activity-log", new AdminActivityLogHandler());

        server.start();
        System.out.println("Airline Reservation System (plain Java, in-memory) running at http://localhost:" + port);
    }
}
