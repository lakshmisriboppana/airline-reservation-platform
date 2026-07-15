package http;

import com.sun.net.httpserver.HttpExchange;
import model.AuditEntry;
import model.User;
import store.DataStore;
import util.Html;

import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminActivityLogHandler extends BaseHandler {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        User user = currentUser(exchange);
        if (!requireAdmin(exchange, user)) return;
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }

        List<AuditEntry> log = DataStore.get().auditLog();
        sendHtml(exchange, 200, Html.page("Admin Activity Log", user, renderPage(log)));
    }

    private String renderPage(List<AuditEntry> log) {
        StringBuilder rows = new StringBuilder();
        for (AuditEntry e : log) {
            rows.append("""
                <tr>
                  <td>%s</td>
                  <td>%s</td>
                  <td>%s</td>
                </tr>
                """.formatted(
                    e.getTimestamp().format(FMT),
                    Html.escape(e.getAdminUsername()),
                    Html.escape(e.getAction())
                ));
        }
        if (log.isEmpty()) {
            rows.append("<tr><td colspan=\"3\" class=\"muted\">No admin activity recorded yet.</td></tr>");
        }

        return """
            <p class="muted"><a href="/admin">&larr; Back to Admin Dashboard</a></p>
            <div class="card">
              <h2>Admin Activity Log</h2>
              <p class="muted">A running record of what every admin has done &mdash; logins, flights added,
              flights deleted &mdash; so anyone taking over the role can see what's already been handled.</p>
              <table>
                <thead>
                  <tr><th>When</th><th>Admin</th><th>Action</th></tr>
                </thead>
                <tbody>
                  %s
                </tbody>
              </table>
            </div>
            """.formatted(rows);
    }
}
