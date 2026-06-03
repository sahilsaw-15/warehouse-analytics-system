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
 * Wildcard import that covers everything needed from the sql package:
 *  - Connection        : the live link to MySQL
 *  - PreparedStatement : a precompiled SQL statement with parameters
 *  - ResultSet         : the table of results returned by a query
 *  - SQLException      : general database error
 */
import java.sql.*;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: PasswordChangeService
 *
 * Provides the real MySQL-backed implementation of the PasswordChangeable interface.
 * It handles two responsibilities:
 *  1. Verifying that the user knows their current password before allowing a change
 *  2. Updating the password in MySQL once all validations pass
 *
 * "implements PasswordChangeable" means it MUST provide a concrete body for both methods declared in that
 * interface — validateCurrentPassword() and updatePassword() — otherwise the code will not compile.
 *
 */
public class PasswordChangeService implements PasswordChangeable {

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Override): validateCurrentPassword(String username, String currentPassword)
     *
     * Checks whether the password typed in the "Current Password" field matches the password currently stored
     * for that user in MySQL BEFORE the password is changed.
     *
     * "@Override" to fulfill the PasswordChangeable interface.
     *
     * How it works:
     *  1. Builds a SELECT query to fetch the stored password for the given username
     *  2. Uses a PreparedStatement with a "?" placeholder for the username
     *  3. Executes the query and moves to the first row with rs.next()
     *  4. If a row exists, compares the typed password with the stored password
     *  5. Returns true if they match, false if they don't match or user not found
     *
     * Called by: ChangePasswordPanel.handleSave()
     *
     * @param username
     * @param currentPassword
     * @return true  if the typed password matches the stored password
     *         false if it does not match, user not found, or a DB error occurred
     */
    @Override
    public boolean validateCurrentPassword(String username, String currentPassword) {
        String sql = "SELECT password FROM users WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return currentPassword.equals(rs.getString("password"));
            }
        } catch (SQLException e) {
            System.err.println("❌ Validate password error: " + e.getMessage());
        }
        return false;
    }

    /**
     * METHOD (Override): updatePassword(String username, String newPassword)
     *
     * Replaces the stored password for the given user in MySQL with the new one AFTER validateCurrentPassword()
     * returns true in ChangePasswordPanel — meaning the user proved they know their current password.
     *
     * "@Override" to fulfill the PasswordChangeable interface
     *
     * How it works:
     *  1. Builds an UPDATE statement with two "?" placeholders —
     *     one for the new password, one for the username in the WHERE clause
     *  2. ps.setString(1, newPassword) fills the first "?" — the new password
     *  3. ps.setString(2, username)    fills the second "?" — the username to target
     *  4. ps.executeUpdate() runs the UPDATE and returns the number of rows affected
     *  5. "> 0" means at least one row was updated → returns true
     *     "= 0" means no row matched the username → returns false
     *
     * This method updates MySQL directly. This is fine because authentication always re-reads from MySQL on every login
     *
     * Called by: ChangePasswordPanel.handleSave()
     *
     * @param username
     * @param newPassword
     * @return true  if the password was successfully updated
     *         false if no matching user was found or a DB error occurred
     */
    @Override
    public boolean updatePassword(String username, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE username = ?";
        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newPassword);
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("❌ Update password error: " + e.getMessage());
        }
        return false;
    }

}
