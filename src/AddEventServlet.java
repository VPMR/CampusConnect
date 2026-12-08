
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.time.LocalDate;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/add-event")
public class AddEventServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        // These names must match the HTML form fields
        String name = request.getParameter("event_name");
        String date = request.getParameter("event_date");
        String venue = request.getParameter("venue");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()
                || date == null || date.trim().isEmpty()
                || venue == null || venue.trim().isEmpty()
                || description == null || description.trim().isEmpty()) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Please fill in all event fields."
            );
            return;
        }

        Date sqlDate;
        Integer capacity;

        try {
            sqlDate = Date.valueOf(LocalDate.parse(date.trim()));
            capacity = parseCapacity(request.getParameter("capacity"));
        } catch (IllegalArgumentException
                | java.time.DateTimeException e) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid event date or number of seats."
            );
            return;
        }

        String sql = "INSERT INTO events "
                   + "(event_name, event_date, venue, description, capacity) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name.trim());
            ps.setDate(2, sqlDate);
            ps.setString(3, venue.trim());
            ps.setString(4, description.trim());
            ps.setObject(5, capacity, java.sql.Types.INTEGER);

            ps.executeUpdate();

            response.sendRedirect(
                request.getContextPath() + "/admin.html?success=1"
            );

        } catch (Exception e) {
            e.printStackTrace();

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Could not save event. Check the Tomcat server log."
            );
        }
    }

    /** Blank means unlimited seats. */
    static Integer parseCapacity(String text) {
        if (text == null || text.isBlank()) return null;
        int seats = Integer.parseInt(text.trim());
        if (seats < 1) throw new IllegalArgumentException("seats");
        return seats;
    }
}
