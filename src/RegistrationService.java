import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HexFormat;

/**
 * All seat, waitlist and check-in rules live here, away from the servlets,
 * so they can be tested without a web server.
 *
 * Why it is safe when many students register at once: every change to an
 * event's seats first locks that event's row (SELECT ... FOR UPDATE). Other
 * requests for the SAME event wait for the lock, so nobody can take the last
 * seat between our "count the seats" and "insert the booking" steps.
 * Requests for different events do not block each other.
 */
public class RegistrationService {

    public interface ConnectionSource {
        Connection get() throws SQLException;
    }

    private interface Work<T> {
        T run(Connection con) throws SQLException;
    }

    public enum Outcome { CONFIRMED, WAITLISTED, DUPLICATE, NO_SUCH_EVENT }
    public enum CheckIn { OK, ALREADY_USED, WAITLISTED, NOT_FOUND }

    public record Result(Outcome outcome, String ticketCode) { }
    public record Ticket(String code, String student, String roll,
                         String event, String date, String venue,
                         String status, boolean checkedIn,
                         int waitlistPosition) { }

    private static final SecureRandom RANDOM = new SecureRandom();
    private final ConnectionSource source;

    public RegistrationService(ConnectionSource source) {
        this.source = source;
    }

    public RegistrationService() {
        this(DBConnection::getConnection);
    }

