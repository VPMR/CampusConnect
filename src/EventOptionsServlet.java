
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/event-options")
public class EventOptionsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("application/json;charset=UTF-8");

        String idText = request.getParameter("id");

        // If an ID is provided, return that event's full details.
        if (idText != null && !idText.trim().isEmpty()) {
            try {
                int eventId = Integer.parseInt(idText);

                String sql = "SELECT event_id, event_name, description, "
                           + "event_date, venue FROM events WHERE event_id = ?";

                try (Connection con = DBConnection.getConnection();
                     PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, eventId);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            String json = "{"
                                + "\"event_id\":" + rs.getInt("event_id") + ","
                                + "\"event_name\":\"" + escape(rs.getString("event_name")) + "\","
                                + "\"description\":\"" + escape(rs.getString("description")) + "\","
                                + "\"event_date\":\"" + escape(rs.getString("event_date")) + "\","
                                + "\"venue\":\"" + escape(rs.getString("venue")) + "\""
                                + "}";

                            response.getWriter().write(json);
                        } else {
                            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
                            response.getWriter().write(
                                "{\"error\":\"Event not found\"}");
                        }
                    }
                } catch (SQLException e) {
                    log("Could not load event details", e);
                    response.sendError(500, "Could not load event details.");
                }

            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write("{\"error\":\"Invalid event ID\"}");
            }

            return;
        }

        // No ID: preserve the existing list of event names.
        String sql = "SELECT event_name FROM events ORDER BY event_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            StringBuilder json = new StringBuilder("[");
            boolean first = true;

            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }

                json.append("{\"event_name\":\"")
                    .append(escape(rs.getString("event_name")))
                    .append("\"}");

                first = false;
            }

            json.append("]");
            response.getWriter().write(json.toString());

        } catch (SQLException e) {
            log("Could not load event options", e);
            response.sendError(500, "Could not load event options.");
        }
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t")
                    .replace("\b", "\\b")
                    .replace("\f", "\\f");
    }
}
