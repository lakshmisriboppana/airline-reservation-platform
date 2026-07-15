package http;

import com.sun.net.httpserver.HttpExchange;
import model.Booking;
import model.User;
import store.DataStore;

import java.util.Map;

public class BookHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireLogin(exchange, user)) return;

        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        Map<String, String> form = parseForm(exchange);
        int flightId;
        int seats;
        try {
            flightId = Integer.parseInt(form.get("flightId"));
            seats = Integer.parseInt(form.getOrDefault("seats", "1"));
        } catch (NumberFormatException e) {
            redirect(exchange, "/search");
            return;
        }

        Booking booking = DataStore.get().createBooking(user.getUsername(), flightId, seats);
        if (booking == null) {
            redirect(exchange, "/search?error=" + java.net.URLEncoder.encode("Booking failed: not enough seats available", "UTF-8"));
            return;
        }
        redirect(exchange, "/my-bookings");
    }
}
