package com.groupSDP.ui;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

import com.groupSDP.access.User;
import com.groupSDP.access.UserManager;

import java.awt.*;
import javax.swing.*;

/**
 * IMPORT: DefaultTableModel
 *
 * The data model behind the JTable. Stores rows and columns of data, and is passed between methods
 * (buildManageUsersPanel, showCreateDialog, deleteSelected, refreshTable) so the table can be updated without
 * recreating it from scratch.
 *
 * Imported separately because it is in javax.swing.table, not in javax.swing itself
 * The wildcard "javax.swing.*" does not cover sub-packages.
 */
import javax.swing.table.DefaultTableModel;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: AdminDashboard
 *
 * The dashboard shown to users with the ADMIN role after login.
 *
 * AdminDashboard adds exactly ONE thing on top of that foundation:
 * the "ADMIN" section in the sidebar with a "Manage Users" button through buildExtraButtons().
 *
 * The Manage Users panel allows the admin to:
 *  - View all users in a table (username + role)
 *  - Create new users
 *  - Delete existing users (with confirmation, blocked for own account)
 *
 * OOP Principles applied:
 *  - Inheritance   : AdminDashboard extends DashboardFrame, reusing all shared dashboard logic without duplicating it
 *  - Polymorphism  : buildExtraButtons() overrides the base version in DashboardFrame, which returns null
 */
