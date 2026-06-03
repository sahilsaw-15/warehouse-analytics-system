package com.groupSDP.ui;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: User
 *
 * Brings the abstract User class into scope. Used as the type of the variable that holds the result of
 * authenticate() — which returns either an AdminUser, a RegularUser, or null.
 */
import com.groupSDP.access.User;

/**
 * IMPORT: UserManager
 *
 * Brings the UserManager Singleton into scope so the login action can call UserManager.getInstance().authenticate()
 * to verify credentials.
 */
import com.groupSDP.access.UserManager;

/**
 * IMPORT: javax.swing.*
 *
 * Wildcard import covering all Swing UI components:
 *  - JFrame            : the base window class that LoginFrame extends
 *  - JPanel            : a container used to group and arrange UI components
 *  - JLabel            : displays non-editable text
 *  - JTextField        : single-line text input
 *  - JPasswordField    : single-line text input that hides characters
 *  - JButton           : a clickable button
 *  - JSeparator        : a horizontal or vertical dividing line
 *  - BorderFactory     : creates decorative borders for panels and fields
 *  - GridLayout        : arranges components in a grid of rows and columns
 *  - GridBagLayout     : a flexible layout that positions components using constraints
 *  - GridBagConstraints: the settings object that controls position and size
 *                         of each component inside a GridBagLayout
 *  - SwingConstants    : constants like CENTER, LEFT, RIGHT used for alignment
 */
import javax.swing.*;

/**
 * IMPORT: java.awt.*
 *
 * Wildcard import covering all AWT (Abstract Window Toolkit) classes:
 *  - Color     : defines RGB colors for backgrounds, text, borders
 *  - Font      : defines font family, style (BOLD/PLAIN), and size
 *  - Dimension : defines width and height for sizing components
 *  - Insets    : defines padding (top, left, bottom, right) around components
 *  - Cursor    : changes the mouse cursor appearance
 */
import java.awt.*;

/**
 * IMPORT: ActionListener
 *
 * An interface from java.awt.event used to listen for button click events and ENTER key presses.
 * The loginAction variable is of this type.
 */
import java.awt.event.ActionListener;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: LoginFrame
 *
 * The login window — the first thing the user sees after the application starts.
 * It is a JFrame (a desktop window) split into two equal panels side by side:
 *  - Left panel  : branding
 *  - Right panel : login form
 *
 * Lifecycle:
 *  1. Created by Main.main()
 *  2. Displays the login form to the user
 *  3. On successful login → dispose() destroys this window,
 *  4. user.openDashboard() opens the dashboard
 *  4. On logout from the dashboard → a new LoginFrame is created again
 */
