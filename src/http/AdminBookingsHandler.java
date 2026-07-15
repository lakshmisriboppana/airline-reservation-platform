package http;

import com.sun.net.httpserver.HttpExchange;
import model.Booking;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.util.Collection;

public class AdminBookingsHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        Collection<Booking> bookings = DataStore.get().allBookings();
        sendHtml(exchange, 200, Html.page("Admin - Bookings", user, renderPage(bookings)));
    }

    private String renderPage(Collection<Booking> bookings) {
        StringBuilder rows = new StringBuilder();
        for (Booking b : bookings) {
            Flight f = DataStore.get().getFlight(b.getFlightId());
            String route = f == null ? "(flight removed)" :
                Html.escape(f.getOrigin()) + " &rarr; " + Html.escape(f.getDestination());
            rows.append("""
                <tr>
                  <td>#%d</td>
                  <td>%s</td>
                  <td>%s</td>
                  <td>%d</td>
                  <td>&#8377;%s</td>
                  <td>%s</td>
                </tr>
                """.formatted(b.getId(), Html.escape(b.getUsername()), route,
                    b.getSeats(), b.getTotalPrice().toPlainString(), b.getStatus()));
        }
        if (bookings.isEmpty()) {
            rows.append("<tr><td colspan=\"6\" class=\"muted\">No bookings yet.</td></tr>");
        }

        return """
            <div class="card">
              <h2>All Bookings</h2>
              <table>
                <thead>
                  <tr><th>Booking</th><th>User</th><th>Route</th><th>Seats</th><th>Total</th><th>Status</th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(rows);
    }
}
