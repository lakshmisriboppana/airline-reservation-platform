package http;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.User;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseHandler implements HttpHandler {

    @Override
    public final void handle(HttpExchange exchange) throws IOException {
        try {
            doHandle(exchange);
        } catch (Exception e) {
            e.printStackTrace();
            sendHtml(exchange, 500, "<h1>500 - Internal Server Error</h1><pre>" + e + "</pre>");
        }
    }

    protected abstract void doHandle(HttpExchange exchange) throws Exception;

    // ---- request helpers ----

    protected Map<String, String> parseForm(HttpExchange exchange) throws IOException {
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes(), StandardCharsets.UTF_8);
        return parseQuery(body);
    }

    protected Map<String, String> parseQuery(String query) {
        Map<String, String> map = new HashMap<>();
        if (query == null || query.isBlank()) return map;
        for (String pair : query.split("&")) {
            if (pair.isBlank()) continue;
            String[] kv = pair.split("=", 2);
            String key = URLDecoder.decode(kv[0], StandardCharsets.UTF_8);
            String val = kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "";
            map.put(key, val);
        }
        return map;
    }

    protected Map<String, String> queryParams(HttpExchange exchange) {
        return parseQuery(exchange.getRequestURI().getRawQuery());
    }

    protected String getCookie(HttpExchange exchange, String name) {
        java.util.List<String> headers = exchange.getRequestHeaders().get("Cookie");
        if (headers == null) return null;
        for (String header : headers) {
            for (String part : header.split(";")) {
                String[] kv = part.trim().split("=", 2);
                if (kv.length == 2 && kv[0].equals(name)) return kv[1];
            }
        }
        return null;
    }

    protected User currentUser(HttpExchange exchange) {
        String token = getCookie(exchange, SessionManager.COOKIE_NAME);
        return SessionManager.get().getUser(token);
    }

    // ---- response helpers ----

    protected void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void redirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    protected void setSessionCookie(HttpExchange exchange, String token) {
        exchange.getResponseHeaders().add("Set-Cookie",
            SessionManager.COOKIE_NAME + "=" + token + "; Path=/; HttpOnly");
    }

    protected void clearSessionCookie(HttpExchange exchange) {
        exchange.getResponseHeaders().add("Set-Cookie",
            SessionManager.COOKIE_NAME + "=; Path=/; Max-Age=0; HttpOnly");
    }

    protected boolean requireAdmin(HttpExchange exchange, User user) throws IOException {
        if (user == null) { redirect(exchange, "/login"); return false; }
        if (user.getRole() != User.Role.ADMIN) { sendHtml(exchange, 403, "<h1>403 Forbidden</h1>"); return false; }
        return true;
    }

    protected boolean requireLogin(HttpExchange exchange, User user) throws IOException {
        if (user == null) { redirect(exchange, "/login"); return false; }
        return true;
    }
}
