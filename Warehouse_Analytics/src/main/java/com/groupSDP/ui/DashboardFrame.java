package com.groupSDP.ui;

// -------------------------------------------------------------------------
// IMPORT
// -------------------------------------------------------------------------

/**
 * IMPORT: User
 *
 * Brings the abstract User class into scope. Stored as the currentUser attribute so the dashboard always knows
 * who is logged in. Used to get the username for the ChangePasswordPanel.
 */
import com.groupSDP.access.User;

/**
 * IMPORTS: Features
 *
 * Each feature panel class is imported so the sidebar buttons can create and display them via showPanel().
 *  - MainAnalysis              : the default panel shown on open
 *  - DemandForecast            : monthly demand analysis
 *  - SupplierPerformance       : shipping efficiency analysis
 *  - ProfitabilityOptimization : profitability analysis
 */
import com.groupSDP.features.MainAnalysis;
import com.groupSDP.features.DemandForecast;
import com.groupSDP.features.SupplierPerformance;
import com.groupSDP.features.ProfitabilityOptimization;

/**
 * IMPORT: PasswordChangeService
 *
 * A new instance is created and passed to ChangePasswordPanel when the user clicks "Change Password" in the sidebar.
 */
import com.groupSDP.access.PasswordChangeService;

import javax.swing.*;
import java.awt.*;

/**
 * IMPORT: MouseAdapter
 *
 * A convenience class that implements the MouseListener interface with empty methods.
 * Only override the methods actually needed (mouseEntered and mouseExited here) without being forced to implement
 * all the others. Used for the hover color effect on buttons.
 */
import java.awt.event.MouseAdapter;

/**
 * IMPORT: MouseEvent
 *
 * Represents a mouse event. Required as the parameter type in mouseEntered() and mouseExited() methods inside
 * the MouseAdapter anonymous class.
 */
import java.awt.event.MouseEvent;

// -------------------------------------------------------------------------
// CLASS
// -------------------------------------------------------------------------

/**
 * CLASS: DashboardFrame (Abstract)
 *
 * The base class for all dashboard windows in the application.
 * It is "abstract" - only its subclasses (AdminDashboard, UserDashboard) can be created.
 *
 * DashboardFrame defines the complete shared structure of the dashboard:
 *  - The window configuration (size, maximize, minimum size)
 *  - The two-area layout: sidebar (WEST) + content area (CENTER)
 *  - The sidebar structure: header + scrollable feature buttons + bottom section
 *  - All four feature navigation buttons
 *  - The Change Password button (visible to all users)
 *  - The Logout button
 *  - The showPanel() method for switching content
 *  - Shared helper methods: createSidebarButton(), createSectionLabel()
 *
 * What subclasses add via buildExtraButtons():
 *  - AdminDashboard  : adds the "ADMIN" section with "Manage Users" button
 *  - UserDashboard   : returns null (no extras)
 *
 * OOP Principles applied:
 *  - Inheritance      : AdminDashboard and UserDashboard extend this class, inheriting all shared layout and behavior
 *  - Encapsulation    : private methods handle internal construction;
 *                       protected methods are shared with subclasses only
 */
public abstract class DashboardFrame extends JFrame {

    // -------------------------------------------------------------------------
    // ATTRIBUTES
    // -------------------------------------------------------------------------

    /**
     * ATTRIBUTE: currentUser
     *
     * Holds a reference to the User object that logged in. Passed in via the constructor from LoginFrame.
     *
     * - "protected" : accessible by this class AND its subclasses
     * - "final"     : the logged-in user never changes during a session —
     *                 assigned once in the constructor and never modified
     *
     * Used for:
     *  - Passing the username to ChangePasswordPanel
     *  - AdminDashboard checks currentUser.getUsername() to prevent an admin from deleting their own account
     */
    protected final User currentUser;

    /**
     * ATTRIBUTE: contentArea
     *
     * The right-side panel that displays whichever feature panel is currently active.
     * It acts as a "frame within a frame" — its contents are swapped out every time the user clicks a sidebar button
     * via showPanel().
     *
     * - "protected" : accessible by subclasses to manipulate the content area directly
     * - NOT "final" : its contents change every time showPanel() is called, but the panel object itself stays the same
     */
    protected JPanel contentArea;

    // -------------------------------------------------------------------------
    // CONSTRUCTORS
    // -------------------------------------------------------------------------

