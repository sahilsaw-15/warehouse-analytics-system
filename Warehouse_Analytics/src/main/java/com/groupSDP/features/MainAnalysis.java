package com.groupSDP.features;

/**
 * IMPORT: DatabaseConnection
 *
 * Brings the DatabaseConnection Singleton into scope so queryData()
 * can get the live MySQL connection to execute queries.
 */
import com.groupSDP.db.DatabaseConnection;

/**
 * IMPORTS: JFreeChart library
 *
 * External charting library (declared as a dependency in pom.xml).
 * Each import covers a specific part of the chart creation pipeline:
 *
 *  - ChartFactory         : creates ready-made chart types (bar, line)
 *                           with one method call
 *  - ChartPanel           : a Swing panel that wraps a JFreeChart so it
 *                           can be added to the UI like any other component
 *  - JFreeChart           : the chart object itself — holds the title,
 *                           plot, dataset, and all visual settings
 *  - CategoryPlot         : the plot area of a bar or line chart —
 *                           used to customize background color and renderer
 *  - PlotOrientation      : constant that sets the chart orientation
 *                           (VERTICAL = bars/lines go upward)
 *  - BarRenderer          : the renderer responsible for drawing bars —
 *                           used to set the bar color to PRIMARY
 *  - LineAndShapeRenderer : the renderer for line charts — used to set
 *                           line color and enable dots at data points
 *  - DefaultCategoryDataset: the data container for category charts —
 *                           stores (value, series, category) triplets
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
 *  - JPanel          : base class for this panel and inner containers
 *  - JLabel          : title, subtitle, filter labels, placeholder text
 *  - JComboBox       : Group By and Top N dropdowns
 *  - JSpinner        : date picker controls for start and end date
 *  - JButton         : Apply, Bar, Line buttons
 *  - JScrollPane     : wraps the results table
 *  - JTable          : the results table
 *  - JSplitPane      : divides the results area into chart (top) and table (bottom)
 *  - BorderFactory   : creates compound, line, empty, titled borders
 *  - FlowLayout      : arranges filter bar components horizontally
 *  - SwingConstants  : CENTER constant for placeholder label alignment
 */
import javax.swing.*;

/**
 * IMPORT: DefaultTableModel
 *
 * The data model behind the JTable. Stored separately because it lives
 * in javax.swing.table, not covered by the javax.swing.* wildcard.
 */
import javax.swing.table.DefaultTableModel;

/**
 * IMPORT: TableRowSorter
 *
 * Enables click-to-sort on the table column headers.
 * Also in javax.swing.table — not covered by the wildcard.
 */
import javax.swing.table.TableRowSorter;

/**
 * IMPORT: java.awt.*
 *
 * Wildcard import covering all AWT classes used:
 *  - BorderLayout  : positions title (NORTH) and center panel (CENTER)
 *  - FlowLayout    : arranges filter bar components in a row
 *  - Color         : colors for backgrounds, text, chart elements
 *  - Font          : font family, style, and size
 *  - Dimension     : sizes for spinners, dropdowns, chart container
 *  - Component     : base class used when reading BorderLayout components
 *  - Cursor        : hand cursor on buttons
 */
import java.awt.*;

/**
 * IMPORT: java.sql.*
 *
 * Wildcard import covering all database classes needed:
 *  - Connection        : the live link to MySQL
 *  - PreparedStatement : precompiled SQL with "?" placeholders
 *  - ResultSet         : results returned by the SELECT query
 *  - SQLException      : thrown when a database operation fails
 *  - Date              : java.sql.Date used to pass LocalDate values
 *                        to PreparedStatement.setDate()
 */
import java.sql.*;

/**
 * IMPORT: LocalDate
 *
 * Represents a date without time (year, month, day).
 * Used to hold the start and end dates after converting from
 * the JSpinner's java.util.Date values.
 * Also used as parameters in queryData().
 */
import java.time.LocalDate;

/**
 * IMPORT: LinkedHashMap
 *
 * A Map implementation that preserves the insertion order of entries.
 * Used for both GROUP_BY_COLUMNS (constant map) and the query result map,
 * so the order in which groups are returned from MySQL is maintained
 * when building the chart and table.
 */
