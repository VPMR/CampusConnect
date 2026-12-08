
import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebFilter(urlPatterns = {
    "/admin.html",
    "/add-event.html",
    "/edit-event.html",
    "/manage-events.html",
    "/check-in",
    "/admin-events",
    "/add-event",
    "/update-event",
    "/delete-event",
    "/view-registrations"
})
public class AdminAuthFilter implements Filter {

    @Override
    public void doFilter(
            jakarta.servlet.ServletRequest req,
            jakarta.servlet.ServletResponse res,
            FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request =
                (HttpServletRequest) req;
        HttpServletResponse response =
                (HttpServletResponse) res;

        HttpSession session = request.getSession(false);

        boolean authenticated = session != null
                && Boolean.TRUE.equals(
                        session.getAttribute("isAdmin"));

        if (authenticated) {
            chain.doFilter(request, response);
            return;
        }

        if ("GET".equalsIgnoreCase(request.getMethod())
                || "HEAD".equalsIgnoreCase(request.getMethod())) {
            response.sendRedirect(
                    request.getContextPath() + "/admin-login.html");
        } else {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Admin login required.");
        }
    }
}
