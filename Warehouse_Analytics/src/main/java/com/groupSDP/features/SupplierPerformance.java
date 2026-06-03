package com.groupSDP.features;

/**
 * IMPORT: DatabaseConnection
 *
 * Brings the DatabaseConnection Singleton into scope so queryData()
 * and populateValueChecklist() can get the live MySQL connection.
 */
import com.groupSDP.db.DatabaseConnection;

/**
 * IMPORTS: JFreeChart library
 *
 *  - ChartFactory           : creates bar and line chart objects
 *  - ChartPanel             : wraps JFreeChart so it can be added to the UI
 *  - JFreeChart             : the chart object holding all visual settings
 *  - CategoryPlot           : the plot area — used to set background color and renderer
 *  - PlotOrientation        : VERTICAL constant — bars/lines go upward
 *  - BarRenderer            : renderer for bar charts — used to set bar color to PRIMARY
 *  - LineAndShapeRenderer   : renderer for line charts — sets color and enables dots
 *  - DefaultCategoryDataset : data container for category charts
 */
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.LineAndShapeRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

/**
 * IMPORT: javax.swing.*
 *
 * Wildcard import covering all Swing components used in this file:
 *  - JPanel          : base class + inner containers
 *  - JLabel          : title, subtitle, filter labels, placeholder text
 *  - JComboBox       : Year, Filter By, and Metric dropdowns
 *  - JButton         : Apply, Month checklist button, Value checklist button,
 *                      Bar, Line, Select All, Clear buttons
 *  - JCheckBox       : individual month and value checkboxes inside popups
 *  - JScrollPane     : wraps table and checklist popup content
 *  - JTable          : the results table
 *  - JSplitPane      : divides results into chart (top) and table (bottom)
 *  - JPopupMenu      : the dropdown popup that appears when clicking Month/Value buttons
 *  - BorderFactory   : creates compound, line, empty, titled, matte borders
 *  - FlowLayout      : arranges filter bar and button row components
 *  - BoxLayout       : stacks checkboxes vertically in popup panels
 *  - SwingConstants  : CENTER and RIGHT constants for alignment
 */
import javax.swing.*;

/**
 * IMPORT: DefaultTableCellRenderer
 *
 * Used to create a custom renderer that formats Double values
 * differently based on which column they appear in
 * (percentage, integer, or decimal). Not covered by javax.swing.* wildcard.
 */
import javax.swing.table.DefaultTableCellRenderer;

/**
 * IMPORT: DefaultTableModel
 * The data model behind the JTable. Not covered by the wildcard.
 */
import javax.swing.table.DefaultTableModel;

/**
 * IMPORT: TableRowSorter
 * Enables click-to-sort on table column headers. Not covered by the wildcard.
 */
import javax.swing.table.TableRowSorter;

/**
 * IMPORT: java.awt.*
 *
 * Wildcard import covering all AWT classes used:
 *  - BorderLayout  : positions title, center panel, chart/toggle components
 *  - FlowLayout    : arranges filter bar components in a row
 *  - Color         : colors for backgrounds, text, borders
 *  - Font          : font family, style, and size
 *  - Dimension     : sizes for dropdowns, checklist popup, chart container
 *  - Component     : base class used when reading BorderLayout components
 *  - Cursor        : hand cursor on buttons
 *  - Insets        : margins on small buttons
 */
import java.awt.*;

/**
 * IMPORT: java.sql.*
 *
 * Wildcard import covering all database classes needed:
 *  - Connection        : the live link to MySQL
 *  - PreparedStatement : precompiled SQL with "?" placeholders
 *  - Statement         : simple SQL — used in populateValueChecklist()
 *  - ResultSet         : results returned by SELECT queries
 *  - SQLException      : thrown when a database operation fails
 */
import java.sql.*;

/**
 * IMPORT: java.util.*
 *
 * Wildcard import covering all Java utility classes used:
 *  - LinkedHashMap  : preserves insertion order — used for FILTER_COLUMNS,
 *                     monthCheckBoxes, valueCheckBoxes, and query results
 *  - ArrayList      : resizable list for params and monthNums
 *  - Arrays         : Arrays.asList() used to find month index by name
 *  - Map            : interface type for data maps and checkbox maps
 *  - List           : interface type — see explicit import below
 */
import java.util.*;

/**
 * IMPORT: java.util.List
 *
 * Explicitly imported to resolve ambiguity between java.util.List
 * and java.awt.List — both java.util.* and java.awt.* are wildcarded,
 * and both contain a class named "List". The explicit import tells the
 * compiler that "List" always means java.util.List in this file.
 * This import is NOT redundant — removing it causes a compile error.
 */
import java.util.List;

/**
 * CLASS: SupplierPerformance
 *
 * The most filter-rich panel in the application. Analyzes shipping
 * efficiency across four shipping modes (Same Day, First Class,
 * Second Class, Standard Class) with multiple optional filters.
 *
 * UNIQUE FEATURES compared to other panels:
 *
 * 1. CHECKLIST DROPDOWNS — Month and Value filters use custom
 *    button + popup checklist controls instead of regular dropdowns.
 *    Clicking the button opens a JPopupMenu containing checkboxes,
 *    allowing multi-selection. Empty selection = ALL (no filter).
 *
 * 2. DYNAMIC VALUE CHECKLIST — the Value checklist is populated
 *    at runtime by querying MySQL for distinct values of the
 *    selected Filter By column (Market, Order Region, or Country).
 *
 * 3. DYNAMIC SQL — queryData() builds the WHERE clause at runtime
 *    using a StringBuilder, adding conditions only for the filters
 *    the user has actually set. Parameters are collected in a
 *    List<Object> and bound to the PreparedStatement in order.
 *
 * 4. FIXED GROUP ORDER — results are always ordered:
 *    Same Day → First Class → Second Class → Standard Class
 *    via a SQL CASE expression, regardless of alphabetical order.
 *
 * 5. SINGLE METRIC CHART — unlike DemandForecast (multi-series),
 *    this chart shows ONE metric at a time across the four suppliers.
 *    The metric is selected from the Metric dropdown.
 *
 * "extends JPanel" : passed directly to DashboardFrame.showPanel().
 */
