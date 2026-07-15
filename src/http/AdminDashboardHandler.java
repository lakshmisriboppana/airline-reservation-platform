package http;

import com.sun.net.httpserver.HttpExchange;
import model.User;
import store.DataStore;
import util.Html;

public class AdminDashboardHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        int flightCount = DataStore.get().allFlights().size();
        int bookingCount = DataStore.get().allBookings().size();
        String revenue = DataStore.get().totalRevenue().toPlainString();

        sendHtml(exchange, 200, Html.page("Admin Dashboard", user, renderPage(flightCount, bookingCount, revenue)));
    }

    private String renderPage(int flightCount, int bookingCount, String revenue) {
        return """
            <div class="card">
              <h1>Admin Dashboard</h1>
              <p class="muted">Manage flights, review passengers, and track revenue for the airline.</p>
              <div class="grid-3" style="margin-top:8px;">
                <div class="card" style="margin-bottom:0;">
                  <p class="muted" style="margin:0;">Active Flights</p>
                  <p class="stat">%d</p>
                </div>
                <div class="card" style="margin-bottom:0;">
                  <p class="muted" style="margin:0;">Total Bookings</p>
                  <p class="stat">%d</p>
                </div>
                <div class="card" style="margin-bottom:0;">
                  <p class="muted" style="margin:0;">Total Revenue</p>
                  <p class="stat">&#8377;%s</p>
                </div>
              </div>
            </div>

            <div class="grid-2">
              <a class="dash-card" href="/admin/flights">
                <h3>Manage Flights</h3>
                <p class="muted">Add new flights or delete existing ones, all in one page.</p>
              </a>
              <a class="dash-card" href="/admin/passengers">
                <h3>Passenger Details</h3>
                <p class="muted">View every passenger's bookings across all flights.</p>
              </a>
              <a class="dash-card" href="/admin/revenue">
                <h3>Revenue Report</h3>
                <p class="muted">Total revenue and a breakdown by flight.</p>
              </a>
              <a class="dash-card" href="/admin/activity-log">
                <h3>Admin Activity Log</h3>
                <p class="muted">See what admins on this account have done so far &mdash; useful when handing off the role.</p>
              </a>
            </div>
            """.formatted(flightCount, bookingCount, revenue);
    }
}
