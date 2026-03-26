import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides a single place for opening a connection to the MySQL database.
 * The class wraps {@code DriverManager.getConnection(...)} so the rest
 * of the application does not need to repeat connection logic.
 *
 * <br>
 * Database details are hard coded here to keep the project simple.
 * This approach is acceptable for coursework and local testing,
 * but would not be suitable for a real production system.
 *
 * <ul>
 *   <li>Creates new database connections on demand</li>
 *   <li>Includes optional debug output for troubleshooting</li>
 *   <li>Offers a small test helper for manual checks</li>
 * </ul>
 *
 * @author Ibraheem Amro
 * @version 1.0
 */
public class DBConnection {

    /**
     * Debug flag used to control console output.
     * This is intentionally simple so debugging can be toggled quickly.
     */
    /* */
    private static final boolean DEBUG = false; // change ture to flase in order to turn off debugger.
    /* */

    /**
     * Prints debug messages only when debugging is enabled.
     *
     * @param msg message to print
     */
    private static void debug(String msg) {
        if (DEBUG == true) {
            System.out.println(msg);
        }
    }

    /**
     * JDBC connection URL for the MySQL database.
     * SSL options are included to match the hosting environment.
     */
    private static final String URL =
        "jdbc:mysql://ia582.brighton.domains:3306/ia582_StoreInventory"
      + "?useSSL=true&requireSSL=true&serverTimezone=UTC";

    /**
     * Database login username.
     */
    private static final String USER = "ia582_Ibrahim";

    /**
     * Database login password.
     */
    private static final String PASSWORD = "Project2026";

    /**
     * Opens and returns a new database connection.
     *
     * Debug output is printed before and after the connection attempt
     * to make connection issues easier to trace during development.
     *
     * @return active {@code Connection} to the database
     * @throws SQLException if the connection attempt fails
     */
    public static Connection getConnection() throws SQLException {

        debug("DBConnection.getConnection() called");
        debug("URL = " + URL);
        debug("USER = " + USER);
        debug("Trying to connect...");

        try {
            Connection c = DriverManager.getConnection(URL, USER, PASSWORD);
            debug("CONNECTED TO MYSQL");
            debug("Connected to: " + c.getMetaData().getURL());
            return c;

        } catch (SQLException e) {
            debug("CONNECTION FAILED");
            debug("Message: " + e.getMessage());
            debug("SQLState: " + e.getSQLState());
            debug("ErrorCode: " + e.getErrorCode());
            throw e;
        }
    }

    /**
     * a manual test method for checking database connectivity.
     *
     * This method was mainly used during early development to confirm
     * that the database credentials and network access were correct.
     */
    public static void test() {

        debug("Running DBConnection.test()...");

        Connection c = null;

        try {
            c = getConnection();
            System.out.println("CONNECTED OK");
            System.out.println(c.getMetaData().getURL());

        } catch (SQLException e) {
            System.out.println("CONNECTION FAILED");
            System.out.println("Message: " + e.getMessage());
            System.out.println("SQLState: " + e.getSQLState());
            System.out.println("ErrorCode: " + e.getErrorCode());
            e.printStackTrace();

        } finally {
            // connection is closed manually here for clarity
            if (c != null) {
                try {
                    debug("Closing connection...");
                    c.close();
                    debug("Connection closed.");
                } catch (SQLException e) {
                    System.out.println("could not close connection");
                }
            } else {
                debug("Nothing to close (connection was null).");
            }
        }
    }
}
