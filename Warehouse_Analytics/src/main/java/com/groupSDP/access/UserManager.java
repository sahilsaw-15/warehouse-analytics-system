package com.groupSDP.access;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: DatabaseConnection
 *
 * Brings DatabaseConnection into scope so this class can call DatabaseConnection.getInstance().getConnection()
 * to get the live MySQL connection for every database operation.
 */
import com.groupSDP.db.DatabaseConnection;

/**
 * IMPORT: java.sql.*
 *
 * The wildcard "*" imports everything from the java.sql package at once.
 * This covers all the database-related classes this file needs:
 *  - Connection                                : the live link to MySQL
 *  - PreparedStatement                         : a precompiled SQL statement with parameters
 *  - Statement                                 : a simple SQL statement with no parameters
 *  - ResultSet                                 : the table of results returned by a query
 *  - SQLException                              : general database error
 *  - SQLIntegrityConstraintViolationException  : thrown when a UNIQUE constraint is violated
 *                                                (e.g. inserting a username that already exists)
 */
import java.sql.*;

/**
 * IMPORT: ArrayList
 *
 * A resizable list implementation used to collect User objects returned by getAllUsers().
 */
import java.util.ArrayList;

/**
 * IMPORT: List
 *
 * The interface type used as the return type of getAllUsers().
 */
import java.util.List;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: UserManager
 *
 * Handles all user-related database operations: authentication, creation, deletion, and retrieval.
 * It is the single point of contact between the application and the MySQL "users" table.
 *
 * This class applies the SINGLETON design pattern — only one instance of UserManager exists during the entire runtime.
 * This ensures all parts of the application (LoginFrame, AdminDashboard/UserDashboard) share the same manager and
 * are always working with consistent data.
 *
 * Called by:
 *  - LoginFrame         : authenticate()
 *  - AdminDashboard     : addUser(), deleteUser(), getAllUsers()
 */
