package http;

import com.sun.net.httpserver.HttpExchange;
import model.Booking;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.util.Collection;

public class AdminPassengersHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        Collection<Booking> bookings = DataStore.get().allBookings();
        sendHtml(exchange, 200, Html.page("Passenger Details", user, renderPage(bookings)));
    }

    private String renderPage(Collection<Booking> bookings) {
        StringBuilder rows = new StringBuilder();
        for (Booking b : bookings) {
            Flight f = DataStore.get().getFlight(b.getFlightId());
            String route = f == null ? "(flight removed)" :
                Html.escape(f.getOrigin()) + " &rarr; " + Html.escape(f.getDestination()) +
                " on " + Html.escape(f.getDate());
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
            <p class="muted"><a href="/admin">&larr; Back to Admin Dashboard</a></p>
            <div class="card">
              <h2>Passenger Details</h2>
              <p class="muted">Every booking made across all passengers.</p>
              <table>
                <thead>
                  <tr><th>Booking</th><th>Passenger</th><th>Route</th><th>Seats</th><th>Total Paid</th><th>Status</th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(rows);
    }
}
