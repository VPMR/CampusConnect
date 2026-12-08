
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() throws SQLException {
        if ("true".equalsIgnoreCase(System.getenv("DEMO_MODE"))) {
            return DemoDatabase.getConnection();
        }

        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");

        if (url == null || user == null || password == null) {
            throw new SQLException(
                "Database environment variables are not configured."
            );
        }

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC driver not found.", e);
        }

        Connection con = DriverManager.getConnection(url, user, password);
        try {
            upgradeOnce(con);
            return con;
        } catch (SQLException | RuntimeException e) {
            con.close();
            throw e;
        }
    }

    private static boolean upgraded;

    private static synchronized void upgradeOnce(Connection con)
            throws SQLException {
        if (!upgraded) {
            DatabaseUpgrade.run(con);
            upgraded = true;
        }
    }
}
