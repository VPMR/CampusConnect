import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/** Upgrades a copy of the original tables. Test database only: drops tables. */
public class DatabaseUpgradeTest {
    public static void main(String[] args) throws Exception {
        if (!"yes".equals(System.getenv("CAMPUS_TEST_DB"))) System.exit(2);
        String ticket;
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate("DROP TABLE IF EXISTS student_registrations, events");
            st.executeUpdate("CREATE TABLE events (event_id INT AUTO_INCREMENT "
                + "PRIMARY KEY, event_name VARCHAR(150), event_date DATE, "
                + "venue VARCHAR(150), description TEXT)");
            st.executeUpdate("CREATE TABLE student_registrations ("
                + "registration_id INT AUTO_INCREMENT PRIMARY KEY, "
                + "student_name VARCHAR(100), roll_number VARCHAR(50), "
                + "email VARCHAR(150), event_name VARCHAR(150), "
                + "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP)");
            st.executeUpdate("INSERT INTO events VALUES (7,'Fest','2027-01-01','Hall','x')");
            for (String s : new String[]{"('A','1','a','Fest')", "('B','2','b','Fest')",
                                         "('C','3','c','Deleted event')"}) {
                st.executeUpdate("INSERT INTO student_registrations "
                    + "(student_name, roll_number, email, event_name) VALUES " + s);
            }
            DatabaseUpgrade.run(con);
            ticket = read(st);
            DatabaseUpgrade.run(con);   // must be harmless the second time
            if (!ticket.equals(read(st))) throw new AssertionError("tickets changed");
            try (ResultSet rs = st.executeQuery("SELECT COUNT(*), COUNT(DISTINCT ticket_code), "
                    + "SUM(event_id = 7), SUM(status = 'CONFIRMED') FROM student_registrations")) {
                rs.next();
                String got = rs.getInt(1) + "," + rs.getInt(2) + "," + rs.getInt(3) + "," + rs.getInt(4);
                if (!got.equals("3,3,2,3")) throw new AssertionError(got);
            }
        }
        RegistrationService s = new RegistrationService();
        if (!s.find(ticket).event().equals("Fest")) throw new AssertionError();
        if (s.register(7, "D", "4", "d").outcome() != RegistrationService.Outcome.CONFIRMED)
            throw new AssertionError();
        System.out.println("PASS  old database upgrades, twice, with no data lost");
        System.exit(0);
    }

    static String read(Statement st) throws Exception {
        try (ResultSet rs = st.executeQuery(
                "SELECT ticket_code FROM student_registrations WHERE roll_number = '1'")) {
            rs.next();
            return rs.getString(1);
        }
    }
}
