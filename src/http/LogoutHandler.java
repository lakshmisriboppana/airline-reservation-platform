package http;

import com.sun.net.httpserver.HttpExchange;

public class LogoutHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        String token = getCookie(exchange, SessionManager.COOKIE_NAME);
        SessionManager.get().invalidate(token);
        clearSessionCookie(exchange);
        redirect(exchange, "/login");
    }
}
