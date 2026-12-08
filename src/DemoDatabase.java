import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 * Sample events in memory, so the site can be shown without a database
 * server. Used when DEMO_MODE=true. Everything resets on restart.
 */
final class DemoDatabase {

    private static final String URL =
        "jdbc:h2:mem:campus;MODE=MySQL;DB_CLOSE_DELAY=-1;LOCK_TIMEOUT=10000";

    /** name, venue, days from today, seats (null = unlimited), already registered, description */
    private static final Object[][] EVENTS = {
        {"HackSphere: 24-Hour Hackathon", "Innovation Lab, Block C", 9, 60, 47,
         "Form a team of four, pick a real campus problem and build a working solution overnight. Mentors and midnight snacks included."},
        {"Intro to UI/UX Design", "Seminar Hall 2", 5, 25, 28,
         "A hands-on workshop for beginners. Learn wireframing and prototyping, and leave with your first app screen designed."},
        {"Rhythm: Cultural Night", "Open Air Theatre", 16, null, 34,
         "Music, dance and drama by students from every department. Bring your friends and find a good seat early."},
        {"Capture the Flag: Cyber Challenge", "Computer Centre, Lab 4", 12, 40, 22,
         "Solve puzzles in web security, cryptography and forensics. Beginners get a warm-up round first."},
        {"Robotics Showcase", "Main Auditorium", 21, 80, 19,
         "See line followers, drones and robotic arms built by student teams, and vote for the crowd favourite."},
        {"Placement Prep: Mock Interviews", "Career Centre", 7, 15, 13,
         "Practise one-to-one interviews with seniors who were recently placed, and get honest feedback on your resume."},
    };
    private static final String[] NAMES = {"Aarav", "Diya", "Karthik", "Meera",
        "Nithin", "Pooja", "Rahul", "Sneha", "Tara", "Vikram", "Yamini", "Zara"};

    private static boolean ready;

    static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.h2.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Demo database driver not found.", e);
        }
        synchronized (DemoDatabase.class) {
            if (!ready) {
                create();
                ready = true;
            }
        }
        return DriverManager.getConnection(URL);
    }

    private static void create() throws SQLException {
        try (Connection con = DriverManager.getConnection(URL);
             Statement st = con.createStatement()) {
            st.execute("DROP ALL OBJECTS");
            st.execute("CREATE TABLE events (event_id INT AUTO_INCREMENT "
                + "PRIMARY KEY, event_name VARCHAR(150) NOT NULL, event_date "
                + "DATE NOT NULL, venue VARCHAR(150) NOT NULL, "
                + "description TEXT, capacity INT NULL)");
            st.execute("CREATE TABLE student_registrations (registration_id "
                + "INT AUTO_INCREMENT PRIMARY KEY, student_name VARCHAR(100) "
                + "NOT NULL, roll_number VARCHAR(50) NOT NULL, email "
                + "VARCHAR(150) NOT NULL, event_name VARCHAR(150) NOT NULL, "
                + "registration_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
                + "event_id INT NULL, status VARCHAR(12) DEFAULT 'CONFIRMED' "
                + "NOT NULL, ticket_code VARCHAR(32) NULL UNIQUE, "
                + "checked_in_at TIMESTAMP NULL)");

            RegistrationService service = new RegistrationService(
                () -> DriverManager.getConnection(URL));
            for (Object[] e : EVENTS) {
                int id;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO events (event_name, venue, event_date, "
                        + "capacity, description) VALUES (?, ?, ?, ?, ?)",
                        Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, (String) e[0]);
                    ps.setString(2, (String) e[1]);
                    ps.setDate(3, Date.valueOf(
                        LocalDate.now().plusDays((Integer) e[2])));
                    ps.setObject(4, e[3], java.sql.Types.INTEGER);
                    ps.setString(5, (String) e[5]);
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        rs.next();
                        id = rs.getInt(1);
                    }
                }
                for (int i = 0; i < (Integer) e[4]; i++) {
                    service.register(id, NAMES[i % NAMES.length]
                        + " " + (char) ('A' + i % 26),
                        "DEMO" + (100 + i), "student" + i + "@example.com");
                }
            }
        }
    }
}
