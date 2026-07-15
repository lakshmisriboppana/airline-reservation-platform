package util;

import model.User;

public class Html {

    public static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }

    /** Wraps body content in a full HTML page with shared styling + nav bar. */
    public static String page(String title, User currentUser, String bodyHtml) {
        String nav = buildNav(currentUser);
        return """
            <!DOCTYPE html>
            <html lang="en">
            <head>
            <meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>%s | Airline Reservation</title>
            <style>
              :root {
                --bg:#f3ecdd;         /* beige page background */
                --card:#ffffff;       /* white cards */
                --border:#ddd0b0;     /* beige border */
                --text:#1a1a1a;       /* near-black text */
                --muted:#726a58;      /* muted beige-brown */
                --brand:#1a1a1a;      /* black header / primary buttons */
                --accent:#e9dfc4;     /* light beige secondary surface */
              }
              * { box-sizing: border-box; }
              body { font-family: -apple-system, Segoe UI, Roboto, Helvetica, Arial, sans-serif; margin:0; background:var(--bg); color:var(--text); }
              header { background:var(--brand); color:#fff; padding:14px 24px; display:flex; align-items:center; justify-content:space-between; border-bottom:3px solid var(--accent); }
              header a { color:#fff; text-decoration:none; font-weight:600; margin-left:16px; }
              header .brand { font-size:18px; font-weight:700; margin:0; color:#fff; }
              main { max-width:900px; margin:32px auto; padding:0 16px; }
              .card { background:var(--card); border:1px solid var(--border); border-radius:10px; padding:24px; margin-bottom:20px; }
              h1,h2,h3 { margin-top:0; }
              table { width:100%%; border-collapse:collapse; }
              th, td { text-align:left; padding:10px 8px; border-bottom:1px solid var(--border); font-size:14px; }
              th { color:var(--muted); font-weight:600; }
              form.inline { display:inline; }
              label { display:block; font-size:13px; color:var(--muted); margin:10px 0 4px; }
              input, select { width:100%%; padding:9px 10px; border:1px solid var(--border); border-radius:6px; font-size:14px; background:#fff; color:var(--text); }
              button, .btn { background:var(--brand); color:#fff; border:1px solid var(--brand); padding:9px 16px; border-radius:6px; font-size:14px; cursor:pointer; text-decoration:none; display:inline-block; }
              button.secondary, .btn.secondary { background:var(--accent); color:var(--text); border:1px solid var(--border); }
              button.danger { background:#fff; color:var(--text); border:1px solid var(--brand); }
              .msg-error { background:#fff; border:1px solid var(--text); color:var(--text); padding:10px 14px; border-radius:6px; margin-bottom:16px; font-size:14px; }
              .msg-ok { background:var(--accent); color:var(--text); padding:10px 14px; border-radius:6px; margin-bottom:16px; font-size:14px; }
              .muted { color:var(--muted); font-size:13px; }
              .grid-2 { display:grid; grid-template-columns:1fr 1fr; gap:12px; }
              .grid-3 { display:grid; grid-template-columns:repeat(3, 1fr); gap:16px; }
              @media (max-width:700px){ .grid-2, .grid-3 { grid-template-columns:1fr; } }
              .dash-card { display:block; background:var(--card); border:1px solid var(--border); border-radius:10px; padding:20px; text-decoration:none; color:var(--text); }
              .dash-card:hover { border-color:var(--text); }
              .dash-card h3 { margin:0 0 6px; }
              .stat { font-size:28px; font-weight:700; margin:0; }
            </style>
            </head>
            <body>
            <header>
              <p class="brand">Airline Reservation</p>
              <nav>%s</nav>
            </header>
            <main>
            %s
            </main>
            </body>
            </html>
            """.formatted(escape(title), nav, bodyHtml);
    }

    private static String buildNav(User u) {
        StringBuilder sb = new StringBuilder();
        sb.append("<a href=\"/\">Home</a>");
        sb.append("<a href=\"/search\">Search Flights</a>");
        if (u == null) {
            sb.append("<a href=\"/login\">Login</a>");
            sb.append("<a href=\"/register\">Register</a>");
        } else {
            if (u.getRole() == User.Role.ADMIN) {
                sb.append("<a href=\"/admin\">Admin Dashboard</a>");
            } else {
                sb.append("<a href=\"/my-bookings\">My Bookings</a>");
            }
            sb.append("<span class=\"muted\" style=\"margin-left:16px;color:#f3ecdd;\">Hi, ")
              .append(escape(u.getUsername())).append("</span>");
            sb.append("<a href=\"/logout\">Logout</a>");
        }
        return sb.toString();
    }
}
