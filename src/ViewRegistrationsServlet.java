
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/view-registrations")
public class ViewRegistrationsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws IOException {

        response.setContentType("text/html;charset=UTF-8");

        String sql = "SELECT r.registration_id, r.student_name, r.roll_number, "
                   + "r.email, COALESCE(e.event_name, r.event_name) AS event_name, "
                   + "r.registration_date, r.status, r.checked_in_at "
                   + "FROM student_registrations r "
                   + "LEFT JOIN events e ON e.event_id = r.event_id "
                   + "ORDER BY r.registration_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            var out = response.getWriter();

            out.println("""
                <!DOCTYPE html>
                <html>
                <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>Student Registrations - Campus Connect</title>
                <style>
                body {
                    font-family: Arial, sans-serif;
                    background: #f4f6ff;
                    color: #20243a;
                    margin: 0;
                    padding: 25px;
                }
                .container {
                    max-width: 1100px;
                    margin: auto;
                }
                h1 { color: #5146e5; }
                .table-wrap {
                    overflow-x: auto;
                    background: white;
                    padding: 15px;
                    border-radius: 12px;
                    box-shadow: 0 4px 18px #0001;
                }
                table {
                    border-collapse: collapse;
                    width: 100%;
                    background: white;
                }
                th, td {
                    padding: 12px;
                    border-bottom: 1px solid #eee;
                    text-align: left;
                    white-space: nowrap;
                }
                th {
                    background: #5146e5;
                    color: white;
                }
                tr:hover { background: #f7f7ff; }
                a {
                    display: inline-block;
                    margin: 12px 0;
                    color: #5146e5;
                }
                </style>
                </head>
                <body>
                <div class="container">
                <h1>Student Registrations</h1>
                <p>Campus Connect - Admin Dashboard</p>
                <a href="admin.html">Back to Admin</a>
                <div class="table-wrap">
                <table>
                <thead><tr>
                <th>ID</th><th>Student Name</th><th>Roll Number</th>
                <th>Email</th><th>Event</th><th>Registration Date</th><th>Status</th>
                </tr></thead><tbody>
                """);

            int count = 0;

            while (rs.next()) {
                count++;
                out.println("<tr>");
                out.println("<td>" + rs.getInt("registration_id") + "</td>");
                out.println("<td>" + escape(rs.getString("student_name")) + "</td>");
                out.println("<td>" + escape(rs.getString("roll_number")) + "</td>");
                out.println("<td>" + escape(rs.getString("email")) + "</td>");
                out.println("<td>" + escape(rs.getString("event_name")) + "</td>");
                out.println("<td>" + escape(String.valueOf(
                    rs.getTimestamp("registration_date"))) + "</td>");
                out.println("<td>" + (rs.getString("checked_in_at") != null
                    ? "CHECKED IN" : escape(rs.getString("status"))) + "</td>");
                out.println("</tr>");
            }

            if (count == 0) {
                out.println("<tr><td colspan='7'>No registrations found.</td></tr>");
            }

            out.println("</tbody></table></div>");
            out.println("<p>Total registrations: " + count + "</p>");
            out.println("</div></body></html>");

        } catch (SQLException e) {
            log("Could not load student registrations", e);
            response.setStatus(
                HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().println(
                "<h2>Could not load registrations.</h2>"
                + "<p>Check the Tomcat log for the database error.</p>");
        }
    }

    private String escape(String value) {
        if (value == null) return "";
        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
}

