import java.io.IOException;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** GET shows a student's ticket; POST cancels it. */
@WebServlet("/ticket")
public class TicketServlet extends HttpServlet {

    private final RegistrationService service = new RegistrationService();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response) throws IOException {
        try {
            String code = request.getParameter("code");
            RegistrationService.Ticket t =
                code == null ? null : service.find(code);
            if (t == null) {
                Page.send(response, 404, "Ticket not found",
                    "<h1>Ticket not found</h1><p>It may have been cancelled."
                    + "</p><a class='btn' href='events'>See events</a>");
                return;
            }
            String details = "<h1>" + Page.escape(t.event()) + "</h1><p>"
                + Page.escape(t.date()) + " &middot; " + Page.escape(t.venue())
                + "</p><p><b>" + Page.escape(t.student()) + "</b><br>"
                + Page.escape(t.roll()) + "</p>";
            String body;

            if (t.checkedIn()) {
                body = "<span class='tag ok'>Checked in</span>" + details;
            } else if ("CONFIRMED".equals(t.status())) {
                body = "<span class='tag ok'>Seat confirmed</span>" + details
                    + QrCode.svg(baseUrl(request) + "/check-in?code=" + code)
                    + "<p class='muted'>Show this QR code at the entrance. "
                    + "Bookmark this page or take a screenshot: this link is "
                    + "your only ticket.</p>";
            } else {
                body = "<span class='tag wait'>Waitlist: number "
                    + t.waitlistPosition() + "</span>" + details
                    + "<p class='muted'>The event is full. If a seat opens, "
                    + "your QR code will appear here. Bookmark this page and "
                    + "check again.</p>";
            }
            if (!t.checkedIn()) {
                body += "<form method='post' action='ticket' onsubmit=\""
                    + "return confirm('Give up your place?')\">"
                    + "<input type='hidden' name='code' value='"
                    + Page.escape(code) + "'><button class='btn glass-strong danger'>"
                    + "Cancel my registration</button></form>";
            }
            Page.send(response, 200, "Your ticket", body);
        } catch (SQLException e) {
            log("Could not load ticket", e);
            response.sendError(500, "Could not load the ticket.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response) throws IOException {
        try {
            String code = request.getParameter("code");
            boolean done = code != null && service.cancel(code);
            Page.send(response, done ? 200 : 409, "Cancel registration",
                done ? "<h1>Registration cancelled</h1>"
                       + "<a class='btn' href='events'>See events</a>"
                     : "<h1>This ticket can't be cancelled</h1>"
                       + "<p>It was already used or cancelled.</p>");
        } catch (SQLException e) {
            log("Could not cancel ticket", e);
            response.sendError(500, "Could not cancel the registration.");
        }
    }

    /** Render sets RENDER_EXTERNAL_URL; locally we use the request's URL. */
    private static String baseUrl(HttpServletRequest request) {
        String url = System.getenv("RENDER_EXTERNAL_URL");
        if (url != null && !url.isBlank()) return url;
        String full = request.getRequestURL().toString();
        return full.substring(0, full.length() - "/ticket".length());
    }
}
