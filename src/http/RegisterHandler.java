package http;

import com.sun.net.httpserver.HttpExchange;
import store.DataStore;
import util.Html;

import java.util.Map;

public class RegisterHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        String method = exchange.getRequestMethod();

        if (method.equalsIgnoreCase("GET")) {
            Map<String, String> q = queryParams(exchange);
            sendHtml(exchange, 200, Html.page("Register", currentUser(exchange), renderForm(q.get("error"))));
            return;
        }

        if (method.equalsIgnoreCase("POST")) {
            Map<String, String> form = parseForm(exchange);
            String username = form.getOrDefault("username", "").trim();
            String password = form.getOrDefault("password", "");
            String confirm = form.getOrDefault("confirm", "");

            if (username.isBlank() || password.isBlank()) {
                redirect(exchange, "/register?error=" + enc("Username and password are required"));
                return;
            }
            if (!password.equals(confirm)) {
                redirect(exchange, "/register?error=" + enc("Passwords do not match"));
                return;
            }
            boolean ok = DataStore.get().registerUser(username, password);
            if (!ok) {
                redirect(exchange, "/register?error=" + enc("Username already taken"));
                return;
            }
            redirect(exchange, "/login");
            return;
        }

        sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
    }

    private String enc(String s) throws java.io.UnsupportedEncodingException {
        return java.net.URLEncoder.encode(s, "UTF-8");
    }

    private String renderForm(String error) {
        String errorHtml = (error == null || error.isBlank()) ? "" :
            "<div class=\"msg-error\">" + Html.escape(error) + "</div>";
        return """
            <div class="card" style="max-width:420px;margin:0 auto;">
              <h2>Create Account</h2>
              %s
              <form method="POST" action="/register">
                <label>Username</label>
                <input type="text" name="username" required>
                <label>Password</label>
                <input type="password" name="password" required>
                <label>Confirm Password</label>
                <input type="password" name="confirm" required>
                <div style="margin-top:18px;">
                  <button type="submit">Register</button>
                </div>
              </form>
              <p class="muted" style="margin-top:16px;">Already have an account? <a href="/login">Login</a></p>
            </div>
            """.formatted(errorHtml);
    }
}