public class UserManager {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: instance
     *
     * Holds the one and only UserManager object that will ever exist.
     *
     * - "private"  : cannot be accessed from outside this class
     * - "static"   : belongs to the class itself, not to any object.
     *                This is essential for Singleton — it must exist before
     *                any object is created, and must persist across all calls.
     *
     * Starts as null. Gets assigned the first time getInstance() is called.
     * * Every call after that returns this same object.
     */
    private static UserManager instance;

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(without parameters): UserManager()
     *
     * Private for the same reason as DatabaseConnection — prevents any other
     * class from doing "new UserManager()" directly, enforcing the Singleton.
     *
     * Empty because UserManager stores no connection as an attribute. Each method opens its own connection when needed
     * via DatabaseConnection.getInstance().getConnection().
     */
    private UserManager() {}

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Singleton access): getInstance()
     *
     * The single entry point to get the UserManager object.
     *
     * - "static" : can be called without creating an object first
     *
     * How it works:
     *  - First call  : instance is null → creates a new UserManager → stores it → returns it
     *  - Every call after : instance already exists → skips creation →
     *                       returns the same object that was created on the first call
     *
     * @return single shared UserManager instance
     */
    public static UserManager getInstance() {
        if (instance == null) instance = new UserManager();
        return instance;
    }

    /**
     * METHOD: authenticate(String username, String password)
     *
     * Verifies a login attempt by looking up the username in MySQL and comparing the stored password
     * with the one provided.
     *
     * How it works:
     *  1. Queries MySQL for the record matching the given username
     *  2. If a record is found, compares the stored password directly using String.equals()
     *  3. If passwords match, calls buildUser() to create the correct User subtype (AdminUser/RegularUser) and returns it
     *  4. If no match or user not found, returns null
     *
     * "PreparedStatement":
     *  The "?" placeholder means the username value is passed separately.
     *  PreparedStatement treats the input as pure data, never as executable SQL.
     *
     * Called by: LoginFrame, after the user clicks Login or presses ENTER
     *
     * @param username  The username typed in the login form
     * @param password  The password typed in the login form
     * @return The matching User object (AdminUser or RegularUser), or null if invalid
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT username, password, role FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                String role           = rs.getString("role");
                if (storedPassword.equals(password)) {
                    return buildUser(username, storedPassword, role);
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Authentication error: " + e.getMessage());
        }
        return null;
    }

    /**
     * METHOD: addUser(String username, String password, String role)
     *
     * Inserts a new user record into the MySQL "users" table.
     *
     * How it works:
     *  1. Builds an INSERT statement with three "?" placeholders
     *  2. Sets username, password, and role (forced to uppercase via toUpperCase())
     *  3. Executes the insert
     *  4. Returns true if successful
     *
     * Two separate catch blocks handle two different failure cases:
     *  - SQLIntegrityConstraintViolationException : the username already exists in the table
     *    (MySQL UNIQUE constraint on the username column)
     *    Returns false silently — no error printed, because this is an expected scenario handled by the UI
     *    ("Username already exists.")
     *  - SQLException : any other unexpected database error. Prints the error and returns false.
     *
     * Called by: AdminDashboard.showCreateDialog(), after the admin fills in the Create User form and clicks "Create"
     *
     * @param username
     * @param password
     * @param role
     * @return true  if the user was created successfully
     *         false if the username already exists or a DB error occurred
     */
    public boolean addUser(String username, String password, String role) {
        String sql = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, role.toUpperCase());
            ps.executeUpdate();
            return true;
        } catch (SQLIntegrityConstraintViolationException e) {
            return false;
        } catch (SQLException e) {
            System.err.println("❌ Add user error: " + e.getMessage());
            return false;
        }
    }

    /**
     * METHOD: deleteUser(String username)
     *
     * Removes a user record from the MySQL "users" table by username.
     *
     * How it works:
     *  1. Builds a DELETE statement targeting the given username
     *  2. executeUpdate() returns the number of rows affected
     *  3. Returns true if at least 1 row was deleted ("> 0"), false otherwise
     *
     * The caller (AdminDashboard) is responsible for:
     *  - Making sure a row is selected before calling this
     *  - Preventing deletion of the currently logged-in user
     *  - Asking for confirmation before calling this
     *
     * @param username
     * @return true  if the user was found and deleted
     *         false if no user with that username existed, or a DB error occurred
     */
    public boolean deleteUser(String username) {
        String sql = "DELETE FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Delete user error: " + e.getMessage());
            return false;
        }
    }

    /**
     * METHOD: getAllUsers()
     *
     * Retrieves every user record from the MySQL "users" table and returns them as a list of User objects.
     *
     * How it works:
     *  1. Runs a SELECT * with no WHERE clause — fetches all rows
     *  2. Uses a plain Statement (not PreparedStatement) because there are no parameters to set
     *  3. Iterates through every row in the ResultSet
     *  4. For each row, calls buildUser() to create the correct subtype
     *  5. Adds each User to the ArrayList
     *  6. Returns the completed list
     *
     * If no users exist or a DB error occurs, returns an empty list.
     *
     * Called by: AdminDashboard.refreshTable(), which populates the Manage Users table on load and
     * after every create/delete action
     *
     * @return list of all User objects in the database
     */
    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT username, password, role FROM users";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                users.add(buildUser(
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                ));
            }
        } catch (SQLException e) {
            System.err.println("❌ Get all users error: " + e.getMessage());
        }
        return users;
    }

    /**
     * METHOD: buildUser(String username, String password, String role)
     *
     * This private helper method is one that exists only to support other methods inside the same class.
     *
     * Its job is to translate a role string from the database into the correct User subclass object.
     * The "ADMIN" or "USER" string stored in MySQL determines which Java object gets created.
     *
     * Called by: authenticate() and getAllUsers() — any time a User object needs to be constructed from a database row
     *
     * @param username
     * @param password
     * @param role
     * @return AdminUser/RegularUser
     */
    private User buildUser(String username, String password, String role) {
        if ("ADMIN".equalsIgnoreCase(role)) {
            return new AdminUser(username, password);
        } else {
            return new RegularUser(username, password);
        }
    }

}
