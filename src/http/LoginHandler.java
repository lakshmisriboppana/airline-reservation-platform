package http;

import com.sun.net.httpserver.HttpExchange;
import model.User;
import store.DataStore;
import util.Html;

import java.util.Map;

public class LoginHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();

        if (method.equalsIgnoreCase("GET")) {
            Map<String, String> q = queryParams(exchange);
            String error = q.get("error");
            sendHtml(exchange, 200, Html.page("Login", currentUser(exchange), renderForm(error)));
            return;
        }

        if (method.equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            String username = form.getOrDefault("username", "").trim();
            String password = form.getOrDefault("password", "");
            User user = DataStore.get().authenticate(username, password);
            if (user == null) {
                redirect(exchange, "/login?error=" + java.net.URLEncoder.encode("Invalid username or password", "UTF-8"));
                return;
            }
            String token = SessionManager.get().createSession(user);
            setSessionCookie(exchange, token);
            if (user.getRole() == User.Role.ADMIN) {
                DataStore.get().logAction(user.getUsername(), "Logged in");
            }
            redirect(exchange, user.getRole() == User.Role.ADMIN ? "/admin" : "/search");
            return;
        }

        sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
    }

    private String renderForm(String error) {
        String errorHtml = (error == null || error.isBlank()) ? "" :
            "<div class=\"msg-error\">" + Html.escape(error) + "</div>";
        return """
            <div class="card" style="max-width:420px;margin:0 auto;">
              <h2>Login</h2>
              %s
              <form method="POST" action="/login">
                <label>Username</label>
                <input type="text" name="username" required>
                <label>Password</label>
                <input type="password" name="password" required>
                <div style="margin-top:18px;">
                  <button type="submit">Login</button>
                </div>
              </form>
              <p class="muted" style="margin-top:16px;">No account? <a href="/register">Register here</a></p>
            </div>
            """.formatted(errorHtml);
    }
}
