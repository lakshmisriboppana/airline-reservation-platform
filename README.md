# Airline Reservation System — Plain Java Version

No Tomcat, no Servlet API, no JDBC/MySQL. Just the JDK's built-in HTTP
server (`com.sun.net.httpserver`) and an in-memory `DataStore`. Two roles:
USER and ADMIN, via a simple cookie-based session.

## Requirements
- JDK 17+ (uses `com.sun.net.httpserver`, text blocks). Tested on JDK 21.

## Build & Run

**macOS / Linux:**
```bash
find src -name "*.java" > sources.txt
javac -d out @sources.txt
java -cp out Main 8080
```

**Windows (Command Prompt):**
```bat
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out Main 8080
```

**Windows (PowerShell):**
```powershell
Get-ChildItem -Recurse -Filter *.java -Path src | ForEach-Object { $_.FullName } | Out-File -Encoding ascii sources.txt
javac -d out @sources.txt
java -cp out Main 8080
```

`find src -name "*.java"` is a Unix-only command — on Windows it's a
different program (`find.exe` is a text search tool, not a file finder),
so it silently produces an empty or wrong `sources.txt` and `javac` only
compiles whatever partial list it gets, leading to "cannot find symbol"
errors for classes that do exist on disk. The `dir /s /b` or
`Get-ChildItem -Recurse` commands above are the Windows equivalents.

Then open http://localhost:8080/

An admin account (`admin` / `admin123`) is seeded in `DataStore` so there's
a way in to the admin dashboard on first run — it's just not advertised
anywhere in the UI. Change or remove it in `DataStore.seedData()` if you'd
rather not ship a default credential. New user accounts (role USER) are
created via the Register page.

## Project layout
```
src/
  Main.java                    # starts HttpServer, wires all routes
  model/                       # User, Flight, Booking, AuditEntry (plain POJOs)
  store/DataStore.java         # single in-memory "database" — HashMap-backed,
                                # thread-safe, replaces the DB/DAO layer entirely
  http/
    BaseHandler.java           # shared request/response/cookie/session helpers
    SessionManager.java        # token -> User map (replaces HttpSession)
    HomeHandler.java           # landing page: intro + "how to book" walkthrough
    LoginHandler / RegisterHandler / LogoutHandler
    SearchHandler / BookHandler / MyBookingsHandler / CancelBookingHandler
    AdminDashboardHandler      # admin hub: stats + links to the pages below
    AdminFlightsHandler        # add/delete flights, one page (admin only)
    AdminPassengersHandler     # every passenger's bookings, one page (admin only)
    AdminRevenueHandler        # total revenue + revenue by flight (admin only)
    AdminActivityLogHandler    # what admins have done so far (admin only)
  util/Html.java                # page shell (beige/black/white theme), escaping
```

## What's new in this revision
1. **Theme** — beige/black/white palette throughout (`util/Html.java` CSS
   variables); no blues/reds anywhere, including buttons.
2. **Home page** (`/`) — title, description of the app, and a walkthrough
   of the booking flow. Since there's no live screenshot pipeline in this
   environment, the walkthrough is an inline SVG "wireframe mockup" with
   numbered steps (Search → Compare → Choose seats → Confirmed) plus a
   plain-text recap underneath.
3. **No demo credentials shown in the UI** — the login page no longer
   prints `admin / admin123`. The seeded admin account still exists under
   the hood (see above) so there's a way to reach the admin dashboard.
4. **Admin dashboard** (`/admin`) — a hub page with flight/booking/revenue
   counts and cards linking to:
   - `/admin/flights` — add or delete flights, all on one page
   - `/admin/passengers` — every booking, across every passenger, one page
   - `/admin/revenue` — total revenue + a breakdown by flight
5. **Admin activity log** (`/admin/activity-log`) — a running, timestamped
   record of what each admin has done (logins, flights added, flights
   deleted), sorted most-recent-first. Since multiple people may hold the
   admin role over time, this acts like a handover report so a new admin
   can see what's already been done. Logged via `DataStore.logAction(...)`,
   called from `LoginHandler` and `AdminFlightsHandler`.

## Notes on the in-memory design (carried over)
- **No JDBC/MySQL**: `DataStore` holds everything in `ConcurrentHashMap`s /
  `CopyOnWriteArrayList`. Seat-decrement + booking-creation is
  `synchronized` to stay atomic — this replaces the DB transaction that
  the JDBC version used.
- **No Servlets/JSP**: routes are plain `HttpHandler`s registered with
  `HttpServer.createContext(...)`; pages are built with Java text-block
  HTML templates in `util.Html` instead of JSP.
- **Sessions**: a random UUID token is set as a cookie (`SESSIONID`) and
  mapped to the logged-in `User` in `SessionManager`.
- **Money**: still `BigDecimal`.
- **All data resets on restart** — the deliberate trade-off of being
  fully in-memory.

## Everything implemented
- Home page with app description and booking walkthrough
- Register / Login / Logout
- Search flights (filter by origin/destination/date) — public; booking
  requires login
- Book a flight (seat count validated against availability)
- View my bookings + cancel (returns seats to inventory)
- Admin dashboard with live stats
- Admin: add/delete flights (one page)
- Admin: passenger details across all bookings (one page)
- Admin: revenue report, total + by flight (one page)
- Admin: activity log / handover report of admin actions (one page)
- Role-based access: non-admins get 403 on `/admin*`; anonymous users are
  redirected to `/login`
