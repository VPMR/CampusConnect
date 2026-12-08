import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/events")
public class EventsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        HttpSession session = request.getSession(false);
        boolean isAdmin = session != null
                && Boolean.TRUE.equals(session.getAttribute("isAdmin"));

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "SELECT e.event_id, e.event_name, e.event_date, e.venue, "
                     + "e.description, e.capacity, (SELECT COUNT(*) FROM "
                     + "student_registrations r WHERE r.event_id = e.event_id "
                     + "AND r.status = 'CONFIRMED') AS taken "
                     + "FROM events e ORDER BY e.event_date");
             ResultSet rs = ps.executeQuery()) {

            var out = response.getWriter();

            out.println("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Campus Connect | Explore Events</title>

                <style>
                :root {
                    --navy: #0b1228;
                    --purple: #6257f5;
                    --text: #17213b;
                    --muted: #69738b;
                    --border: #e5e8f2;
                }

                * {
                    margin: 0;
                    padding: 0;
                    box-sizing: border-box;
                }

                html {
                    scroll-behavior: smooth;
                }

                body {
                    font-family: "Segoe UI", Arial, sans-serif;
                    background: #f8f9ff;
                    color: var(--text);
                    line-height: 1.7;
                }

                a {
                    text-decoration: none;
                }

                nav {
                    min-height: 74px;
                    padding: 14px 7%;
                    display: flex;
                    align-items: center;
                    justify-content: space-between;
                    gap: 15px;
                    flex-wrap: wrap;
                    background: white;
                    border-bottom: 1px solid var(--border);
                    position: sticky;
                    top: 0;
                    z-index: 10;
                }

                .logo {
                    color: var(--navy);
                    font-size: 23px;
                    font-weight: 800;
                    letter-spacing: -.7px;
                }

                .logo span {
                    color: var(--purple);
                }

                .nav-links {
                    display: flex;
                    gap: 23px;
                    align-items: center;
                    flex-wrap: wrap;
                }

                .nav-links a {
                    color: #525c74;
                    font-size: 14px;
                    font-weight: 600;
                }

                .nav-links a:hover {
                    color: var(--purple);
                }

                .nav-button {
                    background: var(--purple);
                    color: white !important;
                    padding: 10px 16px;
                    border-radius: 9px;
                }

                .hero {
                    padding: 75px 7% 80px;
                    color: white;
                    background:
                        radial-gradient(circle at 85% 15%, #6558e955, transparent 35%),
                        linear-gradient(120deg, #091126, #18244b);
                }

                .eyebrow {
                    display: inline-block;
                    padding: 5px 12px;
                    border: 1px solid #ffffff35;
                    border-radius: 30px;
                    color: #d2ceff;
                    font-size: 12px;
                    font-weight: 700;
                    letter-spacing: 1px;
                    margin-bottom: 18px;
                }

                .hero h1 {
                    font-size: clamp(36px, 5vw, 56px);
                    line-height: 1.2;
                    letter-spacing: -1.5px;
                    margin-bottom: 16px;
                }

                .hero h1 span {
                    color: #aaa3ff;
                }

                .hero p {
                    max-width: 610px;
                    color: #c6cee1;
                    font-size: 16px;
                }

                .hero-link {
                    display: inline-block;
                    margin-top: 25px;
                    color: white;
                    border: 1px solid #ffffff55;
                    padding: 10px 16px;
                    border-radius: 9px;
                    font-size: 13px;
                    font-weight: 600;
                }

                main {
                    width: 100%;
                    max-width: 1400px;
                    margin: 0 auto;
                    padding: 52px 5% 80px;
                }

                .section-heading {
                    margin-bottom: 28px;
                }

                .section-heading .kicker {
                    color: var(--purple);
                    font-size: 12px;
                    font-weight: 800;
                    letter-spacing: 1.5px;
                    text-transform: uppercase;
                    margin-bottom: 5px;
                }

                .section-heading h2 {
                    font-size: 30px;
                    letter-spacing: -.7px;
                }

                .section-heading p {
                    color: var(--muted);
                    font-size: 14px;
                    margin-top: 4px;
                }

                /* Desktop: three event cards per row */
                .event-grid {
                    display: grid !important;
                    grid-template-columns: repeat(3, minmax(0, 1fr)) !important;
                    gap: 24px;
                    width: 100%;
                    align-items: stretch;
                }

                .event {
                    display: flex;
                    flex-direction: column;
                    width: 100%;
                    min-width: 0;
                    margin: 0;
                    background: white;
                    border: 1px solid var(--border);
                    border-radius: 16px;
                    overflow: hidden;
                    box-shadow: 0 5px 22px #17213b08;
                    transition: transform .2s, box-shadow .2s;
                }

                .event:hover {
                    transform: translateY(-4px);
                    box-shadow: 0 15px 35px #17213b12;
                }

                .event-top {
                    height: 7px;
                    flex-shrink: 0;
                    background: linear-gradient(90deg, #6257f5, #a49cff);
                }

                .event-content {
                    display: flex;
                    flex-direction: column;
                    flex: 1;
                    padding: 24px;
                    min-width: 0;
                }

                .event-label {
                    display: inline-block;
                    align-self: flex-start;
                    background: #f0efff;
                    color: #5549df;
                    padding: 4px 10px;
                    border-radius: 6px;
                    font-size: 11px;
                    font-weight: 800;
                    letter-spacing: .5px;
                    margin-bottom: 15px;
                }

                .event h2 {
                    font-size: 21px;
                    line-height: 1.4;
                    margin-bottom: 18px;
                    overflow-wrap: anywhere;
                }

                .event-meta {
                    display: flex;
                    align-items: flex-start;
                    gap: 10px;
                    color: #525e77;
                    font-size: 13px;
                    margin: 6px 0;
                    min-width: 0;
                }

                .event-meta strong {
                    color: var(--text);
                    min-width: 55px;
                    flex-shrink: 0;
                }

                .event-meta span {
                    min-width: 0;
                    overflow-wrap: anywhere;
                }

                .description {
                    color: var(--muted);
                    font-size: 13px;
                    margin: 17px 0 22px;
                    padding-top: 15px;
                    border-top: 1px solid #edf0f7;
                    overflow-wrap: anywhere;
                    white-space: pre-wrap;
                }

                .event-action {
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    margin-top: auto;
                    padding: 12px 14px;
                    border-radius: 9px;
                    background: var(--purple);
                    color: white;
                    font-size: 13px;
                    font-weight: 700;
                    text-align: center;
                    transition: background .2s;
                }

                .event-head { display: flex; align-items: center; gap: 14px; margin-bottom: 18px; }
                .date-box {
                    width: 58px; padding: 7px 0 8px; border-radius: 12px;
                    background: #f0efff; color: #5549df; text-align: center; line-height: 1.15;
                }
                .date-box b { display: block; font-size: 23px; }
                .date-box span { font-size: 12px; font-weight: 700; }
                .event-day { color: var(--muted); font-size: 14px; font-weight: 600; }
                .event-id { font-size: 12px; color: var(--muted); margin-bottom: 8px; }
                .seat-bar { height: 6px; border-radius: 6px; background: #eceef6; margin: 8px 0 2px; overflow: hidden; }
                .seat-bar i { display: block; height: 100%; background: var(--purple); border-radius: 6px; }
                .seat-bar.full i { background: #d97706; }

                .event-action:hover {
                    background: #4d43dc;
                }

                .admin-actions {
                    display: flex;
                    gap: 10px;
                    margin-top: 12px;
                }

                .edit-button,
                .delete-button {
                    flex: 1;
                    text-align: center;
                    padding: 10px;
                    border: 0;
                    border-radius: 8px;
                    font-weight: 700;
                    font-size: 13px;
                    cursor: pointer;
                }

                .edit-button {
                    background: #e9e7ff;
                    color: #5145d9;
                }

                .delete-button {
                    width: 100%;
                    background: #fee2e2;
                    color: #b91c1c;
                }

                .admin-actions form {
                    flex: 1;
                    margin: 0;
                }

                .empty-state {
                    grid-column: 1 / -1;
                    background: white;
                    border: 1px dashed #cfd3e6;
                    border-radius: 16px;
                    padding: 50px 20px;
                    text-align: center;
                    color: var(--muted);
                }

                .empty-icon {
                    font-size: 38px;
                    margin-bottom: 10px;
                }

                .empty-state h2 {
                    color: var(--text);
                    margin-bottom: 8px;
                }

                .empty-state a {
                    display: inline-block;
                    margin-top: 18px;
                    background: var(--purple);
                    color: white;
                    padding: 10px 17px;
                    border-radius: 9px;
                    font-size: 13px;
                    font-weight: 700;
                }

                footer {
                    background: var(--navy);
                    color: white;
                    padding: 32px 7%;
                    text-align: center;
                }

                footer p {
                    color: #b7c0d4;
                    font-size: 13px;
                    margin-top: 7px;
                }

                /* Tablet: two cards per row */
                @media (max-width: 1000px) {
                    .event-grid {
                        grid-template-columns: repeat(2, minmax(0, 1fr)) !important;
                    }
                }

                /* Phone: one card per row */
                @media (max-width: 600px) {
                    nav {
                        justify-content: center;
                    }

                    .nav-links {
                        justify-content: center;
                        gap: 12px 16px;
                    }

                    .hero {
                        padding: 50px 6%;
                    }

                    main {
                        padding: 38px 6% 60px;
                    }

                    .event-grid {
                        grid-template-columns: minmax(0, 1fr) !important;
                    }

                    .section-heading h2 {
                        font-size: 26px;
                    }
                }
                </style>
                </head>
                <body>

                <nav>
                    <a href="index.html" class="logo">Campus<span>Connect.</span></a>
                    <div class="nav-links">
                        <a href="index.html">Home</a>
                        <a href="events">Events</a>
                        <a href="index.html#features">About</a>
                        <a href="index.html#student-registration">Register</a>
                        <a href="admin.html" class="nav-button">Admin Panel ↗</a>
                    </div>
                </nav>

                <header class="hero">
                    <div class="eyebrow">CAMPUS LIFE, ALL IN ONE PLACE</div>
                    <h1>Discover What's <span>Happening.</span></h1>
                    <p>
                        Explore campus events, find your next opportunity,
                        and be part of experiences that bring students together.
                    </p>
                    <a class="hero-link" href="index.html">← Back to Homepage</a>
                </header>

                <main>
                    <div class="section-heading">
                        <div class="kicker">Find your next experience</div>
                        <h2>Explore Campus Events</h2>
                        <p>Discover events and activities currently listed on Campus Connect.</p>
                    </div>

                    <div class="event-grid">
                """);

            boolean found = false;

            while (rs.next()) {
                found = true;
                int eventId = rs.getInt("event_id");

                String eventName = escape(rs.getString("event_name"));
                String venue = escape(rs.getString("venue"));
                String description = escape(rs.getString("description"));

                out.println("<article class='event'>");
                out.println("<div class='event-top'></div>");
                out.println("<div class='event-content'>");
                java.time.LocalDate day = rs.getDate("event_date").toLocalDate();
                out.println("<div class='event-head'><div class='date-box'><b>"
                        + day.getDayOfMonth() + "</b><span>"
                        + day.format(java.time.format.DateTimeFormatter.ofPattern(
                            "MMM", java.util.Locale.ENGLISH))
                        + "</span></div><div class='event-day'>"
                        + day.format(java.time.format.DateTimeFormatter.ofPattern(
                            "EEEE", java.util.Locale.ENGLISH))
                        + "</div></div>");
                if (isAdmin) {
                    out.println("<p class='event-id'>Event ID: " + eventId + "</p>");
                }
                out.println("<h2>" + eventName + "</h2>");

                out.println("<div class='event-meta'>"
                        + "<strong>Venue</strong><span>" + venue
                        + "</span></div>");

                boolean isFull = false;
                int capacity = rs.getInt("capacity");
                if (!rs.wasNull()) {
                    isFull = rs.getInt("taken") >= capacity;
                    int left = Math.max(0, capacity - rs.getInt("taken"));
                    out.println("<div class='event-meta'><strong>Seats</strong>"
                            + "<span>" + (left > 0
                                ? left + " of " + capacity + " left"
                                : "Full: join the waitlist")
                            + "</span></div><div class='seat-bar"
                            + (left == 0 ? " full" : "") + "'><i style='width:"
                            + Math.min(100, (capacity - left) * 100 / Math.max(1, capacity))
                            + "%'></i></div>");
                } else {
                    out.println("<div class='event-meta'><strong>Seats</strong>"
                            + "<span>Open to everyone</span></div>");
                }

                if (!description.isBlank()) {
                    out.println("<div class='description'>"
                            + description + "</div>");
                }

                out.println("<a class='event-action' "
                        + "href='index.html?event=" + eventId
                        + "#student-registration'>"
                        + (isFull ? "Join the waitlist" : "Register for this event") + " &rarr;</a>");

                if (isAdmin) {
                    out.println("<div class='admin-actions'>");

                    out.println("<a class='edit-button' href='edit-event.html?event_id="
                            + eventId + "'>Edit</a>");

                    out.println("<form method='post' action='delete-event' "
                            + "onsubmit=\"return confirm('Delete this event?');\">");

                    out.println("<input type='hidden' name='event_id' value='"
                            + eventId + "'>");

                    out.println("<button class='delete-button' type='submit'>"
                            + "Delete</button>");

                    out.println("</form>");
                    out.println("</div>");
                }

                out.println("</div>");
                out.println("</article>");
            }

            if (!found) {
                out.println("""
                    <div class='empty-state'>
                        <div class='empty-icon'>🎓</div>
                        <h2>No Events Yet</h2>
                        <p>New campus events will appear here once the admin adds them.</p>
                        <a href="admin.html">Go to Admin Panel</a>
                    </div>
                    """);
            }

            out.println("""
                    </div>
                </main>

                <footer>
                    <a href="index.html" class="logo" style="color:white">
                        Campus<span style="color:#aaa3ff">Connect.</span>
                    </a>
                    <p>Connecting students with campus life. Demo site with sample events.</p>
                    <p>© 2026 Campus Connect. All rights reserved.</p>
                </footer>
                </body>
                </html>
                """);

        } catch (Exception e) {
            log("Unable to load campus events. Error type: "
        + e.getClass().getName()
        + ", message: " + e.getMessage(), e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Unable to load events. Please check the server log.");
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;")
                .replace("'", "&#39;");
    }
}
