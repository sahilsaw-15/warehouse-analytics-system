package com.groupSDP.ui;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: PasswordChangeable
 *
 * Used as the type of the passwordService attribute — the panel depends on the interface, not the specific
 * implementation (PasswordChangeService).
 * This is what decouples the panel from the database logic.
 */
import com.groupSDP.access.PasswordChangeable;

import javax.swing.*;
import java.awt.*;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: ChangePasswordPanel
 *
 * A feature panel that allows any logged-in user to change their password.
 *
 * This class:
 *  - It does NOT depend directly on PasswordChangeService (the MySQL implementation)
 *  - It depends on PasswordChangeable (the interface / contract)
 *  - The actual implementation is injected from outside via the constructor
 *  - This means the panel could work with any PasswordChangeable implementation without changing any line of its code
 *
 * Called by: DashboardFrame.buildBottomSection() → "Change Password" button:
 *   new ChangePasswordPanel(new PasswordChangeService(), currentUser.getUsername())
 */
public class ChangePasswordPanel extends JPanel {

    // -------------------------------------------------------------------------
    // CONSTANTS
    // -------------------------------------------------------------------------

    private static final Color PRIMARY = new Color(30, 60, 114);
    private static final Color BG      = Color.WHITE;

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: passwordService
     *
     * The service responsible for validating and updating passwords.
     * Declared as PasswordChangeable (the interface) rather than PasswordChangeService (the concrete class).
     *
     * - "final"   : never replaced
     *
     * Injected from outside via the constructor — DEPENDENCY INJECTION. The panel does not create its own service,
     * it receives one.
     */
    private final PasswordChangeable passwordService;

    /**
     * ATTRIBUTE: username
     *
     * The username of the currently logged-in user. Passed to passwordService methods so they know which account to
     * validate and update in MySQL.
     *
     * - "final"   : the username never changes during a session
     *
     * Received from DashboardFrame via currentUser.getUsername() when the panel is created.
     */
    private final String             username;

    /**
     * ATTRIBUTE: currentPasswordField
     *
     * The input field for the user's current password.
     * Declared as an attribute (not a local variable) so that handleSave() can read its value and clearResults() can
     * clear it after a successful save.
     *
     * JPasswordField hides the typed characters.
     */
    private JPasswordField currentPasswordField;

    /**
     * ATTRIBUTE: newPasswordField
     *
     * The input field for the user's desired new password.
     * Declared as an attribute (not a local variable) so that handleSave() can read its value and clearResults() can
     * clear it after a successful save.
     */
    private JPasswordField newPasswordField;

    /**
     * ATTRIBUTE: confirmPasswordField
     *
     * The input field for confirming the new password.
     * Compared against newPasswordField in handleSave() to ensure the user typed the same new password twice.
     */
    private JPasswordField confirmPasswordField;

    /**
     * ATTRIBUTE: messageLabel
     *
     * Displays feedback messages to the user below the form fields.
     * Declared as an attribute so showMessage() can update it
     * from outside buildFormPanel().
     *
     * Initialized with " " (a single space) so it reserves vertical space in the layout before any message appears.
     */
    private JLabel         messageLabel;

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------
    /**
     * CONSTRUCTOR(with parameters): ChangePasswordPanel(PasswordChangeable passwordService, String username)
     *
     * Creates the panel and immediately builds its UI.
     *
     * Called by: DashboardFrame.buildBottomSection() → "Change Password" button:
     *   new ChangePasswordPanel(new PasswordChangeService(), currentUser.getUsername())
     *
     * @param passwordService  service to use for validating and updating passwords
     * @param username         username of the currently logged-in user
     */
    public ChangePasswordPanel(PasswordChangeable passwordService, String username) {
        this.passwordService = passwordService;
        this.username        = username;
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(buildTitlePanel(), BorderLayout.NORTH);
        add(buildFormPanel(),  BorderLayout.CENTER);
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: buildTitlePanel()
     *
     * Builds and returns the title section at the top of the panel.
     *
     * Uses BorderLayout:
     *  - WEST  : "Change Password"
     *  - SOUTH : "Update your account password"
     *
     * @return fully built title panel
     */
    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JLabel title = new JLabel("Change Password");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY);
        panel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Update your account password");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);
        panel.add(subtitle, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * METHOD: buildFormPanel()
     *
     * Builds and returns the form section containing the password fields, message label, and Save button.
     *
     * Components added (row by row):
     *  Row 0 — "Current Password:" label (col 0) + currentPasswordField (col 1)
     *  Row 1 — "New Password:" label (col 0) + newPasswordField (col 1)
     *  Row 2 — "Confirm New Password:" label (col 0) + confirmPasswordField (col 1)
     *  Row 3 — messageLabel (spans both columns, centered)
     *  Row 4 — "Save Password" button (spans both columns, centered)
     *
     * @return outer panel containing the centered form card
     */
    private JPanel buildFormPanel() {
        // Outer panel centers the form card
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(BG);

        // Form card
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(new Color(245, 247, 250));
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(35, 50, 35, 50)));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets  = new Insets(8, 8, 8, 8);
        gbc.anchor  = GridBagConstraints.WEST;
        gbc.fill    = GridBagConstraints.HORIZONTAL;

