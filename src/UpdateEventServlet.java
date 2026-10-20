
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/update-event")
public class UpdateEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        response.setContentType("text/html;charset=UTF-8");

        String idText = request.getParameter("event_id");
        String name = request.getParameter("event_name");
        String description = request.getParameter("description");
        String date = request.getParameter("event_date");
        String venue = request.getParameter("venue");

        try {
            int eventId = Integer.parseInt(idText);

            String sql = "UPDATE events SET event_name = ?, "
                    + "description = ?, event_date = ?, venue = ? "
                    + "WHERE event_id = ?";

            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, description);
                ps.setString(3, date);
                ps.setString(4, venue);
                ps.setInt(5, eventId);

                int rowsUpdated = ps.executeUpdate();

                if (rowsUpdated > 0) {
                    response.sendRedirect(
                            request.getContextPath() + "/events");
                } else {
                    response.setStatus(
                            HttpServletResponse.SC_NOT_FOUND);

                    try (PrintWriter out = response.getWriter()) {
                        out.println("<h2>Event ID not found.</h2>");
                        out.println("<a href='edit-event.html'>"
                                + "Try again</a>");
                    }
                }
            }

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid Event ID.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update the event.", e);
        }
    }
}