    /**
     * CONSTRUCTOR: DashboardFrame(User user, String title)
     *
     * Sets up the window and builds its contents. Called by subclass constructors via super(user, title).
     *
     * Window configuration:
     *  - setDefaultCloseOperation(EXIT_ON_CLOSE) : exits the app when closed
     *  - setSize(1400, 700)                      : fallback size if un-maximized
     *  - setExtendedState(MAXIMIZED_BOTH)        : opens fullscreen auto
     *  - setMinimumSize(900, 600)                : smallest the window can be resized to
     *  - setLocationRelativeTo(null)             : centers on screen (used if un-maximized)
     *
     * @param user   logged-in User object
     * @param title  text shown in the window's title bar
     */
    public DashboardFrame(User user, String title) {
        super(title);
        this.currentUser = user;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1400, 700);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);
        buildUI();
    }

    // -------------------------------------------------------------------------
    // METHODS
    // -------------------------------------------------------------------------

    /**
     * METHOD: buildUI()
     *
     * Assembles the top-level layout of the dashboard window.
     *
     * BorderLayout divides the window into regions:
     *  - WEST   : the sidebar (210px wide, fixed)
     *  - CENTER : the content area (takes all remaining space)
     *
     * The content area is created here and immediately populated with MainAnalysis as the default panel shown
     * when the dashboard first opens.
     *
     * Called by: the constructor, once during window creation.
     */
    private void buildUI() {
        setLayout(new BorderLayout());

        // Content area — right side
        contentArea = new JPanel(new BorderLayout());
        contentArea.setBackground(Color.WHITE);
        showPanel(new MainAnalysis()); // default panel on open

        add(buildSidebar(), BorderLayout.WEST);
        add(contentArea,    BorderLayout.CENTER);
    }

    /**
     * METHOD: buildSidebar()
     *
     * Builds and returns the entire left sidebar panel.
     *
     * The sidebar itself uses BorderLayout with three sections:
     *  - NORTH  : buildSidebarHeader() — app name branding
     *  - CENTER : buildFeatureScroll() — scrollable feature navigation buttons
     *  - SOUTH  : buildBottomSection() — change password, extra buttons, logout
     *
     * setPreferredSize(new Dimension(210, 0)):
     *  Sets the sidebar width to 210px. The height is 0 because BorderLayout will stretch it to fill the full window
     *  height automatically — the 0 is just a placeholder that gets ignored.
     *
     * @return fully built sidebar panel
     */
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(new Color(25, 50, 95));
        sidebar.setPreferredSize(new Dimension(210, 0));

        sidebar.add(buildSidebarHeader(),   BorderLayout.NORTH);
        sidebar.add(buildFeatureScroll(),   BorderLayout.CENTER);
        sidebar.add(buildBottomSection(),   BorderLayout.SOUTH);

        return sidebar;
    }

    // App Name Branding
    private JPanel buildSidebarHeader() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(new Color(20, 40, 80));
        panel.setPreferredSize(new Dimension(210, 65));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.anchor = GridBagConstraints.WEST;
        gbc.insets = new Insets(2, 15, 2, 15);

        JLabel line1 = new JLabel("Warehouse");
        line1.setFont(new Font("Arial", Font.BOLD, 15));
        line1.setForeground(Color.WHITE);
        gbc.gridy = 0;
        panel.add(line1, gbc);

        JLabel line2 = new JLabel("Analytics");
        line2.setFont(new Font("Arial", Font.PLAIN, 12));
        line2.setForeground(new Color(160, 185, 225));
        gbc.gridy = 1;
        panel.add(line2, gbc);

        return panel;
    }

    // Scrollable Feature Navigation Buttons
    private JScrollPane buildFeatureScroll() {
        JPanel featuresPanel = new JPanel();
        featuresPanel.setLayout(new BoxLayout(featuresPanel, BoxLayout.Y_AXIS));
        featuresPanel.setBackground(new Color(25, 50, 95));

        featuresPanel.add(createSectionLabel("FEATURES"));

        JButton mainBtn   = createSidebarButton("Main Analysis");
        JButton demandBtn   = createSidebarButton("Demand Forecast");
        JButton supplierBtn = createSidebarButton("Supplier Performance");
        JButton profitBtn   = createSidebarButton("Profitability Optimization");

        mainBtn.addActionListener(e -> showPanel(new MainAnalysis()));
        demandBtn.addActionListener(e -> showPanel(new DemandForecast()));
        supplierBtn.addActionListener(e -> showPanel(new SupplierPerformance()));
        profitBtn.addActionListener(e -> showPanel(new ProfitabilityOptimization()));

        featuresPanel.add(mainBtn);
        featuresPanel.add(demandBtn);
        featuresPanel.add(supplierBtn);
        featuresPanel.add(profitBtn);
        featuresPanel.add(Box.createVerticalGlue()); // pushes buttons to the top

        JScrollPane scroll = new JScrollPane(featuresPanel);
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(10);
        scroll.setBackground(new Color(25, 50, 95));
        return scroll;
    }

    // Change Password, Extra Buttons, Logout
    private JPanel buildBottomSection() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(new Color(25, 50, 95));
        panel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0,
                new Color(50, 80, 130)));

        // Change Password button — visible to all users
        JButton changePwdBtn = createSidebarButton("Change Password");
        changePwdBtn.addActionListener(e -> showPanel(
                new ChangePasswordPanel(new PasswordChangeService(), currentUser.getUsername())));
        panel.add(changePwdBtn);

        // Extra Buttons from subclass (Admin: Manage Users)
        JPanel extra = buildExtraButtons();
        if (extra != null) {
            extra.setAlignmentX(Component.LEFT_ALIGNMENT);
            panel.add(extra);
        }

        // Logout button
        JButton logoutBtn = new JButton("  Logout");
        logoutBtn.setFont(new Font("Arial", Font.BOLD, 13));
        logoutBtn.setForeground(new Color(255, 120, 120));
        logoutBtn.setBackground(new Color(25, 50, 95));
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(14, 15, 14, 15));
        logoutBtn.setHorizontalAlignment(SwingConstants.LEFT);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
        logoutBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        logoutBtn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                logoutBtn.setBackground(new Color(40, 20, 20));
            }
            public void mouseExited(MouseEvent e) {
                logoutBtn.setBackground(new Color(25, 50, 95));
            }
        });
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        panel.add(logoutBtn);
        return panel;
    }

    /**
     * METHOD: showPanel(JPanel panel)
     *
     * Replaces the current content in the content area with a new feature panel.
     * Called every time a sidebar button is clicked.
     *
     * - "protected" : accessible by this class AND its subclasses.
     *
     * How it works:
     *  1. contentArea.removeAll() — removes whatever panel is currently displayed
     *  2. Wraps the new panel in a JScrollPane so the content is scrollable if it overflows the available height
     *  3. scroll.setBorder(null) — removes the default border around the scroll pane
     *  4. setUnitIncrement(16) — how many pixels scroll per mouse wheel click
     *  5. Adds the scroll pane to the CENTER of contentArea
     *  6. revalidate() — tells the layout manager to recalculate component positions
     *  7. repaint()    — redraws the panel visually on screen
     *     Both are needed after removing and adding components dynamically.
     *
     * @param panel  feature panel to display in the content area
     */
    protected void showPanel(JPanel panel) {
        contentArea.removeAll();
        JScrollPane scroll = new JScrollPane(panel);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        contentArea.add(scroll, BorderLayout.CENTER);
        contentArea.revalidate();
        contentArea.repaint();
    }

    /**
     * METHOD (Protected): createSidebarButton(String text)
     *
     * Creates and returns a consistently styled sidebar button.
     * Used for all sidebar buttons: feature buttons, Change Password, and any extra buttons added by subclasses.
     *
     * - "protected" : accessible by subclasses
     *
     * Hover effect (MouseAdapter):
     *  - mouseEntered : background turns to a brighter blue, text turns white
     *  - mouseExited  : background and text return to their original colors
     *
     * @param text  label text to display on the button
     * @return fully styled and hover-enabled sidebar button
     */
    protected JButton createSidebarButton(String text) {
        JButton btn = new JButton("  " + text);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setForeground(new Color(200, 215, 240));
        btn.setBackground(new Color(25, 50, 95));
        btn.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                btn.setBackground(new Color(40, 75, 140));
                btn.setForeground(Color.WHITE);
            }
            public void mouseExited(MouseEvent e) {
                btn.setBackground(new Color(25, 50, 95));
                btn.setForeground(new Color(200, 215, 240));
            }
        });
        return btn;
    }

    /**
     * METHOD: createSectionLabel(String text)
     *
     * Creates and returns a consistently styled section label for the sidebar.
     *
     * - "protected" : accessible by subclasses
     *
     * @param text  section heading text
     * @return fully styled section label
     */
    protected JLabel createSectionLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Arial", Font.BOLD, 10));
        label.setForeground(new Color(120, 145, 185));
        label.setBorder(BorderFactory.createEmptyBorder(15, 5, 5, 5));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        label.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        return label;
    }

    /**
     * METHOD (Protected): buildExtraButtons()
     *
     * The base implementation returns null, meaning "no extra buttons."
     * buildBottomSection() checks for null and skips adding the panel if so.
     *
     * Subclasses override this to add role-specific content:
     *  - AdminDashboard : returns a panel containing the "ADMIN" label and a "Manage Users" button
     *  - UserDashboard  : does not override → inherits this null return
     *
     * - "protected" : must be visible to subclasses so they can override it
     *
     * @return JPanel with extra sidebar buttons or null if none
     */
    protected JPanel buildExtraButtons() {
        return null;
    }
}