        // Current Password
        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Current Password:"), gbc);
        currentPasswordField = new JPasswordField();
        currentPasswordField.setPreferredSize(new Dimension(230, 30));
        gbc.gridx = 1;
        form.add(currentPasswordField, gbc);

        // New Password
        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("New Password:"), gbc);
        newPasswordField = new JPasswordField();
        newPasswordField.setPreferredSize(new Dimension(230, 30));
        gbc.gridx = 1;
        form.add(newPasswordField, gbc);

        // Confirm New Password
        gbc.gridx = 0; gbc.gridy = 2;
        form.add(new JLabel("Confirm New Password:"), gbc);
        confirmPasswordField = new JPasswordField();
        confirmPasswordField.setPreferredSize(new Dimension(230, 30));
        gbc.gridx = 1;
        form.add(confirmPasswordField, gbc);

        // Message label
        messageLabel = new JLabel(" ");
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        form.add(messageLabel, gbc);

        // Save button
        JButton saveBtn = new JButton("Save Password");
        saveBtn.setBackground(PRIMARY);
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFocusPainted(false);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 13));
        saveBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        saveBtn.setPreferredSize(new Dimension(160, 36));
        saveBtn.addActionListener(e -> handleSave());
        gbc.gridy = 4;
        gbc.fill  = GridBagConstraints.NONE;
        form.add(saveBtn, gbc);

        outer.add(form);
        return outer;
    }

    /**
     * METHOD: handleSave()
     *
     * Runs all validations in order when "Save Password" is clicked, then updates the password if all checks pass.
     *
     * Each validation uses "return" to stop execution immediately if it fails — EARLY RETURN pattern.
     *
     * VALIDATION SEQUENCE (in order):
     *
     *  1. EMPTY FIELDS CHECK
     *     If any of the three fields is blank, shows an error and stops.
     *     All three must be filled before any other check runs.
     *
     *  2. NEW PASSWORDS MATCH CHECK
     *     Compares newPasswordField and confirmPasswordField.
     *     If they differ, the user mistyped — shows error and stops.
     *
     *  3. SAME AS CURRENT CHECK
     *     If the new password is identical to the current one, there is nothing to change — shows error and stops.
     *
     *  4. CURRENT PASSWORD CORRECT CHECK
     *     Calls passwordService.validateCurrentPassword(username, currentPwd) which queries MySQL to verify the
     *     typed current password matches what is stored. If incorrect, shows error and stops.
     *     This is intentionally the LAST validation — it involves a database call, so cheaper checks run first.
     *
     *  5. UPDATE PASSWORD
     *     All validations passed. Calls passwordService.updatePassword(username, newPwd) which runs
     *     UPDATE users SET password = ? WHERE username = ? in MySQL.
     *      - Success : shows green success message, clears all three fields
     *      - Failure : shows red error message (unexpected DB error)
     *
     * Called by: saveBtn ActionListener in buildFormPanel()
     */
    private void handleSave() {
        String currentPwd = new String(currentPasswordField.getPassword());
        String newPwd     = new String(newPasswordField.getPassword());
        String confirmPwd = new String(confirmPasswordField.getPassword());

        if (currentPwd.isEmpty() || newPwd.isEmpty() || confirmPwd.isEmpty()) {
            showMessage("⚠  All fields are required.", new Color(200, 50, 50));
            return;
        }

        if (!newPwd.equals(confirmPwd)) {
            showMessage("⚠  New passwords do not match.", new Color(200, 50, 50));
            return;
        }

        if (newPwd.equals(currentPwd)) {
            showMessage("⚠  New password must be different from current.", new Color(200, 50, 50));
            return;
        }

        if (!passwordService.validateCurrentPassword(username, currentPwd)) {
            showMessage("⚠  Current password is incorrect.", new Color(200, 50, 50));
            return;
        }

        if (passwordService.updatePassword(username, newPwd)) {
            showMessage("✔  Password updated successfully.", new Color(40, 140, 60));
            currentPasswordField.setText("");
            newPasswordField.setText("");
            confirmPasswordField.setText("");
        } else {
            showMessage("⚠  Failed to update password. Try again.", new Color(200, 50, 50));
        }
    }

    // -------------------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: showMessage(String text, Color color)
     *
     * Updates the messageLabel with a new message and color.
     * Extracted into its own method to avoid repeating the same two lines across every validation check in handleSave()
     *
     * Called by: handleSave() — once per validation outcome
     *
     * @param text   message text to display
     * @param color  color to apply to the message text
     */
    private void showMessage(String text, Color color) {
        messageLabel.setText(text);
        messageLabel.setForeground(color);
    }
}