public class AdminDashboard extends DashboardFrame {

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(with parameter): AdminDashboard(User user)
     *
     * Creates the admin dashboard for the given logged-in user.
     *
     * "super(user, "Warehouse Analytics – " + user.getUsername())"
     * calls DashboardFrame's constructor with two arguments:
     *  - user                                          : stored as currentUser in DashboardFrame
     *  - "Warehouse Analytics – " + user.getUsername() : the window title bar text
     *
     * Called by: AdminUser.openDashboard()
     *
     * @param user  AdminUser object that successfully logged in
     */
    public AdminDashboard(User user) {
        super(user, "Warehouse Analytics – " + user.getUsername());
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Override): buildExtraButtons()
     *
     * Provides the admin-specific content injected into the bottom section of the sidebar,
     * between "Change Password" and "Logout".
     *
     * "@Override" confirms this replaces the base version in DashboardFrame which returns null.
     * DashboardFrame calls this method automatically during buildBottomSection() — AdminDashboard does not call it.
     *
     * What it builds:
     *  - A panel with BoxLayout(Y_AXIS) — stacks label and button vertically
     *  - A top and bottom border (1px line) to visually separate this section
     *
     * @return JPanel containing the "ADMIN" label and "Manage Users" button
     */
    @Override
    protected JPanel buildExtraButtons() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(25, 50, 95));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 1, 0,
                new Color(50, 80, 130)));
        panel.add(createSectionLabel("ADMIN"));
        JButton manageUsersBtn = createSidebarButton("Manage Users");
        manageUsersBtn.addActionListener(e -> showPanel(buildManageUsersPanel()));
        panel.add(manageUsersBtn);

        return panel;
    }

    /**
     * METHOD: buildManageUsersPanel()
     *
     * Builds and returns the Manage Users feature panel displayed in the content area when "Manage Users" is clicked.
     *
     * Layout: BorderLayout with three sections:
     *  - NORTH  : "Manage Users" title label
     *  - CENTER : JTable wrapped in JScrollPane showing all users
     *  - SOUTH  : button row with "+ Create User" and "- Delete User"
     *
     * The DefaultTableModel is created with:
     *  - Column headers: "Username" and "Role"
     *  - 0 initial rows (refreshTable() populates it immediately after)
     *  - isCellEditable() overridden to return false — no cell can be edited by clicking on it directly in the table
     *
     * The tableModel is passed to showCreateDialog() and deleteSelected() so those methods can update the table data
     * without rebuilding the entire panel. refreshTable() is also called from both to reload the latest data from
     * MySQL after each create or delete.
     *
     * Called by: buildExtraButtons() → "Manage Users" button ActionListener
     *
     * @return fully built Manage Users Panel
     */
    private JPanel buildManageUsersPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Title
        JLabel title = new JLabel("Manage Users");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(new Color(30, 60, 114));
        panel.add(title, BorderLayout.NORTH);

        // Table
        DefaultTableModel tableModel = new DefaultTableModel(
                new String[]{"Username", "Role"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Arial", Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(30, 60, 114));
        table.getTableHeader().setForeground(Color.WHITE);
        refreshTable(tableModel); // populate immediately with current users from MySQL

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn = new JButton("+ Create User");
        JButton delBtn = new JButton("- Delete User");
        styleBtn(addBtn, new Color(40, 167, 69));
        styleBtn(delBtn, new Color(220, 53, 69));

        addBtn.addActionListener(e -> showCreateDialog(tableModel));
        delBtn.addActionListener(e -> deleteSelected(table, tableModel));

        btnPanel.add(addBtn);
        btnPanel.add(delBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    /**
     * METHOD: showCreateDialog(DefaultTableModel tableModel)
     *
     * Opens a modal dialog popup for creating a new user account.
     *
     * "modal" means the dialog blocks interaction with the dashboard window behind it until the dialog is closed.
     * This is set by passing "true" as the third argument to new JDialog(this, "Create New User", true).
     *
     * The dialog contains:
     *  - Username field (JTextField)
     *  - Password field (JPasswordField)
     *  - Role dropdown (JComboBox) with options "USER" and "ADMIN"
     *  - "Create" button
     *
     * "Create" button logic (step by step):
     *  1. Reads username (trimmed), password (trimmed), and selected role
     *  2. Checks if either field is empty → shows error dialog
     *  3. Calls UserManager.getInstance().addUser(u, p, r)
     *       - Returns true  : user created successfully
     *           → refreshTable() reloads the table with the new user
     *           → dialog.dispose() closes the dialog
     *           → success message shown
     *       - Returns false : username already exists (MySQL UNIQUE constraint)
     *           → shows "Username already exists." error dialog
     *           → dialog stays open for the admin to try a different username
     *
     * setLocationRelativeTo(this) : centers the dialog relative to the dashboard window, not the screen.
     *
     * dialog.setVisible(true) : must be called LAST — in Swing, making a modal dialog visible blocks execution on
     * the current thread until the dialog is closed. Any code after this line runs only after the dialog is dismissed.
     *
     * Called by: buildManageUsersPanel() → "+ Create User" button ActionListener
     *
     * @param tableModel  table model to refresh after a successful creation
     */
    // Create User
    private void showCreateDialog(DefaultTableModel tableModel) {
        JDialog dialog = new JDialog(this, "Create New User", true);
        dialog.setSize(350, 240);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new GridBagLayout());

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField usernameField   = new JTextField(15);
        JPasswordField passwordField = new JPasswordField(15);
        JComboBox<String> roleBox  = new JComboBox<>(new String[]{"USER", "ADMIN"});

        // "Username", "Password", "Role"
        gbc.gridx = 0; gbc.gridy = 0; dialog.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; dialog.add(usernameField, gbc);
        gbc.gridx = 0; gbc.gridy = 1; dialog.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; dialog.add(passwordField, gbc);
        gbc.gridx = 0; gbc.gridy = 2; dialog.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; dialog.add(roleBox, gbc);

        // Show ERROR if fields are empty. Check if username already exists, if not, create User.
        JButton confirm = new JButton("Create");
        styleBtn(confirm, new Color(40, 167, 69));
        confirm.addActionListener(e -> {
            String u = usernameField.getText().trim();
            String p = new String(passwordField.getPassword()).trim();
            String r = (String) roleBox.getSelectedItem();
            if (u.isEmpty() || p.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Fields cannot be empty.");
                return;
            }
            if (UserManager.getInstance().addUser(u, p, r)) {
                refreshTable(tableModel);
                dialog.dispose();
                JOptionPane.showMessageDialog(this, "User '" + u + "' created.");
            } else {
                JOptionPane.showMessageDialog(dialog, "Username already exists.");
            }
        });

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        dialog.add(confirm, gbc);
        dialog.setVisible(true); // blocks until dialog is closed
    }

    /**
     * METHOD: deleteSelected(JTable table, DefaultTableModel tableModel)
     *
     * Deletes the user currently selected in the table, with three safety checks.
     *
     * Safety check 1 — nothing selected:
     *  table.getSelectedRow() returns -1 if no row is highlighted. Shows an error.
     *
     * Safety check 2 — self-deletion blocked:
     *  Reads the username from the selected row using:
     *      tableModel.getValueAt(table.convertRowIndexToModel(row), 0)
     *  "convertRowIndexToModel(row)" is important — if the table has been sorted or filtered, the visible row index may
     *  differ from the model row index. This conversion ensures the correct row is always read. Column 0 is "Username".
     *  Compares with currentUser.getUsername() — inherited from DashboardFrame — to block self-deletion.
     *
     * Safety check 3 — confirmation dialog:
     *  JOptionPane.showConfirmDialog() shows a YES/NO popup.
     *  Returns JOptionPane.YES_OPTION only if the admin clicks "Yes".
     *  If the user clicks "No" or close the dialog, nothing happens.
     *
     * After confirmed deletion:
     *  - UserManager.getInstance().deleteUser(username) removes from MySQL
     *  - refreshTable(tableModel) reloads the table to reflect the change
     *
     * Called by: buildManageUsersPanel() → "- Delete User" button ActionListener
     *
     * @param table       JTable (needed to get the selected row index)
     * @param tableModel  table model to refresh after deletion
     */
    // Delete User
    private void deleteSelected(JTable table, DefaultTableModel tableModel) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a user first.");
            return;
        }
        // NOT able to delete your own user
        String username = (String) tableModel.getValueAt(
                table.convertRowIndexToModel(row), 0);
        if (username.equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, "You cannot delete your own account.");
            return;
        }
        // Confirmation
        int ok = JOptionPane.showConfirmDialog(this,
                "Delete user '" + username + "'?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ok == JOptionPane.YES_OPTION) {
            UserManager.getInstance().deleteUser(username);
            refreshTable(tableModel);
        }
    }

    // -------------------------------------------------------------------------
    // HELPER METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: refreshTable(DefaultTableModel tableModel)
     *
     * Reloads the Manage Users table with the latest data from MySQL.
     *
     * How it works:
     *  1. tableModel.setRowCount(0) — clears all existing rows from the table.
     *     Setting row count to 0 empties a DefaultTableModel without destroying the column structure.
     *  2. UserManager.getInstance().getAllUsers() — fetches all users from MySQL
     *  3. For each user, adds a new row with their username and role
     *
     * Called after every operation that changes the users table:
     *  - On panel open (initial population)
     *  - After a successful user creation
     *  - After a successful user deletion
     *
     * @param tableModel  table model to clear and fill
     */
    private void refreshTable(DefaultTableModel tableModel) {
        tableModel.setRowCount(0);
        for (User u : UserManager.getInstance().getAllUsers())
            tableModel.addRow(new Object[]{u.getUsername(), u.getRole()});
    }

    /**
     * METHOD: styleBtn(JButton btn, Color color)
     *
     * Applies consistent styling to the action buttons in the Manage Users panel. Avoids repeating the same styling
     * code for each button.
     *
     * Unlike createSidebarButton(), this method styles buttons that appear INSIDE the content area (not in the sidebar),
     * so they use a different visual style — solid colored background (green or red) instead of the dark blue sidebar style.
     *
     * Applied to: "+ Create User" (green), "- Delete User" (red), "Create" (green)
     *
     * @param btn    button to style
     * @param color  background color to apply (green for create, red for delete)
     */
    private void styleBtn(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

}
