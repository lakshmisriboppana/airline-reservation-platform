package http;

import com.sun.net.httpserver.HttpExchange;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.util.Collection;
import java.util.Map;

public class SearchHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }
        User user = currentUser(exchange);
        Map<String, String> q = queryParams(exchange);
        String origin = q.get("origin");
        String destination = q.get("destination");
        String date = q.get("date");

        boolean hasQuery = q.containsKey("origin") || q.containsKey("destination") || q.containsKey("date");
        Collection<Flight> results = hasQuery
            ? DataStore.get().searchFlights(origin, destination, date)
            : DataStore.get().allFlights();

        sendHtml(exchange, 200, Html.page("Search Flights", user, renderPage(origin, destination, date, results, user)));
    }

    private String renderPage(String origin, String destination, String date, Collection<Flight> flights, User user) {
        StringBuilder rows = new StringBuilder();
        for (Flight f : flights) {
            String bookAction = user == null
                ? "<a class=\"btn secondary\" href=\"/login\">Login to book</a>"
                : """
                  <form class="inline" method="POST" action="/book">
                    <input type="hidden" name="flightId" value="%d">
                    <input type="number" name="seats" min="1" max="%d" value="1" style="width:70px;display:inline-block;">
                    <button type="submit" %s>Book</button>
                  </form>
                  """.formatted(f.getId(), Math.max(f.getSeatsAvailable(), 1),
                        f.getSeatsAvailable() <= 0 ? "disabled" : "");

            rows.append("""
                <tr>
                  <td>%s</td>
                  <td>%s &rarr; %s</td>
                  <td>%s</td>
                  <td>%s - %s</td>
                  <td>&#8377;%s</td>
                  <td>%d</td>
                  <td>%s</td>
                </tr>
                """.formatted(
                    Html.escape(f.getFlightNumber()),
                    Html.escape(f.getOrigin()), Html.escape(f.getDestination()),
                    Html.escape(f.getDate()),
                    Html.escape(f.getDepartureTime()), Html.escape(f.getArrivalTime()),
                    f.getPrice().toPlainString(),
                    f.getSeatsAvailable(),
                    bookAction
                ));
        }
        if (flights.isEmpty()) {
            rows.append("<tr><td colspan=\"7\" class=\"muted\">No flights found.</td></tr>");
        }

        return """
            <div class="card">
              <h2>Search Flights</h2>
              <form method="GET" action="/search">
                <div class="grid-2">
                  <div>
                    <label>Origin</label>
                    <input type="text" name="origin" value="%s" placeholder="e.g. Chennai">
                  </div>
                  <div>
                    <label>Destination</label>
                    <input type="text" name="destination" value="%s" placeholder="e.g. Delhi">
                  </div>
                </div>
                <label>Date</label>
                <input type="date" name="date" value="%s">
                <div style="margin-top:18px;">
                  <button type="submit">Search</button>
                  <a class="btn secondary" href="/search">Reset</a>
                </div>
              </form>
            </div>
            <div class="card">
              <h3>Available Flights</h3>
              <table>
                <thead>
                  <tr><th>No.</th><th>Route</th><th>Date</th><th>Time</th><th>Price</th><th>Seats</th><th></th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(
                Html.escape(origin == null ? "" : origin),
                Html.escape(destination == null ? "" : destination),
                Html.escape(date == null ? "" : date),
                rows
            );
    }
}