    public Result register(int eventId, String name, String roll, String email)
            throws SQLException {
        String rollKey = roll.trim().toUpperCase();

        return inTransaction(con -> {
            String eventName;
            int capacity;
            boolean unlimited;

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT event_name, capacity FROM events "
                    + "WHERE event_id = ? FOR UPDATE")) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return new Result(Outcome.NO_SUCH_EVENT, null);
                    }
                    eventName = rs.getString("event_name");
                    capacity = rs.getInt("capacity");
                    unlimited = rs.wasNull();
                }
            }

            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT registration_id FROM student_registrations "
                    + "WHERE event_id = ? AND UPPER(roll_number) = ?")) {
                ps.setInt(1, eventId);
                ps.setString(2, rollKey);
                try (ResultSet rs = ps.executeQuery()) {
                    // Never return the existing ticket here: knowing someone's
                    // roll number must not be enough to get their ticket.
                    if (rs.next()) {
                        return new Result(Outcome.DUPLICATE, null);
                    }
                }
            }

            boolean seat = unlimited || count(con, eventId) < capacity;
            String code = newCode();

            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO student_registrations (student_name, "
                    + "roll_number, email, event_name, event_id, status, "
                    + "ticket_code) VALUES (?, ?, ?, ?, ?, ?, ?)")) {
                ps.setString(1, name.trim());
                ps.setString(2, rollKey);
                ps.setString(3, email.trim());
                ps.setString(4, eventName);
                ps.setInt(5, eventId);
                ps.setString(6, seat ? "CONFIRMED" : "WAITLISTED");
                ps.setString(7, code);
                ps.executeUpdate();
            }
            return new Result(
                seat ? Outcome.CONFIRMED : Outcome.WAITLISTED, code);
        });
    }

    /** Frees the seat and gives it to the first student waiting. */
    public boolean cancel(String code) throws SQLException {
        return inTransaction(con -> {
            int eventId;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT event_id FROM student_registrations "
                    + "WHERE ticket_code = ?")) {
                ps.setString(1, code);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return false;
                    eventId = rs.getInt(1);
                }
            }
            lockEvent(con, eventId);
            try (PreparedStatement ps = con.prepareStatement(
                    "DELETE FROM student_registrations WHERE ticket_code = ? "
                    + "AND checked_in_at IS NULL")) {
                ps.setString(1, code);
                if (ps.executeUpdate() == 0) return false;
            }
            promote(con, eventId);
            return true;
        });
    }

    /** Returns false if the event does not exist. */
    public boolean updateEvent(int eventId, String name, String description,
                               java.sql.Date date, String venue,
                               Integer capacity) throws SQLException {
        return inTransaction(con -> {
            if (!lockEvent(con, eventId)) return false;
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE events SET event_name = ?, description = ?, "
                    + "event_date = ?, venue = ?, capacity = ? "
                    + "WHERE event_id = ?")) {
                ps.setString(1, name);
                ps.setString(2, description);
                ps.setDate(3, date);
                ps.setString(4, venue);
                ps.setObject(5, capacity, java.sql.Types.INTEGER);
                ps.setInt(6, eventId);
                ps.executeUpdate();
            }
            promote(con, eventId);   // more seats? move the waitlist up
            return true;
        });
    }

    /** One UPDATE, so two scans of the same ticket cannot both succeed. */
    public CheckIn checkIn(String code) throws SQLException {
        return inTransaction(con -> {
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE student_registrations "
                    + "SET checked_in_at = CURRENT_TIMESTAMP "
                    + "WHERE ticket_code = ? AND status = 'CONFIRMED' "
                    + "AND checked_in_at IS NULL")) {
                ps.setString(1, code);
                if (ps.executeUpdate() == 1) return CheckIn.OK;
            }
            Ticket t = find(con, code);
            if (t == null) return CheckIn.NOT_FOUND;
            return t.checkedIn() ? CheckIn.ALREADY_USED : CheckIn.WAITLISTED;
        });
    }

    public Ticket find(String code) throws SQLException {
        return inTransaction(con -> find(con, code));
    }

    private Ticket find(Connection con, String code) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT r.student_name, r.roll_number, r.status, "
                + "r.checked_in_at, e.event_name, e.event_date, e.venue, "
                + "(SELECT COUNT(*) FROM student_registrations w "
                + " WHERE w.event_id = r.event_id AND w.status = 'WAITLISTED' "
                + " AND w.registration_id <= r.registration_id) AS place "
                + "FROM student_registrations r "
                + "JOIN events e ON e.event_id = r.event_id "
                + "WHERE r.ticket_code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                return new Ticket(code, rs.getString("student_name"),
                    rs.getString("roll_number"), rs.getString("event_name"),
                    rs.getString("event_date"), rs.getString("venue"),
                    rs.getString("status"),
                    rs.getString("checked_in_at") != null,
                    rs.getInt("place"));
            }
        }
    }

    private void promote(Connection con, int eventId) throws SQLException {
        int capacity;
        boolean unlimited;
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT capacity FROM events WHERE event_id = ?")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return;
                capacity = rs.getInt(1);
                unlimited = rs.wasNull();
            }
        }
        while (unlimited || count(con, eventId) < capacity) {
            int next;
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT registration_id FROM student_registrations "
                    + "WHERE event_id = ? AND status = 'WAITLISTED' "
                    + "ORDER BY registration_id LIMIT 1")) {
                ps.setInt(1, eventId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) return;
                    next = rs.getInt(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE student_registrations SET status = 'CONFIRMED' "
                    + "WHERE registration_id = ?")) {
                ps.setInt(1, next);
                ps.executeUpdate();
            }
        }
    }

    private boolean lockEvent(Connection con, int eventId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT event_id FROM events WHERE event_id = ? FOR UPDATE")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private int count(Connection con, int eventId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(
                "SELECT COUNT(*) FROM student_registrations "
                + "WHERE event_id = ? AND status = 'CONFIRMED'")) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static String newCode() {
        byte[] bytes = new byte[16];
        RANDOM.nextBytes(bytes);
        return HexFormat.of().formatHex(bytes);
    }

    private <T> T inTransaction(Work<T> work) throws SQLException {
        try (Connection con = source.get()) {
            // READ COMMITTED: after waiting for the lock we must see the
            // seats taken by whoever held it before us.
            con.setTransactionIsolation(Connection.TRANSACTION_READ_COMMITTED);
            con.setAutoCommit(false);
            try {
                T result = work.run(con);
                con.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }
}