import java.util.LinkedHashMap;

/**
 * IMPORT: Map
 *
 * The interface type used for GROUP_BY_COLUMNS and the data map
 * returned by queryData(). Declared as the interface rather than
 * LinkedHashMap so callers only need to know it is a map.
 */
import java.util.Map;

/**
 * CLASS: MainAnalysis
 *
 * The default feature panel shown when the dashboard first opens.
 * It allows the user to analyze order data by any grouping dimension
 * (customer, market, product, etc.) over a chosen date range,
 * with an optional Top N limit.
 *
 * Results are displayed as:
 *  - A bar or line chart (switchable via Bar/Line toggle buttons)
 *    showing Total Sales per group
 *  - A sortable table showing Rank, group name, Total Orders,
 *    Total Quantity, Total Sales, and % of Total Sales
 *
 * "extends JPanel" : this IS a panel — passed directly to
 * DashboardFrame.showPanel() and displayed in the content area.
 *
 * Structure:
 *  - NORTH  : title panel ("Main Analysis" heading + subtitle)
 *  - CENTER : center panel containing:
 *               - NORTH  : filter panel (date range, group by, top N, apply)
 *               - CENTER : results split pane (chart top, table bottom)
 */
public class MainAnalysis extends JPanel {

    // =========================================================================
    // CONSTANTS
    // =========================================================================

    /**
     * CONSTANT: PRIMARY
     * Dark blue color used for titles, chart bars/lines, and button backgrounds.
     * Consistent with all other feature panels in the application.
     */
    private static final Color PRIMARY = new Color(30, 60, 114);

    /**
     * CONSTANT: BG
     * White background color applied to the main panel and inner containers.
     */
    private static final Color BG = Color.WHITE;

    /**
     * CONSTANT: GROUP_BY_OPTIONS
     *
     * The display labels shown in the "Group By" dropdown.
     * These are the user-friendly names — the actual MySQL column names
     * are stored in GROUP_BY_COLUMNS below.
     */
    private static final String[] GROUP_BY_OPTIONS = {
            "Customer ID", "Customer Segment", "Market", "Order Region",
            "Order Country", "Department Name", "Category Name", "Product Name"
    };

    /**
     * CONSTANT: GROUP_BY_COLUMNS
     *
     * A LinkedHashMap that maps each display label from GROUP_BY_OPTIONS
     * to its corresponding MySQL column name in the warehouse_data table.
     *
     * LinkedHashMap is used so the entries stay in the order they were
     * inserted — matching the order of GROUP_BY_OPTIONS.
     *
     * The "static { }" block is a STATIC INITIALIZER — it runs once when
     * the class is first loaded, before any object is created. It is used
     * here because a Map cannot be initialized with values in a single
     * assignment the way an array can.
     *
     * Used in applyFilters() to translate the selected dropdown label
     * into the actual column name for the SQL query.
     */
    private static final Map<String, String> GROUP_BY_COLUMNS = new LinkedHashMap<>();
    static {
        GROUP_BY_COLUMNS.put("Customer ID",      "customer_id");
        GROUP_BY_COLUMNS.put("Customer Segment", "customer_segment");
        GROUP_BY_COLUMNS.put("Market",           "market");
        GROUP_BY_COLUMNS.put("Order Region",     "order_region");
        GROUP_BY_COLUMNS.put("Order Country",    "order_country");
        GROUP_BY_COLUMNS.put("Department Name",  "department_name");
        GROUP_BY_COLUMNS.put("Category Name",    "category_name");
        GROUP_BY_COLUMNS.put("Product Name",     "product_name");
    }


    // =========================================================================
    // UI COMPONENT ATTRIBUTES
    // =========================================================================
    // Declared as attributes (not local variables) so they can be accessed
    // by multiple methods — primarily applyFilters() reads them and
    // updateChart/updateTable/clearResults() update them.
    // =========================================================================

    /**
     * ATTRIBUTE: startDateSpinner / endDateSpinner
     *
     * Date picker controls that let the user select a start and end date.
     * JSpinner with a SpinnerDateModel allows spinning through dates
     * using up/down arrows or typing directly.
     * Formatted as "MM/dd/yyyy" (e.g. 01/15/2023).
     */
    private JSpinner startDateSpinner;
    private JSpinner endDateSpinner;

