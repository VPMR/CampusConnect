
import java.io.IOException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/admin-login")
public class AdminLoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws IOException {

        request.setCharacterEncoding("UTF-8");

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        String configuredUsername =
            System.getenv("CAMPUS_ADMIN_USERNAME");
        String salt = System.getenv("CAMPUS_ADMIN_SALT");
        String hash = System.getenv("CAMPUS_ADMIN_PASSWORD_HASH");

        boolean valid = false;

        try {
            if (username != null && password != null
                    && configuredUsername != null
                    && salt != null && hash != null
                    && username.equals(configuredUsername)) {

                valid = AdminAuthUtil.verifyPassword(
                    password.toCharArray(), salt, hash);
            }
        } catch (Exception e) {
            log("Admin credential verification failed.", e);
        }

        if (valid) {
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            HttpSession session = request.getSession(true);
            request.changeSessionId();
            session.setAttribute("isAdmin", Boolean.TRUE);
            session.setMaxInactiveInterval(15 * 60);

            response.sendRedirect(
                request.getContextPath() + "/admin.html");
        } else {
            response.sendRedirect(
                request.getContextPath()
                + "/admin-login.html?error=1");
        }
    }
}
