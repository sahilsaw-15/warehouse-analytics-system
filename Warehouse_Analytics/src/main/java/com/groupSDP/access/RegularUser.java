package com.groupSDP.access;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

import com.groupSDP.ui.UserDashboard;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: RegularUser
 *
 * "extends User" means RegularUser INHERITS everything from the User class:
 *  - Attributes            : username, password, role (all private, defined in User)
 *  - Methods               : getUsername(), getRole()
 *  - Constructor logic     : handled by calling super() inside RegularUser's constructor
 *
 * RegularUser does NOT re-declare any of those attributes or methods — it only adds what is unique to a regular user:
 *  - The role is hardcoded to "USER"
 *  - openDashboard() opens the UserDashboard (not the AdminDashboard)
 *
 * OOP Principles applied:
 *  - Inheritance   : RegularUser extends User
 *  - Polymorphism  : openDashboard() overrides the abstract method from User,
 *                    providing the regular user-specific implementation
 */
public class RegularUser extends User {

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(with parameters): RegularUser(String username, String password)
     *
     * Creates a new RegularUser with the given username and password.
     *
     * The role is NOT a parameter because it is always "USER" for this class.
     *
     * "super(username, password, "USER")" calls the constructor of the
     * parent class (User) and passes the three required values up to it.
     * This is how the private attributes in User (username, password, role)
     * get their values — RegularUser cannot set them directly because they
     * are private to User.
     *
     * Called by:
     *  - UserManager.buildUser() when role = "USER" (after a successful login)
     *  - AdminDashboard.showCreateDialog() when an admin creates a new USER account
     *
     * @param username
     * @param password
     */
    public RegularUser(String username, String password) {
        super(username, password, "USER");
    }

    // -------------------------------------------------------------------------
    // OVERRIDE METHOD
    // -------------------------------------------------------------------------

    /**
     * METHOD (Override): openDashboard()
     *
     * This method provides the regular user-specific implementation of the
     * abstract method declared in User. Every subclass of User MUST implement this.
     *
     * What it does:
     *  1. Creates a new UserDashboard, passing "this" as the argument.
     *     "this" refers to the current RegularUser object itself — so the
     *     dashboard knows which user is logged in (used for the Change Password feature).
     *  2. Calls setVisible(true) to make the dashboard window appear on screen.
     *
     * Called by:
     *  - LoginFrame, after a successful login:
     *        user.openDashboard();
     */
    @Override
    public void openDashboard() {
        new UserDashboard(this).setVisible(true);
    }

}
