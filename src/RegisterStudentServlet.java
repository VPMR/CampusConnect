
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register-student-old")
public class RegisterStudentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");
        response.setContentType("text/html;charset=UTF-8");

        String studentName = request.getParameter("studentName");
        String rollNumber = request.getParameter("rollNumber");
        String email = request.getParameter("email");
        String eventName = request.getParameter("eventName");

        if (isBlank(studentName) || isBlank(rollNumber)
                || isBlank(email) || isBlank(eventName)) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().println(
                "<h2>Please fill in all fields.</h2>"
                + "<a href='index.html#student-registration'>Go back</a>"
            );
            return;
        }

        String sql = "INSERT INTO student_registrations "
                + "(student_name, roll_number, email, event_name) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, studentName.trim());
            ps.setString(2, rollNumber.trim());
            ps.setString(3, email.trim());
            ps.setString(4, eventName.trim());

            ps.executeUpdate();

            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().println(
                "<!DOCTYPE html><html><head>"
                + "<meta charset='UTF-8'>"
                + "<meta name='viewport' content='width=device-width, initial-scale=1'>"
                + "<title>Registration Successful</title>"
                + "<style>"
                + "body{font-family:Arial;text-align:center;background:#f5f7ff;"
                + "padding:60px 15px;color:#20243a}"
                + ".card{background:white;max-width:500px;margin:auto;padding:35px;"
                + "border-radius:16px;box-shadow:0 5px 20px #0001}"
                + "a{display:inline-block;background:#5146e5;color:white;"
                + "padding:12px 20px;border-radius:8px;text-decoration:none}"
                + "</style></head><body><div class='card'>"
                + "<h1>Registration Successful! 🎉</h1>"
                + "<p>Your event registration has been saved.</p>"
                + "<p><b>Student:</b> " + escape(studentName.trim()) + "</p>"
                + "<p><b>Event:</b> " + escape(eventName.trim()) + "</p>"
                + "<br><a href='index.html'>Back to Home</a>"
                + "</div></body></html>"
            );

        } catch (SQLException e) {
            log("Student registration failed", e);

            if ("23000".equals(e.getSQLState())) {
                response.setStatus(HttpServletResponse.SC_CONFLICT);
                response.getWriter().println(
                    "<h2>This student may already be registered for this event.</h2>"
                    + "<a href='index.html#student-registration'>Go back</a>"
                );
            } else {
                response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
                response.getWriter().println(
                    "<h2>Registration could not be completed.</h2>"
                    + "<p>Please try again.</p>"
                    + "<a href='index.html#student-registration'>Go back</a>"
                );
            }
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private String escape(String value) {
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}
