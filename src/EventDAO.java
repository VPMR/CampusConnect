
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

public class EventDAO {

    public static void main(String[] args) {
        String sql = "SELECT * FROM events";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.println("CAMPUS CONNECT EVENTS");
            System.out.println("---------------------");

            while (rs.next()) {
                System.out.println("Event: " + rs.getString("event_name"));
                System.out.println("Date: " + rs.getDate("event_date"));
                System.out.println("Venue: " + rs.getString("venue"));
                System.out.println();
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
