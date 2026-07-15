package http;

import com.sun.net.httpserver.HttpExchange;
import model.User;
import util.Html;

public class HomeHandler extends BaseHandler {
    @Override
    protected void doHandle(HttpExchange exchange) throws Exception {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            sendHtml(exchange, 405, "<h1>405 Method Not Allowed</h1>");
            return;
        }
        User user = currentUser(exchange);
        sendHtml(exchange, 200, Html.page("Welcome", user, renderPage(user)));
    }

    private String renderPage(User user) {
        String cta = user == null
            ? """
              <a class="btn" href="/register">Create an Account</a>
              <a class="btn secondary" href="/login">Login</a>
              <a class="btn secondary" href="/search">Browse Flights</a>
              """
            : """
              <a class="btn" href="/search">Search Flights</a>
              <a class="btn secondary" href="/my-bookings">My Bookings</a>
              """;

        return """
            <div class="card">
              <h1>Airline Reservation &amp; Revenue Management</h1>
              <p>Search flights by route and date, book seats in a couple of clicks,
              and manage your bookings any time. Airline staff get a dedicated
              dashboard to manage flight inventory, review passengers, and track
              revenue.</p>
              <div style="margin-top:16px;">
                %s
              </div>
            </div>

            <div class="card">
              <h2>How to Book a Flight</h2>
              <p class="muted">A quick walkthrough of the booking flow, step by step.</p>
              %s
            </div>
            """.formatted(cta, howToBookGuide());
    }

    /** A simple annotated wireframe (SVG) walking through the booking flow,
     *  standing in for an app screenshot since no live capture is available. */
    private String howToBookGuide() {
        return """
            <svg viewBox="0 0 900 320" xmlns="http://www.w3.org/2000/svg" style="width:100%%;height:auto;border:1px solid var(--border);border-radius:8px;background:#fff;">
              <!-- Step 1: Search bar -->
              <g>
                <rect x="20" y="20" width="200" height="80" rx="8" fill="#f3ecdd" stroke="#1a1a1a"/>
                <text x="30" y="40" font-size="12" fill="#1a1a1a" font-family="sans-serif" font-weight="bold">1. Search</text>
                <rect x="30" y="50" width="180" height="16" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="35" y="62" font-size="10" fill="#726a58" font-family="sans-serif">Origin: Chennai</text>
                <rect x="30" y="72" width="180" height="16" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="35" y="84" font-size="10" fill="#726a58" font-family="sans-serif">Destination: Delhi</text>
              </g>
              <line x1="220" y1="60" x2="255" y2="60" stroke="#1a1a1a" stroke-width="2" marker-end="url(#arrow)"/>

              <!-- Step 2: Results list -->
              <g>
                <rect x="260" y="20" width="220" height="90" rx="8" fill="#f3ecdd" stroke="#1a1a1a"/>
                <text x="270" y="40" font-size="12" fill="#1a1a1a" font-family="sans-serif" font-weight="bold">2. Compare Results</text>
                <rect x="270" y="50" width="200" height="14" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="275" y="61" font-size="9" fill="#726a58" font-family="sans-serif">AI101 Chennai to Delhi Rs.4999</text>
                <rect x="270" y="68" width="200" height="14" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="275" y="79" font-size="9" fill="#726a58" font-family="sans-serif">AI202 Chennai to Delhi Rs.5499</text>
                <rect x="270" y="86" width="200" height="14" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="275" y="97" font-size="9" fill="#726a58" font-family="sans-serif">AI303 Chennai to Delhi Rs.4599</text>
              </g>
              <line x1="480" y1="60" x2="515" y2="60" stroke="#1a1a1a" stroke-width="2" marker-end="url(#arrow)"/>

              <!-- Step 3: Choose seats and book -->
              <g>
                <rect x="520" y="20" width="180" height="90" rx="8" fill="#f3ecdd" stroke="#1a1a1a"/>
                <text x="530" y="40" font-size="12" fill="#1a1a1a" font-family="sans-serif" font-weight="bold">3. Choose Seats</text>
                <rect x="530" y="50" width="60" height="18" rx="3" fill="#fff" stroke="#ddd0b0"/>
                <text x="535" y="63" font-size="10" fill="#726a58" font-family="sans-serif">Seats: 2</text>
                <rect x="530" y="74" width="80" height="22" rx="4" fill="#1a1a1a"/>
                <text x="542" y="89" font-size="11" fill="#fff" font-family="sans-serif">Book</text>
              </g>
              <line x1="700" y1="60" x2="735" y2="60" stroke="#1a1a1a" stroke-width="2" marker-end="url(#arrow)"/>

              <!-- Step 4: Confirmation -->
              <g>
                <rect x="740" y="20" width="140" height="90" rx="8" fill="#f3ecdd" stroke="#1a1a1a"/>
                <text x="750" y="40" font-size="12" fill="#1a1a1a" font-family="sans-serif" font-weight="bold">4. Confirmed</text>
                <circle cx="810" cy="65" r="14" fill="#fff" stroke="#1a1a1a"/>
                <path d="M803 65 l5 5 l10 -12" stroke="#1a1a1a" stroke-width="2" fill="none"/>
                <text x="750" y="95" font-size="9" fill="#726a58" font-family="sans-serif">Booking added to</text>
                <text x="750" y="105" font-size="9" fill="#726a58" font-family="sans-serif">My Bookings</text>
              </g>

              <!-- caption row -->
              <text x="20" y="150" font-size="11" fill="#726a58" font-family="sans-serif">Tip: you can filter by date too, and cancel any confirmed booking from</text>
              <text x="20" y="165" font-size="11" fill="#726a58" font-family="sans-serif">the "My Bookings" page — seats are returned to inventory automatically.</text>

              <rect x="20" y="190" width="860" height="110" rx="8" fill="#fff" stroke="#ddd0b0"/>
              <text x="35" y="212" font-size="12" font-weight="bold" fill="#1a1a1a" font-family="sans-serif">Steps in short:</text>
              <text x="35" y="232" font-size="11" fill="#1a1a1a" font-family="sans-serif">1. Go to "Search Flights" and enter an origin, destination, and/or date.</text>
              <text x="35" y="250" font-size="11" fill="#1a1a1a" font-family="sans-serif">2. Compare available flights, prices, and remaining seats.</text>
              <text x="35" y="268" font-size="11" fill="#1a1a1a" font-family="sans-serif">3. Pick the number of seats and click "Book" (login required).</text>
              <text x="35" y="286" font-size="11" fill="#1a1a1a" font-family="sans-serif">4. Manage or cancel bookings any time from "My Bookings".</text>

              <defs>
                <marker id="arrow" markerWidth="10" markerHeight="10" refX="6" refY="3" orient="auto" markerUnits="strokeWidth">
                  <path d="M0,0 L0,6 L6,3 z" fill="#1a1a1a"/>
                </marker>
              </defs>
            </svg>
            """;
    }
}
