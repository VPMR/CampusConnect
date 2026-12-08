import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * Brings an older database up to date when the app starts.
 * It only adds columns and fills in blanks, and every step checks whether
 * it is still needed, so it is safe to run on every start.
 */
@WebListener
public class DatabaseUpgrade implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try (Connection con = DBConnection.getConnection()) {
            run(con);
        } catch (SQLException e) {
            // Stop here rather than run with a half-upgraded database.
            throw new IllegalStateException("Database upgrade failed", e);
        }
    }

    static void run(Connection con) throws SQLException {
        String reg = "student_registrations";
        add(con, "events", "capacity", "INT NULL");
        add(con, reg, "event_id", "INT NULL");
        add(con, reg, "status", "VARCHAR(12) NOT NULL DEFAULT 'CONFIRMED'");
        add(con, reg, "ticket_code", "VARCHAR(32) NULL UNIQUE");
        add(con, reg, "checked_in_at", "TIMESTAMP NULL");

        if (count(con, "SELECT COUNT(*) FROM information_schema.statistics "
                + "WHERE table_schema = DATABASE() AND table_name = ? "
                + "AND index_name = ?", reg, "idx_reg_event") == 0) {
            execute(con, "CREATE INDEX idx_reg_event ON "
                + "student_registrations (event_id, status)");
        }

        // Link old registrations to their event and give them tickets.
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(
                 "SELECT event_id, event_name FROM events");
             PreparedStatement ps = con.prepareStatement(
                 "UPDATE student_registrations SET event_id = ? "
                 + "WHERE event_id IS NULL AND event_name = ?")) {
            while (rs.next()) {
                ps.setInt(1, rs.getInt("event_id"));
                ps.setString(2, rs.getString("event_name"));
                ps.executeUpdate();
            }
        }
        execute(con, "UPDATE student_registrations SET ticket_code = "
            + "LOWER(HEX(RANDOM_BYTES(16))) WHERE ticket_code IS NULL");
    }

    private static void add(Connection con, String table, String column,
                            String type) throws SQLException {
        if (count(con, "SELECT COUNT(*) FROM information_schema.columns "
                + "WHERE table_schema = DATABASE() AND table_name = ? "
                + "AND column_name = ?", table, column) == 0) {
            execute(con, "ALTER TABLE " + table + " ADD COLUMN "
                + column + " " + type);
        }
    }

    private static int count(Connection con, String sql, String a, String b)
            throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, a);
            ps.setString(2, b);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static void execute(Connection con, String sql)
            throws SQLException {
        try (Statement st = con.createStatement()) {
            st.executeUpdate(sql);
        }
    }
}
