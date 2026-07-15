package http;

import com.sun.net.httpserver.HttpExchange;
import model.Booking;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.util.Collection;

public class MyBookingsHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireLogin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        Collection<Booking> bookings = DataStore.get().bookingsForUser(user.getUsername());
        sendHtml(exchange, 200, Html.page("My Bookings", user, renderPage(bookings)));
    }

    private String renderPage(Collection<Booking> bookings) {
        StringBuilder rows = new StringBuilder();
        for (Booking b : bookings) {
            Flight f = DataStore.get().getFlight(b.getFlightId());
            String route = f == null ? "(flight removed)" :
                Html.escape(f.getOrigin()) + " &rarr; " + Html.escape(f.getDestination()) +
                " on " + Html.escape(f.getDate());
            String action = b.getStatus() == Booking.Status.CONFIRMED
                ? """
                  <form class="inline" method="POST" action="/cancel-booking">
                    <input type="hidden" name="bookingId" value="%d">
                    <button type="submit" class="danger">Cancel</button>
                  </form>
                  """.formatted(b.getId())
                : "<span class=\"muted\">Cancelled</span>";

            rows.append("""
                <tr>
                  <td>#%d</td>
                  <td>%s</td>
                  <td>%d</td>
                  <td>&#8377;%s</td>
                  <td>%s</td>
                  <td>%s</td>
                </tr>
                """.formatted(b.getId(), route, b.getSeats(), b.getTotalPrice().toPlainString(),
                    b.getStatus(), action));
        }
        if (bookings.isEmpty()) {
            rows.append("<tr><td colspan=\"6\" class=\"muted\">No bookings yet. <a href=\"/search\">Search flights</a></td></tr>");
        }

        return """
            <div class="card">
              <h2>My Bookings</h2>
              <table>
                <thead>
                  <tr><th>Booking</th><th>Route</th><th>Seats</th><th>Total</th><th>Status</th><th></th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(rows);
    }
}
