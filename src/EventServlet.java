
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

            out.println("<style>");
            out.println("*{box-sizing:border-box;margin:0;padding:0}");
            out.println("body{font-family:Arial,sans-serif;background:#f5f7ff;color:#172554}");
            out.println("nav{display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:15px;padding:20px 8%;background:white;box-shadow:0 2px 12px #dbe3f0}");
            out.println(".logo{font-size:23px;font-weight:bold;color:#3156d9}");
            out.println("nav a{color:#334155;text-decoration:none;font-weight:bold;margin-left:18px}");
            out.println("nav a:hover{color:#3156d9}");
            out.println(".hero{margin:35px auto;width:84%;padding:40px;border-radius:20px;background:linear-gradient(120deg,#2446c5,#758bff);color:white}");
            out.println(".hero h1{font-size:36px;margin-bottom:12px}");
            out.println(".hero p{line-height:1.7}");
            out.println(".actions{margin-top:22px}");
            out.println(".btn{display:inline-block;padding:12px 18px;background:white;color:#2446c5;text-decoration:none;border-radius:8px;font-weight:bold;margin:5px 8px 0 0}");
            out.println(".content{width:84%;margin:35px auto}");
            out.println(".heading{display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:15px;margin-bottom:22px}");
            out.println(".heading h2{font-size:28px;margin-bottom:8px}");
            out.println(".muted{color:#64748b;line-height:1.6}");
            out.println(".grid{display:grid;grid-template-columns:repeat(auto-fit,minmax(250px,1fr));gap:22px}");
            out.println(".card{background:white;padding:25px;border-radius:15px;box-shadow:0 5px 20px #e2e8f0;border:1px solid #e8edfa;overflow-wrap:anywhere}");
            out.println(".tag{display:inline-block;background:#e8edff;color:#3156d9;padding:7px 11px;border-radius:20px;font-size:12px;font-weight:bold;margin-bottom:15px}");
            out.println(".card h3{font-size:21px;margin-bottom:12px;color:#172554}");
            out.println(".description{color:#64748b;line-height:1.7;margin-bottom:18px}");
            out.println(".detail{padding-top:12px;border-top:1px solid #edf0f7;margin-top:10px;color:#475569;font-size:14px;line-height:1.5}");
            out.println(".delete-btn{margin-top:18px;padding:11px 16px;background:#dc2626;color:white;border:0;border-radius:8px;font-weight:bold;cursor:pointer}");
            out.println(".delete-btn:hover{background:#b91c1c}");
            out.println(".empty{background:white;padding:30px;border-radius:14px;color:#64748b}");
            out.println("footer{text-align:center;padding:25px;background:#172554;color:white;margin-top:55px}");
            out.println("@media(max-width:600px){.hero{padding:28px 22px}.hero h1{font-size:29px}.content,.hero{width:92%}nav{padding:18px 5%}nav a{margin-left:8px;font-size:14px}}");
            out.println("</style></head><body>");

            out.println("<nav>");
            out.println("<div class='logo'>🎓 Campus Connect</div>");
            out.println("<div><a href='index.html'>Home</a>");
            out.println("<a href='events'>Events</a>");
            out.println("<a href='add-event.html'>Add Event</a></div>");
            out.println("</nav>");

            out.println("<section class='hero'>");
            out.println("<h1>Explore Campus Events</h1>");
            out.println("<p>Discover workshops, college activities, and opportunities to learn, connect, and grow.</p>");
            out.println("<div class='actions'><a class='btn' href='add-event.html'>+ Add an Event</a></div>");
            out.println("</section>");

            out.println("<main class='content'>");
            out.println("<div class='heading'><div>");
            out.println("<h2>All Events</h2>");
            out.println("<p class='muted'>Find what's happening in your campus community.</p>");
            out.println("</div></div>");

            try (Connection con = DBConnection.getConnection();
                 Statement stmt = con.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM events")) {

                boolean found = false;

                out.println("<div class='grid'>");

                while (rs.next()) {
                    found = true;
                    int eventId = rs.getInt("event_id");

                    out.println("<article class='card'>");
                    out.println("<span class='tag'>CAMPUS EVENT</span>");
                    out.println("<p class='detail'><strong>Event ID:</strong> "
                            + eventId + "</p>");
                    out.println("<h3>" + escapeHtml(rs.getString("event_name")) + "</h3>");
                    out.println("<p class='description'>" + escapeHtml(rs.getString("description")) + "</p>");
                    out.println("<p class='detail'>📅 <strong>Date:</strong> "
                            + rs.getDate("event_date") + "</p>");
                    out.println("<p class='detail'>📍 <strong>Venue:</strong> "
                            + escapeHtml(rs.getString("venue")) + "</p>");

                    out.println("<form method='post' action='delete-event' "
                            + "onsubmit=\"return confirm('Are you sure you want to delete this event?');\">");
                    out.println("<input type='hidden' name='event_id' value='"
                            + eventId + "'>");
                    out.println("<button type='submit' class='delete-btn'>Delete Event</button>");
                    out.println("</form>");

                    out.println("</article>");
                }

                out.println("</div>");

                if (!found) {
                    out.println("<div class='empty'>No events have been added yet. Be the first to add one!</div>");
                }

            } catch (Exception e) {
                e.printStackTrace();
                out.println("<div class='empty'>Could not load events. Please check the database connection.</div>");
            }

            out.println("</main>");
            out.println("<footer>© 2026 Campus Connect | Connecting Students, Creating Experiences</footer>");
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
