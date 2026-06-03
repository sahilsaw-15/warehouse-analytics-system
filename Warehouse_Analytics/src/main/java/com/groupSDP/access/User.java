package com.groupSDP.access;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: User (Abstract)
 *
 * This is the base class for all user types in the application.
 * It is declared "abstract", meaning you cannot create a User object directly (e.g. new User() is not allowed).
 * Instead, it serves as a blueprint that other classes (AdminUser, RegularUser) extend and build upon.
 *
 * This class applies three OOP principles:
 *  - Encapsulation : all attributes are private; access is controlled via getters/setters
 *  - Inheritance   : AdminUser and RegularUser extend this class and inherit its attributes/methods
 *  - Polymorphism  : openDashboard() is abstract — each subclass provides its own implementation
 */
public abstract class User {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: username
     *
     * - "private"      : only accessible within this class, not from outside
     * - "final"        : cannot be changed after the object is created (immutable)
     *
     * NO setter — once a user is created, their username is locked and cannot be modified
     */
    private final String username;

    /**
     * ATTRIBUTE: password
     *
     * - "private"      : only accessible within this class, not from outside
     * - NOT "final"    : can be changed via setPassword()
     *
     * NO getter - it can only be verified via authenticate()
     */
    private String password;

    /**
     * ATTRIBUTE: role
     *
     * - "private"      : only accessible within this class, not from outside
     * - "final"        : cannot be changed after the object is created (immutable)
     *
     * NO setter — once a user is created, their role is locked and cannot be modified
     * The role determines which dashboard the user sees after login (accessible features).
     */
    private final String role;

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR(with parameters): User(String username, String password, String role)
     *
     * It is called by the subclass constructors (AdminUser, RegularUser) via super(username, password, role)
     * Therefore, the attribute initialization is shared and not duplicated in each subclass.
     *
     * using "this." to distinguish between the attribute and the parameter (both share the same name)
     *
     * @param username
     * @param password
     * @param role
     */
    public User(String username, String password, String role) {
        this.username = username;   // assigns the parameter "username" to the attribute "username"
        this.password = password;   // assigns the parameter "password" to the attribute "password"
        this.role     = role;       // assigns the parameter "role" to the attribute "role"
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD (getter): getUsername()
     *
     * @return username (unique)
     */
    public String getUsername() {
        return username;
    }

    /**
     * METHOD (getter): getRole()
     *
     * @return role ("ADMIN"/"USER")
     */
    public String getRole() {
        return role;
    }

    /**
     * METHOD (abstract): openDashboard()
     *
     * core of Polymorphism in this project:
     * - AdminUser.openDashboard()      : opens AdminDashboard
     * - RegularUser.openDashboard()    : opens UserDashboard
     *
     * In LoginFrame, after a successful login, the code calls: user.openDashboard()
     * Java automatically runs the correct version depending on whether "user" is an AdminUser or a RegularUser.
     * No need for an "if/else".
     */
    public abstract void openDashboard();

}
