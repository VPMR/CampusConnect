
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register-student")
public class StudentRegistrationServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String name = request.getParameter("studentName");
        String roll = request.getParameter("rollNumber");
        String email = request.getParameter("studentEmail");
        String event = request.getParameter("eventName");

        if (isBlank(name) || isBlank(roll)
                || isBlank(email) || isBlank(event)) {
            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Please fill in all registration fields."
            );
            return;
        }

        name = name.trim();
        roll = roll.trim();
        email = email.trim();
        event = event.trim();

        String sql =
            "INSERT INTO student_registrations " +
            "(student_name, roll_number, email, event_name) " +
            "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, name);
            ps.setString(2, roll);
            ps.setString(3, email);
            ps.setString(4, event);

            int rows = ps.executeUpdate();

            if (rows == 1) {
                response.sendRedirect(
                    request.getContextPath()
                    + "/index.html?registration=success"
                    + "#student-registration"
                );
            } else {
                response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Registration was not saved. Please try again."
                );
            }

        } catch (SQLException e) {
            getServletContext().log(
                "Student registration failed for roll number: " + roll,
                e
            );

            response.sendError(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Registration could not be saved to the database. "
                + "Please check the server logs."
            );
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
