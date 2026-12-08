import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register-student")
public class StudentRegistrationServlet extends HttpServlet {

    private final RegistrationService service = new RegistrationService();

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {

        request.setCharacterEncoding("UTF-8");

        String name = request.getParameter("studentName");
        String roll = request.getParameter("rollNumber");
        String email = request.getParameter("studentEmail");
        String event = request.getParameter("eventId");

        if (isBlank(name) || isBlank(roll)
                || isBlank(email) || isBlank(event)) {
            problem(response, 400, "Please fill in all the fields.");
            return;
        }

        try {
            RegistrationService.Result result = service.register(
                Integer.parseInt(event.trim()), name, roll, email);

            switch (result.outcome()) {
                case DUPLICATE -> problem(response, 409,
                    "This roll number is already registered for this event.");
                case NO_SUCH_EVENT -> problem(response, 404,
                    "That event no longer exists.");
                default -> response.sendRedirect(request.getContextPath()
                    + "/ticket?code=" + result.ticketCode());
            }
        } catch (NumberFormatException e) {
            problem(response, 400, "Please choose an event.");
        } catch (SQLException e) {
            log("Student registration failed", e);
            problem(response, 500,
                "Registration could not be saved. Please try again.");
        }
    }

    private void problem(HttpServletResponse response, int status,
                         String message) throws IOException {
        Page.send(response, status, "Registration", "<h1>" + message + "</h1>"
            + "<a class='btn' href='index.html#student-registration'>"
            + "Go back</a>");
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
