package com.groupSDP.ui;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

import com.groupSDP.access.User;
import javax.swing.*;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: UserDashboard
 *
 * The dashboard shown to users with the USER (regular) role after login.
 *
 * UserDashboard adds NOTHING on top of that foundation.
 *
 * Its only job is to:
 *  1. Pass the user and title to DashboardFrame via super()
 *  2. Return null from buildExtraButtons() to signal that no extra sidebar buttons should be added
 *
 * OOP Principles applied:
 *  - Inheritance  : UserDashboard extends DashboardFrame, reusing everything without writing any line of layout code
 *  - Polymorphism : buildExtraButtons() overrides the base version — both the base class and UserDashboard return null,
 *                   but the override is still declared explicitly for clarity and to satisfy the condition
 */
public class UserDashboard extends DashboardFrame {

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(with parameter): UserDashboard(User user)
     *
     * Creates the regular user dashboard for the given logged-in user.
     *
     * "super(user, "Warehouse Analytics - " + user.getUsername())"
     * calls DashboardFrame's constructor with two arguments:
     *  - user                                          : stored as currentUser in DashboardFrame
     *  - "Warehouse Analytics - " + user.getUsername() : the window title bar text
     *
     * Called by: RegularUser.openDashboard()
     *
     * @param user  RegularUser object that successfully logged in
     */
    public UserDashboard(User user) {
        super(user, "Warehouse Analytics - " + user.getUsername());
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (Override): buildExtraButtons()
     *
     * Returns null to signal that no extra sidebar buttons should be added for regular users.
     *
     * "@Override" confirms this replaces the base version in DashboardFrame, which also returns null.
     *
     * DashboardFrame.buildBottomSection() checks the return value:
     *  if (extra != null) { panel.add(extra); }
     * Since null is returned here, the extra section is simply skipped and the bottom section contains only
     * Change Password and Logout.
     *
     * @return null — no extra buttons for regular users
     */
    @Override
    protected JPanel buildExtraButtons() {
        return null;
    }

}
