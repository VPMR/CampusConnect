import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

/**
 * Runs against a real database, because the point is real row locks.
 * WARNING: it empties both tables, so it refuses to run unless
 * CAMPUS_TEST_DB=yes is set. Never set that for the live database.
 */
public class RegistrationServiceTest {

    static final RegistrationService service = new RegistrationService();
    static int passed;

    public static void main(String[] args) throws Exception {
        if (!"yes".equals(System.getenv("CAMPUS_TEST_DB"))) {
            System.err.println("Set CAMPUS_TEST_DB=yes (test database only).");
            System.exit(2);
        }
        test("60 students at once, 10 seats", () -> {
            int event = event(10);
            List<RegistrationService.Result> r = atOnce(60, i ->
                service.register(event, "S" + i, "R" + i, "s@x.in"));
            equal(10, seats(event, "CONFIRMED"));
            equal(50, seats(event, "WAITLISTED"));
            equal(60L, r.stream().map(x -> x.ticketCode()).distinct().count());
        });
        test("same student clicking 20 times gets one place", () -> {
            int event = event(5);
            atOnce(20, i -> service.register(event, "A",
                i % 2 == 0 ? "it001" : " IT001 ", "a@x.in"));
            equal(1, seats(event, "CONFIRMED"));
        });
        test("cancelling gives the seat to the first in line", () -> {
            int event = event(1);
            String a = code(event, "A"), b = code(event, "B"),
                   c = code(event, "C");
            equal(2, service.find(c).waitlistPosition());
            equal(true, service.cancel(a));
            equal("CONFIRMED", service.find(b).status());
            equal(1, service.find(c).waitlistPosition());
            equal(false, service.cancel(a));
        });
        test("cancels and bookings together never oversell", () -> {
            int event = event(10);
            List<String> codes = new ArrayList<>();
            for (int i = 0; i < 20; i++) codes.add(code(event, "X" + i));
            atOnce(40, i -> i < 15 ? service.cancel(codes.get(i))
                : service.register(event, "Y", "Y" + i, "y@x.in"));
            equal(10, seats(event, "CONFIRMED"));
            equal(20, seats(event, "WAITLISTED"));
        });
        test("adding seats moves the waitlist up", () -> {
            int event = event(1);
            for (int i = 0; i < 4; i++) code(event, "Z" + i);
            service.updateEvent(event, "E", "d",
                java.sql.Date.valueOf("2027-01-01"), "Hall", 3);
            equal(3, seats(event, "CONFIRMED"));
        });
        test("blank capacity means unlimited", () -> {
            int event = event(null);
            for (int i = 0; i < 5; i++) code(event, "U" + i);
            equal(5, seats(event, "CONFIRMED"));
        });
        test("a ticket scanned 10 times at once works once", () -> {
            String a = code(event(1), "A");
            long ok = atOnce(10, i -> service.checkIn(a)).stream()
                .filter(x -> x == RegistrationService.CheckIn.OK).count();
            equal(1L, ok);
            equal(false, service.cancel(a));
        });
        test("waitlisted and fake tickets are refused", () -> {
            int event = event(0);
            equal(RegistrationService.CheckIn.WAITLISTED,
                service.checkIn(code(event, "W")));
            equal(RegistrationService.CheckIn.NOT_FOUND,
                service.checkIn("fake"));
            equal(RegistrationService.Outcome.NO_SUCH_EVENT,
                service.register(999999, "A", "A", "a").outcome());
        });
        System.out.println(passed + " tests passed");
        System.exit(0);
    }

    interface Body { void run() throws Exception; }
    interface Job<T> { T run(int i) throws Exception; }

    static void test(String name, Body body) throws Exception {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement()) {
            st.executeUpdate("DELETE FROM student_registrations");
            st.executeUpdate("DELETE FROM events");
        }
        try {
            body.run();
        } catch (Throwable e) {
            System.out.println("FAIL  " + name);
            e.printStackTrace();
            System.exit(1);
        }
        passed++;
        System.out.println("PASS  " + name);
    }

    static void equal(Object expected, Object actual) {
        if (!expected.equals(actual)) {
            throw new AssertionError(
                "expected " + expected + " but got " + actual);
        }
    }

    /** Starts every job at the same moment on its own thread. */
    static <T> List<T> atOnce(int n, Job<T> job) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(n);
        CountDownLatch go = new CountDownLatch(1);
        List<Future<T>> futures = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            int id = i;
            futures.add(pool.submit((Callable<T>) () -> {
                go.await();
                return job.run(id);
            }));
        }
        go.countDown();
        List<T> out = new ArrayList<>();
        for (Future<T> f : futures) out.add(f.get());
        pool.shutdown();
        return out;
    }

    static String code(int event, String roll) throws Exception {
        return service.register(event, roll, roll, "t@x.in").ticketCode();
    }

    static int event(Integer capacity) throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            try (PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO events (event_name, event_date, venue, "
                    + "capacity) VALUES (?, ?, ?, ?)")) {
                ps.setString(1, "E");
                ps.setDate(2, java.sql.Date.valueOf("2027-01-01"));
                ps.setString(3, "Hall");
                ps.setObject(4, capacity, java.sql.Types.INTEGER);
                ps.executeUpdate();
            }
            return number(con, "SELECT MAX(event_id) FROM events");
        }
    }

    static int seats(int event, String status) throws Exception {
        try (Connection con = DBConnection.getConnection()) {
            return number(con, "SELECT COUNT(*) FROM student_registrations "
                + "WHERE event_id = " + event + " AND status = '"
                + status + "'");
        }
    }

    static int number(Connection con, String sql) throws Exception {
        try (Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
