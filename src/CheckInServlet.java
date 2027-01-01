import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** Admin only (see AdminAuthFilter). Scanning a ticket's QR opens this. */
@WebServlet("/check-in")
public class CheckInServlet extends HttpServlet {

    private static final String FORM =
        "<form method='get' action='check-in'><input name='code' "
        + "placeholder='Ticket code' aria-label='Ticket code' required>"
        + "<button class='btn'>Find ticket</button></form>"
        + "<p class='muted'><a href='admin.html'>Admin dashboard</a></p>";

    private final RegistrationService service = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        try {
            String code = request.getParameter("code");
            if (code == null || code.isBlank()) {
                Page.send(response, 200, "Check-in", "<h1>Check-in</h1>"
                    + "<p>Scan a ticket with your phone camera, or type "
                    + "its code.</p>" + FORM);
                return;
            }
            RegistrationService.Ticket t = service.find(code.trim());
            if (t == null) {
                Page.send(response, 404, "Check-in",
                    "<span class='tag bad'>Invalid ticket</span>" + FORM);
                return;
            }
            String body = "<h1>" + Page.escape(t.student()) + "</h1><p>"
                + Page.escape(t.roll()) + "<br>" + Page.escape(t.event())
                + "</p>";
            if (t.checkedIn()) {
                body = "<span class='tag bad'>Already used</span>"
                    + body + FORM;
            } else if (!"CONFIRMED".equals(t.status())) {
                body = "<span class='tag wait'>Waitlist: no seat</span>"
                    + body + FORM;
            } else {
                // Opening the link must not check anyone in: the admin
                // confirms with a button.
                body += "<form method='post' action='check-in'><input "
                    + "type='hidden' name='code' value='"
                    + Page.escape(t.code())
                    + "'><button class='btn'>Check in</button></form>";
            }
            Page.send(response, 200, "Check-in", body);
        } catch (SQLException e) {
            log("Check-in failed", e);
            response.sendError(500, "Could not load the ticket.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {
        try {
            String code = request.getParameter("code");
            RegistrationService.CheckIn result = code == null
                ? RegistrationService.CheckIn.NOT_FOUND
                : service.checkIn(code);
            String tag = switch (result) {
                case OK -> "<span class='tag ok'>Checked in</span>";
                case ALREADY_USED ->
                    "<span class='tag bad'>Already used</span>";
                case WAITLISTED ->
                    "<span class='tag wait'>Waitlist: no seat</span>";
                case NOT_FOUND ->
                    "<span class='tag bad'>Invalid ticket</span>";
            };
            Page.send(response, 200, "Check-in", tag + FORM);
        } catch (SQLException e) {
            log("Check-in failed", e);
            response.sendError(500, "Could not check in.");
        }
    }
}
