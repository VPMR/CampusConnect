
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/admin-events")
public class AdminEventsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        StringBuilder rows = new StringBuilder();
        int count = 0;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                 "SELECT event_id, event_name, event_date, venue "
                 + "FROM events ORDER BY event_date");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                count++;

                rows.append("<tr>");

                rows.append("<td>")
                    .append(rs.getInt("event_id"))
                    .append("</td>");

                rows.append("<td>")
                    .append(escape(rs.getString("event_name")))
                    .append("</td>");

                rows.append("<td>")
                    .append(escape(rs.getString("event_date")))
                    .append("</td>");

                rows.append("<td>")
                    .append(escape(rs.getString("venue")))
                    .append("</td>");

                rows.append("<td>Saved in database</td>");

                rows.append("</tr>");
            }

            response.setHeader("X-Total-Events", String.valueOf(count));

            if (count == 0) {
                response.getWriter().print(
                    "<tr><td colspan='5'>No events found in database.</td></tr>");
            } else {
                response.getWriter().print(rows.toString());
            }

        } catch (Exception e) {
            log("Unable to load admin events", e);
            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Unable to load events from database.");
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
