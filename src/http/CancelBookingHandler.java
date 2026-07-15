package http;

import com.sun.net.httpserver.HttpExchange;
import model.User;
import store.DataStore;

import java.util.Map;

public class CancelBookingHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireLogin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }
        Map<String, String> form = parseForm(exchange);
        try {
            int bookingId = Integer.parseInt(form.get("bookingId"));
            DataStore.get().cancelBooking(bookingId, user.getUsername());
        } catch (NumberFormatException ignored) {
            // fall through to redirect
        }
        redirect(exchange, "/my-bookings");
    }
}