    /**
     * ATTRIBUTE: groupByBox
     * Dropdown populated with GROUP_BY_OPTIONS.
     * The selected value is translated to a column name via GROUP_BY_COLUMNS.
     */
    private JComboBox<String> groupByBox;

    /**
     * ATTRIBUTE: topNBox
     * Dropdown for limiting results to Top 5, Top 10, Top 25, or All.
     * "All" means no LIMIT clause is added to the SQL query.
     */
    private JComboBox<String> topNBox;

    /**
     * ATTRIBUTE: errorLabel
     * Displays validation errors (e.g. start date after end date,
     * no results found) inline in the filter bar.
     * Initialized with " " to reserve space before any error appears.
     */
    private JLabel errorLabel;

    /**
     * ATTRIBUTE: chartContainer
     * The panel holding the chart (CENTER) and toggle buttons (NORTH).
     * Only the CENTER component is replaced when the chart updates —
     * the NORTH toggle panel is preserved.
     */
    private JPanel chartContainer;

    /**
     * ATTRIBUTE: tableScrollPane
     * The scrollable container for the results table.
     * Its viewport is replaced with a new JTable each time results load,
     * or with a placeholder label when cleared.
     */
    private JScrollPane tableScrollPane;

    /**
     * ATTRIBUTE: showBarChart
     * Tracks whether the chart is currently in Bar mode (true) or
     * Line mode (false). Used by updateChartToggle() to style the
     * Bar/Line buttons correctly on each Apply press.
     * Defaults to true — bar chart is shown first.
     */
    private boolean showBarChart = true;


    // =========================================================================
    // CONSTRUCTOR
    // =========================================================================

    /**
     * CONSTRUCTOR: MainAnalysis()
     *
     * Creates the panel and immediately builds its UI.
     *
     * BorderLayout(0, 10) : 0px horizontal gap, 10px vertical gap
     *                        between the title (NORTH) and center panel (CENTER).
     * setBorder(createEmptyBorder(20,20,20,20)) : 20px padding on all sides.
     *
     * Called by: DashboardFrame.buildUI() (default panel on open)
     *            and the "Main Analysis" sidebar button ActionListener.
     */
    public MainAnalysis() {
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
     * Builds the title section at the top of the panel.
     *  - WEST  : "Main Analysis" — bold, large, dark blue
     *  - SOUTH : "Analyze orders by group and time period" — plain, grey subtitle
     *
     * @return The fully built title panel
     */
    private JPanel buildTitlePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG);

        JLabel title = new JLabel("Main Analysis");
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setForeground(PRIMARY);
        panel.add(title, BorderLayout.WEST);

