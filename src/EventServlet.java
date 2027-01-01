
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
@WebServlet("/old-events")
public class EventServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        try (PrintWriter out = response.getWriter()) {

            out.println("<!DOCTYPE html>");
            out.println("<html lang='en'><head>");
            out.println("<meta charset='UTF-8'>");
            out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
            out.println("<title>Campus Connect | Events</title>");

            out.println("<link rel='preconnect' href='https://fonts.googleapis.com'>");
            out.println("<link rel='preconnect' href='https://fonts.gstatic.com' crossorigin>");
            out.println("<link rel='stylesheet' href='https://fonts.googleapis.com/css2?family=Instrument+Serif:ital@0;1&family=Barlow:wght@300;400;500;600&display=swap'>");
            out.println("<link rel='stylesheet' href='style.css'>");
            out.println("</head><body>");

            out.println("<nav class='glass-strong'>");
            out.println("<div class='logo'>CampusConnect.</div>");
            out.println("<div class='links'><a href='index.html'>Home</a>");
            out.println("<a href='events'>Events</a>");
            out.println("<a href='add-event.html'>Add Event</a></div>");
            out.println("</nav>");

            out.println("<section class='scene hero'><div>");
            out.println("<h1>Explore Campus Events</h1>");
            out.println("<p>Discover workshops, college activities, and opportunities to learn, connect, and grow.</p>");
            out.println("<div class='actions'><a class='btn' href='add-event.html'>Add an Event</a></div></div>");
            out.println("</section>");

            out.println("<main class='section'>");
            out.println("<div class='section-heading'>");
            out.println("<h2>All Events</h2>");
            out.println("<p class='muted'>Find what's happening in your campus community.</p>");
            out.println("</div>");

            try (Connection con = DBConnection.getConnection();
                 Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM events")) {

                boolean found = false;

                out.println("<div class='grid'>");

                while (rs.next()) {
                    found = true;
                    int eventId = rs.getInt("event_id");

                    out.println("<article class='card glass'>");
                    out.println("<p class='detail'><strong>Event ID:</strong> "
                            + eventId + "</p>");
                    out.println("<h3>" + escapeHtml(rs.getString("event_name")) + "</h3>");
                    out.println("<p class='description'>" + escapeHtml(rs.getString("description")) + "</p>");
                    out.println("<p class='detail'><strong>Date:</strong> "
                            + rs.getDate("event_date") + "</p>");
                    out.println("<p class='detail'><strong>Venue:</strong> "
                            + escapeHtml(rs.getString("venue")) + "</p>");

                    out.println("<form method='post' action='delete-event' "
                            + "onsubmit=\"return confirm('Are you sure you want to delete this event?');\">");
                    out.println("<input type='hidden' name='event_id' value='"
                            + eventId + "'>");
                    out.println("<button type='submit' class='btn small glass-strong danger'>Delete Event</button>");
                    out.println("</form>");

                    out.println("</article>");
                }

                out.println("</div>");

                if (!found) {
                    out.println("<div class='empty-state card glass'>No events have been added yet. Be the first to add one!</div>");
                }

            } catch (Exception e) {
                e.printStackTrace();
                out.println("<div class='empty-state card glass'>Could not load events. Please check the database connection.</div>");
            }

            out.println("</main>");
            out.println("<footer class='footer-bar'><p>© 2026 Campus Connect | Connecting Students, Creating Experiences</p></footer>");
            out.println("</body></html>");
        }
    }

    private String escapeHtml(String value) {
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
