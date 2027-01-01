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

                <link rel="preconnect" href="https://fonts.googleapis.com">
                <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
                <link rel="stylesheet" href="https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=Barlow:wght@300;400;500;600&display=swap">
                <link rel="stylesheet" href="style.css">
                </head>
                <body>

                <nav class="glass-strong">
                    <a href="index.html" class="logo">CampusConnect.</a>
                    <div class="links">
                        <a href="index.html">Home</a>
                        <a href="events">Events</a>
                        <a href="index.html#features">About</a>
                        <a href="index.html#student-registration">Register</a>
                        <a href="admin.html" class="btn small glass-strong">Admin Panel</a>
                    </div>
                </nav>

                <header class="scene hero">
                    <video src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20261218_054310_26f090bf-bf97-45b6-bcc1-47d82c746564.mp4" autoplay loop muted playsinline aria-hidden="true" tabindex="-1"></video>
                    <div>
                        <h1>Discover What's Happening.</h1>
                        <p>
                            Explore campus events, find your next opportunity,
                            and be part of experiences that bring students together.
                        </p>
                        <a class="btn glass-strong" href="index.html"><svg class="icon" aria-hidden="true"><use href="icons.svg#arrow-left"/></svg> Back to Homepage</a>
                    </div>
                </header>

                <main class="section">
                    <div class="section-heading">
                        <h2>Explore Campus Events</h2>
                        <p>Discover events and activities currently listed on Campus Connect.</p>
                    </div>

                    <div class="grid">
                """);

            boolean found = false;

            while (rs.next()) {
                found = true;
                int eventId = rs.getInt("event_id");

                String eventName = escape(rs.getString("event_name"));
                String venue = escape(rs.getString("venue"));
                String description = escape(rs.getString("description"));

                out.println("<article class='event card glass'>");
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

                out.println("<a class='btn glass-strong event-action' "
                        + "href='index.html?event=" + eventId
                        + "#student-registration'>"
                        + (isFull ? "Join the waitlist" : "Register for this event")
                        + " <svg class='icon' aria-hidden='true'><use href='icons.svg#arrow-up-right'/></svg></a>");

                if (isAdmin) {
                    out.println("<div class='admin-actions'>");

                    out.println("<a class='btn small glass-strong' href='edit-event.html?event_id="
                            + eventId + "'>Edit</a>");

                    out.println("<form method='post' action='delete-event' "
                            + "onsubmit=\"return confirm('Delete this event?');\">");

                    out.println("<input type='hidden' name='event_id' value='"
                            + eventId + "'>");

                    out.println("<button class='btn small glass-strong danger' type='submit'>"
                            + "Delete</button>");

                    out.println("</form>");
                    out.println("</div>");
                }

                out.println("</article>");
            }

            if (!found) {
                out.println("""
                    <div class='empty-state card glass'>
                        <h2>No Events Yet</h2>
                        <p>New campus events will appear here once the admin adds them.</p>
                        <a class="btn" href="admin.html">Go to Admin Panel</a>
                    </div>
                    """);
            }

            out.println("""
                    </div>
                </main>

                <section class="scene">
                    <video src="https://d8j0ntlcm91z4.cloudfront.net/user_38xzZboKViGWJOttwIXH07lWA1P/hf_20261218_054310_26f090bf-bf97-45b6-bcc1-47d82c746564.mp4" autoplay loop muted playsinline aria-hidden="true" tabindex="-1"></video>
                    <div>
                        <h2>Your next big thing starts here.</h2>
                        <p>Connecting students with campus life. Save your seat and get your QR ticket straight away.</p>
                        <div class="actions">
                            <a class="btn glass-strong" href="index.html">Back to Homepage <svg class="icon" aria-hidden="true"><use href="icons.svg#arrow-up-right"/></svg></a>
                            <a class="btn" href="index.html#student-registration">Save Your Spot <svg class="icon" aria-hidden="true"><use href="icons.svg#arrow-up-right"/></svg></a>
                        </div>
                        <footer class="footer-bar">
                            <p>&copy; 2026 Campus Connect. All rights reserved. Demo site with sample events.</p>
                            <div class="footer-links">
                                <a href="index.html">Home</a>
                                <a href="events">Events</a>
                                <a href="index.html#features">About</a>
                                <a href="admin.html">Admin</a>
                            </div>
                        </footer>
                    </div>
                </section>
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
