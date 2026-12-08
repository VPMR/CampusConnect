
import java.io.IOException;
import java.io.PrintWriter;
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

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String idText = request.getParameter("event_id");
        String name = request.getParameter("event_name");
        String description = request.getParameter("description");
        String date = request.getParameter("event_date");
        String venue = request.getParameter("venue");

        try {
            int eventId = Integer.parseInt(idText);

            if (name == null || name.isBlank() || date == null
                    || venue == null || venue.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Please fill in all event fields.");
                return;
            }

            boolean updated = new RegistrationService().updateEvent(
                    eventId, name.trim(), description,
                    java.sql.Date.valueOf(date), venue.trim(),
                    AddEventServlet.parseCapacity(
                            request.getParameter("capacity")));

                if (updated) {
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

        } catch (IllegalArgumentException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid event ID, date or number of seats.");
        } catch (SQLException e) {
            throw new ServletException(
                    "Unable to update the event.", e);
        }
    }
}
