package http;

import com.sun.net.httpserver.HttpExchange;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.Map;

/** Handles GET /admin/flights (list+form), POST /admin/flights (add), POST /admin/flights/delete */
public class AdminFlightsHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;

        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (path.equals("/admin/flights/delete") && method.equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            try {
                int id = Integer.parseInt(form.get("id"));
                Flight existing = DataStore.get().getFlight(id);
                boolean removed = DataStore.get().deleteFlight(id);
                if (removed && existing != null) {
                    DataStore.get().logAction(user.getUsername(),
                        "Deleted flight " + existing.getFlightNumber() + " (" +
                        existing.getOrigin() + " to " + existing.getDestination() + ")");
                }
            } catch (NumberFormatException ignored) {}
            redirect(exchange, "/admin/flights");
            return;
        }

        if (path.equals("/admin/flights") && method.equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            try {
                String flightNumber = form.getOrDefault("flightNumber", "").trim();
                String origin = form.getOrDefault("origin", "").trim();
                String destination = form.getOrDefault("destination", "").trim();
                String date = form.getOrDefault("date", "").trim();
                String depTime = form.getOrDefault("departureTime", "").trim();
                String arrTime = form.getOrDefault("arrivalTime", "").trim();
                BigDecimal price = new BigDecimal(form.getOrDefault("price", "0"));
                int seats = Integer.parseInt(form.getOrDefault("seats", "0"));

                if (flightNumber.isBlank() || origin.isBlank() || destination.isBlank() || seats <= 0) {
                    redirect(exchange, "/admin/flights?error=" + enc("All fields are required and seats must be positive"));
                    return;
                }
                Flight created = DataStore.get().addFlight(flightNumber, origin, destination, date, depTime, arrTime, price, seats);
                DataStore.get().logAction(user.getUsername(),
                    "Added flight " + created.getFlightNumber() + " (" + origin + " to " + destination + ")");
            } catch (NumberFormatException e) {
                redirect(exchange, "/admin/flights?error=" + enc("Invalid price or seat count"));
                return;
            }
            redirect(exchange, "/admin/flights");
            return;
        }

        if (path.equals("/admin/flights") && method.equalsIgnoreCase("GET")) {
            Map<String, String> q = queryParams(exchange);
            Collection<Flight> flights = DataStore.get().allFlights();
            sendHtml(exchange, 200, Html.page("Admin - Flights", user, renderPage(flights, q.get("error"))));
            return;
        }

        sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
    }

    private String enc(String s) throws java.io.UnsupportedEncodingException {
        return java.net.URLEncoder.encode(s, "UTF-8");
    }

    private String renderPage(Collection<Flight> flights, String error) {
        String errorHtml = (error == null || error.isBlank()) ? "" :
            "<div class=\"msg-error\">" + Html.escape(error) + "</div>";

        StringBuilder rows = new StringBuilder();
        for (Flight f : flights) {
            rows.append("""
                <tr>
                  <td>%s</td>
                  <td>%s &rarr; %s</td>
                  <td>%s</td>
                  <td>%s - %s</td>
                  <td>&#8377;%s</td>
                  <td>%d / %d</td>
                  <td>
                    <form class="inline" method="POST" action="/admin/flights/delete">
                      <input type="hidden" name="id" value="%d">
                      <button type="submit" class="danger">Delete</button>
                    </form>
                  </td>
                </tr>
                """.formatted(
                    Html.escape(f.getFlightNumber()),
                    Html.escape(f.getOrigin()), Html.escape(f.getDestination()),
                    Html.escape(f.getDate()),
                    Html.escape(f.getDepartureTime()), Html.escape(f.getArrivalTime()),
                    f.getPrice().toPlainString(),
                    f.getSeatsAvailable(), f.getTotalSeats(),
                    f.getId()
                ));
        }
        if (flights.isEmpty()) {
            rows.append("<tr><td colspan=\"7\" class=\"muted\">No flights yet.</td></tr>");
        }

        return """
            <p class="muted"><a href="/admin">&larr; Back to Admin Dashboard</a></p>
            <div class="card">
              <h2>Add Flight</h2>
              %s
              <form method="POST" action="/admin/flights">
                <div class="grid-2">
                  <div>
                    <label>Flight Number</label>
                    <input type="text" name="flightNumber" required>
                  </div>
                  <div>
                    <label>Seats</label>
                    <input type="number" name="seats" min="1" required>
                  </div>
                  <div>
                    <label>Origin</label>
                    <input type="text" name="origin" required>
                  </div>
                  <div>
                    <label>Destination</label>
                    <input type="text" name="destination" required>
                  </div>
                  <div>
                    <label>Date</label>
                    <input type="date" name="date" required>
                  </div>
                  <div>
                    <label>Price (INR)</label>
                    <input type="number" step="0.01" name="price" required>
                  </div>
                  <div>
                    <label>Departure Time</label>
                    <input type="time" name="departureTime" required>
                  </div>
                  <div>
                    <label>Arrival Time</label>
                    <input type="time" name="arrivalTime" required>
                  </div>
                </div>
                <div style="margin-top:18px;">
                  <button type="submit">Add Flight</button>
                </div>
              </form>
            </div>
            <div class="card">
              <h2>All Flights</h2>
              <table>
                <thead>
                  <tr><th>No.</th><th>Route</th><th>Date</th><th>Time</th><th>Price</th><th>Seats</th><th></th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(errorHtml, rows);
    }
}
