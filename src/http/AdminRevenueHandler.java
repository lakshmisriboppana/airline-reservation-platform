package http;

import com.sun.net.httpserver.HttpExchange;
import model.Flight;
import model.User;
import store.DataStore;
import util.Html;

import java.math.BigDecimal;
import java.util.Map;

public class AdminRevenueHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        BigDecimal total = DataStore.get().totalRevenue();
        Map<Integer, BigDecimal> byFlight = DataStore.get().revenueByFlight();
        sendHtml(exchange, 200, Html.page("Revenue Report", user, renderPage(total, byFlight)));
    }

    private String renderPage(BigDecimal total, Map<Integer, BigDecimal> byFlight) {
        StringBuilder rows = new StringBuilder();
        for (Map.Entry<Integer, BigDecimal> entry : byFlight.entrySet()) {
            Flight f = DataStore.get().getFlight(entry.getKey());
            String label = f == null
                ? "(flight #" + entry.getKey() + ", removed)"
                : Html.escape(f.getFlightNumber()) + " &mdash; " + Html.escape(f.getOrigin()) + " &rarr; " + Html.escape(f.getDestination());
            rows.append("""
                <tr>
                  <td>%s</td>
                  <td>&#8377;%s</td>
                </tr>
                """.formatted(label, entry.getValue().toPlainString()));
        }
        if (byFlight.isEmpty()) {
            rows.append("<tr><td colspan=\"2\" class=\"muted\">No confirmed bookings yet.</td></tr>");
        }

        return """
            <p class="muted"><a href="/admin">&larr; Back to Admin Dashboard</a></p>
            <div class="card">
              <h2>Revenue Report</h2>
              <p class="muted" style="margin:0;">Total Revenue (confirmed bookings only)</p>
              <p class="stat">&#8377;%s</p>
            </div>
            <div class="card">
              <h3>Revenue by Flight</h3>
              <table>
                <thead>
                  <tr><th>Flight</th><th>Revenue</th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(total.toPlainString(), rows);
    }
}
