package com.groupSDP.access;

// -------------------------------------------------------------------------
// INTERFACE
// -------------------------------------------------------------------------

/**
 * INTERFACE: PasswordChangeable
 *
 * PasswordChangeable defines two abilities that any password-management class must have:
 *  1. The ability to validate the current password
 *  2. The ability to update the password to a new one
 *
 * Implemented by:
 *  - PasswordChangeService — the real implementation that talks to MySQL
 *
 * Used by:
 *  - ChangePasswordPanel — holds a reference of type PasswordChangeable
 */
public interface PasswordChangeable {

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (signature): validateCurrentPassword(String username, String currentPassword)
     *
     * Purpose:
     * Checks whether the current password the user typed matches the password currently stored for that user.
     * This is the verification step BEFORE allowing a password change.
     *
     * Implemented in PasswordChangeService as:
     *  → SELECT password FROM users WHERE username = ?
     *    then compares the result with currentPassword
     *
     * @param username
     * @param currentPassword
     * @return true  if the typed password matches the stored password
     *         false if it does not match or if the user is not found
     */
    boolean validateCurrentPassword(String username, String currentPassword);

    /**
     * METHOD (signature): updatePassword(String username, String newPassword)
     *
     * Purpose:
     * Saves the new password for the given user, replacing the old one.
     * Only called AFTER validateCurrentPassword() returns true, and AFTER confirming the 2 "new password" fields match.
     *
     * Implemented in PasswordChangeService as:
     *  → UPDATE users SET password = ? WHERE username = ?
     *
     * @param username
     * @param newPassword
     * @return true  if the password was successfully updated in the database
     *         false if the update failed
     */
    boolean updatePassword(String username, String newPassword);

}