public class LoginFrame extends JFrame {

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR: LoginFrame()
     *
     * Sets up and configures the window itself before building its contents.
     *
     * "super("Warehouse Analytics")" calls JFrame's constructor
     *
     * Configuration calls:
     *  - setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE)
     *      When the user clicks the X button, the entire application exits.
     *      Without this, clicking X would hide the window but keep the Java process running in the background.
     *
     *  - setSize(750, 450)
     *      Sets the window to 750px wide × 450px tall.
     *
     *  - setLocationRelativeTo(null)
     *      Centers the window on the screen. Passing null means "center relative to the entire screen."
     *
     *  - setResizable(false)
     *      Prevents the user from resizing the login window.
     *
     *  - buildUI()
     *      Calls the private method that builds and adds all UI components. Separated from the constructor.
     */
    public LoginFrame() {
        super("Warehouse Analytics");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 450);
        setLocationRelativeTo(null);
        setResizable(false);
        buildUI();
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: buildUI()
     *
     * Assembles the top-level layout of the window — two panels side by side.
     *
     * "setLayout(new GridLayout(1, 2))" divides the window into a grid of 1 row and 2 columns.
     * Each column takes exactly half the window width.
     *  - Column 1 → buildLeftPanel()  (branding)
     *  - Column 2 → buildRightPanel() (login form)
     *
     * Called by the constructor once during window creation.
     */
    private void buildUI() {
        setLayout(new GridLayout(1, 2));
        add(buildLeftPanel());
        add(buildRightPanel());
    }

    // -------------------------------------------------------------------------
    // LEFT PANEL — Branding
    // -------------------------------------------------------------------------
    private JPanel buildLeftPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(30, 60, 114));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.insets = new Insets(8, 20, 8, 20);
        gbc.anchor = GridBagConstraints.CENTER;

        // App name
        JLabel appName = new JLabel("WAREHOUSE");
        appName.setFont(new Font("Arial", Font.BOLD, 28));
        appName.setForeground(Color.WHITE);
        gbc.gridy = 0;
        panel.add(appName, gbc);

        JLabel appName2 = new JLabel("ANALYTICS");
        appName2.setFont(new Font("Arial", Font.BOLD, 28));
        appName2.setForeground(Color.WHITE);
        gbc.gridy = 1;
        panel.add(appName2, gbc);

        // Divider
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(255, 255, 255, 80));
        sep.setPreferredSize(new Dimension(160, 1));
        gbc.gridy = 2;
        gbc.insets = new Insets(10, 20, 10, 20);
        panel.add(sep, gbc);

        // Tagline
        JLabel line1 = new JLabel("Supply Chain");
        line1.setFont(new Font("Arial", Font.PLAIN, 14));
        line1.setForeground(new Color(180, 200, 230));
        gbc.gridy = 3;
        gbc.insets = new Insets(4, 20, 2, 20);
        panel.add(line1, gbc);

        JLabel line2 = new JLabel("Intelligence");
        line2.setFont(new Font("Arial", Font.PLAIN, 14));
        line2.setForeground(new Color(180, 200, 230));
        gbc.gridy = 4;
        panel.add(line2, gbc);

        JLabel line3 = new JLabel("Platform");
        line3.setFont(new Font("Arial", Font.PLAIN, 14));
        line3.setForeground(new Color(180, 200, 230));
        gbc.gridy = 5;
        panel.add(line3, gbc);

        return panel;
    }

    // -------------------------------------------------------------------------
    // RIGHT PANEL — Login Form
    // -------------------------------------------------------------------------
    private JPanel buildRightPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        // Heading
        JLabel heading = new JLabel("Welcome Back");
        heading.setFont(new Font("Arial", Font.BOLD, 22));
        heading.setForeground(new Color(30, 60, 114));
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 2, 0);
        panel.add(heading, gbc);

        JLabel subheading = new JLabel("Sign in to continue");
        subheading.setFont(new Font("Arial", Font.PLAIN, 12));
        subheading.setForeground(Color.GRAY);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 20, 0);
        panel.add(subheading, gbc);

        // Username label and field
        JLabel userLabel = new JLabel("Username");
        userLabel.setFont(new Font("Arial", Font.BOLD, 12));
        userLabel.setForeground(new Color(60, 60, 60));
        gbc.gridy = 2;
        gbc.insets = new Insets(6, 0, 4, 0);
        panel.add(userLabel, gbc);

        JTextField usernameField = new JTextField();
        usernameField.setFont(new Font("Arial", Font.PLAIN, 13));
        usernameField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(usernameField, gbc);

        // Password label and field
        JLabel passLabel = new JLabel("Password");
        passLabel.setFont(new Font("Arial", Font.BOLD, 12));
        passLabel.setForeground(new Color(60, 60, 60));
        gbc.gridy = 4;
        gbc.insets = new Insets(6, 0, 4, 0);
        panel.add(passLabel, gbc);

        JPasswordField passwordField = new JPasswordField();
        passwordField.setFont(new Font("Arial", Font.PLAIN, 13));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(passwordField, gbc);

        // Error label — hidden unless login fails
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        errorLabel.setForeground(new Color(200, 50, 50));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 6, 0);
        panel.add(errorLabel, gbc);

        // Login button
        JButton loginBtn = new JButton("Login");
        loginBtn.setBackground(new Color(30, 60, 114));
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setFont(new Font("Arial", Font.BOLD, 14));
        loginBtn.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        gbc.gridy = 7;
        gbc.insets = new Insets(4, 0, 0, 0);
        panel.add(loginBtn, gbc);

        // Login action
        ActionListener loginAction = e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            User user = UserManager.getInstance().authenticate(username, password);
            if (user != null) {
                dispose();
                user.openDashboard();
            } else {
                errorLabel.setText("⛔ Invalid username or password.");
                passwordField.setText("");
            }
        };

        // ENTER in username field → move focus to password field
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());

        /**
         * loginBtn.addActionListener(loginAction)
         *
         * Wires the loginAction to the login button.
         * Fires when the user clicks the button.
         */
        loginBtn.addActionListener(loginAction);

        /**
         * passwordField.addActionListener(loginAction)
         *
         * Wires the loginAction to the password field.
         * Fires when the user presses ENTER while the password field is focused.
         */
        passwordField.addActionListener(loginAction);

        /**
         * getRootPane().setDefaultButton(loginBtn)
         *
         * Makes loginBtn the "default button" of the window.
         * The default button fires when ENTER is pressed and NO other
         * component consumes the key event first.
         *
         * In practice:
         *  - ENTER on usernameField → consumed by its own ActionListener → focus moves
         *  - ENTER on passwordField → consumed by its own ActionListener → loginAction fires
         *  - ENTER anywhere else    → default button fires               → loginAction fires
         */
        getRootPane().setDefaultButton(loginBtn);

        return panel;
    }

}
