package com.groupSDP.access;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

import com.groupSDP.ui.AdminDashboard;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: AdminUser
 *
 * "extends User" means AdminUser INHERITS everything from the User class:
 *  - Attributes            : username, password, role (all private, defined in User)
 *  - Methods               : getUsername(), getRole()
 *  - Constructor logic     : handled by calling super() inside AdminUser's constructor
 *
 * AdminUser does NOT re-declare any of those attributes or methods - it only adds what is unique to an admin:
 *  - The role is hardcoded to "ADMIN"
 *  - openDashboard() opens the AdminDashboard (not the regular UserDashboard)
 *
 * OOP Principles applied:
 *  - Inheritance   : AdminUser extends User
 *  - Polymorphism  : openDashboard() overrides the abstract method from User,
 *                    providing the admin-specific implementation
 */
public class AdminUser extends User {

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(with parameters): AdminUser(String username, String password)
     *
     * Creates a new AdminUser with the given username and password.
     *
     * The role is NOT a parameter because it is always "ADMIN" for this class.
     *
     * "super(username, password, "ADMIN")" calls the constructor of the
     * parent class (User) and passes the three required values up to it.
     * This is how the private attributes in User (username, password, role)
     * get their values — AdminUser cannot set them directly because they
     * are private to User.
     *
     * Called by:
     *  - UserManager.buildUser() when role = "ADMIN" (after a successful login)
     *  - AdminDashboard.showCreateDialog() when an admin creates a new ADMIN user
     *
     * @param username
     * @param password
     */
    public AdminUser(String username, String password) {
        super(username, password, "ADMIN");
    }

    // -------------------------------------------------------------------------
    // OVERRIDE METHOD
    // -------------------------------------------------------------------------

    /**
     * METHOD (Override): openDashboard()
     *
     * This method provides the admin-specific implementation of the abstract
     * method declared in User. Every subclass of User MUST implement this.
     *
     * What it does:
     *  1. Creates a new AdminDashboard, passing "this" as the argument.
     *     "this" refers to the current AdminUser object itself — so the
     *     dashboard knows which user is logged in (used for blocking self-deletion in Manage Users).
     *  2. Calls setVisible(true) to make the dashboard window appear on screen.
     *
     * Called by:
     *  - LoginFrame, after a successful login:
     *        user.openDashboard();
     */
    @Override
    public void openDashboard() {
        new AdminDashboard(this).setVisible(true);
    }

}