public class SupplierPerformance extends JPanel {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    /**
     * CONSTANT: PRIMARY
     * Dark blue color — titles, chart bars/lines, button backgrounds, table header.
     */
    private static final Color PRIMARY = new Color(30, 60, 114);

    /**
     * CONSTANT: BG
     * White background color for the main panel and containers.
     */
    private static final Color BG = Color.WHITE;

    /**
     * CONSTANT: MONTHS
     *
     * Short month name labels used in the month checklist popup.
     * Also used in queryData() to convert selected month names back
     * to their numeric equivalents (e.g. "Jan" → 1, "Feb" → 2).
     *
     * Comment "No ALL in the list — nothing selected = ALL" means:
     * there is no "Select All Months" option baked into this array.
     * Instead, when NO checkboxes are selected, the month filter is
     * simply omitted from the SQL query, which has the same effect as ALL.
     */
    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };

    /**
     * CONSTANT: METRIC_OPTIONS
     *
     * The four metrics available in the Metric dropdown.
     * Each maps to a specific index in the double[] stored per shipping mode:
     *  - "Average Delay"     → index [3]  avg_delay
     *  - "Late Delivery %"   → index [11] late_delivery_rate
     *  - "Cancellation Rate" → index [10] cancel_rate
     *  - "On Time Rate"      → index [9]  on_time_rate
     */
    private static final String[] METRIC_OPTIONS = {
            "Average Delay", "Late Delivery %", "Cancellation Rate", "On Time Rate"
    };

    /**
     * CONSTANT: FILTER_BY_OPTIONS
     *
     * Options for the Filter By dropdown. "None" means no geographic
     * filter is applied — the Value checklist is disabled (shows "N/A").
     * The other three options activate the Value checklist with distinct
     * values from the corresponding MySQL column.
     */
    private static final String[] FILTER_BY_OPTIONS = {
            "None", "Market", "Order Region", "Order Country"
    };

    /**
     * CONSTANT: FILTER_COLUMNS
     *
     * Maps each Filter By display label to its MySQL column name.
     * Note: "None" is NOT in this map — it is handled separately
     * with an early return in populateValueChecklist().
     * LinkedHashMap preserves the order matching FILTER_BY_OPTIONS.
     */
    private static final Map<String, String> FILTER_COLUMNS = new LinkedHashMap<>();
    static {
        FILTER_COLUMNS.put("Market",        "market");
        FILTER_COLUMNS.put("Order Region",  "order_region");
        FILTER_COLUMNS.put("Order Country", "order_country");
    }


    // =========================================================================
    // UI COMPONENT ATTRIBUTES
    // =========================================================================

    /**
     * ATTRIBUTE: yearBox
     *
     * Year dropdown with 21 entries: "ALL" plus the last 20 years.
     * "ALL" means no year filter is added to the SQL query.
     * The other values add a YEAR(order_date) = ? condition.
     */
    private JComboBox<String> yearBox;

    /**
     * ATTRIBUTE: monthDropBtn
     *
     * A button that looks like a dropdown but opens a checklist popup
     * when clicked. Its label updates dynamically based on which months
     * are selected: "Month: ALL ▼", "Month: Jan, Feb ▼", "Month: 3 selected ▼".
     */
    private JButton monthDropBtn;

    /**
     * ATTRIBUTE: valueDropBtn
     *
     * Same pattern as monthDropBtn — opens a checklist popup for
     * selecting specific values within the chosen Filter By category.
     * Disabled (returns early) when Filter By is "None".
     * Label shows "Value: N/A ▼" when no filter is selected.
     */
    private JButton valueDropBtn;

    /**
     * ATTRIBUTE: filterByBox
     * Dropdown for selecting the geographic filter dimension.
     * When changed, triggers populateValueChecklist() and updateValueDropBtn().
     */
    private JComboBox<String> filterByBox;

    /**
     * ATTRIBUTE: metricBox
     * Dropdown for selecting which metric to display in the chart.
     * Does not affect the table — all metrics are always shown in the table.
     */
    private JComboBox<String> metricBox;

    /**
     * ATTRIBUTE: errorLabel
     * Displays inline error messages in the filter bar.
     * Initialized with " " to reserve layout space.
     */
    private JLabel errorLabel;

    /**
     * ATTRIBUTE: chartContainer
     * Holds the chart (CENTER) and toggle buttons (NORTH).
     * Only CENTER is replaced on chart updates.
     */
    private JPanel chartContainer;

    /**
     * ATTRIBUTE: tableScrollPane
     * Scrollable container for the results table.
     */
    private JScrollPane tableScrollPane;

    /**
     * ATTRIBUTE: showBarChart
     * Tracks current chart type: true = bar, false = line. Defaults to true.
     */
    private boolean showBarChart = true;

    /**
     * ATTRIBUTE: monthCheckBoxes
     *
     * A LinkedHashMap storing one JCheckBox per month name.
     * LinkedHashMap preserves the Jan → Dec insertion order so the
     * popup always shows months in calendar order.
     * Initialized in buildFilterPanel() with all 12 months, none selected.
     * "final" — the map object itself never changes, only its contents.
     */
    private final Map<String, JCheckBox> monthCheckBoxes = new LinkedHashMap<>();

    /**
     * ATTRIBUTE: valueCheckBoxes
     *
     * A LinkedHashMap storing one JCheckBox per distinct value in the
     * selected Filter By column. Cleared and repopulated by
     * populateValueChecklist() every time Filter By changes.
     * Empty when Filter By is "None".
     * "final" — same reasoning as monthCheckBoxes.
     */
    private final Map<String, JCheckBox> valueCheckBoxes = new LinkedHashMap<>();


    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * CONSTRUCTOR: SupplierPerformance()
     *
     * Creates the panel and immediately builds its UI.
     * Called by DashboardFrame → "Supplier Performance" sidebar button.
     */
    public SupplierPerformance() {
        setLayout(new BorderLayout(0, 10));
        setBackground(BG);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        add(buildTitlePanel(),  BorderLayout.NORTH);
        add(buildCenterPanel(), BorderLayout.CENTER);
    }


    // =========================================================================
    // TITLE PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildTitlePanel()
     *
     *  - WEST  : "Supplier Performance" — bold, large, dark blue
     *  - SOUTH : "Analyze shipping efficiency by supplier" — plain, grey
     *
     * @return The fully built title panel
     */
    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JLabel title = new JLabel("Supplier Performance");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY);
        panel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Analyze shipping efficiency by supplier");
        subtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        subtitle.setForeground(Color.GRAY);
        panel.add(subtitle, BorderLayout.SOUTH);

        return panel;
    }


    // =========================================================================
    // CENTER PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildCenterPanel()
     *
     * Assembles filter bar (NORTH) and results split pane (CENTER).
     *
     * @return The fully built center panel
     */
    private JPanel buildCenterPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(BG);
        panel.add(buildFilterPanel(),  BorderLayout.NORTH);
        panel.add(buildResultsPanel(), BorderLayout.CENTER);
        return panel;
    }


    // =========================================================================
    // FILTER PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildFilterPanel()
     *
     * Builds the filter bar with five controls — more than any other panel.
     *
     * YEAR DROPDOWN:
     * 21 entries: "ALL" at index 0, then last 20 years counting down.
     * Array size is 21 (not 20 like DemandForecast) to accommodate "ALL".
     * years[0] = "ALL" is set separately; years[1..20] are filled by the loop.
     *
     * MONTH CHECKLIST BUTTON:
     * Uses styleDropButton() — white background, grey text, grey border —
     * to look like a regular dropdown rather than a solid colored button.
     * Clicking opens a JPopupMenu via showChecklistPopup().
     *
     * FILTER BY DROPDOWN:
     * When the selection changes, its ActionListener calls:
     *  1. populateValueChecklist() — reloads the value checkboxes from MySQL
     *  2. updateValueDropBtn()     — updates the Value button label
     *
     * VALUE CHECKLIST BUTTON:
     * Returns early if Filter By is "None" — clicking it does nothing.
     * Otherwise opens the value checklist popup.
     *
     * MONTH CHECKBOX INITIALIZATION:
     * Done at the bottom of this method (not in the constructor) because
     * the checkboxes are UI components that need to exist when the filter
     * panel is built. All 12 start unselected (empty = ALL).
     *
     * Components left to right:
     * "Year:" + yearBox | "Month:" + monthDropBtn | "Filter By:" + filterByBox
     * "Value:" + valueDropBtn | "Metric:" + metricBox | Apply | errorLabel
     *
     * @return The fully built filter panel
     */
    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        int currentYear = java.time.Year.now().getValue();
        String[] years = new String[21];
        years[0] = "ALL";
        for (int i = 0; i < 20; i++) years[i + 1] = String.valueOf(currentYear - i);
        yearBox = new JComboBox<>(years);
        yearBox.setPreferredSize(new Dimension(90, 28));

        monthDropBtn = new JButton("Month: ALL ▼");
        styleDropButton(monthDropBtn);
        monthDropBtn.addActionListener(e -> showChecklistPopup(
                monthDropBtn, buildMonthChecklist()));

        filterByBox = new JComboBox<>(FILTER_BY_OPTIONS);
        filterByBox.setPreferredSize(new Dimension(130, 28));
        filterByBox.addActionListener(e -> {
            populateValueChecklist();
            updateValueDropBtn();
        });

        valueDropBtn = new JButton("Value: N/A ▼");
        styleDropButton(valueDropBtn);
        valueDropBtn.addActionListener(e -> {
            if ("None".equals(filterByBox.getSelectedItem())) return;
            showChecklistPopup(valueDropBtn, buildValueChecklist());
        });

        metricBox = new JComboBox<>(METRIC_OPTIONS);
        metricBox.setPreferredSize(new Dimension(160, 28));

        JButton applyBtn = new JButton("Apply");
        styleButton(applyBtn, PRIMARY);
        applyBtn.addActionListener(e -> applyFilters());

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(new JLabel("Year:"));      panel.add(yearBox);
        panel.add(new JLabel("Month:"));     panel.add(monthDropBtn);
        panel.add(new JLabel("Filter By:")); panel.add(filterByBox);
        panel.add(new JLabel("Value:"));     panel.add(valueDropBtn);
        panel.add(new JLabel("Metric:"));    panel.add(metricBox);
        panel.add(applyBtn);
        panel.add(errorLabel);

        // Initialize all 12 month checkboxes — none selected by default
        for (String m : MONTHS) {
            JCheckBox cb = new JCheckBox(m);
            cb.setSelected(false);
            monthCheckBoxes.put(m, cb);
        }

        return panel;
    }


    // =========================================================================
    // MONTH CHECKLIST POPUP PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildMonthChecklist()
     *
     * Builds and returns the panel displayed inside the Month popup.
     *
     * STRUCTURE:
     *  - BoxLayout(Y_AXIS) : stacks all components vertically
     *  - One JCheckBox per month from monthCheckBoxes
     *  - A button row at the bottom with "Select All" and "Clear"
     *
     * Each checkbox gets an ActionListener that calls updateMonthDropBtn()
     * whenever its state changes, keeping the button label in sync.
     *
     * "Select All" : sets all month checkboxes to selected
     * "Clear"      : deselects all month checkboxes
     * Both call updateMonthDropBtn() after changing state.
     *
     * .forEach() is a STREAM SHORTHAND that iterates over all values
     * in monthCheckBoxes and applies a lambda to each:
     *   monthCheckBoxes.values().forEach(cb -> cb.setSelected(true))
     * This is equivalent to a for-each loop but more compact.
     *
     * @return The fully built month checklist panel
     */
    private JPanel buildMonthChecklist() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        for (Map.Entry<String, JCheckBox> entry : monthCheckBoxes.entrySet()) {
            JCheckBox cb = entry.getValue();
            cb.setBackground(Color.WHITE);
            cb.setFont(new Font("Arial", Font.PLAIN, 12));
            cb.addActionListener(e -> updateMonthDropBtn());
            panel.add(cb);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        btnRow.setBackground(Color.WHITE);
        JButton selAll = new JButton("Select All");
        JButton clear  = new JButton("Clear");
        styleSmallButton(selAll);
        styleSmallButton(clear);
        selAll.addActionListener(e -> {
            monthCheckBoxes.values().forEach(cb -> cb.setSelected(true));
            updateMonthDropBtn();
        });
        clear.addActionListener(e -> {
            monthCheckBoxes.values().forEach(cb -> cb.setSelected(false));
            updateMonthDropBtn();
        });
        btnRow.add(selAll);
        btnRow.add(clear);
        panel.add(btnRow);

        return panel;
    }


    // =========================================================================
    // VALUE CHECKLIST POPUP PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildValueChecklist()
     *
     * Builds and returns the panel displayed inside the Value popup.
     * Identical structure to buildMonthChecklist() but uses valueCheckBoxes
     * instead of monthCheckBoxes, and calls updateValueDropBtn() on change.
     *
     * valueCheckBoxes is populated dynamically by populateValueChecklist()
     * whenever Filter By changes — so this panel always reflects the
     * current set of available values for the selected filter dimension.
     *
     * @return The fully built value checklist panel
     */
    private JPanel buildValueChecklist() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        for (Map.Entry<String, JCheckBox> entry : valueCheckBoxes.entrySet()) {
            JCheckBox cb = entry.getValue();
            cb.setBackground(Color.WHITE);
            cb.setFont(new Font("Arial", Font.PLAIN, 12));
            cb.addActionListener(e -> updateValueDropBtn());
            panel.add(cb);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 4));
        btnRow.setBackground(Color.WHITE);
        JButton selAll = new JButton("Select All");
        JButton clear  = new JButton("Clear");
        styleSmallButton(selAll);
        styleSmallButton(clear);
        selAll.addActionListener(e -> {
            valueCheckBoxes.values().forEach(cb -> cb.setSelected(true));
            updateValueDropBtn();
        });
        clear.addActionListener(e -> {
            valueCheckBoxes.values().forEach(cb -> cb.setSelected(false));
            updateValueDropBtn();
        });
        btnRow.add(selAll);
        btnRow.add(clear);
        panel.add(btnRow);

        return panel;
    }


    // =========================================================================
    // SHOW CHECKLIST POPUP
    // =========================================================================

    /**
     * METHOD (Private): showChecklistPopup(JButton btn, JPanel content)
     *
     * Displays a popup menu containing a scrollable checklist below a button.
     *
     * HOW IT WORKS:
     *  1. Creates a JPopupMenu — a floating window that appears temporarily
     *  2. Wraps the checklist panel in a JScrollPane (180×220px)
     *     so it is scrollable if there are many items
     *  3. Adds the scroll pane to the popup
     *  4. popup.show(btn, 0, btn.getHeight()) positions the popup:
     *       - btn         : anchor component (popup appears relative to this button)
     *       - 0           : x offset — aligns the popup's left edge with the button's left
     *       - btn.getHeight() : y offset — places the popup directly below the button
     *
     * HORIZONTAL_SCROLLBAR_NEVER: the popup width is fixed at 180px —
     * horizontal scrolling is never needed.
     *
     * Called by: monthDropBtn and valueDropBtn ActionListeners.
     *
     * @param btn      The button that was clicked (popup anchors below it)
     * @param content  The checklist panel to display inside the popup
     */
    private void showChecklistPopup(JButton btn, JPanel content) {
        JPopupMenu popup = new JPopupMenu();
        JScrollPane scroll = new JScrollPane(content);
        scroll.setPreferredSize(new Dimension(180, 220));
        scroll.setBorder(null);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        popup.add(scroll);
        popup.show(btn, 0, btn.getHeight());
    }


    // =========================================================================
    // POPULATE VALUE CHECKLIST
    // =========================================================================

    /**
     * METHOD (Private): populateValueChecklist()
     *
     * Queries MySQL for distinct values of the selected Filter By column
     * and populates the valueCheckBoxes map with fresh checkboxes.
     *
     * Called every time the Filter By dropdown changes.
     *
     * HOW IT WORKS:
     *  1. Clears all existing valueCheckBoxes entries
     *  2. Returns early if Filter By is "None" — no values to load
     *  3. Gets the MySQL column name from FILTER_COLUMNS
     *  4. Runs "SELECT DISTINCT column FROM warehouse_data
     *            WHERE column IS NOT NULL AND column != '' ORDER BY column"
     *  5. For each distinct value, creates a new unselected JCheckBox
     *     and adds it to valueCheckBoxes
     *
     * Uses a plain Statement (not PreparedStatement) because the column
     * name is injected directly into the SQL string from FILTER_COLUMNS —
     * a controlled internal map, not user input — so SQL injection is not
     * a risk here.
     *
     * After this method runs, valueCheckBoxes is ready to be used by
     * buildValueChecklist() when the user clicks the Value button.
     *
     * Called by: filterByBox ActionListener in buildFilterPanel()
     */
    private void populateValueChecklist() {
        valueCheckBoxes.clear();
        String filterBy = (String) filterByBox.getSelectedItem();
        if ("None".equals(filterBy)) return;

        String column = FILTER_COLUMNS.get(filterBy);
        String sql = "SELECT DISTINCT " + column +
                " FROM warehouse_data WHERE " + column +
                " IS NOT NULL AND " + column +
                " != '' ORDER BY " + column;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                String val = rs.getString(1);
                JCheckBox cb = new JCheckBox(val);
                cb.setSelected(false);
                valueCheckBoxes.put(val, cb);
            }
        } catch (SQLException e) {
            System.err.println("❌ Populate value checklist error: " + e.getMessage());
        }
    }


    // =========================================================================
    // UPDATE BUTTON LABELS
    // =========================================================================

    /**
     * METHOD (Private): updateMonthDropBtn()
     *
     * Updates the label on the Month button to reflect the current selection.
     *
     * Uses a STREAM to collect selected month names:
     *   monthCheckBoxes.entrySet().stream()   → stream of Map entries
     *   .filter(e -> e.getValue().isSelected()) → keep only selected checkboxes
     *   .map(Map.Entry::getKey)               → extract just the month name key
     *   .toList()                             → collect into a List<String>
     *
     * Label logic:
     *  - 0 selected OR all 12 selected → "Month: ALL ▼"
     *    (nothing selected = ALL, all selected = same as ALL)
     *  - 1 or 2 selected → "Month: Jan, Mar ▼" (shows names directly)
     *  - 3+ selected → "Month: 4 selected ▼" (too many to show by name)
     *
     * Called by: each month checkbox ActionListener and the Select All/Clear buttons.
     */
    private void updateMonthDropBtn() {
        List<String> selected = monthCheckBoxes.entrySet().stream()
                .filter(e -> e.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toList();

        if (selected.isEmpty() || selected.size() == MONTHS.length) {
            monthDropBtn.setText("Month: ALL ▼");
        } else if (selected.size() <= 2) {
            monthDropBtn.setText("Month: " + String.join(", ", selected) + " ▼");
        } else {
            monthDropBtn.setText("Month: " + selected.size() + " selected ▼");
        }
    }

    /**
     * METHOD (Private): updateValueDropBtn()
     *
     * Updates the label on the Value button to reflect the current selection.
     *
     * Returns early with "Value: N/A ▼" if Filter By is "None".
     *
     * Uses stream .count() (returns long, not int) to count selected checkboxes.
     *
     * Label logic:
     *  - 0 selected OR all selected → "Value: ALL ▼"
     *  - 1 or 2 selected → shows names directly, truncated to 15 chars with "…"
     *    if the combined label is too long to fit the button
     *  - 3+ selected → "Value: 4 selected ▼"
     *
     * Called by: each value checkbox ActionListener and the Select All/Clear buttons,
     * and also by filterByBox ActionListener (to reset after Filter By changes).
     */
    private void updateValueDropBtn() {
        String filterBy = (String) filterByBox.getSelectedItem();
        if ("None".equals(filterBy)) {
            valueDropBtn.setText("Value: N/A ▼");
            return;
        }
        long selected = valueCheckBoxes.values().stream()
                .filter(JCheckBox::isSelected).count();
        long total = valueCheckBoxes.size();

        if (selected == 0 || selected == total) {
            valueDropBtn.setText("Value: ALL ▼");
        } else if (selected <= 2) {
            List<String> names = valueCheckBoxes.entrySet().stream()
                    .filter(e -> e.getValue().isSelected())
                    .map(Map.Entry::getKey).toList();
            String label = String.join(", ", names);
            // Truncate to 13 chars + "…" if too long for the button
            valueDropBtn.setText("Value: " + (label.length() > 15
                    ? label.substring(0, 13) + "…" : label) + " ▼");
        } else {
            valueDropBtn.setText("Value: " + selected + " selected ▼");
        }
    }


    // =========================================================================
    // RESULTS PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildResultsPanel()
     *
     * Builds the JSplitPane with chart container (top) and table (bottom).
     * Both start with italic grey placeholder labels.
     *
     * @return The fully built JSplitPane
     */
    private JSplitPane buildResultsPanel() {
        chartContainer = new JPanel(new BorderLayout());
        chartContainer.setBackground(BG);
        chartContainer.setPreferredSize(new Dimension(0, 350));
        JLabel ph1 = new JLabel("Apply filters to view the chart.", SwingConstants.CENTER);
        ph1.setForeground(Color.GRAY);
        ph1.setFont(new Font("Arial", Font.ITALIC, 14));
        chartContainer.add(ph1, BorderLayout.CENTER);

        tableScrollPane = new JScrollPane();
        tableScrollPane.setBorder(BorderFactory.createTitledBorder("Results"));
        tableScrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        tableScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        JLabel ph2 = new JLabel("Apply filters to view results.", SwingConstants.CENTER);
        ph2.setForeground(Color.GRAY);
        ph2.setFont(new Font("Arial", Font.ITALIC, 14));
        tableScrollPane.setViewportView(ph2);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, chartContainer, tableScrollPane);
        split.setDividerLocation(350);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        return split;
    }


    // =========================================================================
    // APPLY FILTERS
    // =========================================================================

    /**
     * METHOD (Private): applyFilters()
     *
     * Reads all filter controls, queries MySQL, and updates chart and table.
     *
     * STREAM USAGE FOR CHECKBOX COLLECTIONS:
     * Both selMonths and selValues are built using the same stream pattern:
     *   .entrySet().stream()               → stream of Map entries
     *   .filter(e -> e.getValue().isSelected()) → keep selected checkboxes only
     *   .map(Map.Entry::getKey)            → extract the key (name string)
     *   .toList()                          → collect into a List<String>
     *
     * EMPTY LIST = ALL:
     * If selMonths is empty, no month filter is added to the SQL.
     * If selValues is empty, no filter-by filter is added to the SQL.
     * This is the "nothing selected = ALL" design.
     *
     * Called by: Apply button ActionListener in buildFilterPanel()
     */
    private void applyFilters() {
        errorLabel.setText(" ");

        String year     = (String) yearBox.getSelectedItem();
        String metric   = (String) metricBox.getSelectedItem();
        String filterBy = (String) filterByBox.getSelectedItem();

        List<String> selMonths = monthCheckBoxes.entrySet().stream()
                .filter(e -> e.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toList();

        List<String> selValues = valueCheckBoxes.entrySet().stream()
                .filter(e -> e.getValue().isSelected())
                .map(Map.Entry::getKey)
                .toList();

        Map<String, double[]> data = queryData(year, selMonths, filterBy, selValues);

        if (data.isEmpty()) {
            errorLabel.setText("⚠  No results found for the selected filters.");
            clearResults();
            return;
        }

        updateChart(data, metric);
        updateTable(data);
        updateChartToggle(data, metric);
    }


    // =========================================================================
    // QUERY DATA
    // =========================================================================

    /**
     * METHOD (Private): queryData(String year, List<String> months,
     *                   String filterBy, List<String> filterValues)
     *
     * Builds and executes a DYNAMIC SQL query based on which filters are active,
     * then returns results as a LinkedHashMap keyed by shipping mode.
     *
     * DYNAMIC WHERE CLAUSE (StringBuilder):
     * Instead of one fixed SQL string, the WHERE clause is built piece by piece.
     * "WHERE 1=1" is the starting point — always true, so additional AND conditions
     * can be appended without needing to worry about whether it is the first condition.
     *
     *  Year filter (if not "ALL"):
     *   Appends "AND YEAR(order_date) = ?" and adds the parsed year to params.
     *
     *  Month filter (if any months selected):
     *   Converts month names to numbers using Arrays.asList(MONTHS).indexOf(m) + 1
     *   (indexOf returns 0-based index, +1 makes it 1-based for MySQL's MONTH()).
     *   Appends "AND MONTH(order_date) IN (?,?,?)" with one "?" per selected month.
     *
     *  Filter By filter (if not "None" and values selected):
     *   Gets the column name from FILTER_COLUMNS.
     *   Appends "AND column IN (?,?,?)" with one "?" per selected value.
     *
     * DYNAMIC PARAMETER BINDING:
     * params is a List<Object> that collects all "?" values in the order they
     * appear in the WHERE clause. The binding loop at the end iterates this list
     * and calls either ps.setInt() or ps.setString() depending on the type:
     *   if (p instanceof Integer) → ps.setInt()
     *   else                      → ps.setString()
     *
     * SQL AGGREGATES (12 metrics per shipping mode):
     *  CASE WHEN expressions count occurrences of specific delivery statuses.
     *  e.g. "SUM(CASE WHEN delivery_status = 'Late delivery' THEN 1 ELSE 0 END)"
     *  This counts how many rows have that status — equivalent to COUNT with a filter.
     *
     * CUSTOM ORDER (CASE ORDER BY):
     * Results are ordered by a CASE expression assigning priority numbers:
     *   Same Day=1, First Class=2, Second Class=3, Standard Class=4, others=5
     * This ensures consistent display order in both chart and table since
     * the LinkedHashMap preserves insertion order.
     *
     * The commented line "// GROUP BY shipping_mode ORDER BY shipping_mode"
     * is the original alphabetical ORDER BY before the fix was applied.
     *
     * ⚠️ NOTE: Line 472 contains a stray standalone semicolon ";" after
     * the SQL string assignment. Java allows this as an empty statement —
     * it does nothing and causes no error, but it is unnecessary and
     * could be removed.
     *
     * RESULT STORAGE:
     * Each shipping mode maps to a double[12] of metrics:
     *  [0]  total_orders       [1]  avg_scheduled    [2]  avg_real
     *  [3]  avg_delay          [4]  on_time           [5]  late
     *  [6]  ship_canceled      [7]  order_canceled    [8]  late_risk_pct
     *  [9]  on_time_rate       [10] cancel_rate       [11] late_delivery_rate
     *
     * @param year          "ALL" or a specific year string
     * @param months        Selected month names (empty = all months)
     * @param filterBy      Selected filter dimension ("None", "Market", etc.)
     * @param filterValues  Selected filter values (empty = all values)
     * @return LinkedHashMap of shipping mode → double[12] metrics, in custom order
     */
    private Map<String, double[]> queryData(String year, List<String> months,
                                            String filterBy, List<String> filterValues) {
        Map<String, double[]> result = new LinkedHashMap<>();
        List<Object> params = new ArrayList<>();

        StringBuilder where = new StringBuilder("WHERE 1=1 ");

        if (!"ALL".equals(year)) {
            where.append("AND YEAR(order_date) = ? ");
            params.add(Integer.parseInt(year));
        }

        if (!months.isEmpty()) {
            List<Integer> monthNums = new ArrayList<>();
            for (String m : months) {
                int idx = Arrays.asList(MONTHS).indexOf(m);
                if (idx >= 0) monthNums.add(idx + 1);
            }
            if (!monthNums.isEmpty()) {
                where.append("AND MONTH(order_date) IN (");
                for (int i = 0; i < monthNums.size(); i++) {
                    if (i > 0) where.append(",");
                    where.append("?");
                    params.add(monthNums.get(i));
                }
                where.append(") ");
            }
        }

        if (!"None".equals(filterBy) && !filterValues.isEmpty()) {
            String col = FILTER_COLUMNS.get(filterBy);
            where.append("AND ").append(col).append(" IN (");
            for (int i = 0; i < filterValues.size(); i++) {
                if (i > 0) where.append(",");
                where.append("?");
                params.add(filterValues.get(i));
            }
            where.append(") ");
        }

        String sql = "SELECT shipping_mode, " +
                "COUNT(*) AS total_orders, " +
                "AVG(days_shipment_scheduled) AS avg_scheduled, " +
                "AVG(days_shipping_real) AS avg_real, " +
                "AVG(days_shipping_real - days_shipment_scheduled) AS avg_delay, " +
                "SUM(CASE WHEN delivery_status IN ('Advance shipping','Shipping on time') THEN 1 ELSE 0 END) AS on_time, " +
                "SUM(CASE WHEN delivery_status = 'Late delivery' THEN 1 ELSE 0 END) AS late, " +
                "SUM(CASE WHEN delivery_status = 'Shipping canceled' THEN 1 ELSE 0 END) AS ship_canceled, " +
                "SUM(CASE WHEN order_status = 'CANCELED' THEN 1 ELSE 0 END) AS order_canceled, " +
                "AVG(late_delivery_risk) * 100 AS late_risk_pct, " +
                "SUM(CASE WHEN delivery_status IN ('Advance shipping','Shipping on time') THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS on_time_rate, " +
                "SUM(CASE WHEN order_status = 'CANCELED' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS cancel_rate, " +
                "SUM(CASE WHEN delivery_status = 'Late delivery' THEN 1 ELSE 0 END) * 100.0 / COUNT(*) AS late_delivery_rate " +
                "FROM warehouse_data " + where +
                // Custom CASE order
                "GROUP BY shipping_mode ORDER BY CASE shipping_mode " +
                "WHEN 'Same Day' THEN 1 " +
                "WHEN 'First Class' THEN 2 " +
                "WHEN 'Second Class' THEN 3 " +
                "WHEN 'Standard Class' THEN 4 " +
                "ELSE 5 END";

        ;

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            for (int i = 0; i < params.size(); i++) {
                Object p = params.get(i);
                if (p instanceof Integer) ps.setInt(i + 1, (Integer) p);
                else ps.setString(i + 1, (String) p);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                result.put(rs.getString("shipping_mode"), new double[]{
                        rs.getDouble("total_orders"),      // [0]
                        rs.getDouble("avg_scheduled"),     // [1]
                        rs.getDouble("avg_real"),          // [2]
                        rs.getDouble("avg_delay"),         // [3]
                        rs.getDouble("on_time"),           // [4]
                        rs.getDouble("late"),              // [5]
                        rs.getDouble("ship_canceled"),     // [6]
                        rs.getDouble("order_canceled"),    // [7]
                        rs.getDouble("late_risk_pct"),     // [8]
                        rs.getDouble("on_time_rate"),      // [9]
                        rs.getDouble("cancel_rate"),       // [10]
                        rs.getDouble("late_delivery_rate") // [11]
                });
            }

        } catch (SQLException e) {
            System.err.println("❌ Supplier Performance query error: " + e.getMessage());
        }

        return result;
    }


    // =========================================================================
    // UPDATE CHART
    // =========================================================================

    /**
     * METHOD (Private): updateChart(Map<String, double[]> data, String metric)
     *
     * Builds a single-series JFreeChart showing the selected metric
     * across the four shipping modes.
     *
     * METRIC SELECTION (switch expression):
     * Translates the selected metric label to the correct array index:
     *  "Average Delay"     → [3]  avg_delay
     *  "Late Delivery %"   → [11] late_delivery_rate
     *  "Cancellation Rate" → [10] cancel_rate
     *  "On Time Rate"      → [9]  on_time_rate
     *
     * dataset.addValue(value, metric, entry.getKey()):
     *  - value      : the metric value for this shipping mode
     *  - metric     : the series name (legend label = the metric name)
     *  - entry.getKey() : the category (X axis = shipping mode name)
     *
     * Single series (legend=false, third param): only one series,
     * so no legend is needed.
     *
     * Smart CENTER replacement — same pattern as all other panels.
     *
     * @param data    The query results (shipping mode → metrics array)
     * @param metric  The selected metric label from metricBox
     */
    private void updateChart(Map<String, double[]> data, String metric) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();

        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            double value = switch (metric) {
                case "Average Delay"     -> entry.getValue()[3];
                case "Late Delivery %"   -> entry.getValue()[11];
                case "Cancellation Rate" -> entry.getValue()[10];
                case "On Time Rate"      -> entry.getValue()[9];
                default                  -> entry.getValue()[3];
            };
            dataset.addValue(value, metric, entry.getKey());
        }

        JFreeChart chart;
        if (showBarChart) {
            chart = ChartFactory.createBarChart(
                    metric + " by Supplier",
                    "Supplier", metric,
                    dataset, PlotOrientation.VERTICAL, false, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            ((BarRenderer) plot.getRenderer()).setSeriesPaint(0, PRIMARY);
            plot.setBackgroundPaint(Color.WHITE);
        } else {
            chart = ChartFactory.createLineChart(
                    metric + " by Supplier",
                    "Supplier", metric,
                    dataset, PlotOrientation.VERTICAL, false, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            LineAndShapeRenderer r = (LineAndShapeRenderer) plot.getRenderer();
            r.setSeriesPaint(0, PRIMARY);
            r.setSeriesShapesVisible(0, true);
            plot.setBackgroundPaint(Color.WHITE);
        }

        chart.setBackgroundPaint(Color.WHITE);
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setMouseWheelEnabled(true);

        BorderLayout layout = (BorderLayout) chartContainer.getLayout();
        Component center = layout.getLayoutComponent(BorderLayout.CENTER);
        if (center != null) chartContainer.remove(center);
        chartContainer.add(chartPanel, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();
    }


    // =========================================================================
    // CHART TOGGLE
    // =========================================================================

    /**
     * METHOD (Private): updateChartToggle(Map<String, double[]> data, String metric)
     *
     * Adds (or refreshes) the Bar/Line toggle buttons above the chart.
     * Same pattern as all other panels — removes old NORTH first,
     * active type in PRIMARY, inactive in GRAY.
     *
     * @param data    Passed through to updateChart()
     * @param metric  Passed through to updateChart()
     */
    private void updateChartToggle(Map<String, double[]> data, String metric) {
        BorderLayout layout = (BorderLayout) chartContainer.getLayout();
        Component north = layout.getLayoutComponent(BorderLayout.NORTH);
        if (north != null) chartContainer.remove(north);

        JPanel togglePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 5));
        togglePanel.setBackground(BG);

        JButton barBtn  = new JButton("Bar");
        JButton lineBtn = new JButton("Line");
        styleButton(barBtn,  showBarChart ? PRIMARY : Color.GRAY);
        styleButton(lineBtn, showBarChart ? Color.GRAY : PRIMARY);

        barBtn.addActionListener(e -> {
            showBarChart = true;
            updateChart(data, metric);
            styleButton(barBtn, PRIMARY); styleButton(lineBtn, Color.GRAY);
        });
        lineBtn.addActionListener(e -> {
            showBarChart = false;
            updateChart(data, metric);
            styleButton(barBtn, Color.GRAY); styleButton(lineBtn, PRIMARY);
        });

        togglePanel.add(barBtn);
        togglePanel.add(lineBtn);
        chartContainer.add(togglePanel, BorderLayout.NORTH);
        chartContainer.revalidate();
        chartContainer.repaint();
    }


    // =========================================================================
    // UPDATE TABLE
    // =========================================================================

    /**
     * METHOD (Private): updateTable(Map<String, double[]> data)
     *
     * Builds the results table showing ALL 12 metrics for every shipping mode.
     * Unlike updateChart() which shows only one metric, the table always
     * shows the complete picture regardless of the Metric dropdown.
     *
     * FIXED COLUMNS (12 total):
     *  Col 0  : Supplier (shipping mode name)
     *  Col 1  : Total Orders
     *  Col 2  : Avg Scheduled Days
     *  Col 3  : Avg Real Days
     *  Col 4  : Avg Delay
     *  Col 5  : On Time (count)
     *  Col 6  : Late (count)
     *  Col 7  : Shipping Canceled (count)
     *  Col 8  : Order Canceled (count)
     *  Col 9  : Late Risk %
     *  Col 10 : On Time Rate %
     *  Col 11 : Cancellation Rate %
     *
     * COLUMN TYPES:
     *  Col 0 → String (shipping mode name)
     *  All others → Double (numeric metrics, sorted numerically)
     *
     * ROW DATA:
     *  v[0] through v[10] are mapped to columns 1 through 11.
     *  Note: v[11] (late_delivery_rate) is the LAST element in the double[]
     *  but maps to col 11 which is "Cancellation Rate %" — wait, looking at
     *  the columns array: col 11 is "Cancellation Rate %" which maps to
     *  v[10] (cancel_rate). v[11] is not included in the table row —
     *  only v[0] through v[10] are added (11 values for cols 1-11).
     *
     * THREE-TIER NUMBER FORMATTING (custom cell renderer):
     *  - col >= 9 (Late Risk %, On Time Rate %, Cancellation Rate %)
     *    → "23.4%" format (one decimal + percent sign)
     *  - col == 1 OR col 5-8 (Total Orders, On Time, Late, Ship Canceled, Order Canceled)
     *    → "1234" format (no decimals — these are counts)
     *  - All other numeric columns (Avg Scheduled, Avg Real, Avg Delay)
     *    → "2.3" format (one decimal — these are averages)
     *
     * COMMENTED-OUT AUTO_RESIZE_OFF:
     *  The line "//table.setAutoResizeMode(JTable.AUTO_RESIZE_OFF)" is inactive.
     *  This means the table uses AUTO_RESIZE_ALL_COLUMNS (the default) —
     *  columns stretch to fill the available width automatically.
     *  If enabled, horizontal scrolling would be needed for all columns.
     *
     * @param data  The query results (shipping mode → double[12] metrics)
     */
    private void updateTable(Map<String, double[]> data) {
        String[] cols = {
                "Supplier", "Total Orders", "Avg Scheduled Days", "Avg Real Days",
                "Avg Delay", "On Time", "Late", "Shipping Canceled",
                "Order Canceled", "Late Risk %", "On Time Rate %", "Cancellation Rate %"
        };

        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0) return String.class;
                return Double.class;
            }
        };

        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            double[] v = entry.getValue();
            model.addRow(new Object[]{
                    entry.getKey(),                        // Supplier name
                    v[0], v[1], v[2], v[3], v[4],         // orders, scheduled, real, delay, on_time
                    v[5], v[6], v[7], v[8], v[9], v[10]   // late, ship_canceled, order_canceled,
                    // late_risk_pct, on_time_rate, cancel_rate
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowSorter(new TableRowSorter<>(model));

        // Three-tier formatting based on column position
        DefaultTableCellRenderer numRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                                                           boolean sel, boolean focus, int row, int col) {
                if (value instanceof Double d) {
                    if (col >= 9)                                 value = String.format("%.1f%%", d);
                    else if (col == 1 || (col >= 5 && col <= 8)) value = String.format("%.0f", d);
                    else                                          value = String.format("%.1f", d);
                }
                setHorizontalAlignment(SwingConstants.RIGHT);
                return super.getTableCellRendererComponent(t, value, sel, focus, row, col);
            }
        };

        // Apply renderer to all numeric columns (1 through 11)
        for (int c = 1; c < cols.length; c++)
            table.getColumnModel().getColumn(c).setCellRenderer(numRenderer);

        // Set preferred column widths
        table.getColumnModel().getColumn(0).setPreferredWidth(120);
        int[] widths = {90, 140, 120, 90, 80, 60, 130, 120, 90, 110, 150};
        for (int i = 0; i < widths.length; i++)
            table.getColumnModel().getColumn(i + 1).setPreferredWidth(widths[i]);

        tableScrollPane.setViewportView(table);
        tableScrollPane.revalidate();
        tableScrollPane.repaint();
    }


    // =========================================================================
    // PRIVATE HELPER METHODS
    // =========================================================================

    /**
     * METHOD (Private Helper): clearResults()
     *
     * Resets chart and table to "No results to display." placeholders.
     * Called when the query returns no rows.
     */
    private void clearResults() {
        chartContainer.removeAll();
        JLabel ph = new JLabel("No results to display.", SwingConstants.CENTER);
        ph.setForeground(Color.GRAY);
        chartContainer.add(ph, BorderLayout.CENTER);
        chartContainer.revalidate();
        chartContainer.repaint();

        JLabel ph2 = new JLabel("No results to display.", SwingConstants.CENTER);
        ph2.setForeground(Color.GRAY);
        tableScrollPane.setViewportView(ph2);
        tableScrollPane.revalidate();
    }

    /**
     * METHOD (Private Helper): styleButton(JButton btn, Color color)
     *
     * Applies the solid colored button style (PRIMARY or GRAY background,
     * white text). Used for: Apply, Bar, Line buttons.
     *
     * @param btn    The button to style
     * @param color  The background color
     */
    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /**
     * METHOD (Private Helper): styleDropButton(JButton btn)
     *
     * Applies the dropdown-style button appearance — white background,
     * dark grey text, grey border — to make the Month and Value buttons
     * look like standard dropdown controls rather than action buttons.
     *
     * Used for: monthDropBtn, valueDropBtn.
     *
     * @param btn  The button to style as a dropdown
     */
    private void styleDropButton(JButton btn) {
        btn.setBackground(Color.WHITE);
        btn.setForeground(new Color(60, 60, 60));
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(150, 28));
    }

    /**
     * METHOD (Private Helper): styleSmallButton(JButton btn)
     *
     * Applies a compact blue style to the "Select All" and "Clear" buttons
     * inside the checklist popups. Smaller font, tighter margins,
     * medium blue background — visually subordinate to the main buttons.
     *
     * setMargin(new Insets(2, 6, 2, 6)) sets internal padding:
     * 2px top/bottom, 6px left/right — keeps the button compact.
     *
     * Used for: Select All and Clear buttons in both checklist popups.
     *
     * @param btn  The button to style as a small popup action button
     */
    private void styleSmallButton(JButton btn) {
        btn.setBackground(new Color(100, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.PLAIN, 11));
        btn.setMargin(new Insets(2, 6, 2, 6));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
