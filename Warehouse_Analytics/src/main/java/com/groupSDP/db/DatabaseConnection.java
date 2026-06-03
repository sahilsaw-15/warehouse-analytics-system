package com.groupSDP.db;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: sql.DriverManager
 *
 * A built-in Java class responsible for establishing the actual connection
 * to the database. You give it a URL, username, and password, and it returns
 * a Connection object.
 */
import java.sql.DriverManager;

/**
 * IMPORT: sql.Connection
 *
 * Represents an open session (link) between the Java application and the
 * MySQL database. All SQL queries are executed through a Connection object.
 */
import java.sql.Connection;

/**
 * IMPORT: sql.SQLException
 *
 * The exception thrown when anything goes wrong with a database operation —
 * connection failure, bad SQL, lost connection, etc.
 */
import java.sql.SQLException;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: DatabaseConnection
 *
 * Manages the single shared connection between the application and MySQL.
 *
 * This class applies the SINGLETON design pattern, which guarantees that
 * only ONE instance of DatabaseConnection is ever created during the entire
 * run of the application. Every class that needs the database (UserManager,
 * WarehouseRepository, all the features, etc.) calls
 * DatabaseConnection.getInstance().getConnection() and they all receive
 * the exact same connection object — not separate ones.
 *
 * Why Singleton here?
 *  - Opening a database connection is expensive (time + resources)
 *  - There is no reason to have multiple connections to the same database
 *  - A single shared connection keeps the application consistent and efficient
 */
public class DatabaseConnection {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: instance
     *
     * Holds the one and only DatabaseConnection object that will ever exist.
     *
     * - "private"  : cannot be accessed from outside this class
     * - "static"   : belongs to the CLASS itself, not to any object.
     *                This is essential for Singleton — it must exist before
     *                any object is created, and must persist across all calls.
     *
     * Starts as null. Gets assigned the first time getInstance() is called.
     * Every call after that returns this same object.
     */
    private static DatabaseConnection instance;

    /**
     * ATTRIBUTE: connection
     *
     * The actual open connection to the MySQL database.
     * This is what every other class ultimately needs — a live link to MySQL
     * through which SQL queries can be sent and results received.
     *
     * - "private"      : only accessible within this class
     * - NOT "static"   : belongs to the DatabaseConnection object (not the class),
     *                    it represents the live session for that instance
     */
    private Connection connection;

    /**
     * ATTRIBUTE: URL
     *
     * The JDBC connection string that tells the driver:
     *  - "jdbc:mysql"           → use the MySQL JDBC driver
     *  - "localhost:3306"       → connect to MySQL running on this machine, port 3306
     *  - "warehouse_analytics"  → the specific database to connect to
     *
     * - "private static final" : shared across the class, never changes
     */
    private static final String URL = "jdbc:mysql://localhost:3306/warehouse_analytics";

    /**
     * ATTRIBUTE: USER
     *
     * The MySQL username used to authenticate the connection.
     * "root" is the default administrator account in MySQL.
     *
     * - "private static final" : shared across the class, never changes
     */
    private static final String USER = "root";

    /**
     * ATTRIBUTE: PASSWORD
     *
     * The MySQL password for the USER account above.
     * Hardcoded here for simplicity — in a production application this
     * would be stored in an environment variable or config file, never
     * directly in source code.
     *
     * - "private static final" : shared across the class, never changes
     */
    private static final String PASSWORD = "sahil15";

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR (private): DatabaseConnection()
     *
     * Establishes the MySQL connection when the object is first created.
     *
     * This constructor is "private" — this is the key mechanism of the Singleton pattern.
     * By making the constructor private, no other class can do "new DatabaseConnection()" directly.
     * The only way to get the instance is through getInstance(), which controls how many objects are created (only one)
     *
     * What happens inside:
     *  1. Class.forName("com.mysql.cj.jdbc.Driver")
     *       Loads the MySQL JDBC driver into memory so Java knows how to
     *       communicate with MySQL. Throws ClassNotFoundException if the
     *       MySQL driver JAR is missing from the project dependencies.
     *  2. DriverManager.getConnection(URL, USER, PASSWORD)
     *       Opens the actual connection to MySQL using the credentials above.
     *       Throws SQLException if the credentials are wrong, MySQL is not
     *       running, or the database doesn't exist.
     *  3. Prints success or error messages to the console.
     *
     * The try/catch blocks handle two different failure scenarios separately
     * so the error message tells you exactly what went wrong.
     */
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("✅ Connected to MySQL successfully.");
        } catch (ClassNotFoundException e) {
            // MySQL JDBC driver JAR is missing from project dependencies
            System.err.println("❌ MySQL Driver not found: " + e.getMessage());
        } catch (SQLException e) {
            // Wrong credentials, MySQL not running, or database does not exist
            System.err.println("❌ MySQL Connection failed: " + e.getMessage());
        }
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Singleton access): getInstance()
     *
     * The single entry point to get the DatabaseConnection object.
     *
     * - "static" : can be called without creating an object first
     *
     * How it works:
     *  - First call        : instance is null → creates a new DatabaseConnection
     *                        (which opens the MySQL connection) → stores it → returns it
     *  - Every call after  : instance already exists → skips creation → returns
     *                        the same object that was created on the first call
     *
     * This guarantees the constructor (and therefore the DB connection) runs
     * exactly once, no matter how many classes call getInstance().
     *
     * @return single shared DatabaseConnection instance
     */
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * METHOD: getConnection()
     *
     * Returns the live Connection object that other classes use to run SQL queries against MySQL.
     *
     * This method also includes a reconnect guard: before returning the connection, it checks whether the connection
     * is still open. If the connection was lost (e.g. MySQL restarted, network timeout, idle too long), it
     * automatically opens a new one before returning.
     *
     * Without this guard, any query run after a lost connection would throw a SQLException and crash the feature in use
     *
     * Called by virtually every class that needs the database:
     *  - UserManager, PasswordChangeService
     *  - DemandForecast, SupplierPerformance, ProfitabilityOptimization
     *  - WarehouseRepository
     *
     * @return open Connection to MySQL (reconnects automatically if needed)
     */
    public Connection getConnection() {
        try {
            // If connection is null or has been closed, open a neww one
            if (connection == null || connection.isClosed()) {
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
        } catch (SQLException e) {
            System.err.println("❌ Failed to reconnect: " + e.getMessage());
        }
        return connection;
    }

}