        JLabel subtitle = new JLabel("Analyze orders by group and time period");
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
     * Assembles the main body of the panel — the filter bar on top
     * and the results area (chart + table) below.
     *
     * BorderLayout(0, 10) : 10px gap between the filter bar and results.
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
     * Builds the filter bar containing all controls for querying data.
     *
     * DATE SPINNERS:
     * JSpinner with SpinnerDateModel creates a date picker.
     * JSpinner.DateEditor applies the "MM/dd/yyyy" display format.
     * The spinner arrows increment/decrement the day by default.
     * getValue() returns a java.util.Date which is later converted
     * to LocalDate in applyFilters().
     *
     * COMPOUND BORDER on the panel:
     *  - Outer: thin grey line around the entire filter bar
     *  - Inner: 5px top/bottom, 10px left/right padding inside the line
     *
     * Components added left to right:
     *  "Start Date:" label + startDateSpinner
     *  "End Date:"   label + endDateSpinner
     *  "Group By:"   label + groupByBox
     *  "Show:"       label + topNBox
     *  Apply button
     *  errorLabel
     *
     * @return The fully built filter panel
     */
    private JPanel buildFilterPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));

        SpinnerDateModel startModel = new SpinnerDateModel();
        SpinnerDateModel endModel   = new SpinnerDateModel();
        startDateSpinner = new JSpinner(startModel);
        endDateSpinner   = new JSpinner(endModel);

        JSpinner.DateEditor startEditor = new JSpinner.DateEditor(startDateSpinner, "MM/dd/yyyy");
        JSpinner.DateEditor endEditor   = new JSpinner.DateEditor(endDateSpinner,   "MM/dd/yyyy");
        startDateSpinner.setEditor(startEditor);
        endDateSpinner.setEditor(endEditor);
        startDateSpinner.setPreferredSize(new Dimension(110, 28));
        endDateSpinner.setPreferredSize(new Dimension(110, 28));

        groupByBox = new JComboBox<>(GROUP_BY_OPTIONS);
        groupByBox.setPreferredSize(new Dimension(160, 28));

        topNBox = new JComboBox<>(new String[]{"Top 5", "Top 10", "Top 25", "All"});
        topNBox.setPreferredSize(new Dimension(90, 28));

        JButton applyBtn = new JButton("Apply");
        styleButton(applyBtn, PRIMARY);
        applyBtn.addActionListener(e -> applyFilters());

        errorLabel = new JLabel(" ");
        errorLabel.setForeground(new Color(200, 50, 50));
        errorLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        panel.add(new JLabel("Start Date:")); panel.add(startDateSpinner);
        panel.add(new JLabel("End Date:"));   panel.add(endDateSpinner);
        panel.add(new JLabel("Group By:"));   panel.add(groupByBox);
        panel.add(new JLabel("Show:"));       panel.add(topNBox);
        panel.add(applyBtn);
        panel.add(errorLabel);

        return panel;
    }


    // =========================================================================
    // RESULTS PANEL
    // =========================================================================

    /**
     * METHOD (Private): buildResultsPanel()
     *
     * Builds the split pane that holds the chart on top and the table below.
     *
     * JSplitPane(VERTICAL_SPLIT, top, bottom):
     *  Divides the area into two resizable sections stacked vertically.
     *  - setDividerLocation(350) : chart gets 350px height initially
     *  - setResizeWeight(0.55)   : when the window is resized, 55% of the
     *    extra/lost space goes to the chart, 45% to the table
     *  - setBorder(null)         : removes the default border around the split pane
     *
     * Both sections start with placeholder labels ("Apply filters to view...")
     * shown in italic grey text, centered. These are replaced with real
     * content when the user clicks Apply.
     *
     * tableScrollPane settings:
     *  - TitledBorder("Results")           : shows "Results" label around the table
     *  - HORIZONTAL_SCROLLBAR_AS_NEEDED    : only shows if content is wider than the pane
     *  - VERTICAL_SCROLLBAR_AS_NEEDED      : only shows if content is taller than the pane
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
     * Reads the filter controls, validates the date range, queries MySQL,
     * and updates the chart and table with the results.
     *
     * DATE CONVERSION:
     * JSpinner returns a java.util.Date (an older Java date class).
     * The code converts it to LocalDate (the modern Java date class) via:
     *   startUtil.toInstant()                    → converts to an Instant (a point in time)
     *   .atZone(ZoneId.systemDefault())          → applies the local timezone
     *   .toLocalDate()                           → strips the time, keeps only the date
     * This conversion is necessary because the SQL query uses LocalDate
     * and PreparedStatement.setDate() requires java.sql.Date.valueOf(LocalDate).
     *
     * VALIDATION:
     * If startDate is after endDate, shows an error and stops — no query runs.
     *
     * FLOW:
     *  1. Convert and validate dates
     *  2. Read group by label → translate to column name via GROUP_BY_COLUMNS
     *  3. Read top N selection → parse to int via parseTopN()
     *  4. Run queryData() → returns LinkedHashMap of results
     *  5. If empty → show error, clearResults(), stop
     *  6. If results → updateChart(), updateTable(), updateChartToggle()
     *
     * Called by: Apply button ActionListener in buildFilterPanel()
     */
    private void applyFilters() {
        errorLabel.setText(" ");

        java.util.Date startUtil = (java.util.Date) startDateSpinner.getValue();
        java.util.Date endUtil   = (java.util.Date) endDateSpinner.getValue();
        LocalDate startDate = startUtil.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
        LocalDate endDate   = endUtil.toInstant()
                .atZone(java.time.ZoneId.systemDefault()).toLocalDate();

        if (startDate.isAfter(endDate)) {
            errorLabel.setText("⚠  Start date cannot be after end date.");
            return;
        }

        String groupByLabel  = (String) groupByBox.getSelectedItem();
        String groupByColumn = GROUP_BY_COLUMNS.get(groupByLabel);
        String topNSelection = (String) topNBox.getSelectedItem();
        int    limit         = parseTopN(topNSelection);

        Map<String, double[]> data = queryData(groupByColumn, startDate, endDate, limit);

        if (data.isEmpty()) {
            errorLabel.setText("⚠  No results found for the selected filters.");
            clearResults();
            return;
        }

        updateChart(data, groupByLabel, showBarChart);
        updateTable(data, groupByLabel);
        updateChartToggle(data, groupByLabel);
    }


    // =========================================================================
    // QUERY DATA
    // =========================================================================

    /**
     * METHOD (Private): queryData(String column, LocalDate start, LocalDate end, int limit)
     *
     * Runs the SQL query against MySQL and returns results as a LinkedHashMap.
     *
     * SQL STRUCTURE:
     *  - Selects the group column, total orders (COUNT), total quantity (SUM),
     *    and total sales (SUM) for each group
     *  - Excludes CANCELED orders
     *  - Filters by date range using BETWEEN
     *  - Excludes null and empty group values
     *  - Groups by the selected column
     *  - Orders by total_sales DESC (highest sales first)
     *  - Optionally limits results with a LIMIT clause
     *
     * TEXT BLOCK (triple quotes """):
     *  Allows the SQL to be written across multiple lines for readability.
     *  .formatted(column, column, column, limitClause) replaces the four
     *  %s placeholders with the actual values.
     *
     * LIMIT CLAUSE:
     *  "limit > 0" means a specific number was chosen (5, 10, or 25).
     *  "limit = 0" means "All" was selected — no LIMIT clause is added.
     *  Note: the limit value is inserted directly into the SQL string
     *  (not via PreparedStatement) because it comes from a controlled
     *  dropdown, not from user text input — SQL injection is not a risk here.
     *
     * DATE PARAMETERS:
     *  ps.setDate(1, Date.valueOf(start)) converts LocalDate to java.sql.Date
     *  which MySQL understands as a DATE value.
     *
     * RESULT STORAGE:
     *  Each row is stored as:
     *   key   = group name (String)
     *   value = double[] { total_orders, total_quantity, total_sales }
     *  Index references: [0]=orders, [1]=quantity, [2]=sales
     *
     * @param column  The MySQL column name to group by
     * @param start   The start date of the filter range
     * @param end     The end date of the filter range
     * @param limit   Max number of results (0 = no limit)
     * @return A LinkedHashMap of group name → metrics, ordered by sales DESC
     */
    private Map<String, double[]> queryData(String column, LocalDate start,
                                            LocalDate end, int limit) {
        Map<String, double[]> result = new LinkedHashMap<>();
        String limitClause = (limit > 0) ? "LIMIT " + limit : "";

        String sql = """
                SELECT %s AS grp,
                       COUNT(*) AS total_orders,
                       SUM(order_item_quantity) AS total_quantity,
                       SUM(sales) AS total_sales
                FROM warehouse_data
                WHERE order_status != 'CANCELED'
                  AND order_date BETWEEN ? AND ?
                  AND %s IS NOT NULL AND %s != ''
                GROUP BY grp
                ORDER BY total_sales DESC
                %s
                """.formatted(column, column, column, limitClause);

        try (Connection conn = DatabaseConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(start));
            ps.setDate(2, Date.valueOf(end));

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                String group  = rs.getString("grp");
                double orders = rs.getDouble("total_orders");
                double qty    = rs.getDouble("total_quantity");
                double sales  = rs.getDouble("total_sales");
                result.put(group, new double[]{orders, qty, sales});
            }

        } catch (SQLException e) {
            System.err.println("❌ Main Analysis query error: " + e.getMessage());
        }
        return result;
    }


    // =========================================================================
    // UPDATE CHART
    // =========================================================================

    /**
     * METHOD (Private): updateChart(Map<String, double[]> data, String groupLabel, boolean bar)
     *
     * Builds a JFreeChart from the query results and places it in chartContainer.
     *
     * DATASET:
     * Iterates the data map and adds one value per group to the dataset.
     * entry.getValue()[2] is total_sales — the Y axis metric.
     * dataset.addValue(value, series, category):
     *  - value    : the bar/point height (total sales amount)
     *  - series   : "Total Sales" — the legend label
     *  - category : the group name (X axis label)
     *
     * BAR vs LINE:
     *  - bar=true  : ChartFactory.createBarChart() → BarRenderer → single color (PRIMARY)
     *  - bar=false : ChartFactory.createLineChart() → LineAndShapeRenderer →
     *                single color (PRIMARY) + dots at each data point
     *
     * SMART REPLACEMENT (avoids duplicate toggle buttons):
     *  Instead of calling chartContainer.removeAll() — which would wipe the
     *  NORTH toggle panel — this only removes and replaces the CENTER component.
     *  BorderLayout.getLayoutComponent(CENTER) retrieves the current chart,
     *  removes it if it exists, then adds the new one.
     *
     * @param data        The query results map
     * @param groupLabel  The display label for the X axis title
     * @param bar         true = bar chart, false = line chart
     */
    private void updateChart(Map<String, double[]> data, String groupLabel, boolean bar) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            dataset.addValue(entry.getValue()[2], "Total Sales", entry.getKey());
        }

        JFreeChart chart;
        if (bar) {
            chart = ChartFactory.createBarChart(
                    "Sales by " + groupLabel,
                    groupLabel, "Total Sales ($)",
                    dataset, PlotOrientation.VERTICAL, false, true, false);
            CategoryPlot plot = chart.getCategoryPlot();
            ((BarRenderer) plot.getRenderer()).setSeriesPaint(0, PRIMARY);
            plot.setBackgroundPaint(Color.WHITE);
        } else {
            chart = ChartFactory.createLineChart(
                    "Sales by " + groupLabel,
                    groupLabel, "Total Sales ($)",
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

        // Replace only the CENTER component — leave the NORTH toggle panel intact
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
     * METHOD (Private): updateChartToggle(Map<String, double[]> data, String groupLabel)
     *
     * Adds (or refreshes) the Bar/Line toggle buttons above the chart.
     *
     * Removes the existing NORTH component first to prevent stacking
     * duplicate toggle panels on repeated Apply clicks — same pattern
     * used in DemandForecast and SupplierPerformance.
     *
     * Toggle button behavior:
     *  - "Bar" clicked  : sets showBarChart=true, redraws chart as bar,
     *                     styles Bar button as PRIMARY and Line as GRAY
     *  - "Line" clicked : sets showBarChart=false, redraws chart as line,
     *                     styles Line button as PRIMARY and Bar as GRAY
     *
     * The active chart type button is always shown in PRIMARY (dark blue)
     * and the inactive one in GRAY, giving clear visual feedback.
     *
     * @param data        The query results map (passed through to updateChart)
     * @param groupLabel  The group label (passed through to updateChart)
     */
    private void updateChartToggle(Map<String, double[]> data, String groupLabel) {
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
            updateChart(data, groupLabel, true);
            styleButton(barBtn,  PRIMARY);
            styleButton(lineBtn, Color.GRAY);
        });
        lineBtn.addActionListener(e -> {
            showBarChart = false;
            updateChart(data, groupLabel, false);
            styleButton(barBtn,  Color.GRAY);
            styleButton(lineBtn, PRIMARY);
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
     * METHOD (Private): updateTable(Map<String, double[]> data, String groupLabel)
     *
     * Builds a sortable results table from the query data and sets it
     * as the viewport of tableScrollPane.
     *
     * COLUMNS: Rank, [groupLabel], Total Orders, Total Quantity,
     *          Total Sales, % of Total Sales
     *
     * The column header for the group dimension uses the selected display
     * label (e.g. "Market", "Product Name") — not a hardcoded name.
     *
     * COLUMN TYPES (getColumnClass override):
     *  Columns 0, 2, 3 return Integer.class so TableRowSorter sorts them
     *  numerically (1, 2, 10...) instead of alphabetically ("1", "10", "2"...).
     *  All other columns return String.class (group name, sales, percentage).
     *
     * GRAND TOTAL CALCULATION:
     *  Uses a STREAM to sum all sales values:
     *   data.values()           → collection of double[] arrays
     *   .stream()               → creates a stream to process them
     *   .mapToDouble(v -> v[2]) → extracts the sales value (index 2) from each array
     *   .sum()                  → adds them all up
     *  Used to calculate each row's % of Total Sales.
     *
     * RANK COUNTER:
     *  A simple "rank" integer incremented with rank++ on each row.
     *  Since the data comes pre-sorted by total_sales DESC from MySQL,
     *  rank 1 is always the highest-sales group.
     *
     * NUMBER FORMATTING:
     *  - Total Sales   : String.format("$%.2f", sales)  → e.g. "$12345.67"
     *  - % of Total    : String.format("%.1f%%", pct)   → e.g. "23.4%"
     *    (The "%%" produces a literal "%" character in the output)
     *
     * @param data        The query results map
     * @param groupLabel  The display label used as the second column header
     */
    private void updateTable(Map<String, double[]> data, String groupLabel) {
        String[] cols = {"Rank", groupLabel, "Total Orders", "Total Quantity",
                "Total Sales", "% of Total Sales"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) {
                if (c == 0 || c == 2 || c == 3) return Integer.class;
                return String.class;
            }
        };

        // Sum all sales values across all groups for percentage calculation
        double grandTotalSales = data.values().stream()
                .mapToDouble(v -> v[2]).sum();

        int rank = 1;
        for (Map.Entry<String, double[]> entry : data.entrySet()) {
            int    orders = (int) entry.getValue()[0];
            int    qty    = (int) entry.getValue()[1];
            double sales  = entry.getValue()[2];
            double pct    = grandTotalSales > 0 ? (sales * 100.0 / grandTotalSales) : 0;
            model.addRow(new Object[]{
                    rank++,
                    entry.getKey(),
                    orders,
                    qty,
                    String.format("$%.2f", sales),
                    String.format("%.1f%%", pct)
            });
        }

        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(new Font("Arial", Font.PLAIN, 12));
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        table.getTableHeader().setBackground(PRIMARY);
        table.getTableHeader().setForeground(Color.WHITE);
        table.setRowSorter(new TableRowSorter<>(model));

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
     * Resets both the chart container and the table scroll pane to show
     * "No results to display." placeholder labels.
     *
     * Called when the query returns no rows, so the user sees a clear
     * message rather than stale results from a previous query.
     *
     * Note: uses chartContainer.removeAll() here (not the smart replace)
     * because when there are no results there are no toggle buttons either —
     * the entire chart area is cleared and replaced with a placeholder.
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
     * METHOD (Private Helper): parseTopN(String selection)
     *
     * Converts the Top N dropdown selection string into an integer limit value.
     *
     * Uses a SWITCH EXPRESSION (the modern Java switch that returns a value
     * directly, without break statements):
     *  - "Top 5"  → 5
     *  - "Top 10" → 10
     *  - "Top 25" → 25
     *  - "All" (default) → 0 (signals "no limit" in queryData)
     *
     * Called by: applyFilters()
     *
     * @param selection  The string selected in the topNBox dropdown
     * @return The integer limit to apply, or 0 for no limit
     */
    private int parseTopN(String selection) {
        return switch (selection) {
            case "Top 5"  -> 5;
            case "Top 10" -> 10;
            case "Top 25" -> 25;
            default       -> 0;
        };
    }

    /**
     * METHOD (Private Helper): styleButton(JButton btn, Color color)
     *
     * Applies consistent styling to the Apply, Bar, and Line buttons.
     * Extracted to avoid repeating the same five lines for each button.
     *
     * @param btn    The button to style
     * @param color  The background color (PRIMARY for active, GRAY for inactive)
     */
    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
